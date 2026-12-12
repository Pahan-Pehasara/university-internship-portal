import { useCallback, useEffect, useState } from 'react'
import { loginCoordinator, getCurrentUser, logoutCoordinator } from '../../services/coordinatorApi'
import RecruiterApprovals from './RecruiterApprovals'
import PlacementManagement from './PlacementManagement'
import './Coordinator.css'

export default function CoordinatorWorkspace() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [loggingIn, setLoggingIn] = useState(false)
  const [loggingOut, setLoggingOut] = useState(false)

  const handleSessionExpired = useCallback(() => {
    setUser(null)
    setError('Your coordinator session ended. Sign in again.')
  }, [])

  useEffect(() => {
    let active = true

    async function verifySession() {
      try {
        const data = await getCurrentUser()

        if (!active) return

        if (data.role === 'COORDINATOR') {
          setUser(data)
        } else {
          setUser(null)
          setError('Access denied. Coordinator account required.')
        }
      } catch (err) {
        if (active) {
          setUser(null)

          if (err.status !== 401) {
            setError(err.message)
          }
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    verifySession()

    return () => {
      active = false
    }
  }, [])

  async function handleLogin(event) {
    event.preventDefault()
    setLoggingIn(true)
    setError('')
    setUser(null)

    try {
      const data = await loginCoordinator(email, password)

      if (data.role === 'COORDINATOR') {
        setUser(data)
      } else {
        setError('Access denied. Coordinator account required.')
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setPassword('')
      setLoggingIn(false)
    }
  }
  async function handleLogout() {
    setLoggingOut(true)
    setError('')

    try {
      await logoutCoordinator()
      setUser(null)
      setEmail('')
      setPassword('')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoggingOut(false)
    }
  }
  if (loading) {
    return <p>Checking login session...</p>
  }

  if (user?.role === 'COORDINATOR') {
    return (
      <section className="coordinator-workspace">
        <h1>Coordinator Workspace</h1>
        <p>Signed in as: {user.email}</p>
        <button
          type="button"
          className="coordinator-login-button"
          onClick={handleLogout}
          disabled={loggingOut}
        >
          {loggingOut ? 'Signing out...' : 'Logout'}
        </button>

        {error && (
          <p className="approval-error" role="alert">
            {error}
          </p>
        )}

        <RecruiterApprovals onSessionExpired={handleSessionExpired} />
        <PlacementManagement onSessionExpired={handleSessionExpired} />
      </section>
    )
  }

  return (
    <section className="coordinator-login">
      <div className="coordinator-login-card">
        <h1>Coordinator Login</h1>

        <p>Sign in to your coordinator account.</p>

        {error && (
          <p className="approval-error" role="alert">
            {error}
          </p>
        )}

        <form onSubmit={handleLogin}>
          <label htmlFor="coordinator-email">
            Email Address
          </label>

          <input
            id="coordinator-email"
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={e => setEmail(e.target.value)}
            autoComplete="username"
            required
          />

          <label htmlFor="coordinator-password">
            Password
          </label>

          <input
            id="coordinator-password"
            type="password"
            placeholder="Enter your password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            autoComplete="current-password"
            required
          />

          <button
            type="submit"
            className="coordinator-login-button"
            disabled={loggingIn}
          >
            {loggingIn ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
      </div>
    </section>
  )
}
