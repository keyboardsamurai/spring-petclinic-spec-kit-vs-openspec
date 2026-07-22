# Implementation Plan: Pet Owner Transfer

**Branch**: `speckit-initial-change` | **Date**: 2026-07-22 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/001-pet-owner-transfer/spec.md`

## Summary

Add a dedicated, auditable operation to move a pet from its current owner to another existing
owner. The normal pet-update path already cannot change ownership (`ownerId` is `readOnly` in the
OpenAPI `Pet` schema and both update controllers ignore it), so the work is additive: a new
transfer endpoint, a service method that enforces the business rules (future-visit guard,
idempotency), a new immutable audit entity/table, and tests at the service/persistence and API
layers. The existing 237 tests must stay green.

## Technical Context

**Language/Version**: Java (language level 17), built & tested on Temurin/OpenJDK 21.0.2
**Primary Dependencies**: Spring Boot 4.x, Spring Data JPA, MapStruct, openapi-generator (spring, `interfaceOnly=true`), JUnit 5 + Mockito + AssertJ
**Storage**: SQL via `schema.sql`/`data.sql` per dialect; `spring.sql.init.mode=always` (Hibernate does NOT create tables). Tested platforms: **h2** and **hsqldb**.
**Testing**: `JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test`
**Target Platform**: REST web service (`/petclinic/api`)
**Project Type**: Single Maven module, layered (controller → service → repository)
**Performance Goals**: N/A (transactional CRUD, single-record operation)
**Constraints**: Must run under all three repository profiles (`jdbc`, `jpa`, `spring-data-jpa`) because the service test suite exercises all four combinations (h2+jdbc, hsqldb+jdbc, hsqldb+jpa, hsqldb+spring-data-jpa).
**Scale/Scope**: One new endpoint, one new entity/table, one new service operation.

## Constitution Check

*GATE: evaluated before Phase 0 and re-checked after Phase 1 design.*

| Principle | Check | Verdict |
|-----------|-------|---------|
| I. API Contract First | Transfer endpoint + DTOs added to `openapi.yml` first; controller implements the generated `*Api`. | PASS |
| II. Layered Architecture | Controller → `ClinicService.transferPet(...)` → repositories. No business logic in controller. | PASS |
| III. Test Discipline | New service/persistence tests in `AbstractClinicServiceTests` (all 4 profiles) + API test; full suite must stay green. | PASS |
| IV. Backward Compatibility | No existing endpoint changes behavior; `ownerId` stays `readOnly`; update controllers keep ignoring owner. | PASS |
| V. Explicit, Auditable State Changes | Ownership change only via the dedicated transfer op; every real change writes an immutable `PetTransfer` audit row. | PASS |

**Post-design re-check**: no new violations; no Complexity Tracking entries required.

## Project Structure

### Documentation (this feature)

```text
specs/001-pet-owner-transfer/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output (OpenAPI fragment for the transfer op)
└── tasks.md             # /speckit-tasks output
```

### Source Code (repository root)

```text
src/main/resources/openapi.yml                       # + POST /pets/{petId}/transfer, + PetTransferRequest / PetTransfer schemas
src/main/resources/db/{h2,hsqldb,mysql,postgres}/schema.sql   # + pet_transfers table
src/main/java/org/springframework/samples/petclinic/
├── model/PetTransfer.java                            # NEW audit entity (extends BaseEntity)
├── repository/PetTransferRepository.java             # NEW Spring Data JpaRepository (profile-agnostic)
├── service/ClinicService.java                        # + transferPet(...)
├── service/ClinicServiceImpl.java                    # + transferPet(...) implementation (@Transactional)
├── service/PetTransferNotAllowedException.java       # NEW (future-visit guard → 409)
├── mapper/PetTransferMapper.java                     # NEW MapStruct mapper (entity → PetTransferDto)
├── rest/controller/v1/PetRestControllerV1.java       # implements new transferPet from PetsApi
└── rest/advice/ExceptionControllerAdvice.java        # + handler PetTransferNotAllowedException → 409

src/test/java/org/springframework/samples/petclinic/
├── service/clinicService/AbstractClinicServiceTests.java   # + transfer/audit/guard/idempotency tests (all profiles)
└── rest/controller/PetRestControllerV1Tests.java           # + transfer API tests (mocked service)
```

**Structure Decision**: Single existing Maven module; the feature slots into the current
controller/service/repository layering. No new module or package root.

## Key design decisions (see research.md for detail)

1. **Endpoint**: `POST /pets/{petId}/transfer`, body `PetTransferRequest { newOwnerId, reason }`,
   response `200 PetTransfer { id, petId, previousOwnerId, newOwnerId, transferDate, reason }`.
   A dedicated path (not the pet PUT) satisfies AC1/AC2.
2. **Audit persistence**: one JPA `@Entity PetTransfer` + a single **profile-agnostic Spring Data
   `JpaRepository`** — the Spring Data infrastructure is auto-enabled in every profile, so one
   interface (zero impl code) works under jdbc/jpa/spring-data-jpa. Avoids writing three
   profile-specific impls. (Fallback if a profile can't wire it: an `EntityManager`-based
   `@Repository`; will be logged as a manual correction if needed.)
3. **Future-visit guard (AC4)**: reject when any `visit.getDate()` is strictly after `LocalDate.now()`.
4. **Idempotency (AC5) — the one point the source description does not decide**: no caller-supplied
   idempotency key. Idempotency is by *current state*: if the pet already belongs to the requested
   owner, the call is a no-op success that writes no new audit row and returns the existing latest
   audit for that pet. Alternative (client idempotency key/header) recorded and rejected as heavier
   for no observed benefit here.

## Complexity Tracking

> No Constitution Check violations — section intentionally empty.
