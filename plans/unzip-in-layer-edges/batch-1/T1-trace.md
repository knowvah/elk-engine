<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: trace item 1 on the oracle

## Context

`SplineEdgeRouter.getSplinePath` (`SplineEdgeRouter.java:956`) finds no segment for an edge of the chain. The draft in
`plans/layered-loops-evidence/upstream-drafts.md` § 1 read the cause from the code. The maintainer wants it traced. The hypothesis to test is in
[decisions.md](../decisions.md#measured-at-planning).

## Task

1. Set up the scratch harness in `$TMPDIR`: the oracle classpath and shadow copies of `AlternatingLayerUnzipper`, `InvertedPortProcessor` and
   `SplineEdgeRouter` with trace lines behind an environment variable ([D4](../decisions.md#d4)). With the variable unset the output must equal
   the oracle's.
2. For R1 and for the graph of #148, dump the layers and every edge (source and target node, port side, layer index): after
   `InvertedPortProcessor`, before and after each `shiftNode` call, and before the router.
3. Name the first step after which an edge joins nodes that are neither in one layer nor in adjacent ones, or runs backwards. That step is the
   origin; `getSplinePath` is only where it shows.
4. Follow the dropped edges through `clearThenFillMappings` (`:398-402`, `:445-449`), `startEdges` and `getSplinePath`.
5. Rule out other causes with one change each: unzipper off; `layerSplit` 1 and 3; no in-layer edge (the same port on the other side); an
   in-layer edge in a layer that is not split; `resetOnLongEdges` false.
6. Shrink R1: remove each node, port, edge and option in turn and record the result. Do the same for an EAST input port.

## Write-set

`plans/unzip-in-layer-edges/diagnosis.md` (sections: Mechanism, Origin, Causal chain, Trace, Ruled out, Repro), the journal.

## Read-set

`AlternatingLayerUnzipper.java` (`process`, `shiftNode`); `InvertedPortProcessor.java`; `SplineEdgeRouter.java:217-310,351-456,935-975`;
`SplineEdgeRouter.sites.test.ts:285-407`; `decisions.md`.

## Interface output

`diagnosis.md` with `{ mechanism, origin file:line, minimal .elkt, trace lines }`. Consumed by T2 and T4.

## Acceptance criteria

- Given R1, when the trace runs, then `diagnosis.md` shows the layers after each `shiftNode` call and names the first wrong edge.
- Given the minimal repro, when any element or option is removed, then it lays out, and the record says so per element.
- Given the trace variable is unset, then the shadow classes give the oracle's result on every graph used.
- Given a statement in "Mechanism", then a trace line or a run supports it; anything else is labelled a hypothesis.

## Quality bar

- One commit: `docs(plans): trace the spline exception of layer unzipping`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose).
