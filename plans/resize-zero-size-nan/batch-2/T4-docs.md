<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: name the fork issue in the docs

## Context

The docs describe the mechanism but not where it is tracked. Citation form: "ruling R2, knowvah/elk#<N>", as in
`docs/translation-rules.md`.

## Read-set and write-set (line numbers at `9cf28ce8`)

| Place                                                                  | Change                                                                |
| ---------------------------------------------------------------------- | --------------------------------------------------------------------- |
| `docs/conformance.md:855-859` (bare `NaN` in `fixed` outputs)          | add the fork issue                                                    |
| `docs/conformance.md:2411-2419` (`ScanlineOverlapCheck` throw)         | add the fork issue, and the pin test's name                           |
| `docs/architecture/alg-packing.md:526-529` (NaN centres)               | 26 cases (27 before oracle patch 0004); add the fork issue            |
| `docs/architecture/alg-packing.md:553` (§ 5, row #108)                 | 26; "filed as knowvah/elk#<N> (ruling R2)" in place of the question   |

## Steps

1. Make the four edits and nothing else. Leave the history in `docs/conformance.md:120-132` as it is.
2. `npx prettier --check` both files, then run `npx vitest run packages/elk-engine/test/architecture docs-site/test`.

## Acceptance criteria

- Given both docs, when searched for `knowvah/elk#<N>`, then each of the four places has it.
- Given `alg-packing.md`, then no sentence gives 27 as the current count.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit.
