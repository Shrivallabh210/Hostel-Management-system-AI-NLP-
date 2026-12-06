import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../api/client';

export function validateLogin({ email, password }) {
  const e = {};
  if (!email.trim()) e.email = 'Email is required';
  else if (!/^\S+@\S+\.\S+$/.test(email)) e.email = 'Enter a valid email address';
  if (!password) e.password = 'Password is required';
  return e;
}

export default function Login() {
  const { login, user, expired } = useAuth();
  const nav = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/" replace />;

  const submit = async (ev) => {
    ev.preventDefault();
    const e = validateLogin(form);
    setErrors(e);
    if (Object.keys(e).length) return;
    setBusy(true); setServerError('');
    try { await login(form.email, form.password); nav('/'); }
    catch (err) { setServerError(errorMessage(err, 'Login failed')); }
    finally { setBusy(false); }
  };

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={submit} noValidate>
        <div className="brand big">🏨 HostelEase <span className="grad">AI</span></div>
        <p className="muted">Smart hostel complaint management</p>
        {expired && <div className="alert alert-warn">Your session expired. Please sign in again.</div>}
        {serverError && <div className="alert alert-danger" role="alert">{serverError}</div>}
        <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} autoComplete="username" /></label>
        {errors.email && <div className="field-error">{errors.email}</div>}
        <label>Password<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} autoComplete="current-password" /></label>
        {errors.password && <div className="field-error">{errors.password}</div>}
        <button className="btn block" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
        <div className="row between small"><Link to="/forgot-password">Forgot password?</Link><Link to="/register">Create student account</Link></div>
      </form>
    </div>
  );
}
