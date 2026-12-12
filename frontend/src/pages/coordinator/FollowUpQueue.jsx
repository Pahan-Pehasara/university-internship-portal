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
    <section className="placement-section">
      <h2>Follow-up Queue</h2>

      <p>
        Review students who require coordinator follow-up.
      </p>

      {loading && (
        <p role="status">Loading follow-up queue...</p>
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
            <p>Students Requiring Follow-up</p>
            <h3>{students.length}</h3>
          </div>

          {students.length === 0 && (
            <p className="placement-empty">
              No students require follow-up at the moment.
            </p>
          )}

          {students.map(student => (
            <div
              className="placement-card"
              key={`${student.studentId}-${student.reason}`}
            >
              <h3>{student.fullName}</h3>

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

              <span className="follow-up-status">
                Follow-up Required
              </span>
            </div>
          ))}
        </>
      )}
    </section>
  )
}