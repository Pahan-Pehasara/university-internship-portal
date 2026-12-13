import { useCallback, useEffect, useState } from 'react'
import { Link, Outlet, useLocation } from 'react-router-dom'
import { request } from './services/api'

import { getWorkspace, workspaces } from './workspaceNavigation'

export default function Workspace({ role, children }) {
  const [user, setUser] = useState(null)
  const [otherRole, setOtherRole] = useState('')
  const [checking, setChecking] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const { workspace, page } = getWorkspace(useLocation().pathname)
  const label = workspace.label

  const sessionExpired = useCallback(() => {
    setUser(null)
    setError('Your session ended. Sign in again to continue.')
  }, [])

  const setApproval = useCallback(status => {
    setUser(current => current ? { ...current, recruiterApprovalStatus: status } : current)
  }, [])

  useEffect(() => {
    const controller = new AbortController()
    request('/api/auth/me', { signal: controller.signal })
      .then(current => {
        if (controller.signal.aborted) return
        const currentRole = current.role.toLowerCase()
        if (currentRole === role) setUser(current)
        else setOtherRole(currentRole)
      })
      .catch(reason => {
        if (!controller.signal.aborted && reason.status !== 401) setError(reason.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setChecking(false)
      })
    return () => controller.abort()
  }, [role])

  async function signIn(event) {
    event.preventDefault()
    const form = event.currentTarget
    const credentials = Object.fromEntries(new FormData(form))
    setBusy(true)
    setError('')
    try {
      const signedIn = await request('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify(credentials),
      })
      const signedInRole = signedIn.role.toLowerCase()
      setOtherRole(signedInRole === role ? '' : signedInRole)
      if (signedInRole === role) setUser(signedIn)
    } catch (reason) {
      setError(reason.status === 401 ? 'The email or password is incorrect.' : reason.message)
    } finally {
      form.elements.password.value = ''
      setBusy(false)
    }
  }

  async function signOut() {
    setBusy(true)
    setError('')
    try {
      await request('/api/auth/logout', { method: 'POST' })
      setUser(null)
      setOtherRole('')
    } catch (reason) {
      setError(reason.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="workspace">
      <header className="workspace-header">
        <div><p className="workspace-label">{label} workspace</p><h1>{page.title}</h1></div>
        {user && <div className="account"><span>{user.email}</span>
          <button className="secondary" onClick={signOut} disabled={busy}>{busy ? 'Signing out…' : 'Sign out'}</button>
        </div>}
      </header>
      {error && <p role="alert">{error}</p>}
      {checking && <p role="status">Checking your session…</p>}
      {!checking && !user && (
        <section className="card sign-in">
          <h2>{label} sign-in</h2>
          {otherRole && (
            <p role="alert">A {otherRole} account is signed in. Use a {role} account here, or{' '}
              <Link to={workspaces[otherRole]?.home ?? '/'}>open your workspace</Link>.
            </p>
          )}
          <form onSubmit={signIn}>
            <label>Email<input name="email" type="email" autoComplete="username" required disabled={busy} /></label>
            <label>Password<input name="password" type="password" autoComplete="current-password" required disabled={busy} /></label>
            <button type="submit" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
          </form>
        </section>
      )}
      {!checking && (user || role === 'student') && (
        children ? children(sessionExpired) : <Outlet context={{ [role]: user, sessionExpired, setApproval }} />
      )}
    </div>
  )
}
