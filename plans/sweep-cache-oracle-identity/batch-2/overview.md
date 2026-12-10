<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: fresh sweeps and the parity report

One task. It replaces the stale cache with a sweep of the patched oracle (carrying T1's `oracle` field), runs the TS
comparison against it, and regenerates `docs/parity-report.md`. It needs T1, because the sweep must record the oracle
and the readers must accept it.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T2](T2-fresh-report.md) | Full oracle sweep, TS sweep, `parity-report.ts --write`, check the diff against D1 | inline | `docs/parity-report.md` (generated), the sweep cache (local) | T1 | [x] |
