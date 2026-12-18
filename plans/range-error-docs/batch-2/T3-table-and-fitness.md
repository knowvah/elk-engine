<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: conformance section, rule sentence, fitness test

## Context

[D2](../decisions.md#d2), [D3](../decisions.md#d3). `docs/` is at the repository root; the docs site includes
`docs/conformance.md` whole, so its anchors must resolve in `npm run docs:build`.

## Task

1. **Fitness test first (red).** `packages/elk-engine/test/architecture/range-error-sites.fitness.test.ts`:
   - sites: each `throw new RangeError(` in non-test `src/**/*.ts`, with the nearest declaration above it as its member
     (Prettier puts functions at indent 0 and class members at indent 2);
   - keys of the table under `{#port-range-errors}`: the file and the member in code spans;
   - assert that both sets are equal, and that the doc comment above each member has `@throws RangeError`;
   - test the finder on a small inline fixture: a function, a method, a `#private` method and a constructor.
   Reuse `collect` and `relativePath` of `test/helpers/repo-text-files.ts`. Run it before step 2: it must fail because
   the table is missing. Journal that.
2. **`docs/conformance.md`:** a section `## Port RangeErrors {#port-range-errors}` before `## Temporary gaps`, and a row
   for it in the table of contents. It has three parts:
   - two sentences: the port throws `RangeError` where the JVM throws a JDK exception nothing in scope catches, or where
     Java could not hold the value (AD-16b; ruling of issue #193);
   - the table: `Site | Thrown when | Java at the same state | Reached by | What to change`, from `sites.md`;
   - a paragraph on "Maximum call stack size exceeded": V8 raises it for a recursion the port keeps, `checkStackDepth`
     for a loop that replaces one; link the stack-depth entry under `{#alg-trees-divergences}`, and say that a flatter
     graph, or on Node a larger `--stack-size`, helps only with the first kind.
3. **`docs/translation-rules.md` § 6.7:** after "use `TypeError`/`RangeError` (AD-16b)", one sentence: the existing
   shims keep `RangeError` even where the JDK method throws a Java-named exception (ruling of issue #193,
   `Random.nextInt`), and a new `throw new RangeError` needs an `@throws` line and a row in that section.

## Write-set

The new test, `docs/conformance.md`, `docs/translation-rules.md`.

## Read-set

`sites.md`; `docs/conformance.md` (contents table, `{#alg-trees-divergences}`, the heading of `Temporary gaps`);
`docs/translation-rules.md` § 6.7; `test/architecture/canonical-nan.fitness.test.ts` (form of a fitness test);
`test/helpers/repo-text-files.ts`.

## Interface contract

Inputs: `sites.md` (T1) and the `@throws` lines (T2). Output: none.

## Acceptance criteria

- Given the final tree, when the fitness test runs, then it passes, and it failed before step 2.
- Given a scratch `throw new RangeError('x')` in a `src/` function, when the test runs, then it fails and names the file
  and the member. Revert it and journal the run.
- Given a table row, when a reader follows it, then it names the input that caused the error and the change that
  avoids it.

## Quality bar

README, "per task"; and `npx vitest run test/architecture test/docs` from the package.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: docs and one test.
