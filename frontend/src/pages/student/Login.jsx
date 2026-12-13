export default function Login({ busy, onSubmit }) {
  return (
    <form onSubmit={onSubmit} aria-label="Student sign-in">
      <h2>Student sign-in</h2>
      <label>Email <input name="email" type="email" autoComplete="username" required disabled={busy} /></label>
      <label>Password <input name="password" type="password" autoComplete="current-password" required disabled={busy} /></label>
      <button disabled={busy}>{busy ? 'Checking sign-in…' : 'Sign in'}</button>
    </form>
  )
}
