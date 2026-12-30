# Business Rules & Domain Knowledge

Each booking rule is one `ValidadorAgendamentoDeConsulta` and each
cancellation rule one `ValidadorCancelamentoDeConsulta`, under
`domain/consulta/validacoes/`. `AgendaDeConsultas` runs all of them.

## Booking

- The patient must exist and be active; so must the doctor, when one is given.
- Book at least 30 minutes in advance.
- The clinic is closed on Sundays. The code accepts start times from 07:00 to
  18:59, Monday to Saturday.
- A doctor cannot have two non-cancelled appointments at the same time. The
  code compares the exact timestamp only: appointments have no duration, so
  10:00 and 10:01 are both accepted.
- **A patient cannot have two non-cancelled appointments with the same doctor
  on the same day.** Appointments with different doctors on one day are
  allowed, and a cancelled appointment does not count.
- A patient cannot have two non-cancelled appointments at the same time, even
  with different doctors. This also compares the exact timestamp.
- The doctor is optional. Without one, `especialidade` is required and a random
  active doctor of that specialty, free at that time and with no
  appointment with that patient on the day, is chosen.

  When adding a booking rule, cover this path too: the validators run before
  the doctor is chosen, so the selection query must apply the rule itself.

## Cancellation

- Requires a reason: `PACIENTE_DESISTIU`, `MEDICO_CANCELOU` or `OUTROS`.
- Only allowed at least 24 hours in advance.
- Appointments are never deleted. A non-null `motivo_cancelamento` means
  cancelled, so every availability query must filter on it.

## Doctors and patients

- Deleting is logical (`ativo = false`). Never delete the row; listings show
  active records only.
- Doctor email and CRM are unique, as are patient email and CPF. The update
  endpoints change only name, phone and address.
