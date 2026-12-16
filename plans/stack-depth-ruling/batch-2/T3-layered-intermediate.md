<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: layered intermediate processors, Tarjan, components, interactive visitor (rows 8-14)

**Agent:** `claude` (sonnet, effort high). **Budget:** 75 min.

## Context

These loops predate #67. Several hold more than one entry per activation (lazy iterators, a promotion cascade with
two pushes per step), so the count may not be `stack.length` (D3). State it per site.

## Task

Run [the loop](overview.md#the-loop-every-track-per-row) on rows 8-14 of [sites.md](../sites.md), all under
`packages/elk-engine/src/alg/layered/`:

8. `intermediate/NodePromotionHeuristic.ts` (the promotion cascade; facade `NodePromotion.ts`)
9. `intermediate/HighDegreeNodeLayeringProcessor.ts` (`isTreeRoot`)
10. the same file (`moveTree`)
11. `graph/Tarjan.ts` (`stronglyConnected`)
12. `components/ComponentsProcessor.ts` (`dfs`)
13. `intermediate/HyperedgeDummyMerger.ts` (`dfs`)
14. `InteractiveLayeredGraphVisitorLayers.ts` (`shiftOtherNodes`; facade `InteractiveLayeredGraphVisitor.ts`)

Inputs for the D4 cases: the smallest structure that drives each loop to `MAX_STACK_DEPTH + 2` activations: a path for
Tarjan and the components DFS, a promotion chain for row 8, a tree path for rows 9-10, a chain of ports of one
hyperedge for row 13, and a chain of overlapping nodes for row 14. Read the landed twin test of each for the shape it
already uses. If an input of that size cannot be built within stop 10's bounds, follow stop 10.

## Write-set

The six files above; a new `<Name>.stack-depth.test.ts` beside each (one file for rows 9 and 10); optional
`test/helpers/stack-depth-t3.ts`.

## Read-set

- [decisions.md](../decisions.md) D1-D4, D9; [stop-conditions.md](../stop-conditions.md); rows 8-14 of sites.md and
  their T1 journal rows.
- Each site's landed test (`NodePromotion.test.ts`, `HighDegreeNodeLayeringProcessor.test.ts`, `Tarjan.test.ts`,
  `components/ComponentsProcessor.test.ts`, `HyperedgeDummyMerger.test.ts`, `InteractiveLayeredGraphVisitor.test.ts`),
  read only.
- `src/java/lang/StackDepth.ts`; `src/alg/force/ComponentsProcessor.ts` (`openDfs`, an iterator stack).

## Interface contracts

As [T2](T2-layered-cycles-layerers.md#interface-contracts).

## Acceptance criteria

- Given each row's deep input, when the method runs, then it throws `new RangeError(STACK_OVERFLOW_MESSAGE)`. Before
  the call was added, the same case failed.
- Given a site whose stack holds more than one entry per activation, when its count is read, then a comment at the
  call states what it counts, and the test's depth is the activations the Java holds.
- Given `npx vitest run packages/elk-engine/src/alg/layered`, when the track ends, then it is green with every landed
  test unchanged.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the track's commit).
