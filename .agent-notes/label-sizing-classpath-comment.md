<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: label-sizing-classpath-comment (issue #136, 2026-12-09)

Planning-time notes are in `label-sizing-classpath-comment-planning.md`. Journal:
`plans/label-sizing-classpath-comment/decision-journal.md`.

## Observation: widening the widest cell of a docs table rewrites every row

- **Context**: T2 replaced one phrase in the last cell of the `java-tests.sh exits before any class` row of
  `docs/architecture/alg-layered.md`; that cell was the table's widest in its column.
- **Finding**: `npx prettier --write` re-padded all 8 lines of the table (header, separator, 6 other rows) one column
  wider, so `git diff --stat` shows 8 changed lines for one edited phrase. `git diff -w` reduces it to the separator
  and the edited row; `git diff --word-diff` to two hunks (the separator's dashes and the phrase).
- **Impact**: when a brief's acceptance says "only the one row changed", read the diff with `-w` or `--word-diff`;
  the padding is prettier's, not a second edit.
- **Confidence**: High

## Observation: a comment-only edit to `label-sizing-vectors.sh` reproduced all three outputs

- **Context**: T1 (unedited) and T2 (edited, twice) ran the script's default, `--remeasure-awt` and `--corpus` modes
  into fresh directories, at a 1-minute load average of about 9.
- **Finding**: nine of nine outputs `cmp`-identical to their references; each mode took 2-4 s. The
  script calls `java` directly (not through `vc_run`), so the vector cache played no part.
- **Impact**: evidence for a comment edit of this script only, not for a code edit; rerun all three modes after any
  edit, as before.
- **Confidence**: High (for the edit made)
