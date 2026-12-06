import { useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api, { errorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { NEXT_STATUS, PRIORITIES, fmtDate, label } from '../utils/format';
import ComplaintStatusBadge, { PriorityBadge } from '../components/ComplaintStatusBadge';
import ComplaintTimeline from '../components/ComplaintTimeline';
import AnalysisPanel from '../components/AnalysisPanel';
import { ConfirmationModal, ErrorState, LoadingSkeleton } from '../components/Feedback';

const STEPS = ['SUBMITTED', 'ACKNOWLEDGED', 'IN_PROGRESS', 'RESOLVED'];

export default function ComplaintDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const toast = useToast();
  const staff = user.role !== 'STUDENT';
  const [c, setC] = useState(null);
  const [timeline, setTimeline] = useState([]);
  const [error, setError] = useState(null);
  const [comment, setComment] = useState('');
  const [next, setNext] = useState('');
  const [note, setNote] = useState('');
  const [resolution, setResolution] = useState('');
  const [confirm, setConfirm] = useState(null);

  const load = useCallback(async () => {
    try {
      const [a, b] = await Promise.all([api.get(`/api/complaints/${id}`), api.get(`/api/complaints/${id}/timeline`)]);
      setC(a.data); setTimeline(b.data); setError(null);
    } catch (e) { setError(errorMessage(e)); }
  }, [id]);
  useEffect(() => { load(); }, [load]);

  const act = async (fn, okMsg) => {
    try { await fn(); toast(okMsg, 'success'); setNext(''); setNote(''); setResolution(''); setComment(''); await load(); }
    catch (e) { toast(errorMessage(e), 'error'); }
  };

  if (error) return <ErrorState message={error} onRetry={load} />;
  if (!c) return <LoadingSkeleton rows={5} />;

  const options = NEXT_STATUS[c.status] || [];
  const stepIndex = STEPS.indexOf(c.status === 'REOPENED' ? 'SUBMITTED' : c.status);
  const submitStatus = () => act(() => api.patch(`/api/complaints/${id}/status`, { status: next, note, resolutionNotes: resolution }), 'Status updated');

  return (
    <div>
      <div className="row between wrap"><div><span className="muted">{c.reference}</span><h1>{c.title}</h1></div><div className="row gap"><PriorityBadge priority={c.priority} /><ComplaintStatusBadge status={c.status} /></div></div>
      <div className="stepper" aria-label="Complaint progress">
        {STEPS.map((s, i) => <div key={s} className={`step ${i <= stepIndex && !['REJECTED'].includes(c.status) ? 'done' : ''}`}><span className="step-dot">{i + 1}</span>{label(s)}</div>)}
      </div>
      {c.status === 'REJECTED' && <div className="alert alert-danger">This complaint was rejected. See the timeline for the reason.</div>}
      <div className="grid-2 align-start">
        <div className="stack">
          <div className="card">
            <p>{c.description}</p>
            <div className="muted small">{c.category} · {c.hostelBuilding}, Room {c.roomNumber}</div>
            <div className="muted small">Submitted by {c.studentName} · {fmtDate(c.createdAt)} · Assigned to {c.assignedTo || 'nobody yet'}</div>
            {c.resolutionNotes && <div className="alert alert-ok mt"><strong>Resolution:</strong> {c.resolutionNotes}</div>}
          </div>
          <div className="card"><h3>Timeline</h3><ComplaintTimeline items={timeline} />
            <div className="row gap mt"><input aria-label="Add comment" placeholder="Add a comment…" value={comment} onChange={(e) => setComment(e.target.value)} />
              <button className="btn" disabled={!comment.trim()} onClick={() => act(() => api.post(`/api/complaints/${id}/comments`, { body: comment }), 'Comment added')}>Send</button></div>
          </div>
          {!staff && ['RESOLVED', 'REJECTED'].includes(c.status) && <button className="btn ghost" onClick={() => setConfirm('reopen')}>Reopen complaint</button>}
        </div>
        <div className="stack">
          <AnalysisPanel a={c.analysis} />
          {staff && (
            <div className="card">
              <h3>Warden actions</h3>
              {options.length === 0 ? <p className="muted">No further status changes are possible from {label(c.status)}.</p> : (
                <>
                  <label>Move to<select value={next} onChange={(e) => setNext(e.target.value)}><option value="">Select status…</option>{options.map((s) => <option key={s} value={s}>{label(s)}</option>)}</select></label>
                  <label>Note<input value={note} onChange={(e) => setNote(e.target.value)} placeholder={next === 'REJECTED' ? 'Reason (required)' : 'Optional'} /></label>
                  {next === 'RESOLVED' && <label>Resolution notes (required)<textarea rows={3} value={resolution} onChange={(e) => setResolution(e.target.value)} /></label>}
                  <button className="btn block" disabled={!next} onClick={() => (next === 'REJECTED' ? setConfirm('reject') : submitStatus())}>Update status</button>
                </>
              )}
              <hr />
              <label>Priority override<select value={c.priority} onChange={(e) => act(() => api.patch(`/api/complaints/${id}/priority`, { priority: e.target.value }), 'Priority updated')}>{PRIORITIES.map((p) => <option key={p}>{p}</option>)}</select></label>
              {user.role === 'WARDEN' && <button className="btn ghost block" onClick={() => act(() => api.patch(`/api/complaints/${id}/assign`, {}), 'Assigned to you')}>Assign to me</button>}
            </div>
          )}
        </div>
      </div>
      <ConfirmationModal open={confirm === 'reject'} title="Reject complaint?" text="The student will be notified. A note is required." confirmLabel="Reject" onCancel={() => setConfirm(null)} onConfirm={() => { setConfirm(null); submitStatus(); }} />
      <ConfirmationModal open={confirm === 'reopen'} title="Reopen complaint?" text="Wardens will be notified that the issue is not resolved." confirmLabel="Reopen" onCancel={() => setConfirm(null)} onConfirm={() => { setConfirm(null); act(() => api.post(`/api/complaints/${id}/reopen`), 'Complaint reopened'); }} />
    </div>
  );
}
