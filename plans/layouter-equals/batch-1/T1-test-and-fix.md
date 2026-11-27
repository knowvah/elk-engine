<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: two red tests, the `equals` fix, the guard comments

**Owner:** orchestrator. **Budget:** 20 min.

## Context

`LayoutMetaDataService.ts:139` tests category membership with `includes` (identity). The Java's `contains` uses
`LayoutAlgorithmData.equals` (ids). The port has that `equals` (`LayoutAlgorithmData.ts:172-177`), but the call site does
not use it. Diagnosis artifact: #120 § Diagnosis. Planning reproduced it on the oracle and on the port
([D1](../decisions.md#d1)).

## Read-set

- `src/core/data/LayoutMetaDataService.ts:124-143`, `src/core/data/LayoutAlgorithmData.ts:172-181`
- `src/core/data/LayoutMetaDataService.test.ts:1-75` (helpers `algorithm`, `StubProvider`, `stubAlgorithms`; the
  `unload` hooks) and `:221-248` (the registration describe)
- `test/helpers/layout-test-runner.ts:268-286`, `docs/architecture/alg-layered-compound.md:350-360`
- Java: `plugins/org.eclipse.elk.core/src/org/eclipse/elk/core/data/LayoutMetaDataService.java:482-497`,
  `LayoutAlgorithmData.java:81-92`, `test/org.eclipse.elk.alg.test/src/org/eclipse/elk/alg/test/PlainJavaInitialization.java:62-90`

## Write-set

- `src/core/data/LayoutMetaDataService.test.ts`, `src/core/data/LayoutMetaDataService.ts`
- `test/helpers/layout-test-runner.ts` (comment only), `docs/architecture/alg-layered-compound.md` (one sentence)
- this mission's journal

## Steps

1. **Red.** Append D1's two cases to `describe('LayoutMetaDataService registration')`. Import `LayeredMetaDataProvider`
   from `../../alg/layered/options/LayeredMetaDataProvider.js`. Cite the oracle lines in a comment (planning probe,
   `8bca22f4` + 0001-0004). Run `npx vitest run src/core/data/LayoutMetaDataService.test.ts`. Both new cases must fail
   on the length (2, expected 1), and every other case must pass. Journal the failure lines as `evidence`. Otherwise
   stop 1.
2. **Green.** Apply D2 at `:139`. Rerun: all cases pass. Otherwise stop 2.
3. **Comments (D3).** Rewrite the last sentence of the `registerTestAlgorithms` comment and the sentence at
   `alg-layered-compound.md:356-357`. Each provider is registered once, as `PlainJavaInitialization`'s `initialized` flag
   (`PlainJavaInitialization.java:62-90`) registers the whole list once. Keep the probe mention. Drop "issue #120" as the
   reason. Do not change code.
4. Run the README's T1 gate: typecheck, prettier on the four files, and the scoped vitest set. Journal the counts.
5. Commit: `git -c commit.gpgsign=false commit -m "fix(core): compare category layouters by java equals"`.

## Interface contracts

None. The fix keeps every signature; `LayoutCategoryData.getLayouters()` still returns the same mutable array.

## Acceptance criteria

- Given the unfixed `:139`, when the two new cases run, then each fails with layouter count 2, where 1 is expected.
- Given the fix, when a stub provider registers `t.x` twice, then `t.cat` lists one layouter, the first instance, and
  `getAlgorithmData('t.x')` returns the second.
- Given the fix, when `LayeredMetaDataProvider` is registered twice, then the layered category lists the id once, and
  that entry is not the instance the map now holds.
- Given the edit, when `git diff <base> -- test/helpers/layout-test-runner.ts` runs, then only comment lines change.

## Observability

N/A. This is library code with no runtime telemetry, and the fix adds no new observable operation.

## Rollback

Reversible: revert the one commit. No data or ref depends on it.
