import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { CATEGORIES, PRIORITIES, STATUSES, label } from '../utils/format';
import ComplaintCard from '../components/ComplaintCard';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/Feedback';

export default function ComplaintList({ priorities, title }) {
  const { user } = useAuth();
  const [filters, setFilters] = useState({ q: '', status: '', category: '', priority: '' });
  const [page, setPage] = useState(0);
  const [state, setState] = useState({ loading: true, error: null, items: [], totalPages: 0, total: 0 });

  useEffect(() => {
    let cancelled = false;
    const t = setTimeout(async () => {
      setState((s) => ({ ...s, loading: true, error: null }));
      try {
        if (priorities) {
          const results = await Promise.all(priorities.map((p) => api.get('/api/complaints', { params: { ...filters, priority: p, size: 50 } })));
          const items = results.flatMap((r) => r.data.content).filter((c) => c.status !== 'RESOLVED' && c.status !== 'REJECTED').sort((a, b) => b.id - a.id);
          if (!cancelled) setState({ loading: false, error: null, items, totalPages: 1, total: items.length });
        } else {
          const params = { ...filters, page, size: 8 };
          const { data } = await api.get('/api/complaints', { params });
          if (!cancelled) setState({ loading: false, error: null, items: data.content, totalPages: data.totalPages, total: data.totalElements });
        }
      } catch (e) { if (!cancelled) setState({ loading: false, error: errorMessage(e), items: [], totalPages: 0, total: 0 }); }
    }, 250);
    return () => { cancelled = true; clearTimeout(t); };
  }, [filters, page, priorities]);

  const set = (k) => (e) => { setPage(0); setFilters({ ...filters, [k]: e.target.value }); };
  const heading = title || (user.role === 'STUDENT' ? 'My complaints' : 'All complaints');

  return (
    <div>
      <div className="row between wrap"><h1>{heading}</h1>{user.role === 'STUDENT' && <Link to="/complaints/new" className="btn">+ New complaint</Link>}</div>
      <div className="card filters">
        <input placeholder="Search title or reference…" aria-label="Search" value={filters.q} onChange={set('q')} />
        <select aria-label="Status" value={filters.status} onChange={set('status')}><option value="">All statuses</option>{STATUSES.map((s) => <option key={s} value={s}>{label(s)}</option>)}</select>
        <select aria-label="Category" value={filters.category} onChange={set('category')}><option value="">All categories</option>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select>
        {!priorities && <select aria-label="Priority" value={filters.priority} onChange={set('priority')}><option value="">All priorities</option>{PRIORITIES.map((c) => <option key={c}>{c}</option>)}</select>}
      </div>
      {state.loading ? <LoadingSkeleton /> : state.error ? <ErrorState message={state.error} onRetry={() => setFilters({ ...filters })} /> :
        state.items.length === 0 ? <EmptyState title="No complaints found" text="Try changing your filters." /> : (
          <>
            <div className="stack">{state.items.map((c) => <ComplaintCard key={c.id} c={c} />)}</div>
            {!priorities && (
              <div className="row center gap mt">
                <button className="btn ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>← Previous</button>
                <span className="muted">Page {page + 1} of {Math.max(state.totalPages, 1)} · {state.total} total</span>
                <button className="btn ghost" disabled={page + 1 >= state.totalPages} onClick={() => setPage(page + 1)}>Next →</button>
              </div>
            )}
          </>
        )}
    </div>
  );
}
