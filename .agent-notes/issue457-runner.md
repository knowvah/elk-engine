<!-- SPDX-License-Identifier: EPL-2.0 -->

# Notes: issue457-runner (issue #118, 2026-11-26)

## Observation: the label texts list has a second reader that gate 7 must rerun

- **Context**: Queue gate 7 after appending `n` and `ni` to `tools/vectors/layered-label-metrics-texts.txt`.
- **Finding**: Besides `layered-label-metrics-vectors.sh`, `tools/vectors/label-sizing-vectors.sh --remeasure-awt <outDir>`
  reads the same list (`LabelSizingVectors.java:410`). It re-measures every text through the oracle's `TestConfiguration`
  with the measurer property unset, and `docs/architecture/text-sizing-seam.md` step 3 requires its
  `awt-remeasure.json` to be byte-identical to `test/golden/refs/java/layered-label-metrics.json`. It took a few seconds
  and `cmp` was silent for 2,323 texts. Its default mode reads `label-sizing-texts.txt`, a different list.
- **Impact**: After any append to the texts list, run both, and `cmp` the second against the ref. The second one needs the
  oracle built with patch 0003; the first is JDK only.
- **Confidence**: High

## Observation: `buildLayoutTests(spec, undefined, {})` runs a file graph through the real engine with the AWT table

- **Context**: Porting the harness test's cases into `layout-test-runner.test.ts`.
- **Finding**: With `deps` left `undefined` the default deps lay out through `RecursiveGraphLayoutEngine`; an `env` of `{}`
  selects the vendored inputs and the recorded AWT measurer whatever the process environment holds, so the case gives the
  same result under `ELK_TEST_TEXT_MEASURER=fixed` or `PIPELINE_SUITES_FULL=1`.
- **Impact**: A runner self-test that needs a real layout of a vendored model does not need a fake engine or a builder
  graph.
- **Confidence**: High

## Observation: a missing single model file is rejected when the suite is built, not when it runs

- **Context**: Porting the harness case "rejects a model that does not exist".
- **Finding**: The harness threw `ENOENT` from `readFileSync` at layout time. The runner follows the Java:
  `AbstractResourcePath.listResources` (`:182-187`) lists nothing for a path that does not exist, and
  `LayoutTestRunner.java:294` then reports `No test graphs specified.`. So `buildLayoutTests` (and `defineLayoutTest`, at
  module load) throws that message.
- **Impact**: A typo in a suite's model path fails the whole test file at collection with that message, not one case.
- **Confidence**: High
