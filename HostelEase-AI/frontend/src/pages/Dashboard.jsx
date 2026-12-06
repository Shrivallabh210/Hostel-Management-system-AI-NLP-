import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import useFetch from '../hooks/useFetch';
import { BarChart, StatCard, SENTIMENT_COLORS, URGENCY_COLORS } from '../components/DashboardCharts';
import { LoadingSkeleton, ErrorState, EmptyState } from '../components/Feedback';
import ComplaintStatusBadge, { PriorityBadge } from '../components/ComplaintStatusBadge';

const ENDPOINT = { STUDENT: '/api/dashboard/student', WARDEN: '/api/dashboard/warden', ADMIN: '/api/dashboard/admin' };

export default function Dashboard() {
  const { user } = useAuth();
  const { data: d, loading, error, reload } = useFetch(ENDPOINT[user.role]);
  const staff = user.role !== 'STUDENT';
  if (loading) return <LoadingSkeleton rows={6} />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  return (
    <div>
      <div className="row between wrap">
        <div><h1>Welcome back, {user.fullName.split(' ')[0]} 👋</h1><p className="muted">{staff ? 'Overview of all hostel complaints' : `Room ${user.roomNumber || '—'} · your complaint overview`}</p></div>
        {!staff && <Link className="btn" to="/complaints/new">+ New complaint</Link>}
      </div>
      <div className="grid-4">
        <StatCard label="Total complaints" value={d.total} accent="#6366f1" />
        <StatCard label="Pending" value={d.pending} accent="#f59e0b" />
        <StatCard label="In progress" value={d.inProgress} accent="#22d3ee" />
        <StatCard label="Resolved" value={d.resolved} hint={`${d.resolutionRate}% resolution rate`} accent="#10b981" />
      </div>
      {staff && (
        <div className="grid-4">
          <StatCard label="Students" value={d.totalStudents} accent="#a855f7" />
          <StatCard label="Wardens" value={d.totalWardens} accent="#3b82f6" />
          <StatCard label="Open high/critical" value={d.highPriorityOpen} accent="#ef4444" />
          <StatCard label="Avg resolution (hours)" value={d.avgResolutionHours} hint={`${d.unassigned} unassigned`} accent="#14b8a6" />
        </div>
      )}
      <div className="grid-2">
        <BarChart title="Complaints by category" data={d.byCategory} />
        <BarChart title="Sentiment overview" data={d.sentimentDistribution} colors={SENTIMENT_COLORS} />
        {staff && <BarChart title="Urgency distribution" data={d.urgencyDistribution} colors={URGENCY_COLORS} />}
        {staff && <BarChart title="Monthly complaint trend" data={d.monthlyTrend} />}
        <BarChart title="Status breakdown" data={d.byStatus} />
        <div className="card">
          <h3>Recent complaint activity</h3>
          {d.recent.length === 0 ? <EmptyState icon="🗒️" title="No complaints yet" /> : d.recent.map((c) => (
            <Link key={c.id} to={`/complaints/${c.id}`} className="list-row"><span>{c.title}</span><span className="row gap"><PriorityBadge priority={c.priority} /><ComplaintStatusBadge status={c.status} /></span></Link>
          ))}
        </div>
        {d.announcements && (
          <div className="card"><h3>Recent announcements</h3>
            {d.announcements.map((a) => <div key={a.id} className="list-row col"><strong>{a.title}</strong><span className="muted small">{a.body}</span></div>)}
          </div>
        )}
      </div>
    </div>
  );
}
