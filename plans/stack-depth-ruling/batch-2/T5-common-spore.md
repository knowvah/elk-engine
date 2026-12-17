<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: network simplex, spore compaction and growth (rows 19-22)

**Agent:** `claude` (sonnet, effort high). **Budget:** 60 min.

## Context

`NetworkSimplex.tightTreeDFS` and `postorderTraversal` became loops in mission AC6 (`docs/architecture/alg-common.md`
§ 5). `DepthFirstCompaction.compactTree` and `GrowTreePhase.growAt` are the PK6 loops of mission 8c, which #76 left
without the check so that #167's Q3 would decide them (#167 comment of 2026-11-24, 20:45). The same files already
call the check at #76's sites: follow their placement.

## Task

Run [the loop](overview.md#the-loop-every-track-per-row) on rows 19-22 of [sites.md](../sites.md):

19. `src/alg/common/networksimplex/NetworkSimplexTree.ts` (`tightTreeDFS`)
20. the same file (`postorderTraversal`)
21. `src/alg/common/spore/DepthFirstCompaction.ts` (`compactTree`)
22. `src/alg/spore/p3execution/GrowTreePhase.ts` (`growAt`)

Inputs for the D4 cases: an `NGraph` path of `MAX_STACK_DEPTH + 2` nodes for rows 19 and 20 (`NetworkSimplexTree.test.ts`
already runs a 50,000-node path; read its builder). For rows 21 and 22, a spore `Tree` path of the same depth, built as
the #76 `*.explicit-stack.test.ts` files of the same classes build theirs.

## Write-set

The three files above; a new `<Name>.stack-depth.test.ts` per file (`NetworkSimplexTree.stack-depth.test.ts`,
`DepthFirstCompaction.stack-depth.test.ts`, `GrowTreePhase.stack-depth.test.ts`); optional
`test/helpers/stack-depth-t5.ts`.

## Read-set

- [decisions.md](../decisions.md) D1-D4; [stop-conditions.md](../stop-conditions.md); rows 19-22 of sites.md and
  their T1 journal rows.
- `NetworkSimplexTree.test.ts`, `DepthFirstCompaction.explicit-stack.test.ts`, `GrowTreePhase.explicit-stack.test.ts`,
  read only.
- `docs/architecture/alg-packing.md` § 3.4.

## Interface contracts

As [T2](T2-layered-cycles-layerers.md#interface-contracts).

## Acceptance criteria

- Given a path or tree path of `MAX_STACK_DEPTH + 2`, when each method runs, then it throws
  `new RangeError(STACK_OVERFLOW_MESSAGE)`. Before the call was added, the same case failed.
- Given `NetworkSimplexTree.test.ts`'s 50,000-node path, when it runs after the change, then it passes unchanged.
- Given `npx vitest run packages/elk-engine/src/alg/common packages/elk-engine/src/alg/spore packages/elk-engine/src/alg/layered`,
  when the track ends, then it is green (layered runs network simplex too).

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the track's commit).
