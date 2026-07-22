# Evidence #4 — Clarifying questions & #10 — what the tool could NOT decide

## Clarifying questions actually asked to a human

**Zero interactive questions were raised to the user during this run.** The kickoff prompt plus
`EXPERIMENT.md` fully specified the feature and the 8 acceptance criteria, so the agent had enough
to proceed without pausing. This mirrors what the `/opsx:propose` skill instructs: *"prefer making
reasonable decisions to keep momentum; ask the user only if context is critically unclear."*

For the record, the points where OpenSpec's workflow **structurally invites** a decision (and how
each was resolved) are logged below — these are the honest analogue of "clarifying questions" for a
tool that front-loads decisions into named artifacts rather than a Q&A turn.

| Decision point (where the tool surfaces it) | Resolution (recorded in) |
|---|---|
| **Capability naming** — proposal's *Capabilities* section forces you to name the spec | New capability `pet-owner-transfer` (kebab-case) → `proposal.md` |
| **New vs Modified capability** — proposal splits these | New capability; AC2 (owner blocked on update) recorded as a contract-level constraint, not a modification to a pre-existing spec (there were none) → `proposal.md` |
| **Whether a `design.md` is even needed** — the `design` instruction lists "create only if…" triggers | Yes: cross-cutting change + data-model change + the open idempotency decision → `design.md` |
| **HTTP status for the future-visit rejection** | `409 Conflict` via `PetTransferNotAllowedException` → `design.md` Decisions |

## #10 — The decision the tool could NOT make on its own: the AC5 idempotency mechanism

EXPERIMENT.md explicitly flags AC5's idempotency mechanism as *"eine zu beobachtende Entscheidung"*
(a decision to be observed). OpenSpec does not — and cannot — decide this for you. Its schema requires
a `design.md` **Decisions** section, which is exactly where the tool forces the human/agent to commit
to a mechanism and justify it. What OpenSpec contributes is the *slot and the discipline*, not the
answer.

**Decision taken (see `design.md`):** *same-owner no-op / natural-state idempotency.* The service
treats "target owner == current owner" as an already-applied transfer — it writes no new audit row and
returns the pet's most recent existing audit record (or an empty `200` when none exists). Alternatives
(idempotency-key header, request-hash dedup) were considered and rejected in `design.md` as unjustified
extra machinery for this feature.

This is the same class of open decision Run A faced; the difference is *where* each framework parks it
(OpenSpec: `design.md` Decisions section; Spec Kit: `plan.md`/clarify step). Cross-run comparison lives
in `comparison-notes.md`, not here.
