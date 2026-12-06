import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { insertAt, backspaceAt } from '../utils/emoji';
import MoodPicker from '../components/MoodPicker';
import DevanagariKeyboard from '../components/DevanagariKeyboard';

describe('text insertion helpers', () => {
  it('inserts at the caret and replaces a selection', () => {
    expect(insertAt('hello world', 5, 5, '😡')).toEqual({ value: 'hello😡 world', cursor: 7 });
    expect(insertAt('abcdef', 1, 3, 'X')).toEqual({ value: 'aXdef', cursor: 2 });
  });
  it('respects maxLength', () => {
    expect(insertAt('abc', 3, 3, 'd', 3).value).toBe('abc');
  });
  it('backspace removes a whole emoji (surrogate pair)', () => {
    expect(backspaceAt('ab😡', 4, 4)).toEqual({ value: 'ab', cursor: 2 });
  });
});

describe('MoodPicker', () => {
  it('reports the chosen emoji', () => {
    const onPick = vi.fn();
    render(<MoodPicker onPick={onPick} />);
    fireEvent.click(screen.getByLabelText('Insert Very Negative emoji'));
    expect(onPick).toHaveBeenCalledWith('😡');
  });
});

describe('DevanagariKeyboard', () => {
  it('types consonants and switches tabs', () => {
    const onKey = vi.fn(); const onBackspace = vi.fn();
    render(<DevanagariKeyboard onKey={onKey} onBackspace={onBackspace} onClose={() => {}} target="description" />);
    fireEvent.click(screen.getByText('क'));
    expect(onKey).toHaveBeenCalledWith('क');
    fireEvent.click(screen.getByText('स्वर'));
    fireEvent.click(screen.getByText('आ'));
    expect(onKey).toHaveBeenLastCalledWith('आ');
    fireEvent.click(screen.getByLabelText('Backspace'));
    expect(onBackspace).toHaveBeenCalled();
  });
});
