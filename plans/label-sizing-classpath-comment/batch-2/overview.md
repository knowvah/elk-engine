<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: edit the comment and the doc row, cold proof

One task, orchestrator only. Depends on T1.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-edit-and-prove.md) | Reword `label-sizing-vectors.sh:11` (D2) and `alg-layered.md:486` (D5), cold three-mode `cmp` proof | orchestrator | the script's `:10-12` comment, `docs/architecture/alg-layered.md:486` | T1 | [x] |

Interface output (consumed by T3): one task commit, and a journal row with the three `cmp` results of each of two
runs from the edited tree.
