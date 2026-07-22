# Evidence #5 — The three most important generated artifacts (short excerpts)

Spec Kit produces a per-feature artifact set under `specs/001-pet-owner-transfer/`. The three that
carry the design are `spec.md` (WHAT/WHY), `plan.md` (HOW), and `tasks.md` (executable steps).
Full files live in `spring-petclinic-rest/specs/001-pet-owner-transfer/`.

## 1. spec.md — implementation-agnostic requirements (excerpt)

```
### Functional Requirements
- FR-001: dedicated transfer operation, distinct from the normal pet-update, reassigns a pet…
- FR-002: normal pet-update MUST NOT change a pet's owner…
- FR-004: on success, record an audit entry: previous owner, new owner, time, reason.
- FR-005: audit entries immutable & additive — a later transfer MUST NOT overwrite an earlier one.
- FR-006: reject a transfer when the pet has one or more future visits (no change, no audit).
- FR-008: a repeated identical request MUST be idempotent (mechanism = planning decision).
Success: SC-001 one audit row/transfer · SC-002 0% owner-change via update · SC-005 237 tests green.
```
(Plus 4 prioritized user stories with Given/When/Then acceptance scenarios; a companion quality
checklist `checklists/requirements.md` — all items passed on first iteration, 0 [NEEDS CLARIFICATION].)

## 2. plan.md — design + Constitution Check (excerpt)

```
Endpoint: POST /pets/{petId}/transfer, body {newOwnerId, reason} -> 200 PetTransfer{…}.
Audit: JPA @Entity PetTransfer + one profile-agnostic Spring Data JpaRepository (zero impl code).
Guard: reject when any visit.date isAfter today.
Idempotency: state-based no-op when pet already owned by target (no client key).
Constitution Check: I API-first PASS · II layering PASS · III tests PASS · IV backward-compat PASS ·
                    V explicit+auditable PASS. No Complexity-Tracking violations.
```
Phase-0/1 artifacts alongside it: `research.md` (6 decisions incl. idempotency rationale),
`data-model.md` (PetTransfer entity + `pet_transfers` DDL), `contracts/transfer.openapi.yaml`,
`quickstart.md` (curl + test-scenario matrix).

## 3. tasks.md — dependency-ordered, story-grouped (excerpt)

```
Phase 1 Setup:        T001 pet_transfers table in 4 dialect schema.sql
Phase 2 Foundational: T002 PetTransfer entity · T003 openapi op · T004 repository ·
                      T005 exception · T006 service signature
Phase 3 US1 (MVP):    T007 reassign core · T008 mapper · T009 controller · T010-12 tests
Phase 4 US2 audit:    T013 write audit row · T014 test
Phase 5 US3 guard:    T015 guard · T016 409 handler · T017 test
Phase 6 US4 idempot.: T018 no-op path · T019 test
Phase 7 Verify:       T021 ./mvnw clean test green (AC8)
```
Note: T007/T013/T015/T018 all edit the single `transferPet` method → sequential; `[P]` test tasks
touch different files → parallelizable.
