<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: end-label-rule-scope (issue #138)

All are auto-confirmed at planning (unattended, 2026-12-09). The rejected options and the evidence are under
[Auto-confirmed (unattended)](#auto-confirmed-unattended).

## D1

**Take #138's option 2: scope the switch to `EndLabelPreprocessor`.** The predicate `hasUnsizedEndLabel` and the set it
selects stay as landed. For a selected model, assertions are off only while an `EndLabelPreprocessor` instance runs. The
rest of the layout runs under the suite's setting.

## D2

**Keep `withEndLabelRule`; add a processor-scoped helper beside it.** `withEndLabelRule(root, body)` and its three
tests (`unsized-end-labels.test.ts:91-117`) stay byte-identical. They pin the semantics "the whole body runs with
assertions off", so changing them would be an AD-13 STOP. `test/helpers/unsized-end-labels.ts` gains:

- `endLabelRuleListener(): ILayoutExecutionListener` (`src/core/testing/TestController.ts`). On
  `layoutProcessorReady`, when `processor instanceof EndLabelPreprocessor`
  (`src/alg/layered/intermediate/EndLabelPreprocessor.ts`), it saves `assertionsEnabled()` and sets the switch to
  `false`. On `layoutProcessorFinished` for that processor, it restores the saved value. Every other processor is
  ignored. If the import triggers a TDZ `ReferenceError` (ESM cycle, `test/architecture/layered-entry-points.fitness.test.ts`),
  compare `processor.constructor` with the class. Journal which form was used.
- `withEndLabelProcessorRule<T>(root, controller, body): T`. When `hasUnsizedEndLabel(root)` is false, it returns
  `body()` and touches nothing. Otherwise it adds `endLabelRuleListener()` to `controller` and runs `body` in a
  `try/finally` that restores the switch to its value on entry. `layoutProcessorFinished` never fires when the
  processor throws. The listener cannot be removed afterwards, because `removeLayoutExecutionListener` adds (an upstream
  bug, kept). So the contract is one controller per run, which every caller in D3 meets. State that in the JSDoc.
- `layoutWithEndLabelRule(root: ElkNode): void`. For an unselected root it runs
  `new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor())`, exactly as today, with no controller.
  For a selected root it creates `new TestController(LayeredOptions.ALGORITHM_ID)` and runs
  `withEndLabelProcessorRule(root, controller, () => engine.layout(root, controller, new BasicProgressMonitor()))`.

The names are push-forward if a clearer one fits. The semantics are not.

## D3

**Where each runner applies it.** Unselected models keep their current code path at every site.

| Site | Today | After |
| ---- | ---- | ---- |
| `runRoutingPrefix` (`layered-routing-replay-ops.ts:70`) | `withEndLabelRule` around the whole `prefix.forEach` | `withEndLabelRule(root, …)` around the one entry `END_LABEL_PREPROCESSOR` (a named constant); every other entry runs bare |
| `runRow` (`layered-compound-replay-run.ts:271`) | `withEndLabelRule` around `engine.layout(root, controller, …)` | `withEndLabelProcessorRule(root, controller, …)` on the row's existing controller (fresh per row) |
| `replayCase` (`layered-labels-sweep.ts:94`) | `withEndLabelRule` around `engine.layout` | `layoutWithEndLabelRule(root)` |
| `runPlainFullRow` (`layered-labels-replay-full.ts:117`) | the same | `layoutWithEndLabelRule(graph)` inside `capture` |
| `layoutToJson` (`tools/corpus/ts-layout-pipeline.ts:110`) | the same | `layoutWithEndLabelRule(graph)` |

Update each site's JSDoc to name the processor scope. `runRow`'s `env.around` and abort handling stay as they are.

## D4

**Evidence that the change is right, all journaled with counts.**

1. **Off-mode equality.** `ELK_DEV_ASSERTIONS=off` full suite: the same pass and skip counts as the base. The corpus
   off-run equals `erl-base-off.json` case by case (`category`, `detail`, `optionsOnly`). This proves that passing a
   `TestController` changes no layout.
2. **On-mode.** The full suite stays green with assertions on. The 572 selected tests now run every assert except
   `:377`'s processor.
3. **Sweeps.** The labels, compound and loops sweep suites (`test/corpus/{labels,compound,loops}-sweep.test.ts`, local
   `test/corpus/.<name>-sweep/results.jsonl` present at planning) are green with assertions on.
4. **Corpus on-run.** It equals `erl-base-on.json` case by case: `findings=612`, the one `LGraphUtil.java:907` case.
5. **Selection counts (R1, inventory only).** Count how many of the 572 tests, 145 sweep cases and 587 corpus rows now
   run with the switch off only inside `EndLabelPreprocessor`. Use a temporary counter that is never committed. Journal
   the counts, and how many of each actually ran the processor (#138 said 43 tests never do).

## D5

**An assert that fires once it is live.** This is any `AssertionError` in D4.2-4 that the base did not have. Enter
diagnosis mode: give the mechanism, the origin, the causal chain and what was ruled out. Then run the model on the
oracle under `-ea` (`JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk... tools/oracle/run.sh <out> <file.elkt>`).

- **The JVM fires at the same Java line.** That is ELK behaviour: R2, so file one `knowvah/elk` issue to the fork-issue
  standard (search first). Those rows keep #127's whole-layout rule through a named, commented id set in the runner
  (the landed behaviour, so no expected value changes). Journal the ids.
- **The JVM does not fire.** That is a port defect. Do not fix it in this mission, because the site is outside the
  write-set. File one `follow-up` (`cause:translation-gap`) with the artifact. Those rows keep the whole-layout rule as
  above, and the follow-up names the id set to remove after the fix.
- The same construct at several sites gives one issue that lists every site, not one issue per site.

## D6

**New tests (TDD, written before the helper), in `unsized-end-labels.test.ts`, as new `it`s only.** Fixture: the
vendored `test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_down_up.elkt`. It fires at `:377`
in its default direction (dev-assert-restore journal, T6). Load it the way `layered-labels-sweep.ts` loads a model.

1. **Precondition.** A plain layout with `withAssertions(true, …)` throws `AssertionError`
   (`src/java/lang/AssertionError.ts`). Pin it.
2. **`layoutWithEndLabelRule`** under assertions on lays the fixture out without throwing. A probe listener on the same
   controller, added after the rule's, records `assertionsEnabled()` at each `layoutProcessorReady`. It reads `false`
   only for `EndLabelPreprocessor`, and `true` for every other processor (at least one). The probe needs
   `withEndLabelProcessorRule` with a caller-made controller. Afterwards the switch reads `true`.
3. **Off mode.** Under `withAssertions(false, …)` the switch stays `false` after `EndLabelPreprocessor` finishes. The
   listener restores the saved value; it does not force it to `true`.
4. **A throw inside the processor.** Call the listener's `layoutProcessorReady` with an `EndLabelPreprocessor`, then
   throw from the body. After `withEndLabelProcessorRule` the switch equals its value on entry.
5. **Unselected root.** A sized end label leaves the switch untouched at `EndLabelPreprocessor` (the probe reads
   `true`), and no listener is added.
6. **The listener ignores other processors.** Ready/finished with another processor leaves the switch as it was.

## D7

**Landing.** One squashed commit on the base, as the README's Landing section gives it. Also:

- comment on #138 with the D4 counts and the D5 outcomes;
- leave #138 open, because it closes when the branch merges (`Refs:`, not `Closes`);
- run no label swap at execution, since the planner already set `queue:planned`.

## Auto-confirmed (unattended)

**D1, the option.** #138 recommends "2 if the lost assert coverage matters, else 1".

- **Evidence that it matters:** two missions have spent effort to get asserts checked. #127 (dev-assert-restore) put
  138 restored asserts back, and #137 (parity-worker-asserts) added a corpus run with assertions on. The second's
  summary records that the rule leaves 587 corpus rows with no assert checked (`docs/architecture/parity-dashboard.md:94`).
- **Evidence that option 2 is feasible without touching `src/`:** `TestController` (ported Java,
  `src/core/testing/TestController.ts`) fires ready/finished around every layered processor. That holds in the flat
  loop (`ElkLayered.ts:416`), in the hierarchical loop (`:205`) and in `layoutTest` (`:479`). `runRow` already uses
  one.
- **Evidence that the risk is low:** the suite has run with assertions on since `553aaf72` (2026-11-19). These 572 tests
  ran with every other assert live until `ff25872d` (2026-11-20) restored `:377` and the rule.
- **Rejected, option 1 (keep):** it is simpler, but it keeps the loss #138 measures. The narrowing costs one listener.
- **Rejected, option 3 (a label-cell predicate):** it is exact, but needs a hook in `src/` or a dry run. Planning
  rejected it at dev-assert-restore D2, and nothing new changes that.

**D2, keep the old helper.** Rejected: changing `withEndLabelRule`'s semantics in place. Its first test asserts that the
whole body sees `false`, so that change would edit an expected value (AD-13 STOP). Rejected: deleting it. It still has
a caller under D3 (the one prefix entry), and deleting tests is a STOP.

**D3, no controller for unselected models.** Rejected: always passing a controller. It is harmless in theory, but it
would widen D4.1's equality claim to every model for no gain.

**D5, the whole-layout fallback per row.** Rejected: widening the listener to the firing processor. That would invent
scope beyond #127's rule, with no ruling. Rejected: halting. One firing row is a part of the work, not all of it
(queue policy).

**Reversibility.** The change is test harness only, and a revert of one commit undoes it. Nothing is irreversible, and
no published API or data contract changes.
