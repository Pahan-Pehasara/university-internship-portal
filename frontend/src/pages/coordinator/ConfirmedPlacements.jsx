export default function ConfirmedPlacements({
  placements,
  loading,
  error,
  onRefresh
}) {
  return (
    <section className="placement-section">
      <h2>Confirmed Placements</h2>

      <p>
        View internship placements confirmed by the coordinator.
      </p>

      {loading && (
        <p role="status">Loading confirmed placements...</p>
      )}

      {error && (
        <div>
          <p className="placement-error" role="alert">
            {error}
          </p>

          <button
            type="button"
            className="placement-button"
            onClick={onRefresh}
            disabled={loading}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !error && (
        <>
          <div className="placement-summary-card">
            <p>Confirmed Placements</p>
            <h3>{placements.length}</h3>
          </div>

          {placements.length === 0 && (
            <p className="placement-empty">
              No confirmed placements available.
            </p>
          )}

          {placements.map(placement => (
            <div className="placement-card" key={placement.id}>
              <h3>Placement #{placement.id}</h3>

              <p>Application ID: {placement.applicationId}</p>

              <p>Student ID: {placement.studentId}</p>

              <p>Vacancy ID: {placement.vacancyId}</p>

              <p>
                Status: {' '}
                <span className="placement-status">
                  CONFIRMED
                </span>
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