import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api, StrategyCondition } from '../api';

export default function AlertsPage() {
  const queryClient = useQueryClient();
  const [condition, setCondition] = useState<StrategyCondition>({ type: 'RSI', operator: 'LT', period: 14, threshold: 30 });
  const [symbol, setSymbol] = useState('TQQQ');
  const [side, setSide] = useState<'BUY' | 'SELL'>('BUY');
  const { data: conditions = [] } = useQuery({ queryKey: ['alerts'], queryFn: api.alertConditions });
  const { data: history = [] } = useQuery({ queryKey: ['alertHistory'], queryFn: api.alertHistory });
  const mutation = useMutation({
    mutationFn: api.createAlert,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['alerts'] })
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    mutation.mutate({ symbol, side, condition });
  }

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <p className="eyebrow">매수/매도 시그널</p>
          <h1>알림 조건</h1>
        </div>
      </header>

      <form className="panel alert-form" onSubmit={submit}>
        <input value={symbol} onChange={(e) => setSymbol(e.target.value.toUpperCase())} />
        <select value={side} onChange={(e) => setSide(e.target.value as 'BUY' | 'SELL')}>
          <option value="BUY">BUY</option>
          <option value="SELL">SELL</option>
        </select>
        <select value={condition.type} onChange={(e) => setCondition({ ...condition, type: e.target.value as StrategyCondition['type'] })}>
          <option value="RSI">RSI</option>
          <option value="MOVING_AVERAGE">이동평균</option>
        </select>
        <select value={condition.operator} onChange={(e) => setCondition({ ...condition, operator: e.target.value as StrategyCondition['operator'] })}>
          <option value="LT">작다</option>
          <option value="GT">크다</option>
        </select>
        <input type="number" value={condition.period} onChange={(e) => setCondition({ ...condition, period: Number(e.target.value) })} />
        <input type="number" value={condition.threshold} onChange={(e) => setCondition({ ...condition, threshold: Number(e.target.value) })} />
        <button className="primary">추가</button>
      </form>

      <section className="panel">
        <div className="panel-title"><h2>알림 조건 목록</h2></div>
        <div className="card-grid">
          {conditions.map((item) => (
            <article className="symbol-card" key={item.id}>
              <strong>{item.symbol} {item.side}</strong>
              <span>{item.conditionJson}</span>
              <em>{item.enabled ? '활성' : '비활성'}</em>
            </article>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="panel-title"><h2>최근 발생 이력</h2></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>시간</th><th>종목</th><th>구분</th><th>종가</th></tr></thead>
            <tbody>
              {history.map((item) => (
                <tr key={item.id}>
                  <td>{new Date(item.triggeredAt).toLocaleString()}</td>
                  <td>{item.symbol}</td>
                  <td>{item.side}</td>
                  <td>{Number(item.closePrice).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
