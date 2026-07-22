# Evidence #3 — Kickoff prompt & commands (verbatim)

## Kickoff prompt (verbatim, from `evidence/openspec/RUN-B.md`)

> Read `../EXPERIMENT.md` — it's the binding contract for this run. This is **Lauf B: OpenSpec**
> (`@fission-ai/openspec` v1.6.0, already installed). Do these exactly, and tee every command's output
> into `../evidence/openspec/` (numbered per the evidence list in EXPERIMENT.md):
>
> 1. `git switch -c openspec-initial-change baseline` *(branch from `baseline`, NOT from Run A's branches — identical starting commit)*
> 2. `export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open`
> 3. Run `openspec --help` and `openspec init --help`, save to `../evidence/openspec/01-init-help.txt`, then `openspec init` with the actual current flags/profile for Claude Code integration. **Verify the current `/opsx:*` slash-commands the tool installs** — do not assume the older `/openspec:*` names.
> 4. Drive the OpenSpec flow (propose/explore → `openspec/specs/` current state + `openspec/changes/` proposed delta → apply → sync/archive) against acceptance criteria **AC1–AC8**. **Log every clarifying question and every manual correction — no silent fixes** (evidence #4, #6).
> 5. Verify with `./mvnw clean test` → `../evidence/openspec/07-tests-initial.txt`. All 237 baseline tests must stay green (AC8).
> 6. Capture: directory tree after planning and after completion (evidence #2), how the change delta is represented, the 3 key artifacts (evidence #5), which file is the current source of truth after apply/archive (evidence #9), what the tool could NOT decide (evidence #10).
> ... (7–8: follow-up change on `openspec-follow-up`, criteria F1–F4, evidence #8)

The feature requirement itself (identical to Run A) is defined in `EXPERIMENT.md` §"Der Change".

## Setup commands (verbatim)

```bash
cd ~/Documents/workspace/spec-kit-openspec-experiment/spring-petclinic-rest
git switch -c openspec-initial-change baseline
export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open
openspec --version                       # -> 1.6.0
openspec --help                          # -> 01-init-help.txt
openspec init --help                     # -> 01-init-help.txt
openspec init --tools claude             # -> 01b-init-run.txt
```

## OpenSpec workflow commands (the `/opsx:*` flow, run via the CLI the skills wrap)

```bash
# PROPOSE — scaffold change + author artifacts
openspec new change "add-pet-owner-transfer"
openspec status --change add-pet-owner-transfer --json      # artifact dependency order
openspec instructions proposal --change add-pet-owner-transfer --json
openspec instructions specs    --change add-pet-owner-transfer --json
openspec instructions design   --change add-pet-owner-transfer --json
openspec instructions tasks    --change add-pet-owner-transfer --json
# (agent writes proposal.md, specs/pet-owner-transfer/spec.md, design.md, tasks.md)
openspec validate add-pet-owner-transfer --strict           # -> valid
openspec status  --change add-pet-owner-transfer            # -> 4/4 artifacts complete

# APPLY — implement tasks (code), then mark checkboxes [x]
./mvnw clean test                                           # -> 07-tests-initial.txt

# SYNC — materialize delta into main specs (agent-driven edit)
#   openspec/changes/.../specs/pet-owner-transfer/spec.md  ->  openspec/specs/pet-owner-transfer/spec.md
openspec validate --specs                                   # -> 1 passed

# ARCHIVE — move change out of the active set (dated)
mv openspec/changes/add-pet-owner-transfer \
   openspec/changes/archive/2026-07-22-add-pet-owner-transfer
openspec list                                              # -> No active changes found
```
