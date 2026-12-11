# Civil Court Case API

An independent demo project with synthetic data. It is not affiliated with, endorsed by or
connected to any government body, ministry or court, and it holds no real court data.

A small REST API for civil case files, built to show security done properly rather than
decoratively: JWT authentication, four real roles, authorization enforced on the service layer,
and an audit trail written inside the same transaction as the change it records.

![The API driven from Swagger UI](docs/preview.gif)

**[Full demo (MP4)](docs/demo.mp4)**

## What it does

- A **citizen** files a case and can read only the cases they filed.
- A **court clerk** registers cases, assigns a judge, schedules hearings and moves case status.
- A **judge** sees only the cases assigned to them and records the decision on those cases.
- An **admin** manages user accounts and reads the audit trail.
- Every case-changing action writes an audit row: who, what, which case, when.

## Stack

| Layer | Choice |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.5.16 (Web, Security, Data JPA, Validation) |
| Auth | JWT signed with HMAC-SHA512 (`jjwt` 0.12.7), BCrypt password hashing, stateless session |
| Database | H2 in memory, schema in `schema.sql`, seed in `data.sql` |
| Tests | JUnit 5, MockMvc, AssertJ |
| Docs | springdoc-openapi 2.10.1, Swagger UI |
| Build | Maven |

## Run it

Requires JDK 17 and Maven 3.9 or newer.

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080` with a fresh in-memory database and synthetic seed data.

Log in and call the API:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo.clerk","password":"Demo#2026!"}' | jq -r .token)

curl -s http://localhost:8080/api/cases -H "Authorization: Bearer $TOKEN"
```

## Demo accounts

All seeded accounts share the password `Demo#2026!`. The names are placeholders on purpose.

| Username | Role |
| --- | --- |
| `demo.citizen1` | CITIZEN |
| `demo.citizen2` | CITIZEN |
| `demo.clerk` | COURT_CLERK |
| `demo.judge1` | JUDGE |
| `demo.judge2` | JUDGE |
| `demo.admin` | ADMIN |

Five synthetic cases are seeded: `CC-2026-000101` to `CC-2026-000105`, two of them with hearings
and one already decided.

## Roles and permissions

| Action | CITIZEN | COURT_CLERK | JUDGE | ADMIN |
| --- | --- | --- | --- | --- |
| Log in, read own profile | yes | yes | yes | yes |
| File a case | yes | yes | no | no |
| Read a case | own cases only | any case | assigned cases only | any case |
| List cases | own cases only | all | assigned only | all |
| Change case status | no | yes | no | no |
| Assign a judge | no | yes | no | no |
| Schedule a hearing | no | yes | no | no |
| Record a decision | no | no | assigned cases only | no |
| Read a case's audit trail | no | yes | no | yes |
| Create, update, disable users | no | no | no | yes |
| Read the global audit trail | no | no | no | yes |

Role checks live on the service methods with `@PreAuthorize`. Ownership checks (this citizen filed
this case, this judge is assigned to this case) run inside the service, because they depend on the
row, not only on the role. Controllers stay thin.

## Explore the API in the browser

With the app running, open <http://localhost:8080/swagger-ui.html>. The generated OpenAPI document
is at <http://localhost:8080/v3/api-docs>. Only those docs paths are open without a token: every
`/api/**` endpoint still needs a valid JWT, so a call your role may not make comes back as 403 from
the page too.

To call a protected endpoint from the page:

1. Open **Authentication -> POST /api/auth/login**, choose *Try it out*, send a demo account such as
   `{"username":"demo.clerk","password":"Demo#2026!"}`, and copy the `token` from the response.
2. Click **Authorize** at the top of the page, paste the token, and authorize. Swagger UI then sends
   `Authorization: Bearer <token>` on every call you make from the page.
3. Pick any endpoint, *Try it out*, *Execute*. Try `GET /api/admin/users` with a clerk token to see
   the role checks still answer 403.

## Endpoints

