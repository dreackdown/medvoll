# Project Context

MedVoll is a REST API for a fictional medical clinic: it manages doctors,
patients, and the booking and cancellation of appointments. It is a solo study
project that may go to production later (AWS, Docker), so treat security and
data-integrity rules as real.

# Stack

- Java 17 language level (`java.version` in `pom.xml`); the local JDK is 25
- Spring Boot 3.0.0 (open-source support ended 2023-12-31): Web MVC, Data JPA,
  Validation, Security. Do not bump versions as a side effect of another
  task; see `agent_docs/architecture.md` for the upgrade path
- MySQL + Flyway 9.16.0, Lombok, java-jwt 4.3.0, springdoc-openapi 2.0.4
- Maven. Deploy target is not set up yet (planned: Docker on AWS)

# Commands

```
# Install
mvn clean install -DskipTests

# Local database (first-time setup: agent_docs/productivity.md)
docker start medvoll-mysql

# Run dev (profile `dev`; needs MySQL on localhost:3306)
mvn spring-boot:run

# Test (needs MySQL)
mvn test

# Compile only (closest thing to a typecheck; no linter is configured)
mvn test-compile

# Build
mvn clean package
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
src/test/java/     Controller and repository tests
```

# Workflow Rules

- Run `mvn test` after code changes, before calling a task done. If it cannot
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
- Architecture and upgrade path: `agent_docs/architecture.md` — read before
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
