<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `LabelDummySwitcher`

205 mutants: 169 killed before #194, 11 more by its new tests and rows, 25 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `LabelDummySwitcher.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 45 | `` literal false → true in `new Property<boolean>( 'edgelabelcenterednessanalysis.includelabel', f` `` | killed (LabelDummySwitcher: LabelDummySwitcher.INCLUDE_LABEL keeps the Java id and default false …) | = | killed |
| 2 | 53 | `` delete `monitor.begin('Label dummy switching', 1);` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 3 | 53 | `` literal 1 → 2 in `monitor.begin('Label dummy switching', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummySwit…) | killed |
| 4 | 61 | `` delete `this.assignIdsToLayers(layeredGraph);` `` | survived | killed (LabelDummySwitcherLayers: LabelDummySwitcher, layer ids numbers the layers from zero, wha…) | killed |
| 5 | 68 | `` delete `this.layerWidths = new Array<number>(layeredGraph.getLayers().length).` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 6 | 68 | `` literal 0 → 1 in `new Array<number>(layeredGraph.getLayers().length).fill(0)` `` | survived | survived | equivalent, P1 |
| 7 | 71 | `` condition `strategy.usesLabelSizeInformation() && labelDummyInfos.get(strategy)!.` → true `` | survived | survived | equivalent, P2 |
| 8 | 71 | `` condition `strategy.usesLabelSizeInformation() && labelDummyInfos.get(strategy)!.` → false `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient: a trivial fit, an equal wid…) | = | killed |
| 9 | 71 | `` `strategy.usesLabelSizeInformation() && labelDummyInfos.get(strategy)!.`: drop `strategy.usesLabelSizeInformation()` `` | survived | survived | equivalent, P2 |
| 10 | 71 | `` `strategy.usesLabelSizeInformation() && labelDummyInfos.get(strategy)!.`: drop `labelDummyInfos.get(strategy)!.length !== 0` `` | survived | survived | equivalent, P2 |
| 11 | 71 | `` `labelDummyInfos.get(strategy)!.length !== 0`: !== → === `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/2) | killed |
| 12 | 71 | `` literal 0 → 1 in `labelDummyInfos.get(strategy)!.length !== 0` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/2) | killed |
| 13 | 73 | `` delete `this.calculateLayerWidths(layeredGraph);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient: a trivial fit, an equal wid…) | = | killed |
| 14 | 74 | `` delete `break;` `` | survived | survived | equivalent, P3 |
| 15 | 81 | `` condition `!strategy.usesLabelSizeInformation()` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 16 | 81 | `` condition `!strategy.usesLabelSizeInformation()` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 17 | 81 | `` drop ! of `!strategy.usesLabelSizeInformation()` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 18 | 82 | `` delete `this.processStrategy(labelDummyInfos.get(strategy)!);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 19 | 88 | `` condition `strategy.usesLabelSizeInformation()` → true `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 20 | 88 | `` condition `strategy.usesLabelSizeInformation()` → false `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 21 | 89 | `` delete `this.processStrategy(labelDummyInfos.get(strategy)!);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 22 | 94 | `` delete `this.layerWidths = [];` `` | survived | survived | equivalent, P4 |
| 23 | 96 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelDummySwit…) | killed |
| 24 | 105 | `` literal 0 → 1 in `layerIndex = 0` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 25 | 107 | `` delete `layer.id = layerIndex;` `` | survived | killed (LabelDummySwitcherLayers: LabelDummySwitcher, layer ids numbers the layers from zero, wha…) | killed |
| 26 | 108 | `` delete `layerIndex++;` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 27 | 126 | `` delete `infos.set(strategy, []);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 28 | 132 | `` condition `node.getType() === NodeType.LABEL` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 29 | 132 | `` condition `node.getType() === NodeType.LABEL` → false `` | killed (the test run breaks) | = | killed |
| 30 | 132 | `` `node.getType() === NodeType.LABEL`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 31 | 134 | `` delete `infos.get(dummyInfo.placementStrategy!)!.push(dummyInfo);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 32 | 148 | `` delete `devAssert(() => this.layerWidths.length === layeredGraph.getLayers().l` `` | survived | survived | equivalent, P13 |
| 33 | 148 | `` `this.layerWidths.length === layeredGraph.getLayers().length`: === → !== `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 34 | 151 | `` delete `this.layerWidths[layer.id] = LGraphUtil.findMaxNonDummyNodeWidth(layer` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient: a trivial fit, an equal wid…) | = | killed |
| 35 | 151 | `` literal false → true in `LGraphUtil.findMaxNonDummyNodeWidth(layer, false)` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/4) | killed |
| 36 | 164 | `` condition `labelDummyInfos.length === 0` → true `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 37 | 164 | `` condition `labelDummyInfos.length === 0` → false `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 38 | 164 | `` `labelDummyInfos.length === 0`: === → !== `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 39 | 164 | `` literal 0 → 1 in `labelDummyInfos.length === 0` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 40 | 165 | `` delete return `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 41 | 169 | `` condition `labelDummyInfos[0]!.placementStrategy === CenterEdgeLabelPlacementStra` → true `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 42 | 169 | `` condition `labelDummyInfos[0]!.placementStrategy === CenterEdgeLabelPlacementStra` → false `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 43 | 169 | `` `labelDummyInfos[0]!.placementStrategy === CenterEdgeLabelPlacementStra`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 44 | 169 | `` literal 0 → 1 in `labelDummyInfos[0]` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 45 | 170 | `` delete `computeSpaceEfficientAssignment(labelDummyInfos, this.layerWidths, (in` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 46 | 176 | `` delete `this.assignByStrategy(labelDummyInfo);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 47 | 178 | `` delete `this.updateLongEdgeSourceLabelDummyInfo(labelDummyInfo);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 48 | 190 | `` empty `case CenterEdgeLabelPlacementStrategy.CENTER_LAYER: this.assignLayer(l` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 49 | 190 | `` delete `this.assignLayer(labelDummyInfo, findCenterLayerTargetId(labelDummyInf` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 50 | 194 | `` empty `case CenterEdgeLabelPlacementStrategy.MEDIAN_LAYER: this.assignLayer(l` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 51 | 194 | `` delete `this.assignLayer(labelDummyInfo, findMedianLayerTargetId(labelDummyInf` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 52 | 198 | `` empty `case CenterEdgeLabelPlacementStrategy.WIDEST_LAYER: this.assignLayer(l` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 53 | 198 | `` delete `this.assignLayer(labelDummyInfo, findWidestLayerTargetId(labelDummyInf` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 54 | 202 | `` empty `case CenterEdgeLabelPlacementStrategy.HEAD_LAYER: setEndLayerNodeAlign` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 55 | 202 | `` delete `setEndLayerNodeAlignment(labelDummyInfo);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 56 | 203 | `` delete `this.assignLayer(labelDummyInfo, findEndLayerTargetId(labelDummyInfo, ` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 57 | 203 | `` literal true → false in `findEndLayerTargetId(labelDummyInfo, true)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 58 | 207 | `` empty `case CenterEdgeLabelPlacementStrategy.TAIL_LAYER: setEndLayerNodeAlign` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 59 | 207 | `` delete `setEndLayerNodeAlignment(labelDummyInfo);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 60 | 208 | `` delete `this.assignLayer(labelDummyInfo, findEndLayerTargetId(labelDummyInfo, ` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 61 | 208 | `` literal false → true in `findEndLayerTargetId(labelDummyInfo, false)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 62 | 220 | `` delete `devAssert(() => targetLayerIndex < labelDummyInfo.labelDummy.getGraph(` `` | survived | survived | equivalent, P13 |
| 63 | 220 | `` `targetLayerIndex < labelDummyInfo.labelDummy.getGraph()!.getLayers().l`: < → <= `` | survived | survived | equivalent, P5 |
| 64 | 223 | `` condition `targetLayerIndex !== int32Add(labelDummyInfo.leftmostLayerId, labelDum` → true `` | survived | survived | equivalent, P6 |
| 65 | 223 | `` condition `targetLayerIndex !== int32Add(labelDummyInfo.leftmostLayerId, labelDum` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/examples-user-hints-m…) | = | killed |
| 66 | 223 | `` `targetLayerIndex !== int32Add(labelDummyInfo.leftmostLayerId, labelDum`: !== → === `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 67 | 224 | `` delete `swapNodes( labelDummyInfo.labelDummy, labelDummyInfo.ithDummyNode(int3` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 68 | 232 | `` delete `this.layerWidths[newLayerId] = Math.max(this.layerWidths[newLayerId]!,` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient in a vertical layout: all la…) | = | killed |
| 69 | 232 | `` `Math.max(this.layerWidths[newLayerId]!, labelDummyInfo.labelDummy.getS`: max → min `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient: a trivial fit, an equal wid…) | = | killed |
| 70 | 235 | `` delete `label.setProperty(LabelDummySwitcher.INCLUDE_LABEL, true);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 71 | 235 | `` literal true → false in `label.setProperty(LabelDummySwitcher.INCLUDE_LABEL, true)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 72 | 246 | `` delete `this.doUpdateLongEdgeLabelDummyInfo( labelDummyInfo.labelDummy, (node)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 73 | 249 | `` literal true → false in `this.doUpdateLongEdgeLabelDummyInfo( labelDummyInfo.labelDummy, (node)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 74 | 266 | `` condition `longEdgeDummy.getType() === NodeType.LONG_EDGE` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 75 | 266 | `` `longEdgeDummy.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 76 | 267 | `` delete `longEdgeDummy.setProperty(InternalProperties.LONG_EDGE_BEFORE_LABEL_DU` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 77 | 268 | `` delete `longEdgeDummy = nextElement(longEdgeDummy);` `` | killed (never ends) | = | killed |

## `LabelDummySwitcherLabelDummyInfo.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 78 | 27 | `` literal 0 → 1 in `leftmostLayerId = 0;` `` | survived | survived | equivalent, P7 |
| 79 | 29 | `` literal 0 → 1 in `rightmostLayerId = 0;` `` | survived | survived | equivalent, P7 |
| 80 | 40 | `` delete `this.labelDummy = labelDummy;` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 81 | 41 | `` delete `this.placementStrategy = defaultPlacementStrategy;` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 82 | 44 | `` delete `this.gatherLeftLongEdgeDummies();` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 83 | 45 | `` delete `this.gatherRightLongEdgeDummies();` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 84 | 47 | `` condition `this.leftLongEdgeDummies.length === 0` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 85 | 47 | `` condition `this.leftLongEdgeDummies.length === 0` → false `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 86 | 47 | `` `this.leftLongEdgeDummies.length === 0`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 87 | 47 | `` literal 0 → 1 in `this.leftLongEdgeDummies.length === 0` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 88 | 48 | `` delete `this.leftmostLayerId = labelDummy.getLayer()!.id;` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 89 | 50 | `` delete `this.leftmostLayerId = this.leftLongEdgeDummies[0]!.getLayer()!.id;` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 90 | 50 | `` literal 0 → 1 in `this.leftLongEdgeDummies[0]` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 91 | 53 | `` condition `this.rightLongEdgeDummies.length === 0` → true `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 92 | 53 | `` condition `this.rightLongEdgeDummies.length === 0` → false `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 93 | 53 | `` `this.rightLongEdgeDummies.length === 0`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 94 | 53 | `` literal 0 → 1 in `this.rightLongEdgeDummies.length === 0` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 95 | 54 | `` delete `this.rightmostLayerId = labelDummy.getLayer()!.id;` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 96 | 56 | `` delete `this.rightmostLayerId = this.rightLongEdgeDummies[this.rightLongEdgeDu` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 97 | 56 | `` `this.rightLongEdgeDummies.length - 1`: - → + `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 98 | 56 | `` literal 1 → 2 in `this.rightLongEdgeDummies.length - 1` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 99 | 62 | `` condition `label.hasProperty(LayeredOptions.EDGE_LABELS_CENTER_LABEL_PLACEMENT_ST` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 100 | 62 | `` condition `label.hasProperty(LayeredOptions.EDGE_LABELS_CENTER_LABEL_PLACEMENT_ST` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 101 | 63 | `` delete `this.placementStrategy = label.getProperty(LayeredOptions.EDGE_LABELS_` `` | killed (LayeredLabelsVectors: full rows full/labels/labels-edge_label_layer_selection-end_layers_…) | = | killed |
| 102 | 64 | `` delete `break;` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/5) | killed |
| 103 | 78 | `` delete `source = firstOf(source.getIncomingEdges()).getSource()!.getNode()!;` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/examples-user-hints-m…) | = | killed |
| 104 | 79 | `` condition `source.getType() === NodeType.LONG_EDGE` → true `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 105 | 79 | `` condition `source.getType() === NodeType.LONG_EDGE` → false `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 106 | 79 | `` `source.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 107 | 80 | `` delete `this.leftLongEdgeDummies.push(source);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 108 | 82 | `` `source.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 109 | 86 | `` delete `this.leftLongEdgeDummies = this.leftLongEdgeDummies.slice().reverse();` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (space-efficient in a vertical layout: all la…) | = | killed |
| 110 | 99 | `` delete `target = firstOf(target.getOutgoingEdges()).getTarget()!.getNode()!;` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 111 | 100 | `` condition `target.getType() === NodeType.LONG_EDGE` → true `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 112 | 100 | `` condition `target.getType() === NodeType.LONG_EDGE` → false `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 113 | 100 | `` `target.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 114 | 101 | `` delete `this.rightLongEdgeDummies.push(target);` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 115 | 103 | `` `target.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 116 | 112 | `` literal 1 → 2 in `int32Add(int32Sub(this.rightmostLayerId, this.leftmostLayerId), 1)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 117 | 121 | `` condition `i < this.leftLongEdgeDummies.length` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 118 | 121 | `` condition `i < this.leftLongEdgeDummies.length` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/examples-user-hints-m…) | = | killed |
| 119 | 121 | `` `i < this.leftLongEdgeDummies.length`: < → <= `` | survived | survived | equivalent, P8 |
| 120 | 124 | `` condition `i === this.leftLongEdgeDummies.length` → true `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 121 | 124 | `` condition `i === this.leftLongEdgeDummies.length` → false `` | survived | survived | equivalent, P8 |
| 122 | 124 | `` `i === this.leftLongEdgeDummies.length`: === → !== `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient assignment order, intern…) | = | killed |
| 123 | 129 | `` literal 1 → 2 in `int32Sub(int32Sub(i, this.leftLongEdgeDummies.length), 1)` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |

## `LabelDummySwitcherSupport.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 124 | 11 | `` condition `next.done === true` → true `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 125 | 11 | `` condition `next.done === true` → false `` | survived | survived | equivalent, P9 |
| 126 | 11 | `` `next.done === true`: === → !== `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |
| 127 | 11 | `` literal true → false in `next.done === true` `` | killed (LabelDummySwitcherSpaceEfficient: computeSpaceEfficientAssignment on NaN label widths (#1…) | = | killed |

## `LabelDummySwitcherSwapping.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 128 | 37 | `` delete `labelDummy.setLayer(dummy2LayerPosition, layer2);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 129 | 39 | `` delete `edge.setTarget(inputPort1);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) keeps the la…) | = | killed |
| 130 | 42 | `` delete `edge.setSource(outputPort1);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) keeps the la…) | = | killed |
| 131 | 46 | `` delete `longEdgeDummy.setLayer(dummy1LayerPosition, layer1);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) puts each la…) | = | killed |
| 132 | 48 | `` delete `edge.setTarget(inputPort2);` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/examples-user-hints-m…) | = | killed |
| 133 | 51 | `` delete `edge.setSource(outputPort2);` `` | killed (LabelDummySwitcherSites: LabelDummySwitcher (the space-efficient site, T17a) keeps the la…) | = | killed |

## `LabelDummySwitcherTargets.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 134 | 32 | `` literal 1 → 2 in `int32Add(widestLayerIndex, 1)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 135 | 32 | `` `index <= labelDummyInfo.rightmostLayerId`: <= → < `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 136 | 33 | `` condition `layerWidths[index]! > layerWidths[widestLayerIndex]!` → true `` | killed (LayeredLabelsVectors: full rows full/label-options/labels-edge_label_side_selection-smart…) | = | killed |
| 137 | 33 | `` condition `layerWidths[index]! > layerWidths[widestLayerIndex]!` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 138 | 33 | `` `layerWidths[index]! > layerWidths[widestLayerIndex]!`: > → >= `` | killed (LayeredLabelsVectors: full rows full/label-options/labels-edge_label_side_selection-smart…) | = | killed |
| 139 | 34 | `` delete `widestLayerIndex = index;` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_widest/de…) | = | killed |
| 140 | 56 | `` `layerWidthSums[layerWidthSums.length - 1]! / 2`: / → * `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 141 | 56 | `` `layerWidthSums.length - 1`: - → + `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 142 | 56 | `` literal 1 → 2 in `layerWidthSums.length - 1` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_01…) | = | killed |
| 143 | 56 | `` literal 2 → 3 in `layerWidthSums[layerWidthSums.length - 1]! / 2` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_02…) | = | killed |
| 144 | 58 | `` literal 0 → 1 in `i = 0` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 145 | 58 | `` `i < layerWidthSums.length`: < → <= `` | survived | survived | equivalent, P10 |
| 146 | 59 | `` condition `layerWidthSums[i]! >= threshold` → true `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 147 | 59 | `` condition `layerWidthSums[i]! >= threshold` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 148 | 59 | `` `layerWidthSums[i]! >= threshold`: >= → > `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 149 | 65 | `` delete `devAssert(() => false);` `` | survived | survived | equivalent, P13 |
| 150 | 65 | `` literal false → true in `() => false` `` | survived | survived | equivalent, P13 |
| 151 | 81 | `` `lgraph.getProperty(LayeredOptions.SPACING_EDGE_NODE_BETWEEN_LAYERS) * `: * → / `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/1) | killed |
| 152 | 81 | `` literal 2 → 3 in `lgraph.getProperty(LayeredOptions.SPACING_EDGE_NODE_BETWEEN_LAYERS) * ` `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/3) | killed |
| 153 | 83 | `` `Math.max(edgeNodeSpacing, nodeNodeSpacing)`: max → min `` | survived | killed (LayeredLabelsVectors: sites/LabelDummySwitcher/mutants/1) | killed |
| 154 | 86 | `` literal 0 → 1 in `new Array<number>(labelDummyInfo.totalDummyCount()).fill(0)` `` | survived | survived | equivalent, P11 |
| 155 | 89 | `` literal 0 → 1 in `currentIndex = 0` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 156 | 92 | `` delete `currentWidthSum += layerWidths[leftDummy.getLayer()!.id]! + minSpaceBe` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_02…) | = | killed |
| 157 | 92 | `` `currentWidthSum += layerWidths[leftDummy.getLayer()!.id]! + minSpaceBe`: += → -= `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_02…) | = | killed |
| 158 | 92 | `` `layerWidths[leftDummy.getLayer()!.id]! + minSpaceBetweenLayers`: + → - `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_02…) | = | killed |
| 159 | 93 | `` delete `layerWidthSums[currentIndex++] = currentWidthSum;` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_01…) | = | killed |
| 160 | 96 | `` delete `currentWidthSum += layerWidths[labelDummyInfo.labelDummy.getLayer()!.i` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 161 | 96 | `` `currentWidthSum += layerWidths[labelDummyInfo.labelDummy.getLayer()!.i`: += → -= `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 162 | 96 | `` `layerWidths[labelDummyInfo.labelDummy.getLayer()!.id]! + minSpaceBetwe`: + → - `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 163 | 97 | `` delete `layerWidthSums[currentIndex++] = currentWidthSum;` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 164 | 100 | `` delete `currentWidthSum += layerWidths[rightDummy.getLayer()!.id]! + minSpaceB` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_center_01…) | = | killed |
| 165 | 100 | `` `currentWidthSum += layerWidths[rightDummy.getLayer()!.id]! + minSpaceB`: += → -= `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 166 | 100 | `` `layerWidths[rightDummy.getLayer()!.id]! + minSpaceBetweenLayers`: + → - `` | killed (LayeredLabelsVectors: full rows full/label-options/labels-edge_label_side_selection-smart…) | = | killed |
| 167 | 101 | `` delete `layerWidthSums[currentIndex++] = currentWidthSum;` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/edge_label_placement-…) | = | killed |
| 168 | 116 | `` literal 1 → 2 in `int32Sub(layers, 1)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 169 | 116 | `` literal 2 → 3 in `int32Div(int32Sub(layers, 1), 2)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays scenarios/LabelDummySwitcher…) | = | killed |
| 170 | 132 | `` condition `(headLayer && !reversed) \|\| (!headLayer && reversed)` → true `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 171 | 132 | `` condition `(headLayer && !reversed) \|\| (!headLayer && reversed)` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 172 | 132 | `` `(headLayer && !reversed) \|\| (!headLayer && reversed)`: drop `(headLayer && !reversed)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 173 | 132 | `` `(headLayer && !reversed) \|\| (!headLayer && reversed)`: drop `(!headLayer && reversed)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 174 | 132 | `` `headLayer && !reversed`: drop `headLayer` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 175 | 132 | `` `headLayer && !reversed`: drop `!reversed` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 176 | 132 | `` drop ! of `!reversed` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 177 | 132 | `` `!headLayer && reversed`: drop `!headLayer` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 178 | 132 | `` `!headLayer && reversed`: drop `reversed` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 179 | 132 | `` drop ! of `!headLayer` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 180 | 146 | `` delete `devAssert( () => labelDummyInfo.placementStrategy === CenterEdgeLabelP` `` | survived | survived | equivalent, P13 |
| 181 | 148 | `` `labelDummyInfo.placementStrategy === CenterEdgeLabelPlacementStrategy.`: drop `labelDummyInfo.placementStrategy === CenterEdgeLa… `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 182 | 148 | `` `labelDummyInfo.placementStrategy === CenterEdgeLabelPlacementStrategy.`: drop `labelDummyInfo.placementStrategy === CenterEdgeLa… `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 183 | 148 | `` `labelDummyInfo.placementStrategy === CenterEdgeLabelPlacementStrategy.`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 184 | 149 | `` `labelDummyInfo.placementStrategy === CenterEdgeLabelPlacementStrategy.`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 185 | 152 | `` `labelDummyInfo.placementStrategy === CenterEdgeLabelPlacementStrategy.`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 186 | 155 | `` condition `(isHeadLabel && !partOfReversedEdge) \|\| (!isHeadLabel && partOfReverse` → true `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 187 | 155 | `` condition `(isHeadLabel && !partOfReversedEdge) \|\| (!isHeadLabel && partOfReverse` → false `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 188 | 155 | `` `(isHeadLabel && !partOfReversedEdge) \|\| (!isHeadLabel && partOfReverse`: drop `(isHeadLabel && !partOfReversedEdge)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 189 | 155 | `` `(isHeadLabel && !partOfReversedEdge) \|\| (!isHeadLabel && partOfReverse`: drop `(!isHeadLabel && partOfReversedEdge)` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 190 | 155 | `` `isHeadLabel && !partOfReversedEdge`: drop `isHeadLabel` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 191 | 155 | `` `isHeadLabel && !partOfReversedEdge`: drop `!partOfReversedEdge` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 192 | 155 | `` drop ! of `!partOfReversedEdge` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 193 | 155 | `` `!isHeadLabel && partOfReversedEdge`: drop `!isHeadLabel` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 194 | 155 | `` `!isHeadLabel && partOfReversedEdge`: drop `partOfReversedEdge` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 195 | 155 | `` drop ! of `!isHeadLabel` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 196 | 156 | `` delete `labelDummyInfo.labelDummy.setProperty(LayeredOptions.ALIGNMENT, Alignm` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 197 | 158 | `` delete `labelDummyInfo.labelDummy.setProperty(LayeredOptions.ALIGNMENT, Alignm` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 198 | 168 | `` delete `devAssert(() => labelDummyInfo.labelDummy.getType() === NodeType.LABEL` `` | survived | survived | equivalent, P13 |
| 199 | 168 | `` `labelDummyInfo.labelDummy.getType() === NodeType.LABEL`: === → !== `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 200 | 169 | `` delete `devAssert(() => !labelDummyInfo.labelDummy.getIncomingEdges()[Symbol.i` `` | survived | survived | equivalent, P13 |
| 201 | 169 | `` drop ! of `!labelDummyInfo.labelDummy.getIncomingEdges()[Symbol.iterator]().next(` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 202 | 170 | `` delete `devAssert(() => !labelDummyInfo.labelDummy.getOutgoingEdges()[Symbol.i` `` | survived | survived | equivalent, P13 |
| 203 | 170 | `` drop ! of `!labelDummyInfo.labelDummy.getOutgoingEdges()[Symbol.iterator]().next(` `` | killed (LabelDummySwitcher: LabelDummySwitcher (oracle rows) replays models/labels-edge_label_lay…) | = | killed |
| 204 | 176 | `` `incoming.getProperty(InternalProperties.REVERSED) \|\| outgoing.getPrope`: drop `incoming.getProperty(InternalProperties.REVERSED)` `` | survived | survived | equivalent, P12 |
| 205 | 176 | `` `incoming.getProperty(InternalProperties.REVERSED) \|\| outgoing.getPrope`: drop `outgoing.getProperty(InternalProperties.REVERSED)` `` | survived | survived | equivalent, P12 |

## Why the survivors are equivalent

- **P1** (6). The widths are read only by the strategies that use label sizes, and if one is active `calculateLayerWidths` first writes every entry. `Math.max` in `assignLayer` reads them earlier, but nothing uses that result without such a strategy.
- **P2** (7, 9, 10). The widths are then calculated although no strategy needs them. Nothing reads them in that case (see 6).
- **P3** (14). `calculateLayerWidths` runs again for the next strategy, before any node has moved, and writes the same values.
- **P4** (22). `process` assigns a new array before it reads the field.
- **P5** (63). The comparison is inside an assertion that holds with `<`, so it holds with `<=`.
- **P6** (64). The label dummy is swapped with itself. It goes back to its own index, and its two ports each get their single edge back.
- **P7** (78, 79). `gatherLabelDummyInfos` sets both layer ids before anything reads them.
- **P8** (119, 121). `ithDummyNode` has one caller, `assignLayer`, which does not call it for the index of the label dummy itself (the test of 64). `i < length` and `i <= length` differ only there, and so does the second branch.
- **P9** (125). Every caller asks for the first port or edge of a label or long edge dummy, which has one on each side. The iterable is never empty.
- **P10** (145). The extra step compares `undefined >= threshold`, which is false.
- **P11** (154). Every entry is overwritten before it is read: the three loops write one entry per dummy.
- **P12** (204, 205). As 218 and 219 of `LabelSideSelector`: both edges carry the same `REVERSED`.
- **P13** (32, 62, 149, 150, 180, 198, 200, 202). The mutant deletes or weakens an `assert` (`devAssert`, off outside tests). It can only show in a state in which the assertion fails, and no such state is known: with assertions on, 6,000 random graphs fired none of them.
