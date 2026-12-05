export default function Applications({ applications }) {
  return (
    <>
      <h1>My Applications</h1>
      {applications.map((a) => (
        <div className="card" key={a.vacancyId}>
          <h3>{a.title}</h3>
          <p>{a.company}</p>
          <p>Status: <strong>{a.status}</strong></p>
        </div>
      ))}
    </>
  )
}