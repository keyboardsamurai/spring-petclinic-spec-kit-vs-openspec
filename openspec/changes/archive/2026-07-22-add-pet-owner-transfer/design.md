## Context

`spring-petclinic-rest` is a layered Spring Boot REST app: OpenAPI-first (controllers implement
generated `*Api` interfaces), a `ClinicService` facade over Spring Data JPA repositories, and
four SQL dialect schemas (h2, hsqldb, mysql, postgres). Owner changes today happen implicitly
through `PUT /api/pets/{petId}`. This change introduces an explicit, audited transfer path.

## Goals / Non-Goals

**Goals:**
- One dedicated, authorised, audited transfer operation.
- Protect scheduled care via a future-visit guard.
- Make repeat requests safe (idempotent).
- Keep all existing behaviour and the 237-test baseline intact.

**Non-Goals:**
- No transfer history browsing API (audit rows are persisted, not exposed for query).
- No bulk / multi-pet transfer.
- No soft-delete or reversal workflow.

## Decisions

- **Dedicated endpoint over overloading pet update** — `POST /api/pets/{petId}/transfer`.
  A sub-resource action verb keeps the transfer semantics, authorisation, and audit separate
  from the CRUD update. Alternative (a flag on `PUT /pets`) was rejected: it hides a
  side-effect-heavy operation behind a generic update and can't carry a reason cleanly.
- **AC2 realised in the contract, not app code** — the `owner`/`ownerId` field on the pet
  update schema is `readOnly` in `openapi.yml`, so the generated DTO never binds it. This is
  the laziest correct mechanism: the guarantee lives where the contract is enforced, no extra
  branch to maintain or test around.
- **Audit as a first-class entity** — new `PetTransfer` JPA entity + `pet_transfers` table
  (pet, previous owner, new owner, transfer_date, reason). Chosen over an append-only log
  string so previous/new owner are real FKs and queryable.
- **Idempotency mechanism = same-owner no-op (natural-state idempotency).** *(AC5 — the decision
  the requirement deliberately left open.)* Instead of a client-supplied idempotency key or a
  request hash, the service treats "target owner == current owner" as an already-applied
  transfer: it writes no new audit row and returns the most recent existing audit record for
  that pet (or an empty `200` if none exists). Rationale: the desired end state (pet belongs to
  new owner) is the natural idempotency token — a second identical call observes the state is
  already satisfied and does nothing. Alternatives considered: (a) idempotency-key header —
  more moving parts, needs storage + expiry, unjustified here; (b) dedup on a request hash —
  brittle if reason text varies. Trade-off noted under Risks.
- **Business-rule violation → 409 Conflict** via a dedicated `PetTransferNotAllowedException`
  mapped in `ExceptionControllerAdvice`, consistent with how the app surfaces domain errors as
  `ProblemDetail`.

## Risks / Trade-offs

- Same-owner-no-op idempotency only dedupes when the *end state* already holds → Mitigation:
  matches the requirement ("same result, no second audit entry"); two genuinely different
  transfers (A→B then A→B again after B→A) are distinct operations and correctly audited twice.
- Future-visit guard uses `visit.date > today` semantics → Mitigation: encoded as one scenario;
  a visit dated today is not "future" and does not block.
- Four SQL dialects must stay in lockstep → Mitigation: the same `pet_transfers` DDL is added to
  all four schema files; the test suite runs against hsqldb/h2 and will fail loudly on drift.

## Migration Plan

- Additive schema (new table) — no data migration, no rollback data loss. Reverting the change
  drops the unused table.
