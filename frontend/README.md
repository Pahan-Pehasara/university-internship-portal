# University Internship Portal frontend

The React app uses the Identity session cookie for student, recruiter and coordinator screens. Use one browser address throughout the demo. Separate browser profiles or contexts let you sign in as different roles at the same time.

## Run locally

Install Java 21 and a Node.js version supported by the frontend dependencies. Use one terminal for each service and a fourth for the frontend. Start each command from its indicated directory.

| Directory | Port | PowerShell command |
| --- | --- | --- |
| `identity-service` | 8081 | `./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local-auth"` |
| `listings-service` | 8082 | `./mvnw.cmd spring-boot:run` |
| `placement-service` | 8083 | `./mvnw.cmd spring-boot:run` |
| `frontend` | 5173 | Run `npm ci`, then `npm run dev` |

Set `PORTAL_DEMO_PASSWORD` in the Identity terminal before starting it. Set the same `PORTAL_LISTINGS_API_KEY` in the Identity and Listings terminals so Listings can verify recruiter approval. On macOS or Linux use `./mvnw` and export the variables in the corresponding shells.

Open the URL printed by Vite. The local Java services expose `/actuator/health`. The seeded accounts are `student@example.com`, `recruiter@example.com` and `coordinator@example.com`. Use the configured demo password. The recruiter starts pending, so use a coordinator account to approve it before publishing. Identity stores profiles and CVs locally. Listings and Placement use in-memory databases by default, so restart those services only when you are ready to reseed the demo.

## Routes and API contracts

| Workspace | Routes | API paths and sample fields |
| --- | --- | --- |
| Student | `/student/vacancies`, `/student/profile`, `/student/applications`, `/student/offers` | Listings serves `/api/vacancies/search`. Identity profile payloads use `programme`, `skills`, `phone`, and `contactEmail`. CV upload sends multipart field `file`. Placement accepts `{"vacancyId":1}` at `POST /api/applications`, lists `id`, `vacancyId`, `status` and `createdAt` at `GET /api/applications/me`, and accepts `{"decision":"ACCEPT"}` or `{"decision":"DECLINE"}` at `PATCH /api/placements/offers/{id}/response`. |
| Recruiter | `/recruiter/vacancies`, `/recruiter/applicants` | Listings returns owned vacancies at `/api/vacancies/me`. Placement returns applicant `id`, `studentId`, `vacancyId`, `status` and timestamps at `/api/recruiter/vacancies/{id}/applications`. Shortlist, reject and offer are POST actions under `/api/recruiter/applications/{id}` and return the updated application. |
| Coordinator | `/coordinator` | Identity serves `/api/auth/recruiters/pending` and recruiter approve actions. Placement serves accepted offers, confirmed placements and follow-up records under `/api/placements`, plus `POST /api/placements/{id}/confirm`. |

Vite proxies those API requests to the local services. The browser passes Identity's cookie on same-origin requests. Use the service response for saved changes, show failures beside the action or field, and put sign-in back on screen when the session expires.

Run `npm run lint` and `npm run build` from `frontend` before opening a PR.
