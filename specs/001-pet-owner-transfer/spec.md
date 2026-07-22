# Feature Specification: Pet Owner Transfer

**Feature Branch**: `speckit-initial-change`

**Created**: 2026-07-22

**Status**: Draft

**Input**: User description: "Füge einen expliziten Vorgang hinzu, mit dem ein Haustier von einem Halter auf einen anderen übertragen wird." (Add an explicit operation to transfer a pet from one owner to another.)

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Transfer a pet to a new owner (Priority: P1)

A clinic staff member needs to move a pet from its current owner to a different owner —
for example when a pet is rehomed. They perform a single, dedicated "transfer" action that
names the pet, the receiving owner, and the reason for the move. The system reassigns the pet
and records that the transfer happened.

**Why this priority**: This is the core capability. Without it, there is no way to move a pet
between owners intentionally, and the whole feature has no value.

**Independent Test**: Create two owners and a pet belonging to the first. Invoke the transfer
action naming the pet, the second owner, and a reason. Verify the pet now belongs to the second
owner and the first owner no longer lists it.

**Acceptance Scenarios**:

1. **Given** a pet owned by owner A and an existing owner B, **When** a staff member transfers the pet to owner B with a reason, **Then** the pet is owned by owner B, owner A no longer owns it, and the operation reports success.
2. **Given** a transfer request naming a pet that does not exist, **When** the transfer is attempted, **Then** it is rejected with a not-found result and no change occurs.
3. **Given** a transfer request naming a receiving owner that does not exist, **When** the transfer is attempted, **Then** it is rejected and no change occurs.

---

### User Story 2 - Keep a permanent audit trail of transfers (Priority: P1)

Whenever a pet changes owner through the transfer action, the clinic must be able to see, later,
that the transfer occurred: which pet, who the previous owner was, who the new owner is, when it
happened, and why. This history is never overwritten by subsequent transfers.

**Why this priority**: Ownership is a legal/contactability concern for a clinic. A transfer that
leaves no trace is not acceptable; auditability is a hard requirement of the change, equal in
importance to the transfer itself.

**Independent Test**: Transfer a pet, then read the audit records for that pet and confirm one
record exists capturing previous owner, new owner, timestamp, and reason.

**Acceptance Scenarios**:

1. **Given** a completed transfer, **When** the audit trail for the pet is inspected, **Then** exactly one audit record exists for that transfer capturing previous owner, new owner, timestamp, and reason.
2. **Given** a pet transferred twice (A→B, then B→C), **When** the audit trail is inspected, **Then** two distinct audit records exist and neither has been overwritten.

---

### User Story 3 - Guard against transferring a pet with upcoming appointments (Priority: P2)

A pet that still has appointments scheduled in the future should not be quietly moved to a new
owner, because those appointments belong to the current owner relationship. The transfer action
refuses such a move and explains why, so staff resolve the appointments first.

**Why this priority**: It protects data integrity around scheduled visits. It is essential to the
initial change but is a guard rule layered on top of the core transfer, so it is P2 relative to
the transfer + audit core.

**Independent Test**: Give a pet a visit dated in the future, attempt to transfer it, and confirm
the transfer is rejected with a clear reason and no ownership change or audit record is created.

**Acceptance Scenarios**:

1. **Given** a pet with at least one visit scheduled in the future, **When** a transfer is attempted, **Then** the transfer is rejected with a clear explanation and the pet's owner is unchanged.
2. **Given** a pet whose only visits are in the past (or none), **When** a transfer is attempted, **Then** the guard does not block it.

---

### User Story 4 - Repeating an identical transfer is safe (Priority: P2)

If the same transfer request is submitted more than once (e.g. a retried call), the pet ends in
the same final state and only one audit record is created. The second identical request returns
the same successful result rather than performing a second move or logging a duplicate.

**Why this priority**: Retries and double-submits are normal in networked clients. Making the
operation idempotent prevents duplicate audit noise and accidental double-processing.

