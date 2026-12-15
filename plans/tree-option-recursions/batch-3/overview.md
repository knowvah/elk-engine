<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: evidence and docs, then close-out

The orchestrator runs this batch, serially. T6 runs the final evidence per configuration and brings the docs up to date.
T7 runs the queue gates, files the issues and comments, and squashes.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-evidence-and-docs.md) | Final runs at `D_oracle`, D5 `cmp`, oracle compare, tree corpus sweep, stop-8 sites, docs | orchestrator | `docs/architecture/alg-trees.md` § 7, `docs/conformance.md`, `docs/architecture/core-engine.md` (if T5 ran), `plans/alg-trees/decision-journal.md` (one appended row), [sites.md](../sites.md), a stop-8 site and its test (if converted) | T2, T3, T4, T5 | [x] |
| [T7](T7-close-out.md) | Gates 1-7, follow-up issue, #166/#167 comments, roadmap, agent notes, squash | orchestrator | `plans/roadmap.md` (appended), `.agent-notes/tree-option-recursions.md`, README, journal | T6 | [x] |
