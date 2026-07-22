# Run A — GitHub Spec Kit · Evidence index

Maps the 10 required evidence items (EXPERIMENT.md §"Zu erfassende Evidenz") to files here.
**Narrative summary: [`RUN-A-SUMMARY.md`](./RUN-A-SUMMARY.md)** — read this first for the full write-up.

Constant agent: **Claude Code 2.1.217**, model **Opus 4.8** (`claude-opus-4-8[1m]`); build JDK
**Temurin/OpenJDK 21.0.2**; **Spec Kit v0.13.3** via `uvx`. See `00-transcript-header.md`.

| # | Evidence item | File(s) |
|---|---------------|---------|
| 1 | Tool version, install path, exact init commands | `01-init-help.txt`, `01b-init-run.txt`, `03-prompt-and-commands.md`, `00-transcript-header.md` |
| 2 | Directory tree after planning AND after completion | `02-tree-after-planning.txt`, `02b-tree-after-completion.txt` |
| 3 | Kickoff prompt / command (verbatim) | `03-prompt-and-commands.md` |
| 4 | All agent clarifying questions | `04-clarifications.md` |
| 5 | The three most important artifacts (excerpts) | `05-key-artifacts.md` (full: `spring-petclinic-rest/specs/001-pet-owner-transfer/`) |
| 6 | Every manual correction with reason | `06-manual-corrections.md` |
| 7 | Tests + tool-own verification | `07-tests-initial.txt` (raw), `07b-ac-verification.md` (AC1–AC8 table), `08-tests-followup.txt` |
| 8 | Handling of the follow-up change | `08-followup-change-handling.md` |
| 9 | Which file is the current factual state | `09-source-of-truth.md` |
| 10 | Which decision the tool could NOT make | `04-clarifications.md` (idempotency mechanism) |

## Result (initial change, branch `speckit-initial-change`)

- Flow: constitution → specify → plan → tasks → implement (Spec Kit skills in `.claude/skills`).
- `./mvnw clean test` → **255 tests, 0 failures, 0 errors** (237 baseline + 18 new). AC1–AC8 all met
  (AC2 by construction — `ownerId` is `readOnly`). Committed as `7c83cb1`.

## Result (follow-up change, branch `speckit-follow-up`)

- New numbered feature folder `specs/002-transfer-future-visits/` (Spec Kit's native change model);
  `001/spec.md` left stale (still asserts the superseded AC4) — reconciliation is manual, see #8.
- Change applied: future-visit guard lifted (F1); future visits stay linked (F2);
  `futureVisitsAffected` count reported on the transfer audit + response (F3); audit/idempotency/
  OpenAPI/tests still satisfied (F4). `PetTransferNotAllowedException` + its 409 handler/response
  deleted; `future_visits_affected` column added across the 4 dialect schemas.
- `./mvnw clean test` → **255 tests, 0 failures, 0 errors** (count unchanged — the guard test was
  replaced 1:1 by `shouldTransferPetWithFutureVisitAndReportCount`). Committed as `bac87c9`.
  Test evidence: `08-tests-followup.txt`.
