import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'
import StudentWorkspace from './pages/student/Workspace'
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
          <Route path="/student" element={<StudentWorkspace />}>
            <Route index element={<Navigate to="vacancies" replace />} />
            <Route path="vacancies" element={<Vacancies />} />
            <Route path="applications" element={<Applications />} />
            <Route path="offers" element={<Offers />} />
            <Route path="profile" element={<Profile />} />
          </Route>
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