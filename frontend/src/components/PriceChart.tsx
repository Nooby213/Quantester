import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { DailyPrice, EquityPoint } from '../api';

type Props = {
  data: DailyPrice[] | EquityPoint[];
  mode: 'price' | 'equity';
};

export default function PriceChart({ data, mode }: Props) {
  const chartData = data.map((item) => ({
    date: 'tradeDate' in item ? item.tradeDate : item.date,
    value: Number('closePrice' in item ? item.closePrice : item.asset)
  }));

  return (
    <div className="chart-box">
      <ResponsiveContainer width="100%" height={320}>
        <AreaChart data={chartData} margin={{ left: 8, right: 8, top: 10, bottom: 0 }}>
          <defs>
            <linearGradient id={`gradient-${mode}`} x1="0" y1="0" x2="0" y2="1">
              <stop offset="5%" stopColor="#2678ff" stopOpacity={0.28} />
              <stop offset="95%" stopColor="#2678ff" stopOpacity={0} />
            </linearGradient>
          </defs>
          <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#edf1f7" />
          <XAxis dataKey="date" tickLine={false} axisLine={false} tick={{ fill: '#7d8797', fontSize: 12 }} />
          <YAxis tickLine={false} axisLine={false} tick={{ fill: '#7d8797', fontSize: 12 }} domain={['auto', 'auto']} />
          <Tooltip formatter={(value) => Number(value).toLocaleString()} />
          <Area type="monotone" dataKey="value" stroke="#2678ff" strokeWidth={2.5} fill={`url(#gradient-${mode})`} />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}
