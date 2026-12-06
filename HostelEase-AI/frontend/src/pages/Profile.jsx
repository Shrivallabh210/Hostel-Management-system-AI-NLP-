import { useAuth } from '../context/AuthContext';
export default function Profile() {
  const { user, logout } = useAuth();
  return (
    <div>
      <h1>Profile & settings</h1>
      <div className="card"><div className="row gap"><div className="avatar big">{user.fullName[0]}</div><div><h2>{user.fullName}</h2><div className="muted">{user.email}</div></div></div>
        <div className="grid-2 mt"><div><div className="muted small">Role</div>{user.role}</div><div><div className="muted small">Room</div>{user.roomNumber || '—'}</div></div>
        <p className="muted small mt">To change your password use “Forgot password?” on the sign-in page (local demo flow).</p>
        <button className="btn ghost" onClick={logout}>Log out</button></div>
    </div>
  );
}
