<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: cold runs and the record-only proof

T6 and the `elkj` recorder run side by side. The `elkj` sweep runs alone. T8 needs everything recorded: only then does "fresh" or "hit" after
`--record-only` say something about `builtAt`.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-cold-runs.md) | All 37 recorder scripts and the 12 short sweeps | inline | caches, journal | T5 | [x] |
| [T7](T7-elkj-sweep.md) | The `elkj` sweep | inline | `../elk-oracle/sweep/`, journal | T6 | [x] |
| [T8](T8-record-only.md) | `--record-only`, then everything is fresh | inline | `../elk-oracle/oracle-build.json`, journal | T7 | [x] |

No git-tracked file changes in this batch except the journal.
