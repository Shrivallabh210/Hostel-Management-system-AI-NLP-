import { sentimentColor } from '../utils/format';

const PALETTE = ['#6366f1', '#22d3ee', '#a855f7', '#3b82f6', '#14b8a6', '#f59e0b', '#ef4444', '#ec4899', '#84cc16', '#94a3b8'];

/** Horizontal bar chart from a {label: count} object returned by the API. */
export function BarChart({ title, data, colors }) {
  const entries = Object.entries(data || {});
  const max = Math.max(1, ...entries.map(([, v]) => v));
  return (
    <div className="card chart">
      <h3>{title}</h3>
      {entries.length === 0 ? <p className="muted">No data yet.</p> : entries.map(([k, v], i) => (
        <div className="bar-row" key={k}>
          <span className="bar-label">{k}</span>
          <div className="bar-track"><div className="bar-fill" style={{ width: `${(v / max) * 100}%`, background: colors?.[k] || PALETTE[i % PALETTE.length] }} /></div>
          <span className="bar-value">{v}</span>
        </div>
      ))}
    </div>
  );
}

export const SENTIMENT_COLORS = { 'Very Negative': sentimentColor(5), Negative: sentimentColor(30), Neutral: sentimentColor(50), Positive: sentimentColor(70), 'Very Positive': sentimentColor(90) };
export const URGENCY_COLORS = { LOW: '#22c55e', MEDIUM: '#eab308', HIGH: '#f97316', CRITICAL: '#ef4444' };

export function StatCard({ label, value, hint, accent }) {
  return <div className="card stat" style={{ '--accent': accent || 'var(--blue)' }}><div className="muted">{label}</div><div className="stat-value">{value ?? '—'}</div>{hint && <div className="muted small">{hint}</div>}</div>;
}
