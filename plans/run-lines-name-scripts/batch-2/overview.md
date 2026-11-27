<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: edit the headers and prose, cold proof

One task, orchestrator only. Depends on T1.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-edit-and-prove.md) | Point both `Run:` lines at the scripts, reword the four prose sites (D2), cold `cmp` proof | orchestrator | 2 `.java` comments, 2 script headers, `docs/translation-rules.md:72`, `docs/architecture/elk-upgrade.md:358-359` | T1 | [x] |

Interface output (consumed by T3): one task commit, and a journal row with the six `cmp` results from the edited
tree.
