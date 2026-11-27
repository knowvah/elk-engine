<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: switcher-m11-nan (issue #129, 2026-11-26)

The planning note is `switcher-m11-nan-planning.md`; its three observations held as written (the last one, Medium at
planning, is now confirmed by the run: the info constructor needs `REPRESENTED_LABELS` and one incoming and one
outgoing edge per chain). Journal: `plans/switcher-m11-nan/decision-journal.md`.

## Observation: a record-only stub of `assignLayer` hides M11, shown by a run

- **Context**: T2, the optional scratch run for decision D3.
- **Finding**: With the stub's `LabelDummySwitcher.java:544` line removed, the calls case passes under M11
  (`widestLayerWidth = -1`): `layerWidths[1]` stays 0, and both variants send `le4` to layer 1. With the line, M11
  sends `le4` to layer 2 and the case fails (`expected 2 to be 1`).
- **Impact**: A direct test of a function that takes a facade's method injected must reproduce the state that method
  writes, or mutants of the code that reads that state survive. Check with a mutated scratch copy, not by reading.
- **Confidence**: High (run)

## Observation: `@see <X>.java:<line>` anchors are not all the declaration's line

- **Context**: T1, checking each Java line the new test cites against the pinned file.
- **Finding**: In `LabelDummySwitcher.ts`, `LabelDummySwitcherSpaceEfficient.ts` and
  `LabelDummySwitcherLabelDummyInfo.ts` 10 of 18 anchors are off: nine land 1 to 4 lines inside the right method, and
  `LabelDummySwitcher.ts:217` (`assignLayer`) cites `:518` for `:533`, a line of another method. The Java
  file is identical at all three pins the port has used, so this is not pin drift. The brief and #129 inherited some
  of these numbers (`:484`, `:668`). A heuristic scan of `src/` bounds the class at about 56-94 anchors (#196).
- **Impact**: Do not copy a Java line from a port comment, a brief or an issue into a test or a document. Extract the
  pinned file (`git -C ~/git/knowvah/elk show <pin>:<path>`) and `grep -n` the construct.
- **Confidence**: High for the 18 anchors read by hand; Low for the scan's totals (not checked row by row)

## Observation: `toEqual` compares NaN as equal inside an array

- **Context**: T1 and T2, asserting `[0, NaN, 0, 0]`.
- **Finding**: vitest's `toEqual` treats `NaN` as equal to `NaN` inside arrays, and prints `+0` for a positive zero in
  the failure diff (`expected [ +0, NaN, NaN, +0 ] to deeply equal [ +0, NaN, +0, +0 ]`).
- **Impact**: A NaN-bearing expected array needs no custom `Object.is` loop in a unit test.
- **Confidence**: High (run)
