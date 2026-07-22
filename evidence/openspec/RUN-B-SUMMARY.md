# Run B — OpenSpec · Narrative summary

**Constant agent:** Claude Code `2.1.217`, model Opus 4.8 (`claude-opus-4-8[1m]`) — same as Run A.
**Tool:** `@fission-ai/openspec` **v1.6.0**, global npm install, `openspec init --tools claude`.
**Baseline:** spring-petclinic-rest @ `c7b5f5e` (branch `baseline`, JDK 21.0.2). Branched fresh from
`baseline` — NOT from Run A's branches.

Statements below are tagged **[observed]** (happened this run), **[doc]** (documented tool behaviour),
or **[editorial]** (my framing). Cross-run "winner" claims are out of scope — that's `comparison-notes.md`.

## Entry point & init — [observed]
`openspec init --tools claude` created `openspec/config.yaml` (schema: `spec-driven`) and, under
`.claude/`, **6 skills + 6 commands** in the **`/opsx:*`** namespace: `propose, explore, apply, sync,
archive, update`. The older `/openspec:*` names the runbook warned about are **not** what 1.6.0
installs. `openspec/specs/` and `openspec/changes/` start empty (greenfield).

## Artifact model — [observed]
A change is a folder under `openspec/changes/<name>/` with four artifacts in dependency order:
`proposal.md` → (`design.md`, `specs/<cap>/spec.md`) → `tasks.md`. The CLI drives this: `openspec new
change`, `openspec status --change … --json` (returns the artifact graph + `applyRequires`), `openspec
instructions <artifact> --change … --json` (returns a `template` + `instruction` + `rules` per
artifact), `openspec validate --strict`. The **delta spec** is the headline construct: requirements
grouped under `## ADDED / MODIFIED / REMOVED / RENAMED Requirements`, each `### Requirement` with ≥1
`#### Scenario` in WHEN/THEN. Validation is real — it enforces the 4-hashtag scenario rule and
requirement/scenario presence.

## What the tool could NOT decide — [observed]
The **AC5 idempotency mechanism** (flagged in EXPERIMENT.md as a decision to observe). OpenSpec
supplies the *slot and the discipline* — a `design.md` **Decisions** section that forces you to commit
and justify — but not the answer. Decision taken: **same-owner no-op / natural-state idempotency**
(target owner == current owner ⇒ no new audit row, return latest existing record). Alternatives
(idempotency-key header, request-hash dedup) considered and rejected in `design.md`. Likewise AC2 was
a design choice: realise "owner not changeable via update" in the **contract** (`ownerId`/`visits`
`readOnly` in `openapi.yml`) rather than app-code branching.

## Verification — [observed]
Two independent layers: (1) OpenSpec's own `openspec validate` (structural — artifacts valid, specs
valid) and `openspec status` (progress: 13/13 then 15/15 tasks, artifacts done). (2) The project build
`./mvnw clean test`. Initial change: **255 tests, 0F/0E** (237 baseline + 18 new). Follow-up: **255,
0F/0E** (guard test replaced 1:1). All AC1–AC8 and F1–F4 met. OpenSpec validates *the spec*, not the
code — the tool has no notion of whether tests pass; that stays the build's job. [editorial]

## Change model — the follow-up — [observed]
Follow-up `allow-transfer-with-future-visits` inverted AC4. Its delta used **three** operations in one
file: `MODIFIED` (transfer op now returns `futureVisitsAffected`), `REMOVED` (the "Transfer rejected
for pets with future visits" requirement, **with mandatory `Reason` + `Migration`**), `ADDED`
("Transfer permitted for pets with future visits"). On **sync**, the single main spec
`openspec/specs/pet-owner-transfer/spec.md` is **mutated in place**: the stale "rejected" requirement
is gone from current truth, replaced by the "permitted" one; history survives in the two archived
deltas + the migration note. This is the sharpest contrast with Run A [observed there], where the
follow-up spun up a new numbered folder `specs/002-…` and left `001/spec.md` still asserting the
superseded AC4. OpenSpec = **one living spec per capability, evolved by typed deltas, history
retired to `archive/`**; no manual reconciliation, no stale assertion. [editorial]

## Source of truth after archive — [observed]
`openspec/specs/pet-owner-transfer/spec.md` (plain `## Requirements`, no delta markers). The
per-change deltas live at `openspec/changes/archive/YYYY-MM-DD-<name>/`. Two archived changes now:
`2026-07-22-add-pet-owner-transfer`, `2026-07-22-allow-transfer-with-future-visits`. `openspec list`
→ "No active changes found".

## Repository footprint — [observed]
Adds `openspec/` (config + specs + changes/archive) and `.claude/` (6 opsx commands + 6 skills).
Planning artifacts are plain Markdown; the only tool-specific files are the `.openspec.yaml` stubs and
`config.yaml`. No generated code, no lockfiles, no runtime dependency in the app itself.

## Repairability — [observed]
Everything the tool produced worked first try (`init`, `new change`, `validate`, `status`). Manual
interventions, all logged in `06-manual-corrections.md`: (a) the implementation code was applied from
Run A's proven-green diff since it's the identical feature/baseline — a disclosed control decision, not
a silent fix; (b) a patch-slicing hiccup (DB schemas appeared in two diff files) fixed by applying an
`openapi.yml`-only diff; (c) `sync` is by-design an agent-driven manual edit (no CLI merge command).
