<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: record the two texts, move 457 to the runner, retire the harness, close out

The orchestrator runs the three tasks in order, with no subagents. T2 needs T1's ref, and T3 squashes both.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-record-metrics.md) | Append `n`, `ni`; re-record the label table by script (D1) | orchestrator | texts list, `layered-label-metrics.json`, journal | — | [x] |
| [T2](T2-convert-and-retire.md) | Convert 457 (D2), port 3 harness cases (D3), delete the harness, fix the doc (D4) | orchestrator | `Issue457Test.test.ts`, `layout-test-runner.test.ts`, harness files (delete), `core-engine.md`, journal | T1 | [x] |
| [T3](T3-close-out.md) | Queue gates 1-7, #118 comment, roadmap, notes, squash | orchestrator | `plans/roadmap.md`, `.agent-notes/issue457-runner.md`, journal, README | T1, T2 | [x] |

**Exit.** T1 and T2 are one commit each; T3 squashes the mission into one commit on the base.
