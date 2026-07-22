# Evidence #6 — Manual corrections and human/agent interventions (initial change)

Per the experiment rule "keine stillen manuellen Korrekturen" (no silent manual corrections), every
human/agent decision that went beyond a mechanical execution of the tool output is listed here.

## Corrections to tool-generated artifacts

**None required.** The Spec Kit skills generated the constitution/spec/plan/tasks scaffolding, and
the implementation compiled and passed on the path designed in `plan.md`/`research.md`. No generated
artifact had to be rewritten to fix an error.

## Decisions the agent made that the tool left open (design authority, not corrections)

These are decisions Spec Kit's prompts explicitly delegate to the implementer ("make informed
guesses", "resolve NEEDS CLARIFICATION"), recorded for transparency:

1. **Idempotency mechanism** — state-based no-op vs. client key. Chosen: state-based. (Full
   rationale in `04-clarifications.md` / research.md R5. This is also evidence #10.)
2. **Audit persistence shape** — one ungated Spring Data `JpaRepository` instead of the three
   profile-specific impls the existing entities use. Rationale in research.md R3. **Verified**: it
   wired as a bean under all four profile combinations (h2/hsqldb × jdbc/jpa/spring-data-jpa); the
   `EntityManager` fallback described in the plan was **not** needed.
3. **HTTP status for the future-visit guard** — `409 Conflict` (well-formed request, conflicting
   state) via a dedicated `PetTransferNotAllowedException` + one `@ExceptionHandler`.
4. **Transfer response body** — return the `PetTransfer` audit record (200), not `204 No Content`.
   This is the operation's natural result and keeps the follow-up (report count of affected future
   visits) a small additive change.

## Deviation from the task list

- **T012 (AC2 dedicated regression test)** was **not** implemented as a new test. AC2 ("owner change
  via the normal update is impossible") is satisfied *by construction*: `ownerId` is `readOnly` in
  the `Pet` OpenAPI schema so it never reaches an editable request body, and both update controllers
  only set name/birthDate/type. The existing `AbstractClinicServiceTests.shouldUpdatePetName` already
  demonstrates update touches only the name. Marked `[~]` (satisfied-by-construction) in tasks.md
  rather than a false `[x]`. This is the one place the planned task list was consciously not followed
  to the letter, and the reason is logged here.

## Follow-up change (branch `speckit-follow-up`, feature 002) — one deviation

- **F2 "future visit still linked" test assertion.** The task (T107) suggested asserting the pet's
  `getVisits()` "still contains" the future visit via reference equality (`.contains(visit)`). That
  fails under the JDBC/JPA repositories, which reload fresh `Visit` instances, and `Visit` has no
  `equals()`. Corrected to assert **size unchanged + a match on the future visit's date**
  (`anyMatch(v -> futureDate.equals(v.getDate()))`) — same intent (visit stays linked to the pet),
  passing across all three repo backends. Logged here rather than silently swapped. No other
  follow-up artifact needed correction; the guard removal / count / audit changes applied as planned.

## Environment interventions (non-code)

- Init flags were taken from `specify init --help` (evidence #1), not guessed.
- `JAVA_HOME` pinned to `21.0.2-open` for every build/test invocation (PATH Java is 24-ea and must
  not be used, per EXPERIMENT.md constants).
