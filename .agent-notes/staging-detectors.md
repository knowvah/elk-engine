<!-- SPDX-License-Identifier: EPL-2.0 -->

# staging-detectors: observations (issue #206, 2026-12-12)

The planning observations are in `staging-detectors-planning.md`; these are new.

## Observation: a test file imported as a helper runs its cases in every importer

- **Context**: The title diff after editing `LabelDummyInserterReplay.test.ts`.
- **Finding**: `LabelDummyInserter.test.ts` and `LabelDummyRemover.test.ts` import it, so its two cases are collected three
  times, once per file. One retitle shows as three removed and three added titles. `LabelDummySwitcher.test.ts` imports it
  too since the review, so it is four now.
- **Impact**: Expect the multiple in a title diff or a test count.
- **Confidence**: High

## Observation: `withListOptions` hides a row from the loops loader's tag

- **Context**: Moving the 78 replays out of `SelfLoopRouter.test.ts`.
- **Finding**: `replayLoopsRow` applies the list options itself, and it recognises a row of the loops ref by object identity
  (`LOOPS_RECORDED`, a `WeakSet`) to choose the label-manager twin. `withListOptions(row)` always
  returns a copy, which is not in the set. Three files passed one (`WrappingRows`, `SelfLoopRouter`,
  `SelfLoopPostProcessor`); since the mission's review they pass the loaded row.
- **Impact**: A new test passes the loaded row itself to `replayLoopsRow`.
- **Confidence**: High. Every row of the three files passes on both paths.

## Observation: proving that a test moved, not vanished

- **Context**: Decision D3, removing a copy of 78 replays.
- **Finding**: Vitest's JSON reporter gives file, describe path, title and status per case. A multiset difference of two runs,
  then a set comparison of the row ids inside the titles, proves the move in one step.
- **Impact**: Use it before deleting any duplicate replay; a count alone does not show which rows moved. The script is in
  `plans/staging-detectors/assertions.md`.
- **Confidence**: High

## Observation: 14 test files still say that an enum arm is not wired

- **Context**: The review of this mission. The T6 grep (`staged|unported|…`) does not match this wording.
- **Finding**: `grep -rnE "arm is T[0-9]+'s|T[0-9]+ wires the|until then" src/alg/layered` finds "T8 wires the enum arm(s)" in
  `LayerSweepCrossingMinimizer`, `GreedySwitchHeuristic`, `InteractiveNodePlacer`,
  `LinearSegmentsNodePlacer`, `SimpleNodePlacer` and `NetworkSimplexPlacer`,
  and "the EdgeRouterFactory arm is T10's" in `OrthogonalEdgeRouter`, `PolylineEdgeRouter`, `SplineEdgeRouter`,
  `ConstraintsPostprocessor`, `EndLabelSorter`, `HypernodesProcessor`, `FinalSplineBendpointsCalculator` and
  `HierarchicalPortOrthogonalEdgeRouter` (all `.test.ts`). `EndLabelSorter.ts:22`, a library comment, speaks of 7f2 as ahead.
- **Impact**: Every arm is wired and the injection there is deliberate, so only the comments are wrong. #221 item 4 names two of
  the 14 files; whoever takes it should fix all of them and the library comment.
- **Confidence**: High
