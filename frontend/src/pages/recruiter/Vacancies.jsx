import React, { useState } from 'react';

const API_URL = 'http://localhost:8082/api/vacancies';

const initialForm = {
  title: '',
  description: '',
  requiredSkills: '',
  location: '',
  workMode: 'ONSITE',
  applicationDeadline: ''
};

export default function Vacancies() {
  const [vacancies, setVacancies] = useState([]);
  const [form, setForm] = useState(initialForm);

  const [loading, setLoading] = useState(false);
  const [actionLoading, setActionLoading] = useState({});
  const [editingId, setEditingId] = useState(null);

  const [approvalStatus, setApprovalStatus] = useState('UNKNOWN');

  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
      ...options,
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      }
    });

    const text = await response.text();
    let data = null;

    if (text) {
      try {
        data = JSON.parse(text);
      } catch {
        throw new Error(
          'Server returned an unexpected response. Check the backend URL.'
        );
      }
    }

    if (!response.ok) {
      const err = new Error(
        data?.message ||
        data?.detail ||
        `Request failed (${response.status})`
      );

      err.status = response.status;
      throw err;
    }

    return data;
  }

  function handleChange(e) {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  }

  async function handleSubmit(e) {
    e.preventDefault();

    setLoading(true);
    setMessage('');
    setError('');

    try {
      if (editingId !== null) {
        const updatedVacancy = await apiRequest(
          `${API_URL}/${editingId}`,
          {
            method: 'PUT',
            body: JSON.stringify(form)
          }
        );

        setVacancies(previous =>
          previous.map(v =>
            v.id === editingId ? updatedVacancy : v
          )
        );

        setMessage('Vacancy updated successfully.');
        setEditingId(null);

      } else {
        const createdVacancy = await apiRequest(API_URL, {
          method: 'POST',
          body: JSON.stringify(form)
        });

        setVacancies(previous => [
          createdVacancy,
          ...previous
        ]);

        setMessage('Vacancy successfully saved as DRAFT.');
      }

      setForm(initialForm);

    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function startEditing(vacancy) {
    setEditingId(vacancy.id);

    setForm({
      title: vacancy.title || '',
      description: vacancy.description || '',
      requiredSkills: vacancy.requiredSkills || '',
      location: vacancy.location || '',
      workMode: vacancy.workMode || 'ONSITE',
      applicationDeadline: vacancy.applicationDeadline || ''
    });

    setMessage('');
    setError('');

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }

  function cancelEditing() {
    setEditingId(null);
    setForm(initialForm);
    setMessage('');
    setError('');
  }

  async function publishVacancy(id) {
    if (actionLoading[id]) return;

    setError('');
    setMessage('');

    setActionLoading(previous => ({
      ...previous,
      [id]: 'publish'
    }));

    try {
      const updatedVacancy = await apiRequest(
        `${API_URL}/${id}/publish`,
        { method: 'POST' }
      );

      setVacancies(previous =>
        previous.map(v =>
          v.id === id ? updatedVacancy : v
        )
      );

      setApprovalStatus('APPROVED');
      setMessage('Vacancy published successfully.');

    } catch (err) {
      if (err.status === 403) {
        setApprovalStatus('PENDING');

        setError(
          'Publishing is unavailable. Your recruiter account may ' +
          'be awaiting approval or you may not have permission.'
        );
      } else {
        setError(err.message);
      }
    } finally {
      setActionLoading(previous => {
        const updated = { ...previous };
        delete updated[id];
        return updated;
      });
    }
  }

  async function closeVacancy(id) {
    if (actionLoading[id]) return;

    setError('');
    setMessage('');

    setActionLoading(previous => ({
      ...previous,
      [id]: 'close'
    }));

    try {
      const updatedVacancy = await apiRequest(
        `${API_URL}/${id}/close`,
        { method: 'POST' }
      );

      setVacancies(previous =>
        previous.map(v =>
          v.id === id ? updatedVacancy : v
        )
      );

      setMessage('Vacancy closed successfully.');

    } catch (err) {
      setError(err.message);
    } finally {
      setActionLoading(previous => {
        const updated = { ...previous };
        delete updated[id];
        return updated;
      });
    }
  }

  return (
    <div className="recruiter-vacancies">

      <h1>Manage Vacancies</h1>

      <p>
        Create and manage your internship opportunities.
      </p>

      <div className="approval-status">
        <h2>Recruiter Approval Status</h2>

        {approvalStatus === 'APPROVED' && (
          <p className="success">
            Your recruiter account is approved.
            You can publish vacancies.
          </p>
        )}

        {approvalStatus === 'PENDING' && (
          <p className="error">
            Publishing is unavailable. Your recruiter account
            may be awaiting approval or may not have permission.
          </p>
        )}

        {approvalStatus === 'UNKNOWN' && (
          <p>
            Your approval status is not connected yet.
            It will appear here once the Identity Service
            integration is configured.
          </p>
        )}
      </div>

      {message && (
        <div className="message success">
          {message}
        </div>
      )}

      {error && (
        <div className="message error">
          {error}
        </div>
      )}

      <h2>
        {editingId !== null
          ? 'Edit Vacancy'
          : 'Create New Vacancy'}
      </h2>

      <form onSubmit={handleSubmit}>

        <input
          name="title"
          placeholder="Internship title"
          value={form.title}
          onChange={handleChange}
          required
        />

        <input
          name="requiredSkills"
          placeholder="Required skills (e.g. Java, React, SQL)"
          value={form.requiredSkills}
          onChange={handleChange}
          required
        />

        <input
          name="location"
          placeholder="Location"
          value={form.location}
          onChange={handleChange}
          required
        />

        <label>Work Mode</label>

        <select
          name="workMode"
          value={form.workMode}
          onChange={handleChange}
          required
        >
          <option value="ONSITE">On-site</option>
          <option value="REMOTE">Remote</option>
          <option value="HYBRID">Hybrid</option>
        </select>

        <textarea
          name="description"
          placeholder="Job description"
          value={form.description}
          onChange={handleChange}
          required
        />

        <label>Application Deadline</label>

        <input
          type="date"
          name="applicationDeadline"
          value={form.applicationDeadline}
          onChange={handleChange}
          min={new Date().toISOString().split('T')[0]}
          required
        />

        <button type="submit" disabled={loading}>
          {loading
            ? 'Saving...'
            : editingId !== null
              ? 'Update Vacancy'
              : 'Save Vacancy'}
        </button>

        {editingId !== null && (
          <button
            type="button"
            onClick={cancelEditing}
            disabled={loading}
          >
            Cancel Edit
          </button>
        )}

      </form>

      <h2>Your Vacancies</h2>

      {vacancies.length === 0 ? (

        <p>No vacancies created in this session yet.</p>

      ) : (

        vacancies.map(vacancy => (

          <div className="card" key={vacancy.id}>

            <h3>{vacancy.title}</h3>

            <p>
              <strong>Skills:</strong> {vacancy.requiredSkills}
            </p>

            <p>
              <strong>Location:</strong> {vacancy.location}
            </p>

            <p>
              <strong>Work Mode:</strong> {vacancy.workMode}
            </p>

            <p>
              <strong>Deadline:</strong> {vacancy.applicationDeadline}
            </p>

            <p>
              <strong>Status:</strong> {vacancy.status}
            </p>

            {vacancy.status === 'DRAFT' && (
              <>
                <button
                  type="button"
                  onClick={() => startEditing(vacancy)}
                  disabled={!!actionLoading[vacancy.id]}
                >
                  Edit Vacancy
                </button>

                <button
                  type="button"
                  onClick={() => publishVacancy(vacancy.id)}
                  disabled={!!actionLoading[vacancy.id]}
                >
                  {actionLoading[vacancy.id] === 'publish'
                    ? 'Publishing...'
                    : 'Publish Vacancy'}
                </button>
              </>
            )}

            {vacancy.status === 'PUBLISHED' && (
              <button
                type="button"
                onClick={() => closeVacancy(vacancy.id)}
                disabled={!!actionLoading[vacancy.id]}
              >
                {actionLoading[vacancy.id] === 'close'
                  ? 'Closing...'
                  : 'Close Vacancy'}
              </button>
            )}

          </div>

        ))

      )}

    </div>
  );
}
