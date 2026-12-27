<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `LabelSideSelector`

219 mutants: 197 killed before #194, 5 more by its new tests and rows, 17 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `LabelSideSelector.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 45 | `` delete `monitor.begin(`Label side selection (${mode.toString()})`, 1);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 2 | 45 | `` literal 1 → 2 in `monitor.begin(`Label side selection (${mode.toString()})`, 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelSideSelec…) | killed |
| 3 | 50 | `` empty `case EdgeLabelSideSelection.ALWAYS_UP: this.sameSide(layeredGraph, Lab` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 4 | 50 | `` delete `this.sameSide(layeredGraph, LabelSide.ABOVE);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 5 | 53 | `` empty `case EdgeLabelSideSelection.ALWAYS_DOWN: this.sameSide(layeredGraph, L` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-en…) | = | killed |
| 6 | 53 | `` delete `this.sameSide(layeredGraph, LabelSide.BELOW);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-en…) | = | killed |
| 7 | 56 | `` empty `case EdgeLabelSideSelection.DIRECTION_UP: this.basedOnDirection(layere` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 8 | 56 | `` delete `this.basedOnDirection(layeredGraph, LabelSide.ABOVE);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 9 | 59 | `` empty `case EdgeLabelSideSelection.DIRECTION_DOWN: this.basedOnDirection(laye` `` | killed (LabelSideSelector: LabelSideSelector (full rows, one per EdgeLabelSideSelection value) la…) | = | killed |
| 10 | 59 | `` delete `this.basedOnDirection(layeredGraph, LabelSide.BELOW);` `` | killed (LayeredLabelsVectors: full rows full/label-options/edge_label_placement-edge_labels/side-…) | = | killed |
| 11 | 62 | `` empty `case EdgeLabelSideSelection.SMART_UP: this.smart(layeredGraph, LabelSi` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 12 | 62 | `` delete `this.smart(layeredGraph, LabelSide.ABOVE);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 13 | 65 | `` empty `case EdgeLabelSideSelection.SMART_DOWN: this.smart(layeredGraph, Label` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 14 | 65 | `` delete `this.smart(layeredGraph, LabelSide.BELOW);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 15 | 69 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelSideSelec…) | killed |
| 16 | 83 | `` condition `node.getType() === NodeType.LABEL` → true `` | survived | survived | equivalent, P1 |
| 17 | 83 | `` condition `node.getType() === NodeType.LABEL` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 18 | 83 | `` `node.getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 19 | 84 | `` delete `this.applyLabelSideNode(node, labelSide);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 20 | 88 | `` delete `this.applyLabelSideEdge(edge, labelSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 21 | 103 | `` condition `node.getType() === NodeType.LABEL` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 22 | 103 | `` condition `node.getType() === NodeType.LABEL` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 23 | 103 | `` `node.getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 24 | 104 | `` condition `this.doesEdgePointRightNode(node)` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 25 | 104 | `` condition `this.doesEdgePointRightNode(node)` → false `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection02…) | = | killed |
| 26 | 105 | `` delete `this.applyLabelSideNode(node, side);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection02…) | = | killed |
| 27 | 109 | `` condition `this.doesEdgePointRightEdge(edge)` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 28 | 109 | `` condition `this.doesEdgePointRightEdge(edge)` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 29 | 110 | `` delete `this.applyLabelSideEdge(edge, side);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 30 | 130 | `` literal true → false in `topGroup: true` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 31 | 130 | `` literal 0 → 1 in `labelDummiesInQueue: 0` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 32 | 133 | `` delete `this.smartForNode(node, dummyNodeQueue, state, defaultSide);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 33 | 137 | `` condition `!dummyNodeQueue.isEmpty()` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 34 | 137 | `` condition `!dummyNodeQueue.isEmpty()` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 35 | 137 | `` drop ! of `!dummyNodeQueue.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 36 | 138 | `` delete `this.smartForConsecutiveDummyNodeRun( dummyNodeQueue, state.labelDummi` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 37 | 142 | `` literal true → false in `this.smartForConsecutiveDummyNodeRun( dummyNodeQueue, state.labelDummi` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 38 | 162 | `` condition `type === NodeType.LABEL` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 39 | 162 | `` condition `type === NodeType.LABEL` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 40 | 162 | `` `type === NodeType.LABEL`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 41 | 163 | `` delete `state.labelDummiesInQueue++;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 42 | 165 | `` delete `dummyNodeQueue.add(node);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 43 | 166 | `` condition `type === NodeType.LONG_EDGE` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 44 | 166 | `` condition `type === NodeType.LONG_EDGE` → false `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 45 | 166 | `` `type === NodeType.LONG_EDGE`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 46 | 167 | `` delete `dummyNodeQueue.add(node);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 47 | 169 | `` condition `type === NodeType.NORMAL` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-905_beginLabelAb…) | = | killed |
| 48 | 169 | `` condition `type === NodeType.NORMAL` → false `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 49 | 169 | `` `type === NodeType.NORMAL`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 50 | 170 | `` delete `this.smartForRegularNode(node, defaultSide);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 51 | 174 | `` condition `!dummyNodeQueue.isEmpty()` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 52 | 174 | `` condition `!dummyNodeQueue.isEmpty()` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 53 | 174 | `` drop ! of `!dummyNodeQueue.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 54 | 175 | `` delete `this.smartForConsecutiveDummyNodeRun( dummyNodeQueue, state.labelDummi` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 55 | 179 | `` literal false → true in `this.smartForConsecutiveDummyNodeRun( dummyNodeQueue, state.labelDummi` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 56 | 185 | `` delete `state.topGroup = false;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/po…) | = | killed |
| 57 | 185 | `` literal false → true in `state.topGroup = false` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/po…) | = | killed |
| 58 | 186 | `` delete `state.labelDummiesInQueue = 0;` `` | survived | killed (LayeredLabelsVectors: sites/LabelSideSelector/mutants/3) | killed |
| 59 | 186 | `` literal 0 → 1 in `state.labelDummiesInQueue = 0` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/labels-edge_label_side_…) | = | killed |
| 60 | 205 | `` delete `devAssert(() => !dummyNodes.isEmpty());` `` | survived | survived | equivalent, P9 |
| 61 | 205 | `` drop ! of `!dummyNodes.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 62 | 208 | `` condition `this.isTopLabelRun(dummyNodes, labelDummyCount, topGroup, bottomGroup)` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 63 | 208 | `` condition `this.isTopLabelRun(dummyNodes, labelDummyCount, topGroup, bottomGroup)` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 64 | 211 | `` delete `this.applyLabelSideNode(dummyNodes.getFirst(), LabelSide.ABOVE);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 65 | 212 | `` condition `this.isBottomLabelRun(dummyNodes, labelDummyCount, topGroup, bottomGro` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 66 | 212 | `` condition `this.isBottomLabelRun(dummyNodes, labelDummyCount, topGroup, bottomGro` → false `` | killed (LayeredLabelsVectors: full rows full/labels/labels-edge_label_side_selection-smart_01/def…) | = | killed |
| 67 | 214 | `` delete `this.applyLabelSideNode(dummyNodes.getLast(), LabelSide.BELOW);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 68 | 215 | `` condition `dummyNodes.size() === 2` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 69 | 215 | `` condition `dummyNodes.size() === 2` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/preserve_order-longConf…) | = | killed |
| 70 | 215 | `` `dummyNodes.size() === 2`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 71 | 215 | `` literal 2 → 3 in `dummyNodes.size() === 2` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 72 | 218 | `` delete `this.applyLabelSideNode(dummyNodes.removeFirst(), LabelSide.ABOVE);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-la…) | = | killed |
| 73 | 219 | `` delete `this.applyLabelSideNode(dummyNodes.removeFirst(), LabelSide.BELOW);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-layerSelection_widest/de…) | = | killed |
| 74 | 224 | `` delete `this.applyForDummyNodeRunWithSimpleLoops(dummyNodes, defaultSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 75 | 228 | `` delete `dummyNodes.clear();` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 76 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `topGroup && (!bottomGroup \|\| dummyNodes.size() > … `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 77 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `dummyNodes.getFirst().getType() === NodeType.LABE… `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 78 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `topGroup && (!bottomGroup \|\| dummyNodes.size() > … `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 79 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `labelDummyCount === 1` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 80 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1)`: drop `topGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/po…) | = | killed |
| 81 | 239 | `` `topGroup && (!bottomGroup \|\| dummyNodes.size() > 1)`: drop `(!bottomGroup \|\| dummyNodes.size() > 1)` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 82 | 240 | `` `!bottomGroup \|\| dummyNodes.size() > 1`: drop `!bottomGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 83 | 240 | `` `!bottomGroup \|\| dummyNodes.size() > 1`: drop `dummyNodes.size() > 1` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/labels-edge_label_side_…) | = | killed |
| 84 | 240 | `` drop ! of `!bottomGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 85 | 240 | `` `dummyNodes.size() > 1`: > → >= `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 86 | 240 | `` literal 1 → 2 in `dummyNodes.size() > 1` `` | survived | survived | equivalent, P2 |
| 87 | 241 | `` `labelDummyCount === 1`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 88 | 241 | `` literal 1 → 2 in `labelDummyCount === 1` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 89 | 242 | `` `dummyNodes.getFirst().getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 90 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `bottomGroup && (!topGroup \|\| dummyNodes.size() > … `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 91 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `dummyNodes.getLast().getType() === NodeType.LABEL` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/hyperedge_merging-hyper…) | = | killed |
| 92 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `bottomGroup && (!topGroup \|\| dummyNodes.size() > … `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 93 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1) && labelDummyCount`: drop `labelDummyCount === 1` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 94 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1)`: drop `bottomGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/po…) | = | killed |
| 95 | 254 | `` `bottomGroup && (!topGroup \|\| dummyNodes.size() > 1)`: drop `(!topGroup \|\| dummyNodes.size() > 1)` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 96 | 255 | `` `!topGroup \|\| dummyNodes.size() > 1`: drop `!topGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/labels-edge_label_side_…) | = | killed |
| 97 | 255 | `` `!topGroup \|\| dummyNodes.size() > 1`: drop `dummyNodes.size() > 1` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/re…) | = | killed |
| 98 | 255 | `` drop ! of `!topGroup` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 99 | 255 | `` `dummyNodes.size() > 1`: > → >= `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 100 | 255 | `` literal 1 → 2 in `dummyNodes.size() > 1` `` | survived | survived | equivalent, P3 |
| 101 | 256 | `` `labelDummyCount === 1`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/re…) | = | killed |
| 102 | 256 | `` literal 1 → 2 in `labelDummyCount === 1` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/re…) | = | killed |
| 103 | 257 | `` `dummyNodes.getLast().getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/re…) | = | killed |
| 104 | 277 | `` delete `devAssert(() => currentDummy.getType() === NodeType.LABEL \|\| currentDu` `` | survived | survived | equivalent, P9 |
| 105 | 277 | `` `currentDummy.getType() === NodeType.LABEL \|\| currentDummy.getType() ==`: drop `currentDummy.getType() === NodeType.LABEL` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 106 | 277 | `` `currentDummy.getType() === NodeType.LABEL \|\| currentDummy.getType() ==`: drop `currentDummy.getType() === NodeType.LONG_EDGE` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 107 | 277 | `` `currentDummy.getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 108 | 277 | `` `currentDummy.getType() === NodeType.LONG_EDGE`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 109 | 280 | `` literal true → false in `this.getLongEdgeEndNode(currentDummy, true)` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 110 | 281 | `` literal false → true in `this.getLongEdgeEndNode(currentDummy, false)` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/preserve_order-nodeBetw…) | = | killed |
| 111 | 283 | `` condition `prevLongEdgeSource !== currLongEdgeSource \|\| prevLongEdgeTarget !== cu` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 112 | 283 | `` condition `prevLongEdgeSource !== currLongEdgeSource \|\| prevLongEdgeTarget !== cu` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 113 | 283 | `` `prevLongEdgeSource !== currLongEdgeSource \|\| prevLongEdgeTarget !== cu`: drop `prevLongEdgeSource !== currLongEdgeSource` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 114 | 283 | `` `prevLongEdgeSource !== currLongEdgeSource \|\| prevLongEdgeTarget !== cu`: drop `prevLongEdgeTarget !== currLongEdgeTarget` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/preserve_order-nodeBetw…) | = | killed |
| 115 | 283 | `` `prevLongEdgeSource !== currLongEdgeSource`: !== → === `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 116 | 283 | `` `prevLongEdgeTarget !== currLongEdgeTarget`: !== → === `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 117 | 285 | `` delete `this.applyLabelSidesToLabelDummyRun(labelDummyRun, defaultSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 118 | 287 | `` delete `prevLongEdgeSource = currLongEdgeSource;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 119 | 288 | `` delete `prevLongEdgeTarget = currLongEdgeTarget;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 120 | 291 | `` delete `labelDummyRun.push(currentDummy);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 121 | 295 | `` delete `this.applyLabelSidesToLabelDummyRun(labelDummyRun, defaultSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 122 | 305 | `` condition `source` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/preserve_order-nodeBetw…) | = | killed |
| 123 | 305 | `` condition `source` → false `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 124 | 308 | `` condition `endPort === null` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 125 | 308 | `` condition `endPort === null` → false `` | survived | survived | equivalent, P4 |
| 126 | 308 | `` `endPort === null`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 127 | 317 | `` condition `labelDummyRun.length > 0` → true `` | survived | survived | equivalent, P5 |
| 128 | 317 | `` condition `labelDummyRun.length > 0` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 129 | 317 | `` `labelDummyRun.length > 0`: > → >= `` | survived | survived | equivalent, P5 |
| 130 | 317 | `` literal 0 → 1 in `labelDummyRun.length > 0` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 131 | 319 | `` condition `labelDummyRun.length === 2` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 132 | 319 | `` condition `labelDummyRun.length === 2` → false `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-smartLabelSideSelection_…) | = | killed |
| 133 | 319 | `` `labelDummyRun.length === 2`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 134 | 319 | `` literal 2 → 3 in `labelDummyRun.length === 2` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 135 | 320 | `` delete `this.applyLabelSideNode(labelDummyRun[0]!, LabelSide.ABOVE);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 136 | 320 | `` literal 0 → 1 in `labelDummyRun[0]` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 137 | 321 | `` delete `this.applyLabelSideNode(labelDummyRun[1]!, LabelSide.BELOW);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 138 | 321 | `` literal 1 → 2 in `labelDummyRun[1]` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-sm…) | = | killed |
| 139 | 324 | `` delete `this.applyLabelSideNode(dummyNode, defaultSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 140 | 328 | `` delete `labelDummyRun.length = 0;` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-user-hints-model-order-modelOrderCro…) | = | killed |
| 141 | 328 | `` literal 0 → 1 in `labelDummyRun.length = 0` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/examples-user-hints-mod…) | = | killed |
| 142 | 346 | `` condition `port.getSide() !== currentPortSide` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 143 | 346 | `` condition `port.getSide() !== currentPortSide` → false `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 144 | 346 | `` `port.getSide() !== currentPortSide`: !== → === `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 145 | 347 | `` condition `!endLabelQueue.isEmpty()` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 146 | 347 | `` condition `!endLabelQueue.isEmpty()` → false `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 147 | 347 | `` drop ! of `!endLabelQueue.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 148 | 348 | `` delete `this.smartForRegularNodePortEndLabels(endLabelQueue, currentPortSide!,` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 149 | 351 | `` delete `endLabelQueue.clear();` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 150 | 352 | `` delete `currentPortSide = port.getSide();` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 151 | 357 | `` condition `portEndLabels !== null` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 152 | 357 | `` condition `portEndLabels !== null` → false `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 153 | 357 | `` `portEndLabels !== null`: !== → === `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 154 | 358 | `` delete `endLabelQueue.add(portEndLabels);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 155 | 363 | `` condition `!endLabelQueue.isEmpty()` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 156 | 363 | `` condition `!endLabelQueue.isEmpty()` → false `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 157 | 363 | `` drop ! of `!endLabelQueue.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 158 | 364 | `` delete `this.smartForRegularNodePortEndLabels(endLabelQueue, currentPortSide!,` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 159 | 378 | `` delete `devAssert(() => !endLabelQueue.isEmpty());` `` | survived | survived | equivalent, P9 |
| 160 | 378 | `` drop ! of `!endLabelQueue.isEmpty()` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 161 | 379 | `` delete `devAssert(() => portSide !== null);` `` | survived | survived | equivalent, P9 |
| 162 | 379 | `` `portSide !== null`: !== → === `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 163 | 381 | `` condition `endLabelQueue.size() === 2` → true `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 164 | 381 | `` condition `endLabelQueue.size() === 2` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 165 | 381 | `` `endLabelQueue.size() === 2`: === → !== `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 166 | 381 | `` literal 2 → 3 in `endLabelQueue.size() === 2` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(pipeline/realwor…) | = | killed |
| 167 | 383 | `` condition `portSide === PortSide.NORTH \|\| portSide === PortSide.EAST` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 168 | 383 | `` condition `portSide === PortSide.NORTH \|\| portSide === PortSide.EAST` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 169 | 383 | `` `portSide === PortSide.NORTH \|\| portSide === PortSide.EAST`: drop `portSide === PortSide.NORTH` `` | survived | killed (LayeredLabelsVectors: sites/LabelSideSelector/mutants/1) | killed |
| 170 | 383 | `` `portSide === PortSide.NORTH \|\| portSide === PortSide.EAST`: drop `portSide === PortSide.EAST` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 171 | 383 | `` `portSide === PortSide.NORTH`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 172 | 383 | `` `portSide === PortSide.EAST`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 173 | 384 | `` delete `this.applyLabelSideLabels(endLabelQueue.removeFirst(), LabelSide.ABOVE` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 174 | 385 | `` delete `this.applyLabelSideLabels(endLabelQueue.removeFirst(), LabelSide.BELOW` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 175 | 387 | `` delete `this.applyLabelSideLabels(endLabelQueue.removeFirst(), LabelSide.BELOW` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 176 | 388 | `` delete `this.applyLabelSideLabels(endLabelQueue.removeFirst(), LabelSide.ABOVE` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 177 | 392 | `` delete `this.applyLabelSideLabels(labelList, defaultSide);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 178 | 408 | `` condition `labelDummy.getType() === NodeType.LABEL` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/he…) | = | killed |
| 179 | 408 | `` condition `labelDummy.getType() === NodeType.LABEL` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 180 | 408 | `` `labelDummy.getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 181 | 409 | `` condition `labelDummy.isInlineEdgeLabel()` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 182 | 409 | `` condition `labelDummy.isInlineEdgeLabel()` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 183 | 411 | `` delete `labelDummy.setProperty(InternalProperties.LABEL_SIDE, effectiveSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 184 | 414 | `` condition `effectiveSide !== LabelSide.BELOW` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-905_beginLabelAb…) | = | killed |
| 185 | 414 | `` condition `effectiveSide !== LabelSide.BELOW` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 186 | 414 | `` `effectiveSide !== LabelSide.BELOW`: !== → === `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 187 | 415 | `` delete `this.movePorts(labelDummy, effectiveSide);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 188 | 426 | `` literal 0 → 1 in `portPos = 0` `` | survived | survived | equivalent, P6 |
| 189 | 427 | `` condition `effectiveSide === LabelSide.ABOVE` → true `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 190 | 427 | `` condition `effectiveSide === LabelSide.ABOVE` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 191 | 427 | `` `effectiveSide === LabelSide.ABOVE`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 192 | 428 | `` delete `portPos = labelDummy.getSize().y - Math.ceil(thickness / 2);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 193 | 428 | `` `labelDummy.getSize().y - Math.ceil(thickness / 2)`: - → + `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 194 | 428 | `` `thickness / 2`: / → * `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 195 | 428 | `` literal 2 → 3 in `thickness / 2` `` | survived | killed (LayeredLabelsVectors: sites/LabelSideSelector/mutants/2) | killed |
| 196 | 429 | `` condition `effectiveSide === LabelSide.INLINE` → true `` | survived | survived | equivalent, P7 |
| 197 | 429 | `` condition `effectiveSide === LabelSide.INLINE` → false `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 198 | 429 | `` `effectiveSide === LabelSide.INLINE`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 199 | 431 | `` delete `portPos = Math.ceil( labelDummy.getSize().y - labelDummy.getGraph()!.g` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 200 | 434 | `` `Math.ceil( labelDummy.getSize().y - labelDummy.getGraph()!.getProperty`: / → * `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 201 | 433 | `` `labelDummy.getSize().y - labelDummy.getGraph()!.getProperty(LayeredOpt`: - → + `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 202 | 433 | `` `labelDummy.getSize().y - labelDummy.getGraph()!.getProperty(LayeredOpt`: - → + `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 203 | 434 | `` literal 2 → 3 in `Math.ceil( labelDummy.getSize().y - labelDummy.getGraph()!.getProperty` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 204 | 435 | `` delete `labelDummy.getSize().y -= labelDummy.getGraph()!.getProperty(LayeredOp` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 205 | 435 | `` `labelDummy.getSize().y -= labelDummy.getGraph()!.getProperty(LayeredOp`: -= → += `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 206 | 436 | `` delete `labelDummy.getSize().y -= thickness;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 207 | 436 | `` `labelDummy.getSize().y -= thickness`: -= → += `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/ticket-471_verticalInli…) | = | killed |
| 208 | 440 | `` delete `port.getPosition().y = portPos;` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays scenarios/LabelSideSelector/ce…) | = | killed |
| 209 | 451 | `` delete `label.setProperty(InternalProperties.LABEL_SIDE, side);` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 210 | 462 | `` delete `label.setProperty(InternalProperties.LABEL_SIDE, side);` `` | killed (LabelSideSelectorTest: LabelSideSelectorTest testRemovedNodes [graphFile(realworld/ptolem…) | = | killed |
| 211 | 478 | `` drop ! of `!edge.getProperty(InternalProperties.REVERSED)` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 212 | 489 | `` delete `devAssert(() => labelDummy.getType() === NodeType.LABEL);` `` | survived | survived | equivalent, P9 |
| 213 | 489 | `` `labelDummy.getType() === NodeType.LABEL`: === → !== `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 214 | 490 | `` delete `devAssert(() => !labelDummy.getIncomingEdges()[Symbol.iterator]().next` `` | survived | survived | equivalent, P9 |
| 215 | 490 | `` drop ! of `!labelDummy.getIncomingEdges()[Symbol.iterator]().next().done` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 216 | 491 | `` delete `devAssert(() => !labelDummy.getOutgoingEdges()[Symbol.iterator]().next` `` | survived | survived | equivalent, P9 |
| 217 | 491 | `` drop ! of `!labelDummy.getOutgoingEdges()[Symbol.iterator]().next().done` `` | killed (LabelSideSelector: LabelSideSelector (oracle rows) replays models/edge_label_placement-ed…) | = | killed |
| 218 | 497 | `` `this.doesEdgePointRightEdge(incoming) \|\| this.doesEdgePointRightEdge(o`: drop `this.doesEdgePointRightEdge(incoming)` `` | survived | survived | equivalent, P8 |
| 219 | 497 | `` `this.doesEdgePointRightEdge(incoming) \|\| this.doesEdgePointRightEdge(o`: drop `this.doesEdgePointRightEdge(outgoing)` `` | survived | survived | equivalent, P8 |

## Why the survivors are equivalent

- **P1** (16). `applyLabelSideNode` repeats the test on `NodeType.LABEL` and does nothing for any other node.
- **P2** (86). Differs only for a run of exactly two dummies that is both the top and the bottom group, with its one label dummy first. The run then reaches the branch for two dummies, which also sets `ABOVE` on the first; the second is a long edge dummy, on which `applyLabelSideNode` does nothing.
- **P3** (100). As 86, mirrored: the one label dummy is last and gets `BELOW` in both branches.
- **P4** (125). The end ports are never null here: only `LABEL` and `LONG_EDGE` dummies arrive, and both get their ends when they are created (`plans/layered-labels/unreached.md`, the entry for `:305`).
- **P5** (127, 129). For an empty run the body does nothing: the length is not 2, the loop has no element, and clearing changes nothing.
- **P6** (188). `portPos` is overwritten for `ABOVE` and `INLINE`. `movePorts` is not called for `BELOW`, and no caller passes another side.
- **P7** (196). As 188: what is neither `BELOW` (not called) nor `ABOVE` (the branch before) is `INLINE`.
- **P8** (218, 219). The two edges at a label dummy come from one edge: `LongEdgeSplitter.splitEdge` copies its properties, `REVERSED` included. Both operands are equal.
- **P9** (60, 104, 159, 161, 212, 214, 216). The mutant deletes or weakens an `assert` (`devAssert`, off outside tests). It can only show in a state in which the assertion fails, and no such state is known: with assertions on, 6,000 random graphs fired none of them.
