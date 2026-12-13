<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: remaining titles, and the search

**Context.** #198 wants titles and messages to describe the present. T1-T5 cover its table. These four are of the same kind.

**Write.**

| Site | Now | Change |
| ---- | --- | ------ |
| `src/alg/layered/graph/LGraphAdapters.test.ts:403-407` | "self loop holder branch (staged classes)"; "unreachable in mission 7a" | the cases use structural stand-ins for the holder |
| `src/alg/layered/ElkLayered.test.ts:55` | "without a staged processor" | say what the graph is |
| `test/helpers/layered-compound-replay-stops.test.ts:430` | "reaches the staged preprocessor …" | an error of the preprocessor propagates. The thrown text `staged here` is asserted, so it stays |
| `test/helpers/layout-test-runner.test.ts:280` | `new Error('SelfLoopPreProcessor is staged until 7g')` | any neutral text; the test compares the instance |

## Search {#search}

1. Inside the scope, expect no hit that is a detector (a past-tense attribution may stay):
   `git grep -nEi 'has not landed|ported in mission|unported|staged|IfPresent|waitingFor|isWired|runnable =|skipIf' -- src/alg/layered test/helpers`.
   `git grep -n UnsupportedOperationException -- 'src/alg/layered/**/*.test.ts' 'test/helpers/*layered*'` must show only
   Java-faithful throws.
2. Outside the scope, run the first grep over the rest of `src`, `test`, `tools` and `docs`, and journal the result without
   fixing it. Planning saw: `describe.skipIf(!ref)` in `src/alg/disco/{structures/DCPolyomino,graph/DCGraph}.test.ts`; three
   "staged provider" titles in `test/melk/{spore,topdownpacking,rectpacking}-options.test.ts`. `src/gson/JsonElement.test.ts`
   ("unported ops") describes a permanent choice and is not one.
3. Planning also saw `…RefExists` exports that no file uses in `test/helpers/{force,rectpacking,topdownpacking,vertiflex,spore}-replay-rows.ts`
   (8a-8c), and a stale comment at `src/alg/layered/p4nodes/NetworkSimplexPlacer.test.ts:282`. They go into the same follow-up.
4. Search open issues, then file **one** `follow-up` issue with `cause:tooling` for items 2 and 3.

## Acceptance

- Given the greps, then their output and a verdict per hit are in the journal.
- Given the follow-up, then it lists every site with file and line, and no site is filed twice.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
