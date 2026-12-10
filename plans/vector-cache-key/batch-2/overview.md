<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: markers and the fitness test

One task, orchestrator only. Depends on T1 (the marker syntax and the refusal). Between T1's commit and T2's, the
real scripts refuse every whole program. That is expected; both commits are squashed at T5.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-markers-fitness.md) | Fitness test first, then one marker per whole program (42) | orchestrator | 42 entry `.java` (comment only), `test/architecture/vector-cache-inputs.fitness.test.ts` | T1 | [x] |

Interface output (consumed by T3, T4): every whole program declares its inputs. `ELKT_VECTORS_LIST=1` (and the
`ELKJ`, `ELKR`, `DOT` equivalents) still list the same programs.
