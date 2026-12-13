import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import PortalLayout from './PortalLayout'
import Workspace from './Workspace'
import Vacancies from './pages/student/Vacancies'
import Applications from './pages/student/Applications'
import Offers from './pages/student/Offers'
import Profile from './pages/student/Profile'
import CoordinatorWorkspace from './pages/coordinator/CoordinatorWorkspace'
import Dashboard from './pages/recruiter/Dashboard'
import RecruiterVacancies from './pages/recruiter/Vacancies'
import Applicants from './pages/recruiter/Applicants'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<PortalLayout />}>
          <Route path="/student" element={<Workspace key="student" role="student" />}>
            <Route index element={<Navigate to="vacancies" replace />} />
            <Route path="vacancies" element={<Vacancies />} />
            <Route path="applications" element={<Applications />} />
            <Route path="offers" element={<Offers />} />
            <Route path="profile" element={<Profile />} />
          </Route>
          <Route path="/recruiter" element={<Workspace key="recruiter" role="recruiter" />}>
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="vacancies" element={<RecruiterVacancies />} />
            <Route path="applicants" element={<Applicants />} />
          </Route>
          <Route path="/coordinator" element={<CoordinatorWorkspace />} />
          <Route path="*" element={<Navigate to="/student/vacancies" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}
