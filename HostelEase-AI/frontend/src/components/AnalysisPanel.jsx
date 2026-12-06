import SentimentMeter from './SentimentMeter';
import { PriorityBadge } from './ComplaintStatusBadge';

/** Explainable NLP result. Honest about the rule-based method; shows no confidence value. */
export default function AnalysisPanel({ a }) {
  if (!a) return null;
  return (
    <div className="card analysis">
      <h3>AI analysis</h3>
      <SentimentMeter score={a.sentimentScore} label={a.sentimentLabel} emoji={a.moodEmoji} />
      <div className="grid-2 mt">
        <div><div className="muted small">Suggested category</div><strong>{a.category}</strong></div>
        <div><div className="muted small">Suggested urgency</div><PriorityBadge priority={a.urgency} /></div>
      </div>
      {a.hazardDetected && <div className="alert alert-danger mt">⚠️ Potential safety hazard or loss of an essential service detected. Staff should review this promptly.</div>}
      <p className="muted mt">{a.explanation}</p>
      {a.signals?.length > 0 && (<><div className="muted small">Signals that contributed</div><div className="chips">{a.signals.map((s, i) => <span className="chip" key={i}>{s}</span>)}</div></>)}
      <div className="muted small mt">Detected language: <strong>{a.languageName || 'English'}</strong> (heuristic)</div>
      <div className="muted small">Model: {a.modelName} v{a.modelVersion} ({a.method}; not a trained ML model)</div>
    </div>
  );
}
