<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: tests that read or write the pin

## Context

Rows B1-B13 and C2-C4 of [sites.md](../sites.md); group D stays ([D2](../decisions.md#d2)). Same value at every site,
no title, assertion or case change ([D3](../decisions.md#d3)).

## Write-set

`test/golden/{tree-goldens,algorithm-refs,oracle-refs,force-disco-goldens,layered-hierarchy-goldens,packing-goldens}.test.ts`,
`test/docs/examples.test.ts`, `test/corpus/{elkt-sweep,elkj-sweep,census,dot-export-sweep,ts-layout-compare,
ts-layout-shards}.test.ts`, `test/melk/sources.test.ts`, `test/architecture/elk-pin.fitness.test.ts`; the journal.

## Read-set

Each site's lines in sites.md; `tools/elk-pin.ts` (from T1).

## Steps

1. B rows: `readPinnedCommit(<root the file already uses>)`, importing from `'../../tools/elk-pin.js'`. Use the root
   the file has (`ROOT`, `repoRoot()`, `root`); for B12 use `repoRoot()` from `'../corpus/corpus.js'` or a root
   derived from `import.meta.dirname` like the file's `SOURCES_DIR` (push-forward; journal which). Remove path
   constants and `readFileSync`/`path` imports left unused.
2. B13 and C4: `elk-pin.fitness.test.ts` sets `PIN_FILE = PINNED_COMMIT_RELATIVE` (keeping the local name used by
   `PIN_HOLDERS` and the messages), reads `pin` with `readPinnedCommit(root)`, and uses `PIN_FILE` for the two
   self-test literals at 152 and 157.
3. C2, C3: write the fixture pin to `path.join(dirs.root, PINNED_COMMIT_RELATIVE)`.
4. Run D2's two done-greps and journal their output. Run the touched files and compare with the baseline counts.
5. Gates (README "Quality gates", per task) and one temporary commit.

## Acceptance criteria

- Given the tree after T2, when `grep -rnE "ELK_COMMIT['\"]" tools test --include=*.ts` runs, then it prints exactly
  the `tools/elk-pin.ts` constant and `test/architecture/spdx-header.fitness.test.ts:79`.
- Given the 15 touched files, when vitest runs them, then every test passes and the counts equal their baseline counts.
- Given `git diff <base> -- test`, then no line containing `it(`, `describe(`, `expect(` changes except where an
  `expect` argument swaps an inline read for `readPinnedCommit(...)` (journal each such line).

## Observability

N/A: test code only.

## Rollback

Reversible: revert the commit.
