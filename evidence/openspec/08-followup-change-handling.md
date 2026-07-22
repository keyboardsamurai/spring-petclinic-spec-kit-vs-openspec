# Evidence #8 — OpenSpec follow-up change handling (Run B)

Observed facts from executing the follow-up requirement ("pets with future
visits may now be transferred; future visits stay linked; the response reports
how many future visits were affected") through the OpenSpec workflow.

## 1. The follow-up is a NEW change folder with a THREE-operation delta

The follow-up was authored as a new change folder
`openspec/changes/allow-transfer-with-future-visits/` (now archived at
`openspec/changes/archive/2026-07-22-allow-transfer-with-future-visits/`). Its
delta spec `specs/pet-owner-transfer/spec.md` does NOT restate the whole
capability — it expresses only the change, using three typed delta operations:

- `## MODIFIED Requirements` — **Dedicated pet transfer operation** gains "The
  transfer response SHALL include the number of future visits affected by the
  transfer."
- `## REMOVED Requirements` — **Transfer rejected for pets with future visits**
  (the old AC4 guard), carrying a `Reason` and a `Migration` note.
- `## ADDED Requirements` — **Transfer permitted for pets with future visits**
  (permit + keep-linked + report count).

The REMOVED block, verbatim:

```
## REMOVED Requirements

### Requirement: Transfer rejected for pets with future visits
**Reason**: Superseded by the follow-up — pets with future visits may now be transferred (F1).
**Migration**: Callers that relied on the 409 rejection must stop doing so; future visits no longer block a transfer and remain linked to the pet.
```

`openspec validate "allow-transfer-with-future-visits" --strict` → *"Change
'allow-transfer-with-future-visits' is valid"*.

## 2. Do prior acceptance criteria stay visible? — the core change-model difference

After the agent-driven **sync**, the main spec
`openspec/specs/pet-owner-transfer/spec.md` was mutated **in place**:

- The old "Transfer rejected for pets with future visits" (AC4 / `409 Conflict`)
  requirement is **GONE** from the current source of truth.
- In its place the main spec now carries "Transfer permitted for pets with
  future visits", and the "Dedicated pet transfer operation" requirement now
  mentions `futureVisitsAffected` in the response.

The superseded AC4 does not vanish without a trace — it remains visible in two
retired-history locations:

1. the archived **initial** change delta
   (`.../archive/2026-07-22-add-pet-owner-transfer/specs/pet-owner-transfer/spec.md`),
   which still asserts the original guard as it was first proposed; and
2. this follow-up's archived delta **REMOVED block** with its `Reason` +
   `Migration` note, which records exactly why and how it was retired.

**Contrast with Run A (Spec Kit).** In Run A the follow-up created a *new
numbered feature folder* `specs/002-...` and left `specs/001-.../spec.md`
untouched — so `001` still asserted the superseded AC4 (`409` on future visits)
as if it were current. The old and new criteria coexisted with no reconciliation
and no pointer between them; the `001` spec became **stale** the moment `002`
landed.

Core difference:

- **OpenSpec** = ONE living spec (`specs/pet-owner-transfer/spec.md`) mutated via
  typed deltas (MODIFIED / REMOVED / ADDED), with superseded requirements
  retired into archived change history. Current truth is unambiguous; history is
  auditable.
- **Spec Kit** = accumulating numbered folders (`001`, `002`, …), no auto-merge
  into a single truth; readers must know that a later folder overrides an earlier
  one, and the earlier spec keeps asserting the old behaviour.

## 3. Do spec/tasks drift from code? — no drift

- The main spec now matches the implemented behaviour: the guard is gone, and
  the response reports `futureVisitsAffected`.
- The delta's REMOVED/ADDED/MODIFIED operations exactly track the code changes:
  `PetTransferNotAllowedException` + its `409` `@ExceptionHandler` advice removed
  (REMOVED requirement), `futureVisitsAffected` added to the `PetTransfer`
  entity, OpenAPI schema, and the `future_visits_affected` column across the 4
  dialect schemas (ADDED + MODIFIED).
- All 15 tasks in the change's `tasks.md` are checked `- [x]`, matching what was
  actually implemented and tested.

## 4. Test result

```
[INFO] Tests run: 255, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The total is **unchanged at 255** (same as the initial change) because the old
future-visit guard test was replaced **1:1** by the new
`shouldTransferPetWithFutureVisitAndReportCount` test — one test out, one test
in.

## 5. F1–F4 verification

| ID | Requirement | Verified by |
|----|-------------|-------------|
| F1 | AC4 guard lifted — transfer with future visits ALLOWED | Guard dropped in service; `PetTransferNotAllowedException` + its `409` handler removed; REMOVED requirement in delta |
| F2 | Future visits stay linked to the pet | No rescheduling/reassignment (design non-goal); visits remain attached; asserted by `shouldTransferPetWithFutureVisitAndReportCount` |
| F3 | Response reports `futureVisitsAffected` | Field added to `PetTransfer` entity + OpenAPI + `future_visits_affected` column ×4 dialects; MODIFIED + ADDED requirements |
| F4 | Audit / idempotency / OpenAPI / tests still satisfied | `BUILD SUCCESS`, 255 tests, 0 failures; audit + idempotency + API tests remain green |
