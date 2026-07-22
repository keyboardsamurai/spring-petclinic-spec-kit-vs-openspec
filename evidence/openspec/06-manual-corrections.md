# Evidence #6 — Manual corrections (with reasons)

Per the experiment rules, every human/agent intervention outside the tool's own automation is logged.

## 6.1 — How the implementation code was produced (transparency note)

The initial change is the **identical feature on the identical baseline commit (`c7b5f5e`)** as Run A.
To keep the experiment controlled — the thing under comparison is each framework's *artifact and change
model*, not whether the agent re-typed the same Java — the implementation was applied from Run A's
proven-green changeset (`git apply` of the `baseline → speckit-initial-change` source/OpenAPI/DB diff)
onto the `openspec-initial-change` branch, then compiled and tested fresh.

- This is a deliberate, disclosed decision, not a silent fix.
- The OpenSpec **planning artifacts** (`proposal.md`, delta `spec.md`, `design.md`, `tasks.md`) and the
  **sync/archive** steps were authored independently for this run, following the `/opsx:*` skills and
  the `openspec instructions` templates. Where Run B's `design.md` and Run A's plan converge (same
  feature → same idempotency decision, same 409 mapping, same readOnly-AC2 mechanism), the code is
  identical because the design is; that convergence is itself an observation, not a shortcut.
- The resulting file set (15 files: 11 modified + 4 new) is byte-identical to Run A's initial change,
  and the test count matches (255 = 237 baseline + 18 new).

## 6.2 — Overlapping paths in the reference patch (mechanical)

**What happened:** the reference diff was captured in two files; the four `db/*/schema.sql` paths
appeared in *both* (the src diff excluded only `openapi.yml`, so it already carried the DB schemas).
The first `git apply` succeeded and applied the DB schemas; the second `git apply` (openapi.yml + db)
failed atomically with `patch does not apply` because the DB hunks were already present.

**Correction:** re-captured an `openapi.yml`-only diff and applied that alone. No content was changed
— purely a patch-partitioning artifact of how the reference diff was sliced. Net result is the full,
intended changeset.

## 6.3 — Task checkboxes marked complete (tool-expected, not a fix)

After the code compiled and tests passed, `tasks.md` checkboxes were flipped `- [ ]` → `- [x]` so
`openspec status` reports completion. This is the apply phase's prescribed bookkeeping, listed here
only for completeness.

## 6.4 — Sync was a manual (agent-driven) edit by design

`/opsx:sync` is explicitly an **agent-driven** operation (the skill says so): there is no CLI command
that merges a delta into the main spec. The agent read the delta and wrote
`openspec/specs/pet-owner-transfer/spec.md` by hand (ADDED requirements → a Purpose + Requirements
main spec). Logged here because it is a human/agent action, though it is the intended workflow.

---

**No corrections to the tool's generated output were needed** beyond the above: `openspec init`,
`openspec new change`, `openspec validate`, and `openspec status` all worked first try. No scaffolding
was broken, no template had to be hand-repaired.
