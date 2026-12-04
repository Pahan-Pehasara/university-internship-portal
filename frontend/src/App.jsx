import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'

export default function App() {
  return (
    <BrowserRouter>
      <nav>
        <NavLink to="/student/vacancies">Vacancies</NavLink>
        <NavLink to="/student/applications">Applications</NavLink>
        <NavLink to="/student/offers">Offers</NavLink>
        <NavLink to="/student/profile">Profile</NavLink>
      </nav>
      <main>
        <Routes>
          <Route path="/student/vacancies" element={<h1>Vacancies</h1>} />
          <Route path="/student/applications" element={<h1>My Applications</h1>} />
          <Route path="/student/offers" element={<h1>My Offers</h1>} />
          <Route path="/student/profile" element={<h1>My Profile</h1>} />
          <Route path="*" element={<Navigate to="/student/vacancies" replace />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}