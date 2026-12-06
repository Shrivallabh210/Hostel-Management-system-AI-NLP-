import { useState } from 'react';
import api, { errorMessage } from '../api/client';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/Feedback';
import { fmtDate } from '../utils/format';

export default function Announcements() {
  const { user } = useAuth();
  const toast = useToast();
  const { data, loading, error, reload } = useFetch('/api/announcements');
  const [f, setF] = useState({ title: '', body: '' });
  const post = async (e) => {
    e.preventDefault();
    try { await api.post('/api/admin/announcements', f); setF({ title: '', body: '' }); toast('Announcement published', 'success'); reload(); }
    catch (x) { toast(errorMessage(x), 'error'); }
  };
  return (
    <div>
      <h1>Hostel announcements</h1>
      {user.role === 'ADMIN' && (
        <form className="card" onSubmit={post}>
          <label>Title<input required value={f.title} onChange={(e) => setF({ ...f, title: e.target.value })} /></label>
          <label>Message<textarea required rows={3} value={f.body} onChange={(e) => setF({ ...f, body: e.target.value })} /></label>
          <button className="btn">Publish (notifies all students)</button>
        </form>
      )}
      {loading ? <LoadingSkeleton /> : error ? <ErrorState message={error} onRetry={reload} /> : data.length === 0 ? <EmptyState icon="📢" title="No announcements" /> :
        <div className="stack mt">{data.map((a) => <div className="card" key={a.id}><h3>{a.title}</h3><p>{a.body}</p><div className="muted small">{fmtDate(a.createdAt)}</div></div>)}</div>}
    </div>
  );
}
