<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: constant comment, docs and rule draft; close-out and squash

Serial, by the orchestrator. T6 needs every track's report (the site list and counts). T7 needs T6.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-constant-and-docs.md) | `MAX_STACK_DEPTH` JSDoc (D6), docs (D8), sites.md outcomes, the rule-draft `follow-up` (D7) | orchestrator | `src/java/lang/StackDepth.ts` (JSDoc), the D8 docs, sites.md, the journal | T2, T3, T4, T5 | [x] |
| [T7](T7-close-out.md) | Issue comment, gates 1-7, roadmap, notes, summary, squash | orchestrator | `plans/roadmap.md`, `.agent-notes/stack-depth-ruling.md`, the README, the journal | T6 | [x] |
