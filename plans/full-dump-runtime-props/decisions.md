<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: full-dump-runtime-props

## Auto-confirmed (unattended)

Taken at planning on 2026-12-18 with nobody present. Measured in a scratch clone of `bef66381` over `src/alg/layered` and
`test/helpers` (525 files; every caller of the comparer is in one of the two).

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | `compareFullDump` ignores no property id | keep ignoring `processors` |
| [D2](#d2) | `ignoredProperties()` stays, for `changed` only | shrink or remove it |
| [D3](#d3) | Unit cases are variations of one recorded dump | hand-written graphs; a new recorded row |

## D1: no ignored id {#d1}

**Context.** #219 proposes, as a possible change, to ignore "only what the recordings do not hold", which is `processors`.

**Evidence.**

| Variant of `comparable` | Result |
| ----------------------- | ------ |
| drops `processors` only (the proposal) | 24,806 passed; 3,435 `random` and 3,435 `spacings` values compared per side |
| drops nothing | 24,806 passed |

The recorders would write `processors` if a dumped graph had it: the `Dump.properties` methods of the phase, order, placement,
routing, pipeline, labels and loops recorders filter only `splines.route.start` and the self-loop holder. No `layered-*.json`
ref holds the id, and the second row shows that no replayed dump does. All 1,239 recorded dumps these suites compare hold
`random` as `{ class: 'java.util.Random' }` and a `spacings` whose `graph` is `g0`.

**Decision.** Remove the filter and, with it, the `graphLevel` parameter of `comparable` and the import of
`ignoredProperties`. A `processors` property on one side only is then a reported difference, as for any other id.

**Rejected.** Ignoring `processors`: it keeps a special case that no row needs and hides an extra TypeScript property. Should
a later recorder dump a graph after `GraphConfigurator.prepareGraphForLayout`, the ref will hold the id, and the comparison
should then say how the two encodings differ.

## D2: `ignoredProperties()` is the `changed` rule {#d2}

<!-- Code review: the line numbers in this plan are those of bef66381. Revisit if anyone follows them against HEAD. -->

The recorders' `IGNORED_IDS` filters `changed`, and `layered-phase-replay-dump.ts:179`, `:233` and `:241` mirror it;
`layered-phase-replay-pre-state.test.ts` uses it too. Those uses stay. Its doc comment, "The property ids no dump compares", is
no longer true and becomes a statement about `changed`.

## D3: how the cases are built {#d3}

Take `scenarios/GreedyCycleBreaker/cycle` from `layered-phases.json`, the row #184's tests use, and vary only the graph's
`properties`. Expected messages come from `compareLGraphDump`'s existing format, seen at planning.

**Trap:** `comparableValue` shortens a `{ class }` encoding to its simple name on both sides, so `{ class: 'Random' }` equals the
recorded `java.util.Random`. The "other class" case needs another simple name, for example `java.lang.Object`.

**Rejected.** A new recorded row: it would need a recorder run and adds nothing, since the recordings already hold both.

## Operational readiness (auto-confirmed)

Observability, scaling, on-call: N/A, test tooling with no runtime. Rollback: **Reversible** (revert the commit).
Compatibility: nothing published changes.
