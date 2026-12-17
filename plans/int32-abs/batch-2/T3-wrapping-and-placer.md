<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: `BreakingPointInserter` and the network-simplex placer (rows 5-6 of #192)

## Context

- Row 6: `BreakingPointInserter.ts:28-35` `absDiff(a, b) = Math.abs(Int32.sub(a, b))`, used by `findBestCut`
  (`:293-310`) for `rDist`/`lDist`. Java `BreakingPointInserter.java:280-281` at `8bca22f4` uses `Math.abs(int)`.
  Manual cuts reach `improveCuts` unfiltered (`ICutIndexCalculator.ManualCutIndexCalculator.getCutIndexes`), and
  improve-cuts is on by default. [D5](../decisions.md#d5) derives the JVM result and the port's `TypeError`.
- Row 5: `NetworkSimplexPlacerStraightEdges.ts:265-268` `length(edge)`; Java `NetworkSimplexPlacer.java:1222`. No value
  changes ([D3](../decisions.md#d3)).
- Evidence seam: stop sites in `tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsSites.java` (helper `stopSite`
  `:27-35`, `cuts(int...)` `:103-105`, the model `improveCutsTie` at `:407-410`), replayed one `it` per row by
  `src/alg/layered/LayeredLoopsSites.test.ts`.

## Task

1. **Vectors.** Add one `stopSite("BreakingPointInserter/absMinValueCut", …)` right after `improveCutsTie`, with a
   comment in that file's style naming `BreakingPointInserter.java:280` and #192, per D5 (`MULTI_EDGE`, `MANUAL`, the
   smallest chain that has a layer index 1, stop `BREAKING_POINT_INSERTER`, `cuts(Integer.MIN_VALUE + 1)`).
2. **Record.** `uptime` (≤ 12), then from the package
   `nice -n 10 tools/vectors/layered-loops-vectors.sh test/golden/refs/java`. Check: stderr `oracle throws:` count is
   the base's (51 at the last regen; compare with a run of the base recorder output in the journal if unsure), `rows`
   shows `sites=80`; `git diff -- test/golden/refs/java/layered-loops.json` is the header line (`"sites": 79` → `80`)
   plus one added row placed where the recorder emits it, nothing removed or changed. In the row's dump, the
   breaking-point dummies sit after layer index 1 (D5's `newIndex = 1`). Journal the command, exit, bytes, the row's
   size, and that fact (R1: `rowCounts.sites` 79 → 80).
3. **Red.** `npx vitest run src/alg/layered/LayeredLoopsSites.test.ts -t 'sites/BreakingPointInserter/absMinValueCut$'`
   against the unconverted port. Planning expects a `TypeError` from `findBestCut` (`bestCut` null). Journal the
   message. A pass here is stop 4.
4. **Green.** `absDiff` returns `Int32.abs(Int32.sub(a, b))`; rewrite its comment per D6 (no "open audit"). `length`
   returns `Int32.sub(Int32.abs(Int32.sub(…)), edge.delta)`; drop the congruence comment at `:265`. Rerun step 3's
   command, then `npx vitest run src/alg/layered/LayeredLoops src/alg/layered/intermediate/wrapping src/alg/layered/p4nodes`.
5. Commit (temporary): `fix(layered): use int32.abs in the cut distance and the edge length`.

## Write-set

`tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsSites.java`, `test/golden/refs/java/layered-loops.json` (by script
only), `src/alg/layered/intermediate/wrapping/BreakingPointInserter.ts`,
`src/alg/layered/p4nodes/NetworkSimplexPlacerStraightEdges.ts`, the journal.

## Read-set

`BreakingPointInserter.ts:1-40` and `:285-330`; `NetworkSimplexPlacerStraightEdges.ts:255-270`;
`LayeredLoopsVectorsSites.java:20-110` and `:395-412`; `tools/vectors/layered-loops-vectors.sh:1-30`;
`src/alg/layered/LayeredLoopsSites.test.ts` (whole, 35 lines); Java `BreakingPointInserter.java:240-320` at the pin
(`git -C ~/git/knowvah/elk show 8bca22f4:plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/wrapping/BreakingPointInserter.java`).

## Interface contract

Input from T1: `Int32.abs`. Output: none consumed by later tasks.

## Acceptance criteria

- Given the new stop site, when the loops recorder runs, then `layered-loops.json` gains exactly one `sites` row,
  `rowCounts.sites` is 80, every other row is byte-identical, and the file stays under 16 MiB.
- Given the unconverted `absDiff`, when the new row replays, then it fails (planning: `TypeError` at `findBestCut`).
- Given `Int32.abs` in `absDiff` and `length`, when every loops `sites` row and the wrapping and `p4nodes` tests run,
  then they pass with no expected value changed.

## Quality bar

`npm run typecheck`; prettier on the two TS files; `npx tsx tools/complexity/check.ts src/alg/layered/intermediate/wrapping src/alg/layered/p4nodes`.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit; the ref row is additive.
