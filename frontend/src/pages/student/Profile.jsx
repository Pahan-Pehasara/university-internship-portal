import { useEffect, useState } from 'react'
import { api } from '../../services/studentApi'

const MAX_CV_BYTES = 2 * 1024 * 1024

export default function Profile() {
  const [form, setForm] = useState({ programme: '', skills: '', phone: '', contactEmail: '' })
  const [cvName, setCvName] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(true)
  const [signedOut, setSignedOut] = useState(false)

  useEffect(() => {
    api('/api/students/me/profile')
      .then((p) => setForm({
        programme: p.programme ?? '',
        skills: Array.isArray(p.skills) ? p.skills.join(', ') : (p.skills ?? ''),
        phone: p.phone ?? '',
        contactEmail: p.contactEmail ?? '',
      }))
      .catch((err) => {
        if (err.status === 401) setSignedOut(true)
        else if (err.status !== 404) setMessage(`Error: ${err.message}`)
      })
      .finally(() => setLoading(false))
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function save(e) {
    e.preventDefault()
    const skills = form.skills.split(',').map((s) => s.trim()).filter(Boolean)
    try {
      await api('/api/students/me/profile', {
        method: 'PUT',
        body: JSON.stringify({ ...form, skills }),
      })
      setMessage('Profile saved.')
    } catch (err) {
      const details = Object.values(err.fields).join(' ')
      setMessage(`Error: ${details || err.message}`)
    }
  }

  async function chooseCv(e) {
    const file = e.target.files[0]
    if (!file) return
    if (file.type !== 'application/pdf' || file.size > MAX_CV_BYTES) {
      setMessage('Error: CV must be a PDF of 2 MB or less.')
      e.target.value = ''
      return
    }
    const body = new FormData()
    body.append('file', file)
    try {
      const cv = await api('/api/students/me/cv', { method: 'POST', body })
      setCvName(cv.fileName)
      setMessage('CV uploaded.')
    } catch (err) {
      setMessage(`Error: ${err.message}`)
      e.target.value = ''
    }
  }

  if (loading) return <p>Loading...</p>
  if (signedOut) return <p className="message">Please sign in first.</p>

  return (
    <>
      <h1>My Profile</h1>
      {message && <p className="message">{message}</p>}
      <form onSubmit={save}>
        <input name="programme" placeholder="Degree programme" value={form.programme} onChange={change} required />
        <input name="skills" placeholder="Skills (comma separated)" value={form.skills} onChange={change} required />
        <input name="phone" placeholder="Phone number" value={form.phone} onChange={change} required />
        <input name="contactEmail" type="email" placeholder="Contact email" value={form.contactEmail} onChange={change} required />
        <button type="submit">Save</button>
      </form>
      <p>
        <label>CV (PDF, max 2 MB): <input type="file" accept="application/pdf" onChange={chooseCv} /></label>
      </p>
      {cvName && <p>Uploaded CV: {cvName}</p>}
    </>
  )
}