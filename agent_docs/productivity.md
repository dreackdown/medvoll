# Productivity & Tooling

Solo developer on Windows with IntelliJ IDEA. The repository is on GitHub, and
`gh` and Docker are installed.

## Local environment

```
cp .env.example .env                      # then fill it in
docker compose up -d medvoll-mysql        # database only, for ./mvnw
docker compose up -d --build              # database + API (build the jar first)
docker compose logs -f medvoll-api
```

`DB_PASSWORD` must match `application-dev.properties` to run the app or the
tests outside Docker. The data is in the `medvoll-mysql-data` volume, which
`docker compose down -v` deletes.

`MedicoRepositoryTest`, `FluxoApiTest` and `DetalhamentoTest` use the
`medvoll_test` schema; the other tests load the default `dev` profile.

## Build notes

- Save `.properties` files as UTF-8, or Maven fails with
  `MalformedInputException`.
- If port 8080 is taken, add
  `-Dspring-boot.run.arguments=--server.port=8081` to `./mvnw spring-boot:run`,
  or set `API_PORT` in `.env` for Docker.
- On Windows, stop a running jar before `clean`: it locks `target/`.

```
# One test class or method
./mvnw test -Dtest=MedicoControllerTest#methodName
```

## Useful locally

- Swagger UI: http://localhost:8080/swagger-ui.html
- The `dev` profile logs the SQL, which helps spot N+1 queries.
- There is no user registration endpoint and no seed data: insert a row in
  `usuarios` with a BCrypt password to be able to log in.
