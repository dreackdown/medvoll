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

- **Reads by id are `@Transactional(readOnly = true)`.** They use
  `getReferenceById`, which fails outside a transaction.

## Versions

Spring Boot 4.2 has open-source support until 2027-12-31. Before a version
change, rely on `FluxoApiTest`: it runs the real security chain, JSON and
database without mocks. It is transactional, so it cannot reveal lazy loading
outside a session; `DetalhamentoTest` covers that.

The owner's `algafood-api` project uses the same stack and is a useful
reference, but its layering is different; do not copy that here.
