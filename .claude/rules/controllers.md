---
paths:
  - "src/main/java/dev/hugofaria/med/voll/api/controller/**/*.java"
---

# Controller Rules

- Accept and return `Dados*` records, never entities. Request bodies carry
  `@Valid`.
- Endpoints that write are `@Transactional`.
- Creating a resource returns 201 with a `Location` header, deleting returns
  204, and listings are paginated.
- Business errors are thrown as `ValidacaoException` and translated in
  `ApiExceptionHandler`; do not build error responses in the controller.
- Protected controllers carry `@SecurityRequirement(name = "bearer-key")`.
