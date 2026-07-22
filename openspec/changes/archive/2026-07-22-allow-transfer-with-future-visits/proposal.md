# Allow transfer with future visits

## Why

The initial pet-owner-transfer capability rejects any transfer for a pet that
has a visit scheduled in the future (AC4, `409 Conflict`). In practice this
guard is too strict: clinics routinely need to rehome pets that already have
pending appointments (a move, an ownership handover, a foster-to-adopt
transition). Blocking the transfer forces staff to cancel and re-book visits
just to satisfy the system, which is error-prone and loses appointment history.

## What Changes

- Lift the AC4 guard: a transfer with future visits is now ALLOWED.
- Keep existing future visits linked to the pet (no rescheduling, no
  reassignment) so appointment history is preserved across the transfer.
- Report the number of affected future visits in the transfer response via a new
  `futureVisitsAffected` field.
- Remove the now-dead `409 Not Allowed` path: `PetTransferNotAllowedException`
  and its `@ExceptionHandler` 409 advice are deleted.

## Capabilities

### Modified Capabilities

- `pet-owner-transfer` (existing) — the future-visit rejection requirement is
  removed and replaced by a permit-and-count requirement; the dedicated transfer
  operation now reports `futureVisitsAffected`.

## Impact

- `PetTransfer` entity and the OpenAPI schema gain a `futureVisitsAffected`
  field.
- A `future_visits_affected` column is added across the 4 dialect schemas
  (HSQLDB, H2, MySQL, PostgreSQL).
- `PetTransferNotAllowedException` and its 409 exception handler are removed
  (breaking for any caller that depended on the 409 rejection).
- The guard test is replaced 1:1 by a test asserting the transfer succeeds and
  reports the affected future-visit count.
