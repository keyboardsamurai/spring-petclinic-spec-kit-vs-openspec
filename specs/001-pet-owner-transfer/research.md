# Phase 0 Research: Pet Owner Transfer

All "NEEDS CLARIFICATION" from Technical Context are resolved below. Each item: Decision /
Rationale / Alternatives considered.

## R1. Where does ownership live and how is it changed?

- **Decision**: `Pet.owner` is a `@ManyToOne @JoinColumn(name="owner_id")` (no cascade). A transfer
  sets `pet.setOwner(newOwner)` and saves the pet via `ClinicService.savePet`.
- **Rationale**: This is the only owner linkage; `savePet` already persists the `owner` FK and does
  not touch it today, so reassignment is a clean addition.
- **Alternatives**: Mutating `Owner.pets` collections on both sides — rejected; more state to keep
  consistent, and the FK lives on `pets.owner_id`.

## R2. Is AC2 (no owner change via normal update) already satisfied?

- **Decision**: Yes, structurally. `ownerId` is `readOnly: true` in the `Pet` OpenAPI schema, so it
  is not part of any editable request body, and both `PetRestControllerV1.updatePet` and
  `OwnerRestControllerV1.updateOwnersPet` only set `name`, `birthDate`, `type`. Keep it that way.
- **Rationale**: No code change needed for AC2; a regression test asserting update ignores owner is
  the cheapest guarantee.
- **Alternatives**: Adding explicit rejection logic — unnecessary; the field cannot arrive.

## R3. How to persist an audit record across all repository profiles?

- **Decision**: Model `PetTransfer` as a JPA `@Entity` and access it through a single
  `PetTransferRepository extends JpaRepository<PetTransfer, Integer>` with **no `@Profile`**.
- **Rationale**: Spring Boot auto-enables Spring Data JPA repository infrastructure whenever
  `spring-boot-starter-data-jpa` is on the classpath — independent of the app's own `@Profile`
  gating on its `SpringData*` beans. An ungated repository interface therefore has a bean in the
  `jdbc`, `jpa`, and `spring-data-jpa` profiles alike, giving `save`/`findByPetId` for free.
- **Alternatives**:
  - Three profile-specific impls (`Jpa…`, `Jdbc…`, `SpringData…`) mirroring the existing entities —
    correct but ~3× the code and a hand-written JDBC insert, with no behavioral benefit here.
  - An `@PersistenceContext EntityManager` `@Repository` with no profile — also works in all
    profiles (EntityManagerFactory is always auto-configured); kept as the **fallback** if the
    Spring Data route fails to wire under some profile. Any switch to this fallback is logged as a
    manual correction (evidence #6).
- **Verification**: the full suite runs all four profile combinations; green there proves the choice.

## R4. Future vs. past visit (AC4)

- **Decision**: A visit is "future" when `visit.getDate().isAfter(LocalDate.now())`.
- **Rationale**: `Visit.date` is a `LocalDate` (`visit_date`); strict `isAfter` means a visit dated
  today does not block a transfer, matching "zukünftige Visits".
- **Alternatives**: `>=` today — rejected; a same-day visit is not in the future.

## R5. Idempotency mechanism (AC5) — the one decision the description leaves open

- **Decision**: Idempotency by current state, no client-supplied key. If `pet.owner.id ==
  newOwnerId` when the request arrives, the operation is a no-op success: it reassigns nothing,
  writes no new audit row, and returns the latest existing `PetTransfer` for that pet (or a
  zero-change record if none exists). Only a request that actually changes the owner writes an audit
  row.
- **Rationale**: A retried/duplicated "transfer pet P to owner B" naturally converges — after the
  first success the pet already belongs to B, so every repeat is a no-op. This needs no new request
  field, no idempotency-key store, and is fully testable ("call twice → one audit row").
- **Alternatives considered**:
  - **Caller-supplied idempotency key** (header or body field, dedup table): the general solution,
    but adds a field, a lookup, and storage for a guarantee the state-based rule already gives in
    this domain. Rejected as heavier with no observed benefit.
  - **Content hash of the request**: same downside as a key, plus hashing semantics to define.
- **Status**: This is recorded as the decision the tool could **not** derive from the source
  description (evidence #10); the source explicitly left the mechanism "to be observed".

## R6. Error semantics

- **Decision**: Pet or owner not found → `404` (reuse the existing not-found style). Missing
  `newOwnerId`/`reason` → `400` via bean validation (`MethodArgumentNotValidException` is already
  mapped in `ExceptionControllerAdvice`). Future-visit guard violation → `409 Conflict` via a new
  `PetTransferNotAllowedException` + one `@ExceptionHandler`.
- **Rationale**: Matches existing conventions; `409` communicates "state conflict" (has future
  visits) distinctly from bad input.
- **Alternatives**: `400` for the guard — rejected; the input is well-formed, the state conflicts.
