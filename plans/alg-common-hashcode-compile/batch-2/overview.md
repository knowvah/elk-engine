<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: type witness, three-way cold proof

One task, orchestrator only. Depends on T1.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-witness-and-prove.md) | Add the explicit witness and its comment (D2), then run `cmp` with the flag, without it, and cached | orchestrator | `tools/vectors/AlgCommonVectors.java:363` (+1 comment line) | T1 | [x] |

Interface output (consumed by T3): one task commit, and a journal row with the three `cmp` results and the new
`vc_inputs_digest`.
