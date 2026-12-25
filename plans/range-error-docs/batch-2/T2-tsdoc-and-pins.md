<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: `@throws RangeError` TSDoc and pin tests

## Context

[D2](../decisions.md#d2), [D5](../decisions.md#d5). Paths are relative to `packages/elk-engine/`. Only comments change in
non-test `src/` (stop 1).

## Task

1. **Pins first.** Add the five cases of D5 to existing test files: `nextInt` in `src/java/util/Random.test.ts`; the
   three `.elkr` inputs in `src/core/debug/grandom/generators/RandomGraphGenerator.test.ts` (parse with
   `GRandomText.parse`, run `generate`); the seed case in `src/core/RecursiveGraphLayoutEngine.test.ts` or, if its
   registry lacks `layered`, `src/index.test.ts`. Assert the class and the message. They characterize today's
   behaviour, so they pass at once; a red one is a finding, not something to adjust.
2. **TSDoc.** Give each member in `sites.md` and each reaching caller an `@throws RangeError` line that says what
   triggers it, what Java does at that state, and what to change. Follow the form the code already uses:

   ```ts
   /**
    * Next uniform int, or an int in `[0, bound)` when `bound` is given.
    *
    * @throws RangeError for a `bound` that is not an integer in `1..2^31-1`. Java throws `IllegalArgumentException`
    *     for `bound <= 0` (the port keeps `RangeError`: ruling of issue #193) and cannot hold the other values. Pass
    *     the size of a range that is not empty.
    */
   ```

   - A private thrower (`#checkElementIndex`) gets the line, and so do the public methods that call it.
   - Public entry points: `IGraphLayoutEngine.layout` and `RecursiveGraphLayoutEngine.layout` name both causes (a
     `randomSeed` that is not a safe integer; a graph too deep for the stack). `layout()` in `src/layout.ts` names only
     what T1 step 6 found reachable.
   - `checkStackDepth` has its long text already; add the one line and point to it.
   - No TypeScript line citations (`repo-ts-citations.fitness.test.ts`). Never name an OpenJDK source line (AD-9).

## Write-set

`src/java/util/Random.ts` and `.test.ts`, `src/java/util/PriorityQueue.ts`, `src/java/lang/JavaMath.ts`,
`src/java/lang/StackDepth.ts`, `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts`,
`src/alg/common/networksimplex/NNodeChangeAwareArrayList.ts`,
`src/core/debug/grandom/generators/RandomGraphGenerator.ts` and `.test.ts`, `RandomGraphGeneratorElements.ts`,
`RandomGraphGeneratorTypesStructured.ts` (same directory), `src/core/IGraphLayoutEngine.ts`,
`src/core/RecursiveGraphLayoutEngine.ts` and `.test.ts` (or `src/index.test.ts`), `src/layout.ts`.

## Read-set

`plans/range-error-docs/sites.md`; the write-set.

## Interface contract

Input: `sites.md` (T1). Output for T3: the doc comment directly above each throwing member contains
`@throws RangeError`.

## Acceptance criteria

- Given each input of D5, when it runs, then a `RangeError` with the message in D5 is thrown.
- Given each member and caller in `sites.md`, when its TSDoc is read, then trigger, Java state and remedy are there.
- Given `git diff <base> -- packages/elk-engine/src ':!*.test.ts'`, when it is read, then only comment lines changed.

## Quality bar

README, "per task".

## Observability

N/A — no new observable operations.

## Rollback

Reversible: comments and tests.
