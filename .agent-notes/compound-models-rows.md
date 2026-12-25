<!-- SPDX-License-Identifier: EPL-2.0 -->

# Observations: compound-models-rows (issue #165, 2026-12-14)

Journal: `plans/compound-models-rows/decision-journal.md`. #237 (the resizer rows) was answered and
carried out by `plans/compound-resizer-rows/` (2026-12-22).

## Observation: "the only failing test" of an issue holds for the suites that were run

- **Context**: #165 asked for a ruling on one pinned count, because one test failed with 24 withheld rows.
- **Finding**: four tests fail with those rows. Two more are in `test/helpers/layered-compound-replay-ref.test.ts`, outside
  the directory of the code under test, and were already there when the issue was written; one is the twins id list. A ruling
  on the named test alone therefore landed 6 of the 24 rows.
- **Impact**: before asking for a ruling on withheld rows, put them in a scratch copy and run every consumer of the ref
  (`grep -rl <ref name> packages/elk-engine/{src,test}`, at least `src/alg/layered`, `test/helpers`, `test/architecture`,
  `test/vectors`; 100 to 123 s in three runs), and list every failing test in the question.
- **Confidence**: High

## Observation: the tree of a `models` row is the tree of one layered run, not of the engine run

- **Context**: the resizer runs have a flat root (no `INCLUDE_CHILDREN`) over compound nodes.
- **Finding**: the engine makes one layered run per compound node and one for the root. Each stop dumps the tree of its own
  run, so `graphs` starts at `root/c`, or holds `root` alone, and `crossHierarchyMap` is null in the flat run (only
  `CompoundGraphPreprocessor.java:116` sets it). Until #237 the ref checks compared the tree levels with all imported levels
  for `models` rows; since then they derive levels and map from the tree's own top level.
- **Impact**: a new `models` graph whose engine root is flat passes both checks. Do not read `graphs[0]` as the engine root.
- **Confidence**: High (18 rows recorded and replayed in a scratch copy)

## Observation: `evidenceModelSpecs` is the place for an inline graph recorded at every stop

- **Context**: the `models` group read vendored model files only.
- **Finding**: `EVIDENCE_MODEL_ROWS` (`LayeredCompoundVectorsFamilies.java`) takes `{ variant, ELK JSON }` pairs. The rows come
  after the vendored models and before `scenarios`, so a new pair at the end changes no other row. Each compound
  layered run adds one preprocessor stop (a pinned count; `resizerTopLevelAxes` holds two such runs) and, when two original
  edges share a port, one id of the twins list.
- **Impact**: use a `sites` row when the last stop shows the value; use this for values that are gone by
  then, or for what the stops in between show (the resizer runs of #237).
- **Confidence**: High

## Observation: the coverage gate passed with fewer vitest workers on a loaded machine

- **Context**: four `npm run coverage` runs went red on time limits only: the phase sweep's 900 s (#236) three times, the spore
  `chain2000` rows' 60 s once. Other projects' processes held the load between 50 and 177.
- **Finding**: the fifth run, with `VITEST_MAX_WORKERS=4` on the 12 cores, passed. Its load was also lower (19 to 30), so the runs do
  not separate the two causes. Hypothesis, not measured: with fewer workers the long single-threaded sweep keeps a core. The
  suite took 973 s with 4 workers, 941 s with 7 (red), and 910, 930 and 991 s with the default count (red); vitest's own
  "Duration" lines, in the journal. Waiting for a load below 12 at the start did not help, because the load came back.
- **Impact**: when other sessions load the machine, try `VITEST_MAX_WORKERS=4` before waiting for a low load. The variable
  changes no limit and no test.
- **Update (2026-12-19, #236)**: the phase sweep is now four files that run in parallel, so it no longer needs a core to itself. The
  advice to rerun with fewer workers still holds for the other limits.
- **Confidence**: Low for the cause (one green run), High for the durations
