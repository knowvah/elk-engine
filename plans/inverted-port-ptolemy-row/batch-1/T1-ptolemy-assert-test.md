<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the ptolemy block asserts that a row runs the assertions (red first)

## Context

`InvertedPortProcessorTest.test.ts` ports `testValidNodeOrder` onto two row sets. The first is the ptolemy
`INVERTED_PORT_PROCESSOR/default` rows (`:62-71`), whose count is ignored. The second is the non-ptolemy rows
(`:115-135`), which assert a positive count where the recorded input has an inverted edge. On today's ref, all 13
ptolemy rows assert nothing. The maintainer wants a ptolemy row that asserts (#140). T2 supplies the row, and this task
writes the check that proves it ([D5](../decisions.md#d5)).

## Task

1. In the ptolemy `describe` (`:62`), add `it('runs assertions on at least one row', …)`, expecting
   `rows.filter(inputHasInvertedEdge).length` to be ≥ 1.
2. In the ptolemy `it.each` (`:67-70`), keep the existing lines. Capture `testValidNodeOrder`'s return value and
   `expect(asserted).toBeGreaterThan(0)` when `inputHasInvertedEdge(row)` holds. Add a one-line comment pointing to
   the rule at `:130-131`.
3. If declaration order requires it, move `sideFixed` and `inputHasInvertedEdge` (and the `LayeredOptions` import)
   above the first `describe`. Change no body or existing title.
4. Run `npx vitest run src/alg/layered/intermediate/InvertedPortProcessorTest.test.ts` from `packages/elk-engine`.
   Exactly the new "at least one row" case should fail, with 0. Journal the red result, then commit as a temporary
   commit (`test(layered): wip red ptolemy assertion check`). The squash folds it in.

## Write-set

- `packages/elk-engine/src/alg/layered/intermediate/InvertedPortProcessorTest.test.ts`

## Read-set

- `packages/elk-engine/src/alg/layered/intermediate/InvertedPortProcessorTest.test.ts` (whole file, 136 lines)
- [decisions.md#d5](../decisions.md#d5)

## Interface contracts

Output consumed by T2: the new case title `runs assertions on at least one row` in the ptolemy block. T2 turns it green
without editing this file.

## Acceptance criteria

- Given today's `layered-order.json`, when the file runs, then only `runs assertions on at least one row` fails (0 rows),
  and every other case passes unchanged.
- Given a ptolemy row whose input has an inverted edge on a side-fixed node, when its case runs, then it expects a
  positive count of edges asserted.
- Given the diff of the file, when it is reviewed, then no existing title, assertion or function body has changed.

## Quality bar

`npm run typecheck`, `npx prettier --check` on the file. The red run is journaled with the failing case's message.

## Observability

N/A: no new observable operations (test code only).

## Rollback

Reversible: revert the commit. No data or contract change.
