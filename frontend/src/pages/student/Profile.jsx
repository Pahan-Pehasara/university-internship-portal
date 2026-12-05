import { useState } from 'react'

export default function Profile({ profile, onSave }) {
  const [form, setForm] = useState(profile)
  const [message, setMessage] = useState('')

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  function chooseCv(e) {
    const file = e.target.files[0]
    if (!file) return
    if (file.type !== 'application/pdf' || file.size > 2 * 1024 * 1024) {
      setMessage('Error: CV must be a PDF of 2 MB or less.')
      e.target.value = ''
      return
    }
    setForm({ ...form, cvName: file.name })
    setMessage('')
  }

  function save(e) {
    e.preventDefault()
    onSave(form)
    setMessage('Profile saved (sample data).')
  }

  return (
    <>
      <h1>My Profile</h1>
      {message && <p className="message">{message}</p>}
      <form onSubmit={save}>
        <input name="programme" placeholder="Degree programme" value={form.programme} onChange={change} required />
        <input name="skills" placeholder="Skills" value={form.skills} onChange={change} />
        <input name="contact" placeholder="Contact number" value={form.contact} onChange={change} />
        <label>CV (PDF): <input type="file" accept="application/pdf" onChange={chooseCv} /></label>
        {form.cvName && <p>Selected CV: {form.cvName}</p>}
        <button type="submit">Save</button>
      </form>
    </>
  )
}