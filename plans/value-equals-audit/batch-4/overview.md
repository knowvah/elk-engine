<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 4: gates, filing, records, squash

The orchestrator runs T6 alone. T6 squashes the mission.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-close-out.md) | Queue gates 1-7, the follow-up issue (if any), #121 comment with the draft rule, roadmap, notes, squash | orchestrator | `audit/README.md` § Draft rule, `plans/roadmap.md`, `.agent-notes/value-equals-audit.md`, journal, README | T5 |[x] |

**Exit.** One commit on the base with `Refs: #121`. The per-task history is under `value-equals-audit/pre-squash`.
