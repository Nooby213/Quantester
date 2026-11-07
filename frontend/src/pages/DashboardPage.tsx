import { Link } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api';

export default function DashboardPage() {
  const queryClient = useQueryClient();
  const watchlistQuery = useQuery({ queryKey: ['watchlist'], queryFn: api.watchlist });
  const backtestsQuery = useQuery({ queryKey: ['backtests'], queryFn: api.backtests });
  const watchlist = watchlistQuery.data ?? [];
  const backtests = backtestsQuery.data ?? [];
  const addMutation = useMutation({
    mutationFn: api.addWatchlist,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['watchlist'] })
  });
  const latest = backtests[0];

  return (
    <div className="page dashboard">
      <header className="page-header">
        <div>
          <h1>내 투자 전략</h1>
          <p className="dashboard-description">백테스트 결과와 관심 종목을 한눈에 확인하세요.</p>
        </div>
        <Link className="run-link" to="/backtests/new">백테스트 실행</Link>
      </header>

      <dl className="strategy-summary" aria-label="최근 백테스트 요약">
        <div><dt>최근 실행 종목</dt><dd>{latest?.symbol ?? '—'}</dd></div>
        <div><dt>수익률</dt><dd className={latest ? (Number(latest.totalReturnRate) > 0 ? 'gain' : Number(latest.totalReturnRate) < 0 ? 'loss' : '') : ''}>{latest ? `${Number(latest.totalReturnRate).toFixed(2)}%` : '—'}</dd></div>
        <div><dt>최대 낙폭 (MDD)</dt><dd>{latest ? `${Number(latest.maxDrawdown).toFixed(2)}%` : '—'}</dd></div>
        <div><dt>승률</dt><dd>{latest ? `${Number(latest.winRate).toFixed(2)}%` : '—'}</dd></div>
      </dl>

      <section className="panel results-section">
        <div className="panel-title">
          <h2>최근 백테스트</h2>
          <Link to="/backtests/new">새로 실행</Link>
        </div>
        {backtests.length > 0 && <p className="table-scroll-hint">옆으로 밀어 전체 결과를 확인하세요.</p>}
        {backtestsQuery.isPending ? <p className="list-state" role="status">백테스트 결과를 불러오는 중이에요.</p> : backtestsQuery.isError ? <p className="error-text" role="alert">백테스트 결과를 불러오지 못했어요.</p> : backtests.length === 0 ? <p className="list-state">아직 실행한 백테스트가 없어요. 전략을 실행하면 결과가 여기에 표시돼요.</p> : <div className="table-wrap" tabIndex={0} role="region" aria-label="최근 백테스트 결과 표">
          <table>
            <thead><tr><th scope="col">종목</th><th scope="col">수익률</th><th scope="col">최대 낙폭</th><th scope="col">승률</th><th scope="col">매매 횟수</th><th scope="col">결과</th></tr></thead>
            <tbody>
              {backtests.map((result) => (
                <tr key={result.id}>
                  <td><Link to={`/symbols/${result.symbol}`}><strong>{result.symbol}</strong></Link></td>
                  <td className={Number(result.totalReturnRate) > 0 ? 'gain' : Number(result.totalReturnRate) < 0 ? 'loss' : ''}>{Number(result.totalReturnRate).toFixed(2)}%</td>
                  <td>{Number(result.maxDrawdown).toFixed(2)}%</td>
                  <td>{Number(result.winRate).toFixed(2)}%</td>
                  <td>{result.tradeCount}회</td>
                  <td><Link aria-label={`${result.symbol} 백테스트 결과 보기`} to={`/backtests/${result.id}`}>상세 보기</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>}
      </section>

      <section className="panel watchlist-section">
        <div className="panel-title">
          <h2>관심 종목 <span>{watchlist.length}</span></h2>
          <button disabled={addMutation.isPending} onClick={() => addMutation.mutate({ symbol: 'NVDA', name: 'NVIDIA Corporation', market: 'NASDAQ' })}>{addMutation.isPending ? '추가 중…' : 'NVDA 추가'}</button>
        </div>
        {addMutation.isError && <p className="error-text" role="alert">종목을 추가하지 못했어요. 다시 시도해 주세요.</p>}
        {watchlistQuery.isPending ? <p className="list-state" role="status">관심 종목을 불러오는 중이에요.</p> : watchlistQuery.isError ? <p className="error-text" role="alert">관심 종목을 불러오지 못했어요.</p> : watchlist.length === 0 && <p className="list-state">등록된 관심 종목이 없어요.</p>}
        <div className="watchlist-rows">
          {watchlist.map((item) => (
            <Link className="watchlist-row" to={`/symbols/${item.symbol}`} key={item.id}>
              <strong>{item.symbol}</strong>
              <span>{item.name}</span>
              <em>{item.market}</em><span aria-hidden="true">›</span>
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
