<!-- SPDX-License-Identifier: EPL-2.0 -->

# iproperty-brand: mission brief (issue #191)

## Objective

Java tests `obj instanceof IProperty<?>` in `Property.equals` (`Property.java:103`) and in the second arm of
`LayoutOptionData.equals` (`LayoutOptionData.java:170`). The port's stand-in, `isIProperty`
(`src/graph/properties/Property.ts:14-16`), accepts any object with a `getId` function. So a `LayoutAlgorithmData` or
`LayoutCategoryData` compares equal to a property with the same id, where Java says not equal: four of the oracle's
seven comparisons in #191 differ. The maintainer ruled option 4, a run-time brand (comment on #191, 2026-12-10).

This mission adds a module-local brand symbol with a guard
([D1](decisions.md#d1-the-brand-is-a-module-local-unique-symbol-declared-as-an-internal-field)) and sets it on `Property`
and `LayoutOptionData`. It switches the two `equals` bodies to the guard, and leaves the converters' `checkCast` on the
duck type ([D2](decisions.md#d2-the-brand-replaces-the-guard-in-the-two-equals-bodies-only)). It flips the one
assertion the ruling names ([D3](decisions.md#d3-the-one-expected-value-the-ruling-changes)) and pins the oracle values,
re-measured first ([D4](decisions.md#d4-the-oracle-values-are-re-measured-before-the-tests)).

Exit: [D0](decisions.md#d0-what-done-means). **Not in this mission:** the two `PropertyKeyValueConverter` casts,
`IProperty.ts`, `src/index.ts`, any ref, vector, golden, oracle patch or `ELK_COMMIT`, and any edit to an earlier `plans/`
line ([D7](decisions.md#d7-what-does-not-change)).

The class is closed in this mission. Over `git archive 8bca22f4 plugins`, an ast-grep scan for `instanceof` inside a
method named `equals` finds an interface type at only these two sites. The other 16 types are all classes (journal `plan`
row).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/iproperty-brand-planning.md`. Then run `gh issue view 191 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/iproperty-brand .agent-notes/iproperty-brand-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add iproperty-brand mission brief"`. Record the squash base in the
   journal: the driver's base if the prompt names one, otherwise that commit's parent (`738e4947` at planning).
4. Oracle: T1 runs one probe (D4). Check `~/git/knowvah/elk-oracle/oracle-build.json` first (stop 3).
5. Baseline: see the journal's `plan` row. Rerun it only if the base sha differs from `738e4947`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model.** None. No ref, JSON or `.elkt` output changes. The engine's property maps key on `getId()` through the
  `PROPERTY` strategy (`MapPropertyHolder.ts:18-21`), which never calls `equals`.
- **API contract.** `Property` is exported (`src/index.ts:26`). Its `equals` now returns `false` for an object that is
  neither a `Property` nor a `LayoutOptionData` (nor a subclass), including a plain object typed `IProperty`. This is the
  ruled behaviour change. The signature is unchanged, and so is the export count (72). The package is unpublished
  (`0.0.0-development`).
- **Service dependencies.** None.

| File (relative to `packages/elk-engine/` unless rooted)                    | Action                                      | Task   |
| -------------------------------------------------------------------------- | ------------------------------------------- | ------ |
| `src/graph/properties/Property.ts`                                         | Modify (brand, guard, field, `equals`, doc) | T1     |
| `src/graph/properties/Property.test.ts`                                    | Modify (`:214` flipped, D3; additive tests) | T1     |
| `src/core/data/LayoutOptionData.ts`                                        | Modify (import, field, `equals` arm 2)      | T1     |
| `src/core/data/LayoutOptionData.test.ts`                                   | Modify (additive `describe`, oracle values) | T1     |
| `docs/translation-rules.md` (rooted), `docs/conformance.md` (rooted)       | Modify (row 601; one divergence bullet)     | T2     |
| `plans/roadmap.md` (append), `.agent-notes/iproperty-brand.md` (create)    | Modify / Create                             | T3     |
| This mission's journal, README batch table and summary                     | Modify                                      | T1-T3  |

No package, env var or database change.

## Quality gates

- After T1: `npm run typecheck`, `npx prettier --check <changed files>`, `npm run complexity`, and
  `npx vitest run packages/elk-engine/src/graph/properties packages/elk-engine/src/core/data packages/elk-engine/test/architecture`.
- T3 runs queue gates 1-7 ([T3](batch-1/T3-close-out.md)). Start `npm run coverage` detached with
  `nohup ... ; echo "exit $?"`, and poll it for at most 9 minutes at a time. The planning baseline's duration is in the
  journal.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 1: a test elsewhere in the suite compares a
`Property` with a plain object.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Brand and tests; docs; gates, roadmap and squash | T1, T2, T3 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns every task, every commit and every `gh` call. No subagents: the
work is four small edits, two doc rows and one probe.

**Time:** about 70 min: 30 for T1, 10 for T2, and 30 for T3, most of it the coverage run.

## Landing

1. Tag the tip `iproperty-brand/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T3's
   message. The footer is `Refs: #191`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0-D7 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md), [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedent brand: `src/alg/layered/IHierarchyAwareLayoutProcessor.ts`, `src/alg/layered/p3order/LayerSweepCrossingMinimizer.ts:64`.
- The audit that found it: `plans/value-equals-audit/decision-journal.md`, rows `T5 O11.1/O14.1`;
  `.agent-notes/value-equals-audit.md:156-164`.

## Mission summary (2026-12-16)

Completed 2026-12-16: 3 of 3 tasks. No halt, no gate rerun.

- **Result.** `Property.equals` and `LayoutOptionData.equals` give the oracle's seven values of #191: a
  `LayoutAlgorithmData` or `LayoutCategoryData` with the same id is no longer equal to a property.
- **Landed.**
  - `IPROPERTY_BRAND` and `isIPropertyInstance` in `Property.ts`; the `@internal` brand field on `Property` and
    `LayoutOptionData`; both `equals` bodies on the brand (D1, D2). `isIProperty` stays for the converters.
  - One expected value changed under the ruling, `Property.test.ts:214` `true` → `false` (D3); seven additive tests.
  - Translation rule § 6.10 row and one conformance divergence bullet (D5).
  - The roadmap revision, `.agent-notes/iproperty-brand.md`, and a comment on #191 (labels unchanged).
- **Review (2026-12-17).** `/code-review` APPROVE; 11 items fixed and 2 claims refuted (journal `review` rows): six more
  probe values pinned, the converters' duck type pinned, the fixture in `test/helpers/`, and TSDoc and two
  `Code review:` comments in `Property.ts`.
- **Not as planned.** The note's classpath recipe needed `sed -n "19,72p"` instead of `19,69p` (journal `deviation`).
- **Decisions.** D0-D7 as planned.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation);
  - coverage: 1,326 files, 53,747 tests, 98.94 / 97.16 / 98.69 / 98.98;
  - docs build (no brand in the reference), and CodeQL with no new accepted entry;
  - `test/golden/refs/` untouched against the base.
