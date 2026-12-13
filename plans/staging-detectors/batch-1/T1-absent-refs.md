<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: an absent ref fails

**Context.** [D2](../decisions.md#d2). `layered-loops.json` and `layered-compound.json` are committed. The skip machinery
from before their recording can now only hide a lost ref.

**Read.** `test/helpers/layered-loops-replay-rows.ts:1-10, 99-155`; `layered-compound-replay-rows.ts:1-16, 99-112, 212-250`;
`radial-replay-rows.ts:280-292`; the three `.test.ts` files; [assertions.md](../assertions.md).

**Write.** Those six files, the 29 importers, `docs/architecture/alg-layered-loops.md:190`.

## Steps (tests first)

1. In the three helper tests, assert the new message and that the loader throws it for an absent path:
   `<file> is absent: record it with tools/vectors/<recorder>.sh` (`layered-loops-vectors.sh`, `layered-compound-vectors.sh`,
   `radial-vectors.sh`). Retitle the cases that name T1 or T2. Watch them fail.
2. Helpers: `loopsSkipMessage` → `loopsAbsentMessage`, `compoundSkipMessage` → `compoundAbsentMessage`. Remove
   `loopsRefExists`, `compoundRefExists`, `loadLoopsRowsIfPresent`, `loadCompoundRowsIfPresent`, `describeLoops`,
   `describeCompound` and the `vitest` import. Correct the headers and the `@throws` lines.
3. Importers: `load…RowsIfPresent` → `load…Rows`; `describeLoops(` / `describeCompound(` → `describe(`;
   `describe.skipIf(!compoundRefExists())`, `describe.skipIf(!hasRef)` and `describe.skipIf(rows.length === 0)`
   (`LayeredCompoundTwins.test.ts:271`) → `describe`; remove `const hasRef`. Five files need `describe` in their `vitest`
   import: `CompoundGraph{Postprocessor,Preprocessor,PreprocessorSections}.test.ts`, `DummySelfLoopProcessor.test.ts`,
   `layered-compound-replay-ref.test.ts`. Run prettier on the changed files.
4. In the `SelfLoop{PreProcessor,PortRestorer,PostProcessor}.test.ts` headers, correct what is no longer true ("the enum arms
   keep throwing until the wiring task", "a row whose prefix names a still unported arm is skipped"). Their injection stays (D4).
5. In the doc table, pad the cell to its old width so that Prettier leaves the other rows alone.

## Acceptance

- Given `layered-loops.json` moved away (temporarily), when `SelfLoopPreProcessor.test.ts` runs, then the file fails with the
  new message. The same for `layered-compound.json` and `CompoundGraphPreprocessor.test.ts`. Both files are then restored
  and `git status` shows no change under `test/golden/refs/`.
- Given `git grep -nE 'IfPresent|describe(Loops|Compound)|(loops|compound)RefExists|SkipMessage|has not landed' -- src/alg/layered test/helpers`,
  then there is no hit.
- Given the title diff, then it shows only the retitled helper cases and one removed skipped test.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
