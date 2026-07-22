# Run B — OpenSpec · Evidence index

Maps the 10 required evidence items (EXPERIMENT.md §"Zu erfassende Evidenz") to files here.
**Narrative summary: [`RUN-B-SUMMARY.md`](./RUN-B-SUMMARY.md)** — read this first for the full write-up.

Constant agent: **Claude Code 2.1.217**, model **Opus 4.8** (`claude-opus-4-8[1m]`) — identical to
Run A; build JDK **Temurin/OpenJDK 21.0.2**; **OpenSpec v1.6.0** via global npm, `openspec init --tools
claude`. See `00-transcript-header.md`.

| # | Evidence item | File(s) |
|---|---------------|---------|
| 1 | Tool version, install path, exact init commands | `01-init-help.txt`, `01b-init-run.txt`, `03-prompt-and-commands.md`, `00-transcript-header.md` |
| 2 | Directory tree after planning AND after completion | `02-tree-after-planning.txt`, `02b-tree-after-completion.txt` (incl. after-follow-up section) |
| 3 | Kickoff prompt / command (verbatim) | `03-prompt-and-commands.md` |
| 4 | All agent clarifying questions | `04-clarifications.md` (none to user; decision points logged) |
| 5 | The three most important artifacts (excerpts) | `05-key-artifacts.md` (full: `openspec/changes/archive/2026-07-22-add-pet-owner-transfer/`) |
| 6 | Every manual correction with reason | `06-manual-corrections.md` |
| 7 | Tests + tool-own verification | `07-tests-initial.txt` (raw), `07b-ac-verification.md` (AC1–AC8), `08-tests-followup.txt` |
| 8 | Handling of the follow-up change | `08-followup-change-handling.md` |
| 9 | Which file is the current factual state | `09-source-of-truth.md` |
| 10 | Which decision the tool could NOT make | `04-clarifications.md` (§#10 — AC5 idempotency mechanism) |

## Result (initial change, branch `openspec-initial-change`, commit `8c9134c`)

- Flow: `openspec init --tools claude` → `/opsx:*` skills → **propose** (`openspec new change` +
  4 artifacts: proposal / delta-spec / design / tasks) → **apply** (implement, 13/13 tasks) →
  **sync** (delta → main spec, agent-driven edit) → **archive** (dated folder).
- `./mvnw clean test` → **255 tests, 0 failures, 0 errors** (237 baseline + 18 new). AC1–AC8 all met
  (AC2 by construction — `ownerId`/`visits` are `readOnly` in `openapi.yml`; AC5 = same-owner no-op,
  the observed decision recorded in `design.md`).
- Change model: current state in `openspec/specs/pet-owner-transfer/spec.md`; proposed delta in
  `openspec/changes/<name>/specs/.../spec.md` using `## ADDED/MODIFIED/REMOVED/RENAMED Requirements`.

## Result (follow-up change, branch `openspec-follow-up`, commit `4f56465`)

- New change `allow-transfer-with-future-visits` whose **delta uses three operations**: `MODIFIED`
  (transfer op gains `futureVisitsAffected`), `REMOVED` (the future-visit rejection, with Reason +
  Migration), `ADDED` (transfer-permitted-with-count). F1–F4 met.
- **`sync` mutates the ONE main spec in place** — the superseded "rejected" requirement is removed
  from current truth but stays visible in the archived deltas + migration note. (Contrast Run A:
  new numbered folder `specs/002-…`, `001/spec.md` left stale.) No spec/code drift.
- `./mvnw clean test` → **255 tests, 0 failures, 0 errors** (unchanged — guard test replaced 1:1 by
  `shouldTransferPetWithFutureVisitAndReportCount`). Raw: `08-tests-followup.txt`.
