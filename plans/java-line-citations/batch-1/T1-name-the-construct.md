<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the fitness test and the 32 citations (#201)

**Context.** [D1](../decisions.md#d1), [D2](../decisions.md#d2), [D4](../decisions.md#d4).

**Read.** `test/architecture/repo-root.fitness.test.ts:1-75` and `canonical-nan.fitness.test.ts:40-90` (the pattern of a
scanning fitness test); `tools/repo-root.ts` (`PACKAGE_ROOT`, `REPO_ROOT`). Each cited Java construct before you name it.

**Write.** The new test and the files of the table below.

## Steps

1. **Red.** Write `test/architecture/tool-java-citations.fitness.test.ts`:
   - a pure function that takes a path, a source text and the set of names, and returns `<path>:<line>  <citation>` per hit;
   - self-checks on literals with a made-up name (`Recorder.java`), so that the file never matches itself: one line, a
     range, `#L12`, two hits on one line, a path prefix and a backtick before the colon are hits; a name outside the set
     (`TreeLayoutProvider.java:49-88`) and a name without a line are not;
   - the real scan, with a message that says: name the method, constant or section, and points to § Conventions of
     `docs/translation-rules.md`. Assert that the set of names is not empty, so that a moved directory cannot pass.

   Run it: it must fail with exactly the 32 rows below. Journal the count. A row more is push-forward; a row less, find out why.
2. **Green.** Replace each citation. In `.java` files keep the number of lines. Where the sentence already names the
   construct, drop the line and keep the file name once.
3. **Read back.** `git diff` shows comment and Markdown lines only, besides the new file. For the `.java` files,
   `git diff --numstat` shows equal added and removed counts.

## Sites {#sites}

| Site | Cites now | Name |
| ---- | --------- | ---- |
| `docs/architecture/alg-force-disco.md:102`, `docs/architecture/alg-packing.md:117`, `docs/conformance.md:2155`, `src/layout.ts:38`, `test/docs/examples.test.ts:99`, `test/golden/packing-goldens.test.ts:5`, `tools/corpus/ts-layout-pipeline.ts:75` | `ElkOracle.java:218-221` | `ElkOracle.registerMetaDataProviders` |
| `docs/architecture/alg-layered.md:351`, `test/helpers/layered-phase-replay-rows.ts:160`, `layered-phase-replay-rows.test.ts:122` | `LayeredPhaseVectorsSteps.java:385-386` | `LayeredPhaseVectorsSteps.runPipeline` |
| `test/helpers/layered-phase-replay-rows.ts:162`, `layered-phase-replay-rows.test.ts:112` | `LayeredPhaseVectorsRows.java:183` | `LayeredPhaseVectorsRows.opts` |
| `test/helpers/layered-phase-replay-ops.ts:113`, `layered-phase-replay-ops.test.ts:93` | `LayeredPhaseVectorsSteps.java:303-314` | `LayeredPhaseVectorsSteps.layers` |
| `docs/architecture/alg-packing.md:412` | `SporeLayoutVectorsScenarios.java:388-395` | `SporeLayoutVectorsScenarios.chain` |
| `src/alg/common/TriangulationVectors.test.ts:36` (stale) | `AlgCommonVectors.java:130-131` | `EUCLIDEAN_COST` and `CONSTANT_COST` of `AlgCommonVectors.java` |
| `src/graph/text/conversion/ElkGraphValueConverterService.test.ts:150`, `src/graph/json/text/conversion/ElkGraphJsonValueConverterService.test.ts:159` | `ElktLexerVectors.java:36` | the header of `ElktLexerVectors.java` |
| `test/helpers/graph-json-oracle.ts:11` (stale) | `CaseRunner.java:71-78` | `CaseRunner.export`, which the sentence names; keep the path `tools/oracle/harness/CaseRunner.java` |
| `test/helpers/mrtree-replay-run.ts:3`, `:87` (stale) | `MrTreeVectors.java:1098-1162`, `:1124-1162` | `runStops` and `stopsBody` of `MrTreeVectors`. The `TreeLayoutProvider.java:49-88` citations are ELK: they stay |
| `tools/vectors/LastUlpVectors.java:312`, `:321`, `:331`, `:350` | `ElkOracle.java:216-231`, `ElkModelReader.java:52-70`, `GraphOverlay.java:73-96`, `CaseRunner.java:46-60` | each comment already names `registerMetaDataProviders`, `readElkt`, `retarget`, `run`: drop the parenthesis |
| `tools/vectors/LayeredCompoundVectors/LayeredCompoundVectorsSteps.java:59`, `LayeredLabelsVectors.java:110`, `LayeredLabelsVectors/LayeredLabelsVectorsSteps.java:108`, `LayeredLoopsVectors/LayeredLoopsVectorsSteps.java:111`, `LayeredPipelineVectors.java:61`, `:105`, `LayeredPipelineVectors/LayeredPipelineVectorsSteps.java:170` | `CaseRunner.java:87-92` | `CaseRunner.export` |

## Acceptance

- Given the base, when the new test runs, then it fails and names 32 citations.
- Given the replaced citations, when it runs, then it passes.
- Given a comment with `CaseRunner.java:86` added to any scanned file, when it runs, then it fails with that file and line
  (try it once, restore the file, and confirm with `git status`).
- Given the diff, then no code token, existing assertion or Java line count changed.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run test/architecture test/docs test/vectors`, the seven touched
`*.test.ts` files, and the tests that import `mrtree-replay-run.ts` and `graph-json-oracle.ts`; `npx prettier --check` on the changed files; `npm run complexity`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs: cite the tools java by name, not by line` (per task; squashed at the end).
