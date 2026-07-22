# Run A — GitHub Spec Kit · Summary Report

**Werkstattversuch (workshop experiment), not a benchmark.** One tool, one agent, one task, observed
end to end. No cross-tool comparison is drawn here — that is reserved for the synthesis after Run B
(OpenSpec) runs in its own fresh session.

## Constants

| | |
|---|---|
| Agent | Claude Code 2.1.217, model Opus 4.8 (`claude-opus-4-8[1m]`) |
| Tool under test | GitHub Spec Kit **v0.13.3**, installed via `uvx --from git+https://github.com/github/spec-kit.git@v0.13.3` |
| Delivery | Claude Code skills in `.claude/skills/speckit-*/SKILL.md` + `.specify/` infra |
| Codebase | spring-petclinic-rest (Spring Boot 4.x, OpenAPI-first, Maven) |
| Build | Temurin/OpenJDK **21.0.2** (`JAVA_HOME` pinned; PATH Java 24-ea deliberately not used) |
| Verify | `./mvnw clean test` |

## What was built

**Initial change** (AC1–AC8) — an explicit, auditable pet-owner-transfer operation:
a dedicated `POST /pets/{petId}/transfer` endpoint (not the normal pet update), an audit record
(previous owner, new owner, timestamp, reason), rejection when the pet has future visits, idempotent
repeat with no second audit, OpenAPI updated, tests at domain/persistence/API layers, baseline suite
still green.

**Follow-up change** (F1–F4) — the future-visit rule reversed: transfers with future visits are now
allowed, the visits stay linked to the pet, and the response reports how many future visits were
affected; audit, idempotency, contract and tests remain satisfied.

## Flow observed

`constitution → specify → (clarify) → plan → tasks → implement`, each a Spec Kit skill. Feature work
lands in sequentially numbered folders `specs/NNN-<name>/` created by
`.specify/scripts/bash/create-new-feature.sh`, which scans for the highest existing number and mints
the next one.

## Results

| Stage | Branch | Commit | Tests | Verdict |
|-------|--------|--------|-------|---------|
| Baseline | `baseline` | — | 237 | green (starting point) |
| Initial change | `speckit-initial-change` | `7c83cb1` | **255**, 0 fail, 0 err | AC1–AC8 met |
| Follow-up change | `speckit-follow-up` | `bac87c9` | **255**, 0 fail, 0 err | F1–F4 met |

Follow-up test count is unchanged because the guard test was replaced 1:1 by
`shouldTransferPetWithFutureVisitAndReportCount`. AC2 ("owner cannot change via the normal update")
holds **by construction** — `ownerId` is `readOnly` in the `Pet` OpenAPI schema — so no new test was
forced for it (logged, not silently skipped; see evidence #6).

## Key finding — how the follow-up change is represented (evidence #8, *observed*)

Spec Kit has **no amend-an-existing-feature operation**. Driving the follow-up the way the tool
intends produces a **new numbered folder** (`002-transfer-future-visits/`) and leaves
`001/spec.md` untouched — so after the change, `001/spec.md` still asserts the now-superseded rule
("reject transfer if the pet has future visits").

Consequences observed:

1. The original spec is **not** updated; nothing links old and new automatically.
2. The living truth **splits** from the spec: the accurate rule lives in `002/spec.md` + `openapi.yml`
   + code, while `001/spec.md` is a stale point-in-time artifact. A reader who opens `001` first is
   misled.
3. The change is expressed as **accretion, not as a diff** against the old requirement. The
   `Supersedes:` note and delta table in `002/spec.md` are a **manual convention I added** — not a
   tool feature.
4. Reconciling the contradiction is a **manual** editing step the tool neither prompts for nor
   performs.

At the **code** layer the same change is a clean, small diff (delete the guard/exception/handler/409,
compute + persist the count, invert one test). The friction is entirely at the **spec** layer.

## The one decision the tool could not make (evidence #10, *observed*)

**Idempotency mechanism.** The requirement fixes the *observable behavior* (repeat transfer to the
same owner writes no second audit) but not the *mechanism*. Spec Kit surfaced this as a genuine open
choice; the implementer chose a **state-based no-op** (if the pet already belongs to the target,
return the latest existing audit) over a client-supplied idempotency key. Rationale and the rejected
alternative are recorded in `04-clarifications.md` / `research.md` R5.

## Manual corrections (evidence #6, *observed*)

- **Initial change:** none to tool-generated artifacts — scaffolding compiled and passed on the path
  designed in `plan.md`/`research.md`. One conscious task-list deviation: T012 (a dedicated AC2 test)
  marked `[~]` satisfied-by-construction rather than a false `[x]`.
- **Follow-up change:** one deviation — the "future visit still linked" assertion was changed from
  reference equality (`.contains(visit)`, which fails under the JDBC/JPA backends that reload fresh
  `Visit` instances with no `equals()`) to size-unchanged + a date match. Same intent, passes across
  all repo backends.

Design authority the tool explicitly delegates (audit persistence shape, HTTP status choice, response
body) is listed in evidence #6 as decisions, not corrections.

## Claim discipline

- **Observed** (this session): everything in the Results table, the evidence #8 change-model
  behavior, the #10 open decision, the #6 corrections, all test outputs.
- **Documented** (from the tool/codebase, not re-derived here): the Spec Kit skill flow;
  `create-new-feature.sh` numbering; schema.sql-driven table creation; OpenAPI-first generation.
- **Editorial** (interpretation, flagged as such): "the living truth splits from the spec" and "a
  reader who opens `001` first is misled" are the author's reading of the observed accretion model,
  not tool output.

No generation-time / effort claims are made, and **no "Tool A is better than Tool B" conclusion is
drawn** — that would require Run B and is out of scope here.

## Evidence map

Full item-by-item index in `00-INDEX.md`. Artifacts: `01*` install/init · `02*` dir trees
(planning + completion) · `03` verbatim prompts/commands · `04` clarifications (#4/#10) · `05` three
key artifacts · `06` manual corrections · `07*` initial tests + AC table · `08*` follow-up change
handling (#8) + follow-up tests · `09` source of truth. Feature specs live in
`spring-petclinic-rest/specs/001-pet-owner-transfer/` and `.../specs/002-transfer-future-visits/`.

## Out of scope

Run B (OpenSpec) is a **separate fresh session** per the runbook. This report makes no comparative
judgment; it records Run A only.
