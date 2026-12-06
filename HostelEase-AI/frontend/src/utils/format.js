export const CATEGORIES = ['Food and mess', 'Water supply', 'Electricity', 'Wi-Fi and internet', 'Room maintenance',
  'Cleanliness', 'Washroom and sanitation', 'Security', 'Noise', 'Other'];
export const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
export const STATUSES = ['SUBMITTED', 'ACKNOWLEDGED', 'IN_PROGRESS', 'RESOLVED', 'REJECTED', 'REOPENED'];

// Mirrors the backend rules for UI hints only. The server is the authority.
export const NEXT_STATUS = {
  SUBMITTED: ['ACKNOWLEDGED', 'REJECTED'],
  ACKNOWLEDGED: ['IN_PROGRESS', 'REJECTED'],
  IN_PROGRESS: ['RESOLVED', 'REJECTED'],
  RESOLVED: [],
  REJECTED: [],
  REOPENED: ['ACKNOWLEDGED', 'IN_PROGRESS', 'REJECTED'],
};

export const fmtDate = (d) => (d ? new Date(d).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' }) : '—');
export const label = (s) => (s || '').replace(/_/g, ' ').toLowerCase().replace(/^\w/, (c) => c.toUpperCase());

export function sentimentColor(score) {
  if (score < 20) return '#ef4444';
  if (score < 40) return '#f97316';
  if (score < 60) return '#eab308';
  if (score < 80) return '#22c55e';
  return '#10b981';
}
export const EMOJI = { 'Very Negative': '😡', Negative: '😟', Neutral: '😐', Positive: '🙂', 'Very Positive': '😄' };
