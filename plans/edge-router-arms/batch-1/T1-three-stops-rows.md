<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: three `stops` rows

## Context

[D2](../decisions.md#d2) to [D4](../decisions.md#d4) fix the rows and the count; [mechanism](../decisions.md#mechanism) says why the shapes work. The
expected values come from the oracle through the recorder.

## Task

1. Count first: `REF_GRAPHS['mrtree-extra2.json']` 54 -> 108 in `test/helpers/mrtree-replay-dump.test.ts`; see it fail.
2. `MrTreeVectors.java`, `extra2Plan`, after the `compact66` row:

   ```java
   int[][] sideEdges = {{0, 1}, {1, 2}, {2, 3}, {0, 4}, {0, 3}, {3, 1}};
   Shape minX = shape("minX5", sized(86, 20, 30, 20, 20, 20, 30, 20, 42, 20), sideEdges);
   p.add("side163", STOPS, minX, o("direction", "DOWN", "edgeRoutingMode", AVOID));
   Shape minY = shape("minY5", sized(20, 86, 20, 30, 20, 20, 20, 30, 20, 42), sideEdges);
   p.add("side163", STOPS, minY, o("direction", "LEFT", "edgeRoutingMode", AVOID));
   Shape leftEnd = shape("leftEnd5", sized(20, 40, 40, 70, 10, 30, 10, 20, 80, 30), new int[][] {{0, 1}, {1, 2}, {2, 3}, {0, 4}});
   p.add("end163", STOPS, leftEnd, o("direction", "LEFT", "compaction", true, "edgeRoutingMode", AVOID));
   ```

   The method's Javadoc cites issue #66 only; add #163.
3. Header of `MrTreeVectors.java`: take `EdgeRouter.java:267-268 and 277-278` and its parenthesis out of the "Not reached by any row" list, and say in the
   `mrtree-extra2.json` paragraph what the two new families record (shape names, arms, the rounding in one sentence, the back edge that shows the count).
   That paragraph says that the shapes "were found by a TS screen"; the side shapes were derived by hand.
4. Record cold twice into scratch: `ELK_VECTORS_CACHE=off nice -n 10 bash packages/elk-engine/tools/vectors/mrtree-vectors.sh <scratch>`
   (`uptime` first). Compare with [measured at planning](../decisions.md#measured-at-planning), then copy `mrtree-extra2.json` over the ref.
5. Repeat the five mutants of that table by hand on `EdgeRouterSpecialEdges.ts` and `EdgeRouterEndPoints.ts`, and restore the files each time.

## Write-set

`tools/vectors/MrTreeVectors.java`; `test/golden/refs/java/mrtree-extra2.json`; `test/helpers/mrtree-replay-dump.test.ts`; the journal.

## Read-set

`MrTreeVectors.java`: header paragraphs "Not reached by any row" and "mrtree-extra2.json", `sized`, `extra2Plan`;
`EdgeRouterSpecialEdges.ts` (`incrementSideCounters`); `EdgeRouterEndPoints.ts` (`setEndPointLeft`).

## Acceptance criteria

- Given the new ref, when it is compared with the base, then only `rowCounts` and three appended rows differ (the old last row gains its comma).
- Given the three rows, when `MrTreeVectors.test.ts` replays them, then every stop equals the oracle.
- Given each of the five mutants, when the rows of `mrtree-extra2.json` are replayed, then the replay fails in the rows that the table names.
- Given `git diff -- packages/elk-engine/src`, then it is empty.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/mrtree packages/elk-engine/test/helpers packages/elk-engine/test/architecture packages/elk-engine/test/vectors`
  is green.
- Commit: `test(mrtree): record three stops rows for the open router arms`.
- Journal: size and hash against the prediction, the regeneration of the ref (no patch id changes: 0001-0004), the count as `ruling R1`, the mutants.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
