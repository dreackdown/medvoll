# Security Considerations

Stateless JWT API (Spring Security 7 + java-jwt) that stores patient data.

## Known issues: fix before any real deployment

Do not copy these patterns; flag them when touching the surrounding code.

1. **The JWT secret has a public fallback.** `application.properties` uses
   `${JWT_SECRET:12345678}`, in every profile. If the variable is missing in
   production, anyone can forge tokens. It should fail at startup instead. `docker-compose.yml` already
   refuses to start without it.
2. **Database credentials for local MySQL are committed** in
   `application-dev.properties`. Never reuse them elsewhere.
3. **The default profile is `dev`** (`${APP_PROFILE:dev}`). Deployments must set
   `APP_PROFILE=prod`.
4. **Token expiry depends on the server time zone.** `TokenService` reads the
   local time and assumes offset -03:00, so on a UTC server a 1-hour token
   lasts 4 hours. Use `Instant.now()`.
5. **Bad tokens are not handled.** `TokenService.getSubject` throws a plain
   `RuntimeException` inside `SecurityFilter`, outside the reach of
   `ApiExceptionHandler`; a token for a removed user causes a null pointer.
   Both should return 401.
6. **Internal messages reach the client.** The generic handler in
   `ApiExceptionHandler` returns `ex.getLocalizedMessage()`, which can expose
   SQL details.
7. **There is no authorization by role.** Every user gets `ROLE_USER` and can
   read and change all doctors, patients and appointments.
8. **Swagger UI and the API docs are public** in every profile.

## Rules

- Only `POST /login` and the API docs are public; everything else requires a
  token. Do not add `permitAll` without asking.
- Passwords use BCrypt. Never log them or return them in a DTO.
- Never return or accept a JPA entity in a controller; use the DTO records.
- Queries use derived methods or JPQL with bound parameters. Never concatenate
  input into a query.
- Production settings come from environment variables: `APP_PROFILE`,
  `JWT_SECRET`, `DATASOURCE_URL`, `DATASOURCE_USERNAME`, `DATASOURCE_PASSWORD`.

## Patient data

Name, email, phone, CPF and address are personal data, and an appointment with
a specialist can reveal health information, which is sensitive data under the
LGPD. Never log any of it, and use fictional data in tests and examples.

## When deploying to AWS

- Keep the database private, and store secrets in Secrets Manager or SSM.
- Set the container time zone deliberately. The booking and cancellation
  validators compare against `LocalDateTime.now()`, so a UTC container shifts
  those rules by 3 hours.
