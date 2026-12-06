import { useState } from 'react';
import api, { errorMessage } from '../../api/client';
import useFetch from '../../hooks/useFetch';
import { useToast } from '../../context/ToastContext';
import { ErrorState, LoadingSkeleton } from '../../components/Feedback';

export default function AdminHostels() {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch('/api/hostels');
  const [f, setF] = useState({ name: '', address: '' });
  const add = async (e) => {
    e.preventDefault();
    try { await api.post('/api/admin/hostels', f); setF({ name: '', address: '' }); toast('Hostel added', 'success'); reload(); } catch (x) { toast(errorMessage(x), 'error'); }
  };
  return (
    <div>
      <h1>Hostel management</h1>
      <form className="card row gap wrap" onSubmit={add}>
        <input required placeholder="Hostel name" aria-label="Hostel name" value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} />
        <input placeholder="Address" aria-label="Address" value={f.address} onChange={(e) => setF({ ...f, address: e.target.value })} />
        <button className="btn">Add hostel</button>
      </form>
      {loading ? <LoadingSkeleton /> : error ? <ErrorState message={error} onRetry={reload} /> :
        <div className="card table-wrap mt"><table><thead><tr><th>Name</th><th>Address</th></tr></thead><tbody>{data.map((h) => <tr key={h.id}><td>{h.name}</td><td>{h.address || '—'}</td></tr>)}</tbody></table></div>}
    </div>
  );
}
