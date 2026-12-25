<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: correct both comments

## Context

`BKCompactor.applyFinalCoordinates` unboxes the shift of a class. It is null when the class graph has a cycle. The mission that added the
unboxing found no layout that gets there; #148 found two.

## Task

1. **Check the claim first** (stops 3 and 4), from `packages/elk-engine`:
   `npx vitest run src/alg/layered/p4nodes/bk/BKCompactor.test.ts src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipperSites.test.ts`.
   Two titles must be there and pass: "throws with orthogonal routing too, where the Java throws at BKCompactor.java:142" and "throws at
   the same place for a wrapped graph" (three routers).
2. **Edit** the comment over the `sinkShift` constant in `BKCompactor.ts` (D1) and the block comment over the describe "BKCompactor.horizontalCompaction
   on a class that never gets a shift (java:142)" in `BKCompactor.test.ts` (D2, D3).
3. **Check:** `npx prettier --check` on both files; the command of step 1 again; `npx vitest run test/architecture` from
   `packages/elk-engine` (`repo-ts-citations.fitness.test.ts` rejects a cited line of our own TypeScript, so cite files by name).
4. **Search again** for the old claim: `git grep -nE "builds? none|no layout run is known" -- docs .agent-notes packages/elk-engine/src`.
   Journal what is left and why.
5. Commit: `docs(layered): correct the null-shift comments`. Tick the task.

## Write-set

`packages/elk-engine/src/alg/layered/p4nodes/bk/BKCompactor.ts`, `packages/elk-engine/src/alg/layered/p4nodes/bk/BKCompactor.test.ts`,
the journal.

## Read-set

[decisions.md](../decisions.md); `BKCompactor.ts`, method `applyFinalCoordinates`; the describe "AlternatingLayerUnzipper on a layer whose
nodes belong together (issue #148)" in `AlternatingLayerUnzipperSites.test.ts`; `docs/conformance.md`, the item "A class shift of
`BKCompactor` that stays null".

## Interface contracts

None.

## Acceptance criteria

- Given the edited files, when `git diff --numstat <base>` runs over them, then each has as many added as deleted lines, and every changed
  line is a comment.
- Given both test files, when they run after the edit, then the same tests pass as in step 1.
- Given the search of step 4, when it runs, then neither edited file is in its output.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
