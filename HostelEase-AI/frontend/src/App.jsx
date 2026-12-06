import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from './routes/ProtectedRoute';
import AppLayout from './layouts/AppLayout';
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import Dashboard from './pages/Dashboard';
import SubmitComplaint from './pages/SubmitComplaint';
import ComplaintList from './pages/ComplaintList';
import ComplaintDetails from './pages/ComplaintDetails';
import AiAnalysis from './pages/AiAnalysis';
import Notifications from './pages/Notifications';
import Announcements from './pages/Announcements';
import Profile from './pages/Profile';
import Help from './pages/Help';
import Analytics from './pages/Analytics';
import AdminUsers from './pages/admin/AdminUsers';
import AdminHostels from './pages/admin/AdminHostels';
import AuditLogs from './pages/admin/AuditLogs';

const STAFF = ['WARDEN', 'ADMIN'];

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
        <Route index element={<Dashboard />} />
        <Route path="complaints" element={<ComplaintList />} />
        <Route path="complaints/new" element={<ProtectedRoute roles={['STUDENT']}><SubmitComplaint /></ProtectedRoute>} />
        <Route path="complaints/priority" element={<ProtectedRoute roles={STAFF}><ComplaintList priorities={['CRITICAL', 'HIGH']} title="High-priority complaints" /></ProtectedRoute>} />
        <Route path="complaints/:id" element={<ComplaintDetails />} />
        <Route path="ai-analysis" element={<AiAnalysis />} />
        <Route path="analytics" element={<ProtectedRoute roles={STAFF}><Analytics /></ProtectedRoute>} />
        <Route path="notifications" element={<Notifications />} />
        <Route path="announcements" element={<Announcements />} />
        <Route path="profile" element={<Profile />} />
        <Route path="help" element={<Help />} />
        <Route path="admin/users" element={<ProtectedRoute roles={['ADMIN']}><AdminUsers /></ProtectedRoute>} />
        <Route path="admin/hostels" element={<ProtectedRoute roles={['ADMIN']}><AdminHostels /></ProtectedRoute>} />
        <Route path="admin/audit" element={<ProtectedRoute roles={['ADMIN']}><AuditLogs /></ProtectedRoute>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
