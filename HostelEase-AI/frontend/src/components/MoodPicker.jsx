import { MOODS, MORE_EMOJI } from '../utils/emoji';

/**
 * Lets the user express how they feel with emoji instead of (or in addition to) sentiment words.
 * Clicking an emoji inserts it at the cursor of the field being edited; the backend NLP engine
 * scores the emoji exactly like sentiment words.
 */
export default function MoodPicker({ onPick }) {
  return (
    <div className="mood-picker" role="group" aria-label="Add a mood emoji">
      <div className="muted small">How do you feel about this? Tap an emoji — no sentiment words needed.</div>
      <div className="mood-row">
        {MOODS.map((m) => (
          <button type="button" key={m.label} className="mood-btn" title={m.label} aria-label={`Insert ${m.label} emoji`}
            onMouseDown={(e) => e.preventDefault()} onClick={() => onPick(m.emoji)}>
            <span className="mood-btn-emoji">{m.emoji}</span><span className="mood-btn-label">{m.label}</span>
          </button>
        ))}
      </div>
      <div className="mood-more">
        {MORE_EMOJI.map((e) => (
          <button type="button" key={e} className="emoji-btn" aria-label={`Insert ${e}`}
            onMouseDown={(ev) => ev.preventDefault()} onClick={() => onPick(e)}>{e}</button>
        ))}
      </div>
    </div>
  );
}
