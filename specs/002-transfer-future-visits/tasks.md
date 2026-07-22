---
description: "Task list for Transfer Pets With Future Visits (follow-up)"
---

# Tasks: Transfer Pets With Future Visits

**Input**: Design documents from `specs/002-transfer-future-visits/`
**Tests**: INCLUDED (F4 requires coverage; baseline + feature-001 tests stay green).

## Phase 1: Contract & schema

- [X] T101 In `src/main/resources/openapi.yml`: add `futureVisitsAffected` (integer, readOnly) to the `PetTransfer` schema and remove the `409` response from `POST /pets/{petId}/transfer` (guard lifted). Regenerate sources.
- [X] T102 Add `future_visits_affected INTEGER NOT NULL DEFAULT 0` to the `pet_transfers` table in `db/h2/schema.sql`, `db/hsqldb/schema.sql`, `db/mysql/schema.sql`, `db/postgres/schema.sql`.

## Phase 2: Domain & service

- [X] T103 Add `private int futureVisitsAffected;` (+ column `future_visits_affected`, getter/setter) to `…/model/PetTransfer.java`.
- [X] T104 In `…/service/ClinicServiceImpl.transferPet`: REMOVE the future-visit guard throw; instead compute `futureVisitsAffected = count of visits with date after LocalDate.now()` and set it on the `PetTransfer` before saving. Idempotent no-op path sets 0 (no move).
- [X] T105 Delete `…/service/PetTransferNotAllowedException.java` and remove its `@ExceptionHandler` (the 409 mapping) from `…/rest/advice/ExceptionControllerAdvice.java`.
- [X] T106 In `…/mapper/PetTransferMapper.java`: ensure `futureVisitsAffected` maps to the DTO (same field name → automatic; no annotation needed).

## Phase 3: Tests

- [X] T107 In `AbstractClinicServiceTests`: replace `shouldNotTransferPetWithFutureVisit` with `shouldTransferPetWithFutureVisitAndReportCount` — pet with a future visit transfers successfully, owner changes, the future visit is still linked to the pet, and the returned `PetTransfer.getFutureVisitsAffected() == 1`.
- [X] T108 In `PetRestControllerV1Tests`: confirm the transfer API test still returns 200 (no 409 path remains); assert `futureVisitsAffected` in the JSON when the mocked service returns a transfer with a count.

## Phase 4: Verify

- [X] T109 Run `JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test 2>&1 | tee ../evidence/speckit/08-tests-followup.txt` — must be BUILD SUCCESS, 0 failures/errors.

## Note on the change model

This follow-up is a **new numbered feature folder (002)**, created the way Spec Kit's
`create-new-feature.sh` numbers features. Feature `001/spec.md` is **not** edited and now states the
superseded AC4 (reject future visits). Reconciling that contradiction is a manual step — see
evidence #8.
