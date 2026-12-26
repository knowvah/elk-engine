<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `CommentPreprocessor`

165 mutants: 138 killed before #194, 20 more by its new tests and rows, 7 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `CommentPreprocessor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 34 | `` delete `monitor.begin('Comment pre-processing', 1);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) lays the box out…) | = | killed |
| 2 | 34 | `` literal 1 → 2 in `monitor.begin('Comment pre-processing', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentPreproc…; 3 cases) | killed |
| 3 | 36 | `` literal 0 → 1 in `commentBoxCount = 0` `` | survived | killed (LabelProcessorsMonitor: CommentPreprocessor: the log line (CommentPreprocessor.java:110-1…) | killed |
| 4 | 40 | `` condition `nodeIter.hasNext()` → false `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 5 | 42 | `` condition `node.getProperty(LayeredOptions.COMMENT_BOX)` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 6 | 42 | `` condition `node.getProperty(LayeredOptions.COMMENT_BOX)` → false `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 7 | 43 | `` delete `commentBoxCount++;` `` | survived | killed (LabelProcessorsMonitor: CommentPreprocessor: the log line (CommentPreprocessor.java:110-1…) | killed |
| 8 | 48 | `` condition `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 9 | 48 | `` condition `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===` → false `` | killed (the test run breaks) | = | killed |
| 10 | 48 | `` `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===`: drop `connection.edgeCount === 1 && connection.opposite… `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 11 | 48 | `` `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===`: drop `!connection.oppositePort!.getNode()!.getProperty(… `` | killed (LayeredCompoundSites: layered-compound sites rows names lines on which a branch of the na…) | = | killed |
| 12 | 48 | `` `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===`: drop `connection.edgeCount === 1` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 13 | 48 | `` `connection.edgeCount === 1 && connection.oppositePort!.getDegree() ===`: drop `connection.oppositePort!.getDegree() === 1` `` | killed (LayeredCompoundSites: layered-compound sites rows names lines on which a branch of the na…) | = | killed |
| 14 | 48 | `` `connection.edgeCount === 1`: === → !== `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 15 | 48 | `` literal 1 → 2 in `connection.edgeCount === 1` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 16 | 49 | `` `connection.oppositePort!.getDegree() === 1`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 17 | 49 | `` literal 1 → 2 in `connection.oppositePort!.getDegree() === 1` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 18 | 50 | `` drop ! of `!connection.oppositePort!.getNode()!.getProperty(LayeredOptions.COMMEN` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 19 | 53 | `` delete `this.processBox(node, connection.edge!, connection.oppositePort!, conn` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 20 | 54 | `` delete `nodeIter.remove();` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 21 | 58 | `` delete `re.reverse(layeredGraph, true);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 22 | 58 | `` literal true → false in `re.reverse(layeredGraph, true)` `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/5) | killed |
| 23 | 64 | `` condition `monitor.isLoggingEnabled()` → true `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentPreproc…; 2 cases) | killed |
| 24 | 64 | `` condition `monitor.isLoggingEnabled()` → false `` | survived | killed (LabelProcessorsMonitor: CommentPreprocessor: the log line (CommentPreprocessor.java:110-1…) | killed |
| 25 | 65 | `` delete `monitor.log(`Found ${commentBoxCount} comment boxes`);` `` | survived | killed (LabelProcessorsMonitor: CommentPreprocessor: the log line (CommentPreprocessor.java:110-1…) | killed |
| 26 | 68 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentPreproc…; 3 cases) | killed |
| 27 | 73 | `` literal 0 → 1 in `edgeCount: 0` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 28 | 75 | `` delete `connection.edgeCount += port.getDegree();` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 29 | 75 | `` `connection.edgeCount += port.getDegree()`: += → -= `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 30 | 76 | `` condition `port.getIncomingEdges().length === 1` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 31 | 76 | `` condition `port.getIncomingEdges().length === 1` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 32 | 76 | `` `port.getIncomingEdges().length === 1`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 33 | 76 | `` literal 1 → 2 in `port.getIncomingEdges().length === 1` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 34 | 77 | `` delete `connection.edge = port.getIncomingEdges()[0]!;` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 35 | 77 | `` literal 0 → 1 in `port.getIncomingEdges()[0]` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 36 | 78 | `` delete `connection.oppositePort = connection.edge.getSource();` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 37 | 80 | `` condition `port.getOutgoingEdges().length === 1` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 38 | 80 | `` condition `port.getOutgoingEdges().length === 1` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 39 | 80 | `` `port.getOutgoingEdges().length === 1`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 40 | 80 | `` literal 1 → 2 in `port.getOutgoingEdges().length === 1` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 41 | 81 | `` delete `connection.edge = port.getOutgoingEdges()[0]!;` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 42 | 81 | `` literal 0 → 1 in `port.getOutgoingEdges()[0]` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 43 | 82 | `` delete `connection.oppositePort = connection.edge.getTarget();` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 44 | 93 | `` condition `outedge.getTarget()!.getOutgoingEdges().length > 0` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 45 | 93 | `` condition `outedge.getTarget()!.getOutgoingEdges().length > 0` → false `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 46 | 93 | `` `outedge.getTarget()!.getOutgoingEdges().length > 0`: > → >= `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 47 | 93 | `` literal 0 → 1 in `outedge.getTarget()!.getOutgoingEdges().length > 0` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 48 | 94 | `` delete `revEdges.push(outedge);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 49 | 99 | `` condition `inedge.getSource()!.getIncomingEdges().length > 0` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 50 | 99 | `` condition `inedge.getSource()!.getIncomingEdges().length > 0` → false `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 51 | 99 | `` `inedge.getSource()!.getIncomingEdges().length > 0`: > → >= `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 52 | 99 | `` literal 0 → 1 in `inedge.getSource()!.getIncomingEdges().length > 0` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 53 | 100 | `` delete `revEdges.push(inedge);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, oddly connected box (Sc9) marks exactly e0…) | = | killed |
| 54 | 117 | `` literal false → true in `onlyTop = false` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 55 | 118 | `` literal false → true in `onlyBottom = false` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 56 | 119 | `` condition `realNode.getProperty(LayeredOptions.PORT_CONSTRAINTS).isSideFixed()` → true `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/4) | killed |
| 57 | 119 | `` condition `realNode.getProperty(LayeredOptions.PORT_CONSTRAINTS).isSideFixed()` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 58 | 121 | `` delete `onlyTop = sides.hasSouth && !sides.hasNorth;` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 59 | 121 | `` `sides.hasSouth && !sides.hasNorth`: drop `sides.hasSouth` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/LabelManagementProcessor/center/wide/RIGHT) | = | killed |
| 60 | 121 | `` `sides.hasSouth && !sides.hasNorth`: drop `!sides.hasNorth` `` | survived | survived | equivalent, P1 |
| 61 | 121 | `` drop ! of `!sides.hasNorth` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 62 | 122 | `` delete `onlyBottom = sides.hasNorth && !sides.hasSouth;` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 63 | 122 | `` `sides.hasNorth && !sides.hasSouth`: drop `sides.hasNorth` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 64 | 122 | `` `sides.hasNorth && !sides.hasSouth`: drop `!sides.hasSouth` `` | survived | survived | equivalent, P1 |
| 65 | 122 | `` drop ! of `!sides.hasSouth` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 66 | 126 | `` condition `topFirst` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 67 | 126 | `` condition `topFirst` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 68 | 131 | `` delete `boxList.push(box);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 69 | 134 | `` delete `box.setProperty(InternalProperties.COMMENT_CONN_PORT, oppositePort);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, four boxes on one node (Sc10) files c0 and…) | = | killed |
| 70 | 135 | `` delete `CommentPreprocessor.detach(edge, oppositePort);` `` | killed (CommentPreprocessorSites: CommentPreprocessor, four boxes on one node (Sc10) files c0 and…) | = | killed |
| 71 | 140 | `` condition `!onlyTop && !onlyBottom && realNode.getLabels().length > 0` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 72 | 140 | `` condition `!onlyTop && !onlyBottom && realNode.getLabels().length > 0` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 73 | 140 | `` `!onlyTop && !onlyBottom && realNode.getLabels().length > 0`: drop `!onlyTop && !onlyBottom` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/LabelManagementProcessor/center/wide/DOWN) | = | killed |
| 74 | 140 | `` `!onlyTop && !onlyBottom && realNode.getLabels().length > 0`: drop `realNode.getLabels().length > 0` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 75 | 140 | `` `!onlyTop && !onlyBottom`: drop `!onlyTop` `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/6) | killed |
| 76 | 140 | `` `!onlyTop && !onlyBottom`: drop `!onlyBottom` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/LabelManagementProcessor/center/wide/DOWN) | = | killed |
| 77 | 140 | `` drop ! of `!onlyTop` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 78 | 140 | `` drop ! of `!onlyBottom` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 79 | 140 | `` `realNode.getLabels().length > 0`: > → >= `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 80 | 140 | `` literal 0 → 1 in `realNode.getLabels().length > 0` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 81 | 141 | `` literal 0 → 1 in `labelPos = 0` `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/3) | killed |
| 82 | 143 | `` delete `labelPos += label.getPosition().y + label.getSize().y / 2;` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 83 | 143 | `` `labelPos += label.getPosition().y + label.getSize().y / 2`: += → -= `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 84 | 143 | `` `label.getPosition().y + label.getSize().y / 2`: + → - `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/1) | killed |
| 85 | 143 | `` `label.getSize().y / 2`: / → * `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 86 | 143 | `` literal 2 → 3 in `label.getSize().y / 2` `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/1) | killed |
| 87 | 145 | `` delete `labelPos /= realNode.getLabels().length;` `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/2) | killed |
| 88 | 146 | `` `labelPos >= realNode.getSize().y / 2`: >= → > `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/1) | killed |
| 89 | 146 | `` `realNode.getSize().y / 2`: / → * `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 90 | 146 | `` literal 2 → 3 in `realNode.getSize().y / 2` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 91 | 148 | `` drop ! of `!onlyBottom` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 92 | 153 | `` condition `edge.getTarget() === oppositePort` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 93 | 153 | `` condition `edge.getTarget() === oppositePort` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 94 | 153 | `` `edge.getTarget() === oppositePort`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 95 | 154 | `` delete `edge.setTarget(null);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 96 | 155 | `` condition `oppositePort.getDegree() === 0` → true `` | survived | survived | equivalent, P2 |
| 97 | 155 | `` condition `oppositePort.getDegree() === 0` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 98 | 155 | `` `oppositePort.getDegree() === 0`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 99 | 155 | `` literal 0 → 1 in `oppositePort.getDegree() === 0` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 100 | 156 | `` delete `oppositePort.setNode(null);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 101 | 158 | `` delete `CommentPreprocessor.removeHierarchicalPortDummyNode(oppositePort);` `` | killed (LayeredCompoundTwins: H3 twins: the compound processors pre dummyNodeMap.entrySet() (:129…) | = | killed |
| 102 | 160 | `` delete `edge.setSource(null);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 103 | 161 | `` condition `oppositePort.getDegree() === 0` → true `` | survived | survived | equivalent, P2 |
| 104 | 161 | `` condition `oppositePort.getDegree() === 0` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 105 | 161 | `` `oppositePort.getDegree() === 0`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 106 | 161 | `` literal 0 → 1 in `oppositePort.getDegree() === 0` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 107 | 162 | `` delete `oppositePort.setNode(null);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 108 | 165 | `` delete `edge.getBendPoints().clear();` `` | survived | survived | equivalent, P3 |
| 109 | 172 | `` condition `!port2.getNode()!.getProperty(LayeredOptions.COMMENT_BOX)` → true `` | survived | killed (LayeredLabelsVectors: sites/CommentPostprocessor/mutants/1) | killed |
| 110 | 172 | `` condition `!port2.getNode()!.getProperty(LayeredOptions.COMMENT_BOX)` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 111 | 172 | `` drop ! of `!port2.getNode()!.getProperty(LayeredOptions.COMMENT_BOX)` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 112 | 173 | `` condition `port1.getSide() === PortSide.NORTH` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 113 | 173 | `` condition `port1.getSide() === PortSide.NORTH` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 114 | 173 | `` `port1.getSide() === PortSide.NORTH`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 115 | 174 | `` literal true → false in `hasNorth: true` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 116 | 174 | `` literal false → true in `hasSouth: false` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 117 | 176 | `` condition `port1.getSide() === PortSide.SOUTH` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 118 | 176 | `` condition `port1.getSide() === PortSide.SOUTH` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 119 | 176 | `` `port1.getSide() === PortSide.SOUTH`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 120 | 177 | `` literal false → true in `hasNorth: false` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 121 | 177 | `` literal true → false in `hasSouth: true` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 122 | 182 | `` literal false → true in `hasNorth: false` `` | killed (LayeredCompoundTwins: H3 twins: the compound processors pre dummyNodeMap.entrySet() (:129…) | = | killed |
| 123 | 182 | `` literal false → true in `hasSouth: false` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/LabelManagementProcessor/center/wide/RIGHT) | = | killed |
| 124 | 188 | `` condition `topBoxes === null` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 125 | 188 | `` condition `topBoxes === null` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 126 | 188 | `` `topBoxes === null`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 127 | 190 | `` condition `onlyTop` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 128 | 190 | `` condition `onlyTop` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 129 | 194 | `` condition `bottomBoxes === null` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 130 | 194 | `` condition `bottomBoxes === null` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 131 | 194 | `` `bottomBoxes === null`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 132 | 197 | `` condition `topBoxes.length <= bottomBoxes.length` → true `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 133 | 197 | `` condition `topBoxes.length <= bottomBoxes.length` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 134 | 197 | `` `topBoxes.length <= bottomBoxes.length`: <= → < `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 135 | 203 | `` condition `bottomBoxes === null` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 136 | 203 | `` condition `bottomBoxes === null` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 137 | 203 | `` `bottomBoxes === null`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 138 | 205 | `` condition `onlyBottom` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 139 | 205 | `` condition `onlyBottom` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 140 | 209 | `` condition `topBoxes === null` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, four boxes on one node (Sc10) files c0 and…) | = | killed |
| 141 | 209 | `` condition `topBoxes === null` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 142 | 209 | `` `topBoxes === null`: === → !== `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 143 | 212 | `` condition `bottomBoxes.length <= topBoxes.length` → true `` | killed (CommentPreprocessorSites: CommentPreprocessor, four boxes on one node (Sc10) files c0 and…) | = | killed |
| 144 | 212 | `` condition `bottomBoxes.length <= topBoxes.length` → false `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 145 | 212 | `` `bottomBoxes.length <= topBoxes.length`: <= → < `` | killed (CommentPreprocessorSites: CommentPreprocessor, four boxes on one node (Sc10) files c0 and…) | = | killed |
| 146 | 218 | `` delete `realNode.setProperty(property, boxList);` `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 147 | 225 | `` condition `dummy !== null` → true `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 148 | 225 | `` condition `dummy !== null` → false `` | killed (LayeredCompoundVectors: sites rows sites/CommentPreprocessor/hierarchicalPortDummy/lone) | = | killed |
| 149 | 225 | `` `dummy !== null`: !== → === `` | killed (CommentPreprocessor: CommentPreprocessor (oracle rows) replays scenarios/CommentPreproces…) | = | killed |
| 150 | 229 | `` condition `index >= 0` → true `` | survived | survived | equivalent, P4 |
| 151 | 229 | `` condition `index >= 0` → false `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 152 | 229 | `` `index >= 0`: >= → > `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 153 | 229 | `` literal 0 → 1 in `index >= 0` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 154 | 230 | `` delete `nodes.splice(index, 1);` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 155 | 230 | `` literal 1 → 2 in `nodes.splice(index, 1)` `` | survived | killed (CommentPreprocessorPortDummy: CommentPreprocessor, the port dummy of a detached comment k…) | killed |
| 156 | 232 | `` condition `nodes.length === 0` → true `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 157 | 232 | `` condition `nodes.length === 0` → false `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 158 | 232 | `` `nodes.length === 0`: === → !== `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 159 | 232 | `` literal 0 → 1 in `nodes.length === 0` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 160 | 235 | `` condition `layerIndex >= 0` → true `` | survived | survived | equivalent, P4 |
| 161 | 235 | `` condition `layerIndex >= 0` → false `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 162 | 235 | `` `layerIndex >= 0`: >= → > `` | survived | killed (CommentPreprocessorPortDummy: CommentPreprocessor, the port dummy of a detached comment r…) | killed |
| 163 | 235 | `` literal 0 → 1 in `layerIndex >= 0` `` | survived | killed (CommentPreprocessorPortDummy: CommentPreprocessor, the port dummy of a detached comment r…) | killed |
| 164 | 236 | `` delete `layers.splice(layerIndex, 1);` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/CommentPreprocessor/hierarchicalP…) | = | killed |
| 165 | 236 | `` literal 1 → 2 in `layers.splice(layerIndex, 1)` `` | survived | killed (CommentPreprocessorPortDummy: CommentPreprocessor, the port dummy of a detached comment r…) | killed |

## Why the survivors are equivalent

- **P1** (60, 64). `scanSides` returns at the first connection it finds and never reports both sides.
- **P2** (96, 103). The opposite port had degree 1 (tested in `process`) and has just lost that edge.
- **P3** (108). The edge has no bend points yet. The importer keeps original ones in the property `ORIGINAL_BENDPOINTS`, not on the edge (`ElkGraphImporterEdges.copyOriginalBendPoints`), and this processor runs before phase 1. Also laid out with recorded bend points: 30 combinations of interactive strategies and routings, no difference.
- **P4** (150, 160). Guards of the port for `List.remove(Object)`. The element is in the list: the layer of a node holds the node, and the graph of a layer holds the layer.
