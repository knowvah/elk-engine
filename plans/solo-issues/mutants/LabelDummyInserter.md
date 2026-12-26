<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `LabelDummyInserter`

57 mutants: 44 killed before #194, 7 more by its new tests and rows, 6 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `LabelDummyInserter.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 24 | `` `label.getProperty(LayeredOptions.EDGE_LABELS_PLACEMENT) === EdgeLabelP`: === → !== `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 2 | 48 | `` delete `monitor.begin('Label dummy insertions', 1);` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 3 | 48 | `` literal 1 → 2 in `monitor.begin('Label dummy insertions', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummyInse…) | killed |
| 4 | 61 | `` condition `this.edgeNeedsToBeProcessed(edge)` → true `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 5 | 61 | `` condition `this.edgeNeedsToBeProcessed(edge)` → false `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) clam…) | = | killed |
| 6 | 62 | `` delete `newDummyNodes.push(this.insertLabelDummy(layeredGraph, edge, spacings)` `` | killed (the test run breaks) | = | killed |
| 7 | 68 | `` delete `layeredGraph.getLayerlessNodes().push(...newDummyNodes);` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 8 | 70 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummyInse…) | killed |
| 9 | 88 | `` delete `this.moveCenterLabels(edge, dummySize, representedLabels, spacings);` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 10 | 92 | `` condition `layoutDirection.isVertical()` → true `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 11 | 92 | `` condition `layoutDirection.isVertical()` → false `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/1) | killed |
| 12 | 93 | `` delete `dummySize.x -= labelLabelSpacing;` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/1) | killed |
| 13 | 93 | `` `dummySize.x -= labelLabelSpacing`: -= → += `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/1) | killed |
| 14 | 94 | `` delete `dummySize.y += edgeLabelSpacing + thickness;` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 15 | 94 | `` `dummySize.y += edgeLabelSpacing + thickness`: += → -= `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 16 | 94 | `` `edgeLabelSpacing + thickness`: + → - `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 17 | 96 | `` delete `dummySize.y += edgeLabelSpacing - labelLabelSpacing + thickness;` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 18 | 96 | `` `dummySize.y += edgeLabelSpacing - labelLabelSpacing + thickness`: += → -= `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 19 | 96 | `` `edgeLabelSpacing - labelLabelSpacing + thickness`: + → - `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 20 | 96 | `` `edgeLabelSpacing - labelLabelSpacing`: - → + `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 21 | 114 | `` condition `iterator.hasNext()` → false `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 22 | 118 | `` condition `CENTER_LABEL(label)` → true `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 23 | 118 | `` condition `CENTER_LABEL(label)` → false `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 24 | 120 | `` condition `spacings.layoutDirection.isVertical()` → true `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 25 | 120 | `` condition `spacings.layoutDirection.isVertical()` → false `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 26 | 121 | `` delete `dummySize.x += label.getSize().x + spacings.labelLabelSpacing;` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 27 | 121 | `` `dummySize.x += label.getSize().x + spacings.labelLabelSpacing`: += → -= `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 28 | 121 | `` `label.getSize().x + spacings.labelLabelSpacing`: + → - `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/1; 2 cases) | killed |
| 29 | 122 | `` delete `dummySize.y = Math.max(dummySize.y, label.getSize().y);` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 30 | 122 | `` `Math.max(dummySize.y, label.getSize().y)`: max → min `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 31 | 124 | `` delete `dummySize.x = Math.max(dummySize.x, label.getSize().x);` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 32 | 124 | `` `Math.max(dummySize.x, label.getSize().x)`: max → min `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 33 | 125 | `` delete `dummySize.y += label.getSize().y + spacings.labelLabelSpacing;` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 34 | 125 | `` `dummySize.y += label.getSize().y + spacings.labelLabelSpacing`: += → -= `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 35 | 125 | `` `label.getSize().y + spacings.labelLabelSpacing`: + → - `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 36 | 129 | `` delete `representedLabels.push(label);` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 37 | 130 | `` delete `iterator.remove();` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 38 | 142 | `` `edge.getSource()!.getNode() !== edge.getTarget()!.getNode() && edge.ge`: drop `edge.getSource()!.getNode() !== edge.getTarget()!… `` | survived | survived | equivalent, P1 |
| 39 | 142 | `` `edge.getSource()!.getNode() !== edge.getTarget()!.getNode() && edge.ge`: drop `edge.getLabels().some(CENTER_LABEL)` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 40 | 142 | `` `edge.getSource()!.getNode() !== edge.getTarget()!.getNode()`: !== → === `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) clam…) | = | killed |
| 41 | 152 | `` condition `thickness < 0` → true `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 42 | 152 | `` condition `thickness < 0` → false `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 43 | 152 | `` `thickness < 0`: < → <= `` | survived | survived | equivalent, P2 |
| 44 | 152 | `` literal 0 → 1 in `thickness < 0` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummyInserter/mutants/2) | killed |
| 45 | 153 | `` delete `thickness = 0;` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) size…) | = | killed |
| 46 | 153 | `` literal 0 → 1 in `thickness = 0` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) clam…) | = | killed |
| 47 | 154 | `` delete `edge.setProperty(LayeredOptions.EDGE_THICKNESS, thickness);` `` | survived | survived | equivalent, P3 |
| 48 | 172 | `` delete `dummyNode.setType(NodeType.LABEL);` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 49 | 174 | `` delete `dummyNode.setProperty(InternalProperties.ORIGIN, edge);` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 50 | 175 | `` delete `dummyNode.setProperty(InternalProperties.REPRESENTED_LABELS, represent` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 51 | 176 | `` delete `dummyNode.setProperty(LayeredOptions.PORT_CONSTRAINTS, PortConstraints` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 52 | 177 | `` delete `dummyNode.setProperty(InternalProperties.LONG_EDGE_SOURCE, edge.getSou` `` | survived | survived | equivalent, P4 |
| 53 | 178 | `` delete `dummyNode.setProperty(InternalProperties.LONG_EDGE_TARGET, edge.getTar` `` | survived | survived | equivalent, P4 |
| 54 | 181 | `` delete `LongEdgeSplitter.splitEdge(edge, dummyNode);` `` | killed (LabelDummyInserterSites: LabelDummyInserter (the negative edge thickness site, T17a) clam…) | = | killed |
| 55 | 184 | `` `thickness / 2`: / → * `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays scenarios/LabelDummyInserter…) | = | killed |
| 56 | 184 | `` literal 2 → 3 in `thickness / 2` `` | killed (LabelDummyInserter: LabelDummyInserter (oracle rows) replays models/ticket-905_beginLabel…) | = | killed |
| 57 | 186 | `` delete `dummyPort.getPosition().y = portPos;` `` | survived | survived | equivalent, P5 |

## Why the survivors are equivalent

- **P1** (38). No self loop is left: `SELF_LOOP_PREPROCESSOR` runs before phase 1 and hides them, this processor before phase 2.
- **P2** (43). Differs only for 0, which is then set to 0.
- **P3** (47). `LongEdgeSplitter.splitEdge`, called next, sets a negative thickness to 0 as well.
- **P4** (52, 53). `splitEdge` sets both ends again, from the same edge.
- **P5** (57). `splitEdge` has already placed both ports at the same height.
