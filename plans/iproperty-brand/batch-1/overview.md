<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the brand, its records, gates and squash

T1 is the code change, test first. T2 records it in the docs. T3 runs the gates and lands the mission. The tasks run in
order: T2 names what T1 produced, and T3 needs both trees. Paths are relative to `packages/elk-engine/` unless rooted.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-brand-and-tests.md) | Oracle probe; brand and guard; two `equals` bodies; tests (one flipped under the ruling) | inline | `src/graph/properties/Property.ts`, `Property.test.ts`, `src/core/data/LayoutOptionData.ts`, `LayoutOptionData.test.ts`, journal | — | [x] |
| [T2](T2-docs.md) | Translation rule row 601; conformance divergence bullet | inline | `docs/translation-rules.md`, `docs/conformance.md`, journal | T1 | [x] |
| [T3](T3-close-out.md) | Gates 1-7; issue comment; roadmap, notes, squash | inline | `plans/roadmap.md`, `.agent-notes/iproperty-brand.md`, journal, README | T1, T2 | [x] |
