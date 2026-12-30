# Productivity & Tooling

Solo developer on Windows with IntelliJ IDEA. The repository is on GitHub, and
`gh` and Docker are installed.

## Local database

MySQL 8 runs in the `medvoll-mysql` container, on localhost:3306, with data in
the `medvoll-mysql-data` volume. To recreate it, use the root password from
`application-dev.properties`:

```
docker run -d --name medvoll-mysql -e MYSQL_ROOT_PASSWORD=<dev password> -p 127.0.0.1:3306:3306 -v medvoll-mysql-data:/var/lib/mysql mysql:8.0
```

The app uses the `medvoll` schema. `MedicoRepositoryTest` uses `medvoll_test`
(`test` profile); the controller tests load the default `dev` profile.

## Build notes

- Keep `annotationProcessorPaths` and `lombok.version` in `pom.xml`: without
  them Lombok does not run, or crashes, on JDK 23 and later.
- Save `.properties` files as UTF-8, or Maven fails with
  `MalformedInputException`.
- If port 8080 is taken, add
  `-Dspring-boot.run.arguments=--server.port=8081` to `mvn spring-boot:run`.

## Maven

Use the global `mvn` (3.9.16). In Git Bash `./mvnw` fails, because the script has
CRLF line endings; `.\mvnw.cmd` works in PowerShell.

```
# One test class or method
mvn test -Dtest=MedicoControllerTest#methodName
```

## Useful locally

- Swagger UI: http://localhost:8080/swagger-ui.html
- The `dev` profile logs the SQL, which helps spot N+1 queries.
- There is no user registration endpoint and no seed data: insert a row in
  `usuarios` with a BCrypt password to be able to log in.
