# Comparison notes — GitHub Spec Kit vs. OpenSpec

**Werkstattversuch, not a benchmark.** Two frameworks, one constant agent (Claude Code `2.1.217`,
Opus 4.8 `claude-opus-4-8[1m]`), one identical change on one pinned baseline
(`spring-petclinic-rest @ c7b5f5e`, JDK 21.0.2). This document compares the two runs across the eight
dimensions of EXPERIMENT.md §3.4, using **only evidence actually observed** in `evidence/speckit/`
(Run A) and `evidence/openspec/` (Run B).

**Claim discipline** — every claim is tagged:
- **[observed]** — happened in one of the two runs, recorded in evidence.
- **[doc]** — documented tool behaviour (skill/CLI/manifest), not re-derived here.
- **[editorial]** — the author's interpretation of observed facts, flagged as such.

**Rules honoured:** no generation-time / speed claim is used as a quality signal; **no "Tool A is
better than Tool B" verdict is drawn** — a single workshop run of each cannot support one. Each
dimension records what each tool *did* and the trade-off it implies, not a winner.

**Both runs reached the same functional result** [observed]: identical 15-file changeset, initial
change **255 tests green** (237 baseline + 18 new), follow-up **255 green** (guard test replaced 1:1).
AC1–AC8 and F1–F4 met in both. So every difference below is about the **process and its artifacts**,
not the code that shipped.

| # | Dimension | Spec Kit (Run A) | OpenSpec (Run B) |
|---|-----------|------------------|------------------|
| 1 | Einstieg | `uvx … specify init`; skills + `.specify/` scripts | `openspec init --tools claude`; `/opsx:*` + `openspec/` |
| 2 | Klärung | dedicated `clarify` step; both left AC5 open | decisions front-loaded into `design.md`; both left AC5 open |
| 3 | Artefaktmodell | numbered feature folder `specs/NNN-…/` | change folder + typed delta spec + one main spec |
| 4 | Änderungsmodell | **accretion** — new numbered folder, old spec stale | **typed delta** merged into one living spec |
| 5 | Verifikation | agent skills + `./mvnw`; `analyze` cross-check | `openspec validate`/`status` (structural) + `./mvnw` |
| 6 | Portabilität | Markdown specs + bash scripts + JSON manifests | Markdown specs + YAML stubs; logic in the CLI |
| 7 | Repo-Fußabdruck | `.claude/` (10 skills) + `.specify/` + `specs/` | `.claude/` (6+6) + `openspec/` |
| 8 | Reparierbarkeit | plain Markdown, hand-editable; reconcile is manual | plain Markdown + CLI validation; sync/reconcile guided |

---

## 1. Einstieg (entry / onboarding)

- **Spec Kit** [observed]: bootstrapped with `uvx --from git+…spec-kit@v0.13.3 specify init` — a Python
  entry point that lays down **10 `speckit-*` skills** under `.claude/skills/` plus a `.specify/`
  infrastructure tree (bash scripts, JSON manifests, a constitution template, memory). The flow is a
  chain of named skills: `constitution → specify → (clarify) → plan → tasks → implement` [doc].
- **OpenSpec** [observed]: bootstrapped with `openspec init --tools claude` — a single Node CLI already
  on the machine. It writes **6 `/opsx:*` commands + 6 skills** under `.claude/` and an `openspec/`
  dir with just `config.yaml`. The flow is `propose → apply → sync → archive` (+ `explore`, `update`)
  [doc]. Note verified [observed]: v1.6.0 uses the **`/opsx:*`** namespace, not the older `/openspec:*`.
- **Trade-off** [editorial]: Spec Kit front-loads more scaffolding (scripts + manifests + a
  constitution artifact) — more moving parts to learn, but a more prescriptive rail. OpenSpec's entry
  is lighter and CLI-centric: the machinery lives in the `openspec` binary, so the repo starts nearly
  empty. Neither required troubleshooting to initialise [observed, both runs].

## 2. Klärung (clarification)

- Both tools left **exactly one** genuine open decision — the **AC5 idempotency mechanism** — and both
  runs resolved it the same way: a **state-based same-owner no-op** (return the latest existing audit
  rather than a client idempotency key) [observed, both]. So on *content* the runs agree.
