# Security Considerations

Stateless JWT API (Spring Security 7 + java-jwt) that stores patient data.

## Known issues: fix before any real deployment

Do not copy these patterns; flag them when touching the surrounding code.

1. **Database credentials for local MySQL are committed** in
   `application-dev.properties`. Never reuse them elsewhere.
2. **The default profile is `dev`** (`${APP_PROFILE:dev}`), which has a public
   JWT secret. Deployments must set `APP_PROFILE=prod`.
3. **There is no authorization by role.** Every user gets `ROLE_USER` and can
   read and change all doctors, patients and appointments.
4. **Swagger UI and the API docs are public** in every profile.
5. **Malformed JSON returns the parser message** in the 400 response, which can
   expose class names.
6. **There is no limit on login attempts.**

## Tokens and errors

- `JWT_SECRET` has no default outside `dev`. `TokenService` refuses to start
  with fewer than 32 bytes.
- Tokens last 1 hour. A malformed, forged or expired token, or one from a
  removed user, gets 401 from `SecurityFilter`. A missing token gets 403.
- Unexpected errors are logged and return a generic 500. Never put an exception
  message in that response.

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
