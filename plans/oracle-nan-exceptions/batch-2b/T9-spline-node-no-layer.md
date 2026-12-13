<!-- SPDX-License-Identifier: EPL-2.0 -->

# T9: splines and a node without a layer (M9)

## Context

`tests/layered/compaction_oned/splines/moreThanOneStraightSegmentPath` with `MULTI_EDGE` throws an NPE at
`FinalSplineBendpointsCalculator.java:617`: `LNode.getLayer()` is null in `segmentNodeDistanceThreshold`, called from
`segmentAllowsSloppyRouting` (`:603`). **Hypothesis:** the spline segment still refers to a breaking point dummy that
`BreakingPointRemover` has taken out of its layer before the calculator runs.

## Task

1. Trace which node has no layer, its type, and which processor removed it.
2. Compare the processor order of the wrapping and the spline configuration at that point: is the remover's spline arm
   (`BreakingPointRemover`) meant to update the segment, and does it?
3. Say how general it is: other routing modes (`SPLINES` conservative and sloppy), one cut, one straight edge.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M9-spline-breaking-point.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java, `alg.layered`: `intermediate/FinalSplineBendpointsCalculator.java:85-175,595-625`, `intermediate/wrapping/BreakingPointRemover.java`, `intermediate/wrapping/BreakingPointInserter.java:40-70`, `p5edges/splines/SplineEdgeRouter.java` (processor configuration), `p5edges/splines/SplineSegment.java`.

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given the case, when it throws, then the file names the node, its type and the line that removed it from its layer.
- Given sloppy and conservative routing, when the minimal graph runs with each, then the file has both results.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