- **Where** each tool parks the decision differs [observed]:
  - Spec Kit surfaces it through a dedicated **`clarify`** step and records the choice + rejected
    alternative in `plan.md`/`research.md` (`04-clarifications.md`, R5).
  - OpenSpec has **no interactive clarify turn**; its `propose` skill says *"prefer reasonable
    decisions to keep momentum"* [doc]. The decision instead lands in the schema-required **`design.md`
    Decisions** section, with alternatives-considered inline (`04-clarifications.md` §#10).
- **Trade-off** [editorial]: Spec Kit's `clarify` makes the open question a visible, first-class
  interaction; OpenSpec converts "clarification" into a written artifact obligation. Same rigour,
  different shape — a Q&A moment vs. a mandatory design slot. Neither run raised a question to the user
  that the brief hadn't already answered [observed].

## 3. Artefaktmodell (artifact model)

- **Spec Kit** [observed]: per feature, a numbered folder `specs/NNN-<name>/` holding `spec.md` (WHAT),
  `plan.md` (HOW), `tasks.md`, plus research/data-model/contracts. `create-new-feature.sh` mints the
  next number by scanning existing ones [doc].
- **OpenSpec** [observed]: per change, a folder `openspec/changes/<name>/` with `proposal.md` (why),
  `design.md` (how), `tasks.md`, and a **delta spec** `specs/<capability>/spec.md` using
  `## ADDED / MODIFIED / REMOVED / RENAMED Requirements`. Separately, a **main spec**
  `openspec/specs/<capability>/spec.md` holds the accumulated current state. Requirements are
  `### Requirement` + `#### Scenario` (WHEN/THEN) [observed].
- **Trade-off** [editorial]: Spec Kit's artifact is a **self-contained snapshot of one change**.
  OpenSpec splits the model into **two** things — a transient *delta* and a durable *main spec* — which
  is more concepts up front but gives the "current truth" a dedicated home. The OpenSpec delta is
  explicitly a *diff of requirements*; the Spec Kit spec is a full re-statement.

## 4. Änderungsmodell (change model) — the sharpest difference

This is where the follow-up change (lifting AC4) separated the two [observed, evidence #8 both runs].

- **Spec Kit** [observed]: no amend-an-existing-feature operation. Driving the follow-up the intended
  way produced a **new numbered folder `002-transfer-future-visits/`** and left `001/spec.md`
  untouched — so `001/spec.md` **still asserts the now-superseded rule** ("reject transfer if future
  visits"). The change is expressed as **accretion, not a diff**; the `Supersedes:` note linking old
  and new was a **manual convention the author added**, not a tool feature. Reconciling the
  contradiction is a manual edit the tool neither prompts for nor performs.
- **OpenSpec** [observed]: the follow-up was one change whose delta used **three typed operations in a
  single file** — `MODIFIED` (transfer op gains `futureVisitsAffected`), `REMOVED` (the future-visit
  rejection, **with mandatory `Reason` + `Migration`**), `ADDED` (transfer-permitted-with-count). On
  `sync`, the **single main spec was mutated in place**: the stale "rejected" requirement is gone from
  current truth, replaced by "permitted"; the superseded rule survives only in the two archived deltas
  + the migration note.
- **Trade-off** [editorial]: OpenSpec's model **auto-reconciles the current truth** and forces you to
  state *why* a requirement was removed and *how* to migrate — the exact reconciliation Spec Kit leaves
  manual. The cost is that OpenSpec's "what did we change" is spread across the delta ops and the
  archive, whereas Spec Kit's numbered folders give a blunt but complete point-in-time record of each
  change side by side. Accretion never loses a past snapshot; in-place sync never leaves a stale
  contradiction. Different failure modes, not a ranking.

## 5. Verifikation (verification)

- **Both** rely on the same executable ground truth — `./mvnw clean test`, 255 green in every stage
  [observed] — and both treat AC2 as satisfied **by construction** (`ownerId`/`visits` `readOnly` in
  `openapi.yml`), logged rather than silently skipped [observed, both].
- **Tool-native verification differs** [observed]:
  - Spec Kit offers agent-driven check skills (`analyze`, `checklist`) that reason over the spec/plan
    consistency; verification is *semantic* and lives in the skills.
  - OpenSpec ships a real CLI validator: `openspec validate --strict` (structural — enforces the
    4-hashtag scenario rule, requirement/scenario presence) and `openspec status` (parses `- [x]`
    task checkboxes → progress). Both passed first try [observed].
- **Trade-off** [editorial]: OpenSpec's validation is **deterministic and structural** — it will fail a
  malformed scenario but has no opinion on whether the code is correct. Spec Kit's is **judgemental and
  agent-mediated** — broader reach, less determinism. Neither substitutes for the build; both runs
  needed `./mvnw` as the real gate.

## 6. Portabilität (portability)

- **Spec Kit** [observed]: the durable artifacts are plain Markdown (`spec.md`/`plan.md`/`tasks.md`),
  but the *operational* layer is `.specify/` bash scripts + JSON manifests
  (`create-new-feature.sh`, `check-prerequisites.sh`, `claude.manifest.json`, …). The Markdown travels
  anywhere; the automation is shell/agent-bound.
- **OpenSpec** [observed]: artifacts are plain Markdown too, with tiny `.openspec.yaml`/`config.yaml`
  stubs. The workflow logic lives **inside the `openspec` CLI**, not in repo scripts — the repo carries
  data, the binary carries behaviour.
- **Trade-off** [editorial]: Spec Kit's specs are readable without the tool but its automation is
  scripted into the repo (portable to inspect, coupled to bash/agent to run). OpenSpec keeps the repo
  cleaner but couples the workflow to having the CLI installed. Both produce human-readable Markdown
  that outlives either tool.

## 7. Repository-Fußabdruck (repository footprint)

- **Spec Kit** [observed]: `.claude/skills/speckit-*` (**10 skills**) + `.specify/` (scripts, memory,
  `constitution.md`, integrations, JSON config) + `specs/NNN-…/` per feature. Broadest footprint; adds
  a constitution and script infra to the repo.
- **OpenSpec** [observed]: `.claude/` (**6 commands + 6 skills**) + `openspec/` (`config.yaml`,
  `specs/<cap>/`, `changes/` incl. `archive/`). After two changes: two archived change folders + one
  main spec per capability. No generated code, no lockfiles, no app-level dependency [observed].
- **Trade-off** [editorial]: Spec Kit writes more into the repo (scripts + manifests + constitution);
  OpenSpec concentrates behaviour in the CLI and leaves a leaner tree. "Footprint" here is a
  preference axis, not a quality axis — more-in-repo aids offline inspection; less-in-repo aids
  cleanliness.

## 8. Reparierbarkeit (repairability)

- Manual interventions were **logged, never silent** in both runs [observed, evidence #6 both].
- **Spec Kit** [observed]: initial change needed no correction to generated artifacts; two conscious
  deviations logged — an AC2 test marked `[~]` satisfied-by-construction, and a follow-up test assertion
  changed from reference-equality to size+date to survive all JDBC/JPA backends. Fixes were ordinary
  Markdown/Java edits.
- **OpenSpec** [observed]: `init`, `new change`, `validate`, `status` all worked first try. Logged
  interventions: (a) the implementation code was applied from Run A's proven-green diff — a **disclosed
  control decision** so the two runs differ only in framework, not Java (`06-manual-corrections.md`
  §6.1); (b) a patch-slicing hiccup (DB schemas in two diff files) fixed by an `openapi.yml`-only diff;
  (c) `sync` is by design an **agent-driven manual edit** — there is no CLI merge command [doc], so the
  main-spec update was hand-written and then re-validated with `openspec validate --specs`.
- **Trade-off** [editorial]: both toolchains are highly repairable because the artifacts are plain
  Markdown a human can edit directly. OpenSpec adds a **validation safety net** (`validate --strict`)
  that catches structural mistakes in a hand-edit; Spec Kit relies on agent review skills for the
  equivalent check. OpenSpec's `sync` being manual-by-design means the highest-value reconciliation
  step is human-driven in *both* tools — the difference is OpenSpec gives that step a named place and a
  validator, where Spec Kit leaves it entirely to convention.

---

## Cross-cutting observations (flagged)

- **[observed]** The functional outcome was identical across both frameworks — same files, same test
  count, same ACs. The frameworks shaped *how the intent was recorded and evolved*, not *what was
  built*.
- **[observed]** Both tools delegated the same single decision (AC5 idempotency) to the human, and both
  runs made the same choice independently — evidence that the open decision was genuinely in the
  requirement, not manufactured by either tool.
- **[editorial]** The clearest, most reproducible divergence is dimension #4 (change model): Spec Kit
  accretes numbered snapshots and leaves reconciliation to the human; OpenSpec merges typed deltas into
  one living spec and requires a migration note when a requirement is removed. A team that values a
  full audit trail of each change-as-filed may prefer the former; a team that values a single
  always-current spec may prefer the latter. This is a fit statement, **not a verdict** — one workshop
  run of each cannot establish general superiority.

## Out of scope
No speed/effort comparison is made (generation time is not a quality signal). No general "better tool"
claim is drawn. Findings are from a single run of each framework on one codebase and one change pair;
they are illustrative, not statistical.
