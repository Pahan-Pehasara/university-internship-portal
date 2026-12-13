import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'

const MAX_CV_BYTES = 2 * 1024 * 1024
const profilePath = '/api/students/me/profile'
const cvPath = '/api/students/me/cv'
const fields = [
  { name: 'programme', label: 'Degree programme', maxLength: 120 },
  { name: 'skills', label: 'Skills (comma-separated)' },
  { name: 'phone', label: 'Contact number', type: 'tel', maxLength: 20 },
  { name: 'contactEmail', label: 'Contact email', type: 'email', maxLength: 254 },
]

export default function Profile() {
  const { student, sessionExpired } = useOutletContext()
  return (
    <>
      {student
        ? <ProfileEditor key={student.userId} student={student} sessionExpired={sessionExpired} />
        : <p>Sign in as a student to edit your profile and upload a CV.</p>}
    </>
  )
}

function ProfileEditor({ student, sessionExpired }) {
  const [form, setForm] = useState(null)
  const [loadError, setLoadError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const [fieldErrors, setFieldErrors] = useState({})
  const [profileError, setProfileError] = useState('')
  const [profileMessage, setProfileMessage] = useState('')
  const [saving, setSaving] = useState(false)
  const [cvBusy, setCvBusy] = useState(false)
  const [cvMessage, setCvMessage] = useState('')
  const [cvError, setCvError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    request(profilePath, { signal: controller.signal })
      .then(profile => {
        if (!controller.signal.aborted) {
          setForm({
            programme: profile.programme ?? '',
            skills: Array.isArray(profile.skills) ? profile.skills.join(', ') : (profile.skills ?? ''),
            phone: profile.phone ?? '',
            contactEmail: profile.contactEmail ?? '',
          })
        }
      })
      .catch(reason => {
        if (controller.signal.aborted) return
        if (reason.status === 401 || reason.status === 403) sessionExpired()
        else if (reason.status === 404) {
          setForm({ programme: '', skills: '', phone: '', contactEmail: student.email })
        } else setLoadError(reason.message)
      })
    return () => controller.abort()
  }, [refresh, sessionExpired, student.email])

  async function saveProfile(event) {
    event.preventDefault()
    if (saving) return
    setSaving(true)
    setProfileMessage('')
    setProfileError('')
    setFieldErrors({})
    try {
      const saved = await request(profilePath, {
        method: 'PUT',
        body: JSON.stringify({
          programme: form.programme.trim(),
          skills: form.skills.split(',').map(skill => skill.trim()).filter(Boolean),
          phone: form.phone.trim(),
          contactEmail: form.contactEmail.trim(),
        }),
      })
      setForm({ ...saved, skills: saved.skills.join(', ') })
      setProfileMessage('Profile saved.')
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else {
        setFieldErrors(reason.fields ?? {})
        setProfileError(reason.message)
      }
    } finally {
      setSaving(false)
    }
  }

  async function uploadCv(event) {
    event.preventDefault()
    if (cvBusy) return
    const cvForm = event.currentTarget
    const body = new FormData(cvForm)
    const file = body.get('file')
    setCvMessage('')
    setCvError('')
    if (!file?.size || !/\.pdf$/i.test(file.name) || file.size > MAX_CV_BYTES) {
      setCvError('Choose a PDF of 2 MB or less.')
      return
    }
    setCvBusy(true)
    try {
      const saved = await request(cvPath, { method: 'POST', body })
      setCvMessage(`CV uploaded: ${saved.fileName}.`)
      cvForm.reset()
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else setCvError(reason.message)
    } finally {
      setCvBusy(false)
    }
  }

  async function downloadCv() {
    if (cvBusy) return
    setCvBusy(true)
    setCvError('')
    try {
      const response = await request(cvPath, { raw: true })
      const url = URL.createObjectURL(await response.blob())
      const download = document.createElement('a')
      download.href = url
      download.download = downloadFileName(response)
      download.click()
      setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else setCvError(reason.message)
    } finally {
      setCvBusy(false)
    }
  }

  return (
    <>
      <div className="split-layout">
        <section className="panel section-stack">
          <h2>Student details</h2>
          {!form && !loadError && <p role="status">Loading profile…</p>}
          {loadError && (
            <p role="alert">
              {loadError} <button type="button" onClick={() => { setLoadError(''); setRefresh(value => value + 1) }}>Retry</button>
            </p>
          )}
          {profileMessage && <p className="feedback-success" role="status">{profileMessage}</p>}
          {profileError && <p role="alert">{profileError}</p>}
          {form && (
            <form onSubmit={saveProfile}>
              <fieldset disabled={saving}>
                {fields.map(({ name, label, type = 'text', maxLength }) => {
                  const id = `student-profile-${name}`
                  const fieldError = fieldErrors[name] || (name === 'skills'
                    ? Object.entries(fieldErrors).find(([key]) => key.startsWith('skills['))?.[1]
                    : undefined)
                  return (
                    <div key={name}>
                      <label htmlFor={id}>{label}</label>
                      <input id={id} name={name} type={type} value={form[name]} maxLength={maxLength} required
                        onChange={event => setForm({ ...form, [name]: event.target.value })}
                        aria-invalid={Boolean(fieldError)} aria-describedby={fieldError ? `${id}-error` : undefined} />
                      {fieldError && <p id={`${id}-error`}>{fieldError}</p>}
                    </div>
                  )
                })}
                <button type="submit">{saving ? 'Saving…' : 'Save profile'}</button>
              </fieldset>
            </form>
          )}

        </section>
        <section className="panel section-stack">
          <div><h2>Curriculum vitae</h2><p className="meta">Upload a PDF up to 2 MB. A new upload replaces your current CV.</p></div>
          {cvMessage && <p className="feedback-success" role="status">{cvMessage}</p>}
          {cvError && <p role="alert">{cvError}</p>}
          <form onSubmit={uploadCv}>
            <label>CV (PDF, up to 2 MB) <input name="file" type="file" accept=".pdf,application/pdf" required disabled={cvBusy} /></label>
            <button type="submit" disabled={cvBusy}>Upload CV</button>
          </form>
          <div className="actions"><button className="secondary" type="button" onClick={downloadCv} disabled={cvBusy}>Download my CV</button></div>
        </section>
      </div>
    </>
  )
}

function downloadFileName(response) {
  const disposition = response.headers.get('Content-Disposition') ?? ''
  const encoded = /filename\*=UTF-8''([^;]+)/i.exec(disposition)?.[1]
  if (encoded) {
    try {
      return decodeURIComponent(encoded)
    } catch {
      return 'cv.pdf'
    }
  }
  return /filename="([^"]+)"/i.exec(disposition)?.[1] ?? 'cv.pdf'
}