| Method | Path | Allowed for |
| --- | --- | --- |
| POST | `/api/auth/login` | public |
| GET | `/api/auth/me` | any authenticated user |
| POST | `/api/cases` | CITIZEN, COURT_CLERK |
| GET | `/api/cases` | any authenticated user, filtered by role |
| GET | `/api/cases/{id}` | owner, assigned judge, clerk, admin |
| PATCH | `/api/cases/{id}/status` | COURT_CLERK |
| POST | `/api/cases/{id}/judge` | COURT_CLERK |
| POST | `/api/cases/{id}/hearings` | COURT_CLERK |
| POST | `/api/cases/{id}/decision` | the assigned JUDGE |
| GET | `/api/cases/{id}/audit` | COURT_CLERK, ADMIN |
| GET | `/api/admin/users` | ADMIN |
| POST | `/api/admin/users` | ADMIN |
| PATCH | `/api/admin/users/{id}` | ADMIN |
| GET | `/api/admin/audit` | ADMIN |

### Login

```http
POST /api/auth/login
Content-Type: application/json

{"username":"demo.clerk","password":"Demo#2026!"}
```

```http
HTTP/1.1 200

{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJkZW1vLmNsZXJrIiwicm9sZSI6IkNPVVJUX0NMRVJLIiwiaWF0IjoxNzk3MDAwMDYwLCJleHAiOjE3OTcwMDM2NjB9.FjNMrvUhz5708f-7P1oOlBsuhSKW_oc-HNUz7GtcGo6TYZgplJPdEIDUg8DNXGZy5lJa78YkztxlZi6k3-Izzg",
  "tokenType": "Bearer",
  "expiresInSeconds": 3600,
  "user": {"id": 2, "username": "demo.clerk", "fullName": "Demo Court Clerk", "role": "COURT_CLERK", "enabled": true}
}
```

### File a case

```http
POST /api/cases
Authorization: Bearer <token>
Content-Type: application/json

{"subject":"Demo dispute over a repair bill","plaintiffName":"Demo Plaintiff A","defendantName":"Demo Defendant B"}
```

```http
HTTP/1.1 201

{
  "id": 6,
  "caseNumber": "CC-2026-001001",
  "subject": "Demo dispute over a repair bill",
  "plaintiffName": "Demo Plaintiff A",
  "defendantName": "Demo Defendant B",
  "status": "SUBMITTED",
  "assignedJudge": null,
  "filedBy": "demo.clerk",
  "createdAt": "2026-12-11T16:41:01",
  "updatedAt": "2026-12-11T16:41:01",
  "hearings": [],
  "decision": null
}
```

### Read a case

```http
GET /api/cases/2
Authorization: Bearer <clerk token>
```

```http
HTTP/1.1 200

{
  "id": 2,
  "caseNumber": "CC-2026-000102",
  "subject": "Demo dispute over a rental deposit",
  "plaintiffName": "Demo Plaintiff A",
  "defendantName": "Demo Defendant C",
  "status": "SCHEDULED",
  "assignedJudge": "demo.judge1",
  "filedBy": "demo.citizen1",
  "createdAt": "2026-11-04T11:40:00",
  "updatedAt": "2026-11-20T13:00:00",
  "hearings": [
    {"id": 3, "hearingDate": "2027-02-10T09:30:00", "courtroom": "Courtroom 3", "notes": "Witness hearing.", "scheduledBy": "demo.clerk"}
  ],
  "decision": null
}
```

### Errors use one shape

Every failure, including 401 and 403, returns the same JSON object:

```json
{
  "timestamp": "2026-12-11T16:41:01",
  "status": 403,
  "error": "FORBIDDEN",
  "message": "You are not allowed to access case CC-2026-000103",
  "path": "/api/cases/3"
}
```

Validation failures add a `fieldErrors` map:

```json
{
  "timestamp": "2026-12-11T16:41:01",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Request validation failed",
  "path": "/api/cases",
  "fieldErrors": {"plaintiffName": "plaintiffName is required", "subject": "subject is required"}
}
```

Status codes in use: 200, 201, 400 (validation or bad input), 401 (no valid token, wrong password),
403 (authenticated but not allowed), 404 (unknown case or user), 409 (state conflict, such as a second
decision on the same case), 500.

## How the security works

1. `POST /api/auth/login` goes through `AuthenticationManager`, which loads the user through
   `AppUserDetailsService` and checks the BCrypt hash. On success `JwtService` issues a token whose
   subject is the username and which carries the role as a claim.
