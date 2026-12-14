<!-- SPDX-License-Identifier: EPL-2.0 -->

# layered-null-unboxing: execution observations (issue #205, 2026-12-12)

Beyond `layered-null-unboxing-planning.md`. The evidence is in `plans/layered-null-unboxing/decision-journal.md`.

## Observation: a moved arm line can pass the arm table's check by coincidence

- **Context**: two added import lines in `ModelOrderBarycenterHeuristic.ts` moved five lines of `tools/arm-search/arms.json`.
- **Finding**: `arm-search-arms.fitness.test.ts` failed for one of the five. At the other four an unrelated `if` of the same form had
  moved onto the old line.
- **Impact**: after a failure, check every entry of that file against the text of its old line, not only the one the test names.
- **Confidence**: High

## Observation: a test on the message alone does not show which of two equal reads threw

- **Context**: B38 and B39 of `InteractiveLayeredGraphVisitor`.
- **Finding**: the message tests were green before the fix, because a later line unboxes the same null with the same text. State after the
  throw (`inLayerPredOf` still set, no position choice on the other node) and the stack frame tell the places apart.
- **Impact**: for an unboxing with a second read further on, pin state or a frame, and see the test fail first.
- **Confidence**: High

## Observation: `port.borderOffset: null` fails in `alg.common`, not in `alg.layered`

- **Context**: the audit of the other bundles.
- **Finding**: `LayeredOptions.PORT_BORDER_OFFSET` has the default 0.0 and `CoreOptions.PORT_BORDER_OFFSET` has none. The same key with a
  null value is therefore safe in `LGraphUtil` and throws in `NodeLabelAndSizeUtilities.java:69`.
- **Impact**: to decide whether a read can be null, look up the default of the constant the read names, not of the option id.
- **Confidence**: High (oracle runs)

## Observation: whether a median sweep throws depends on `randomSeed`

- **Context**: shrinking the repro of knowvah/elk#41.
- **Finding**: the first sweep direction is a `random.nextBoolean()`, and only one direction starts at the external port dummies. A graph
  that lays out with seed 1 can throw with seed 3.
- **Impact**: try several seeds before calling a hierarchical crossing-minimization state unreachable.
- **Confidence**: High

## Observation: the text format rejects `topdown.sizeApproximator`

- **Context**: probing `TopdownSizeApproximator` from `.elkt`.
- **Finding**: the parser answers "IDataType class expected for layout option org.eclipse.elk.topdown.sizeApproximator", on both sides.
- **Impact**: the approximators need the API; `plans/layered-null-unboxing/probes/Bundles.java` sets the option after parsing.
- **Confidence**: High

## Observation: `npm run complexity` is not part of the per-task checks of a brief unless it says so

- **Context**: the first gate run of T8.
- **Finding**: two methods passed typecheck, tests and architecture tests in T2 and were over the 30-line limit (31 and 33). An
  `unboxX(…, SOURCE)` call that Prettier breaks adds three lines.
- **Impact**: run `npm run complexity` after each task that wraps reads.
- **Confidence**: High
