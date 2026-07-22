# Design: Allow transfer with future visits

## Context

The initial change added a future-visit guard (AC4): any transfer of a pet with
a visit dated after today was rejected with `409 Conflict` via
`PetTransferNotAllowedException`. This follow-up inverts that guard — the
transfer must now succeed even when future visits exist, keep those visits
linked to the pet, and report how many were affected.

## Decisions

- **Remove `PetTransferNotAllowedException` and its 409 handler rather than keep
  dead code.** Once the guard is lifted there is no code path that raises the
  exception; leaving the class and its `@ExceptionHandler` advice behind would be
  misleading dead code. The removal is documented as a breaking change in the
  REMOVED requirement's migration note.
- **Compute `futureVisitsAffected` as the count of visits dated after today at
  transfer time.** The count is evaluated when the transfer executes, so it
  reflects the pet's pending appointments at the moment of the transfer.
- **Persist the count on the audit row (`future_visits_affected` column).**
  Storing it alongside the existing audit fields makes the audit record
  self-describing: reading a historical transfer tells you how many future
  visits it carried, without recomputing against a mutated visit set.

## Non-goals

- No rescheduling of future visits.
- No reassigning visits to the new owner or a different pet — visits stay linked
  to the same pet exactly as before.

## Risks

- Removing `PetTransferNotAllowedException` is a breaking change for any caller
  that depended on the `409` rejection to detect future visits.
  - **Mitigation**: documented in the REMOVED requirement's migration note;
    callers must stop treating future visits as a blocking condition.