**Independent Test**: Submit the same transfer request twice. Confirm the pet's owner is correct,
exactly one audit record exists, and both responses report success with the same outcome.

**Acceptance Scenarios**:

1. **Given** a transfer that has already completed, **When** the identical request is submitted again, **Then** the result is the same success outcome and no second audit record is created.

---

### Edge Cases

- **Transfer to the same owner**: a request to transfer a pet to the owner it already has is treated as a no-op success (the pet is already in the desired state) and does not create a redundant audit record.
- **Non-existent pet or owner**: rejected as not-found; nothing changes.
- **Missing reason**: the reason is required; a transfer with no reason is rejected as invalid input.
- **Future-visit guard**: see User Story 3 — rejected while any future visit exists.
- **Concurrent duplicate submissions**: the final state and audit trail match a single logical transfer (see User Story 4).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST provide a dedicated transfer operation, distinct from the normal pet-update operation, that reassigns a pet from its current owner to a specified receiving owner.
- **FR-002**: The system MUST NOT allow a pet's owner to be changed through the normal pet-update operation; owner reassignment happens only through the transfer operation.
- **FR-003**: The transfer operation MUST require the target pet, the receiving owner, and a reason for the transfer.
- **FR-004**: On a successful transfer, the system MUST record an audit entry capturing the previous owner, the new owner, the time of the transfer, and the reason.
- **FR-005**: Audit entries MUST be immutable and additive — a later transfer MUST NOT overwrite an earlier transfer's audit entry.
- **FR-006**: The system MUST reject a transfer when the pet has one or more visits scheduled in the future, leaving ownership unchanged and creating no audit entry.
- **FR-007**: The system MUST reject a transfer that names a non-existent pet or a non-existent receiving owner, and MUST make no change in that case.
- **FR-008**: A repeated identical transfer request MUST be idempotent: it MUST leave the pet in the same final state, MUST NOT create a second audit entry, and MUST return the same successful outcome. *(The mechanism for deciding when two requests are "identical" is an implementation decision to be recorded during planning — see Assumptions and the Success Criteria; it is the one point the source description does not pin down.)*
- **FR-009**: The published API description MUST be updated to include the transfer operation and its request/response shape.
- **FR-010**: All existing behavior outside the transfer operation MUST remain unchanged.

### Key Entities *(include if feature involves data)*

- **Pet**: the animal being transferred; currently belongs to exactly one owner and may have zero or more visits.
- **Owner**: the person who owns pets; a transfer moves a pet from a previous owner to a new owner.
- **Visit**: a scheduled appointment for a pet on a date; a visit dated in the future is what the guard rule checks.
- **Ownership Transfer (audit record)**: a permanent record of a single transfer event — the pet, previous owner, new owner, timestamp, and reason. Additive and never modified.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of successful transfers produce exactly one audit record with previous owner, new owner, timestamp, and reason populated.
- **SC-002**: 0% of transfers succeed through the normal pet-update operation (owner change via update is impossible).
- **SC-003**: 100% of transfer attempts on a pet with a future visit are rejected with ownership unchanged.
- **SC-004**: Submitting an identical transfer request N times results in exactly 1 audit record and 1 net ownership change.
- **SC-005**: The full existing regression suite (237 tests) continues to pass with zero failures or errors after the change.

## Assumptions

- A "future" visit is a visit whose date is strictly after the current date at the time of the transfer attempt.
- The reason is a free-text, required field supplied by the caller; there is no controlled vocabulary for it.
- The receiving owner must already exist; the transfer operation does not create owners.
- Idempotency is scoped to "the same pet transferred to the same owner that it currently already owns as a result of a prior transfer" — i.e. once a pet already belongs to the requested owner, re-issuing the request is a no-op success. This is the reasonable default in the absence of a caller-supplied idempotency key; a caller-supplied key is a possible alternative to be weighed during planning.
- Existing seed/reference data (owners, pets, visits) and all current endpoints are reused unchanged.
