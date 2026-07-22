---
description: "Task list for Pet Owner Transfer"
---

# Tasks: Pet Owner Transfer

**Input**: Design documents from `specs/001-pet-owner-transfer/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md
**Tests**: INCLUDED — AC7 requires domain/persistence/API tests and AC8 requires the baseline suite to stay green.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: can run in parallel (different files, no ordering dependency)
- **[Story]**: US1 transfer · US2 audit · US3 future-visit guard · US4 idempotency
- Paths are repo-relative to `spring-petclinic-rest/`.

## Path base

`src/main/java/org/springframework/samples/petclinic/` (abbreviated `…/` below);
tests under `src/test/java/org/springframework/samples/petclinic/`.

---

## Phase 1: Setup (Shared Infrastructure)

- [x] T001 Add the `pet_transfers` table to `src/main/resources/db/h2/schema.sql` and `src/main/resources/db/hsqldb/schema.sql` (tested dialects), and to `src/main/resources/db/mysql/schema.sql` and `src/main/resources/db/postgres/schema.sql` (deployment parity), per data-model.md.

---

## Phase 2: Foundational (Blocking Prerequisites)

**⚠️ Must complete before any user story is implemented.**

- [x] T002 [P] Create audit entity `…/model/PetTransfer.java` (extends `BaseEntity`; `@ManyToOne` pet, previousOwner, newOwner; `LocalDateTime transferDate`; `String reason`) per data-model.md.
- [x] T003 [P] Add the transfer operation + `PetTransferRequest`/`PetTransfer` schemas to `src/main/resources/openapi.yml` from `contracts/transfer.openapi.yaml` (regenerates `PetsApi.transferPet`, `PetTransferRequestDto`, `PetTransferDto`).
- [x] T004 Create `…/repository/PetTransferRepository.java` — `extends JpaRepository<PetTransfer, Integer>`, no `@Profile`, with `List<PetTransfer> findByPetIdOrderByIdDesc(Integer petId)` (depends on T002).
- [x] T005 [P] Create `…/service/PetTransferNotAllowedException.java` (thrown by the future-visit guard).
- [x] T006 Add `PetTransfer transferPet(int petId, int newOwnerId, String reason)` to `…/service/ClinicService.java` interface (depends on T002).

**Checkpoint**: entity, contract, repository, service signature, and exception exist.

---

## Phase 3: User Story 1 — Transfer a pet to a new owner (P1) 🎯 MVP

**Goal**: A dedicated transfer operation reassigns a pet to another existing owner (AC1, AC2, AC7).
**Independent test**: transfer pet from owner A to owner B → pet owned by B, A no longer owns it.

- [x] T007 [US1] Implement the reassignment core of `transferPet` in `…/service/ClinicServiceImpl.java` (`@Transactional`): load pet/owner (404 semantics via null returns → controller), set `pet.setOwner(newOwner)`, `savePet` (depends on T006).
- [x] T008 [US1] Create `…/mapper/PetTransferMapper.java` (MapStruct: `PetTransfer` → `PetTransferDto`, mapping `pet.id`→`petId`, `previousOwner.id`→`previousOwnerId`, `newOwner.id`→`newOwnerId`).
- [x] T009 [US1] Implement `transferPet(...)` in `…/rest/controller/v1/PetRestControllerV1.java` (implements `PetsApi.transferPet`; `@PreAuthorize("hasRole(@roles.OWNER_ADMIN)")`; 404 when pet/owner missing; 200 + `PetTransferDto`).
- [x] T010 [P] [US1] Service/persistence test in `…/service/clinicService/AbstractClinicServiceTests.java`: transfer reassigns owner (runs across all 4 profiles).
- [x] T011 [P] [US1] API test in `…/rest/controller/PetRestControllerV1Tests.java`: `POST /pets/{id}/transfer` → 200 + body; unknown pet/owner → 404 (mocked `ClinicService`).
- [~] T012 [P] [US1] Regression coverage that the pet PUT/update does NOT change owner (AC2). **Satisfied by construction, not a new test**: `ownerId` is `readOnly` in the `Pet` OpenAPI schema (never appears in an editable request body) and both `updatePet`/`updateOwnersPet` only set name/birthDate/type; the existing `AbstractClinicServiceTests.shouldUpdatePetName` confirms update changes only the name. No new test added — none can meaningfully assert a field that cannot arrive.

**Checkpoint**: core transfer works and is covered at service + API layers.

---

## Phase 4: User Story 2 — Permanent audit trail (P1)

**Goal**: every real transfer writes one immutable audit row (AC3, FR-004/005).
**Independent test**: transfer a pet, read audit rows for it → exactly one, with prev/new/timestamp/reason.

- [x] T013 [US2] Extend `transferPet` in `ClinicServiceImpl` to build and `save` a `PetTransfer` (previousOwner, newOwner, `LocalDateTime.now()`, reason) on a real change (depends on T007, T004).
- [x] T014 [P] [US2] Service/persistence test in `AbstractClinicServiceTests`: after a transfer, exactly one audit row exists capturing previous owner, new owner, timestamp, reason; a second distinct transfer (B→C) adds a second row and does not overwrite the first.

**Checkpoint**: audit trail persisted and asserted across profiles.

---

## Phase 5: User Story 3 — Future-visit guard (P2)

**Goal**: reject a transfer when the pet has any future visit (AC4).
**Independent test**: pet with a future visit → transfer rejected (409), owner unchanged, no audit row.

- [x] T015 [US3] In `transferPet` (`ClinicServiceImpl`), before reassignment, throw `PetTransferNotAllowedException` if any `visit.getDate().isAfter(LocalDate.now())` (depends on T007).
- [x] T016 [US3] Add `@ExceptionHandler(PetTransferNotAllowedException.class)` → `409 Conflict` (ProblemDetail) in `…/rest/advice/ExceptionControllerAdvice.java`.
- [x] T017 [P] [US3] Service/persistence test in `AbstractClinicServiceTests`: transfer of a pet with a future visit throws and leaves owner + audit unchanged; a past-only visit does not block.

**Checkpoint**: guard enforced and covered.

---

## Phase 6: User Story 4 — Idempotent repeat (P2)

**Goal**: repeating an identical transfer is a no-op success with no second audit row (AC5).
**Independent test**: submit the same transfer twice → owner correct, exactly one audit row, same result.

- [x] T018 [US4] In `transferPet` (`ClinicServiceImpl`), if `pet.getOwner().getId() == newOwnerId`, return the latest existing `PetTransfer` for the pet (via `findByPetIdOrderByIdDesc`) without reassigning or writing a new row (depends on T007, T013).
- [x] T019 [P] [US4] Service/persistence test in `AbstractClinicServiceTests`: second identical transfer creates no new audit row and returns the same result.

**Checkpoint**: idempotency proven.

---

## Phase 7: Polish & Verification

- [x] T020 Update the audit-table entries once more for mysql/postgres if identity syntax differs; ensure `data.sql` needs no change (no seed transfers).
- [x] T021 Run `JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test`; confirm the 237 baseline tests + new tests are green (AC8). Fix any regression before marking done.

---

## Dependencies

- T001 (schema) and T003 (openapi) are independent setup; T002 (entity) blocks T004/T006.
- Story order: US1 (T007–T012) → US2 (T013–T014) → US3 (T015–T017) → US4 (T018–T019). All four
  modify the single `transferPet` method, so T007/T013/T015/T018 are **sequential** on
  `ClinicServiceImpl.java`; the `[P]` test tasks touch different files and can run in parallel.
- T021 is last.

## MVP scope

US1 + US2 (transfer + audit) is the minimum viable, demonstrable increment. US3 and US4 are the
guard and idempotency rules layered on top.
