---
paths:
  - "src/main/resources/db/**"
---

# Migration Rules

- Add a new `V<N>__description.sql` with the next number. Never edit, rename or
  delete an existing migration: Flyway checks their checksums.
- Migrations must work on tables that already have data: add a nullable or
  defaulted column, fill it in, then tighten the constraint.
