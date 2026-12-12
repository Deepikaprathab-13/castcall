const LABELS = {
  SUBMITTED: 'Submitted',
  SHORTLISTED: 'Shortlisted',
  AUDITION_SCHEDULED: 'Audition scheduled',
  SELECTED: 'Selected',
  REJECTED: 'Rejected',
}

export const STATUSES = Object.keys(LABELS)

export function statusLabel(status) {
  return LABELS[status] || status
}

export default function StatusBadge({ status }) {
  const cssName = status.toLowerCase().replace(/_/g, '-')
  return <span className={`badge badge-${cssName}`}>{statusLabel(status)}</span>
}
