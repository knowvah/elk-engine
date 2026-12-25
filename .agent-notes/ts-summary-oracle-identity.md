<!-- SPDX-License-Identifier: EPL-2.0 -->

# Agent notes: ts-summary-oracle-identity (issue #208, 2026-12-18)

## Observation: a bundle added to the oracle build makes the parity report stale without a new sweep

- **Context**: checking that a fresh TS sweep makes `docs/parity-report.md` stale in its wall-clock cells only.
- **Finding**: the report takes its algorithm rows from `run.sh --list-algorithms`, that is, from the live oracle's jars, not
  from the sweep. The Graphviz bundles added to `tools/oracle/build.sh` by `39b9b689` (oracle built 2026-12-16) add 10 rows
  ("no cases"; five algorithms, one row each in the matrix and in the folder table) to a report over the unchanged sweep
  of 2026-12-09. The oracle identity (`commit`, `patches`) does not change with the bundle list, so no check reports it.
- **Impact**: "is stale" from `parity-report.ts` does not mean wall clock only. To see what differs without `--write`, render
  to a scratch file through the exported `renderReport` and diff. #209 regenerated the report on 2026-12-18 from the sweep of
  2026-12-09. Since #256 the sweep plans no retarget case for Graphviz, and no model or generated input names it, so a new
  full oracle sweep leaves those rows empty too, and the report says why.
- **Confidence**: High.
