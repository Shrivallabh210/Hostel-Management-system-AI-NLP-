import { useNavigate } from 'react-router-dom';
import api from '../api/client';
import useFetch from '../hooks/useFetch';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/Feedback';
import { fmtDate } from '../utils/format';

export default function Notifications() {
  const { data, loading, error, reload } = useFetch('/api/notifications');
  const nav = useNavigate();
  if (loading) return <LoadingSkeleton />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const open = async (n) => { if (!n.read) await api.patch(`/api/notifications/${n.id}/read`); if (n.complaintId) nav(`/complaints/${n.complaintId}`); else reload(); };
  return (
    <div>
      <div className="row between"><h1>Notifications</h1><button className="btn ghost" onClick={async () => { await api.patch('/api/notifications/read-all'); reload(); }}>Mark all read</button></div>
      {data.length === 0 ? <EmptyState icon="🔔" title="No notifications" /> : <div className="stack">{data.map((n) => (
        <button key={n.id} className={`card list-row ${n.read ? '' : 'unread'}`} onClick={() => open(n)}><span>{n.message}</span><span className="muted small">{fmtDate(n.createdAt)}</span></button>))}</div>}
    </div>
  );
}
