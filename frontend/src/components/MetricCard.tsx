type Props = {
  label: string;
  value: string;
  tone?: 'blue' | 'green' | 'red';
};

export default function MetricCard({ label, value, tone = 'blue' }: Props) {
  return (
    <section className={`metric-card ${tone}`}>
      <span>{label}</span>
      <strong>{value}</strong>
    </section>
  );
}
