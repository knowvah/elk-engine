// SPDX-License-Identifier: EPL-2.0
// Direct case of the space-efficient label dummy switcher on NaN label widths (issue #129; the ruling on #123, option
// 3). It pins the initial `widestLayerWidth = 0` of `findPotentiallyWidestLayer` (`LabelDummySwitcher.java:489`), the
// one mutant issue #48 left open (M11 of `plans/label-switcher-mutants/mutants.md`: `0` → `-1`).
//
// Unlike the sibling `LabelDummySwitcherSites.test.ts`, the expected value here is NOT copied from a recorded row: it
// is derived by hand from the Java source (`LabelDummySwitcher.java:407-549` at the pin), before the port ran
// (AD-13). No recorder can carry this state, because every recorder refuses a NaN in a recorded value (#123). The
// input is the state #123's oracle probe printed at the switcher's entry (`direction=DOWN`, `spacing.labelLabel=NaN`,
// so `LabelDummyInserter.java:95,111` makes every label dummy NaN wide): two NaN-wide label dummies, `le3` with the
// layer range [1, 1] and `le4` with [1, 2], every layer width 0. The probe's result on the oracle is the same as the
// derived one: `[NaN, 1, 1] → 1`, `[NaN, 1, 2] → 1`.
//
// The trace, from the Java:
//   1. `performTrivialAssignments` (`:429-444`): `le3` has one valid layer, so `assignLayer(le3, 1)` (`:433-435`), and
//      `assignLayer` makes `layerWidths[1] = Math.max(0, NaN) = NaN` (`:544`).
//   2. `le4`: `assignToWiderLayer` (`:452-468`) tests `0 >= NaN` on layers 1 and 2, both false; `le4` is not trivial.
//   3. `findPotentiallyWidestLayer([le4], 0)` (`:480-523`) starts at `widestLayerIndex = 1`, `widestLayerWidth = 0`.
//      Layer 1: `NaN <= NaN` is false (`:493`); the potential width is `layerWidths[1]` = NaN; `NaN > 0` is false
//      (`:516`). Layer 2: `NaN <= 0` is false; the potential width is `layerWidths[2]` = 0; `0 > 0` is false.
//      It returns 1, so `assignLayer(le4, 1)`.
// Correction to #129's trace: layer 2's potential width is 0, not NaN. `Math.max` runs only when an unassigned label
// after the current one covers the layer (`:502-513`), and `le3` was already assigned in the trivial pass. The
// expected calls are the same either way, and the kill of M11 depends on exactly this 0.
import { describe, expect, it } from 'vitest';
import { TestGraphCreator } from '../../../../test/helpers/TestGraphCreator.js';
import { LLabel } from '../graph/LLabel.js';
import type { LNode } from '../graph/LNode.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import type { Layer } from '../graph/Layer.js';
import { CenterEdgeLabelPlacementStrategy } from '../options/CenterEdgeLabelPlacementStrategy.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { LabelDummySwitcherLabelDummyInfo } from './LabelDummySwitcherLabelDummyInfo.js';
import { computeSpaceEfficientAssignment } from './LabelDummySwitcherSpaceEfficient.js';

type AssignLayerCall = readonly [info: LabelDummySwitcherLabelDummyInfo, targetLayerIndex: number];

/** A NaN-wide label dummy in `layer` that represents one label with no placement-strategy override. */
function addLabelDummy(creator: TestGraphCreator, layer: Layer, text: string): LNode {
  const labelDummy = creator.addNodeToLayer(layer);
  labelDummy.setType(NodeType.LABEL);
  labelDummy.getSize().x = Number.NaN;
  // The info constructor iterates this property (`LabelDummySwitcher.java:688`), and it has no default.
  labelDummy.setProperty(InternalProperties.REPRESENTED_LABELS, [new LLabel(text)]);
  return labelDummy;
}

/**
 * The probe's state on real graph objects: four layers of width 0 (ids 0-3) and two long edges,
 * `a → le3 → b` (label range [1, 1]) and `c → le4 → d → e` with `d` a long-edge dummy (label range [1, 2]).
 */
