import { useState } from 'react';
import useFetch from '../../hooks/useFetch';
import { ErrorState, LoadingSkeleton } from '../../components/Feedback';
import { fmtDate } from '../../utils/format';

export default function AuditLogs() {
  const [page, setPage] = useState(0);
  const { data, loading, error, reload } = useFetch('/api/admin/audit-logs', { page, size: 15 });
  if (loading) return <LoadingSkeleton />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  return (
    <div>
      <h1>Audit logs</h1>
      <div className="card table-wrap"><table><thead><tr><th>When</th><th>Actor</th><th>Action</th><th>Details</th></tr></thead><tbody>
        {data.content.map((a) => <tr key={a.id}><td>{fmtDate(a.createdAt)}</td><td>{a.actorEmail}</td><td>{a.action}</td><td>{a.details}</td></tr>)}</tbody></table></div>
      <div className="row center gap mt"><button className="btn ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>← Previous</button><span className="muted">Page {page + 1} of {Math.max(data.totalPages, 1)}</span><button className="btn ghost" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next →</button></div>
    </div>
  );
}
