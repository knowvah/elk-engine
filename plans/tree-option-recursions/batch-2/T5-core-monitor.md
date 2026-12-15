<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: `BasicProgressMonitor.internalWorked` (conditional)

**Agent:** `claude` (opus). **Budget:** 45 min from spawn (stop 7). **Runs only if** T1 journals `T5: go` (D8).
Otherwise mark it `[x] skipped` with the journal row.

## Context

`internalWorked` (`BasicProgressMonitor.java:253-260`) adds `work` to `completedWork`, reports `doWorked`, and passes
`work / totalWork * parent.currentChildWork` to the parent through a tail call at `:258`. `NodeOrderer` builds a monitor
chain as deep as the tree. When its deepest `done()` runs, the call recurses through every ancestor. Planning
(`monitor.mts`, base, default stack): a 5,000-deep chain completes, and 10,000 overflows. Core is imported by every
algorithm, so the change must be invisible to every landed test.

## Task

1. Write `src/core/util/BasicProgressMonitor.explicit-stack.test.ts` first:
   - A verbatim recursive twin of `internalWorked`, in a test subclass or through test-only access.
   - Equality on at least 60 seeded monitor trees: random depth, branching and work values (including 0, negative and
     non-integer), `maxLevels` of -1, 0, 1 and 3, `worked` and `done` in random orders, and closed monitors. Compare the
     sequence of `doWorked(completed, total, top)` calls across all monitors, and every `completedWork` as Float32 bits.
   - A 15,000-deep chain whose deepest `done()` completes (red before the change).
   - A `MAX_STACK_DEPTH + 2` chain that throws `RangeError(STACK_OVERFLOW_MESSAGE)`. A `subTask` chain cannot be cyclic,
     so say that this is the D7 convention, not an endless input.
2. Convert `internalWorked` into a loop. Each step, in Java order: the `totalWork > 0 && completedWork < totalWork`
   test, `completedWork = Float32.add(...)`, then `this.doWorked(...)` on that monitor, then the parent test
   (`parent !== null && parent.currentChildWork > 0 && maxLevels !== 0`). The next work is
   `Float32.mul(Float32.div(work, totalWork), parent.currentChildWork)` using the *child's* `totalWork`. Call
   `checkStackDepth(iterations)` on each step. The method stays private and keeps its name and `@see`. Its JSDoc names
   `BasicProgressMonitor.java:258` and "AC6 (#166)".
3. Run `npx vitest run packages/elk-engine/src/core/util` and then the monitor users: every test file that subclasses
   `BasicProgressMonitor`, found by searching for `extends BasicProgressMonitor` under `packages/elk-engine/src`, `test`
   and `tools`, including `test/helpers/layered-compound-replay-sites.ts` users and the rectpacking and radial replays.
   All must pass unchanged.
4. Re-probe M-FAN, M-DESC and M-CONS with T4's conversions in the tree, if they are present; otherwise report and let
   the orchestrator re-probe.

## Read-set

- `src/core/util/BasicProgressMonitor.ts` and `BasicProgressMonitor.test.ts`, with the Java
  `plugins/org.eclipse.elk.core/src/org/eclipse/elk/core/util/BasicProgressMonitor.java:230-300`.
- `src/java/lang/StackDepth.ts` and `src/java/lang/Float32.ts`.
- `src/alg/mrtree/intermediate/LevelProcessor.explicit-stack.test.ts` (tail-call loop pattern).

## Write-set

`packages/elk-engine/src/core/util/BasicProgressMonitor.ts` and the new
`packages/elk-engine/src/core/util/BasicProgressMonitor.explicit-stack.test.ts`.

## Interface

No signature changes. The observable contract is the `doWorked` sequence and the `completedWork` values. T4's
monitor-sequence twin tests depend on them staying identical.

## Acceptance criteria

- Given 60 or more seeded monitor trees, when the twin and the loop run the same `worked`/`done` script, then the
  `doWorked` sequences and the `completedWork` bits are identical.
- Given a 15,000-deep `subTask` chain, when its deepest monitor calls `done()`, then it completes; before the change it
  threw `RangeError`.
- Given the full set of monitor-subclass tests and the replays that record work, when run, then all pass unchanged.

**Observability:** N/A. **Rollback:** Reversible.
