import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../api/client';

export default function Register() {
  const { register } = useAuth();
  const nav = useNavigate();
  const [f, setF] = useState({ fullName: '', email: '', password: '', roomNumber: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (ev) => {
    ev.preventDefault();
    const e = {};
    if (!f.fullName.trim()) e.fullName = 'Full name is required';
    if (!/^\S+@\S+\.\S+$/.test(f.email)) e.email = 'Enter a valid email address';
    if (f.password.length < 8) e.password = 'Password must be at least 8 characters';
    setErrors(e);
    if (Object.keys(e).length) return;
    try { await register({ ...f, roomNumber: f.roomNumber || null }); nav('/'); }
    catch (err) { setServerError(errorMessage(err, 'Registration failed')); }
  };
  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={submit} noValidate>
        <div className="brand big">Create your account</div>
        <p className="muted">Student registration. Wardens and admins are created by an administrator.</p>
        {serverError && <div className="alert alert-danger" role="alert">{serverError}</div>}
        <label>Full name<input value={f.fullName} onChange={set('fullName')} /></label>{errors.fullName && <div className="field-error">{errors.fullName}</div>}
        <label>Email<input type="email" value={f.email} onChange={set('email')} /></label>{errors.email && <div className="field-error">{errors.email}</div>}
        <label>Room number (optional)<input value={f.roomNumber} onChange={set('roomNumber')} /></label>
        <label>Password<input type="password" value={f.password} onChange={set('password')} autoComplete="new-password" /></label>{errors.password && <div className="field-error">{errors.password}</div>}
        <button className="btn block">Register</button>
        <div className="small">Already registered? <Link to="/login">Sign in</Link></div>
      </form>
    </div>
  );
}
