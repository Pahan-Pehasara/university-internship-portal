export const workModes = { ONSITE: 'On-site', REMOTE: 'Remote', HYBRID: 'Hybrid' }

export function formatDeadline(value) {
  return new Date(value + 'T00:00:00').toLocaleDateString(undefined, {
    dateStyle: 'medium',
  })
}
