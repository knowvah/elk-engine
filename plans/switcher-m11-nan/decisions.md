<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: switcher-m11-nan (issue #129)

Pre-made at planning (unattended run, 2026-11-26). Each is binding for the executor; a contradiction is stop 3.
The rulings in force (R1, R2) were checked: neither applies (no count changes, no ELK defect).

## D1. The case lives in a new file, `LabelDummySwitcherSpaceEfficient.test.ts`

The case goes in a new colocated file next to `LabelDummySwitcherSpaceEfficient.ts`, testing the exported
`computeSpaceEfficientAssignment` directly. It does not go into `LabelDummySwitcherSites.test.ts`: that file's header
says every literal is copied from a recorded row and nothing is derived by hand, and this case is the opposite (#123
option 3: the expected value comes from the Java source). The header comment of the new file says so, cites #123,
#129 and #48, and names `LabelDummySwitcher.java:407-549` as the source of the expected value.

## D2. Real `LGraph` objects and the real `LabelDummySwitcherLabelDummyInfo` constructor

The input is built from real port classes, not cast stubs, so that every path the trace reads runs as in the facade:
`labelDummy.getSize().x`, `labelDummy.getGraph().getLayers()`, `layer.getSize().x` and `layer.id` in
`assignToWiderLayer` (`java:452-468`), and the layer ids the info constructor derives from the long-edge chain
(`java:668-735`).

Shape (push-forward on details, keep the ranges): an `LGraph` with four layers, ids 0-3, every layer size 0 (the
default; `mutants.md` M5 proves every layer's `size.x` is 0 when the switcher runs). Two chains:

- `a` (layer 0) → `le3` (layer 1, `NodeType.LABEL`) → `b` (layer 2): range `[1, 1]`;
- `c` (layer 0) → `le4` (layer 1, `NodeType.LABEL`) → `d` (layer 2, `NodeType.LONG_EDGE`) → `e` (layer 3): range
  `[1, 2]`.

`le3` and `le4` have `size.x = NaN` (the probe: `spacing.labelLabel=NaN` with `DOWN` makes every label dummy NaN
wide, `LabelDummyInserter.java:95,111`). Each label dummy carries `InternalProperties.REPRESENTED_LABELS` (the info
constructor iterates it; the property has no default), with no placement-strategy override. Infos are built with
`new LabelDummySwitcherLabelDummyInfo(node, CenterEdgeLabelPlacementStrategy.SPACE_EFFICIENT_LAYER)` and passed in the
order `[le3, le4]`; the test first asserts the ranges the constructor derived (`[1, 1]` and `[1, 2]`). The test may
use `TestGraphCreator` (`setAsLongEdgeDummy`, `setUpIds`) or construct the nodes directly.

## D3. The injected `assignLayer` applies `java:544` to the test's `layerWidths`

`computeSpaceEfficientAssignment` takes `assignLayer` injected; the facade's version swaps the dummy into the target
layer and then sets `layerWidths[newLayerId] = Math.max(layerWidths[newLayerId], width)` (`java:533-549`,
`LabelDummySwitcher.ts:170`). The trace depends on that update: `le3`'s assignment is what makes `layerWidths[1]` NaN.
So the test's `assignLayer` records `[info, targetLayerIndex]` and applies `java:544` to the mutable array it passed
as `layerWidths` (initially `[0, 0, 0, 0]`), with `targetLayerIndex` as the layer id: after the facade's swap
(`java:537-540`) the dummy's layer id equals `targetLayerIndex`, so this is the same value. A comment in the test
cites `java:544` and says why the stub needs it. Without the update M11 survives (both variants see potential 0 on
both layers), so a stub that only records calls cannot kill it.

## D4. The expected value, and a correction to #129's trace

Derived from `LabelDummySwitcher.java` at the pin, before any run (AD-13):

1. `performTrivialAssignments` (`:429-444`) iterates `[le3, le4]`. `le3` has `leftmost == rightmost == 1`, so
   `assignLayer(le3, 1)` (`:433-435`), and `layerWidths[1] = Math.max(0, NaN) = NaN` (`:544`).
2. `le4`: `assignToWiderLayer` (`:452-468`) tests `0 >= NaN` on layers 1 and 2, both false, so `le4` stays
   non-trivial. `nonTrivialLabels = [le4]`; the sort (`:416-417`) has one element.
3. `findPotentiallyWidestLayer([le4], 0)` (`:480-523`): `widestLayerIndex = 1`, `widestLayerWidth = 0`.
   - Layer 1: `NaN <= NaN` is false (`:493`). `potentialWidth = NaN`; no unassigned label follows index 0 (`:502`
     loops from 1 to `labelCount` 1, no iteration), so it stays NaN. `NaN > 0` is false (`:516`).
   - Layer 2: `NaN <= 0` is false. `potentialWidth = 0`, again no unassigned label. `0 > 0` is false.
   - Returns 1.
4. **Expected calls, in order: `le3 → 1`, then `le4 → 1`.** This matches #123's oracle probe (`[NaN, 1, 1] → 1`,
   `[NaN, 1, 2] → 1`) and the port check of the label-switcher-mutants journal (T2, 19:47).

Under M11 (`widestLayerWidth = -1`): layer 1 `NaN > -1` false; layer 2 `0 > -1` true, so `le4 → 2`. The case kills it.

**Correction.** #129's step 2 says layer 2's potential is NaN because "`Math.max(0, NaN)` is NaN". The Java says
otherwise: `Math.max` runs only when an unassigned label after the current one covers the layer (`:511-513`), and
`le3` was assigned in the trivial pass, so it is not in `nonTrivialLabels`. Layer 2's potential is **0**. Every value
the test asserts is unchanged by this, and the kill depends on exactly this 0 (with NaN on layer 2, M11 would also
return 1 and survive). #129 says "If the Java says otherwise, STOP and journal it"; that clause guards the expected
value, which the Java confirms, so the correction is journaled, stated in the test comment and in the comment on
#129, and the mission continues.

## D5. The mutation check runs in a scratch copy, as at #48

As `plans/label-switcher-mutants/decisions.md` D3: copy the repository to `$TMPDIR/m11-mutant/repo`
(`rsync -a --exclude .git --exclude coverage --exclude node_modules --exclude dist`, `node_modules` symlinked), run
the kill suite unmutated, apply M11 by exact-string replacement of `  let widestLayerWidth = 0;` (must match exactly
once in `LabelDummySwitcherSpaceEfficient.ts`) with `  let widestLayerWidth = -1;`, rerun, restore, and `cmp` the file
with the worktree. Kill suite: #48's D2 suite plus the new file,
`npx vitest run src/alg/layered/intermediate/LabelDummySwitcher src/alg/layered/LayeredLabelsVectors.test.ts` with
the nine sweep dirs off (the path prefix already matches the new file; confirm it is in the run). M11 is `killed`
when the new case fails; record every failing case name. The other 28 mutants are not rerun (their verdicts stand,
and the new file only adds a case). The worktree is never mutated; nothing under `$TMPDIR` is committed.

## D6. Plans files of #48 are appended, never edited

`plans/label-switcher-mutants/mutants.md` gains a section `## Supersedes M11 (#129, <date>)` with the new verdict
`killed`, the case name, the scratch log's summary and the new totals (29 mutants: 27 killed, 2 equivalent, 0 open).
The M11 row and the `## Result (T3, 2026-11-19)` section stay as they are. Its `decision-journal.md` gains one
`ruling` row at the end that names #123's ruling, #129 and this mission's journal. The README of #48 is not edited.

## Auto-confirmed (unattended)

| Decision | Chosen | Rejected, and why |
| ---- | ---- | ---- |
| D1 file | new `LabelDummySwitcherSpaceEfficient.test.ts` | `LabelDummySwitcherSites.test.ts`: its header forbids hand-derived values; `LabelDummySwitcher.test.ts`: a row-replay file of the facade |
| D2 input | real `LGraph`, real info constructor | cast stubs typed as `LabelDummySwitcherLabelDummyInfo`: bypass `assignToWiderLayer`'s layer reads and the constructor's range derivation, which the trace depends on |
| D3 stub | record and apply `java:544` | record only: M11 survives (shown in D3); the real facade's private `assignLayer`: needs `swapNodes` and the facade's state, and #123's ruling asks for a direct case on the exported function |
| D4 correction | journal, continue | halt: the Java confirms every asserted value; only a narrative step of the issue was wrong |
| D5 scope | M11 only | rerun all 29: no other verdict can change by adding a case that only kills more; costs about 6 min for nothing |
| no JVM run | #123's probe is the oracle evidence | a new probe: the ruling says no recorded row, and the probe output is already journaled (`label-switcher-mutants` T1 19:44, T2 19:47) |

Evidence: `LabelDummySwitcher.java:407-549` at `8bca22f4` (read at planning), `LabelDummySwitcherSpaceEfficient.ts`
at `4b8ea90b`, #123 (ruling of 2026-11-20 in #129's body), `plans/label-switcher-mutants/{decisions,mutants,
decision-journal}.md`.
