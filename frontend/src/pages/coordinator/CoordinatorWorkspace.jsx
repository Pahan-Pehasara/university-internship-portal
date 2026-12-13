import Workspace from '../../Workspace'
import RecruiterApprovals from './RecruiterApprovals'
import PlacementManagement from './PlacementManagement'

export default function CoordinatorWorkspace() {
  return (
    <Workspace role="coordinator">
      {sessionExpired => (
        <div className="section-stack">
          <nav className="queue-nav" aria-label="Coordinator sections">
            <a href="#recruiter-approvals">Recruiter approvals</a>
            <a href="#accepted-offers">Accepted offers</a>
            <a href="#follow-up">Follow-up</a>
            <a href="#confirmed-placements">Confirmed placements</a>
          </nav>
          <RecruiterApprovals onSessionExpired={sessionExpired} />
          <PlacementManagement onSessionExpired={sessionExpired} />
        </div>
      )}
    </Workspace>
  )
}
