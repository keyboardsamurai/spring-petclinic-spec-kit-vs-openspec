# Evidence #9 — Which file is the current factual state (fachlicher Stand) after completion

Spec Kit keeps the **human source of truth per feature in `specs/<NNN-feature>/spec.md`**, with
`plan.md` + `tasks.md` as the derived design/execution record. There is no single global,
continuously-reconciled spec document: each feature run creates its own numbered folder.

For this feature, after completion the authoritative layers are:

| Layer | File(s) | Role |
|-------|---------|------|
| Business/requirements truth | `specs/001-pet-owner-transfer/spec.md` | WHAT/WHY — the reference for "what the transfer feature is supposed to do". |
| Design truth | `specs/001-pet-owner-transfer/plan.md` (+ research/data-model/contracts) | HOW it was decided to be built, incl. the idempotency decision. |
| Task/status truth | `specs/001-pet-owner-transfer/tasks.md` | The executed checklist (tasks marked `[X]` by `/speckit-implement`). |
| Executable contract | `src/main/resources/openapi.yml` | The live API contract the server interface is generated from. |
| Executable behavior | the Java implementation + tests | The running truth verified green. |

**Key observation for the comparison:** Spec Kit's `spec.md` is a *point-in-time capture of one
change*, not a living document that later changes edit in place. The feature folder is numbered
(`001-…`) and a subsequent change would normally create a **new** numbered feature folder rather
than amend this one. So "the current factual state" is distributed across the per-feature
`spec.md` plus the always-current `openapi.yml` + code — the spec folder is the design record of
*this* change, not a self-updating single source that reflects all later changes. (How the
follow-up change is represented is captured in evidence #8.)
