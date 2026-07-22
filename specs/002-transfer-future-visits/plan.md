# Implementation Plan: Transfer Pets With Future Visits (follow-up)

**Branch**: `speckit-follow-up` | **Date**: 2026-07-22 | **Spec**: [spec.md](./spec.md)

## Summary

Turn the future-visit guard from feature 001 into a reporting concern: remove the rejection, count
the pet's future visits at transfer time, persist that count on the audit record, and surface it in
the transfer response. Future visits already stay linked (the guard only blocked; it never
detached), so F2 needs no code beyond removing the guard.

## Technical Context

Same as feature 001 (Spring Boot 4.x, Spring Data JPA, MapStruct, openapi-generator; JDK 21.0.2;
tested on h2 + hsqldb across jdbc/jpa/spring-data-jpa). Verification:
`JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test`.

## Constitution Check

| Principle | Check | Verdict |
|-----------|-------|---------|
| I. API Contract First | `futureVisitsAffected` added to the `PetTransfer` response schema; the now-invalid 409 response is removed. | PASS |
| II. Layered Architecture | Logic stays in `ClinicServiceImpl.transferPet`. | PASS |
| III. Test Discipline | Feature-001 guard test inverted; new count/link tests; full suite green. | PASS |
| IV. Backward Compatibility | Only the transfer op changes, and only in the direction the change requires; nothing else touched. | PASS |
| V. Explicit, Auditable State Changes | Audit still written; now also records how many future visits moved. | PASS |

## Source-code changes

```text
src/main/resources/openapi.yml                       # + futureVisitsAffected on PetTransfer; − 409 response on transfer
src/main/resources/db/{h2,hsqldb,mysql,postgres}/schema.sql   # + future_visits_affected column on pet_transfers
model/PetTransfer.java                                # + int futureVisitsAffected
service/ClinicServiceImpl.java                        # remove guard-throw; count future visits; set on audit
service/PetTransferNotAllowedException.java           # DELETE (no longer thrown)
rest/advice/ExceptionControllerAdvice.java            # remove the 409 handler for the deleted exception
mapper/PetTransferMapper.java                         # maps futureVisitsAffected (same-named field, automatic)
service/clinicService/AbstractClinicServiceTests.java # invert guard test → success + count + still-linked
rest/controller/PetRestControllerV1Tests.java         # transfer test still 200 (no 409 path)
```

## Key decisions

1. **Persist the count** (`future_visits_affected` column) rather than compute-and-discard: the
   count is genuine audit data now that future visits travel with the pet — a historical transfer
   should show how many came along. One column across the 4 dialect schemas + one entity/DTO field.
2. **Delete the dead guard** (exception + handler + 409 response) instead of leaving it unused —
   keeps the contract and code honest (no phantom 409 in the OpenAPI).
3. **F2 is free**: the old guard only *blocked* a transfer; it never detached visits. Removing the
   throw leaves the pet↔visit `@OneToMany` intact, so future visits remain linked automatically.

## Complexity Tracking

> No Constitution Check violations.
