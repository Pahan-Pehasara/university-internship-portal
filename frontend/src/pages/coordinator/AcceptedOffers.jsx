export default function AcceptedOffers({
  offers,
  loading,
  error,
  confirmingId,
  onConfirm,
  onRefresh
}) {
  return (
    <section className="placement-section">
      <h2>Accepted Offers</h2>

      <p>
        Review accepted internship offers awaiting confirmation.
      </p>

      {loading && (
        <p role="status">Loading accepted offers...</p>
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
            disabled={loading || confirmingId !== null}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !error && (
        <>
          <div className="placement-summary-card">
            <p>Accepted Offers</p>
            <h3>{offers.length}</h3>
          </div>

          {offers.length === 0 && (
            <p className="placement-empty">
              No accepted offers awaiting confirmation.
            </p>
          )}

          {offers.map(offer => (
            <div className="placement-card" key={offer.id}>
              <h3>Application #{offer.id}</h3>

              <p>Student ID: {offer.studentId}</p>

              <p>Vacancy ID: {offer.vacancyId}</p>

              <p>
                Status: {' '}
                <span className="placement-status">
                  {offer.status}
                </span>
              </p>

              <p>
                Last Updated: {' '}
                {offer.statusUpdatedAt
                  ? new Date(offer.statusUpdatedAt).toLocaleString()
                  : 'Not available'}
              </p>

              <button
                type="button"
                className="placement-button"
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