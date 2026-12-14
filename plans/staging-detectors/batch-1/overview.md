<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: shared helpers

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-absent-refs.md) | Loaders throw on an absent ref; skip machinery removed | inline | 3 row helpers and their tests, 29 importers, one doc line | — | [x] |
| [T2](T2-helper-detectors.md) | Name tables, tree-dump comparator, hierarchy-aware filter | inline | 4 helpers, 3 test files | T1 | [x] |

T1 goes first: its rename touches files that every later task edits.
