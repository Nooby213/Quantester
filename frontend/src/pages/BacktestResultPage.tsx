import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router-dom';
import { api } from '../api';
import MetricCard from '../components/MetricCard';
import PriceChart from '../components/PriceChart';

export default function BacktestResultPage() {
  const { id = '0' } = useParams();
  const { data } = useQuery({ queryKey: ['backtest', id], queryFn: () => api.backtest(Number(id)), enabled: Number(id) > 0 });

  if (!data) {
    return <div className="page">불러오는 중...</div>;
  }

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">백테스트 결과</p>
          <h1>{data.symbol} 전략 리포트</h1>
        </div>
      </header>
      <div className="metrics-grid">
        <MetricCard label="총 수익률" value={`${Number(data.totalReturnRate).toFixed(2)}%`} tone={Number(data.totalReturnRate) >= 0 ? 'green' : 'red'} />
        <MetricCard label="최종 자산" value={Number(data.finalAsset).toLocaleString()} />
        <MetricCard label="MDD" value={`${Number(data.maxDrawdown).toFixed(2)}%`} tone="red" />
        <MetricCard label="승률" value={`${Number(data.winRate).toFixed(2)}%`} />
      </div>
      <section className="panel">
        <div className="panel-title"><h2>자산 변화</h2><span>{data.startDate} - {data.endDate}</span></div>
        <PriceChart data={data.equityCurve} mode="equity" />
      </section>
      <section className="panel">
        <div className="panel-title"><h2>거래 내역</h2><span>{data.tradeCount}건</span></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>일자</th><th>구분</th><th>가격</th><th>수량</th><th>수수료</th></tr></thead>
            <tbody>
              {data.trades.map((trade, index) => (
                <tr key={`${trade.id}-${index}`}>
                  <td>{trade.tradeDate}</td>
                  <td className={trade.side === 'BUY' ? 'up' : 'down'}>{trade.side}</td>
                  <td>{Number(trade.price).toLocaleString()}</td>
                  <td>{Number(trade.quantity).toFixed(4)}</td>
                  <td>{Number(trade.fee).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
