export const MOODS = [
  { label: 'Very Negative', emoji: '😡' },
  { label: 'Negative', emoji: '😟' },
  { label: 'Neutral', emoji: '😐' },
  { label: 'Positive', emoji: '🙂' },
  { label: 'Very Positive', emoji: '😄' },
];
// Extra emoji, all understood by the backend sentiment engine.
export const MORE_EMOJI = ['🤬', '😠', '😤', '😢', '😭', '😩', '😞', '👎', '🤢', '👍', '😊', '😍', '🙏', '❤️'];

/** Insert `text` into `value` at the selection, honouring maxLength. Returns { value, cursor }. */
export function insertAt(value, start, end, text, maxLength) {
  const s = Math.min(start ?? value.length, value.length);
  const e = Math.min(end ?? s, value.length);
  let next = value.slice(0, s) + text + value.slice(e);
  if (maxLength && next.length > maxLength) return { value, cursor: s };
  return { value: next, cursor: s + text.length };
}

/** Backspace: delete the selection, or one whole character (handles emoji/surrogate pairs and matras). */
export function backspaceAt(value, start, end) {
  const s = start ?? value.length, e = end ?? s;
  if (s !== e) return { value: value.slice(0, s) + value.slice(e), cursor: s };
  if (s === 0) return { value, cursor: 0 };
  const chars = Array.from(value.slice(0, s));
  const removed = chars.pop();
  return { value: chars.join('') + value.slice(s), cursor: s - removed.length };
}
