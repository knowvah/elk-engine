<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: elk-pin-reader (issue #132, 2026-11-27)

Planning-time notes are in `elk-pin-reader-planning.md`. Journal: `plans/elk-pin-reader/decision-journal.md`.

## Observation: a done-grep on a quoted literal also matches test titles that end with it

- **Context**: T2, running D2's done-grep `grep -rnE "ELK_COMMIT['\"]" tools test --include=*.ts`, which the brief
  expected to print two lines.
- **Finding**: It prints five. Three `it(` titles end with the file name, so the name is followed by the title's
  closing quote: `elk-pin.fitness.test.ts` ("reads a 40-digit sha from tools/oracle/ELK_COMMIT"),
  `module-boundaries.fitness.test.ts` ("committed elkCommit equals tools/oracle/ELK_COMMIT") and
  `melk/sources.test.ts` ("pins the commit recorded in tools/oracle/ELK_COMMIT"). Titles are frozen (AD-13), so the
  lines stay.
- **Impact**: A done-grep for "the literal is in one place" needs to leave title lines out (`grep -v "  it('"`), or be
  checked against the tree at planning. The TypeScript path literal for the pin is in `tools/elk-pin.ts:6` and in the
  SPDX test's sample path (`spdx-header.fitness.test.ts:79`) only.
- **Confidence**: High (grep output in the journal).

## Observation: the `MODULE_NOT_FOUND` trace in the corpus test output is a test's own child

- **Context**: Taking the affected-file baseline; the tail of the vitest output shows a Node stack trace ending in
  `code: 'MODULE_NOT_FOUND'` although every test passes.
- **Finding**: `test/corpus/ts-layout-shards.test.ts:207-211` forks a worker on `…/ts-layout-silent-*/missing.mjs`,
  a file that does not exist, on purpose (the case "a child that exits before it is ready"). The child's stderr
  reaches the terminal. The trace is in the run
  on the untouched base and in every later run.
- **Impact**: It is not a failure and not a sign of a broken import; read the `Test Files` / `Tests` lines.
- **Confidence**: High (same trace on the base tree, 61 files and 1,372 tests passed each time).

## Observation: shell already has one pin reader that most scripts do not call

- **Context**: T3 step 3, deciding whether the shell readers deserve a follow-up.
- **Finding**: `tools/vectors/vector-cache.sh:104` defines `vc_elk_commit()`. 35 of the 38 `*-vectors.sh` still read
  the pin inline for their oracle-build check with one identical line; 28 of those source the cache layer. Seven more
  scripts outside `tools/vectors` read it inline (`build.sh`, the three sweeps, `java-tests.sh`, `sync-sources.sh`,
  `arm-search/instrument.sh`).
- **Impact**: Filed as #199 (`follow-up`, `cause:tooling`), one issue listing every site.
- **Confidence**: High (fixed-string greps; counts in #199).
- Superseded 2026-12 by oracle-identity-reader (#260): every shell script reads the pin through `oracle_pin` of
  `tools/lib/oracle-identity.sh`; `vc_elk_commit` is gone.
