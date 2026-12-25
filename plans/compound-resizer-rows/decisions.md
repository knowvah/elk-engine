<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: compound-resizer-rows (issue #237)

Already decided, not reopened here: the maintainer answered #237 on 2026-12-14 with "Let's go with the recommendation". That is
option 1: change both tree checks as the tested patch does, and land the 18 rows. The issue says that a yes also covers the "all at
index 0" line of `CompoundGraphPreprocessorSections.test.ts`. R1 (counts and lists of evidence are not frozen) covers the stop count and the id list.

"The patch" is [resizer-models-rows.patch](../compound-models-rows/withheld/resizer-models-rows.patch).

## Measured at planning

2026-12-22, tree `9d8c3349`, in a scratch copy (`git archive` plus the patch); nothing committed. Oracle `8bca22f4`, patches 0001-0004.

1. **The patch still applies,** without fuzz, although 19 commits landed since it was made.
2. **Cold recording** (13 s): 585 rows `{full 355, models 97, scenarios 88, sites 45}`, 12,908,821 bytes, SHA-256
   `a59ebd7f42e7ae952f70aaac71731504d4733b8a193d7137a6fa954d7b290ce2`, the value the patch predicts. The 567 base rows are identical and
   in order; the 18 new rows are rows 434-451 (from 0), after `models/evidence/5-root-…/thickness`, before the scenarios.
3. **Suites** (`src/alg/layered`, `test/helpers`, `test/architecture`, `test/vectors`), with the patch's tests: 551 files, 25,259
   passed, 12 skipped, 0 failed. With today's versions of the two test files, those files fail exactly three tests: the two tree checks and the stop inventory.
4. **The twins test needs no change:** its lists stay as they are (27 ids at `:89`), with 580 rows run instead of 562.
5. **The two changed checks stay strict.** Each control alters one row of the ref and runs `layered-compound-replay-ref.test.ts`:

   | Control | Row | Fails |
   | --- | --- | --- |
   | nested graph dropped | `0-root-…/thickness` | level check and 2 others |
   | root graph dropped | `0-root-…/thickness` | level check, map check and 4 others |
   | map set to null | `0-root-…/thickness` | map check only |
   | map set to null | `2-root/c-…/resizerTopLevelChild` | map check only |
   | empty map added | `4-root-…/resizerTopLevelChild` | map check only ("a map on a flat level") |
   | second level added | `4-root-…/resizerTopLevelChild` | level check and 1 other |

6. **What the rows observe.** Mutants of `HierarchicalNodeResizingProcessor.ts`, `LayeredCompoundVectors.test.ts -t resizerTopLevel`. The new rows fail
   at the resizer stop and at the postprocessor stop; the landed `sites` rows fail too, so no mutant is caught by the new rows alone:

   | Mutant | New rows that fail | `sites` rows that fail |
   | --- | --- | --- |
   | `:184` EAST shift is 0 | `c` stops 2, 3; `cw` stops 2, 3 | `resizerTopLevelChild`, `resizerTopLevelWidth` |
   | `:186` SOUTH shift is 0 | `c` stops 2, 3; `ch` stops 6, 7 | `resizerTopLevelChild`, `resizerTopLevelHeight` |
   | `:161` without the x operand | `cw` stops 2, 3 | `resizerTopLevelWidth` |
   | `:161` without the y operand | `ch` stops 6, 7 | `resizerTopLevelHeight` |

7. **`models` rows by processor** (before → after): preprocessor 11 → 14, `LAYER_SWEEP` 10 → 16, resizer 44 → 47, postprocessor 11 → 14,
   two-sided greedy switch 1 → 4; one-sided greedy switch and `MEDIAN_LAYER_SWEEP` stay at 1.

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-22. None is irreversible.

### D1. All 18 rows land, with the test changes of the patch as they are

- Evidence: items 1 to 5 above.
- Rejected: write the two checks anew. The maintainer approved the tested form, and AD-13 opens the checks only as far as the ruling goes.
- Rejected: leave the level check unchanged and skip the evidence rows in it. That would check less than the approved form.

### D2. Prose that the rows make false is corrected in the files the patch touches

In the recorder header: "These are the only rows whose engine root is not the compound graph" (`LayeredCompoundVectors.java:282`) and "never after the first
stop" (`:166`). In `layered-compound-replay-ref.test.ts`: the two titles that say every `models` run starts "on the root level" and
that the map "is set after the first stop", and "The ref is 9 MB" (`:13`).

- Evidence: a run of `c` starts at `root/c`, and the flat root's stops have no map. A title or a comment is no expected value.
- Rejected: leave them. The mission itself would make them wrong.

### D3. No new assertion and no new mutant list

Item 5 answers whether the changed checks still catch a bad ref, and item 6 what the rows observe. The executor repeats a sample (T1)
and journals it.

- Rejected: commit the controls as tests. They test a check of a recorded file, and the row replays compare every field of the same trees anyway.

### D4. `plans/` history stays

The patch file, `plans/compound-models-rows/` and the existing text of `plans/layered-compound/unreached.md` are not edited. A dated section is appended to
`unreached.md`. The patch file will no longer apply; its header already says when it was to be used.

### D5. Landed as one commit of type `test`

No file of `src/` outside `*.test.ts` changes, so nothing is released for it.
