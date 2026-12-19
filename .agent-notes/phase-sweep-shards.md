<!-- SPDX-License-Identifier: EPL-2.0 -->

# phase-sweep-shards (issue #236)

## Observation: one long test file sets the length of the coverage gate

- **Context**: `npm run coverage` took 579 s while every file but the phase sweep had finished after 274 s.
- **Finding**: with this repository's configuration vitest runs test files in parallel and the tests of one file in sequence.
  Several `it` in one file each get their own time limit, but the file takes as long as before.
- **Impact**: to shorten the gate, split the slowest file into files. That is `pipeline-sweep.test.ts` now (233 s of 326 s).
- **Confidence**: High (measured before and after)

## Observation: vitest starts small files it has not timed yet last

- **Context**: timing the new shard files in their first full run.
- **Finding**: vitest orders files by the duration it recorded last time, and files without one by size. In the planner's first full
  run the four small files started at 253 s and the suite took 390 s; in the next run it took 328 s. Here the files had run alone
  before the first full run, and they started at 2 s.
- **Impact**: run a new long test file once on its own, or judge its timing on the second full run.
- **Confidence**: High for the timings, Medium for the ordering rule (from the planner's note, not checked in vitest's source)
