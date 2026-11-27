<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: switcher-m11-nan (issue #129, unattended, 2026-11-26)

## Observation: #129's trace has a wrong intermediate step

- **Context**: Rechecking #129's expected value against `LabelDummySwitcher.java:480-523` at the pin.
- **Finding**: The issue says layer 2's potential width is NaN via `Math.max(0, NaN)`. `Math.max` runs only when an
  unassigned label after the current one covers the layer (`:511-513`); `le3` is assigned in the trivial pass, so the
  potential is 0. The asserted calls (`le3 → 1`, `le4 → 1`) are unchanged, and the M11 kill depends on that 0.
- **Impact**: The executor journals the correction (D4) instead of halting; the test comment states the right trace.
- **Confidence**: High (Java source read; consistent with #123's probe and the port check of #48's T2).

## Observation: the injected assignLayer must update layerWidths

- **Context**: Designing a direct case on `computeSpaceEfficientAssignment`, which takes `assignLayer` injected.
- **Finding**: The facade's `assignLayer` writes `layerWidths` (`java:544`). A stub that only records calls leaves
  `layerWidths[1]` at 0, and then M11 and the Java both return layer 1 for `le4`: the mutant survives.
- **Impact**: Any direct test of this function that wants to tell mutants apart must mirror `java:544` in its stub.
- **Confidence**: High (traced by hand on both variants).

## Observation: REPRESENTED_LABELS has no default

- **Context**: Building `LabelDummySwitcherLabelDummyInfo` with its real constructor in a unit test.
- **Finding**: The constructor iterates `labelDummy.getProperty(InternalProperties.REPRESENTED_LABELS)`, which has no
  default (`InternalProperties.ts:85`); a hand-built label dummy must set it. The constructor also needs an incoming
  and an outgoing edge on every chain (`firstOf` in `gatherLeft/RightLongEdgeDummies`).
- **Impact**: Fixture detail for T1.
- **Confidence**: Medium (read from source; not run at planning).
