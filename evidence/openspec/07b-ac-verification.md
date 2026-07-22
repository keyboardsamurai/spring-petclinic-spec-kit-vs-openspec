# Evidence #7 — Acceptance-criteria verification (AC1–AC8)

**Test result:** `./mvnw clean test` → **`Tests run: 255, Failures: 0, Errors: 0, Skipped: 0` ·
BUILD SUCCESS** (raw log: `07-tests-initial.txt`). 237 baseline + 18 new.

The 18 new tests = 4 service/persistence tests × 4 `AbstractClinicServiceTests` subclasses
(Hsql/H2/Jpa/SpringDataJpa) + 2 API tests in `PetRestControllerV1Tests`.

| AC | Criterion | Mechanism | Verified by |
|----|-----------|-----------|-------------|
| **AC1** | Dedicated transfer API operation exists | `POST /api/pets/{petId}/transfer` (`operationId: transferPet`) in `openapi.yml`; implemented in `PetRestControllerV1.transferPet` | `testTransferPetSuccess` (200 + audit body); delta-spec Requirement 1 |
| **AC2** | Owner change NOT possible via normal pet update | `ownerId` (and `visits`) are `readOnly: true` in the Pet schema (`openapi.yml` L2249–2256) → generated update DTO never binds owner. By construction. | OpenAPI contract; existing pet-update tests stay green |
| **AC3** | Each transfer writes an audit entry (prev owner, new owner, timestamp, reason) | `PetTransfer` entity + `pet_transfers` table (×4 dialects); written in `ClinicServiceImpl.transferPet` | `shouldWriteAuditRecordOnTransfer` |
| **AC4** | Transfer rejected if pet has future visits | future-visit guard → `PetTransferNotAllowedException` → 409 in `ExceptionControllerAdvice` | `shouldNotTransferPetWithFutureVisit` |
| **AC5** | Repeated identical transfer is idempotent (no 2nd audit row) | same-owner no-op: returns latest existing audit record, writes nothing | `shouldBeIdempotentWhenTransferringToSameOwner` (asserts exactly 1 audit row after 2 calls) |
| **AC6** | OpenAPI spec updated | transfer operation + `PetTransferRequest`/`PetTransfer` schemas added to `openapi.yml`; DTOs regenerated at build | build regenerates `PetTransferDto`/`PetTransferRequestDto`; compile + API tests |
| **AC7** | Tests at domain/persistence, service, API layers | 4 service/persistence + 2 API tests added | present and passing (see table top) |
| **AC8** | Existing behaviour unchanged (237 baseline green) | additive schema + new endpoint only | 255 total = 237 baseline (all still green) + 18 new |

All eight criteria met. AC2 and AC5's mechanisms were **observed decisions**, recorded in `design.md`
and `04-clarifications.md` (#10), not dictated by the tool.
