# pet-owner-transfer (delta)

## MODIFIED Requirements

### Requirement: Dedicated pet transfer operation
The system SHALL expose a dedicated API operation to transfer a pet from its current owner to another owner, distinct from the generic pet update operation. The transfer response SHALL include the number of future visits affected by the transfer. (AC1, F3)

#### Scenario: Transfer via the dedicated endpoint succeeds
- **WHEN** an authorised client sends `POST /api/pets/{petId}/transfer` with a valid new owner id and a reason
- **THEN** the pet's owner becomes the new owner
- **AND** the response is `200 OK` carrying the transfer audit record including `futureVisitsAffected`

#### Scenario: Transfer of an unknown pet
- **WHEN** the client requests a transfer for a pet id that does not exist
- **THEN** the system responds `404 Not Found` and no owner change or audit record occurs

## REMOVED Requirements

### Requirement: Transfer rejected for pets with future visits
**Reason**: Superseded by the follow-up — pets with future visits may now be transferred (F1).
**Migration**: Callers that relied on the 409 rejection must stop doing so; future visits no longer block a transfer and remain linked to the pet.

## ADDED Requirements

### Requirement: Transfer permitted for pets with future visits
The system SHALL permit transferring a pet that has future visits. Existing future visits SHALL remain linked to the pet, and the transfer response SHALL report how many future visits were affected. (F1, F2, F3)

#### Scenario: Transfer with future visits succeeds and reports count
- **WHEN** a transfer is requested for a pet that has one or more visits dated after today
- **THEN** the transfer succeeds with `200 OK`
- **AND** the future visits remain linked to the pet
- **AND** the response `futureVisitsAffected` equals the number of those future visits
