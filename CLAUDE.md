# Project Context

MedVoll is a REST API for a fictional medical clinic: it manages doctors,
patients, and the booking and cancellation of appointments. It is a solo study
project that may go to production later (AWS, Docker), so treat security and
data-integrity rules as real.

# Stack

- Java 25 (LTS). `annotationProcessorPaths` in `pom.xml` must stay: JDK 23+
  does not find Lombok without it
- Spring Boot 4.2.1: Web MVC, Data JPA, Validation, Security 7. Starters are
  modular: each technology needs its own, tests included. Do not bump versions
  as a side effect of another task
- Jackson 3 (`tools.jackson.*`) with `spring.jackson.use-jackson2-defaults`,
  which keeps the JSON format
- MySQL 8 + Flyway, Lombok, java-jwt 4.6.2, springdoc-openapi 3.3.1
- Maven via wrapper (`./mvnw`)
- Docker image and compose; CI on GitHub Actions. Deploy target: AWS (planned)

# Commands

```
# Local database (needs .env, see agent_docs/productivity.md)
docker compose up -d medvoll-mysql

# Install
./mvnw clean install -DskipTests

# Run dev (profile `dev`)
./mvnw spring-boot:run

# Test (needs the database)
./mvnw test

# Compile only (closest thing to a typecheck; no linter is configured)
./mvnw test-compile

# Build the jar, then run everything in Docker (profile `prod`)
./mvnw clean package
docker compose up -d --build
```

# File Structure

```
src/main/java/dev/hugofaria/med/voll/api/
  controller/      REST controllers
  domain/          One package per concept: consulta, medico, paciente,
                   usuario, endereco (entity + repository + DTO records)
    consulta/validacoes/  Booking and cancellation rules, one class each
  infra/           exception (global handler), security (JWT), springdoc
src/main/resources/
  application*.properties  Base, dev and prod profiles
  db/migration/    Flyway migrations
src/test/java/     FluxoApiTest covers the whole API; the rest are focused
```

# Workflow Rules

- Run `./mvnw test` after code changes, before calling a task done. If it cannot
  run, say so instead of assuming it passes.
- Reproduce every bug with a failing test before fixing it.
- Schema changes go in a new Flyway migration; never edit an existing one.
- Never commit secrets; production values come from environment variables.

# Deeper Context (read when relevant)

- Business rules and domain logic: @agent_docs/business-rules.md (always
  loaded)
- Security practices and known issues: `agent_docs/security.md` — read before
  touching `infra/security/`, auth, configuration, or patient data
- Engineering standards: `agent_docs/engineering-standards.md`
- Architecture decisions: `agent_docs/architecture.md` — read before
  adding an endpoint or changing dependency versions
- Tooling, local database and build notes: `agent_docs/productivity.md`
- Path-scoped conventions: `.claude/rules/` (loaded for matching files)

# Keeping This File Current

This is a living system, not a one-time setup artifact. If you encounter
something during real work that should be a permanent rule — a business
rule, a security constraint, an architectural decision, a mistake worth
never repeating — don't just apply it silently. Ask whether it should be
added, and add it to the right file above (not dumped into this one). When
you get something wrong because a rule was missing, that's a signal the
docs need updating — say so.

# Response Language

Always respond in Brazilian Portuguese, regardless of the language used in the prompt.
