import { useEffect, useRef, useState } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { getWorkspace, workspaces } from './workspaceNavigation'

const preference = window.matchMedia('(prefers-color-scheme: dark)')
const desktopNavigation = window.matchMedia('(min-width: 56rem)')
const themeKey = 'internship-portal-theme'

function Navigation({ workspace, onNavigate }) {
  return (
    <>
      <div className="brand">
        <span className="brand-symbol" aria-hidden="true"><span /></span>
        <span>University<span className="brand-subtitle">Internship Portal</span></span>
      </div>
      <nav className="sidebar-nav" aria-label={`${workspace.label} workspace`}>
        <p className="nav-heading">{workspace.label} workspace</p>
        {workspace.pages.map(({ path, label, icon }) => (
          <NavLink to={path} key={path} end onClick={onNavigate}>
            <span className={`nav-icon icon-${icon}`} aria-hidden="true" />
            {label}
          </NavLink>
        ))}
      </nav>
      <nav className="sidebar-nav role-nav" aria-label="Workspaces">
        <p className="nav-heading">Workspaces</p>
        {Object.values(workspaces).map(role => (
          <NavLink to={'/' + role.label.toLowerCase()} key={role.label} onClick={onNavigate}>
            <span className="role-initial" aria-hidden="true">{role.label[0]}</span>
            {role.label}
          </NavLink>
        ))}
      </nav>
    </>
  )
}

export default function PortalLayout() {
  const [chosenTheme, setChosenTheme] = useState(() => {
    const saved = localStorage.getItem(themeKey)
    return saved === 'light' || saved === 'dark' ? saved : null
  })
  const [systemDark, setSystemDark] = useState(preference.matches)
  const [drawerOpen, setDrawerOpen] = useState(false)
  const drawer = useRef(null)
  const location = useLocation()
  const { workspace, page } = getWorkspace(location.pathname)
  const theme = chosenTheme ?? (systemDark ? 'dark' : 'light')

  useEffect(() => {
    const updatePreference = event => setSystemDark(event.matches)
    preference.addEventListener('change', updatePreference)
    return () => preference.removeEventListener('change', updatePreference)
  }, [])

  useEffect(() => {
    document.documentElement.dataset.theme = theme
  }, [theme])

  useEffect(() => {
    document.title = `${page.title} | University Internship Portal`
  }, [page.title])

  useEffect(() => {
    const dialog = drawer.current
    const closeOnDesktop = event => {
      if (event.matches) dialog.close()
    }
    desktopNavigation.addEventListener('change', closeOnDesktop)
    return () => desktopNavigation.removeEventListener('change', closeOnDesktop)
  }, [])

  function toggleTheme() {
    const nextTheme = theme === 'dark' ? 'light' : 'dark'
    localStorage.setItem(themeKey, nextTheme)
    setChosenTheme(nextTheme)
  }

  function openDrawer() {
    drawer.current.showModal()
    setDrawerOpen(true)
  }

  function closeDrawer() {
    drawer.current.close()
    setDrawerOpen(false)
  }

  return (
    <div className="portal-shell">
      <a className="skip-link" href="#main-content">Skip to content</a>
      <aside className="portal-sidebar"><Navigation workspace={workspace} /></aside>
      <dialog
        id="portal-navigation"
        className="mobile-drawer"
        ref={drawer}
        aria-label="Portal navigation"
        onClose={() => setDrawerOpen(false)}
        onClick={event => {
          if (event.currentTarget === event.target) closeDrawer()
        }}
      >
        <div className="drawer-content">
          <button className="drawer-close" type="button" onClick={closeDrawer} autoFocus>Close menu</button>
          <Navigation workspace={workspace} onNavigate={closeDrawer} />
        </div>
      </dialog>
      <div className="portal-content">
        <header className="portal-header">
          <div className="header-content">
            <button className="secondary menu-toggle" type="button" aria-expanded={drawerOpen} aria-controls="portal-navigation" onClick={openDrawer}>
              Menu
            </button>
            <div className="breadcrumb"><span>{workspace.label}</span><span>{page.label}</span></div>
            <button className="secondary theme-toggle" type="button" aria-pressed={theme === 'dark'} onClick={toggleTheme}>
              <span className="theme-indicator" aria-hidden="true" /> Dark theme
            </button>
          </div>
        </header>
        <main id="main-content" tabIndex={-1}><Outlet /></main>
      </div>
    </div>
  )
}
