# Evidence #5 — The three most important artifacts (excerpts)

OpenSpec's `spec-driven` schema produces four planning artifacts per change
(`proposal.md`, `specs/<cap>/spec.md`, `design.md`, `tasks.md`) plus, after sync, a **main spec**
under `openspec/specs/`. Full files:
- Active-during-run: `openspec/changes/archive/2026-07-22-add-pet-owner-transfer/` (post-archive location)
- Current source of truth: `openspec/specs/pet-owner-transfer/spec.md`

The three that most define the run:

## 1. Delta spec — `specs/pet-owner-transfer/spec.md` (the change delta)

OpenSpec's headline construct: a change carries a **delta spec** using `## ADDED / MODIFIED /
REMOVED / RENAMED Requirements`. For the initial change everything is ADDED:

```markdown
## ADDED Requirements

### Requirement: Dedicated pet transfer operation
The system SHALL expose a dedicated API operation to transfer a pet from its current owner
to another owner, distinct from the generic pet update operation. (AC1)

#### Scenario: Transfer via the dedicated endpoint succeeds
- **WHEN** an authorised client sends `POST /api/pets/{petId}/transfer` with a valid new owner id and a reason
- **THEN** the pet's owner becomes the new owner
- **AND** the response is `200 OK` carrying the transfer audit record ...

### Requirement: Owner change blocked on generic update            # AC2
### Requirement: Transfer writes an audit record                   # AC3
### Requirement: Transfer rejected for pets with future visits     # AC4
### Requirement: Repeated transfer is idempotent                   # AC5
### Requirement: OpenAPI specification updated                     # AC6
### Requirement: Tests cover all layers                            # AC7, AC8
```

Each of the 8 ACs maps to a `### Requirement` with ≥1 `#### Scenario` (WHEN/THEN). `openspec
validate --strict` enforces the 4-hashtag scenario rule.

## 2. `design.md` — where the open decision is committed

```markdown
## Decisions
- **Idempotency mechanism = same-owner no-op (natural-state idempotency).** (AC5 — the decision
  the requirement deliberately left open.) ... writes no new audit row and returns the most recent
  existing audit record for that pet (or an empty 200 if none exists). Alternatives considered:
  (a) idempotency-key header ...; (b) dedup on a request hash ...
- **AC2 realised in the contract, not app code** — the owner/ownerId field is readOnly in openapi.yml.
- **Business-rule violation → 409 Conflict** via PetTransferNotAllowedException.
```

## 3. `tasks.md` — the apply checklist (13 tasks, parsed by the tool)

```markdown
## 1. API contract (OpenAPI-first)
- [x] 1.1 Add POST /api/pets/{petId}/transfer to openapi.yml ... (AC1, AC6)
- [x] 1.2 Ensure the pet owner/ownerId field stays readOnly ... (AC2)
## 2. Persistence            (pet_transfers x4 dialects, PetTransfer entity, repository)
## 3. Service layer          (transferPet: 404 / idempotency / future-visit guard / audit)
## 4. API layer              (PetTransferMapper, controller)
## 5. Tests                  (service+persistence, API, ./mvnw clean test)
```

`openspec status` parses the `- [x]` checkboxes → "13/13 tasks ✓ Complete". The checkbox format is
load-bearing: tasks not written as `- [ ]` are not tracked.
