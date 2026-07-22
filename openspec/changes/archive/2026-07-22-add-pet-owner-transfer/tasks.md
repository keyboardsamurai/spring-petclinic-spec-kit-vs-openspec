## 1. API contract (OpenAPI-first)

- [x] 1.1 Add `POST /api/pets/{petId}/transfer` to `openapi.yml` with `PetTransferRequest` (newOwnerId, reason) and `PetTransfer` (petId, previousOwnerId, newOwnerId, transferDate, reason) schemas (AC1, AC6)
- [x] 1.2 Ensure the pet `owner`/`ownerId` field stays `readOnly` on the pet update schema so owner cannot change via `PUT /pets` (AC2)

## 2. Persistence

- [x] 2.1 Add `pet_transfers` table to all four schemas: `db/h2`, `db/hsqldb`, `db/mysql`, `db/postgres` (AC3)
- [x] 2.2 Add `PetTransfer` JPA entity (pet, previousOwner, newOwner, transferDate, reason) (AC3)
- [x] 2.3 Add `PetTransferRepository` with `findByPetIdOrderByIdDesc` (AC3, AC5)

## 3. Service layer

- [x] 3.1 Add `ClinicService.transferPet(petId, newOwnerId, reason)` to the interface (AC1)
- [x] 3.2 Implement transfer in `ClinicServiceImpl`: resolve pet+owner (404 if missing), same-owner no-op idempotency (AC5), future-visit guard → `PetTransferNotAllowedException` (AC4), reassign owner + write audit row (AC3)
- [x] 3.3 Add `PetTransferNotAllowedException` and map it to 409 in `ExceptionControllerAdvice` (AC4)

## 4. API layer

- [x] 4.1 Add `PetTransferMapper` (entity → `PetTransferDto`) (AC1)
- [x] 4.2 Implement `transferPet` in `PetRestControllerV1` (401/403 via existing security, 404 on missing, 200 with audit DTO) (AC1)

## 5. Tests

- [x] 5.1 Service/persistence tests in `AbstractClinicServiceTests`: transfer success, audit record written, future-visit rejection, idempotent repeat (AC3, AC4, AC5, AC7)
- [x] 5.2 API tests in `PetRestControllerV1Tests`: transfer success (200 + body), transfer of unknown pet (404) (AC1, AC7)
- [x] 5.3 Run `./mvnw clean test`; confirm all 237 baseline tests plus the new tests pass (AC8)
