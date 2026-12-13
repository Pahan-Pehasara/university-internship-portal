import StatusBadge from '../../StatusBadge'

export default function AcceptedOffers({
  offers,
  loading,
  error,
  confirmingId,
  onConfirm,
  onRefresh
}) {
  return (
    <section id="accepted-offers" className="panel queue-card">
      <div className="section-heading"><h2>Accepted Offers</h2>{!loading && !error && <span className="count">{offers.length} awaiting confirmation</span>}</div>

      <p>
        Review accepted internship offers awaiting confirmation.
      </p>

      {loading && (
        <p role="status">Loading accepted offers...</p>
      )}

      {error && (
        <div>
          <p role="alert">
            {error}
          </p>

          <button
            type="button"
            onClick={onRefresh}
            disabled={loading || confirmingId !== null}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !error && (
        <>
          {offers.length === 0 && (
            <p className="placement-empty">
              No accepted offers awaiting confirmation.
            </p>
          )}

          {offers.map(offer => (
            <div className="card" key={offer.id}>
              <h4>Application #{offer.id}</h4>

              <p>Student ID: {offer.studentId}</p>

              <p>Vacancy ID: {offer.vacancyId}</p>

              <p>
                Status: {' '}
                <StatusBadge status={offer.status} />
              </p>

              <p>
                Last Updated: {' '}
                {offer.statusUpdatedAt
                  ? new Date(offer.statusUpdatedAt).toLocaleString()
                  : 'Not available'}
              </p>

              <button
                type="button"
                disabled={confirmingId !== null}
                onClick={() => onConfirm(offer.id)}
              >
                {confirmingId === offer.id
                  ? 'Confirming...'
                  : 'Confirm Placement'}
              </button>
            </div>
          ))}
        </>
      )}
    </section>
  )
}