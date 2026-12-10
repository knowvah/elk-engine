<!-- SPDX-License-Identifier: EPL-2.0 -->

# Agent notes: end-label-rule-scope (issue #138, 2026-12-09)

## Observation: a TestController listener cannot be removed, so test helpers use one controller per run

- **Context**: scoping #127's end-label rule to `EndLabelPreprocessor` with a `TestController` listener
  (`test/helpers/unsized-end-labels.ts`).
- **Finding**: the ported `removeLayoutExecutionListener` adds the listener (upstream bug kept,
  `src/core/testing/TestController.ts`). A helper that adds a listener must therefore get a controller that serves
  that one layout. `withEndLabelProcessorRule` says so in its JSDoc, and every caller creates the controller per run.
  A processor that throws never fires `layoutProcessorFinished`, so the helper restores the switch in a `finally`.
- **Impact**: reusing a controller across runs stacks listeners. Any later listener-based helper needs the same
  contract.
- **Confidence**: High.

## Observation: a layered TestController only hears layered processors

- **Context**: counting how many corpus rows selected by `hasUnsizedEndLabel` run `EndLabelPreprocessor`.
- **Finding**: `RecursiveGraphLayoutEngine.executeAlgorithm` installs the controller only when
  `controller.targets(algorithmData)`. A `TestController(LayeredOptions.ALGORITHM_ID)` passed for a non-layered row
  is never installed. Of the 587 selected corpus rows, 223 ran the processor; the other 364 ran with no notification:
  363 non-layered rows and one layered row,
  `native/layered/hierarchy-separate/tests/layered/edge_label_placement/hierarchy01`, whose only end labels sit on
  hierarchy-crossing edges that the flat importer skips under `SEPARATE_CHILDREN` (`ElkGraphImporterFlat.ts`,
  `isTransformableContainedEdge`), so the processor is never planned. A layout passed a controller equals the same
  layout without one: 18,930 cases equal, both modes.
- **Impact**: passing a controller is safe for any algorithm, but it observes only the one it targets.
- **Confidence**: High.

## Observation: vitest 5 exposes the running test to helper code through a global

- **Context**: a temporary per-test counter inside a helper that `tools/corpus` also imports, so the helper cannot
  import `vitest`.
- **Finding**: `globalThis.__vitest_worker__.current` holds the running test (`name`, `file.filepath`) inside a vitest
  worker, and is undefined in a plain `tsx` process. `console.log` from a passing test is not shown by the default
  reporter: write probe output to a file under `$TMPDIR`.
- **Impact**: per-test counting needs no import of `vitest` and no setup file. This is an internal vitest global with no
  stability promise.
- **Confidence**: High for vitest 5.0.3; Low for later versions.

## Observation: the sweep suites replay half the cases by default

- **Context**: D4.3, the labels, compound and loops sweeps with assertions on.
- **Finding**: `{LABELS,COMPOUND,LOOPS}_SWEEP_STRIDE` defaults to 2. Each file is one vitest test, so `Tests 3 passed`
  does not say how many cases ran. `*_SWEEP_REPORT=<file>` writes `cases=` / `checked=` / `mismatches=`. At stride 1
  the three take about 90 s.
- **Impact**: evidence that has to cover every selected case needs stride 1 and the reports.
- **Confidence**: High.

## Observation: `npx tsx -e` rejects top-level await

- **Context**: a fresh-process import check for an ESM cycle (TDZ).
- **Finding**: `npx tsx -e "await import(…)"` fails with "Top-level await is currently not supported with the "cjs"
  output format". A `.mjs` file under `$TMPDIR` that runs `import(<absolute path>).then(…)` works.
- **Impact**: write the probe to a file to check that a module loads in a fresh process.
- **Confidence**: High.

## Observation: vitest test names repeat inside a file, so key a per-test counter by `current.id`

- **Context**: the review's recount of D4.5 (2026-12-09), with the same temporary counter as the mission.
- **Finding**: keyed by file and `current.name`, the suite's selected tests number 607 (the mission's count); keyed by
  file and `current.id`, 621. Fourteen ids fold into a name another test in their file carries (`LayeredCompoundTwins`
  6 tests under one name, `EndLabelPreprocessorSides` three names 4 times each). The name-keyed categories still add up (523 scoped =
  210 + 313, 84 never, 521 run the processor); the mission's 524 and 522 were arithmetic slips. The labels and compound
  sweep files add one selected test each when their sweep dirs exist, so set every `*_SWEEP_DIR=/nonexistent` to
  match the gates.
- **Impact**: a count of tests must use `id`, and must say whether the sweep dirs were on.
- **Confidence**: High.
