import { useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errorMessage } from '../api/client';

/** Local demo flow: with APP_DEMO_MODE=true the backend returns the reset token in the response (no email server). */
export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [token, setToken] = useState('');
  const [pw, setPw] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [step, setStep] = useState(1);

  const request = async (e) => {
    e.preventDefault(); setErr('');
    try {
      const { data } = await api.post('/api/auth/forgot-password', { email });
      setMsg(data.message); if (data.demoResetToken) setToken(data.demoResetToken); setStep(2);
    } catch (x) { setErr(errorMessage(x)); }
  };
  const reset = async (e) => {
    e.preventDefault(); setErr('');
    try { await api.post('/api/auth/reset-password', { token, newPassword: pw }); setMsg('Password updated. You can sign in now.'); setStep(3); }
    catch (x) { setErr(errorMessage(x)); }
  };
  return (
    <div className="auth-page">
      <div className="card auth-card">
        <div className="brand big">Reset password</div>
        {err && <div className="alert alert-danger" role="alert">{err}</div>}
        {msg && <div className="alert alert-ok">{msg}</div>}
        {step === 1 && <form onSubmit={request}><label>Account email<input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></label><button className="btn block">Generate reset token</button></form>}
        {step === 2 && <form onSubmit={reset}>
          <p className="muted small">Demo mode: no email is sent. If the backend runs with APP_DEMO_MODE=true the token is filled in for you; otherwise ask your administrator.</p>
          <label>Reset token<input required value={token} onChange={(e) => setToken(e.target.value)} /></label>
          <label>New password<input type="password" minLength={8} required value={pw} onChange={(e) => setPw(e.target.value)} /></label>
          <button className="btn block">Set new password</button></form>}
        <Link to="/login" className="small">← Back to sign in</Link>
      </div>
    </div>
  );
}
