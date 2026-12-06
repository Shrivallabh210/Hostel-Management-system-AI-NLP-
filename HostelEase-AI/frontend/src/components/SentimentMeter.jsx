import { useEffect, useState } from 'react';
import { sentimentColor } from '../utils/format';
import MoodEmoji from './MoodEmoji';

/** Animated 0-100 meter. Scale: 0-19 Very Negative ... 80-100 Very Positive. */
export default function SentimentMeter({ score, label, emoji }) {
  const [shown, setShown] = useState(0);
  useEffect(() => {
    const t = requestAnimationFrame(() => setShown(score ?? 0));
    return () => cancelAnimationFrame(t);
  }, [score]);
  if (score == null) return null;
  const color = sentimentColor(score);
  return (
    <div className="meter-wrap">
      <div className="meter-head">
        <MoodEmoji label={label} emoji={emoji} size={42} />
        <div>
          <div className="meter-label" style={{ color }}>{label}</div>
          <div className="muted">Sentiment score: <strong data-testid="score">{score}</strong> / 100</div>
        </div>
      </div>
      <div className="meter" role="meter" aria-valuemin={0} aria-valuemax={100} aria-valuenow={score} aria-label="Sentiment score">
        <div className="meter-fill" style={{ width: `${shown}%`, background: color }} />
      </div>
      <div className="meter-scale"><span>Very negative</span><span>Neutral</span><span>Very positive</span></div>
    </div>
  );
}
