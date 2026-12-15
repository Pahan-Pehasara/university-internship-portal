# University Internship Portal

PUSL2109 Advanced Software Engineering group project. Students find vacancies and apply for internships, recruiters manage vacancies and review applicants, and university coordinators approve recruiters and confirm placements.

## Application structure

| Directory | Technology | Local port | Responsibility |
| --- | --- | --- | --- |
| `frontend` | React and Vite | 5173 | Student, Recruiter and Coordinator workspaces |
| `identity-service` | Java and Spring Boot | 8081 | Sign-in, roles, recruiter approval, profiles and CVs |
| `listings-service` | Java and Spring Boot | 8082 | Vacancy management, publishing, search and filters |
| `placement-service` | Java and Spring Boot | 8083 | Applications, applicant review, offers, placement confirmation and follow-up |

Vite forwards browser API requests to the local services. The Spring Boot services communicate through REST APIs and use H2 for local data storage.

## Prerequisites

- Java 21 JDK. Check the active version with `java -version`.
- Node.js 22.12 or newer with npm. Check with `node --version` and `npm --version`.
- Internet access on the first run to download Maven and npm dependencies.

Each backend includes its own `pom.xml` and Maven Wrapper. The frontend uses `npm ci` to install the versions in `frontend/package-lock.json`.

## Run locally on Windows

Open the extracted source folder or Git checkout in VS Code. Start each of the four PowerShell terminals from the repository root. Keep each terminal open while using the portal.

### Terminal 1 — Identity

```powershell
Set-Location .\identity-service
$env:PORTAL_DEMO_PASSWORD = 'PortalDemo!42'
$env:PORTAL_LISTINGS_API_KEY = Read-Host 'Choose a local Listings API key'
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local-auth"
```

Choose a local key when prompted. Wait for `Started IdentityServiceApplication`.

### Terminal 2 — Listings

```powershell
Set-Location .\listings-service
$env:PORTAL_LISTINGS_API_KEY = Read-Host 'Enter the same local Listings API key'
.\mvnw.cmd spring-boot:run
```

Enter the same key as in Terminal 1 so Listings can verify recruiter approval. Wait for `Started ListingsServiceApplication`.

### Terminal 3 — Placement

```powershell
Set-Location .\placement-service
.\mvnw.cmd clean spring-boot:run
```

Wait for `Started PlacementServiceApplication`.

### Terminal 4 — Frontend

```powershell
Set-Location .\frontend
npm.cmd ci
npm.cmd run dev -- --host 127.0.0.1 --strictPort
```

Open [http://127.0.0.1:5173](http://127.0.0.1:5173) in Chrome or Edge. Use the same address throughout the demo so the browser keeps the session cookie.

On macOS or Linux, use `cd` to change directories, `./mvnw` for Maven, and `npm` for npm commands. Set the variables for each service with `export PORTAL_DEMO_PASSWORD='PortalDemo!42'` and `export PORTAL_LISTINGS_API_KEY='your-chosen-local-key'` where the Windows steps set them.

## Local demo accounts

Choose the matching workspace on the sign-in page. The password below is the example value set by the Identity startup command for the local demo profile.

| Workspace | Email | Demo password |
| --- | --- | --- |
| Student | `student@example.com` | `PortalDemo!42` |
| Recruiter | `recruiter@example.com` | `PortalDemo!42` |
| Coordinator | `coordinator@example.com` | `PortalDemo!42` |

## Assessment walkthrough

1. Sign in as Coordinator and approve the pending recruiter in **Recruiter Approvals**.
2. Sign in as Recruiter, create a vacancy with a future deadline, and publish it.
3. Sign in as Student, complete the profile, upload a sample PDF CV, and apply for the published vacancy.
4. Sign in as Recruiter, open the vacancy's applicants, shortlist the student, and make an offer.
5. Sign in as Student and accept the offer.
6. Sign in as Coordinator and confirm the placement from **Accepted Offers**.

Sign out when changing roles, or use separate browser profiles to keep multiple sessions open. In the default local setup, restarting Identity clears sessions and recruiter approvals. Restarting Listings or Placement clears the records in its in-memory H2 database.

## Health checks and builds

- [Identity health](http://127.0.0.1:8081/actuator/health)
- [Listings health](http://127.0.0.1:8082/actuator/health)
- [Placement health](http://127.0.0.1:8083/actuator/health)

Each backend should report `{"status":"UP"}` while running. To build and run the Java tests, run `.\mvnw.cmd clean verify` from each backend directory. To lint and build the frontend, run these commands from `frontend`:

```powershell
npm.cmd ci
npm.cmd run lint
npm.cmd run build
```

See the [frontend guide](frontend/README.md) for API routes and deployment configuration.
