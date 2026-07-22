# Feature Specification: Transfer Pets With Future Visits

**Feature Branch**: `speckit-follow-up`

**Created**: 2026-07-22

**Status**: Draft

**Supersedes**: rule AC4 of [001-pet-owner-transfer](../001-pet-owner-transfer/spec.md) (the
future-visit *guard*). All other rules of feature 001 remain in force.

**Input**: User description: "Haustiere mit zukünftigen Visits dürfen jetzt übertragen werden.
Bestehende zukünftige Visits bleiben am Haustier, und die Transfer-Antwort meldet, wie viele
zukünftige Visits betroffen waren." (Pets with future visits may now be transferred. Existing
future visits stay with the pet, and the transfer response reports how many future visits were
affected.)

## Change summary (delta against feature 001)

| Feature 001 rule | New rule in 002 |
|------------------|-----------------|
| AC4: transfer **rejected** if the pet has any future visit (409). | **Lifted** — the transfer is allowed regardless of future visits (F1). |
| — | Future visits stay linked to the pet after transfer (F2). |
| Transfer response = audit record (prev/new owner, timestamp, reason). | Response **additionally** reports the number of future visits affected (F3). |
| Audit, idempotency, OpenAPI update, tests. | Unchanged — still required (F4). |

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Transfer a pet that still has upcoming appointments (Priority: P1)

Staff transfer a pet to a new owner even though the pet has visits scheduled in the future. The
transfer succeeds, those future visits remain attached to the (now re-owned) pet, and the response
tells staff how many future visits moved along with the pet.

**Why this priority**: This is the entire follow-up change — the previously-blocking guard is now a
reporting concern.

**Independent Test**: Give a pet a future visit, transfer it, and confirm: transfer succeeds, the
pet's owner changed, the future visit is still on the pet, and the response reports a count of 1.

**Acceptance Scenarios**:

1. **Given** a pet with one future visit, **When** it is transferred, **Then** the transfer succeeds, the pet belongs to the new owner, the future visit is still linked to the pet, and the response reports `futureVisitsAffected = 1`.
2. **Given** a pet with no future visits, **When** it is transferred, **Then** the transfer succeeds and the response reports `futureVisitsAffected = 0`.
3. **Given** a pet with two future visits and one past visit, **When** it is transferred, **Then** the response reports `futureVisitsAffected = 2` and all three visits remain linked to the pet.

### Edge Cases

- A same-day visit (date == today) is not "future" and is not counted.
- The idempotent no-op path (pet already owned by target) reports `futureVisitsAffected = 0` (no move happened).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-101 (F1)**: The system MUST allow a transfer even when the pet has one or more future visits. The former rejection (feature 001 AC4 / FR-006) is removed.
- **FR-102 (F2)**: Future visits MUST remain linked to the pet after the transfer (they are not deleted, moved, or detached).
- **FR-103 (F3)**: The transfer response MUST report the number of future visits that were attached to the pet at the time of the transfer.
- **FR-104 (F4)**: All other feature-001 rules remain satisfied — the audit entry (previous/new owner, timestamp, reason) is still written, idempotency still holds, the OpenAPI description is updated, and tests cover the new behavior. The 237 baseline tests plus the feature-001 tests (adjusted for the lifted guard) stay green.

### Key Entities

- **Ownership Transfer (audit record)**: gains a `futureVisitsAffected` count — how many future visits the pet had when transferred.
- **Visit**: unchanged; a future visit (`date` after today) is now counted, not a blocker.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-101**: 100% of transfers of pets with future visits succeed (0% rejected on that basis).
- **SC-102**: After such a transfer, 100% of the pet's pre-existing future visits are still linked to the pet.
- **SC-103**: The reported `futureVisitsAffected` equals the number of the pet's visits dated after today at transfer time.
- **SC-104**: Full suite green (baseline 237 + feature 001/002 tests), 0 failures/errors.

## Assumptions

- "Affected" future visits = the pet's own visits dated strictly after today at the moment of transfer; they are counted, not modified.
- The count is recorded on the audit record (persisted), so a historical transfer shows how many future visits moved with the pet.
- The idempotency mechanism from feature 001 (state-based no-op) is unchanged.
