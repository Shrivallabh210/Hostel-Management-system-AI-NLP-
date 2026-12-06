import { Link } from 'react-router-dom';
import ComplaintStatusBadge, { PriorityBadge } from './ComplaintStatusBadge';
import MoodEmoji from './MoodEmoji';
import { fmtDate } from '../utils/format';

export default function ComplaintCard({ c }) {
  return (
    <Link to={`/complaints/${c.id}`} className="card complaint-card hoverable">
      <div className="row between">
        <span className="muted small">{c.reference}</span>
        <div className="row gap"><PriorityBadge priority={c.priority} /><ComplaintStatusBadge status={c.status} /></div>
      </div>
      <h3>{c.analysis && <MoodEmoji label={c.analysis.sentimentLabel} emoji={c.analysis.moodEmoji} size={20} />} {c.title}</h3>
      <div className="muted small">{c.category} · {c.hostelBuilding}, Room {c.roomNumber} · {fmtDate(c.createdAt)}</div>
    </Link>
  );
}
