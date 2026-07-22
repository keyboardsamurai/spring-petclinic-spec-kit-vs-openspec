# Evidence #3 — Verbatim kickoff prompt and exact commands

## Kickoff prompt (from evidence/speckit/RUN-A.md, pasted as first message)

> Read `../EXPERIMENT.md` — it's the binding contract for this run. This is **Lauf A: GitHub Spec
> Kit**. Do these exactly, and tee every command's output into `../evidence/speckit/` … [full text
> in RUN-A.md §"Kickoff prompt"].

The initial feature request driven through the flow (from EXPERIMENT.md §"Der Change"):

> Füge einen expliziten Vorgang hinzu, mit dem ein Haustier von einem Halter auf einen anderen
> übertragen wird. (Add an explicit operation to transfer a pet from one owner to another.)

Acceptance criteria AC1–AC8 as listed in EXPERIMENT.md.

## Exact commands run (in order)

```bash
# branch + JDK
git switch -c speckit-initial-change baseline
export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open

# Spec Kit install — help first (flags not guessed), then init in place
uvx --from git+https://github.com/github/spec-kit.git@v0.13.3 specify init --help \
  | tee ../evidence/speckit/01-init-help.txt
uvx --from git+https://github.com/github/spec-kit.git@v0.13.3 specify init \
  --here --force --integration claude --script sh \
  | tee ../evidence/speckit/01b-init-run.txt

# Spec Kit flow (skills installed to .claude/skills, driven per their SKILL.md):
#   constitution -> specify -> plan -> tasks -> implement
bash .specify/scripts/bash/setup-plan.sh --json     # scaffolds plan.md
bash .specify/scripts/bash/setup-tasks.sh --json    # locates task template

# API contract first, then regenerate the server interface + DTOs
./mvnw generate-sources

# Verification (run by the implement step)
./mvnw clean test | tee ../evidence/speckit/07-tests-initial.txt
```

## Init flags chosen (from `01-init-help.txt`, not guessed)

- `--here` + `--force`: initialize in the existing non-empty repo dir (merge, skip confirmation).
- `--integration claude`: Claude Code integration (installs `speckit-*` skills to `.claude/skills`;
  "Claude installs skills by default" per the help).
- `--script sh`: bash scripts (macOS).

## Tool / agent facts (constants)

- Spec Kit **v0.13.3**, installed via `uvx --from git+https://github.com/github/spec-kit.git@v0.13.3`.
- Agent: **Claude Code 2.1.217**, model **Opus 4.8** (`claude-opus-4-8[1m]`).
- Build JDK: **Temurin/OpenJDK 21.0.2** (`~/.sdkman/candidates/java/21.0.2-open`).
