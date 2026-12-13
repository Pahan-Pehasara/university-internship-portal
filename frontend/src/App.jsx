import { useEffect, useState } from 'react'
import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'
import Vacancies from './pages/student/Vacancies'
import Applications from './pages/student/Applications'
import Offers from './pages/student/Offers'
import Profile from './pages/student/Profile'
import Login from './pages/student/Login'
import { api } from './services/studentApi'
import CoordinatorWorkspace from './pages/coordinator/CoordinatorWorkspace'
import RecruiterWorkspace from './pages/recruiter/Workspace'
import Dashboard from './pages/recruiter/Dashboard'
import RecruiterVacancies from './pages/recruiter/Vacancies'
import Applicants from './pages/recruiter/Applicants'

function StudentOnly({ user, onLogin, children }) {
  if (user === undefined) return <p>Loading...</p>
  return user ? children : <Login onLogin={onLogin} />
}

export default function App() {
  // undefined = checking session, null = not signed in as a student
  const [user, setUser] = useState(undefined)
  const [applications, setApplications] = useState([
    { vacancyId: 99, title: 'Data Intern', company: 'Sample Analytics', status: 'OFFERED' },
  ])

  useEffect(() => {
    api('/api/auth/me')
      .then((me) => setUser(me.role === 'STUDENT' ? me : null))
      .catch(() => setUser(null))
  }, [])

  async function logout() {
    await api('/api/auth/logout', { method: 'POST' }).catch(() => {})
    setUser(null)
  }

  function apply(v) {
    if (applications.some((a) => a.vacancyId === v.id)) return false
    setApplications([...applications, { vacancyId: v.id, title: v.title, company: v.company, status: 'SUBMITTED' }])
    return true
  }

  function respond(vacancyId, status) {
    setApplications(applications.map((a) => (a.vacancyId === vacancyId ? { ...a, status } : a)))
  }

  const gate = (page) => <StudentOnly user={user} onLogin={setUser}>{page}</StudentOnly>

  return (
    <BrowserRouter>
      <nav>
        <NavLink to="/student/vacancies">Vacancies</NavLink>
        <NavLink to="/student/applications">Applications</NavLink>
        <NavLink to="/student/offers">Offers</NavLink>
        <NavLink to="/student/profile">Profile</NavLink>
        <NavLink to="/coordinator">Coordinator</NavLink>
        <NavLink to="/recruiter/dashboard">Recruiter workspace</NavLink>
        {user && <button onClick={logout}>Sign out</button>}
      </nav>
      <main>
        <Routes>
          <Route path="/student/vacancies" element={gate(<Vacancies onApply={apply} />)} />
          <Route path="/student/applications" element={gate(<Applications applications={applications} />)} />
          <Route path="/student/offers" element={gate(<Offers applications={applications} onRespond={respond} />)} />
          <Route path="/student/profile" element={gate(<Profile />)} />
          <Route path="/recruiter" element={<RecruiterWorkspace />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="vacancies" element={<RecruiterVacancies />} />
            <Route path="applicants" element={<Applicants />} />
          </Route>
          <Route path="/coordinator" element={<CoordinatorWorkspace />} />
          <Route path="*" element={<Navigate to="/student/vacancies" replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}