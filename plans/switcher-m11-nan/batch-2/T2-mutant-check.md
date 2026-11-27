<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: M11 mutation check and the superseding verdict

## Context

#129 step 3: confirm the case kills M11 (`let widestLayerWidth = 0` → `-1` at `LabelDummySwitcherSpaceEfficient.ts:118`),
record the run, and mark M11 `killed` in a superseding entry; `plans/label-switcher-mutants/mutants.md` is
append-only.

## Write-set

`plans/label-switcher-mutants/mutants.md` (append one section), `plans/label-switcher-mutants/decision-journal.md`
(append one row), this mission's journal. Scratch only under `$TMPDIR/m11-mutant/` (not committed).

## Read-set

[decisions.md](../decisions.md) D5-D6; `plans/label-switcher-mutants/decisions.md` D2-D3; the M11 row and
`## Result (T3, 2026-11-19)` of `plans/label-switcher-mutants/mutants.md`.

## Steps

1. Build the scratch copy per D5 and journal the command. Byte-compare the new test file and
   `LabelDummySwitcherSpaceEfficient.ts` with the worktree.
2. Unmutated: run the kill suite (D5) with the nine sweep dirs off. All pass, and the new file is in the run; journal
   the totals. A failure is stop 2.
3. Apply M11 by exact-string replacement (must match once; fail loudly otherwise), rerun, journal the totals and every
   failing case name. Expected: the new case fails; any other failing case is a finding to journal (no existing case
   failed under M11 at #48). If nothing fails, stop 4.
4. Restore the file and `cmp` it with the worktree; journal the result.
5. Optional (push-forward): repeat step 3 with the stub's `java:544` update removed, to show D3's claim that M11 then
   survives. Restore and `cmp` after.
6. Append to `plans/label-switcher-mutants/mutants.md` a section `## Supersedes M11 (#129, <date>)`: M11's new
   `after` (the failing case name) and verdict **killed**, the scratch summary, the new totals (29 mutants: **27
   killed, 2 equivalent (M1, M5), 0 open**), and one sentence that the row's "no row can carry it" still holds and the
   kill comes from a direct case with a Java-derived expected value (#123, option 3). Edit no earlier line.
7. Append one `ruling` row to `plans/label-switcher-mutants/decision-journal.md`: #123 ruled option 3 (2026-11-20),
   M11 killed by the direct case of #129, see `plans/switcher-m11-nan/decision-journal.md`.
8. `npx prettier --check` the two plans files; `git diff <base> -- plans/label-switcher-mutants` shows only appended
   lines (`git diff --numstat`: 0 deleted). Commit: `git -c commit.gpgsign=false commit -m "docs(plans): mark m11 of
   the space-efficient switcher killed"`.

## Acceptance criteria

- Given the scratch copy unmutated, when the kill suite runs, then every case passes, including the new one.
- Given M11 applied, when the kill suite runs, then the new case fails; the failing names are journaled.
- Given the restored scratch file, then `cmp` with the worktree is silent, and the worktree's `src/` was never
  mutated.
- Given `plans/label-switcher-mutants/`, then `git diff --numstat <base>` shows 0 deleted lines in both files.

## Observability

N/A: a scratch test run.

## Rollback

Reversible: revert the appended lines.
