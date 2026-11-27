<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: test, fix, reword the guard comments, close out

The orchestrator runs both tasks in order, with no subagents. T2 squashes the mission.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-test-and-fix.md) | Two red tests (D1), the `equals` fix (D2), the guard comments (D3) | orchestrator | `LayoutMetaDataService.test.ts`, `LayoutMetaDataService.ts`, `layout-test-runner.ts`, `alg-layered-compound.md`, journal | — | [x] |
| [T2](T2-close-out.md) | Queue gates 1-7, #120 and #185 comments, roadmap, notes, squash | orchestrator | `plans/roadmap.md`, `.agent-notes/layouter-equals.md`, journal, README | T1 | [x] |

**Exit.** T1 is one commit. T2 squashes the mission into one commit on the base.
