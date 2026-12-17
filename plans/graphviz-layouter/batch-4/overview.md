<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 4: docs; close-out and squash

Both are the orchestrator's, in order. T9 waits for the cold rerun that T1 started (stop 12).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T8](T8-docs.md) | Design doc, ruling-(3) guidance, inventory and conformance | orchestrator | `docs/architecture/{graphviz-layouter,overview,melk-codegen,graphviz-dot,inventory,port-map}.md`, `docs/conformance.md` | T7 | [x] |
| [T9](T9-close-out.md) | Gates 1-7, issue comments, roadmap, notes, squash | orchestrator | `plans/roadmap.md`, `.agent-notes/graphviz-layouter.md`, `tools/codeql/accepted.json` (gate 6 only) | T8, the cold rerun | [x] |
