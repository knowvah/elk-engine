<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: a label that covers both kinds of patch

## Context

`parity-report.ts` prints `oracle-build.json`'s `patches` as "Oracle seam patches". Since #111 the list holds a carried upstream fix.

## Task

Paths are relative to `packages/elk-engine/`.

1. **Tests first.** In `test/corpus/parity-report.test.ts` make D3's edit on line 125. Add one case beside it: render with
   `patches: [PATCH, <0004 file name>]` and assert the whole header line, `` - Oracle patches: `<0001…>`, `<0004…>` ``, and that
   the rendered text does not contain `seam` (the file names of these two patches do not). Run the file and journal the red run.
2. **Implement** D1 (line 240), D2 (line 250) and the JSDoc (line 52) in `tools/corpus/parity-report.ts`.
3. Run the per-task gates of the README. Make a temporary commit.

## Write-set

`tools/corpus/parity-report.ts`, `test/corpus/parity-report.test.ts`.

## Read-set

[decisions.md](../decisions.md) D1-D3; `tools/corpus/parity-report.ts:50-56`, `:230-270`; `test/corpus/parity-report.test.ts:15-130`.

## Interface contracts

Output, used by T2: the rendered header line starts `- Oracle patches: `. No exported name or signature changes.

## Acceptance criteria

- Given a patch list with a seam patch and a carried patch, when the report is rendered, then one line `- Oracle patches: …` names
  both in order, and the text nowhere says "seam".
- Given the diff of the existing test, when it is read, then exactly one line changed, in the label only.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
