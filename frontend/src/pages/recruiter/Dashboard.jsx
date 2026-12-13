import { Link, useOutletContext } from 'react-router-dom'

import StatusBadge from '../../StatusBadge'

export default function Dashboard() {
  const { recruiter } = useOutletContext()
  return (
    <div className="recruiter-dashboard">
      <h2>Dashboard</h2>
      <p>Recruiter approval <StatusBadge status={recruiter.recruiterApprovalStatus ?? "UNKNOWN"} /></p>
      <p><Link to="/recruiter/vacancies">Manage your vacancies</Link></p>
      <p><Link to="/recruiter/applicants">Review applicants and make offers</Link></p>
    </div>
  )
}
