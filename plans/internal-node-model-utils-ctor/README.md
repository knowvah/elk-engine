<!-- SPDX-License-Identifier: EPL-2.0 -->

# internal-node-model-utils-ctor: mission brief (issue #180)

## Objective

Xtext 2.36.0 `InternalNodeModelUtils.java:46-48` is `protected InternalNodeModelUtils() { throw new AssertionError(); }`.
The port, `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts:10`, has `private constructor() {}`: the constructor is there,
the throw is not. This mission ports the throw with the shim `src/java/lang/AssertionError.ts`
([D1](decisions.md#d1-the-constructor-throws-the-shim-with-no-message)), pins it with one additive test
([D3](decisions.md#d3-one-additive-test-through-reflectconstruct)), and removes the file's coverage-baseline entry, which the
untested constructor kept at 80% functions ([D4](decisions.md#d4-the-coverage-baseline-entry-leaves)).

The same construct (a hidden utility-class constructor whose Java `throw` the port dropped) has two more sites, in other
bundles: `LGraphAdapters.java:51-53` and `ElkGraphAdapters.java:55-57` (`IllegalStateException`). Under the queue's "fix the
class" rule they go to one `follow-up` audit issue, not into this mission ([D5](decisions.md#d5-the-two-elk-sites-go-to-one-audit-issue)).

Exit (#180, "Done when"):

- `new` of `InternalNodeModelUtils` (through `Reflect.construct`) throws an `AssertionError` with an empty message, and a test
  pins it.
- `tools/coverage-gate/baseline.json` has no `InternalNodeModelUtils.ts` entry, and the coverage gate passes.
- No expected value of an existing test changes (AD-13). The new assertions are additive.
- One `follow-up` audit issue lists the two ELK sites, with a drafted translation rule (or a comment on an existing issue).
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base, with `Refs: #180`. `plans/roadmap.md`
  gains `## Revision <date> (internal-node-model-utils-ctor)`.

**Not in this mission:** the `LGraphAdapters` and `ElkGraphAdapters` constructors (other bundles, D5); any change to
`AssertionError.ts`, to `computeLineBreaks`/`getLine`, to a ref, vector, golden, oracle patch or `ELK_COMMIT`; any edit to an
earlier `plans/` file.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md) and
   `.agent-notes/internal-node-model-utils-ctor-planning.md`. Then run `gh issue view 180 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/internal-node-model-utils-ctor .agent-notes/internal-node-model-utils-ctor-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add internal-node-model-utils-ctor mission brief"`. Record the squash
   base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`b10f2c5e` at planning).
4. Oracle: none is run (D6). Journal the state of `~/git/knowvah/elk-oracle/oracle-build.json` anyway.
5. Baseline: see the journal's `plan` row. Rerun it only if the base sha differs from `b10f2c5e`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model and API contracts.** None. `InternalNodeModelUtils` is not exported from `src/index.ts`; its only use is the
  static calls from `src/xtext/parser/LineSource.ts`. Nothing constructs it (no `new`, no subclass), so no parse or layout
  output changes.
- **Service dependencies.** None.

| File (relative to `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ------ | ---- |
| `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts` | Modify (`:10` constructor, its doc, import) | T1 |
| `src/xtext/nodemodel/impl/InternalNodeModelUtils.test.ts` | Modify (one additive `describe`) | T1 |
| `tools/coverage-gate/baseline.json` | Modify (remove the entry at `:1596-1606`) | T1 |
| This mission's journal, the README's batch table and summary | Modify | T1, T2 |
| `plans/roadmap.md` (appended section), `.agent-notes/internal-node-model-utils-ctor.md` | Modify / Create | T2 |

No package, env var or database change.

## Quality gates

- After T1: `npm run typecheck`, `npx prettier --check <changed files>`, and
  `npx vitest run packages/elk-engine/src/xtext/nodemodel packages/elk-engine/test/coverage-gate`. At planning the first path
  ran 1 file, 11 tests; after T1 it runs 12 or more, new tests only.
- T2 runs queue gates 1-7 ([T2](batch-1/T2-close-out.md)). Start `npm run coverage` detached with `nohup ... ; echo "exit $?"`
  and poll it for at most 9 minutes at a time. At planning it took about 10 minutes.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 5: the coverage gate still lists the file after T1.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Port the throw; audit issue, gates, roadmap and squash | T1, T2 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns both tasks, every commit and every `gh` call. No subagents: the work is
three small edits and one issue.

**Time:** about 45 min: 15 min for T1, 30 min for T2, most of it the coverage run.

## Landing

1. Tag the tip `internal-node-model-utils-ctor/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T2's message.
   The footer is `Refs: #180`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0-D6 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md), [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents: `src/alg/layered/p5edges/splines/SplinesMath.ts:80-87` (a ported private constructor that throws the shim) and
  its test `SplinesMath.test.ts:124-133`; `plans/assertion-error-shim/decisions.md` D3.

## Mission summary (2026-12-16)

Completed 2026-12-16: 2 of 2 tasks. No halt, no gate rerun.

- **Result.** `new` of `InternalNodeModelUtils` (through `Reflect.construct`) throws an `AssertionError` with an empty
  message, as `InternalNodeModelUtils.java:46-48` does; the file has no coverage-baseline entry and is at 100 on all four
  metrics.
- **Landed.**
  - The constructor throws the shim, with its `@see` doc and one class-comment sentence (D1); it stays `private` (D2).
  - One additive test (D3). No existing expected value changed.
  - The `baseline.json` entry removed (D4); no inventory assertion counts entries.
  - #251 (`follow-up`, `cause:translation-gap`) for the `LGraphAdapters` and `ElkGraphAdapters` constructors, with the
    enumeration and a drafted translation rule (D5).
  - The roadmap revision and a comment on #180 (labels unchanged).
- **Not as planned.** Nothing. No `.agent-notes/internal-node-model-utils-ctor.md`: no discovery beyond the planning note.
- **Decisions.** D0-D6 as planned; no deviation.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation);
  - coverage: 1,325 files, 53,728 tests, 98.94 / 97.16 / 98.69 / 98.98;
  - docs build, and CodeQL with no new accepted entry;
  - `test/golden/refs/` untouched against the base.
