import { render, screen, fireEvent, act, waitFor } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { vi } from 'vitest';
import SentimentMeter from '../components/SentimentMeter';
import ScrollToTopButton from '../components/ScrollToTopButton';
import ProtectedRoute from '../routes/ProtectedRoute';
import { validateLogin } from '../pages/Login';
import { validateComplaint } from '../pages/SubmitComplaint';

vi.mock('../context/AuthContext', () => ({ useAuth: vi.fn() }));
vi.mock('../api/client', () => ({ default: { get: vi.fn() }, errorMessage: (e) => String(e) }));
import { useAuth } from '../context/AuthContext';
import api from '../api/client';

describe('SentimentMeter', () => {
  it('shows score, label and emoji', () => {
    render(<SentimentMeter score={27} label="Negative" emoji="😟" />);
    expect(screen.getByTestId('score')).toHaveTextContent('27');
    expect(screen.getByText('Negative')).toBeInTheDocument();
    expect(screen.getByRole('img', { name: 'Negative' })).toHaveTextContent('😟');
    expect(screen.getByRole('meter')).toHaveAttribute('aria-valuenow', '27');
  });
  it('renders nothing without a score', () => {
    const { container } = render(<SentimentMeter />);
    expect(container).toBeEmptyDOMElement();
  });
});

describe('ScrollToTopButton', () => {
  it('appears after scrolling and scrolls to top on click', () => {
    window.scrollTo = vi.fn();
    render(<ScrollToTopButton />);
    expect(screen.queryByRole('button', { name: /scroll to top/i })).toBeNull();
    act(() => { window.scrollY = 500; window.dispatchEvent(new Event('scroll')); });
    const btn = screen.getByRole('button', { name: /scroll to top/i });
    fireEvent.click(btn);
    expect(window.scrollTo).toHaveBeenCalledWith(expect.objectContaining({ top: 0 }));
    act(() => { window.scrollY = 0; window.dispatchEvent(new Event('scroll')); });
    expect(screen.queryByRole('button', { name: /scroll to top/i })).toBeNull();
  });
});

describe('ProtectedRoute', () => {
  const tree = (roles) => (
    <MemoryRouter initialEntries={['/secret']}>
      <Routes>
        <Route path="/login" element={<div>login page</div>} />
        <Route path="/" element={<div>home</div>} />
        <Route path="/secret" element={<ProtectedRoute roles={roles}><div>secret</div></ProtectedRoute>} />
      </Routes>
    </MemoryRouter>
  );
  it('redirects anonymous users to login', () => {
    useAuth.mockReturnValue({ user: null, loading: false });
    render(tree());
    expect(screen.getByText('login page')).toBeInTheDocument();
  });
  it('allows a matching role', () => {
    useAuth.mockReturnValue({ user: { role: 'ADMIN' }, loading: false });
    render(tree(['ADMIN']));
    expect(screen.getByText('secret')).toBeInTheDocument();
  });
  it('sends a wrong role home', () => {
    useAuth.mockReturnValue({ user: { role: 'STUDENT' }, loading: false });
    render(tree(['ADMIN']));
    expect(screen.getByText('home')).toBeInTheDocument();
  });
});

describe('form validation', () => {
  it('login requires valid email and password', () => {
    expect(validateLogin({ email: '', password: '' })).toEqual({ email: 'Email is required', password: 'Password is required' });
    expect(validateLogin({ email: 'bad', password: 'x' }).email).toMatch(/valid/);
    expect(validateLogin({ email: 'a@b.co', password: 'x' })).toEqual({});
  });
  it('complaint form requires fields and 10+ chars description', () => {
    const e = validateComplaint({ title: '', description: 'short', hostelBuilding: '', roomNumber: '' });
    expect(Object.keys(e).sort()).toEqual(['description', 'hostelBuilding', 'roomNumber', 'title']);
    expect(validateComplaint({ title: 't', description: 'long enough text', hostelBuilding: 'A', roomNumber: '1' })).toEqual({});
  });
});

describe('ComplaintList filtering', () => {
  it('sends the selected filters to the API', async () => {
    const { default: ComplaintList } = await import('../pages/ComplaintList');
    useAuth.mockReturnValue({ user: { role: 'WARDEN' } });
    api.get.mockResolvedValue({ data: { content: [], totalPages: 0, totalElements: 0 } });
    render(<MemoryRouter><ComplaintList /></MemoryRouter>);
    await waitFor(() => expect(api.get).toHaveBeenCalled());
    fireEvent.change(screen.getByLabelText('Status'), { target: { value: 'RESOLVED' } });
    await waitFor(() => expect(api.get).toHaveBeenLastCalledWith('/api/complaints', { params: expect.objectContaining({ status: 'RESOLVED', page: 0 }) }));
    expect(await screen.findByText('No complaints found')).toBeInTheDocument();
  });
});
