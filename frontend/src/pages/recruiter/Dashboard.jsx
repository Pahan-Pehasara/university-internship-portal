import { Link, useOutletContext } from 'react-router-dom'
import StatusBadge from '../../StatusBadge'

export default function Dashboard() {
  const { recruiter } = useOutletContext()
  const approval = recruiter.recruiterApprovalStatus

  return (
    <div className="section-stack">
      <section className="approval-state">
        <div className="card-heading"><h2>Recruiter approval</h2><StatusBadge status={approval ?? 'UNKNOWN'} /></div>
        <p>{approval === 'APPROVED'
          ? 'You can publish your draft vacancies.'
          : 'You can save drafts while coordinator approval is pending.'}</p>
      </section>
      <div className="card-grid">
        <section className="panel">
          <h2>Vacancy management</h2>
          <p className="muted">Create a draft, publish it when approved, or close a listing.</p>
          <Link className="button-link" to="/recruiter/vacancies">Manage your vacancies</Link>
        </section>
        <section className="panel">
          <h2>Applicant review</h2>
          <p className="muted">Choose one of your vacancies to review applications and make offers.</p>
          <Link className="button-link" to="/recruiter/applicants">Review applicants and make offers</Link>
        </section>
      </div>
    </div>
  )
}
