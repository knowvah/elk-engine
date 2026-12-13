<!-- SPDX-License-Identifier: EPL-2.0 -->

# staging-detectors: planning observations (issue #206, 2026-12-12)

Measured at `ab727f15`, and in a scratch clone with the detectors, filters and injections removed.

## Observation: a third filter left rows out, hidden by a count compared with itself

- **Context**: searching `src/alg/layered` for detectors that #197 does not list.
- **Finding**: `GraphTransformer.test.ts` drops the 39 of 606 `models` rows whose prefix names
  `HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER`. Its count case compares `waitingForT6: modelRows.length - replayable.length`
  with the same expression, so it passes for any number. The 39 rows pass when replayed.
- **Impact**: a search for "staged" or "unported" misses it. Search for the form too: a `filter` on the row's `prefix` or
  `steps`, and an `expect` whose two sides hold one expression.
- **Confidence**: High

## Observation: the rows two filters leave out were replayed elsewhere

- **Context**: #197 left open whether another suite covers the 35 compactor and 8 wrapping rows.
- **Finding**: `SelfLoopRouter.test.ts` replays exactly these rows (78 tests with the reversal twin; equal by row id), and
  `LayeredLoopsVectors.test.ts` replays every row of the ref.
- **Impact**: removing the filters adds no evidence, only its natural place. The copy in `SelfLoopRouter` then has no job.
- **Confidence**: High

## Observation: the comparator's dynamic import was not needed against a module cycle

- **Context**: `layered-compound-replay-dump.ts` imports `CrossHierarchyEdgeComparator` dynamically.
- **Finding**: with a static import all 502 files of `src/alg/layered` and `test/helpers` pass.
- **Impact**: only the staging asked for it.
- **Confidence**: High

## Observation: an untracked root Markdown file fails `format:check`

- **Context**: the baseline run while `.plan-mission-progress.md` lay in the root.
- **Finding**: `prettier --check .` reads untracked files. Without it the tree is clean.
- **Impact**: format a progress file, or check the tree without it, before calling the baseline red.
- **Confidence**: High
