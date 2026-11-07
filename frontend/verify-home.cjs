const { chromium } = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const assert = require('node:assert/strict');
const { spawn } = require('node:child_process');
const path = require('node:path');
const fs = require('node:fs/promises');

async function main() {
  const server = spawn(process.execPath, ['node_modules/vite/bin/vite.js', '--host', '127.0.0.1', '--port', '5174', '--strictPort'], { cwd: __dirname, stdio: 'pipe' });
  let browser;
  try {
    await new Promise((resolve, reject) => {
      const timer = setTimeout(() => reject(new Error('Vite startup timeout')), 20000);
      server.stdout.on('data', (data) => {
        if (data.toString().includes('5174')) { clearTimeout(timer); resolve(); }
      });
      server.on('error', reject);
      server.on('exit', (code) => { clearTimeout(timer); reject(new Error(`Vite exited: ${code}`)); });
    });
    browser = await chromium.launch({ channel: 'msedge', headless: true });
    const page = await browser.newPage({ viewport: { width: 1440, height: 1000 }, deviceScaleFactor: 1 });
    const errors = [];
    page.on('pageerror', (error) => errors.push(error.message));
    let state = 'data';
    let added = false;
    const watchlist = [{ id: 1, symbol: 'TQQQ', name: 'ProShares UltraPro QQQ', market: 'NASDAQ' }];
    const results = [
      { id: 1, symbol: 'TQQQ', totalReturnRate: 12.45, maxDrawdown: -8.21, winRate: 62.5, tradeCount: 8 },
      { id: 2, symbol: 'NVDA', totalReturnRate: -3.12, maxDrawdown: -12.4, winRate: 40, tradeCount: 5 }
    ];
    await page.route('**/api/**', async (route) => {
      const request = route.request();
      if (request.method() === 'POST') {
        assert.equal(request.postDataJSON().symbol, 'NVDA');
        added = true;
        return route.fulfill({ json: { id: 2, ...request.postDataJSON() } });
      }
      if (state === 'error') return route.fulfill({ status: 500, body: 'Test failure' });
      return route.fulfill({ json: state === 'empty' ? [] : request.url().includes('/watchlist') ? watchlist : results });
    });
    const output = path.join(require('node:os').tmpdir(), 'quantester-design');
    await fs.mkdir(output, { recursive: true });
    await page.goto('http://127.0.0.1:5174');
    await page.getByRole('link', { name: 'TQQQ 백테스트 결과 보기' }).waitFor();
    assert.equal(await page.locator('tbody tr').count(), 2);
    await page.getByRole('link', { name: '백테스트 실행', exact: true }).click();
    await page.waitForURL('**/backtests/new');
    await page.getByRole('link', { name: 'Quantester 대시보드로 이동' }).click();
    await page.waitForURL('http://127.0.0.1:5174/');
    await page.getByRole('heading', { name: '내 투자 전략' }).waitFor();
    await page.screenshot({ path: path.join(output, 'desktop.png'), fullPage: true });
    await page.getByRole('button', { name: 'NVDA 추가', exact: true }).click();
    await page.waitForFunction(() => !document.querySelector('.watchlist-section button').disabled);
    assert(added);
    assert.equal(await page.getByRole('link', { name: 'TQQQ 백테스트 결과 보기' }).getAttribute('href'), '/backtests/1');
    await page.setViewportSize({ width: 390, height: 844 });
    await page.screenshot({ path: path.join(output, 'mobile.png'), fullPage: true });
    assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
    state = 'empty';
    await page.reload();
    await page.getByText('등록된 관심 종목이 없어요.').waitFor();
    await page.getByText('아직 실행한 백테스트가 없어요.', { exact: false }).waitFor();
    state = 'error';
    await page.reload();
    await page.getByText('백테스트 결과를 불러오지 못했어요.').waitFor({ timeout: 20000 });
    await page.getByText('관심 종목을 불러오지 못했어요.').waitFor();
    assert.deepEqual(errors, []);
    console.log(`PASS: populated, empty, error, add symbol, result link, mobile overflow. Screenshots: ${output}`);
  } finally {
    if (browser) await browser.close();
    server.kill();
  }
}
main().catch((error) => { console.error(error); process.exitCode = 1; });
