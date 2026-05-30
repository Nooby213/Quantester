import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router-dom';
import { api } from '../api';
import PriceChart from '../components/PriceChart';

export default function SymbolPage() {
  const { symbol = 'TQQQ' } = useParams();
  const { data = [] } = useQuery({
    queryKey: ['prices', symbol],
    queryFn: () => api.prices(symbol, '2026-01-01', '2026-12-31')
  });
  const latest = data[data.length - 1];

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">종목 상세</p>
          <h1>{symbol}</h1>
        </div>
        {latest && <div className="quote">{Number(latest.closePrice).toLocaleString()}</div>}
      </header>
      <section className="panel">
        <div className="panel-title"><h2>일봉 가격</h2><span>2026년 샘플 데이터</span></div>
        <PriceChart data={data} mode="price" />
      </section>
    </div>
  );
}
