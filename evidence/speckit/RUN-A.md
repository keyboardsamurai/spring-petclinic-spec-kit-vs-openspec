# Run A — GitHub Spec Kit (fresh Claude Code session)

Open a NEW Claude Code session in the repo, then paste the prompt below.

```bash
cd ~/Documents/workspace/spec-kit-openspec-experiment/spring-petclinic-rest
claude
```

## Kickoff prompt (paste as first message)

Read `../EXPERIMENT.md` — it's the binding contract for this run. This is **Lauf A: GitHub Spec Kit**. Do these exactly, and tee every command's output into `../evidence/speckit/` (numbered per the evidence list in EXPERIMENT.md §"Zu erfassende Evidenz"):

1. `git switch -c speckit-initial-change baseline`
2. `export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open`
3. Run `uvx --from git+https://github.com/github/spec-kit.git@v0.13.3 specify init --help`, save it to `../evidence/speckit/01-init-help.txt`, then init with the **actual** current flags for Claude Code integration — do not assume flag names.
4. Drive the Spec Kit flow (constitution → specify → plan → tasks → implement) against acceptance criteria **AC1–AC8**. **Stop and log every clarifying question and every manual correction — no silent fixes** (evidence #4, #6).
5. Verify with `./mvnw clean test` → `../evidence/speckit/07-tests-initial.txt`. All 237 baseline tests must stay green (AC8).
6. Capture the directory tree after planning and after completion (evidence #2), the 3 key artifacts (evidence #5), which file is the current source of truth (evidence #9), and what the tool could NOT decide (evidence #10).

**Do NOT touch the follow-up change yet.** After the initial change lands and is green:

7. `git switch -c speckit-follow-up speckit-initial-change`
8. Feed the follow-up change (EXPERIMENT.md, criteria **F1–F4**). Log how Spec Kit represents the changed rule against the existing spec (evidence #8). Re-run tests → `../evidence/speckit/08-tests-followup.txt`.

Constraints (EXPERIMENT.md §Konstanten): Claude Code is the constant agent — note the exact model + CC version at the top of the transcript. No generation-time claims. No "Tool A is better" conclusions.

## After Run A
Start a SEPARATE fresh session for OpenSpec using `../evidence/openspec/RUN-B.md`.
