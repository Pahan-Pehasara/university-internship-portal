import { Link } from 'react-router-dom'

export default function Dashboard() {
  return (
    <div className="recruiter-dashboard">
      <h1>Recruiter dashboard</h1>
      <p><Link to="/recruiter/vacancies">Manage your vacancies</Link></p>
      <p><Link to="/recruiter/applicants">Preview applicant review with sample data</Link></p>
    </div>
  )
}
