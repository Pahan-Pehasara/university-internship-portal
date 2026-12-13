import { useState } from 'react'
import { api } from '../../services/studentApi'

export default function Login({ onLogin }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')

  async function submit(e) {
    e.preventDefault()
    try {
      const user = await api('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      })
      if (user.role !== 'STUDENT') {
        await api('/api/auth/logout', { method: 'POST' }).catch(() => {})
        setMessage('Error: this page is for students only.')
        return
      }
      onLogin(user)
    } catch (err) {
      setMessage(`Error: ${err.message}`)
    }
  }

  return (
    <>
      <h1>Student sign in</h1>
      {message && <p className="message">{message}</p>}
      <form onSubmit={submit}>
        <input type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <button type="submit">Sign in</button>
      </form>
    </>
  )
}