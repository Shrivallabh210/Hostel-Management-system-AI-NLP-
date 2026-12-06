import { fmtDate } from '../utils/format';
export default function ComplaintTimeline({ items }) {
  if (!items?.length) return <p className="muted">No activity yet.</p>;
  return (
    <ol className="timeline">
      {items.map((it, i) => (
        <li key={i} className={`tl-${it.kind}`}>
          <span className="tl-dot" />
          <div><div>{it.kind === 'COMMENT' ? '💬 ' : ''}{it.text}</div><div className="muted small">{it.actor} · {fmtDate(it.at)}</div></div>
        </li>
      ))}
    </ol>
  );
}
