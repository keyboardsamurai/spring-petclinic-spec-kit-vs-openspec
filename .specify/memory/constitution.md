<!--
Sync Impact Report
==================
Version change: (template / unversioned) → 1.0.0
Bump rationale: Initial ratification of a concrete constitution for spring-petclinic-rest
  (previous file was the unfilled template). MAJOR baseline 1.0.0.
Principles defined:
  I.   API Contract First (OpenAPI is the source of truth)
  II.  Layered Architecture (REST → Service → Repository)
  III. Test Discipline (NON-NEGOTIABLE — baseline stays green)
  IV.  Backward Compatibility by Default
  V.   Explicit, Auditable State Changes
Added sections: Additional Constraints (tech stack); Development Workflow; Governance
Removed sections: none (template placeholders replaced)
Templates reviewed for alignment:
  ✅ .specify/templates/plan-template.md  — Constitution Check gate references these principles
  ✅ .specify/templates/spec-template.md  — spec stays implementation-agnostic (Principle scope respected)
  ✅ .specify/templates/tasks-template.md — test-task categorization consistent with Principle III
Follow-up TODOs: none
-->

# spring-petclinic-rest Constitution

## Core Principles

### I. API Contract First

The REST API is defined by the OpenAPI specification before it is implemented. Any new or
changed endpoint MUST be expressed in the OpenAPI document first; server interfaces and DTOs
are generated from that contract, never hand-drifted away from it. Rationale: the project
already generates its API layer from OpenAPI at build time — the spec is the single agreed
description of the surface, so consumers and tests can rely on it.

### II. Layered Architecture

Request handling flows in one direction: REST controller → service (`ClinicService`) →
repository. Controllers hold no business rules; business rules and transaction boundaries live
in the service layer; persistence details stay in repositories. New behavior MUST slot into
this existing layering rather than bypass it. Rationale: the codebase is organized this way and
every existing test assumes it.

### III. Test Discipline (NON-NEGOTIABLE)

The baseline test suite (237 tests) MUST stay green at all times. New behavior MUST be covered
at the layers it touches — domain/service, persistence, and API. A change is not "done" until
`./mvnw clean test` passes with zero failures, errors, and unexpected skips. Rationale: the
experiment's core safety property is that existing behavior is provably preserved.

### IV. Backward Compatibility by Default

Existing endpoints keep their observable behavior unless a change explicitly and intentionally
alters them. New capability is added as new operations, not by silently widening or repurposing
an existing endpoint. Rationale: consumers depend on current behavior; surprises are regressions.

### V. Explicit, Auditable State Changes

A meaningful change of ownership or lifecycle state of a domain entity MUST be a dedicated,
explicitly-named operation — not a side effect of a generic update — and MUST leave an audit
record capturing what changed, from what, to what, when, and why. Rationale: ownership transfer
is a business event; it needs to be intentional, traceable, and impossible to trigger by accident.

## Additional Constraints

- **Stack**: Java 17+ language level, built and tested on Temurin/OpenJDK 21; Spring Boot 4.x;
  Maven (`./mvnw`). The build JDK for this project is pinned to 21.0.2.
- **API generation**: OpenAPI + `openapi-generator` (Spring delegate pattern). Generated sources
  are build output, not edited by hand.
- **Persistence**: Spring Data / JPA repositories behind the default Spring profile; schema and
  seed data live in the project's SQL resources.
- **Mapping**: DTO ↔ entity conversion uses the project's existing mapper mechanism (MapStruct);
  new DTOs are mapped the same way.

## Development Workflow

- Changes follow the Spec Kit flow: constitution → specify → (clarify) → plan → tasks → implement.
- The Constitution Check gate in `plan-template.md` MUST be evaluated before and after design;
  unjustified violations block planning.
- Every human intervention or manual correction during a run is logged, not applied silently.
- Verification is `JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test`.

## Governance

This constitution supersedes ad-hoc practice for work done under the Spec Kit flow in this
repository. Amendments require an explicit edit to this file with a Sync Impact Report and a
semantic version bump: MAJOR for principle removals/redefinitions, MINOR for a new principle or
materially expanded guidance, PATCH for clarifications. Plans and reviews MUST verify compliance
with the principles above; added complexity MUST be justified in the plan's Complexity Tracking
section or removed.

**Version**: 1.0.0 | **Ratified**: 2026-07-22 | **Last Amended**: 2026-07-22
