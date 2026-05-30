export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export type WatchlistItem = {
  id: number;
  symbol: string;
  name: string;
  market: string;
  createdAt: string;
};

export type DailyPrice = {
  id: number;
  symbol: string;
  tradeDate: string;
  openPrice: number;
  highPrice: number;
  lowPrice: number;
  closePrice: number;
  volume: number;
};

export type StrategyCondition = {
  type: 'RSI' | 'MOVING_AVERAGE';
  operator: 'LT' | 'GT';
  period: number;
  threshold: number;
};

export type BacktestRunRequest = {
  symbol: string;
  startDate: string;
  endDate: string;
  initialCapital: number;
  feeRate: number;
  buyCondition: StrategyCondition;
  sellCondition: StrategyCondition;
};

export type EquityPoint = { date: string; asset: number };
export type Trade = { id: number; side: string; tradeDate: string; price: number; quantity: number; fee: number };
export type BacktestSummary = {
  id: number;
  symbol: string;
  totalReturnRate: number;
  finalAsset: number;
  maxDrawdown: number;
  tradeCount: number;
  winRate: number;
  createdAt: string;
};
export type BacktestResult = BacktestSummary & {
  startDate: string;
  endDate: string;
  initialCapital: number;
  equityCurve: EquityPoint[];
  trades: Trade[];
};

export type AlertCondition = {
  id: number;
  symbol: string;
  side: 'BUY' | 'SELL';
  conditionJson: string;
  enabled: boolean;
  lastTriggeredAt?: string;
  createdAt: string;
};

export type AlertHistory = {
  id: number;
  conditionId: number;
  symbol: string;
  side: 'BUY' | 'SELL';
  closePrice: number;
  triggeredAt: string;
};

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: { 'Content-Type': 'application/json', ...init?.headers },
    ...init
  });
  if (!response.ok) {
    throw new Error(await response.text());
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json();
}

export const api = {
  watchlist: () => request<WatchlistItem[]>('/watchlist'),
  addWatchlist: (body: Pick<WatchlistItem, 'symbol' | 'name' | 'market'>) =>
    request<WatchlistItem>('/watchlist', { method: 'POST', body: JSON.stringify(body) }),
  prices: (symbol: string, from?: string, to?: string) => {
    const params = new URLSearchParams({ symbol });
    if (from) params.set('from', from);
    if (to) params.set('to', to);
    return request<DailyPrice[]>(`/prices?${params}`);
  },
  backtests: () => request<BacktestSummary[]>('/backtests?limit=10'),
  runBacktest: (body: BacktestRunRequest) =>
    request<BacktestResult>('/backtests', { method: 'POST', body: JSON.stringify(body) }),
  backtest: (id: number) => request<BacktestResult>(`/backtests/${id}`),
  alertConditions: () => request<AlertCondition[]>('/alerts/conditions'),
  createAlert: (body: { symbol: string; side: 'BUY' | 'SELL'; condition: StrategyCondition }) =>
    request<AlertCondition>('/alerts/conditions', { method: 'POST', body: JSON.stringify(body) }),
  alertHistory: () => request<AlertHistory[]>('/alerts/history')
};
