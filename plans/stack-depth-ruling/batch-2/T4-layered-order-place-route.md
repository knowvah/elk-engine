<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: barycenter, BK, linear segments, network-simplex placer paths, hyperedge segments (rows 15-18a)

**Agent:** `claude` (sonnet, effort high). **Budget:** 75 min.

## Context

Two rows are N6 tail-call loops with no stack: they count iterations, as `TreeUtil.getLeftMost` does (D3). Two files
are at the 500-line limit (D9).

## Task

Run [the loop](overview.md#the-loop-every-track-per-row) on rows 15-18a of [sites.md](../sites.md), all under
`packages/elk-engine/src/alg/layered/`:

15. `p3order/BarycenterHeuristic.ts` (`calculateBarycenter`; 500 lines, D9 applies at once)
16. `p4nodes/bk/BKCompactor.ts` (`placeBlock`; 494 lines)
17. `p4nodes/LinearSegmentsNodePlacerCreation.ts` (the N6 loop of `LinearSegmentsNodePlacer.java:466`; count the
    iterations, each one a Java activation)
18. `p5edges/orthogonal/HyperEdgeSegment.ts` (`addPortPositions`)
18a. `p4nodes/NetworkSimplexPlacerPaths.ts` (`follow`, the N6 loop of `NetworkSimplexPlacer.java:1248`)

Inputs for the D4 cases: a barycenter dependency chain (row 15), a chain of blocks each the neighbour of the next
(row 16), a long edge of `MAX_STACK_DEPTH + 2` dummies (rows 17 and 18a; read each landed test's long-edge builder), and
a chain of connected ports (row 18). Stop 10 applies.

For D9: a moved helper keeps its Java method name and `@see`, and goes in a sibling file named for the class and the
helper (`BarycenterHeuristicBarycenter.ts`, for example). Check that `npm run complexity` shows no file over 500 lines
and no new function over the limits.

## Write-set

The five files above; D9 sibling files beside rows 15 and 16; a new `<Name>.stack-depth.test.ts` per site; optional
`test/helpers/stack-depth-t4.ts`.

## Read-set

- [decisions.md](../decisions.md) D1-D4, D9; [stop-conditions.md](../stop-conditions.md); rows 15-18a of sites.md and
  their T1 journal rows.
- The landed tests (`BarycenterHeuristic.test.ts`, `bk/BKCompactor.test.ts`, `LinearSegmentsNodePlacer.test.ts`,
  `NetworkSimplexPlacer.test.ts`, `HyperEdgeSegment.test.ts`), read only.
- `src/alg/mrtree/TreeUtil.ts` (`getLeftMost`, the tail-call count); `tools/complexity/evaluate.ts` (`LIMITS`).

## Interface contracts

As [T2](T2-layered-cycles-layerers.md#interface-contracts).

## Acceptance criteria

- Given each row's deep input, when the method runs, then it throws `new RangeError(STACK_OVERFLOW_MESSAGE)`. Before
  the call was added, the same case failed.
- Given rows 17 and 18a, when the count is read, then it counts loop iterations, and a comment at the call says which
  Java activation each one stands for.
- Given `npm run complexity`, when the track ends, then no file in the write-set exceeds 500 lines.
- Given `npx vitest run packages/elk-engine/src/alg/layered`, when the track ends, then it is green with every landed
  test unchanged.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the track's commit).
