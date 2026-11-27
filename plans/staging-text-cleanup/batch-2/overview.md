<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: close-out

One task, orchestrator only. Depends on T1-T3.

| Task | Writes | Done when |
| ---- | ---- | ---- |
| [T4](T4-close-out.md) | `plans/roadmap.md` (append), `plans/staging-text-cleanup/README.md` (summary), `.agent-notes/staging-text-cleanup.md`, the journal, `tools/codeql/accepted.json` (only if needed) | D4 proofs and gates 1-7 green, follow-up filed, one squashed commit on the base, #130 commented |
