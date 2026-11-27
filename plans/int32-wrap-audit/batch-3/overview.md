<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: verify and commit each group

The orchestrator verifies each group as its agent returns, in any order, and commits it alone.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-verify.md) | Reread converted hunks, diagnose blocked rows, scoped gates, one commit per group | orchestrator | fixes inside each group's write-set; `sites/README.md` § Summary; journal | T2-T5 | [x] |

## Exit

Four commits (one per group), each with green typecheck and scoped suites, and `sites/README.md` § Summary with the
verdict counts per bundle.
