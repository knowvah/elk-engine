<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: baseline proof on the unedited script

One task, orchestrator only. Depends on nothing.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline-proof.md) | Cold run of all three modes on the unedited tree, `cmp` against their references | orchestrator | journal only | — | [x] |

Interface output (consumed by T2): a journal row with the three `cmp` results, the script's summary lines (models,
texts, label rows), the JDK, the oracle `builtAt`, and the run times. T2 uses the same commands and references.
