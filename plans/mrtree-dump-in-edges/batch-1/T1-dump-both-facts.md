<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: `in` and `direction` in the recorder, the refs and the twin dump

## Context

[D1](../decisions.md#d1) fixes the names, positions and encoding; [D6](../decisions.md#d6) the length of the recorder. The expected values come from the
oracle through the recorder. `NodePlacer.java:103-105` writes `DIRECTION = DOWN` into a graph that reads `UNDEFINED`.

## Task

1. Tests first, and see them fail:
   - `mrtree-replay-dump.test.ts`: the two node literals gain `in` (D4, last row); `dumpTGraph` gives `direction: null` for a graph without the
     option, `'UNDEFINED'` and `'LEFT'` when they are set; `compareGraph` names `….in` for a reordered list and `graph.direction` for a changed
     value; `buildTGraph` sets `DIRECTION` from the dump over a template's value, and leaves the template's when `direction` is `null`.
   - `mrtree-replay-rows.test.ts`: the loader rejects a graph without `direction` and a node without `in`.
2. `MrTreeVectors.java`: `dumpNode` writes `in`, `dumpGraph` writes `direction`. Rewrite the contract in the header: `G`, `NODE`, the sentence that says
   the edge lists are not dumped (now: the out list is not dumped, it follows from `children`), and `P` where it must say that `DIRECTION` is a field
   of `G`. The file must not get longer than 1,761 lines.
3. Record cold into scratch: `ELK_VECTORS_CACHE=off nice -n 10 bash packages/elk-engine/tools/vectors/mrtree-vectors.sh <scratch>` (3 s; `uptime`
   first), twice. Record once without the pin, as [finding 2](../decisions.md#measured-at-planning) says (the script sets the pin, so run `java` directly with
   the classpath that its `build_classpath` prints). Prove: the two runs are `cmp`-equal; the unpinned run differs in 0 row ids; the strip of
   finding 3 is byte-equal to the committed refs. Compare the hashes with the prediction. Then copy the three files over the refs.
4. `mrtree-replay-rows.ts`: `StopNode.in`, `StopGraph.direction`, and the two loader checks.
5. `mrtree-replay-dump.ts`: dump both, compare both exactly, restore `direction` in `buildTGraph` after `applyProps` of the graph. Correct the header
   paragraph "WHAT THE RECORDER DOES NOT DUMP" for `DIRECTION`.
6. `mrtree-replay-state.ts`: delete the hand restore ([D3](../decisions.md#d3)), its imports and its header paragraph. In `EdgeRouter.test.ts` correct the
   comment that cites it ("buildBeforeGraphs restores …").

## Write-set

`tools/vectors/MrTreeVectors.java`; the three refs; `test/helpers/mrtree-replay-{rows,dump,state}.ts`; `test/helpers/mrtree-replay-{rows,dump}.test.ts`;
one comment in `src/alg/mrtree/p4route/EdgeRouter.test.ts`; the journal.

## Read-set

`MrTreeVectors.java:50-92` (contract), `:1205-1325` (refs and dumps); `mrtree-replay-dump.ts:1-21`, `:195-245`, `:405-425`, `:505-548`;
`mrtree-replay-rows.ts:56-84`, `:198-215`; `mrtree-replay-state.ts:1-20`, `:108-155`; `mrtree-replay-dump.test.ts:88-152`, `:395-470`;
`mrtree-replay-rows.test.ts`, `describe('rejections')`.

## Interface output

`StopNode.in: readonly string[]` (edge refs, list order, never `null`); `StopGraph.direction: string | null` (a `Direction` name). T2 reads `in`.

## Acceptance criteria

- Given each new ref, when the two keys are stripped from the stops, then it is byte-equal to the committed file.
- Given any row of the three refs, when `MrTreeVectors.test.ts` replays it, then in-edge order and `DIRECTION` equal the oracle at every stop.
- Given a transition after `NodePlacer`, when `buildBeforeGraphs` rebuilds it, then `DIRECTION` comes from the dump and no code writes `DOWN`.
- Given the old counts (27; 9 and 79; 44, 9 and 11), then they still hold after this task.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/mrtree packages/elk-engine/test/helpers packages/elk-engine/test/architecture packages/elk-engine/test/vectors`
  is green.
- Commit: `test(mrtree): record in-edge order and direction at every stop`.
- Journal: sizes, hashes, whether they equal the prediction, the strip proof, the unpinned run, the regeneration of the three refs ("ruling on #161";
  no patch id changes: 0001-0004 as before).
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
