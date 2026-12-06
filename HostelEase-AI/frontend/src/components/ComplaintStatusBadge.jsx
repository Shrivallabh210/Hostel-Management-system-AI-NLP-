import { label } from '../utils/format';
export default function ComplaintStatusBadge({ status }) {
  return <span className={`badge badge-${status}`}>{label(status)}</span>;
}
export function PriorityBadge({ priority }) {
  return <span className={`badge prio-${priority}`}>{priority}</span>;
}
