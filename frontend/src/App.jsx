import { useState } from 'react'
import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'
import Vacancies from './pages/student/Vacancies'
import Applications from './pages/student/Applications'
import Offers from './pages/student/Offers'
import Profile from './pages/student/Profile'
import CoordinatorWorkspace from './pages/coordinator/CoordinatorWorkspace'
import RecruiterWorkspace from './pages/recruiter/Workspace'
import Dashboard from './pages/recruiter/Dashboard'
import RecruiterVacancies from './pages/recruiter/Vacancies'
import Applicants from './pages/recruiter/Applicants'

export default function App() {
  const [applications, setApplications] = useState([
    { vacancyId: 99, title: 'Data Intern', company: 'Sample Analytics', status: 'OFFERED' },
  ])
  const [profile, setProfile] = useState({ programme: '', skills: '', contact: '', cvName: '' })

  function apply(v) {
    if (applications.some((a) => a.vacancyId === v.id)) return false
    setApplications([...applications, { vacancyId: v.id, title: v.title, company: v.company, status: 'SUBMITTED' }])
    return true
  }

  function respond(vacancyId, status) {
    setApplications(applications.map((a) => (a.vacancyId === vacancyId ? { ...a, status } : a)))
  }

  return (
    <BrowserRouter>
      <nav>
        <NavLink to="/student/vacancies">Vacancies</NavLink>
        <NavLink to="/student/applications">Applications</NavLink>
        <NavLink to="/student/offers">Offers</NavLink>
        <NavLink to="/student/profile">Profile</NavLink>
        <NavLink to="/coordinator">Coordinator</NavLink>
        <NavLink to="/recruiter/dashboard">Recruiter workspace</NavLink>
      </nav>
      <main>
        <Routes>
          <Route path="/student/vacancies" element={<Vacancies onApply={apply} />} />
          <Route path="/student/applications" element={<Applications applications={applications} />} />
          <Route path="/student/offers" element={<Offers applications={applications} onRespond={respond} />} />
          <Route path="/student/profile" element={<Profile profile={profile} onSave={setProfile} />} />
          <Route path="/recruiter" element={<RecruiterWorkspace />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="vacancies" element={<RecruiterVacancies />} />
            <Route path="applicants" element={<Applicants />} />
          </Route>
          <Route path="*" element={<Navigate to="/student/vacancies" replace />} />
          <Route path="/coordinator" element={<CoordinatorWorkspace />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}