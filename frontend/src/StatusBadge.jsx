const tones = {
  APPROVED: 'success', ACCEPTED: 'success', CONFIRMED: 'success', PUBLISHED: 'success',
  PENDING: 'warning', OFFERED: 'warning', FOLLOW_UP_REQUIRED: 'warning',
  REJECTED: 'error', DECLINED: 'error',
}

export default function StatusBadge({ status }) {
  const label = status.toLowerCase().replaceAll('_', ' ')
  return <span className={`status-badge ${tones[status] ?? 'neutral'}`}>{label}</span>
}
