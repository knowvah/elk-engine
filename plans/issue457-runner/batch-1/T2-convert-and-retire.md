<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: move `Issue457Test` to the runner and retire the harness

**Owner:** orchestrator. **Budget:** 25 min. Decisions [D2](../decisions.md#d2), [D3](../decisions.md#d3),
[D4](../decisions.md#d4), [D5](../decisions.md#d5).

## Write-set

- `src/core/issues/Issue457Test.test.ts` (modify)
- `test/helpers/layout-test-runner.test.ts` (append three `it`s to the `layout test runner` describe)
- `test/helpers/elkt-layout-harness.ts`, `test/helpers/elkt-layout-harness.test.ts` (delete)
- `docs/architecture/core-engine.md` (§7.2 harness bullet, `:282-286`)
- this mission's journal

## Read-set

- `$ELK_SOURCE_DIR/test/org.eclipse.elk.core.test/src/org/eclipse/elk/core/issues/Issue457Test.java`
- `src/core/issues/Issue489Test.test.ts` (the shape), `test/helpers/elkt-layout-harness.test.ts` (the literals)
- `test/helpers/layout-test-runner.ts:90-100` (spec), `:286-300` (`realize`), `:445-468` (`buildLayoutTests`)
- `test/golden/inputs/tickets/core/489_paddingAndMinSize_Small.elkt` (`N1` with child `N2`, no edges, no labels)

## Steps

1. Record per-file test counts and titles: `npx vitest run src/core/issues test/helpers/elkt-layout-harness.test.ts
   test/helpers/layout-test-runner.test.ts --reporter=verbose` (journal).
2. Convert `Issue457Test.test.ts` (D2). Diff the old and new files: every `expect` line appears unchanged.
3. Append the three D3 cases to `layout-test-runner.test.ts`, importing `BoxLayouterOptions`. Use `buildLayoutTests`
   with no `deps` argument (real engine) and `env` `{}` so the vendored inputs and the AWT measurer apply. Case 1's
   configurator pushes `getIdentifier()` and `String(getWidth())` of child 0; the check asserts width `100` and child
   x `5`; then assert the recorded array `['N1', '0']` after running the cases. Journal that case 2's edge loop is
   vacuous on this model.
4. Run the scoped suites (README § Quality gates), in the default mode and with `ELK_TEST_TEXT_MEASURER=fixed`. A
   failure is stop 3.
5. Delete the harness and its test. `grep -rn "elkt-layout-harness\|layoutElkt"` outside `plans/` and `.agent-notes/`
   must print only the doc line you are about to change; then fix `core-engine.md` (D4).
6. `npm run typecheck`, `npx prettier --check` the changed files, `npm run complexity` (read the rows for the two
   changed test files; never trust the exit code), and rerun step 1's command (minus the deleted file). Journal the
   count deltas (D5).
7. Commit: `test(core): run issue457test on the runner and retire the harness`.

## Acceptance criteria

- Given the converted suite, when it runs, then it has one case titled `testProperLabelCoordinates [graphFile(…457…)
  configMethod(configureMinSize)]` and it passes, in both measurer modes.
- Given `git diff` of `Issue457Test.test.ts`, when inspected, then every old `expect` line is present unchanged.
- Given `layout-test-runner.test.ts`, when run, then it has three more cases than before, all passing, each asserting
  D3's literals.
- Given the tree, when grepped, then no file outside `plans/` and `.agent-notes/` names the harness.

## Observability

N/A: test code and docs only.

## Rollback

Reversible: revert the commit, which restores the harness and the old suite.
