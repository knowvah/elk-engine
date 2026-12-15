<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning observations: tree-option-recursions (issue #166, 2026-12-14)

## Observation: a progress-monitor chain is a hidden recursion

- **Context**: sizing the mrtree `weighting` configurations of #166.
- **Finding**: `NodeOrderer.orderLevelFanDescendants` and `orderLevelConstraint` pass
  `progressMonitor.subTask(1 / size)` to each level, so the monitor chain is as deep as the tree. The deepest `done()`
  then runs `BasicProgressMonitor.internalWorked` up the whole chain as a tail-call recursion
  (`BasicProgressMonitor.java:258`). On V8's default stack a bare chain of 5,000 completes and 10,000 overflows.
  Converting the algorithm's own recursion therefore moves the overflow into core.
- **Impact**: a depth mission on an algorithm that nests `subTask` per recursion level must probe the monitor chain too.
  Core is in the write-set of such a mission, or the mission stops at stop 8.
- **Confidence**: High (measured with `monitor.mts`; the mechanism is read from source)

## Observation: the #67 harness predates the monorepo layout

- **Context**: reusing `plans/tree-recursion-depth/decision-journal.md` § Scratch harness.
- **Finding**: its scripts import `tools/corpus/ts-layout-pipeline.ts` relative to the repository root. Since AD-18 the
  path is `packages/elk-engine/tools/corpus/ts-layout-pipeline.ts`, and the oracle runner is
  `packages/elk-engine/tools/oracle/run.sh`.
- **Impact**: copy the harness with the package prefix, or every probe fails to load.
- **Confidence**: High
