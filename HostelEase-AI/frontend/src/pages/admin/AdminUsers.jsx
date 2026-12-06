import api, { errorMessage } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { ErrorState, LoadingSkeleton } from '../../components/Feedback';

export default function AdminUsers() {
  const { user: me } = useAuth();
  const toast = useToast();
  const { data, loading, error, reload } = useFetch('/api/admin/users', { size: 100 });
  if (loading) return <LoadingSkeleton />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  const call = async (p, body, msg) => { try { await api.patch(p, body); toast(msg, 'success'); reload(); } catch (e) { toast(errorMessage(e), 'error'); } };
  return (
    <div>
      <h1>User management</h1>
      <p className="muted">Promote a registered student to warden or admin here.</p>
      <div className="card table-wrap"><table><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead><tbody>
        {data.content.map((u) => (
          <tr key={u.id}><td>{u.fullName}</td><td>{u.email}</td>
            <td><select disabled={u.id === me.id} value={u.role} aria-label={`Role of ${u.fullName}`} onChange={(e) => call(`/api/admin/users/${u.id}/role`, { role: e.target.value }, 'Role updated')}><option>STUDENT</option><option>WARDEN</option><option>ADMIN</option></select></td>
            <td><button className="btn ghost" disabled={u.id === me.id} onClick={() => call(`/api/admin/users/${u.id}/enabled`, { enabled: !u.enabled }, u.enabled ? 'User disabled' : 'User enabled')}>{u.enabled ? 'Disable' : 'Enable'}</button></td></tr>))}
      </tbody></table></div>
    </div>
  );
}
