import { useState } from 'react';
import api, { errorMessage } from '../api/client';
import AnalysisPanel from '../components/AnalysisPanel';
import { useToast } from '../context/ToastContext';

const EXAMPLES = ['The electricity in my room has been disconnected since last night.', 'There are sparks from the socket and an exposed wire.', 'Thank you, the wifi is working great now.',
  'मेरे कमरे में बिजली नहीं है कल रात से।', 'माझ्या खोलीत वायरमधून ठिणग्या येत आहेत.', 'paani nahi aahe kal se'];

export default function AiAnalysis() {
  const toast = useToast();
  const [text, setText] = useState('');
  const [res, setRes] = useState(null);
  const run = async () => {
    try { const { data } = await api.post('/api/ai/analyze', { text }); setRes(data); } catch (e) { toast(errorMessage(e), 'error'); }
  };
  return (
    <div>
      <h1>AI sentiment analysis</h1>
      <p className="muted">Try the Java NLP engine on English, Hindi or Marathi text (Devanagari or romanized). Nothing is saved from this page.</p>
      <div className="grid-2 align-start">
        <div className="card">
          <textarea rows={7} aria-label="Text to analyze" value={text} onChange={(e) => setText(e.target.value)} placeholder="Type or paste a complaint…" />
          <div className="chips">{EXAMPLES.map((x) => <button key={x} className="chip btn-chip" onClick={() => setText(x)}>{x.length > 38 ? x.slice(0, 38) + '…' : x}</button>)}</div>
          <button className="btn mt" disabled={text.trim().length < 3} onClick={run}>Analyze</button>
        </div>
        {res ? <AnalysisPanel a={res} /> : <div className="card muted">Results appear here.</div>}
      </div>
    </div>
  );
}
