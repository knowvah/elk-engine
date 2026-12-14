<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: test files

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-filters.md) | Remove the filters; replay 82 rows where they belong | inline | 5 test files | T1 | [x] |
| [T4](T4-detectors.md) | Remove the skip and stub detectors, and the injection in those files | inline | 7 test files | T1 | [x] |
| [T5](T5-pinned-rows.md) | Remove the empty pin maps | inline | 1 helper (deleted), 3 test files, 3 docs | — | [x] |
| [T6](T6-titles-and-search.md) | The remaining titles; the search outside the scope | inline | 4 test files, the journal, one issue | T3, T4, T5 | [x] |

One commit per task. The write sets do not overlap, but one executor is cheaper than four.
