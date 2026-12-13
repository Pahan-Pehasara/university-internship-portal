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

## Deployment

Build the frontend with `npm ci` and `npm run build`, then serve `frontend/dist` from the HTTPS ingress. Route API requests before applying the SPA fallback. The Vite proxy is for local development.

| Path prefix | Private upstream |
| --- | --- |
| `/api/auth`, `/api/students` | Identity (8081) |
| `/api/vacancies` | Listings (8082) |
| `/api/applications`, `/api/recruiter`, `/api/placements` | Placement (8083) |

Return `index.html` for frontend navigation paths such as `/student/profile`, `/recruiter/applicants`, and `/coordinator`. Leave API errors and missing asset responses as HTTP errors. Keep `/api/internal/students` and service health endpoints on the private network. Preserve `Cookie` and `Set-Cookie` at the ingress, and set `PORTAL_SESSION_COOKIE_SECURE=true` for an HTTPS demo. Check each service's `/actuator/health` privately.

For a restricted single-instance demo, run Identity with the `local-auth` profile and inject `PORTAL_DEMO_PASSWORD` and `PORTAL_LISTINGS_API_KEY` from the secret store. Inject the same API key into Listings. Set `IDENTITY_SERVICE_URL` in Listings and Placement, and `LISTINGS_SERVICE_URL` in Placement, to private service URLs. Identity binds to loopback by default. Use `PORTAL_IDENTITY_BIND_ADDRESS` for a private container listener when needed.

Mount durable storage and set `PORTAL_IDENTITY_DB_URL`, `LISTINGS_DB_URL`, and `PLACEMENT_DB_URL` to separate file-backed H2 databases on that storage. Set `PORTAL_CV_STORAGE_DIR` to a durable directory. Local-auth sessions and recruiter approval state are held in memory and reset on Identity restart. Published vacancies, application and placement records, profiles, and CVs use the configured stores.

A public instance requires a production account and session provider implementing the existing Identity contract, durable account and approval storage, and a database configuration suitable for the target. The repository contains no public authentication provider or configured hosting target.
