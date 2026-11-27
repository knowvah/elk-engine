<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: issue457-runner (issue #118, 2026-11-26)

## Observation: the label table re-records byte-identical on this machine

- **Context**: Probing D1 before writing the brief.
- **Finding**: `LayeredLabelMetricsVectors.java` run on the texts list plus two appended lines reproduces all 2,321
  existing entries byte for byte (JDK 21.0.1, macOS arm64); only the two new rows and one comma differ.
- **Impact**: An append-only re-record is safe here; a different JDK or platform is not (stop 2).
- **Confidence**: High

## Observation: vitest prints no `console.log` from a throwaway probe test here

- **Context**: A temporary test under `test/` logging layout values.
- **Finding**: Nothing reached the terminal; writing to `$TMPDIR` with `writeFileSync` worked.
- **Impact**: Have probe tests write their output to a file.
- **Confidence**: Medium (not investigated further)

## Observation: the harness test's edge assertion is vacuous

- **Context**: Mapping `elkt-layout-harness.test.ts` case 2 onto the runner (D3).
- **Finding**: `489_paddingAndMinSize_Small.elkt` has no edges, so "no edge gets the algorithm" loops over nothing.
- **Impact**: The ported case keeps it as it was; it proves nothing about edges. The runner's own case at
  `layout-test-runner.test.ts:350` uses a builder graph with an edge but checks only labels and one node's algorithm.
- **Confidence**: High
