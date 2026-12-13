import { useCallback, useEffect, useState } from 'react'
import { Outlet } from 'react-router-dom'
import { request } from '../../services/api'
import Login from './Login'

export default function Workspace() {
  const [student, setStudent] = useState(null)
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')

  const sessionExpired = useCallback(() => {
    setStudent(null)
    setError('Your student session ended. Sign in again.')
  }, [])

  useEffect(() => {
    const controller = new AbortController()
    request('/api/auth/me', { signal: controller.signal })
      .then(user => {
        if (!controller.signal.aborted && user.role === 'STUDENT') setStudent(user)
      })
      .catch(reason => {
        if (!controller.signal.aborted && reason.status !== 401) setError(reason.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setBusy(false)
      })
    return () => controller.abort()
  }, [])

  async function signIn(event) {
    event.preventDefault()
    const form = event.currentTarget
    const credentials = Object.fromEntries(new FormData(form))
    setBusy(true)
    setError('')
    try {
      const user = await request('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify(credentials),
      })
      if (user.role === 'STUDENT') setStudent(user)
      else setError('Sign in with a student account to continue.')
    } catch (reason) {
      setError(reason.status === 401 ? 'The email or password is incorrect.' : reason.message)
    } finally {
      form.reset()
      setBusy(false)
    }
  }

  async function signOut() {
    setBusy(true)
    setError('')
    try {
      await request('/api/auth/logout', { method: 'POST' })
      setStudent(null)
    } catch (reason) {
      setError(reason.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section>
      {error && <p role="alert">{error}</p>}
      {student ? (
        <div>
          <span>Signed in as {student.email} </span>
          <button type="button" onClick={signOut} disabled={busy}>Sign out</button>
        </div>
      ) : (
        <Login busy={busy} onSubmit={signIn} />
      )}
      <Outlet context={{ student, sessionExpired }} />
    </section>
  )
}
