import { Link } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api';
import MetricCard from '../components/MetricCard';

export default function DashboardPage() {
  const queryClient = useQueryClient();
  const { data: watchlist = [] } = useQuery({ queryKey: ['watchlist'], queryFn: api.watchlist });
  const { data: backtests = [] } = useQuery({ queryKey: ['backtests'], queryFn: api.backtests });
  const addMutation = useMutation({
    mutationFn: api.addWatchlist,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['watchlist'] })
  });
  const latest = backtests[0];

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">투자 실험실</p>
          <h1>내 전략을 검증하고 알림까지 이어가세요.</h1>
        </div>
        <button onClick={() => addMutation.mutate({ symbol: 'NVDA', name: 'NVIDIA Corporation', market: 'NASDAQ' })}>NVDA 추가</button>
      </header>

      <div className="metrics-grid">
        <MetricCard label="관심 종목" value={`${watchlist.length}개`} />
        <MetricCard label="최근 수익률" value={latest ? `${Number(latest.totalReturnRate).toFixed(2)}%` : '대기 중'} tone="green" />
        <MetricCard label="최근 MDD" value={latest ? `${Number(latest.maxDrawdown).toFixed(2)}%` : '-'} tone="red" />
      </div>

      <section className="panel">
        <div className="panel-title">
          <h2>관심 종목</h2>
        </div>
        <div className="card-grid">
          {watchlist.map((item) => (
            <Link className="symbol-card" to={`/symbols/${item.symbol}`} key={item.id}>
              <strong>{item.symbol}</strong>
              <span>{item.name}</span>
              <em>{item.market}</em>
            </Link>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="panel-title">
          <h2>최근 백테스트</h2>
          <Link to="/backtests/new">새로 실행</Link>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>종목</th><th>수익률</th><th>MDD</th><th>승률</th><th></th></tr></thead>
            <tbody>
              {backtests.map((result) => (
                <tr key={result.id}>
                  <td>{result.symbol}</td>
                  <td className={Number(result.totalReturnRate) >= 0 ? 'up' : 'down'}>{Number(result.totalReturnRate).toFixed(2)}%</td>
                  <td>{Number(result.maxDrawdown).toFixed(2)}%</td>
                  <td>{Number(result.winRate).toFixed(2)}%</td>
                  <td><Link to={`/backtests/${result.id}`}>보기</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
