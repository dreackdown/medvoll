# Architecture

A single Spring Boot application organized by domain concept, not by
technical layer: each package under `domain/` holds its entity, repository and
DTO records together.

## Decisions to respect

- **Booking rules are pluggable.** `AgendaDeConsultas` receives every
  `ValidadorAgendamentoDeConsulta` and `ValidadorCancelamentoDeConsulta` as an
  injected list. Add a rule by creating a `@Component`, not by editing the
  service. Two classes share the name `ValidadorHorarioAntecedencia`, which is
  why they have explicit bean names.
- **Simple CRUD has no service layer.** `MedicoController` and
  `PacienteController` call the repository directly. Add a service only when
  there is real business logic, as in `AgendaDeConsultas`.
- **Transactions are opened in the controllers**, and updates rely on JPA dirty
  checking, with no explicit `save`. Open-in-view is off, so lazy associations
  only load inside a transaction.
- **DTOs are Java records** named `Dados*`, built from the entity through a
  constructor. There is no mapping library.
- **Flyway owns the schema**; Hibernate `ddl-auto` is `none`.

## Upgrade path

Spring Boot 3.0 is out of support. As of December 2026 the stable line is 4.2
(open-source support until 2027-12-31). Upgrade as its own task, in steps
(3.0 to 3.5, then 4.0, then 4.2), with the tests passing at each one. The
owner's `algafood-api` project already went through this and is the reference
for the upgrade, Docker, and CI. Its layering is different; do not copy that
here.
