<!-- SPDX-License-Identifier: EPL-2.0 -->

# java-line-citations: planning observations (issue #207, 2026-12-12)

Measured at `e9b62897`.

## Observation: four of the 32 citations into the tools Java are stale

- **Context**: repeating the scan of #201 after the recorder split (`e5726234`).
- **Finding**: the split corrected seven of the eleven stale ones. Stale now: `TriangulationVectors.test.ts:36`,
  `graph-json-oracle.ts:11`, `mrtree-replay-run.ts:3` and `:87`. The other 28 lie inside the construct they name.
- **Impact**: the count in #201 is history. The citations in `.agent-notes/` were not checked.
- **Confidence**: High

## Observation: a grep with all recorder names is slow

- **Context**: scanning for `(<156 names>)\.java:[0-9]+`.
- **Finding**: `grep -oE` with the alternation took 34 s over the tracked text files without the refs, and did not finish in two
  minutes with them. Matching `\w+\.java:\d+` and looking the name up in a set took under 0.4 s in Node over 4,769 files.
- **Impact**: scan by the generic form, then filter.
- **Confidence**: High
