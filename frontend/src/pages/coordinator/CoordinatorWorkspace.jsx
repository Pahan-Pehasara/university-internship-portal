import Workspace from '../../Workspace'
import RecruiterApprovals from './RecruiterApprovals'
import PlacementManagement from './PlacementManagement'

export default function CoordinatorWorkspace() {
  return (
    <Workspace role="coordinator">
      {sessionExpired => (
        <>
          <RecruiterApprovals onSessionExpired={sessionExpired} />
          <PlacementManagement onSessionExpired={sessionExpired} />
        </>
      )}
    </Workspace>
  )
}
