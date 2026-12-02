# JobApp

Spring Boot REST API for job-post CRUD with JWT access and refresh tokens.

## Technology stack

- Java 17
- Spring Boot 4.2.0
- Spring Security + OAuth2 Resource Server (HS256 JWT)
- Spring Data JPA
- MySQL (`agilesh`) for local/runtime data
- H2 for automated tests
- Maven Wrapper 3.10.2
- Lombok (entities only)

## Features

- Username/password login for an in-memory admin user
- Access JWT (15 minutes) and refresh JWT (7 days)
- Refresh-token persistence, rotation, and revocation
- Job CRUD with Bean Validation
- JSON error responses for validation and authentication failures

## Project structure

```text
src/main/java/com/agilesh/jobapp/
├── JobappApplication.java
├── config/          # Security, authentication, JWT beans
├── controller/      # Auth and Job HTTP endpoints
├── service/auth/    # Login and refresh-token orchestration
├── service/job/     # Job business logic
├── repository/      # JPA repositories
├── model/           # JPA entities
├── dto/auth|job|error/
├── mapper/          # Job DTO <-> entity mapping
├── security/jwt/    # Token generation and type validation
├── security/        # Authentication entry point
└── exception/       # Domain exceptions and global handler
```

## Source file guide

| File | Purpose |
|------|---------|
| `JobappApplication.java` | Starts Spring Boot |
| `AuthenticationConfig.java` | Password encoder, in-memory admin, AuthenticationManager |
| `SecurityConfig.java` | HTTP security and JWT resource server |
| `JwtConfig.java` | JWT secret, encoder, access/refresh decoders |
| `AuthController.java` | `/api/auth` endpoints |
| `JobController.java` | `/api/jobs` endpoints |
| `AuthService.java` | Authenticates credentials and issues tokens |
| `RefreshTokenService.java` | Issues, rotates, and revokes refresh tokens |
| `JobService.java` | Job CRUD operations |
| `JobRepo.java` / `RefreshTokenRepo.java` | Database access |
| `JobPost.java` / `RefreshToken.java` | JPA entities |
| DTOs under `dto/` | Request/response records |
| `JobPostMapper.java` | Maps job DTOs and entities |
| `JwtTokenService.java` | Builds signed JWTs |
| `JwtTokenTypeValidator.java` | Enforces ACCESS vs REFRESH |
| `TokenType.java` | ACCESS / REFRESH enum |
| `RestAuthenticationEntryPoint.java` | JSON 401 for bearer failures |
| `GlobalExceptionHandler.java` | Maps exceptions to HTTP responses |
| `JobNotFoundException.java` | Missing job |
| `InvalidRefreshTokenException.java` | Bad/revoked refresh token |

## Architecture

```text
Login:   AuthController -> AuthService -> AuthenticationManager
                                   -> RefreshTokenService -> JwtTokenService + RefreshTokenRepo

Jobs:    JobController -> JobService -> JobPostMapper + JobRepo
```

Protected job routes require `Authorization: Bearer <accessToken>`.

## Required environment variables

Set these in PowerShell before starting the app:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "<your-admin-password>"
$env:JWT_SECRET = "<base64-secret-decoding-to-at-least-32-bytes>"
```

Example JWT secret (development only):

```powershell
$env:JWT_SECRET = "c2VjcmV0LWtleS1mb3Itam9iYXBwLWRldi1vbmx5LTEyMzQ1Ng=="
```

If credentials were previously committed in `application.properties`, rotate them. Editing the file does not remove them from Git history.

## MySQL

- Database name: `agilesh`
- Tables used: `job_post`, `job_post_tech_stack`, `refresh_token`
- Schema updates use `spring.jpa.hibernate.ddl-auto=update` (non-destructive for existing columns)

## Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

API base URL: `http://localhost:8080`

## Run tests

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

Tests use H2 and never touch MySQL.

## API endpoints

Public:

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

Protected (Bearer access token):

- `GET /api/jobs`
- `GET /api/jobs/{id}`
- `POST /api/jobs`
- `PUT /api/jobs/{id}`
- `DELETE /api/jobs/{id}`

See `post.txt` for Postman request bodies and expected responses.

## Postman quick start

1. `POST /api/auth/login` with admin username/password
2. Save `accessToken` and `refreshToken`
3. Call job endpoints with header `Authorization: Bearer {{accessToken}}`
4. When access expires, `POST /api/auth/refresh` with the refresh token
5. `POST /api/auth/logout` to revoke the refresh token

## Security notes

- Access tokens are stateless; logout does not invalidate an already issued access JWT before expiry.
- Refresh tokens are stored in plaintext in MySQL. That is a known limitation of the current design.
