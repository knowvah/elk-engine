<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the assertion rule; sweep evidence; gates, records and squash

T1 is the code change; T2 runs the oracle comparison (re-record, stride 1, mutant); T3 adds the runbook rows, runs the
gates and lands the mission. Sequential: each needs the one before. Paths are relative to `packages/elk-engine/` unless
rooted.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-assertion-rule.md) | Shared helper and its test; both `throwsVerdict` fail a port `AssertionError` | inline | `test/helpers/sweep-assertion-rule.ts`, `test/helpers/sweep-assertion-rule.test.ts`, `test/corpus/loops-sweep.test.ts`, `test/corpus/compound-sweep.test.ts`, journal | — | [x] |
| [T2](T2-sweep-evidence.md) | Re-record both caches; both sweeps at stride 1; one reverted mutant | inline | journal | T1 | [x] |
| [T3](T3-close-out.md) | Runbook rows; gates 1-7; roadmap, notes, squash | inline | `docs/architecture/alg-layered-loops.md`, `docs/architecture/alg-layered-compound.md`, `plans/roadmap.md`, `.agent-notes/sweep-assertion-class.md`, journal, README | T1, T2 | [x] |