function nanWidthsState(): { le3: LabelDummySwitcherLabelDummyInfo; le4: LabelDummySwitcherLabelDummyInfo } {
  const creator = new TestGraphCreator();
  const [layer0, layer1, layer2, layer3] = creator.makeLayers(4) as [Layer, Layer, Layer, Layer];

  const a = creator.addNodeToLayer(layer0);
  const le3Dummy = addLabelDummy(creator, layer1, 'le3');
  const b = creator.addNodeToLayer(layer2);
  creator.eastWestEdgeFromTo(a, le3Dummy);
  creator.eastWestEdgeFromTo(le3Dummy, b);

  const c = creator.addNodeToLayer(layer0);
  const le4Dummy = addLabelDummy(creator, layer1, 'le4');
  const d = creator.addNodeToLayer(layer2);
  creator.setAsLongEdgeDummy(d);
  const e = creator.addNodeToLayer(layer3);
  creator.eastWestEdgeFromTo(c, le4Dummy);
  creator.eastWestEdgeFromTo(le4Dummy, d);
  creator.eastWestEdgeFromTo(d, e);

  // Layer ids 0-3, as `assignIdsToLayers` (`LabelDummySwitcher.java:149-154`) assigns them before it builds the infos.
  creator.setUpIds();

  return {
    le3: new LabelDummySwitcherLabelDummyInfo(le3Dummy, CenterEdgeLabelPlacementStrategy.SPACE_EFFICIENT_LAYER),
    le4: new LabelDummySwitcherLabelDummyInfo(le4Dummy, CenterEdgeLabelPlacementStrategy.SPACE_EFFICIENT_LAYER),
  };
}

/**
 * Runs the assignment on `[le3, le4]` with every layer width 0. The injected `assignLayer` records each call and, as
 * the facade's does, updates the width of the dummy's new layer (`LabelDummySwitcher.java:544`:
 * `layerWidths[newLayerId] = Math.max(layerWidths[newLayerId], width)`). After the facade's swap (`:536-539`) the
 * dummy's layer id is `targetLayerIndex`, so the stub indexes by that. The stub needs this update: it is `le3`'s
 * assignment that turns `layerWidths[1]` into NaN, and a stub that only recorded the calls would leave it at 0, where
 * `NaN <= 0` and `0 > 0` give the same answer for every initial `widestLayerWidth`.
 */
function runOnNanWidths(): {
  le3: LabelDummySwitcherLabelDummyInfo;
  le4: LabelDummySwitcherLabelDummyInfo;
  calls: AssignLayerCall[];
  layerWidths: number[];
} {
  const { le3, le4 } = nanWidthsState();
  const layerWidths = [0, 0, 0, 0];
  const calls: AssignLayerCall[] = [];
  computeSpaceEfficientAssignment([le3, le4], layerWidths, (info, targetLayerIndex) => {
    calls.push([info, targetLayerIndex]);
    layerWidths[targetLayerIndex] = Math.max(layerWidths[targetLayerIndex]!, info.labelDummy.getSize().x);
  });
  return { le3, le4, calls, layerWidths };
}

describe('computeSpaceEfficientAssignment on NaN label widths (#129, M11 of #48)', () => {
  it('keeps a NaN-wide label on its leftmost layer when no potential width exceeds 0 (LabelDummySwitcher.java:489)', () => {
    const { le3, le4, calls } = runOnNanWidths();

    // The input of #123's probe: both label dummies NaN wide, the ranges derived by the info constructor
    // (LabelDummySwitcher.java:665-727) from the long-edge chains.
    expect(le3.labelDummy.getSize().x).toBeNaN();
    expect(le4.labelDummy.getSize().x).toBeNaN();
    expect([le3.leftmostLayerId, le3.rightmostLayerId]).toEqual([1, 1]);
    expect([le4.leftmostLayerId, le4.rightmostLayerId]).toEqual([1, 2]);

    // Java: LabelDummySwitcher.java:433-435 (le3 → 1), :493 and :516 (le4 → 1); the oracle probe of #123 prints the
    // same: [NaN, 1, 1] → 1, [NaN, 1, 2] → 1.
    // M11 (`let widestLayerWidth = -1`, LabelDummySwitcherSpaceEfficient.ts:118) would give le4 → 2: layer 1's
    // potential width NaN passes no comparison, and layer 2's potential width 0 passes `0 > -1` but not `0 > 0`.
    expect(calls).toHaveLength(2);
    expect(calls[0]![0]).toBe(le3);
    expect(calls[0]![1]).toBe(1);
    expect(calls[1]![0]).toBe(le4);
    expect(calls[1]![1]).toBe(1);
  });

  it('leaves the layer widths the facade would hold: NaN on layer 1 only (LabelDummySwitcher.java:544)', () => {
    // Java: Math.max(0, NaN) is NaN for le3, then Math.max(NaN, NaN) for le4; layers 0, 2 and 3 are never assigned.
    expect(runOnNanWidths().layerWidths).toEqual([0, Number.NaN, 0, 0]);
  });
});
