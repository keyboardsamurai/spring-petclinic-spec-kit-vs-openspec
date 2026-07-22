# Evidence #8 — How Spec Kit represents the follow-up change against the existing spec

## The follow-up change

> Pets with future visits may now be transferred. Existing future visits stay with the pet, and the
> transfer response reports how many future visits were affected. (F1–F4.)

This directly **contradicts** feature 001's AC4 / FR-006 ("reject a transfer when the pet has future
visits").

## What Spec Kit's model does with it (observed)

Spec Kit numbers features sequentially. Its own `.specify/scripts/bash/create-new-feature.sh`
scans `specs/` for the highest existing number and creates the **next** folder — there is no
built-in "amend an existing feature" operation. Driving the follow-up the way the tool intends
therefore produces a **new numbered feature folder**:

```
specs/
├── 001-pet-owner-transfer/     # original — spec.md STILL SAYS "reject transfer if future visits"
│   ├── spec.md   (AC4 / FR-006 = the now-superseded guard)
│   ├── plan.md, research.md, data-model.md, tasks.md, contracts/
└── 002-transfer-future-visits/ # follow-up — the NEW rule
    ├── spec.md   (FR-101 lifts AC4; FR-103 adds the count)
    ├── plan.md, tasks.md
```

Key consequences observed:

1. **The original spec is not updated.** `001/spec.md` continues to assert AC4 (reject future
   visits) even after the code no longer does. Spec Kit does not rewrite it; nothing links the two
   automatically except the `Supersedes:` line and the delta table that **I added by hand** to
   `002/spec.md`. Without that manual note the contradiction is silent.

2. **The living truth splits from the spec.** After the follow-up, the accurate description of the
   transfer rule lives in `002/spec.md` + `openapi.yml` + code; `001/spec.md` is a stale
   point-in-time artifact. A reader who opens `001` first is misled.

3. **The change is expressed as accretion, not as a diff against the old requirement.** Spec Kit
   captures "what this new change is" in a fresh folder; it does not natively express "AC4 is
   removed" as a tracked modification of the 001 requirement. The delta table in `002/spec.md` is a
   manual convention, not a tool feature.

4. **Repairability is manual.** Reconciling the contradiction (e.g. striking AC4 from `001/spec.md`,
   or marking it superseded) is a human editing step the tool neither prompts for nor performs.

## Code-level representation of the changed rule

The follow-up removes the guard rather than adding a branch: the `PetTransferNotAllowedException` +
its 409 handler + the 409 OpenAPI response are **deleted**, the future-visit count is computed and
persisted (`future_visits_affected`), and the feature-001 guard test is **inverted** (from "throws"
to "succeeds + reports count = 1"). So at the code layer the change is a clean, small diff; the
friction is entirely at the **spec layer**, where the old and new statements coexist without an
automatic reconciliation.

(Test evidence for the follow-up: `08-tests-followup.txt`.)
