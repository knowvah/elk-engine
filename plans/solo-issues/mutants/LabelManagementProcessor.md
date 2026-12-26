<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `LabelManagementProcessor`

79 mutants: 60 killed before #194, 14 more by its new tests and rows, 5 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `LabelManagementProcessor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 29 | `` literal 20 → 21 in `private static readonly MIN_WIDTH_PORT_LABELS = 20;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 2 | 31 | `` literal 40 → 41 in `private static readonly MIN_WIDTH_NODE_LABELS = 40;` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 3 | 33 | `` literal 60 → 61 in `static readonly MIN_WIDTH_EDGE_LABELS = 60;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 4 | 46 | `` delete `this.#centerLabels = centerLabels;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 5 | 51 | `` delete `monitor.begin('Label management', 1);` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments site, T17a…) | = | killed |
| 6 | 51 | `` literal 1 → 2 in `monitor.begin('Label management', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelManagemen…) | killed |
| 7 | 56 | `` condition `labelManager !== null` → true `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor, the guards leaves the labels of …) | killed |
| 8 | 56 | `` condition `labelManager !== null` → false `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 9 | 56 | `` `labelManager !== null`: !== → === `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 10 | 60 | `` condition `this.#centerLabels` → true `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 11 | 60 | `` condition `this.#centerLabels` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 12 | 61 | `` delete `this.manageCenterLabels(layeredGraph, labelManager, edgeLabelSpacing, ` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 13 | 63 | `` delete `this.manageNonCenterLabels(layeredGraph, labelManager, labelLabelSpaci` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 14 | 67 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor LabelManagemen…) | killed |
| 15 | 85 | `` condition `node.getType() === NodeType.NORMAL` → true `` | survived | survived | equivalent, P1 |
| 16 | 85 | `` condition `node.getType() === NodeType.NORMAL` → false `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 17 | 85 | `` `node.getType() === NodeType.NORMAL`: === → !== `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 18 | 86 | `` delete `this.manageNodePortAndCommentLabels(node, labelManager, labelLabelSpac` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 19 | 92 | `` delete `LabelManagementProcessor.doManageLabels( labelManager, edge.getLabels(` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 20 | 96 | `` literal 0 → 1 in `LabelManagementProcessor.doManageLabels( labelManager, edge.getLabels(` `` | survived | survived | equivalent, P2 |
| 21 | 117 | `` delete `LabelManagementProcessor.doManageLabels( labelManager, node.getLabels(` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 22 | 127 | `` delete `LabelManagementProcessor.doManageLabels( labelManager, port.getLabels(` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 23 | 136 | `` delete `this.manageAttachedComments(node, labelManager, verticalLayout);` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 24 | 147 | `` condition `node.hasProperty(InternalProperties.TOP_COMMENTS)` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 25 | 147 | `` condition `node.hasProperty(InternalProperties.TOP_COMMENTS)` → false `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 26 | 148 | `` delete `this.doManageAttachedCommentLabels( labelManager, node.getProperty(Int` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 27 | 156 | `` condition `node.hasProperty(InternalProperties.BOTTOM_COMMENTS)` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 28 | 156 | `` condition `node.hasProperty(InternalProperties.BOTTOM_COMMENTS)` → false `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 29 | 157 | `` delete `this.doManageAttachedCommentLabels( labelManager, node.getProperty(Int` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 30 | 179 | `` condition `commentNode.getLabels().length === 0` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 31 | 179 | `` condition `commentNode.getLabels().length === 0` → false `` | survived | survived | equivalent, P3 |
| 32 | 179 | `` `commentNode.getLabels().length === 0`: === → !== `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 33 | 179 | `` literal 0 → 1 in `commentNode.getLabels().length === 0` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 34 | 180 | `` delete `continue;` `` | survived | survived | equivalent, P3 |
| 35 | 183 | `` delete `LabelManagementProcessor.doManageLabels( labelManager, commentNode.get` `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 36 | 187 | `` literal 0 → 1 in `LabelManagementProcessor.doManageLabels( labelManager, commentNode.get` `` | survived | survived | equivalent, P2 |
| 37 | 212 | `` `Math.max( LabelManagementProcessor.MIN_WIDTH_EDGE_LABELS, LGraphUtil.f`: max → min `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 38 | 214 | `` literal false → true in `LGraphUtil.findMaxNonDummyNodeWidth(layer, false)` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 39 | 218 | `` condition `node.getType() === NodeType.LABEL` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 40 | 218 | `` condition `node.getType() === NodeType.LABEL` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 41 | 218 | `` `node.getType() === NodeType.LABEL`: === → !== `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments site, T17a…) | = | killed |
| 42 | 235 | `` delete `node.getSize().x = spaceRequiredForLabels.x;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 43 | 236 | `` delete `node.getSize().y = spaceRequiredForLabels.y + edgeThickness + edgeLabe` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 44 | 236 | `` `spaceRequiredForLabels.y + edgeThickness + edgeLabelSpacing`: + → - `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 45 | 236 | `` `spaceRequiredForLabels.y + edgeThickness`: + → - `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 46 | 268 | `` condition `labelList.length > 0` → true `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor, the guards asks for no space, no…; 2 cases) | killed |
| 47 | 268 | `` condition `labelList.length > 0` → false `` | killed (the test run breaks) | = | killed |
| 48 | 268 | `` `labelList.length > 0`: > → >= `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor, the guards asks for no space, no…; 2 cases) | killed |
| 49 | 268 | `` literal 0 → 1 in `labelList.length > 0` `` | killed (the test run breaks) | = | killed |
| 50 | 273 | `` condition `verticalLayout` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 51 | 273 | `` condition `verticalLayout` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 52 | 274 | `` delete `requiredLabelSpace.x += labelLabelSpacing + label.getSize().x;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 53 | 274 | `` `requiredLabelSpace.x += labelLabelSpacing + label.getSize().x`: += → -= `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 54 | 274 | `` `labelLabelSpacing + label.getSize().x`: + → - `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 55 | 275 | `` delete `requiredLabelSpace.y = Math.max(requiredLabelSpace.y, labelSize.y);` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 56 | 275 | `` `Math.max(requiredLabelSpace.y, labelSize.y)`: max → min `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 57 | 277 | `` delete `requiredLabelSpace.x = Math.max(requiredLabelSpace.x, labelSize.x);` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 58 | 277 | `` `Math.max(requiredLabelSpace.x, labelSize.x)`: max → min `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 59 | 278 | `` delete `requiredLabelSpace.y += labelLabelSpacing + label.getSize().y;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 60 | 278 | `` `requiredLabelSpace.y += labelLabelSpacing + label.getSize().y`: += → -= `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 61 | 278 | `` `labelLabelSpacing + label.getSize().y`: + → - `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 62 | 283 | `` condition `verticalLayout` → true `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/1; 3 cases) | killed |
| 63 | 283 | `` condition `verticalLayout` → false `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/2; 2 cases) | killed |
| 64 | 284 | `` delete `requiredLabelSpace.x -= labelLabelSpacing;` `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/2; 2 cases) | killed |
| 65 | 284 | `` `requiredLabelSpace.x -= labelLabelSpacing`: -= → += `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/2; 2 cases) | killed |
| 66 | 286 | `` delete `requiredLabelSpace.y -= labelLabelSpacing;` `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/1; 3 cases) | killed |
| 67 | 286 | `` `requiredLabelSpace.y -= labelLabelSpacing`: -= → += `` | survived | killed (LayeredLabelsVectors: sites/LabelManagementProcessor/mutants/1; 3 cases) | killed |
| 68 | 310 | `` condition `origin !== null` → true `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor, the guards does not ask the mana…) | killed |
| 69 | 310 | `` condition `origin !== null` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 70 | 310 | `` `origin !== null`: !== → === `` | killed (LabelManagementProcessorSites: LabelManagementProcessor (the attached comments, internal …) | = | killed |
| 71 | 313 | `` condition `newSize !== null` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 72 | 313 | `` condition `newSize !== null` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 73 | 313 | `` `newSize !== null`: !== → === `` | killed (the test run breaks) | = | killed |
| 74 | 314 | `` condition `verticalLayout` → true `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 75 | 314 | `` condition `verticalLayout` → false `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 76 | 316 | `` delete `labelSize.x = newSize.y;` `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor.doManageLabels, both dimensions o…) | killed |
| 77 | 317 | `` delete `labelSize.y = newSize.x;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 78 | 319 | `` delete `labelSize.x = newSize.x;` `` | killed (LabelManagementProcessor: LabelManagementProcessor (oracle rows) replays scenarios/LabelM…) | = | killed |
| 79 | 320 | `` delete `labelSize.y = newSize.y;` `` | survived | killed (LabelManagementProcessorSizes: LabelManagementProcessor.doManageLabels, both dimensions o…) | killed |

## Why the survivors are equivalent

- **P1** (15). The method then also sees dummy nodes, which have no labels of their own, no port labels and no comments at this point.
- **P2** (20, 36). The spacing only enters the returned size, which these two callers ignore.
- **P3** (31, 34). `doManageLabels` does nothing for an empty list, and the result is ignored.
