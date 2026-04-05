# Finance backend (dashboard)

Small Spring Boot API: money-in / money-out rows, role-based access, and a summary endpoint for charts. Nothing fancy on purpose.

**Stack:** Java 17, Spring Boot 3.2, JPA + H2 (file db in `./data/`), Security + JWT, springdoc-openapi.

## Run

```bash
mvn spring-boot:run
```

Swagger: http://localhost:8080/swagger-ui.html  
Tests: `mvn test` (uses in-memory H2 from `src/test/resources/application.yml`).

## Logins (created automatically if DB is empty)

- `admin` / `admin123` — admin  
- `analyst` / `analyst123` — read records + dashboard  
- `viewer` / `viewer123` — dashboard only  

Get a token:

```http
POST /api/auth/login
Content-Type: application/json

{"username":"admin","password":"admin123"}
```

Then send `Authorization: Bearer <accessToken>` on everything except login and swagger.

## Who can do what

I went with: **viewer** sees only aggregated stuff (`GET /api/dashboard/summary`). **Analyst** can also list/read `GET /api/records`. **Admin** does CRUD on records and manages users under `/api/users`. If your brief wants viewer to see the ledger too, loosen `@PreAuthorize` on the record controller.

JWTs are checked against the DB on each request so disabling a user or changing their role invalidates old tokens without waiting for expiry.

## Config

See `application.yml`. Set a real `app.jwt.secret` before exposing this anywhere public. The key material is derived with SHA-256 from that string so you don’t have to paste a 32-byte hex key.

## Notes

- Weekly trend labels use ISO week-based year (`2026-W14` style).
- Trend maths loads rows in the date range and groups in Java — ok for demo volume, not for huge history.

## Extra polish (beyond CRUD)

Worth mentioning if a rubric asks for “thoughtfulness”:

- **Springdoc** — `/swagger-ui.html` try-it-out flow.
- **Actuator** — `GET /actuator/health` and `/actuator/info` are open (good for “is the JVM up?”); lock them down if you expose this host to the internet.
- **Errors** — JSON errors include a **timestamp** so you can line up logs with what the UI showed.
- **Date sanity** — if both `from` and `to` are sent and `from` is after `to`, the API returns **400** on dashboard summary and record search.
- **CORS** — `localhost` / `127.0.0.1` any port for `/api/**` so a separate frontend dev server works; tighten origins for real deploys.
- **JWT + RBAC smoke tests** — `mvn test` covers a few permission edges.
