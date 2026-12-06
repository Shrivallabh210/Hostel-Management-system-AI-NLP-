import { EMOJI } from '../utils/format';
export default function MoodEmoji({ label, emoji, size = 28 }) {
  return <span className="mood" style={{ fontSize: size }} role="img" aria-label={label}>{emoji || EMOJI[label] || '😐'}</span>;
}
