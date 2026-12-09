
import React, { useState } from 'react';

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

export default function Applicants() {
  const [applicants, setApplicants] = useState(sampleApplicants);
  const [message, setMessage] = useState('');

  function updateStatus(id, newStatus) {
    setApplicants(previous =>
      previous.map(applicant =>
        applicant.id === id
          ? { ...applicant, status: newStatus }
          : applicant
      )
    );

    const applicant = applicants.find(item => item.id === id);

    setMessage(
      `${applicant.studentName}: status updated to ${newStatus}.`
    );
  }

  const totalApplicants = applicants.length;

  const shortlisted = applicants.filter(
    applicant => applicant.status === 'SHORTLISTED'
  ).length;

  const rejected = applicants.filter(
    applicant => applicant.status === 'REJECTED'
  ).length;

  const offers = applicants.filter(
    applicant => applicant.status === 'OFFERED'
  ).length;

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
        Actions are not connected to the backend yet.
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

      {applicants.map(applicant => (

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
