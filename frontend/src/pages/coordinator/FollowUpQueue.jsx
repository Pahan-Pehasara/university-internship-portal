function getReasonMessage(reason, daysUnchanged) {
  if (reason === 'NEVER_APPLIED') {
    return 'Student has not applied for an internship.'
  }

  if (reason === 'STATUS_UNCHANGED_7_DAYS') {
    return daysUnchanged != null
      ? `Application status has not changed for ${daysUnchanged} days.`
      : 'Application status has not changed for 7 or more days.'
  }

  return reason || 'Reason not available.'
}

export default function FollowUpQueue({
  students,
  loading,
  error,
  onRefresh
}) {
  return (
    <section id="follow-up" className="panel queue-card">
      <div className="section-heading"><h2>Follow-up Queue</h2>{!loading && !error && <span className="count">{students.length} to follow up</span>}</div>

      <p>
        Review students who require coordinator follow-up.
      </p>

      {loading && (
        <p role="status">Loading follow-up queue...</p>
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
          {students.length === 0 && (
            <p className="placement-empty">
              No students require follow-up at the moment.
            </p>
          )}

          {students.map(student => (
            <div
              className="card"
              key={`${student.studentId}-${student.reason}`}
            >
              <h4>{student.fullName}</h4>

              <p>Student ID: {student.studentId}</p>

              <p className="follow-up-reason">
                Reason: {getReasonMessage(
                  student.reason,
                  student.daysUnchanged
                )}
              </p>

              {student.daysUnchanged != null && (
                <p>
                  Days Unchanged: {student.daysUnchanged}
                </p>
              )}

              <span className="status-badge warning">
                Follow-up Required
              </span>
            </div>
          ))}
        </>
      )}
    </section>
  )
}