# Run B — OpenSpec (SEPARATE fresh Claude Code session)

Run this only after Run A (initial + follow-up) is complete. Open a NEW Claude Code session — do not reuse Run A's context.

```bash
cd ~/Documents/workspace/spec-kit-openspec-experiment/spring-petclinic-rest
claude
```

## Kickoff prompt (paste as first message)

Read `../EXPERIMENT.md` — it's the binding contract for this run. This is **Lauf B: OpenSpec** (`@fission-ai/openspec` v1.6.0, already installed). Do these exactly, and tee every command's output into `../evidence/openspec/` (numbered per the evidence list in EXPERIMENT.md):

1. `git switch -c openspec-initial-change baseline`  *(branch from `baseline`, NOT from Run A's branches — identical starting commit)*
2. `export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open`
3. Run `openspec --help` and `openspec init --help`, save to `../evidence/openspec/01-init-help.txt`, then `openspec init` with the actual current flags/profile for Claude Code integration. **Verify the current `/opsx:*` slash-commands the tool installs** — do not assume the older `/openspec:*` names.
4. Drive the OpenSpec flow (propose/explore → `openspec/specs/` current state + `openspec/changes/` proposed delta → apply → sync/archive) against acceptance criteria **AC1–AC8**. **Log every clarifying question and every manual correction — no silent fixes** (evidence #4, #6).
5. Verify with `./mvnw clean test` → `../evidence/openspec/07-tests-initial.txt`. All 237 baseline tests must stay green (AC8).
6. Capture: directory tree after planning and after completion (evidence #2), how the change delta is represented, the 3 key artifacts (evidence #5), which file is the current source of truth after apply/archive (evidence #9), what the tool could NOT decide (evidence #10).

**Do NOT touch the follow-up change yet.** After the initial change lands and is green:

7. `git switch -c openspec-follow-up openspec-initial-change`
8. Feed the follow-up change (EXPERIMENT.md, criteria **F1–F4**). Log whether the change appears as a new delta vs. a mutation, whether prior acceptance criteria stay visible, and whether spec/tasks drift from code (evidence #8). Re-run tests → `../evidence/openspec/08-tests-followup.txt`.

Constraints: same model + CC version as Run A — note both at the top of the transcript. No generation-time claims. No single-run "winner".

## After Run B
Return to the prep session. Next step is `comparison-notes.md` across the 8 dimensions in EXPERIMENT.md §3.4, using only observed evidence.
