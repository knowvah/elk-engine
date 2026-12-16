<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: layered cycle breakers and layerers (rows 1-7)

**Agent:** `claude` (sonnet, effort high). **Budget:** 75 min.

## Context

Mission B8 of layered converted these seven DFS recursions to explicit-stack loops before #67 introduced
`checkStackDepth`, so they complete on any depth. Under D1 each now calls the check. `docs/architecture/alg-layered.md`
§ 8.3 lists them.

## Task

Run [the loop](overview.md#the-loop-every-track-per-row) on rows 1-7 of [sites.md](../sites.md), all under
`packages/elk-engine/src/alg/layered/`:

1. `p1cycles/DepthFirstCycleBreaker.ts` (`dfs`)
2. `p1cycles/DFSNodeOrderCycleBreaker.ts` (`dfs`)
3. `p1cycles/InteractiveCycleBreaker.ts` (`findCycles`)
4. `p2layers/CoffmanGrahamLayerer.ts` (`dfs`)
5. `p2layers/LongestPathLayerer.ts` (`visit`)
6. `p2layers/LongestPathSourceLayerer.ts` (`visit`)
7. `p2layers/NetworkSimplexLayerer.ts` (`connectedComponentsDFS`)

Input for the D4 case: an `LGraph` path of `MAX_STACK_DEPTH + 2` nodes joined by edges `n(i) → n(i+1)`, entered
through the method the landed twin test in `<Name>.test.ts` drives. Each landed test file builds its graphs; reuse that
pattern (read it, do not import from a test file) or `test/helpers/TestGraphCreator.ts`.

## Write-set

The seven files above; a new `<Name>.stack-depth.test.ts` beside each; optional `test/helpers/stack-depth-t2.ts`.

## Read-set

- [decisions.md](../decisions.md) D1-D4, D9; [stop-conditions.md](../stop-conditions.md); rows 1-7 of sites.md and
  their T1 journal rows.
- Each site's landed `<Name>.test.ts` (twin and builder), read only.
- `src/java/lang/StackDepth.ts`; `src/alg/force/ComponentsProcessor.ts` (`openDfs`) and its explicit-stack test.

## Interface contracts

Input from T1: per row, the Java method line, its self-call line, the frame-push lines and the probe result. Output to
T6 and T7: per row, the count expression, test file and title, case time and outcome.

## Acceptance criteria

- Given a path of `MAX_STACK_DEPTH + 2` nodes, when each method runs, then it throws
  `new RangeError(STACK_OVERFLOW_MESSAGE)`. Before the call was added, the same case failed.
- Given the landed tests of `alg/layered/p1cycles` and `alg/layered/p2layers`, when they run after the change, then
  all pass unchanged.
- Given `npx vitest run packages/elk-engine/src/alg/layered`, when the track ends, then it is green.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the track's commit).
