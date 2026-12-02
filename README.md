# JobApp

Spring Boot REST API for job posts, secured with JWT.

**Stack:** Java 17, Spring Boot 4.2.0, Spring Security, Spring Data JPA, MySQL, jjwt, Lombok.

## Structure

```
com.agilesh.jobapp
├── JobappApplication
├── entity/       JobPost, AppUser, Role
├── dto/          request/response records + ErrorResponseDTO
├── repository/   JobRepository, UserRepository
├── service/      JobService, AuthService
├── controller/   JobController, AuthController
├── exception/    GlobalExceptionHandler (the only exception class)
├── security/     JwtService, JwtAuthFilter, CustomUserDetailsService, SecurityExceptionHandler
└── config/       SecurityConfig, AdminSeeder
```

Flow: `Controller -> Service -> Repository`. Security: `JwtAuthFilter` reads the Bearer token on every request.

## Environment variables (PowerShell)

```powershell
$env:DB_PASSWORD    = "<mysql-password>"
$env:ADMIN_PASSWORD = "<admin-password>"
$env:JWT_SECRET     = "<base64 string that decodes to 32+ bytes>"
# optional: DB_USERNAME (default root), ADMIN_USERNAME (default admin)
```

Dev-only secret example: `c2VjcmV0LWtleS1mb3Itam9iYXBwLWRldi1vbmx5LTEyMzQ1Ng==`

## Run

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

## Endpoints

| Method | URL | Access |
|--------|-----|--------|
| POST | `/api/auth/register` | public (creates a USER) |
| POST | `/api/auth/login` | public |
| GET | `/api/jobs`, `/api/jobs/{id}` | any logged-in user |
| POST | `/api/jobs` | ADMIN |
| PUT | `/api/jobs/{id}` | ADMIN |
| DELETE | `/api/jobs/{id}` | ADMIN |

Send `Authorization: Bearer <accessToken>` on `/api/jobs` calls.

Login/register body: `{"username": "admin", "password": "..."}`

Job body:
```json
{
  "postProfile": "Java Developer",
  "postDesc": "Build backend services with Spring Boot.",
  "reqExperience": 2,
  "postTechStack": ["Java", "Spring Boot", "MySQL"]
}
```

Errors (all endpoints) share one shape: `timestamp, status, error, message, path, fieldErrors`.
Statuses: 400 validation, 401 bad login/missing token, 403 wrong role, 404 not found, 409 username taken (all via ResponseStatusException).
