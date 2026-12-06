import { useState } from 'react';

const VOWELS = ['अ', 'आ', 'इ', 'ई', 'उ', 'ऊ', 'ऋ', 'ए', 'ऐ', 'ओ', 'औ', 'अं', 'अः', 'ऑ'];
const MATRAS = ['ा', 'ि', 'ी', 'ु', 'ू', 'ृ', 'े', 'ै', 'ो', 'ौ', 'ं', 'ः', 'ँ', '्', '़', 'ॉ'];
const CONSONANTS = [
  'क', 'ख', 'ग', 'घ', 'ङ', 'च', 'छ', 'ज', 'झ', 'ञ', 'ट', 'ठ', 'ड', 'ढ', 'ण', 'त', 'थ', 'द', 'ध', 'न',
  'प', 'फ', 'ब', 'भ', 'म', 'य', 'र', 'ल', 'व', 'श', 'ष', 'स', 'ह', 'ळ', 'क्ष', 'त्र', 'ज्ञ', 'श्र', 'ड़', 'ढ़',
];
const DIGITS = ['०', '१', '२', '३', '४', '५', '६', '७', '८', '९', '।', ',', '.', '?', '!'];

const TABS = [
  { id: 'consonants', label: 'व्यंजन', keys: CONSONANTS },
  { id: 'vowels', label: 'स्वर', keys: VOWELS },
  { id: 'matras', label: 'मात्रा', keys: MATRAS },
  { id: 'digits', label: 'अंक', keys: DIGITS },
];

/**
 * On-screen Devanagari (Hindi / Marathi) keyboard. Keys are inserted into whichever
 * field the parent says is active. Mouse-down is cancelled so the text field keeps focus
 * and the caret position.
 */
export default function DevanagariKeyboard({ onKey, onBackspace, onClose, target }) {
  const [tab, setTab] = useState('consonants');
  const keys = TABS.find((t) => t.id === tab).keys;
  const keep = (e) => e.preventDefault();
  return (
    <div className="dev-kb" role="group" aria-label="Devanagari keyboard">
      <div className="dev-kb-head">
        <div className="dev-kb-tabs" role="tablist">
          {TABS.map((t) => (
            <button type="button" key={t.id} role="tab" aria-selected={tab === t.id} className={`dev-tab ${tab === t.id ? 'on' : ''}`}
              onMouseDown={keep} onClick={() => setTab(t.id)}>{t.label}</button>
          ))}
        </div>
        <span className="muted small">Typing into: <strong>{target === 'title' ? 'Title' : 'Description'}</strong></span>
        <button type="button" className="icon-btn" aria-label="Hide Devanagari keyboard" onMouseDown={keep} onClick={onClose}>✕</button>
      </div>
      <div className="dev-kb-keys">
        {keys.map((k) => (
          <button type="button" key={k} className="dev-key" onMouseDown={keep} onClick={() => onKey(k)}>
            {tab === 'matras' && k !== 'ं' && k !== 'ः' && k !== 'ँ' ? `\u25CC${k}` : k}
          </button>
        ))}
      </div>
      <div className="dev-kb-foot">
        <button type="button" className="dev-key wide" onMouseDown={keep} onClick={() => onKey(' ')}>space / स्पेस</button>
        <button type="button" className="dev-key" onMouseDown={keep} onClick={() => onKey('\u200C')} title="Zero-width non-joiner">ZWNJ</button>
        <button type="button" className="dev-key" onMouseDown={keep} onClick={onBackspace} aria-label="Backspace">⌫</button>
      </div>
    </div>
  );
}
