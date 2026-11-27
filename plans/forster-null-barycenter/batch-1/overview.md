<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: port `:240`, audit the construct, then close out

The orchestrator runs the three tasks in order, with no subagents. T2's fixes take T1's form, and T3 squashes both.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-port-unboxing.md) | Probe (D3), red tests, the `:240` unboxing (D1), dominance proofs (D2) | orchestrator | `ForsterConstraintResolver.ts`, `ForsterConstraintResolver.test.ts`, journal | — | [x] |
| [T2](T2-layered-audit.md) | Audit null unboxing in `alg.layered`, fix ≤ 6 sites, file one issue (D4) | orchestrator | `unboxing-audit.md`, ≤ 6 sources and their tests, journal | T1 | [x] |
| [T3](T3-close-out.md) | Queue gates 1-7, #117 comment, roadmap, notes, squash | orchestrator | `plans/roadmap.md`, `.agent-notes/forster-null-barycenter.md`, journal, README | T1, T2 | [x] |

**Exit.** T1 is one commit, and T2 is one commit if it changes a source (otherwise the audit file rides into T3). T3
squashes the mission into one commit on the base.
