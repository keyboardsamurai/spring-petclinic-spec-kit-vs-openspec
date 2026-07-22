# Evidence #9 — Which file is the current factual state after apply/archive

## Answer: `openspec/specs/pet-owner-transfer/spec.md`

After `sync` + `archive`, the **main spec** under `openspec/specs/<capability>/spec.md` is the single
current source of truth for *what the system does*. It holds plain `## Requirements` (no ADDED/MODIFIED
delta markers) — the accumulated, applied state.

## The lifecycle that gets you there

```
openspec/
├── specs/
│   └── pet-owner-transfer/spec.md          ← CURRENT TRUTH (Purpose + 7 Requirements)
└── changes/
    └── archive/
        └── 2026-07-22-add-pet-owner-transfer/   ← historical record (frozen)
            ├── proposal.md      (why)
            ├── design.md        (how / decisions)
            ├── specs/pet-owner-transfer/spec.md   (the delta: ## ADDED Requirements)
            └── tasks.md         (13/13 [x])
```

- **Before archive:** the truth is *split* — `openspec/specs/` (current) **+** the active change's
  delta in `openspec/changes/<name>/specs/`. `openspec list` shows the change as active.
- **`sync`:** the delta's ADDED/MODIFIED/REMOVED/RENAMED operations are merged into the main spec
  (agent-driven edit). The main spec now reflects the post-change behaviour.
- **`archive`:** the whole change folder moves to `changes/archive/YYYY-MM-DD-<name>/`. `openspec list`
  → "No active changes". The delta becomes history; the main spec stands alone as truth.

## Contrast with Run A (for `comparison-notes.md`, stated as observation)

Run A (Spec Kit) kept truth in **numbered feature folders** (`specs/001-…`, `specs/002-…`) that
accumulate and are **not** merged — `001/spec.md` was left asserting a later-superseded requirement.
OpenSpec instead has one **living main spec per capability** that `sync` mutates in place, with the
per-change deltas retired to `archive/`. So "the current factual state" is a single, always-current
file here, versus "read the latest-numbered folder and reconcile" there. (Follow-up change stresses
exactly this — see `08-followup-change-handling.md`.)
