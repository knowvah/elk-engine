<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: `tools/elk-pin.ts` and every tool that reads the pin

## Context

Rows A1-A7 and C1 of [sites.md](../sites.md). The module's shape is [D1](../decisions.md#d1); the boundary is
[D3](../decisions.md#d3) (same value at every site, no test change); removed symbols and the ADR line are
[D4](../decisions.md#d4).

## Write-set

`tools/elk-pin.ts` (create); `tools/bundle-deps.ts`; `tools/corpus/{census,ts-layout-compare,sweep,parity-report,
ts-layout-pipeline}.ts`; `test/architecture/module-boundaries.fitness.test.ts`, `test/melk/sync-sources.test.ts`,
`test/architecture/bundle-deps.test.ts` (imports, the two no-argument calls, C1's constant);
`docs/architecture/deferred-bundles-adr.md:108` only if D4's check finds the line reference moved; the journal.

## Read-set

The A rows' lines in sites.md; `test/corpus/corpus.ts:33-37` (`repoRoot()`); `tools/bundle-deps.ts:53` (`REPO_ROOT`);
`test/architecture/elk-pin.fitness.test.ts:1-60` (the fitness test must stay green: the new module holds the path, not
the sha).

## Steps

1. Write `tools/elk-pin.ts` as D1 gives it, with the SPDX header.
2. A1-A6: switch each tool to `readPinnedCommit(<its root>)`, delete the old constants and `readElkCommit`, drop
   imports left unused. Tools under `tools/corpus/` import `'../elk-pin.js'`.
3. A7 and C1: switch the three test files' imports to `'../../tools/elk-pin.js'`; pass `REPO_ROOT` where the call had
   no argument (`module-boundaries.fitness.test.ts` adds `REPO_ROOT` to its `bundle-deps.js` import); replace C1's
   `PIN_FILE` value with `PINNED_COMMIT_RELATIVE` (or drop `PIN_FILE` and use the constant). Titles stay.
4. D4: `grep -n "IN_SCOPE_SUFFIXES" tools/bundle-deps.ts` and the array's closing line; if not 30-49, fix the ADR's
   one reference and journal it.
5. Gates (README "Quality gates", per task) and one temporary commit
   (`git -c commit.gpgsign=false commit -m "wip(elk-pin-reader): t1"`).

## Acceptance criteria

- Given the tree after T1, when `grep -rnE "ELK_COMMIT_RELATIVE|readElkCommit" tools test --include=*.ts` runs, then it
  prints nothing, and `tools/elk-pin.ts` is the only file under `tools/` holding the string `ELK_COMMIT'`.
- Given `npx vitest run test/architecture test/melk test/corpus`, then file and test counts and skips equal the
  baseline run of the same command (taken before the first edit and journaled).
- Given `npm run typecheck` and `npx prettier --check <changed files>`, then both exit 0.
- Given `npx tsx tools/bundle-deps.ts | diff - test/architecture/bundle-deps.json` (no `--write`: the tool prints the
  table stamped with the pin), then the diff is empty, as on the base (journal both runs; it reads `$ELK_SOURCE_DIR`'s
  object store, read only).

## Observability

N/A: tooling only, no runtime behaviour.

## Rollback

Reversible: revert the commit.
