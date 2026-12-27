<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `EndLabelPreprocessor`

218 mutants: 189 killed before #194, 18 more by its new tests and rows, 11 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `EndLabelPreprocessor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 18 | `` literal 1 → 2 in `-1` `` | survived | killed (LayeredLabelsVectors: sites/EndLabelPreprocessor/mutants/1) | killed |
| 2 | 36 | `` delete `monitor.begin('End label pre-processing', 1);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 3 | 36 | `` literal 1 → 2 in `monitor.begin('End label pre-processing', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor EndLabelPrepro…) | killed |
| 4 | 45 | `` delete `this.processNode(node, edgeLabelSpacing, labelLabelSpacing, verticalLa` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 5 | 49 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor EndLabelPrepro…) | killed |
| 6 | 58 | `` literal 0 → 1 in `portIndex = 0` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 7 | 58 | `` `portIndex < portCount`: < → <= `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 8 | 60 | `` delete `port.id = portIndex;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 9 | 62 | `` delete `portLabelCells[portIndex] = this.createConfiguredLabelCell( EndLabelPr` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 10 | 70 | `` delete `placeNodeEndLabels(node, portLabelCells, labelLabelSpacing, edgeLabelS` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 11 | 75 | `` literal 0 → 1 in `index = 0` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 12 | 75 | `` `index < portLabelCells.length`: < → <= `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 13 | 77 | `` condition `cell !== null` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 14 | 77 | `` condition `cell !== null` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 15 | 77 | `` `cell !== null`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 16 | 78 | `` delete `portToLabelCellMap.set(node.getPorts()[index]!, cell);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 17 | 82 | `` condition `portToLabelCellMap.size > 0` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 18 | 82 | `` condition `portToLabelCellMap.size > 0` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 19 | 82 | `` `portToLabelCellMap.size > 0`: > → >= `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 20 | 82 | `` literal 0 → 1 in `portToLabelCellMap.size > 0` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 21 | 83 | `` delete `node.setProperty(InternalProperties.END_LABELS, portToLabelCellMap);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 22 | 86 | `` delete `this.updateNodeMargins(node, portLabelCells);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 23 | 102 | `` condition `labels === null \|\| labels.length === 0` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 24 | 102 | `` condition `labels === null \|\| labels.length === 0` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 25 | 102 | `` `labels === null \|\| labels.length === 0`: drop `labels === null` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 26 | 102 | `` `labels === null \|\| labels.length === 0`: drop `labels.length === 0` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 27 | 102 | `` `labels === null`: === → !== `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 28 | 102 | `` `labels.length === 0`: === → !== `` | killed (the test run breaks) | = | killed |
| 29 | 102 | `` literal 0 → 1 in `labels.length === 0` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 30 | 107 | `` drop ! of `!verticalLayout` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 31 | 110 | `` delete `labelCell.addLabel(LGraphAdapters.adapt(label));` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 32 | 115 | `` delete `labelCellRect.height = labelCell.getMinimumHeight();` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 33 | 116 | `` delete `labelCellRect.width = labelCell.getMinimumWidth();` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 34 | 143 | `` condition `dummyNode !== null && dummyNode !== undefined` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 35 | 143 | `` condition `dummyNode !== null && dummyNode !== undefined` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 36 | 143 | `` `dummyNode !== null && dummyNode !== undefined`: drop `dummyNode !== null` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 37 | 143 | `` `dummyNode !== null && dummyNode !== undefined`: drop `dummyNode !== undefined` `` | survived | survived | equivalent, P1 |
| 38 | 143 | `` `dummyNode !== null`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 39 | 143 | `` `dummyNode !== undefined`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 40 | 145 | `` condition `dummyPort.getProperty(InternalProperties.ORIGIN) === port` → true `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor.gatherLabels, the ports of the port d…) | killed |
| 41 | 145 | `` condition `dummyPort.getProperty(InternalProperties.ORIGIN) === port` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 42 | 145 | `` `dummyPort.getProperty(InternalProperties.ORIGIN) === port`: === → !== `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 43 | 146 | `` delete `maxEdgeThickness = Math.max(maxEdgeThickness, EndLabelPreprocessor.gat` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 44 | 146 | `` `Math.max(maxEdgeThickness, EndLabelPreprocessor.gatherPortLabels(dummy`: max → min `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 45 | 152 | `` condition `labels.length > 0` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 46 | 152 | `` condition `labels.length > 0` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 47 | 152 | `` `labels.length > 0`: > → >= `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 48 | 152 | `` literal 0 → 1 in `labels.length > 0` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 49 | 153 | `` delete `port.setProperty(InternalProperties.MAX_EDGE_THICKNESS, maxEdgeThickne` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 50 | 156 | `` condition `maxEdgeThickness !== NO_INCIDENT_EDGE_THICKNESS` → true `` | survived | killed (LayeredLabelsVectors: sites/EndLabelPreprocessor/mutants/1) | killed |
| 51 | 156 | `` condition `maxEdgeThickness !== NO_INCIDENT_EDGE_THICKNESS` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 52 | 156 | `` `maxEdgeThickness !== NO_INCIDENT_EDGE_THICKNESS`: !== → === `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 53 | 167 | `` literal 1 → 2 in `-1` `` | survived | killed (LayeredLabelsVectors: sites/EndLabelPreprocessor/mutants/1) | killed |
| 54 | 172 | `` delete `maxEdgeThickness = Math.max(maxEdgeThickness, incidentEdge.getProperty` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 55 | 172 | `` `Math.max(maxEdgeThickness, incidentEdge.getProperty(LayeredOptions.EDG`: max → min `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 56 | 175 | `` condition `incidentEdge.getSource() === port` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 57 | 175 | `` condition `incidentEdge.getSource() === port` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 58 | 175 | `` `incidentEdge.getSource() === port`: === → !== `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 59 | 176 | `` delete `EndLabelPreprocessor.collectLabels(incidentEdge, placement, labels);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 60 | 180 | `` condition `!label.hasProperty(InternalProperties.END_LABEL_EDGE)` → true `` | killed (the test run breaks) | = | killed |
| 61 | 180 | `` condition `!label.hasProperty(InternalProperties.END_LABEL_EDGE)` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 62 | 180 | `` drop ! of `!label.hasProperty(InternalProperties.END_LABEL_EDGE)` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 63 | 181 | `` delete `label.setProperty(InternalProperties.END_LABEL_EDGE, incidentEdge);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 64 | 185 | `` delete `targetList.push(...labels);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 65 | 186 | `` delete `labels.length = 0;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays scenarios/LabelSideSelec…) | = | killed |
| 66 | 186 | `` literal 0 → 1 in `labels.length = 0` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 67 | 195 | `` condition `label.getProperty(LayeredOptions.EDGE_LABELS_PLACEMENT) === placement` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 68 | 195 | `` condition `label.getProperty(LayeredOptions.EDGE_LABELS_PLACEMENT) === placement` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 69 | 195 | `` `label.getProperty(LayeredOptions.EDGE_LABELS_PLACEMENT) === placement`: === → !== `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 70 | 196 | `` delete `labels.push(label);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 71 | 217 | `` `nodeMargin.left + nodeSize.x + nodeMargin.right`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays scenarios/LabelManagemen…) | = | killed |
| 72 | 217 | `` `nodeMargin.left + nodeSize.x`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 73 | 218 | `` `nodeMargin.top + nodeSize.y + nodeMargin.bottom`: + → - `` | killed (LayeredLabelsVectors: scenarios rows scenarios/LabelManagementProcessor/center/wide/RIGHT) | = | killed |
| 74 | 218 | `` `nodeMargin.top + nodeSize.y`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 75 | 223 | `` condition `labelCell !== null` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 76 | 223 | `` condition `labelCell !== null` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 77 | 223 | `` `labelCell !== null`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 78 | 224 | `` delete `nodeMarginRectangle.union(labelCell.getCellRectangle());` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 79 | 229 | `` delete `nodeMargin.left = -nodeMarginRectangle.x;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 80 | 230 | `` delete `nodeMargin.top = -nodeMarginRectangle.y;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 81 | 231 | `` delete `nodeMargin.right = nodeMarginRectangle.width - nodeMargin.left - nodeS` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 82 | 231 | `` `nodeMarginRectangle.width - nodeMargin.left - nodeSize.x`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/ticket-905_beginL…) | = | killed |
| 83 | 231 | `` `nodeMarginRectangle.width - nodeMargin.left`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 84 | 232 | `` delete `nodeMargin.bottom = nodeMarginRectangle.height - nodeMargin.top - node` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 85 | 232 | `` `nodeMarginRectangle.height - nodeMargin.top - nodeSize.y`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 86 | 232 | `` `nodeMarginRectangle.height - nodeMargin.top`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |

## `EndLabelPreprocessorPlacement.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 87 | 34 | `` delete `devAssert(() => labelCell !== null);` `` | survived | survived | equivalent, P4 |
| 88 | 34 | `` `labelCell !== null`: !== → === `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/ticket-905_beginL…) | = | killed |
| 89 | 35 | `` delete `devAssert(() => labelCell.hasLabels());` `` | survived | survived | equivalent, P4 |
| 90 | 36 | `` literal 0 → 1 in `labelCell.getLabels()[0]` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 91 | 56 | `` empty `case PortSide.NORTH: return OverlapRemovalDirection.UP;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 92 | 58 | `` empty `case PortSide.SOUTH: return OverlapRemovalDirection.DOWN;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 93 | 60 | `` empty `case PortSide.EAST: return OverlapRemovalDirection.RIGHT;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 94 | 62 | `` empty `case PortSide.WEST: return OverlapRemovalDirection.LEFT;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 95 | 65 | `` delete `devAssert(() => false);` `` | survived | survived | equivalent, P4 |
| 96 | 65 | `` literal false → true in `() => false` `` | survived | survived | equivalent, P4 |
| 97 | 81 | `` empty `case PortSide.NORTH: return -nodeMargin.top - edgeLabelSpacing;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 98 | 81 | `` `-nodeMargin.top - edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 99 | 83 | `` empty `case PortSide.SOUTH: return nodeSize.y + nodeMargin.bottom + edgeLabel` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 100 | 83 | `` `nodeSize.y + nodeMargin.bottom + edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 101 | 83 | `` `nodeSize.y + nodeMargin.bottom`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 102 | 85 | `` empty `case PortSide.EAST: return nodeSize.x + nodeMargin.right + edgeLabelSp` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 103 | 85 | `` `nodeSize.x + nodeMargin.right + edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 104 | 85 | `` `nodeSize.x + nodeMargin.right`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 105 | 87 | `` empty `case PortSide.WEST: return -nodeMargin.left - edgeLabelSpacing;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 106 | 87 | `` `-nodeMargin.left - edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 107 | 90 | `` delete `devAssert(() => false);` `` | survived | survived | equivalent, P4 |
| 108 | 90 | `` literal false → true in `() => false` `` | survived | survived | equivalent, P4 |
| 109 | 91 | `` literal 0 → 1 in `return 0;` `` | survived | survived | equivalent, P2 |
| 110 | 115 | `` condition `cell !== null && cell !== undefined` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 111 | 115 | `` condition `cell !== null && cell !== undefined` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 112 | 115 | `` `cell !== null && cell !== undefined`: drop `cell !== null` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 113 | 115 | `` `cell !== null && cell !== undefined`: drop `cell !== undefined` `` | survived | survived | equivalent, P1 |
| 114 | 115 | `` `cell !== null`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 115 | 115 | `` `cell !== undefined`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 116 | 117 | `` delete `devAssert(() => labelCellRect.height > 0 && labelCellRect.width > 0);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor under -ea throws AssertionError for the empty …) | = | killed |
| 117 | 117 | `` `labelCellRect.height > 0 && labelCellRect.width > 0`: drop `labelCellRect.height > 0` `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 118 | 117 | `` `labelCellRect.height > 0 && labelCellRect.width > 0`: drop `labelCellRect.width > 0` `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 119 | 117 | `` `labelCellRect.height > 0`: > → >= `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 120 | 117 | `` literal 0 → 1 in `labelCellRect.height > 0` `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 121 | 117 | `` `labelCellRect.width > 0`: > → >= `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 122 | 117 | `` literal 0 → 1 in `labelCellRect.width > 0` `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, the size assert (EndLabelPreprocesso…) | killed |
| 123 | 118 | `` delete `overlapRemover.addRectangle(labelCellRect);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 124 | 124 | `` delete `overlapRemover.removeOverlaps();` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 125 | 139 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.BOTTOM);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 126 | 140 | `` delete `p.rect.y = -nodeMarginTop - p.edgeLabelSpacing - p.rect.height;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 127 | 140 | `` `-nodeMarginTop - p.edgeLabelSpacing - p.rect.height`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays scenarios/LabelSideSelec…) | = | killed |
| 128 | 140 | `` `-nodeMarginTop - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 129 | 142 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 130 | 142 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 131 | 142 | `` `getLabelSide(p.labelCell) === LabelSide.ABOVE`: === → !== `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 132 | 143 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.RIGHT);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 133 | 144 | `` delete `p.rect.x = p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing -` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 134 | 144 | `` `p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing - p.rect.wid`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge NORTH (EndLa…) | killed |
| 135 | 144 | `` `p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 136 | 144 | `` `p.anchorX - maxEdgeThickness(p.port)`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge NORTH (EndLa…) | killed |
| 137 | 146 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.LEFT);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 138 | 147 | `` delete `p.rect.x = p.anchorX + maxEdgeThickness(p.port) + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 139 | 147 | `` `p.anchorX + maxEdgeThickness(p.port) + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 140 | 147 | `` `p.anchorX + maxEdgeThickness(p.port)`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 141 | 153 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.LEFT);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 142 | 154 | `` delete `p.rect.x = nodeWidth + nodeMarginRight + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 143 | 154 | `` `nodeWidth + nodeMarginRight + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 144 | 154 | `` `nodeWidth + nodeMarginRight`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 145 | 156 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 146 | 156 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 147 | 156 | `` `getLabelSide(p.labelCell) === LabelSide.ABOVE`: === → !== `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 148 | 157 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.BOTTOM);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 149 | 158 | `` delete `p.rect.y = p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing -` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 150 | 158 | `` `p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing - p.rect.hei`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 151 | 158 | `` `p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 152 | 158 | `` `p.anchorY - maxEdgeThickness(p.port)`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge EAST (EndLab…) | killed |
| 153 | 160 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.TOP);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 154 | 161 | `` delete `p.rect.y = p.anchorY + maxEdgeThickness(p.port) + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 155 | 161 | `` `p.anchorY + maxEdgeThickness(p.port) + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 156 | 161 | `` `p.anchorY + maxEdgeThickness(p.port)`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 157 | 167 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.TOP);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 158 | 168 | `` delete `p.rect.y = nodeHeight + nodeMarginBottom + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 159 | 168 | `` `nodeHeight + nodeMarginBottom + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 160 | 168 | `` `nodeHeight + nodeMarginBottom`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 161 | 170 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 162 | 170 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 163 | 170 | `` `getLabelSide(p.labelCell) === LabelSide.ABOVE`: === → !== `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 164 | 171 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.RIGHT);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 165 | 172 | `` delete `p.rect.x = p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing -` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 166 | 172 | `` `p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing - p.rect.wid`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge SOUTH (EndLa…) | killed |
| 167 | 172 | `` `p.anchorX - maxEdgeThickness(p.port) - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 168 | 172 | `` `p.anchorX - maxEdgeThickness(p.port)`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge SOUTH (EndLa…) | killed |
| 169 | 174 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.LEFT);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 170 | 175 | `` delete `p.rect.x = p.anchorX + maxEdgeThickness(p.port) + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 171 | 175 | `` `p.anchorX + maxEdgeThickness(p.port) + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 172 | 175 | `` `p.anchorX + maxEdgeThickness(p.port)`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 173 | 181 | `` delete `p.labelCell.setHorizontalAlignment(HorizontalLabelAlignment.RIGHT);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays scenarios/LabelDummyInse…) | = | killed |
| 174 | 182 | `` delete `p.rect.x = -nodeMarginLeft - p.edgeLabelSpacing - p.rect.width;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 175 | 182 | `` `-nodeMarginLeft - p.edgeLabelSpacing - p.rect.width`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 176 | 182 | `` `-nodeMarginLeft - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 177 | 184 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → true `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 178 | 184 | `` condition `getLabelSide(p.labelCell) === LabelSide.ABOVE` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 179 | 184 | `` `getLabelSide(p.labelCell) === LabelSide.ABOVE`: === → !== `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 180 | 185 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.BOTTOM);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 181 | 186 | `` delete `p.rect.y = p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing -` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 182 | 186 | `` `p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing - p.rect.hei`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 183 | 186 | `` `p.anchorY - maxEdgeThickness(p.port) - p.edgeLabelSpacing`: - → + `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 184 | 186 | `` `p.anchorY - maxEdgeThickness(p.port)`: - → + `` | survived | killed (EndLabelPreprocessorPlacement: EndLabelPreprocessor, labels above their edge WEST (EndLab…) | killed |
| 185 | 188 | `` delete `p.labelCell.setVerticalAlignment(VerticalLabelAlignment.TOP);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) scenarios/EndLabelPr…) | = | killed |
| 186 | 189 | `` delete `p.rect.y = p.anchorY + maxEdgeThickness(p.port) + p.edgeLabelSpacing;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 187 | 189 | `` `p.anchorY + maxEdgeThickness(p.port) + p.edgeLabelSpacing`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 188 | 189 | `` `p.anchorY + maxEdgeThickness(p.port)`: + → - `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 189 | 216 | `` empty `case PortSide.NORTH: placeNorth(p, nodeMargin.top); break;` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 190 | 216 | `` delete `placeNorth(p, nodeMargin.top);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 191 | 219 | `` empty `case PortSide.EAST: placeEast(p, nodeSize.x, nodeMargin.right); break;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 192 | 219 | `` delete `placeEast(p, nodeSize.x, nodeMargin.right);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 193 | 222 | `` empty `case PortSide.SOUTH: placeSouth(p, nodeSize.y, nodeMargin.bottom); bre` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 194 | 222 | `` delete `placeSouth(p, nodeSize.y, nodeMargin.bottom);` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 195 | 225 | `` empty `case PortSide.WEST: placeWest(p, nodeMargin.left); break;` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 196 | 225 | `` delete `placeWest(p, nodeMargin.left);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 197 | 250 | `` condition `cell !== null && cell !== undefined` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 198 | 250 | `` condition `cell !== null && cell !== undefined` → false `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 199 | 250 | `` `cell !== null && cell !== undefined`: drop `cell !== null` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 200 | 250 | `` `cell !== null && cell !== undefined`: drop `cell !== undefined` `` | survived | survived | equivalent, P1 |
| 201 | 250 | `` `cell !== null`: !== → === `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) places end labels on…) | = | killed |
| 202 | 250 | `` `cell !== undefined`: !== → === `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 203 | 251 | `` delete `placePortLabels(port, cell, edgeLabelSpacing);` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 204 | 252 | `` delete `portSidesWithLabels.add(port.getSide());` `` | survived | survived | equivalent, P3 |
| 205 | 257 | `` condition `verticalLayout` → true `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 206 | 257 | `` condition `verticalLayout` → false `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 207 | 258 | `` delete `removeLabelOverlaps(node, portLabelCells, PortSide.EAST, 2 * labelLabe` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 208 | 258 | `` `2 * labelLabelSpacing`: * → / `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 209 | 258 | `` literal 2 → 3 in `2 * labelLabelSpacing` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 210 | 259 | `` delete `removeLabelOverlaps(node, portLabelCells, PortSide.WEST, 2 * labelLabe` `` | killed (EndLabelPreprocessor: EndLabelPreprocessor (oracle rows) replays models/edge_label_placem…) | = | killed |
| 211 | 259 | `` `2 * labelLabelSpacing`: * → / `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 212 | 259 | `` literal 2 → 3 in `2 * labelLabelSpacing` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 213 | 261 | `` delete `removeLabelOverlaps(node, portLabelCells, PortSide.NORTH, 2 * labelLab` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 214 | 261 | `` `2 * labelLabelSpacing`: * → / `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 215 | 261 | `` literal 2 → 3 in `2 * labelLabelSpacing` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 216 | 262 | `` delete `removeLabelOverlaps(node, portLabelCells, PortSide.SOUTH, 2 * labelLab` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 217 | 262 | `` `2 * labelLabelSpacing`: * → / `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |
| 218 | 262 | `` literal 2 → 3 in `2 * labelLabelSpacing` `` | killed (EndLabelPreprocessorSides: EndLabelPreprocessor per port side (T17a) models/edge_label_pl…) | = | killed |

## Why the survivors are equivalent

- **P1** (37, 113, 200). The value is a cell or `null`, never `undefined`: the array is filled for every port id, and the property lookup returns `null` when unset. The test on `undefined` only satisfies the compiler.
- **P2** (109). The statement after `assert false`: the switch before it names every port side a port can have at this point.
- **P3** (204). `portSidesWithLabels` is written and never read, in the Java too.
- **P4** (87, 89, 95, 96, 107, 108). The mutant deletes or weakens an `assert` (`devAssert`, off outside tests). It can only show in a state in which the assertion fails, and no such state is known: with assertions on, 6,000 random graphs fired none of them.
