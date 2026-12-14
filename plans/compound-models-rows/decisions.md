<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: compound-models-rows (issue #165)

"R1" here, in the README and in the journal is the queue's standing ruling that counts and lists of evidence are not frozen: the AD-13 amendment
in [plans/elk-engine-skeleton/decisions.md](../elk-engine-skeleton/decisions.md).

## Measured at planning

2026-12-14, tree `eaf1c155`, in a scratch copy; nothing committed. Every recording ran cold on the oracle (`8bca22f4`, patches 0001-0004).

1. **All 24 rows.** 585 rows, 12,908,821 bytes, SHA-256 `a59ebd7f42e7ae952f70aaac71731504d4733b8a193d7137a6fa954d7b290ce2`; the 561 base rows are
   byte-identical and in order. Every row replays at the AD-4 bar. `src/alg/layered`, `test/helpers`, `test/architecture` and `test/vectors`: 4 tests fail.

   | Test                                                                                               | Fails for                                         | Kind                                  |
   | -------------------------------------------------------------------------------------------------- | ------------------------------------------------- | ------------------------------------- |
   | `CompoundGraphPreprocessorSections.test.ts:111-114`, ten stops, all at index 0                     | every run (count); `resizerTopLevelAxes` (index 4) | ruled on #165                         |
   | `LayeredCompoundTwins.test.ts`, `DIFFERING_ROWS['post crossHierarchyMap.keySet() (:89)']`          | `models/evidence/5-root-CompoundGraphPostprocessor/thickness` | list of evidence (R1)      |
   | `layered-compound-replay-ref.test.ts:150-171`, the tree of a row holds every imported level        | the 18 resizer rows                               | a fact about the trees: **not ruled** |
   | `layered-compound-replay-ref.test.ts:365-379`, `crossHierarchyMap` is never null                   | the 6 stops of the flat root in the resizer runs  | a fact about the trees: **not ruled** |

   **Mechanism of the last two.** In a resizer run the engine root is a flat graph over compound nodes, so the engine makes one layered run per
   level. The tree of a stop holds the levels of its own run only (`root/c`, or `root`), and a flat run has no `CompoundGraphPreprocessor`, which is what
   sets the map (`CompoundGraphPreprocessor.java:116`). Both checks assume that the engine root is the compound graph. The port equals the oracle.

2. **The six `thickness` rows alone** (the state T1 should reach). 567 rows `{full 355, models 79, scenarios 88, sites 45}`, 12,772,159 bytes, SHA-256
   `0532fe95b55cb24eb4458b598d0625b830d53a7a71b233746d70885e1821ac20`; base rows byte-identical and in order; the new rows are rows 428-433 (from 0), between the
   `ptolemy-clockdrifthierarchy` rows and the scenarios. With the count at 11 and the one twins id, the same four directories are green
   (524 files, 25,068 passed, 13 skipped).
3. **What the rows show.** At stops 0 to 4 the dummy edges `g1/e0` and `g2/e0` carry `edge.thickness` 3.0, the larger of 1 and 3. With `Math.max` →
   `Math.min` in `CompoundGraphPreprocessorDummies.ts:171`, `LayeredCompoundVectors.test.ts` fails on exactly these five rows and on
   `sites/CompoundGraphPreprocessor/mergedThickness`, until now the only row that caught it.
4. **The 18 rows can land** with the changes in [withheld/resizer-models-rows.patch](withheld/resizer-models-rows.patch). The level check then derives the levels from the
   tree's own top level, and the map check becomes "set exactly when the top level is a compound level". Both stay strict, and no
   existing row gets another expectation. With it, `src/alg/layered/compound`, the `LayeredCompound*` suites and their helpers are green (920 tests).
   The oracle has the EAST dummy at (288, 18) and the SOUTH dummy at (98, 238) at the resizer stop of `c`, as #60 predicted.

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-14. Each lists what it rejected and the evidence.

### D1

**The six `thickness` rows land; the 18 resizer rows wait for a ruling.** "Change it" answers a question about one assertion, and the issue
said that no other test failed. AD-13 freezes the two structural checks: they describe recorded trees and are no count or list, so R1 does not
cover them either.

- Rejected: land all 24 and adapt the two checks, because option 1 of the issue says that the 24 rows land. The maintainer chose it without knowing of
  the two checks, and loosening an assertion on an inferred permission is what AD-13 forbids.
- Rejected: land nothing until a ruling. The six rows need nothing beyond the ruling and R1, and `queue-policy` asks to finish the rest.
- Rejected: give the resizer roots `crossingMinimization.strategy=NONE`, so that the flat root makes no stop. The map check passes then, the level check
  still fails, and the rows repeat what `sites/HierarchicalNodeResizingProcessor/resizerTopLevel*` already holds.

### D2

**The inventories.** `CompoundGraphPreprocessorSections.test.ts`: the title and `toHaveLength` go from 10 to 11. The line that says "all at index 0" stays
as it is, since it holds for the new run. `DIFFERING_ROWS['post crossHierarchyMap.keySet() (:89)']` goes from 26 to 27 ids with
`models/evidence/5-root-CompoundGraphPostprocessor/thickness`, after the ptolemy row (ref order). Basis: the ruling on #165 for the count, R1 for the list.

- Evidence: `xp` is the source port of both `e1` and `e2`, so its outgoing list follows the key order, as for `deepOutMerged` and `mergedThickness`.
- Rejected: the "index 0 only for a run whose engine root is the compound graph" wording now. No landed row needs it; it is in the withheld patch.

### D3

**Recorder code: `evidenceModelSpecs` in `LayeredCompoundVectorsFamilies.java`, right after `modelSpecs`; one call in `buildAll`
(`LayeredCompoundVectorsSites.java`).** Keep the array form of the withheld patch with its one row, the row ids (`models/evidence/…/thickness`) and the graph
byte for byte.

- Evidence: the files have 429 and 496 lines; they stay under the 500 lines at which the edit hook blocks.
- Rejected: a new helper class. CodeQL rejects a constants-only helper, and the size does not ask for one.

### D4

**The question goes to a new `needs-ruling` issue, filed by T2, with label `cause:evidence-gap`.** #165 closes with the merge.

- Rejected: keep #165 open for the rest. Its question is answered, and the commit refers to it.

### D5

**History stays; current prose changes.** `plans/compound-mutant-rows/` and the existing text of `plans/layered-compound/unreached.md` are not edited; a dated
section is appended to the latter. The pages under `docs/` are rewritten to the present state.
