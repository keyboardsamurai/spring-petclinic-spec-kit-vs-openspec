# Quickstart / Validation Guide: Pet Owner Transfer

Proves the transfer feature end-to-end. See [data-model.md](./data-model.md) and
[contracts/transfer.openapi.yaml](./contracts/transfer.openapi.yaml) for details.

## Prerequisites

```bash
export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open
```

## Build, generate API, run the full suite

```bash
./mvnw clean test
```

Expected: `BUILD SUCCESS`, 237 baseline tests + the new transfer tests green, 0 failures/errors.

## Manual API check (optional, running app)

```bash
./mvnw spring-boot:run    # security disabled by default (petclinic.security.enable=false)
```

Base URL: `http://localhost:9966/petclinic/api`

1. **Successful transfer** — pet 1 (owned by owner 1) to owner 2:
   ```bash
   curl -i -X POST http://localhost:9966/petclinic/api/pets/1/transfer \
     -H 'Content-Type: application/json' \
     -d '{"newOwnerId": 2, "reason": "Rehomed"}'
   ```
   Expect `200` with a `PetTransfer` body: `previousOwnerId: 1`, `newOwnerId: 2`, a `transferDate`,
   and the reason. `GET /pets/1` now shows `ownerId: 2`.

2. **Idempotent repeat** — run the exact same request again:
   Expect `200`, `newOwnerId: 2`, and **no new audit row** (the returned record matches the first).

3. **Owner change via update is impossible** — `PUT /pets/1` with any `ownerId` in the body leaves
   the owner unchanged (the field is `readOnly` and ignored).

4. **Future-visit guard** — give pet 1 a visit dated in the future, then attempt a transfer:
   Expect `409 Conflict`, owner unchanged, no audit row.

5. **Not found** — `POST /pets/9999/transfer` or a `newOwnerId` that does not exist → `404`.

## Automated validation scenarios (implemented as tests)

| Scenario | Layer | Test location |
|----------|-------|---------------|
| Transfer reassigns owner + writes one audit row | service/persistence (all 4 profiles) | `AbstractClinicServiceTests` |
| Second identical transfer is a no-op (one audit row) | service/persistence | `AbstractClinicServiceTests` |
| Transfer rejected when a future visit exists | service/persistence | `AbstractClinicServiceTests` |
| Transfer to unknown owner is rejected | service/persistence | `AbstractClinicServiceTests` |
| `POST /pets/{id}/transfer` returns 200 + body | API (mocked service) | `PetRestControllerV1Tests` |
| Update endpoint still ignores owner | API | `PetRestControllerV1Tests` (existing behavior) |
