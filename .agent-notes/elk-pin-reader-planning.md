<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: elk-pin-reader (issue #132, unattended, 2026-11-27)

## Observation: the pin-reader class grew after #132 was filed

- **Context**: Rerunning #132's grep at `a79afc5e` with `grep -rn "ELK_COMMIT" tools test --include=*.ts`.
- **Finding**: 27 files hit. Beyond #132's 13 files, four more tools read the pin inline with `ELK_COMMIT_RELATIVE`
  (`tools/corpus/{sweep,parity-report,ts-layout-pipeline}.ts`, `census.ts` main), and `dot-export-sweep.test.ts`,
  `elk-pin.fitness.test.ts`, `bundle-deps.test.ts` and the two ts-layout fixture tests build the path from literals.
  The rest are titles, comments, a sample path in the SPDX test and synthetic shas named `ELK_COMMIT`.
- **Impact**: The brief's sites.md lists 24 rows to change (A1-A7, B1-B13, C1-C4) and 4 kept rows.
- **Confidence**: High (each hit read and classified).

## Observation: coverage does not see `tools/corpus` or `tools/bundle-deps.ts`

- **Context**: Checking whether a new `tools/` module moves the 90% gate.
- **Finding**: `vitest.config.ts` coverage `include` is `['src/**', 'tools/melk/**/*.ts']`; `tsconfig.json` includes
  `tools/**/*.ts`, so typecheck does see them.
- **Impact**: A refactor of `tools/` outside `tools/melk` leaves coverage figures unchanged; a difference is a finding.
- **Confidence**: High.

## Observation: `tools/bundle-deps.ts` without `--write` prints the table

- **Context**: Choosing a behavioural check for T1.
- **Finding**: Check mode writes the stamped table to stdout; at `a79afc5e` it is byte-equal to
  `test/architecture/bundle-deps.json` (`npx tsx tools/bundle-deps.ts | diff -q - test/architecture/bundle-deps.json`).
- **Impact**: A cheap end-to-end proof that the moved reader still stamps the same pin.
- **Confidence**: High.
