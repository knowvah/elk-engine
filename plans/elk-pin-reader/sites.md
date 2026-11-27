<!-- SPDX-License-Identifier: EPL-2.0 -->

# Sites: elk-pin-reader (issue #132)

From the planning grep at `a79afc5e` (`grep -rn "ELK_COMMIT" tools test --include=*.ts`). Line numbers are at that
base; the executor rereads each site before editing. A grep hit not listed here is added as `A8+`/`B14+`/`C5+`/`D`
and journaled (push-forward).

## A. Tools and the importers of `readPinnedCommit` (T1)

| Row | Site | Today | After |
| --- | ---- | ----- | ----- |
| A1 | `tools/bundle-deps.ts:24`, `139-142`, `174` | defines `PINNED_COMMIT_RELATIVE` and `readPinnedCommit(repoRoot = REPO_ROOT)`; main calls `readPinnedCommit()` | both removed; imports `readPinnedCommit` from `./elk-pin.js`; main passes `REPO_ROOT` |
| A2 | `tools/corpus/census.ts:48`, `278` | defines `ELK_COMMIT_RELATIVE`; reads inline with `repoRoot()` | constant removed; `readPinnedCommit(repoRoot())` |
| A3 | `tools/corpus/ts-layout-compare.ts:12`, `156-159`, `179` | private `readElkCommit(root)` | deleted; `readPinnedCommit(root)` |
| A4 | `tools/corpus/sweep.ts:15`, `459` | inline read with `ELK_COMMIT_RELATIVE` | `readPinnedCommit(root)` |
| A5 | `tools/corpus/parity-report.ts:12`, `327` | inline read | `readPinnedCommit(root)` |
| A6 | `tools/corpus/ts-layout-pipeline.ts:44`, `112` | inline read | `readPinnedCommit(root)` |
| A7 | `test/architecture/module-boundaries.fitness.test.ts:14,349`; `test/melk/sync-sources.test.ts:9,15`; `test/architecture/bundle-deps.test.ts:14,118` | import `readPinnedCommit` from `tools/bundle-deps.js` (first two call it with no argument) | import from `tools/elk-pin.js`; no-argument calls pass `REPO_ROOT` |

## B. Tests that read the real pin (T2)

Each replaces its path constant (`ELK_COMMIT_FILE` or inline `path.join(…, 'tools', 'oracle', 'ELK_COMMIT')`) and the
inline `readFileSync(…).trim()` with `readPinnedCommit(<the root the file already uses>)`. A path constant that becomes
unused is removed.

| Row | Site |
| --- | ---- |
| B1 | `test/golden/tree-goldens.test.ts:31`, `88` |
| B2 | `test/golden/algorithm-refs.test.ts:17`, `252` |
| B3 | `test/golden/oracle-refs.test.ts:11`, `159` |
| B4 | `test/golden/force-disco-goldens.test.ts:42`, `172` |
| B5 | `test/golden/layered-hierarchy-goldens.test.ts:26`, `118` |
| B6 | `test/golden/packing-goldens.test.ts:39`, `124` |
| B7 | `test/docs/examples.test.ts:41`, `126` |
| B8 | `test/corpus/elkt-sweep.test.ts:88` |
| B9 | `test/corpus/elkj-sweep.test.ts:105` |
| B10 | `test/corpus/census.test.ts:251` |
| B11 | `test/corpus/dot-export-sweep.test.ts:94` |
| B12 | `test/melk/sources.test.ts:45` (reads through `SOURCES_DIR/../../oracle/ELK_COMMIT`; same file) |
| B13 | `test/architecture/elk-pin.fitness.test.ts:23` (`PIN_FILE`, also the `PIN_HOLDERS` key) and `114` (the read) |

## C. Tests that write a fixture pin (T1 for C1, T2 for the rest)

| Row | Site | After |
| --- | ---- | ----- |
| C1 | `test/architecture/bundle-deps.test.ts:25` (`PIN_FILE = path.join('tools','oracle','ELK_COMMIT')`) | `PINNED_COMMIT_RELATIVE` (same relative path; `path.join` on POSIX gives the same string) |
| C2 | `test/corpus/ts-layout-compare.test.ts:526-527` | write to `path.join(dirs.root, PINNED_COMMIT_RELATIVE)`; the `mkdir` may use its `path.dirname` |
| C3 | `test/corpus/ts-layout-shards.test.ts:94`, `97` | as C2 |
| C4 | `test/architecture/elk-pin.fitness.test.ts:152`, `157` (self-test map key and allowed set) | the file's `PIN_FILE` (now the imported constant) |

## D. Kept, journaled with the reason

| Row | Site | Reason |
| --- | ---- | ------ |
| D1 | `test/architecture/spdx-header.fitness.test.ts:79` | a sample extension-less path for the SPDX classifier; not a read of the pin |
| D2 | `test/docs/elk-upgrade-runbook.test.ts:114` | prose inside a Markdown fixture string |
| D3 | `test/corpus/parity-report.test.ts:20`, `test/corpus/parity-report-ts.test.ts:27` | a synthetic sha named `ELK_COMMIT`, not the path |
| D4 | titles and comments: `bundle-deps.test.ts:115`, `module-boundaries.fitness.test.ts:346,348`, `elk-pin.fitness.test.ts:4,117`, `melk/sources.test.ts:44`, `bundle-deps.ts:139` (moves with the JSDoc) | AD-13 freezes titles; comments still describe the file correctly |
| D5 | `test/architecture/elk-pin.fitness.test.ts:153-154` (added in execution, 2026-11-27) | fixture strings of synthetic Java source that declare a constant named `ELK_COMMIT`; not the path, not a read |
