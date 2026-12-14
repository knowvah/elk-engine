<!-- SPDX-License-Identifier: EPL-2.0 -->

# unzip-in-layer-edges (issue #148)

Evidence: `plans/unzip-in-layer-edges/diagnosis.md` and `components-nan.md`. Reports: knowvah/elk#55 (in-layer edges), #56 (north/south ports), #57
(sub-layers of dummies only), #58 (`NaN` of components compaction). Supersedes parts of [layered-loops-evidence.md](layered-loops-evidence.md) and
[layered-null-unboxing-planning.md](layered-null-unboxing-planning.md).

## Observation: a layer can hold edges between its own nodes

- **Context**: Why layer unzipping throws with splines.
- **Finding**: `InvertedPortProcessor` (before phase 3) and `MULTI_EDGE` wrapping (`BreakingPointProcessor`, before phase 4) leave edges whose two
  ends are in one layer. A north/south port dummy is tied to its node by the property `ORIGIN` only, not by an edge. A processor that moves
  nodes between layers after phase 3 must handle both.
- **Impact**: Anything that edits layers between phase 3 and phase 5 needs a test with a WEST output, an EAST input and a NORTH port.
  Upstream's `AlternatingLayerUnzipperTest`
  (`test/org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/intermediate/AlternatingLayerUnzipperTest.java`) has none.
- **Confidence**: High

## Observation: adding an unrelated node can hide the unzipping defect

- **Context**: Shrinking the repro.
- **Finding**: With 0, 1, 2 and 3 other nodes above the node with the WEST output the result alternates: throws, lays out, throws, lays out.
- **Impact**: "It works with three nodes" does not rule the defect out. Vary the position in the layer, not only the size.
- **Confidence**: High

## Observation: a wrong layout without an exception

- **Context**: Looking for the reach beyond the exception.
- **Finding**: Counting edge segments that run through a node without children, with and without the option, found two defects that no
  exception shows (an edge through its own node; a polyline over a node). 355 corpus models with `ORTHOGONAL` gain such crossings.
- **Impact**: A cheap oracle-only check for a processor: compare the crossings of the same model with the option on and off. It does not work for
  `SPLINES`, whose route holds control points.
- **Confidence**: High

## Observation: HotSpot drops the stack of repeated exceptions

- **Context**: Grouping 1,448 results by stack frame in one JVM.
- **Finding**: After some repetitions a `NullPointerException` has an empty stack trace. 370 of the results had no frame.
- **Impact**: Start a batch that groups exceptions with `-XX:-OmitStackTraceInFastThrow`.
- **Confidence**: High

## Observation: result files that differ only in case

- **Context**: Batch outputs `P.none` and `P.NONE`.
- **Finding**: The default macOS file system ignores case, so the second run replaced the first. The numbers looked plausible (no
  exception at all).
- **Impact**: Do not name outputs by values that differ only in case.
- **Confidence**: High

## Observation: a fix that makes `NaN` finite can have another cause

- **Context**: Item 2 of #148 was taken for eclipse-elk/elk#1249, because all classes of its fix removed the `NaN`.
- **Finding**: Run one change at a time, on both graphs. The comparator of that fix repairs #1249's graph and not this one; a change at the
  origin of this one does not repair #1249's. On random graphs the two act together, so a count over many graphs alone misleads.
- **Impact**: Cite an upstream issue as the cause only after such a cross table.
- **Confidence**: High

## Observation: a random set in one direction hides half of a symmetric defect

- **Context**: Review of the mission. `OneDimensionalComponentsCompaction` treats WEST and NORTH edges with the same code.
- **Finding**: 3,000 random graphs with the default direction never showed the NORTH case; the same graphs with `direction: DOWN` did, and showed that
  the fix that was tried is not complete there. Changing one of the two `case` arms at a time told them apart.
- **Impact**: Run a random set for a compaction or routing defect in two directions, and test each arm of a symmetric change alone.
- **Confidence**: High

## Observation: components compaction is not deterministic on the oracle

- **Context**: Repeating a count over the random graphs.
- **Finding**: Five runs of the plain oracle gave 123 to 125 graphs with `NaN`. A single graph can change between runs.
- **Impact**: Run a graph several times before its oracle values go into a test, and give such counts as a range.
- **Confidence**: High