2. `JwtAuthenticationFilter` runs once per request, verifies the signature and expiry, then puts a
   `UsernamePasswordAuthenticationToken` with `ROLE_*` authorities in the security context. A missing
   or broken token leaves the request anonymous.
3. The filter chain is stateless (`SessionCreationPolicy.STATELESS`), CSRF is off because no cookie
   session exists, and every path except `/api/auth/login` and the documentation paths
   (`/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`) requires authentication. Only the docs
   are opened up; every `/api/**` endpoint still needs a valid token.
4. `@EnableMethodSecurity` plus `@PreAuthorize` on service methods enforces the role rules. Ownership
   rules (citizen owns the case, judge is assigned to it) are checked in the service against the row.
5. The difference between 401 and 403 is kept deliberately: `RestAuthenticationEntryPoint` answers 401
   for anonymous callers, and the exception handler answers 403 when the caller is authenticated but
   not allowed. The handler inspects the security context so a denial that bubbles up from method
   security does not turn into a 401 for a logged-in user.

## Audit trail

`AuditService` writes a row for every case-changing action: `CASE_CREATED`, `CASE_STATUS_CHANGED`,
`JUDGE_ASSIGNED`, `HEARING_SCHEDULED`, `DECISION_RECORDED`, plus `USER_CREATED` and `USER_UPDATED` for
accounts. The write happens in the same transaction as the change, so a failed change leaves no audit
row. Read it per case with `GET /api/cases/{id}/audit` or globally with `GET /api/admin/audit`.

## Run the tests

```bash
mvn test
```

The suite starts the real Spring context against the seeded H2 database and drives it through
MockMvc with real JWTs obtained from `/api/auth/login`. It covers:

- login success, wrong password (401), blank password (400)
- a request with no token (401) and with a broken token (401, not 500)
- a citizen reading their own case, and a citizen blocked (403) from another citizen's case
- a citizen's case list containing only their own cases
- a judge limited to assigned cases, and a judge blocked from another judge's case
- an unknown case returning 404
- a clerk registering a case, with the `CASE_CREATED` audit row checked afterwards
- a citizen forbidden from scheduling a hearing, a clerk allowed to
- the assigned judge recording a decision, a second decision refused (409)
- a clerk refused when forcing a case to DECIDED through the status endpoint (409)
- a judge blocked from a case not assigned to them, a clerk blocked from recording a decision
- validation failures on case creation, hearing date and decision summary
- admin user creation, duplicate username (409), an admin blocked from disabling their own account
- a citizen and a clerk blocked from admin endpoints

## Project layout

```
src/main/java/com/mostafashaban/civilcourt
  config/        SecurityConfig (filter chain, password encoder, method security)
  security/      JwtService, JwtAuthenticationFilter, AppUserDetailsService, entry point, denied handler
  domain/        AppUser, Role, CourtCase, CaseStatus, Hearing, Decision, AuditLog
  repository/    Spring Data JPA repositories
  service/       CaseService, HearingService, DecisionService, AdminUserService, AuthService, AuditService
  web/           controllers, DTOs, the single error shape and its handler
src/main/resources
  application.yml, schema.sql, data.sql
src/test/java/com/mostafashaban/civilcourt
  AuthenticationTest, CaseAccessTest, CaseWorkflowTest, AdminUserTest
```

## Ideas to extend

1. **Document upload with virus scanning and signed URLs.** Attach filings to a case, scan them, store
   them in object storage and hand out short-lived signed links instead of proxying bytes.
2. **Hearing notifications.** Remind the parties and the judge before a hearing, by email or SMS, with a
   retryable outbox table so a failed send is not lost.
3. **E-signature.** Let the judge sign a decision and store a verifiable signature record next to it.
4. **Arabic and English fields.** Store bilingual subject and decision text, and pick the language per
   request through `Accept-Language`.
5. **Full-text search over case documents.** Index the case text and return ranked matches with
   highlights, scoped by the same role rules as the rest of the API.
6. **Reporting dashboards.** Case load per judge, time from filing to decision, hearings per courtroom,
   built from the audit table.

## Limitations

This is a learning project, so a few things are deliberately simple: H2 in memory (data resets on
restart), a single JWT with no refresh token or revocation list, no rate limiting on login, and a demo
secret in `application.yml` that a real deployment would take from the environment.

## License

MIT, see [LICENSE](LICENSE).
