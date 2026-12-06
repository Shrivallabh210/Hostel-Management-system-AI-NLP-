import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errorMessage } from '../api/client';
import { CATEGORIES, PRIORITIES } from '../utils/format';
import { useToast } from '../context/ToastContext';
import { useAuth } from '../context/AuthContext';
import AnalysisPanel from '../components/AnalysisPanel';
import MoodPicker from '../components/MoodPicker';
import DevanagariKeyboard from '../components/DevanagariKeyboard';
import { insertAt, backspaceAt } from '../utils/emoji';

const MAX = 2000;

export function validateComplaint(f) {
  const e = {};
  if (!f.title.trim()) e.title = 'Title is required';
  else if (f.title.length > 150) e.title = 'Title must be at most 150 characters';
  if (f.description.trim().length < 10) e.description = 'Please describe the problem in at least 10 characters';
  if (!f.hostelBuilding.trim()) e.hostelBuilding = 'Hostel building is required';
  if (!f.roomNumber.trim()) e.roomNumber = 'Room number is required';
  return e;
}

export default function SubmitComplaint() {
  const { user } = useAuth();
  const toast = useToast();
  const nav = useNavigate();
  const [f, setF] = useState({ title: '', description: '', category: 'Other', hostelBuilding: '', roomNumber: user.roomNumber || '', priority: 'MEDIUM', anonymous: false });
  const [errors, setErrors] = useState({});
  const [analysis, setAnalysis] = useState(null);
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(null);
  const [hostels, setHostels] = useState([]);
  const [showKb, setShowKb] = useState(false);
  const [activeField, setActiveField] = useState('description'); // field that keyboard / emoji go into
  const refs = { title: useRef(null), description: useRef(null) };
  const limits = { title: 150, description: MAX };
  const set = (k) => (e) => setF({ ...f, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  // Apply an edit (insert / backspace) to the active field at its caret position, then restore the caret.
  const edit = (fn) => {
    const el = refs[activeField].current;
    const cur = f[activeField];
    const { value, cursor } = fn(cur, el ? el.selectionStart : cur.length, el ? el.selectionEnd : cur.length);
    setF((prev) => ({ ...prev, [activeField]: value }));
    requestAnimationFrame(() => { if (el) { el.focus(); el.setSelectionRange(cursor, cursor); } });
  };
  const typeText = (text) => edit((v, s, e) => insertAt(v, s, e, text, limits[activeField]));
  const backspace = () => edit((v, s, e) => backspaceAt(v, s, e));

  useEffect(() => { api.get('/api/hostels').then((r) => setHostels(r.data)).catch(() => {}); }, []);

  // live NLP analysis, debounced
  useEffect(() => {
    const text = `${f.title}. ${f.description}`;
    if (f.description.trim().length < 10) { setAnalysis(null); return; }
    const t = setTimeout(() => {
      api.post('/api/ai/analyze', { text }).then((r) => setAnalysis(r.data)).catch(() => setAnalysis(null));
    }, 600);
    return () => clearTimeout(t);
  }, [f.title, f.description]);

  const submit = async (ev) => {
    ev.preventDefault();
    const e = validateComplaint(f);
    setErrors(e);
    if (Object.keys(e).length) return;
    setBusy(true);
    try { const { data } = await api.post('/api/complaints', f); setDone(data); toast('Complaint submitted', 'success'); }
    catch (x) { toast(errorMessage(x, 'Could not submit complaint'), 'error'); }
    finally { setBusy(false); }
  };

  if (done) return (
    <div className="card center-card">
      <div className="empty-icon">✅</div><h2>Complaint submitted</h2>
      <p>Your reference number is <strong>{done.reference}</strong></p>
      <AnalysisPanel a={done.analysis} />
      <p className="muted small">Final priority: {done.priority} (the higher of your choice and the rule-based suggestion).</p>
      <div className="row center gap"><Link className="btn" to={`/complaints/${done.id}`}>Track complaint</Link><Link className="btn ghost" to="/complaints">My complaints</Link></div>
    </div>
  );

  const suggestionDiffers = analysis && analysis.category !== f.category;
  return (
    <div>
      <h1>Submit a complaint</h1>
      <div className="grid-2 align-start">
        <form className="card" onSubmit={submit} noValidate>
          <label>Title<input ref={refs.title} value={f.title} maxLength={150} onFocus={() => setActiveField('title')} onChange={set('title')} /></label>{errors.title && <div className="field-error">{errors.title}</div>}
          <label>Description<textarea ref={refs.description} rows={6} value={f.description} maxLength={MAX} onFocus={() => setActiveField('description')} onChange={set('description')} /></label>
          <div className="muted small right">{f.description.length} / {MAX}</div>
          <div className="row gap wrap-row">
            <button type="button" className={`btn ghost small-btn ${showKb ? 'on' : ''}`} aria-pressed={showKb} onClick={() => setShowKb((v) => !v)}>
              ⌨ {showKb ? 'Hide' : 'Show'} Devanagari keyboard (देवनागरी)
            </button>
          </div>
          {showKb && <DevanagariKeyboard target={activeField} onKey={typeText} onBackspace={backspace} onClose={() => setShowKb(false)} />}
          <MoodPicker onPick={typeText} />
          {errors.description && <div className="field-error">{errors.description}</div>}
          <div className="grid-2">
            <label>Category<select value={f.category} onChange={set('category')}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select></label>
            <label>Priority<select value={f.priority} onChange={set('priority')}>{PRIORITIES.map((c) => <option key={c}>{c}</option>)}</select></label>
            <label>Hostel building
              <input list="hostel-list" value={f.hostelBuilding} onChange={set('hostelBuilding')} />
              <datalist id="hostel-list">{hostels.map((h) => <option key={h.id} value={h.name} />)}</datalist>
            </label>
            <label>Room number<input value={f.roomNumber} onChange={set('roomNumber')} /></label>
          </div>
          {errors.hostelBuilding && <div className="field-error">{errors.hostelBuilding}</div>}
          {errors.roomNumber && <div className="field-error">{errors.roomNumber}</div>}
          <label className="check"><input type="checkbox" checked={f.anonymous} onChange={set('anonymous')} /> Report anonymously (hidden from wardens; the system and administrators can still see who submitted it)</label>
          <p className="muted small">File attachments are not implemented in this version.</p>
          <div className="row end gap"><button type="button" className="btn ghost" onClick={() => nav('/complaints')}>Cancel</button><button className="btn" disabled={busy}>{busy ? 'Submitting…' : 'Submit complaint'}</button></div>
        </form>
        <div>
          {analysis ? (
            <>
              <AnalysisPanel a={analysis} />
              {suggestionDiffers && <button className="btn ghost block mt" onClick={() => setF({ ...f, category: analysis.category })}>Use suggested category: {analysis.category}</button>}
            </>
          ) : <div className="card muted">Start describing the problem (10+ characters). A live AI analysis of tone, category and urgency will appear here.</div>}
        </div>
      </div>
    </div>
  );
}
