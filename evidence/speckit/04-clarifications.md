# Evidence #4 & #10 — Clarifying questions and the decision the tool could not make

Spec Kit's `/speckit-specify` skill is instructed to "make informed guesses… only mark
[NEEDS CLARIFICATION] for critical decisions with multiple reasonable interpretations and no
reasonable default (max 3)". Running the flow against AC1–AC8 surfaced the decision points below.
Per the experiment rule (no silent fixes), each is logged with how it was resolved and the source
of the answer. **No question was silently skipped.**

| # | Decision point raised | Resolved to | Source of answer |
|---|-----------------------|-------------|------------------|
| C1 | **Idempotency mechanism (AC5)** — the source description explicitly leaves this "to be observed". | State-based: if the pet already belongs to the target owner, the call is a no-op success, writes no new audit row, and returns the latest existing audit. No caller-supplied idempotency key. | **Tool/agent decision** — not derivable from the description. See below (evidence #10). |
| C2 | Is a `reason` required, or optional? | Required (AC3 mandates a reason in every audit entry; a transfer with no reason is rejected 400). | Derived from AC3. |
| C3 | What counts as a "future" visit? | `visit.date` strictly after `LocalDate.now()` (a same-day visit does not block). | Reasonable default; recorded in spec Assumptions. |
| C4 | HTTP status for the future-visit guard violation. | `409 Conflict` (well-formed request, conflicting state), vs 400 for malformed input. | Convention decision; recorded in research.md R6. |
| C5 | Must the receiving owner already exist, or can transfer create one? | Must already exist; transfer never creates owners (404 if missing). | Reasonable default; recorded in spec Assumptions. |
| C6 | Endpoint shape (path + verb) and response body. | `POST /pets/{petId}/transfer`, body `{newOwnerId, reason}`, returns the `PetTransfer` audit record. | Design decision; a dedicated path is required by AC1/AC2. |

None of C2–C6 rose to a blocking `[NEEDS CLARIFICATION]` marker: each had a reasonable default or a
direct answer in the acceptance criteria, so the spec was written with 0 markers and passed its
quality checklist on the first iteration.

## Evidence #10 — the one decision the tool could NOT make on its own

**The idempotency *mechanism* (C1 / AC5 / FR-008).** The original change description says only that a
repeated identical transfer must be idempotent and marks the mechanism as "a decision to observe".
There is no reasonable single default the tooling can derive purely from the description, because
two defensible mechanisms exist with different footprints:

- **State-based (chosen)**: "identical" = the pet already belongs to the requested owner ⇒ no-op.
  Zero new API surface, fully testable, fits this domain (a transfer naturally converges).
- **Caller-supplied idempotency key**: the general distributed-systems answer, but adds a request
  field + a dedup store for a guarantee the state-based rule already provides here.

Spec Kit's spec step does not choose between these — it (correctly) flags the ambiguity. The choice
was made by the agent during planning (research.md R5) and recorded as an assumption, exactly the
kind of decision the experiment expects a human/agent to own rather than the tool. This is the
single point where the tool deferred rather than decided.
