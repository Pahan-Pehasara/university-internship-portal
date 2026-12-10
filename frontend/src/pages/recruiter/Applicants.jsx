
import React, { useEffect, useState } from 'react';

const sampleApplicants = [
  {
    id: 1,
    studentName: 'Kasun Perera',
    email: 'kasun@example.com',
    vacancyTitle: 'Software Engineering Intern',
    appliedDate: '2026-12-05',
    status: 'SUBMITTED'
  },
  {
    id: 2,
    studentName: 'Amaya Fernando',
    email: 'amaya@example.com',
    vacancyTitle: 'Software Engineering Intern',
    appliedDate: '2026-12-06',
    status: 'SUBMITTED'
  },
  {
    id: 3,
    studentName: 'Nimal Silva',
    email: 'nimal@example.com',
    vacancyTitle: 'Frontend React Intern',
    appliedDate: '2026-12-07',
    status: 'SHORTLISTED'
  },
  {
    id: 4,
    studentName: 'Tharushi Jayawardena',
    email: 'tharushi@example.com',
    vacancyTitle: 'Frontend React Intern',
    appliedDate: '2026-12-08',
    status: 'SUBMITTED'
  }
];

const STORAGE_KEY = 't09_recruiter_applicants';

export default function Applicants() {
  const [applicants, setApplicants] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      return saved ? JSON.parse(saved) : sampleApplicants;
    } catch {
      return sampleApplicants;
    }
  });

  const [message, setMessage] = useState('');
  const [search, setSearch] = useState('');

  // Save applicant statuses in the browser
  useEffect(() => {
    localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify(applicants)
    );
  }, [applicants]);

  // Update applicant status
  function updateStatus(id, newStatus) {
    const applicant = applicants.find(
      item => item.id === id
    );

    if (!applicant) return;

    setApplicants(previous =>
      previous.map(item =>
        item.id === id
          ? { ...item, status: newStatus }
          : item
      )
    );

    setMessage(
      `${applicant.studentName}: status updated to ${newStatus}.`
    );
  }

  // Applicant statistics
  const totalApplicants = applicants.length;

  const shortlisted = applicants.filter(
    item => item.status === 'SHORTLISTED'
  ).length;

  const rejected = applicants.filter(
    item => item.status === 'REJECTED'
  ).length;

  const offers = applicants.filter(
    item => item.status === 'OFFERED'
  ).length;

  // Search applicants by name or email
  const filteredApplicants = applicants.filter(item =>
    item.studentName.toLowerCase().includes(search.toLowerCase()) ||
    item.email.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div style={{
      maxWidth: '1100px',
      margin: '30px auto',
      padding: '20px'
    }}>

      <h1>Applicant Review</h1>

      <p>
        Review applications submitted for your internship vacancies.
      </p>

      <div style={{
        background: '#fff3cd',
        padding: '12px',
        borderRadius: '6px',
        marginBottom: '20px',
        color: '#664d03'
      }}>
        Demo mode: Sample applicants are displayed.
        Status changes are saved locally in this browser.
        Backend integration is still pending.
      </div>

      {message && (
        <div style={{
          background: '#d1e7dd',
          color: '#0f5132',
          padding: '12px',
          marginBottom: '20px',
          borderRadius: '6px'
        }}>
          {message}
        </div>
      )}

      {/* Applicant statistics */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))',
        gap: '15px',
        marginBottom: '30px'
      }}>

        <div className="card">
          <h3>Total Applicants</h3>
          <h2>{totalApplicants}</h2>
        </div>

        <div className="card">
          <h3>Shortlisted</h3>
          <h2>{shortlisted}</h2>
        </div>

        <div className="card">
          <h3>Rejected</h3>
          <h2>{rejected}</h2>
        </div>

        <div className="card">
          <h3>Offers Issued</h3>
          <h2>{offers}</h2>
        </div>

      </div>

      <h2>Applications</h2>

      {/* Search */}
      <input
        type="search"
        placeholder="Search by student name or email..."
        value={search}
        onChange={event => setSearch(event.target.value)}
        style={{
          width: '100%',
          maxWidth: '450px',
          padding: '12px',
          marginBottom: '20px',
          borderRadius: '6px',
          border: '1px solid #ccc'
        }}
      />

      {filteredApplicants.length === 0 && (
        <p>No applicants found.</p>
      )}

      {/* Applicant list */}
      {filteredApplicants.map(applicant => (

        <div
          className="card"
          key={applicant.id}
          style={{
            marginBottom: '20px',
            padding: '20px'
          }}
        >

          <h3>{applicant.studentName}</h3>

          <p>
            <strong>Email:</strong> {applicant.email}
          </p>

          <p>
            <strong>Vacancy:</strong> {applicant.vacancyTitle}
          </p>

          <p>
            <strong>Applied Date:</strong> {applicant.appliedDate}
          </p>

          <p>
            <strong>Status:</strong>{' '}
            <span style={{ fontWeight: 'bold' }}>
              {applicant.status}
            </span>
          </p>

          {applicant.status === 'SUBMITTED' && (
            <>
              <button
                type="button"
                onClick={() =>
                  updateStatus(applicant.id, 'SHORTLISTED')
                }
              >
                Shortlist
              </button>

              <button
                type="button"
                onClick={() =>
                  updateStatus(applicant.id, 'REJECTED')
                }
                style={{ marginLeft: '10px' }}
              >
                Reject
              </button>
            </>
          )}

          {applicant.status === 'SHORTLISTED' && (
            <>
              <button
                type="button"
                onClick={() =>
                  updateStatus(applicant.id, 'OFFERED')
                }
              >
                Make Offer
              </button>

              <button
                type="button"
                onClick={() =>
                  updateStatus(applicant.id, 'REJECTED')
                }
                style={{ marginLeft: '10px' }}
              >
                Reject
              </button>
            </>
          )}

        </div>
      ))}

    </div>
  );
}
