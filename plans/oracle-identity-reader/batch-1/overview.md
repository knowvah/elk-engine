<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the shared reader and its callers

T1 records the "before" side while the old scripts still call their output fresh. T2 adds the reader and moves the cache layer to it.
T3 moves every other script and adds the fitness test. Run no recorder and no sweep in T2 and T3: an entry recorded now would be cold
again after the next edit.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-before.md) | The "before" digests of 13 sweeps | inline | `plans/oracle-identity-reader/before.sha256`, journal | — | [x] |
| [T2](T2-reader.md) | `oracle-identity.sh`, the cache layer, behaviour tests | inline | `tools/lib/oracle-identity.sh`, `tools/vectors/vector-cache.sh`, `test/vectors/oracle-identity.test.ts` | T1 | [x] |
| [T3](T3-callers.md) | 45 pin reads, 12 stamps, the fitness test | inline | 53 scripts, `test/architecture/oracle-identity.fitness.test.ts` | T2 | [x] |
