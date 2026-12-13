import { useEffect, useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'

const preference = window.matchMedia('(prefers-color-scheme: dark)')
const themeKey = 'internship-portal-theme'

export default function PortalLayout() {
  const [chosenTheme, setChosenTheme] = useState(() => {
    const saved = localStorage.getItem(themeKey)
    return saved === 'light' || saved === 'dark' ? saved : null
  })
  const [systemDark, setSystemDark] = useState(preference.matches)
  const theme = chosenTheme ?? (systemDark ? 'dark' : 'light')

  useEffect(() => {
    const updatePreference = event => setSystemDark(event.matches)
    preference.addEventListener('change', updatePreference)
    return () => preference.removeEventListener('change', updatePreference)
  }, [])

  useEffect(() => {
    document.documentElement.dataset.theme = theme
  }, [theme])

  function toggleTheme() {
    const nextTheme = theme === 'dark' ? 'light' : 'dark'
    localStorage.setItem(themeKey, nextTheme)
    setChosenTheme(nextTheme)
  }

  return (
    <>
      <a className="skip-link" href="#main-content">Skip to content</a>
      <header className="portal-header">
        <div className="header-content">
          <strong className="portal-title">University Internship Portal</strong>
          <button className="secondary theme-toggle" type="button" aria-pressed={theme === 'dark'} onClick={toggleTheme}>
            Dark theme
          </button>
          <nav className="role-nav" aria-label="Workspaces">
            <NavLink to="/student">Student</NavLink>
            <NavLink to="/recruiter">Recruiter</NavLink>
            <NavLink to="/coordinator">Coordinator</NavLink>
          </nav>
        </div>
      </header>
      <main id="main-content" tabIndex={-1}><Outlet /></main>
    </>
  )
}
