<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: docs, runbook line, gates 1-6

One task, orchestrator only. Depends on T2. This is the last batch that may touch anything a salt or a declared input
covers.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-docs-gates.md) | `vector-cache.sh` header, five architecture docs, runbook line; self-review; gates 1-6 | orchestrator | see T3 | T2 | [x] |

Interface output (consumed by T4): a tree frozen for the cold run. Journal `git rev-parse HEAD` as the cold-run tree.
