import { FormEvent, useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { api, BacktestRunRequest, StrategyCondition } from '../api';

const defaultBuy: StrategyCondition = { type: 'RSI', operator: 'LT', period: 14, threshold: 35 };
const defaultSell: StrategyCondition = { type: 'RSI', operator: 'GT', period: 14, threshold: 65 };

export default function BacktestPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState<BacktestRunRequest>({
    symbol: 'TQQQ',
    startDate: '2026-01-02',
    endDate: '2026-01-30',
    initialCapital: 10000000,
    feeRate: 0.0005,
    buyCondition: defaultBuy,
    sellCondition: defaultSell
  });
  const mutation = useMutation({
    mutationFn: api.runBacktest,
    onSuccess: (result) => navigate(`/backtests/${result.id}`)
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    mutation.mutate(form);
  }

  const updateCondition = (side: 'buyCondition' | 'sellCondition', patch: Partial<StrategyCondition>) =>
    setForm((prev) => ({ ...prev, [side]: { ...prev[side], ...patch } }));

  return (
    <div className="page narrow">
      <header className="page-header">
        <div>
          <p className="eyebrow">전략 검증</p>
          <h1>백테스트 실행</h1>
        </div>
      </header>
      <form className="panel form-grid" onSubmit={submit}>
        <label>종목<input value={form.symbol} onChange={(e) => setForm({ ...form, symbol: e.target.value.toUpperCase() })} /></label>
        <label>시작일<input type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} /></label>
        <label>종료일<input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} /></label>
        <label>초기 투자금<input type="number" value={form.initialCapital} onChange={(e) => setForm({ ...form, initialCapital: Number(e.target.value) })} /></label>
        <label>수수료율<input type="number" step="0.0001" value={form.feeRate} onChange={(e) => setForm({ ...form, feeRate: Number(e.target.value) })} /></label>

        <ConditionEditor title="매수 조건" condition={form.buyCondition} onChange={(patch) => updateCondition('buyCondition', patch)} />
        <ConditionEditor title="매도 조건" condition={form.sellCondition} onChange={(patch) => updateCondition('sellCondition', patch)} />

        <button className="primary" disabled={mutation.isPending}>{mutation.isPending ? '실행 중' : '백테스트 실행'}</button>
        {mutation.isError && <p className="error-text">실행에 실패했습니다. 가격 데이터 기간과 조건을 확인하세요.</p>}
      </form>
    </div>
  );
}

function ConditionEditor({ title, condition, onChange }: {
  title: string;
  condition: StrategyCondition;
  onChange: (patch: Partial<StrategyCondition>) => void;
}) {
  return (
    <fieldset className="condition-box">
      <legend>{title}</legend>
      <select value={condition.type} onChange={(e) => onChange({ type: e.target.value as StrategyCondition['type'] })}>
        <option value="RSI">RSI</option>
        <option value="MOVING_AVERAGE">종가 / 이동평균</option>
      </select>
      <select value={condition.operator} onChange={(e) => onChange({ operator: e.target.value as StrategyCondition['operator'] })}>
        <option value="LT">작다</option>
        <option value="GT">크다</option>
      </select>
      <input type="number" value={condition.period} onChange={(e) => onChange({ period: Number(e.target.value) })} />
      <input type="number" value={condition.threshold} onChange={(e) => onChange({ threshold: Number(e.target.value) })} />
    </fieldset>
  );
}
