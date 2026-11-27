<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: baseline proof on the unedited recorder

One task, orchestrator only.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline-proof.md) | Reproduce #135 under the flag, and the ref without it, on the unedited tree | orchestrator | journal only | — | [x] |

Interface output (consumed by T2): a journal row with the compile error under the flag, the `cmp` result without it,
and the `vc_inputs_digest` on the base.
