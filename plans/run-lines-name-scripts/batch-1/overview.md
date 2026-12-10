<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: baseline proof on the unedited recorders

One task, orchestrator only. Depends on nothing.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline-proof.md) | Cold run of both scripts on the unedited tree, `cmp` against the six refs | orchestrator | journal only | — | [x] |

Interface output (consumed by T2): the journal row with the six `cmp` results, the JDK version, the Guava bundle
versions and the run times. T2's proof compares against the same refs with the same command.
