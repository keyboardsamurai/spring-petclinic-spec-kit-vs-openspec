# Evidence #7 — Acceptance-criteria verification (initial change)

Tool-run verification: `./mvnw clean test` → **`Tests run: 255, Failures: 0, Errors: 0, Skipped: 0`**,
**BUILD SUCCESS** (full log: `07-tests-initial.txt`). Baseline was 237; +18 (4 service tests × 4 DB
profile combos = 16, + 2 controller tests).

| AC | Requirement | Status | Where verified (observed) |
|----|-------------|--------|---------------------------|
| AC1 | Dedicated transfer API op (own endpoint, not pet-update) | ✅ | `POST /pets/{petId}/transfer` in `openapi.yml` → `PetsApi.transferPet`; `PetRestControllerV1.transferPet`; test `shouldTransferPetToNewOwner` (owner 1→2). |
| AC2 | Owner change via normal update NOT possible | ✅ (by construction) | `ownerId` `readOnly` in `Pet` schema; update controllers set only name/birthDate/type; existing `shouldUpdatePetName`. See #6 T012. |
| AC3 | Each transfer writes audit: prev owner, new owner, timestamp, reason | ✅ | `PetTransfer` entity + `pet_transfers` table; `shouldWriteAuditRecordOnTransfer` asserts prev=1, new=2, timestamp non-null, reason="Rehomed", exactly 1 row. |
| AC4 | Transfer rejected when pet has future visits | ✅ | Guard in `ClinicServiceImpl.transferPet` (`visit.date.isAfter(now)`); `shouldNotTransferPetWithFutureVisit` → `PetTransferNotAllowedException`, owner unchanged; API maps to 409. |
| AC5 | Repeated identical transfer is idempotent (no 2nd audit, same result) | ✅ | State-based no-op; `shouldBeIdempotentWhenTransferringToSameOwner` → owner=2, exactly 1 audit row after two identical calls. |
| AC6 | OpenAPI updated | ✅ | `openapi.yml` gains the operation + `PetTransferRequest`/`PetTransfer` schemas; server interface + DTOs regenerate. |
| AC7 | Tests at domain/persistence + API levels | ✅ | 4 service/persistence tests in `AbstractClinicServiceTests` (run across all 4 profiles) + 2 API tests in `PetRestControllerV1Tests`. |
| AC8 | Existing behavior unchanged — all 237 baseline tests green | ✅ | 255/255 green; the original 237 all still pass (0 failures/errors). |

**Idempotency mechanism (observed decision, AC5):** state-based — a transfer to the owner the pet
already has is a no-op that writes no new audit row and returns the latest existing record. No
caller-supplied idempotency key. (See #4/#10.)
