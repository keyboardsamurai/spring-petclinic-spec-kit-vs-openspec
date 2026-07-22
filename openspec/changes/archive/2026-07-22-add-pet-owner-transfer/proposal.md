## Why

A pet can currently only change owners as a side effect of a generic pet update, which
leaves no trace of who authorised the move, when, or why. The clinic needs an explicit,
auditable operation to transfer a pet from one owner to another, with guardrails that
protect scheduled care.

## What Changes

- Add a dedicated transfer operation: `POST /api/pets/{petId}/transfer` taking the new
  owner id and a reason, returning an audit record of the transfer.
- **BREAKING** for callers relying on it: changing a pet's owner via the normal
  `PUT /api/pets/{petId}` update is no longer possible (the owner field is read-only on
  that path).
- Every transfer writes an immutable audit entry: previous owner, new owner, timestamp, reason.
- A transfer is rejected when the pet has any future visit scheduled.
- A repeated identical transfer request is idempotent: no second audit entry, same result.
- The OpenAPI specification gains the transfer operation and its request/response schemas.
- Tests are added at the domain/persistence, service, and API layers.

## Capabilities

### New Capabilities
- `pet-owner-transfer`: dedicated, audited operation to move a pet between owners, with a
  future-visit guard and idempotency.

### Modified Capabilities
<!-- None: no existing openspec/specs capability changes its requirements. The read-only
     owner constraint on pet update is realised in the OpenAPI contract, not an existing spec. -->

## Impact

- **API**: new `PetsApi.transferPet` operation; `openapi.yml` regenerates `PetTransferRequestDto`
  and `PetTransferDto`.
- **Domain/persistence**: new `PetTransfer` audit entity + `pet_transfers` table across all
  four SQL dialects (h2, hsqldb, mysql, postgres).
- **Service**: new `ClinicService.transferPet(...)`; new `PetTransferNotAllowedException` → 409.
- **Controller/advice**: `PetRestControllerV1` implements the operation; exception advice maps
  the business-rule violation to 409 Conflict.
- **Unchanged**: all 237 baseline tests must stay green (no behaviour change outside this operation).
