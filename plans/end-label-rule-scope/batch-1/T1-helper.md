<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the processor-scoped helper (TDD)

## Context

#127's rule switches every assert off for the whole layout of a model with an unsized end label. Only
`EndLabelPreprocessor.java:377` needs that (#138). The ported `TestController` notifies listeners around every layered
processor, so a listener can scope the switch to that one processor. The rationale is in
[decisions.md#d1](../decisions.md#d1) and [#d2](../decisions.md#d2).

## Task

1. Write the six tests of [D6](../decisions.md#d6) as new `it`s in a new `describe` block of
   `unsized-end-labels.test.ts`. Run them, and journal that they fail for the missing exports.
   - Before writing test 2, confirm its precondition (test 1): the fixture throws `AssertionError` under assertions on
     without the rule.
   - If the fixture does not fire, choose another vendored model that does (`labelStacking_up_up`,
     `northSouthPorts_down_down_02`), and journal the choice.
2. Implement the three exports of [D2](../decisions.md#d2) in `unsized-end-labels.ts`. Do not touch
   `hasUnsizedEndLabel`, `isEndLabel`, `isUnsized` or `withEndLabelRule`.
3. Update the file header comment so that it describes both helpers: the whole-body form for a single processor step,
   and the processor-scoped form for a full layout.
4. Commit a temporary commit: `test(helpers): add a processor-scoped end-label rule` (temporary; squashed in T3).

## Write-set

- `packages/elk-engine/test/helpers/unsized-end-labels.ts`
- `packages/elk-engine/test/helpers/unsized-end-labels.test.ts` (new `it`s only; lines 1-117 unchanged except imports)
- `plans/end-label-rule-scope/decision-journal.md` (append)

## Read-set

- `packages/elk-engine/test/helpers/unsized-end-labels.ts` (whole file, 45 lines)
- `packages/elk-engine/test/helpers/unsized-end-labels.test.ts:1-35, 91-117`
- `packages/elk-engine/src/core/testing/TestController.ts:15-41, 115-165`
- `packages/elk-engine/src/alg/layered/ElkLayered.ts:195-210, 355-380, 400-420`
- `packages/elk-engine/test/helpers/layered-labels-sweep.ts:60-98` (the model loader)
- `packages/elk-engine/test/helpers/with-assertions.ts`, `test/helpers/assertion-error-of.ts`

## Interface contracts (outputs, consumed by T2)

```ts
export function endLabelRuleListener(): ILayoutExecutionListener;
export function withEndLabelProcessorRule<T>(root: ElkNode, controller: TestController, body: () => T): T;
export function layoutWithEndLabelRule(root: ElkNode): void;
```

`withEndLabelProcessorRule` requires a controller used for this run only (the listener cannot be removed).

## Acceptance criteria

- Given `labelStacking_down_up.elkt` under assertions on, when it is laid out plainly, then an `AssertionError` is
  thrown (precondition pinned).
- Given the same model under assertions on, when it is laid out by `withEndLabelProcessorRule` with a probe listener,
  then no error is thrown. The probe reads `false` at `EndLabelPreprocessor` only and `true` at every other processor,
  and afterwards `assertionsEnabled()` is `true`.
- Given assertions off, when `EndLabelPreprocessor` finishes, then the switch is still `false`.
- Given a body that throws after the listener switched off, when `withEndLabelProcessorRule` returns by throwing, then
  the switch equals its value on entry.
- Given a model with only sized end labels, when it is laid out by either new helper, then the switch is never changed.

## Quality bar

- The three existing `withEndLabelRule` tests pass unchanged (stop 4).
- `npm run typecheck`, `npx prettier --check` on both files, and `npx tsx tools/complexity/check.ts test/helpers` are
  clean.
- `npx vitest run test/helpers/unsized-end-labels.test.ts test/architecture` passes, run from `packages/elk-engine`.
  Journal the counts.

## Observability

N/A: no new observable operations (test harness).

## Rollback

Reversible: the change is test helpers only, and a revert of the commit undoes it.
