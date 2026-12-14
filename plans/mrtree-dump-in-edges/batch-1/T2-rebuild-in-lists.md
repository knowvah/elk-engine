<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: rebuild the in lists from `in`, lift the refusals

## Context

`Untreeifyer` appends the removed edges to the in list of their target, so a multi-parent node's in order is not the edge order of the graph.
`wireEdgeLists` refused those graphs. [D3](../decisions.md#d3) says how it reads `in`; [D4](../decisions.md#d4) which assertions move.

## Task

1. Tests first, and see them fail:
   - the counts of D4, each set to its new value, in the four files;
   - the round trip of every graph over all three refs (D5), with an explicit `{ timeout: 60_000 }` (`.agent-notes/alg-trees.md`: a whole-ref loop needs one);
   - one case per refusal of D3: an unknown `in` ref, an edge that ends elsewhere, an edge that no child entry leads along, a wired edge missing from
     `in`, and the existing `parent` contradiction without the false parenthesis;
   - `buildBeforeGraphs` gives `null` for a transition whose before graph contradicts itself (copy a recorded one and break its `in`).
2. `wireEdgeLists`: fill the in lists from `in` with the checks of D3. Correct the function comment and the rest of the header paragraph that T1 left.
3. Delete `UNRESTORABLE_STEPS`, `UNRESTORABLE_GRAPHS` and `IN_ORDER_MESSAGE` from the test. Any refusal in the recorded rows is now a failure that
   names row and step.
4. `ElkGraphImporter.test.ts`: assert that no row is skipped in "equals the recorded ELK result for every row …". Its other assertions stay.
5. Correct the words that say a state cannot be rebuilt: the titles of the D4 tests, the header of `mrtree-replay-state.ts`, the `refused` comment in
   `mrtree-processor-replay.ts`, and the header of `MrTreeVectors.test.ts` ("the first run of the 27 graphs …").
   `git grep -nE "27 graphs|not dumped|rebuildable|cannot (be )?rebuil" packages/elk-engine/src/alg/mrtree packages/elk-engine/test/helpers/mrtree*` finds them.

## Write-set

`test/helpers/mrtree-replay-{dump,state}.ts` and their tests; `test/helpers/mrtree-processor-replay.ts` (comment);
`src/alg/mrtree/{ComponentsProcessor,ElkGraphImporter,MrTreeVectors}.test.ts`; `src/alg/mrtree/p4route/EdgeRouter.test.ts`; the journal.

## Read-set

`mrtree-replay-dump.ts`, `wireEdgeLists` and `buildTGraph`; `mrtree-replay-dump.test.ts:58-64`, `:218-252`, `:328-380`;
`mrtree-replay-state.test.ts:65-120`; `EdgeRouter.test.ts:20-52`; `ComponentsProcessor.test.ts:82-108`; `ElkGraphImporter.test.ts:132-160`.

## Interface input

`StopNode.in` and `StopGraph.direction` from T1.

## Acceptance criteria

- Given the three refs, when every graph is rebuilt and dumped again, then the text equals the recorded graph and none is refused.
- Given the 88 `EdgeRouter` transitions and the 53 packs of `mrtree.json`, when each is replayed alone, then all equal their recorded stop.
- Given a dump whose `in` contradicts its edges, children or `parent`, when it is rebuilt, then `ReplayRebuildError` names the node.
- Given `git diff` of the existing tests, then only the assertions of D4 changed; everything else is added, or is prose.

## Quality bar

- The `vitest` command of T1 is green.
- Commit: `test(mrtree): rebuild in-edge lists from the dump`.
- Journal: each count with its old value, new value and reason (`ruling R1` and the ruling on #161); the ids of the nine rows whose graphs were refused
  (27 graphs), and that no graph is refused now.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
