import StatusBadge from '../../StatusBadge'

export default function ConfirmedPlacements({
  placements,
  loading,
  error,
  onRefresh
}) {
  return (
    <section id="confirmed-placements" className="panel queue-card">
      <div className="section-heading"><h2>Confirmed Placements</h2>{!loading && !error && <span className="count">{placements.length} confirmed</span>}</div>

      <p>
        View internship placements confirmed by the coordinator.
      </p>

      {loading && (
        <p role="status">Loading confirmed placements...</p>
      )}

      {error && (
        <div>
          <p role="alert">
            {error}
          </p>

          <button
            type="button"
            onClick={onRefresh}
            disabled={loading}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !error && (
        <>
          {placements.length === 0 && (
            <p className="placement-empty">
              No confirmed placements available.
            </p>
          )}

          {placements.map(placement => (
            <div className="card" key={placement.id}>
              <h4>Placement #{placement.id}</h4>

              <p>Application ID: {placement.applicationId}</p>

              <p>Student ID: {placement.studentId}</p>

              <p>Vacancy ID: {placement.vacancyId}</p>

              <p>
                Status: {' '}
                <StatusBadge status="CONFIRMED" />
              </p>

              <p>Confirmed By: {placement.confirmedBy}</p>

              <p>
                Confirmed At: {' '}
                {placement.confirmedAt
                  ? new Date(placement.confirmedAt).toLocaleString()
                  : 'Not available'}
              </p>
            </div>
          ))}
        </>
      )}
    </section>
  )
}