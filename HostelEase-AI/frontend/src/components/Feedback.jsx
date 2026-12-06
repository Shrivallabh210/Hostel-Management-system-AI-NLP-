export function LoadingSkeleton({ rows = 4 }) {
  return <div className="skeleton-list" aria-busy="true" aria-label="Loading">{Array.from({ length: rows }).map((_, i) => <div key={i} className="skeleton" />)}</div>;
}
export function EmptyState({ icon = '📭', title, text, action }) {
  return <div className="empty"><div className="empty-icon">{icon}</div><h3>{title}</h3>{text && <p className="muted">{text}</p>}{action}</div>;
}
export function ErrorState({ message, onRetry }) {
  return <div className="empty"><div className="empty-icon">⚠️</div><h3>Could not load data</h3><p className="muted">{message}</p>{onRetry && <button className="btn" onClick={onRetry}>Retry</button>}</div>;
}
export function ConfirmationModal({ open, title, text, confirmLabel = 'Confirm', onConfirm, onCancel }) {
  if (!open) return null;
  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label={title}>
      <div className="modal card">
        <h3>{title}</h3><p className="muted">{text}</p>
        <div className="row end"><button className="btn ghost" onClick={onCancel}>Cancel</button><button className="btn" onClick={onConfirm}>{confirmLabel}</button></div>
      </div>
    </div>
  );
}
