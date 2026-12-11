export default function Offers({ applications, onRespond }) {
  const offers = applications.filter((a) => a.status === 'OFFERED')

  return (
    <>
      <h1>My Offers</h1>
      {offers.length === 0 && <p>No pending offers.</p>}
      {offers.map((a) => (
        <div className="card" key={a.vacancyId}>
          <h3>{a.title}</h3>
          <p>{a.company}</p>
          <button onClick={() => onRespond(a.vacancyId, 'ACCEPTED')}>Accept</button>
          <button onClick={() => onRespond(a.vacancyId, 'DECLINED')}>Decline</button>
        </div>
      ))}
    </>
  )
}