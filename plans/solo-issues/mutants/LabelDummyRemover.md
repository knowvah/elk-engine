<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `LabelDummyRemover`

56 mutants: 53 killed before #194, 3 more by its new tests and rows, 0 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `LabelDummyRemover.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 42 | `` delete `monitor.begin('Label dummy removal', 1);` `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 2 | 42 | `` literal 1 → 2 in `monitor.begin('Label dummy removal', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummyRemo…) | killed |
| 3 | 54 | `` condition `nodeIterator.hasNext()` → false `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 4 | 57 | `` condition `node.getType() === NodeType.LABEL` → true `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 5 | 57 | `` condition `node.getType() === NodeType.LABEL` → false `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 6 | 57 | `` `node.getType() === NodeType.LABEL`: === → !== `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 7 | 60 | `` delete `this.placeLabelsOf(node, originEdge, settings);` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 8 | 63 | `` delete `originEdge.getLabels().push(...node.getProperty(InternalProperties.REP` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 9 | 68 | `` delete `LongEdgeJoiner.joinAt(node, layeredGraph.getProperty(LayeredOptions.ED` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 10 | 68 | `` `layeredGraph.getProperty(LayeredOptions.EDGE_ROUTING) === EdgeRouting.`: === → !== `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 11 | 71 | `` delete `nodeIterator.remove();` `` | killed (LabelDummyRemoverTest: LabelDummyRemoverTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 12 | 76 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummyRemo…) | killed |
| 13 | 88 | `` `node.getProperty(InternalProperties.LABEL_SIDE) === LabelSide.BELOW`: === → !== `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 14 | 94 | `` condition `labelsBelowEdge` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 15 | 94 | `` condition `labelsBelowEdge` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 16 | 95 | `` delete `currLabelPos.y += thickness + edgeLabelSpacing;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 17 | 95 | `` `currLabelPos.y += thickness + edgeLabelSpacing`: += → -= `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 18 | 95 | `` `thickness + edgeLabelSpacing`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 19 | 101 | `` `node.getSize().y + (node.isInlineEdgeLabel() ? 0 : -thickness - edgeLa`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 20 | 101 | `` condition `node.isInlineEdgeLabel()` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 21 | 101 | `` condition `node.isInlineEdgeLabel()` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 22 | 101 | `` literal 0 → 1 in `node.isInlineEdgeLabel() ? 0 : -thickness - edgeLabelSpacing` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 23 | 101 | `` `-thickness - edgeLabelSpacing`: - → + `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 24 | 107 | `` condition `layoutDirection.isVertical()` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 25 | 107 | `` condition `layoutDirection.isVertical()` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 26 | 108 | `` delete `placeLabelsForVerticalLayout(representedLabels, currLabelPos, labelLab` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 27 | 113 | `` delete `placeLabelsForHorizontalLayout(representedLabels, currLabelPos, labelL` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |

## `LabelDummyRemoverPlacement.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 28 | 26 | `` delete `label.getPosition().x = labelPos.x + (labelSpace.x - label.getSize().x` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 29 | 26 | `` `labelPos.x + (labelSpace.x - label.getSize().x) / 2.0`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 30 | 26 | `` `(labelSpace.x - label.getSize().x) / 2.0`: / → * `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 31 | 26 | `` `labelSpace.x - label.getSize().x`: - → + `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 32 | 26 | `` literal 2 → 3 in `(labelSpace.x - label.getSize().x) / 2.0` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 33 | 27 | `` delete `label.getPosition().y = labelPos.y;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 34 | 29 | `` delete `labelPos.y += label.getSize().y + labelSpacing;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 35 | 29 | `` `labelPos.y += label.getSize().y + labelSpacing`: += → -= `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 36 | 29 | `` `label.getSize().y + labelSpacing`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 37 | 52 | `` condition `mode.layoutDirection === Direction.UP` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 38 | 52 | `` condition `mode.layoutDirection === Direction.UP` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 39 | 52 | `` `mode.layoutDirection === Direction.UP`: === → !== `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 40 | 55 | `` delete `label.getPosition().x = labelPos.x;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 41 | 57 | `` condition `inline` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 42 | 57 | `` condition `inline` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 43 | 58 | `` delete `label.getPosition().y = labelPos.y + (labelSpace.y - label.getSize().y` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 44 | 58 | `` `labelPos.y + (labelSpace.y - label.getSize().y) / 2`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 45 | 58 | `` `(labelSpace.y - label.getSize().y) / 2`: / → * `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 46 | 58 | `` `labelSpace.y - label.getSize().y`: - → + `` | killed (Issue471Test: Issue471Test testEdgeLabelAlignment [graphFile(labels/tickets/layered/471_v…) | = | killed |
| 47 | 58 | `` literal 2 → 3 in `(labelSpace.y - label.getSize().y) / 2` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 48 | 59 | `` condition `mode.leftAligned` → true `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays models/edge_label_placement-la…) | = | killed |
| 49 | 59 | `` condition `mode.leftAligned` → false `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 50 | 60 | `` delete `label.getPosition().y = labelPos.y;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 51 | 62 | `` delete `label.getPosition().y = labelPos.y + labelSpace.y - label.getSize().y;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 52 | 62 | `` `labelPos.y + labelSpace.y - label.getSize().y`: - → + `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 53 | 62 | `` `labelPos.y + labelSpace.y`: + → - `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 54 | 65 | `` delete `labelPos.x += label.getSize().x + labelSpacing;` `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 55 | 65 | `` `labelPos.x += label.getSize().x + labelSpacing`: += → -= `` | killed (LabelDummyRemover: LabelDummyRemover (oracle rows) replays scenarios/LabelDummyRemover/ce…) | = | killed |
| 56 | 65 | `` `label.getSize().x + labelSpacing`: + → - `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/1) | killed |
