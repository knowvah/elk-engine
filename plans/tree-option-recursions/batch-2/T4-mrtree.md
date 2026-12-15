<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: mrtree track (M-FAN, M-DESC, M-CONS, M-LEAN)

**Agent:** `claude` (opus). **Budget:** 120 min from spawn (stop 7). **Configurations:** three weightings × path and
caterpillar, plus the lean shape with defaults.

## Context

Planning probes on the base (1,500 on `--stack-size=140`, about 10,000 on the default stack):

- M-FAN path overflowed in `orderLevelFanDescendants` (386 frames);
- M-CONS path overflowed in `orderLevelConstraint` (385 frames);
- the lean shape reached `getLeftMost` at depth D − 1 and overflowed there.

After `orderLevel*` are loops, the weighting configurations are expected to overflow in
`BasicProgressMonitor.internalWorked`, which is T5's site (D8). Report that frame; do not edit core. Real mrtree runs at
10,000 take 36 to 54 minutes, so use scaled probes for discovery and leave the real runs to T6.

## Task

Run the batch-2 loop ([overview](overview.md#the-loop-t2-t3-t4)). For the final step 5, use one real default-stack run
per configuration only if T1's time fit puts it under 20 minutes; otherwise use the scaled probe, and say so. Site
notes:

- `orderLevelFanDescendants` (`NodeOrderer.java:107-163`) and `orderLevelConstraint` (`:198-288`): follow D3's
  `NodeOrderer` bullet.
  - The frame holds the level's monitor, the `inners` iterator position, `pos` (FAN/DESCENDANTS), `size` and
    `sortProperty`.
  - At each inner node, in order: set `POSITION`, then `getChildrenCopy()`, then `subTask(Int32.div(1, size))`, then
    push. The child calls `begin` at its entry.
  - On the child's return, in order: the reverse-position `sortList`, `resetOutgoingEdges`, then `fillGapsWithLeaves`,
    which updates `pos`.
  - `progressMonitor.done()` runs at the end of each activation.
  - The `debug` logging (`progressMonitor.log`) keeps its place.
- `getLeftMost` (`TreeUtil.java:404-447`): both recursive calls are `return getLeftMost(nextLevel, d)` tail calls, so
  the method becomes a loop over `(currentlevel, d)`. Keep the `Iterables.concat` building and the `Iterables.size`
  checks exactly as they are: they are the Java's evaluation. `TreeUtil.ts` has 484 lines, so moving the loop to
  `TreeUtilLeftMost.ts` is a push-forward. The public static signature and the default `depth = -1` stay.
- No endless input exists for `orderLevel*` (the tree comes after `DFSTreeifyer`) or for `getLeftMost` (levels of a
  tree): say so in the tests, and assert the `RangeError` at `MAX_STACK_DEPTH + 2` levels if that runs in under 10 s.
- Twin effects: the final child order of every node (`getChildren` and the outgoing-edge order), every `POSITION`,
  `FAN`/`DESCENDANTS` reads, and the recording monitor's `begin`/`done`/`worked`/`subTask` sequence with its work values
  as float bits. For `getLeftMost`, the returned node identity for every `(level, depth)` pair of the seeded trees,
  including `depth` values of -1, 0, 1, 2 and beyond the tree.
- Lean-shape evidence: the base-port count of `getLeftMost` depth from T1 against the converted run. The converted run
  must not overflow at `D_oracle(M-LEAN)`.

## Read-set

- `src/alg/mrtree/p2order/NodeOrderer.ts`, `src/alg/mrtree/TreeUtil.ts:430-484` and their Java.
- `src/alg/mrtree/p3place/NodePlacer.ts:225-280`, `src/core/util/BasicProgressMonitor.ts:140-260`.
- `src/alg/mrtree/intermediate/LevelProcessor.explicit-stack.test.ts` (tail-call loop) and
  `src/alg/mrtree/p3place/NodePlacer.explicit-stack.test.ts` (value frames).
- `test/helpers/mrtree-tree-fixtures.ts` and `test/helpers/mrtree-replay-*.ts`.
- The landed replays `src/alg/mrtree/MrTreeVectors.test.ts` and the `test/helpers/mrtree-replay-*.test.ts` files
  (read only).

## Write-set

Under `packages/elk-engine/`:

- `src/alg/mrtree/p2order/NodeOrderer.ts` and the new `NodeOrderer.explicit-stack.test.ts`;
- `src/alg/mrtree/TreeUtil.ts`, the optional new `TreeUtilLeftMost.ts`, and the new `TreeUtil.explicit-stack.test.ts`;
- `test/helpers/mrtree-tree-fixtures.ts` (additive builders only).

## Acceptance criteria

- Given each converted site, when its explicit-stack test runs, then port and twin agree on every effect, including the
  monitor call sequence, over at least 60 seeded trees in each weighting, and the 15,000-deep case completes (red before
  the change).
- Given M-LEAN at `D_oracle`, when probed, then it is `ok`.
- Given M-FAN, M-DESC and M-CONS, when probed after the conversions, then each is `ok`, or overflows only in
  `BasicProgressMonitor.internalWorked` (reported for T5).
- Given `npx vitest run packages/elk-engine/src/alg/mrtree packages/elk-engine/test/helpers/mrtree-*.test.ts`, when the
  track ends, then every landed test passes unchanged.

**Observability:** N/A. **Rollback:** Reversible.
