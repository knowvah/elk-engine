<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: re-record, regenerate, triage

**Runbook:** §§ 7.1-7.3, 8, 11. **Decisions:** D4, D5.

## Task

1. **Recorders that restate Java.** For each changed Java file, `git grep -n '<Name>' -- tools/vectors` and read the hits against
   the diff. A copy of changed code follows the Java (tool-side, journaled with its PR). Start with `AlgCommonVectors.java`
   (`RectangleStripOverlapRemover`), `LayeredLoopsVectors/*Sites.java` (wrapping, components),
   `LayeredCompoundVectors/*`, `LayeredSiteVectors/*`, `MrTreeVectors.java`, `MrTreeUnitVectors.java`.
2. Every recorder of § 7.1 except `elkj`; § 7.2 in its order (`layered-label-metrics` first, then remeasure and `cmp`); § 7.3.
3. Every regen command of § 8.
4. A self-check that refuses a planned row (`is planned throws but ran`): re-plan the row in its new group, appended last, only
   when a #248 row explains it.
5. § 11's loop. Normalize the pin **and** the `patches` arrays (0004 is gone). Journal a table: file, class, rows changed, #248
   row, mechanism with `file:line` at the new pin.
6. For each D4.2 candidate, read what the new oracle gives (the `.elkt`/JSON input through `run.sh`) and record it: these are
   the values the ruling request names.

Expected content: `metadata`, `mrtree*`, `layered-loops`, `layered-compound`, `layered-labels`, `layered-sites`, `layered-framework`,
`spore-layout`, `alg-common` (`strip` rows), `topdownpacking`, tree and packing goldens. A file in this list may also stay
stamp-only; one outside it needs its mechanism like any other.

**Write-set:** `test/golden/refs/**` (scripts only), `test/corpus/{census.json,elkt-curated,elkj-curated,generated}`, recorder sources
under steps 1 and 4.

## Acceptance criteria

- Given all re-records, when the loop runs, then every printed file has a journal row with its PR and mechanism.
- Given `vector-ref-stamps.test.ts`, when T4 is also done, then it passes.
- Given § 7.3, when diffed, then only the stamp of `layered-label-metrics.json` changed and `cmp` was silent.

**Output for T6-T10:** the frozen refs and the content table.

## Observability / rollback

N/A: no new observable operations. Reversible.
