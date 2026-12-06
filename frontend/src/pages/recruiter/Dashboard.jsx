
import React from 'react';

export default function Dashboard() {
  return (
    <div className="recruiter-dashboard">
      <h1>Recruiter Dashboard</h1>
      <p>Welcome to your University Internship Portal.</p>

      <div className="dashboard-cards">
        <div className="card">
          <h3>Active Vacancies</h3>
          <h2>0</h2>
        </div>

        <div className="card">
          <h3>Applications</h3>
          <h2>0</h2>
        </div>

        <div className="card">
          <h3>Offers Issued</h3>
          <h2>0</h2>
        </div>
      </div>
    </div>
  );
}
