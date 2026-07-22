# Phase 1 Data Model: Pet Owner Transfer

## New entity: `PetTransfer` (audit record)

Immutable, additive audit of a single completed ownership change.

| Field | Type | Notes |
|-------|------|-------|
| `id` | `Integer` | PK, identity (inherited from `BaseEntity`). |
| `pet` | `Pet` (`@ManyToOne`, `pet_id`) | The pet that was transferred. |
| `previousOwner` | `Owner` (`@ManyToOne`, `previous_owner_id`) | Owner before the transfer. |
| `newOwner` | `Owner` (`@ManyToOne`, `new_owner_id`) | Owner after the transfer. |
| `transferDate` | `LocalDateTime` (`transfer_date`) | When the transfer was recorded. |
| `reason` | `String` (`reason`, NOT NULL) | Free-text reason supplied by the caller. |

- **Immutability**: rows are only inserted, never updated or deleted by the feature (FR-005). No
  setter-driven mutation after creation beyond construction.
- **Relationships**: many `PetTransfer` → one `Pet`; two `@ManyToOne` links to `Owner`
  (previous/new). No back-references added to `Pet`/`Owner` (keeps existing entities untouched —
  Principle IV).

### Table `pet_transfers` (added to h2, hsqldb, mysql, postgres `schema.sql`)

```sql
CREATE TABLE pet_transfers (
  id                INTEGER IDENTITY PRIMARY KEY,   -- dialect-specific identity syntax
  pet_id            INTEGER NOT NULL,
  previous_owner_id INTEGER NOT NULL,
  new_owner_id      INTEGER NOT NULL,
  transfer_date     TIMESTAMP NOT NULL,
  reason            VARCHAR(255) NOT NULL,
  FOREIGN KEY (pet_id) REFERENCES pets(id),
  FOREIGN KEY (previous_owner_id) REFERENCES owners(id),
  FOREIGN KEY (new_owner_id) REFERENCES owners(id)
);
```

Tested platforms are **h2** and **hsqldb**; mysql/postgres added for deployment parity.

## Existing entities (unchanged)

- **Pet** — `owner` (`@ManyToOne`, `owner_id`) is the mutated link; `visits` (`@OneToMany`) drives
  the future-visit guard. No structural change.
- **Owner** — referenced as previous/new owner. No structural change.
- **Visit** — `date` (`LocalDate`, `visit_date`) read by the guard. No structural change.

## State / transitions

A transfer is a single transactional step:

```
(pet owned by A) --transfer(to B, reason)--> (pet owned by B) + PetTransfer{A→B, now, reason}
(pet owned by B) --transfer(to B, reason)--> (pet owned by B)   [no-op, no new PetTransfer]  (idempotent)
(pet owned by A, has future visit) --transfer(to B)--> rejected (409), no change, no PetTransfer
```
