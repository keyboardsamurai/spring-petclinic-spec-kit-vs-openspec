# pet-owner-transfer

## Purpose

Provide a dedicated, authorised, audited operation to transfer a pet from one owner to
another, permitting pets with future visits (which stay linked and are counted in the
response) and idempotent repeats, without allowing owner changes through the generic pet
update.

## Requirements

### Requirement: Dedicated pet transfer operation
The system SHALL expose a dedicated API operation to transfer a pet from its current owner
to another owner, distinct from the generic pet update operation. The transfer response
SHALL include the number of future visits affected by the transfer. (AC1)

#### Scenario: Transfer via the dedicated endpoint succeeds
- **WHEN** an authorised client sends `POST /api/pets/{petId}/transfer` with a valid new owner id and a reason
- **THEN** the pet's owner becomes the new owner
- **AND** the response is `200 OK` carrying the transfer audit record (pet id, previous owner id, new owner id, transfer date, reason, futureVisitsAffected)

#### Scenario: Transfer of an unknown pet
- **WHEN** the client requests a transfer for a pet id that does not exist
- **THEN** the system responds `404 Not Found` and no owner change or audit record occurs

### Requirement: Owner change blocked on generic update
The system SHALL NOT allow a pet's owner to be changed through the normal pet update
operation. (AC2)

#### Scenario: Owner field ignored on pet update
- **WHEN** a client sends `PUT /api/pets/{petId}` with a different owner id in the body
- **THEN** the pet's owner is unchanged (the owner field is read-only on this path)

### Requirement: Transfer writes an audit record
Every completed transfer SHALL persist an immutable audit entry recording the previous
owner, the new owner, a timestamp, and the reason. (AC3)

#### Scenario: Audit entry created on transfer
- **WHEN** a transfer completes successfully
- **THEN** a persisted audit record exists for the pet with the previous owner, new owner, transfer timestamp, and reason

### Requirement: Transfer permitted for pets with future visits
The system SHALL permit transferring a pet that has future visits. Existing future visits
SHALL remain linked to the pet, and the transfer response SHALL report how many future
visits were affected. (F1, F2, F3)

#### Scenario: Transfer with future visits succeeds and reports count
- **WHEN** a transfer is requested for a pet that has one or more visits dated after today
- **THEN** the transfer succeeds with `200 OK`
- **AND** the future visits remain linked to the pet
- **AND** the response `futureVisitsAffected` equals the number of those future visits

### Requirement: Repeated transfer is idempotent
A repeated identical transfer request SHALL be idempotent: it produces the same result and
does not create a second audit entry. (AC5)

#### Scenario: Re-transferring to the current owner is a no-op
- **WHEN** a transfer targets the owner the pet already belongs to
- **THEN** no new audit record is created
- **AND** the response reflects the existing state (the prior audit record if one exists)

### Requirement: OpenAPI specification updated
The OpenAPI specification SHALL define the transfer operation and its request and response
schemas. (AC6)

#### Scenario: Contract exposes the transfer operation
- **WHEN** the OpenAPI document is inspected
- **THEN** it contains the `POST /api/pets/{petId}/transfer` operation with request (new owner id, reason) and response (audit record) schemas

### Requirement: Tests cover all layers
The change SHALL add tests at the domain/persistence, service, and API layers, and SHALL NOT
break existing behaviour outside this operation. (AC7, AC8)

#### Scenario: New tests pass and baseline stays green
- **WHEN** the full test suite runs
- **THEN** the new domain/service/API tests pass
- **AND** all 237 pre-existing baseline tests still pass
