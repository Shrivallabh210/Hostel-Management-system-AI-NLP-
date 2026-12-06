import { useEffect, useRef, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../api/client';
import ScrollToTop from '../components/ScrollToTop';
import ScrollToTopButton from '../components/ScrollToTopButton';
import { fmtDate } from '../utils/format';

const NAV = {
  STUDENT: [['/', '🏠', 'Dashboard'], ['/complaints/new', '✍️', 'Submit complaint'], ['/complaints', '📋', 'My complaints'],
    ['/ai-analysis', '🧠', 'AI sentiment'], ['/announcements', '📢', 'Announcements'], ['/notifications', '🔔', 'Notifications'],
    ['/profile', '👤', 'Profile'], ['/help', '❓', 'Help & About']],
  WARDEN: [['/', '🏠', 'Dashboard'], ['/complaints', '📋', 'All complaints'], ['/complaints/priority', '🚨', 'High priority'],
    ['/analytics', '📊', 'Sentiment analytics'], ['/ai-analysis', '🧠', 'AI sentiment'], ['/announcements', '📢', 'Announcements'],
    ['/notifications', '🔔', 'Notifications'], ['/profile', '👤', 'Profile']],
  ADMIN: [['/', '🏠', 'Dashboard'], ['/complaints', '📋', 'Complaints'], ['/complaints/priority', '🚨', 'High priority'],
    ['/analytics', '📊', 'Analytics'], ['/admin/users', '👥', 'Users'], ['/admin/hostels', '🏢', 'Hostels'],
    ['/announcements', '📢', 'Announcements'], ['/admin/audit', '🧾', 'Audit logs'], ['/notifications', '🔔', 'Notifications'], ['/profile', '👤', 'Profile']],
};

function NotificationDropdown() {
  const [items, setItems] = useState([]);
  const [open, setOpen] = useState(false);
  const nav = useNavigate();
  const load = () => api.get('/api/notifications').then((r) => setItems(r.data)).catch(() => {});
  useEffect(() => { load(); const t = setInterval(load, 30000); return () => clearInterval(t); }, []);
  const unread = items.filter((n) => !n.read).length;
  const click = async (n) => {
    if (!n.read) await api.patch(`/api/notifications/${n.id}/read`).catch(() => {});
    setOpen(false); load();
    if (n.complaintId) nav(`/complaints/${n.complaintId}`);
  };
  return (
    <div className="dropdown">
      <button className="icon-btn" aria-label={`Notifications, ${unread} unread`} onClick={() => { setOpen(!open); load(); }}>🔔{unread > 0 && <span className="count">{unread}</span>}</button>
      {open && (
        <div className="dropdown-menu card">
          <div className="row between"><strong>Notifications</strong><Link to="/notifications" onClick={() => setOpen(false)} className="small">View all</Link></div>
          {items.length === 0 && <p className="muted">You're all caught up.</p>}
          {items.slice(0, 6).map((n) => (
            <button key={n.id} className={`dd-item ${n.read ? '' : 'unread'}`} onClick={() => click(n)}>
              <span>{n.message}</span><span className="muted small">{fmtDate(n.createdAt)}</span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

function ProfileDropdown() {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const ref = useRef();
  useEffect(() => {
    const h = (e) => { if (ref.current && !ref.current.contains(e.target)) setOpen(false); };
    document.addEventListener('mousedown', h);
    return () => document.removeEventListener('mousedown', h);
  }, []);
  return (
    <div className="dropdown" ref={ref}>
      <button className="avatar" aria-label="Profile menu" aria-expanded={open} onClick={() => setOpen(!open)}>{user.fullName[0]?.toUpperCase()}</button>
      {open && (
        <div className="dropdown-menu card">
          <div><strong>{user.fullName}</strong><div className="muted small">{user.email} · {user.role}</div></div>
          <Link to="/profile" className="dd-item" onClick={() => setOpen(false)}>Profile & settings</Link>
          <button className="dd-item" onClick={logout}>Log out</button>
        </div>
      )}
    </div>
  );
}

export default function AppLayout() {
  const { user } = useAuth();
  const [menu, setMenu] = useState(false);
  const loc = useLocation();
  useEffect(() => setMenu(false), [loc.pathname]);
  return (
    <div className="shell">
      <ScrollToTop />
      <aside className={`sidebar ${menu ? 'open' : ''}`}>
        <Link to="/" className="brand">🏨 HostelEase <span className="grad">AI</span></Link>
        <nav>
          {NAV[user.role].map(([to, icon, text]) => (
            <NavLink key={to} to={to} end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}><span>{icon}</span>{text}</NavLink>
          ))}
        </nav>
      </aside>
      <div className="main">
        <header className="topbar">
          <button className="icon-btn menu-btn" aria-label="Toggle menu" onClick={() => setMenu(!menu)}>☰</button>
          <div className="topbar-title muted">Signed in as <strong>{user.role.toLowerCase()}</strong></div>
          <div className="row gap"><NotificationDropdown /><ProfileDropdown /></div>
        </header>
        <main className="content page-enter" key={loc.pathname}><Outlet /></main>
      </div>
      <ScrollToTopButton />
    </div>
  );
}
