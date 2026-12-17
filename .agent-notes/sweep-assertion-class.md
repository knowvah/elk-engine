<!-- SPDX-License-Identifier: EPL-2.0 -->

# sweep-assertion-class: notes

## Observation: fixture strings that name a repo .ts file with a line fail the citation fitness test

- **Context**: review fixes for #181; unit tests of `portThrowSite` fed hand-written V8 stack strings.
- **Finding**: `test/architecture/repo-ts-citations.fitness.test.ts` (#222) scans every file under `docs/`, `src/`,
  `test/` and `tools/`, test fixtures included, for `<name>.ts:<n>` where `<name>` is a repo file. A fixture frame such as
  `.../LongEdgeJoiner.ts:125:5` counts as a line citation and fails the coverage gate.
- **Impact**: a fixture stack, path or message with a line names a file the repo does not have (`FixtureSite.ts`).
- **Confidence**: High (gate failure and fix, journal row `review` / `diagnosis`)

## Observation: vitest stacks are source-mapped to the .ts line

- **Context**: same; checking that a stack-frame parser works at runtime, not only on fixtures.
- **Finding**: under vitest, `error.stack` of a real `devAssert` failure names `/packages/elk-engine/src/<path>.ts:<line>:<col>`
  at the TypeScript line (the reverted `LongEdgeJoiner` mutant line 83 showed as `LongEdgeJoiner.ts:83`). The shims of
  `src/java/lang/` sit above the caller's frame.
- **Impact**: a test helper can name the port's throw site from the stack, skipping `src/java/lang/` frames.
- **Confidence**: High (unit test on `KVector.toRadians`, and the mutant run)
