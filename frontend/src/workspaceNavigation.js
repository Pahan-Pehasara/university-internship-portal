export const workspaces = {
  student: {
    label: 'Student',
    home: '/student/vacancies',
    pages: [
      { path: '/student/vacancies', label: 'Vacancies', title: 'Explore vacancies', icon: 'briefcase' },
      { path: '/student/applications', label: 'Applications', title: 'My applications', icon: 'list' },
      { path: '/student/offers', label: 'Offers', title: 'My offers', icon: 'mail' },
      { path: '/student/profile', label: 'Profile', title: 'My profile', icon: 'person' },
    ],
  },
  recruiter: {
    label: 'Recruiter',
    home: '/recruiter/dashboard',
    pages: [
      { path: '/recruiter/dashboard', label: 'Overview', title: 'Recruiter overview', icon: 'grid' },
      { path: '/recruiter/vacancies', label: 'Manage vacancies', title: 'Manage vacancies', icon: 'briefcase' },
      { path: '/recruiter/applicants', label: 'Review applicants', title: 'Review applicants', icon: 'list' },
    ],
  },
  coordinator: {
    label: 'Coordinator',
    home: '/coordinator',
    pages: [{ path: '/coordinator', label: 'Overview', title: 'Placement overview', icon: 'grid' }],
  },
}

export function getWorkspace(pathname) {
  const normalizedPath = pathname.toLowerCase().replace(/\/$/, '')
  const role = normalizedPath.split('/')[1]
  const workspace = Object.hasOwn(workspaces, role) ? workspaces[role] : workspaces.student
  const page = workspace.pages.find(item => item.path === normalizedPath) ?? workspace.pages[0]
  return { workspace, page }
}
