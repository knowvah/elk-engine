<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: boxes out of collections, arrays, pairs and methods

T3 and T4 only read `src/` and write the audit; T5 changes code. T3 and T4 share the audit file, so they run in sequence.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-audit-layered.md) | Audit `alg.layered` | inline | `unboxing-collections.md`, `probes/` | T1, T2 | [x] |
| [T4](T4-audit-bundles.md) | Audit the other 17 bundles | inline | `unboxing-collections.md`, `probes/` | T3 | [x] |
| [T5](T5-fix-found-sites.md) | Fix the `diverges` rows | inline | the files of the rows, their tests | T3, T4 | [x] |
