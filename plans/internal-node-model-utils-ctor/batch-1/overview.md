<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: port the throw; audit issue, gates, roadmap and squash

T1 is the code change; T2 files the audit issue (D5), runs the gates and lands the mission. Sequential: T2 needs T1's tree.
Paths are relative to `packages/elk-engine/` unless rooted.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-port-ctor-throw.md) | Constructor throws the shim; additive test; baseline entry removed | inline | `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts`, `src/xtext/nodemodel/impl/InternalNodeModelUtils.test.ts`, `tools/coverage-gate/baseline.json`, journal | — | [x] |
| [T2](T2-close-out.md) | Audit issue; gates 1-7; roadmap, notes, squash | inline | `plans/roadmap.md`, `.agent-notes/internal-node-model-utils-ctor.md`, journal, README | T1 | [x] |
