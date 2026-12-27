<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `CommentPostprocessor`

115 mutants: 106 killed before #194, 6 more by its new tests and rows, 3 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `CommentPostprocessor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 23 | `` delete `monitor.begin('Comment post-processing', 1);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 2 | 23 | `` literal 1 → 2 in `monitor.begin('Comment post-processing', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentPostpro…) | killed |
| 3 | 31 | `` condition `topBoxes !== null \|\| bottomBoxes !== null` → true `` | survived | survived | equivalent, P1 |
| 4 | 31 | `` condition `topBoxes !== null \|\| bottomBoxes !== null` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 5 | 31 | `` `topBoxes !== null \|\| bottomBoxes !== null`: drop `topBoxes !== null` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 6 | 31 | `` `topBoxes !== null \|\| bottomBoxes !== null`: drop `bottomBoxes !== null` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 7 | 31 | `` `topBoxes !== null`: !== → === `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 8 | 31 | `` `bottomBoxes !== null`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 9 | 32 | `` delete `this.processNode(node, topBoxes, bottomBoxes);` `` | killed (CommentPostprocessorSites: CommentPostprocessor, box with an idle first port (Sc11) recon…) | = | killed |
| 10 | 34 | `` condition `topBoxes !== null` → true `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 11 | 34 | `` condition `topBoxes !== null` → false `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 12 | 34 | `` `topBoxes !== null`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 13 | 35 | `` delete `boxes.push(...topBoxes);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 14 | 38 | `` condition `bottomBoxes !== null` → true `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 15 | 38 | `` condition `bottomBoxes !== null` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 16 | 38 | `` `bottomBoxes !== null`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 17 | 39 | `` delete `boxes.push(...bottomBoxes);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 18 | 44 | `` delete `layer.getNodes().push(...boxes);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 19 | 47 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentPostpro…) | killed |
| 20 | 61 | `` condition `topBoxes !== null` → true `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 21 | 61 | `` condition `topBoxes !== null` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 22 | 61 | `` `topBoxes !== null`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 23 | 62 | `` delete `CommentPostprocessor.placeTopBoxes(node, topBoxes, commentCommentSpaci` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 24 | 65 | `` condition `bottomBoxes !== null` → true `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 25 | 65 | `` condition `bottomBoxes !== null` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 26 | 65 | `` `bottomBoxes !== null`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 27 | 66 | `` delete `CommentPostprocessor.placeBottomBoxes(node, bottomBoxes, commentCommen` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 28 | 77 | `` `commentCommentSpacing * (topBoxes.length - 1)`: * → / `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 29 | 77 | `` `topBoxes.length - 1`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 30 | 77 | `` literal 1 → 2 in `topBoxes.length - 1` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 31 | 78 | `` literal 0 → 1 in `maxHeight = 0` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 32 | 80 | `` delete `boxesWidth += box.getSize().x;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 33 | 80 | `` `boxesWidth += box.getSize().x`: += → -= `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 34 | 81 | `` delete `maxHeight = Math.max(maxHeight, box.getSize().y);` `` | killed (CommentPostprocessorSites: CommentPostprocessor, box with an idle first port (Sc11) recon…) | = | killed |
| 35 | 81 | `` `Math.max(maxHeight, box.getSize().y)`: max → min `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 36 | 85 | `` `nodePos.x - (boxesWidth - nodeSize.x) / 2`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 37 | 85 | `` `(boxesWidth - nodeSize.x) / 2`: / → * `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 38 | 85 | `` `boxesWidth - nodeSize.x`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 39 | 85 | `` literal 2 → 3 in `(boxesWidth - nodeSize.x) / 2` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 40 | 86 | `` `nodePos.y - margin.top + maxHeight`: + → - `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 41 | 86 | `` `nodePos.y - margin.top`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 42 | 87 | `` `nodeSize.x / (topBoxes.length + 1)`: / → * `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 43 | 87 | `` `topBoxes.length + 1`: + → - `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 44 | 87 | `` literal 1 → 2 in `topBoxes.length + 1` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 45 | 90 | `` delete `box.getPosition().x = x;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 46 | 91 | `` delete `box.getPosition().y = baseLine - box.getSize().y;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 47 | 91 | `` `baseLine - box.getSize().y`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 48 | 92 | `` delete `x += box.getSize().x + commentCommentSpacing;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 49 | 92 | `` `x += box.getSize().x + commentCommentSpacing`: += → -= `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 50 | 92 | `` `box.getSize().x + commentCommentSpacing`: + → - `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 51 | 95 | `` delete `boxPort.getPosition().x = box.getSize().x / 2 - boxPort.getAnchor().x;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 52 | 95 | `` `box.getSize().x / 2 - boxPort.getAnchor().x`: - → + `` | survived | killed (LayeredLabelsVectors: sites/CommentPostprocessor/mutants/1) | killed |
| 53 | 95 | `` `box.getSize().x / 2`: / → * `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 54 | 95 | `` literal 2 → 3 in `box.getSize().x / 2` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 55 | 96 | `` delete `boxPort.getPosition().y = box.getSize().y;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 56 | 98 | `` condition `nodePort.getDegree() === 1` → true `` | survived | survived | equivalent, P2 |
| 57 | 98 | `` condition `nodePort.getDegree() === 1` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 58 | 98 | `` `nodePort.getDegree() === 1`: === → !== `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 59 | 98 | `` literal 1 → 2 in `nodePort.getDegree() === 1` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 60 | 99 | `` delete `nodePort.getPosition().x = anchorX - nodePort.getAnchor().x;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 61 | 99 | `` `anchorX - nodePort.getAnchor().x`: - → + `` | killed (LayeredCompoundTwins: H3 twins: the compound processors pre dummyNodeMap.entrySet() (:129…) | = | killed |
| 62 | 100 | `` delete `nodePort.getPosition().y = 0;` `` | survived | killed (LayeredLabelsVectors: sites/CommentPostprocessor/mutants/1) | killed |
| 63 | 100 | `` literal 0 → 1 in `nodePort.getPosition().y = 0` `` | killed (CommentPostprocessorSites: CommentPostprocessor, box with an idle first port (Sc11) recon…) | = | killed |
| 64 | 101 | `` delete `nodePort.setNode(node);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 65 | 103 | `` delete `anchorX += anchorInc;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 66 | 103 | `` `anchorX += anchorInc`: += → -= `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 67 | 114 | `` `commentCommentSpacing * (bottomBoxes.length - 1)`: * → / `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 68 | 114 | `` `bottomBoxes.length - 1`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 69 | 114 | `` literal 1 → 2 in `bottomBoxes.length - 1` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 70 | 115 | `` literal 0 → 1 in `maxHeight = 0` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 71 | 117 | `` delete `boxesWidth += box.getSize().x;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 72 | 117 | `` `boxesWidth += box.getSize().x`: += → -= `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 73 | 118 | `` delete `maxHeight = Math.max(maxHeight, box.getSize().y);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 74 | 118 | `` `Math.max(maxHeight, box.getSize().y)`: max → min `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 75 | 122 | `` `nodePos.x - (boxesWidth - nodeSize.x) / 2`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 76 | 122 | `` `(boxesWidth - nodeSize.x) / 2`: / → * `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 77 | 122 | `` `boxesWidth - nodeSize.x`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 78 | 122 | `` literal 2 → 3 in `(boxesWidth - nodeSize.x) / 2` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 79 | 123 | `` `nodePos.y + nodeSize.y + margin.bottom - maxHeight`: - → + `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 80 | 123 | `` `nodePos.y + nodeSize.y + margin.bottom`: + → - `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 81 | 123 | `` `nodePos.y + nodeSize.y`: + → - `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 82 | 124 | `` `nodeSize.x / (bottomBoxes.length + 1)`: / → * `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 83 | 124 | `` `bottomBoxes.length + 1`: + → - `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 84 | 124 | `` literal 1 → 2 in `bottomBoxes.length + 1` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 85 | 127 | `` delete `box.getPosition().x = x;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 86 | 128 | `` delete `box.getPosition().y = baseLine;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 87 | 129 | `` delete `x += box.getSize().x + commentCommentSpacing;` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 88 | 129 | `` `x += box.getSize().x + commentCommentSpacing`: += → -= `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 89 | 129 | `` `box.getSize().x + commentCommentSpacing`: + → - `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 90 | 132 | `` delete `boxPort.getPosition().x = box.getSize().x / 2 - boxPort.getAnchor().x;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 91 | 132 | `` `box.getSize().x / 2 - boxPort.getAnchor().x`: - → + `` | survived | killed (LayeredLabelsVectors: sites/CommentPostprocessor/mutants/2) | killed |
| 92 | 132 | `` `box.getSize().x / 2`: / → * `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 93 | 132 | `` literal 2 → 3 in `box.getSize().x / 2` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 94 | 133 | `` delete `boxPort.getPosition().y = 0;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 95 | 133 | `` literal 0 → 1 in `boxPort.getPosition().y = 0` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 96 | 135 | `` condition `nodePort.getDegree() === 1` → true `` | survived | survived | equivalent, P2 |
| 97 | 135 | `` condition `nodePort.getDegree() === 1` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 98 | 135 | `` `nodePort.getDegree() === 1`: === → !== `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 99 | 135 | `` literal 1 → 2 in `nodePort.getDegree() === 1` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 100 | 136 | `` delete `nodePort.getPosition().x = anchorX - nodePort.getAnchor().x;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 101 | 136 | `` `anchorX - nodePort.getAnchor().x`: - → + `` | survived | killed (LayeredLabelsVectors: sites/CommentPreprocessor/mutants/2) | killed |
| 102 | 137 | `` delete `nodePort.getPosition().y = nodeSize.y;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 103 | 138 | `` delete `nodePort.setNode(node);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 104 | 140 | `` delete `anchorX += anchorInc;` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 105 | 140 | `` `anchorX += anchorInc`: += → -= `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 106 | 156 | `` literal 0 → 1 in `port.getOutgoingEdges()[0]` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 107 | 157 | `` condition `outgoing !== undefined` → true `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 108 | 157 | `` condition `outgoing !== undefined` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 109 | 157 | `` `outgoing !== undefined`: !== → === `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 110 | 159 | `` delete `outgoing.setTarget(nodePort);` `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 111 | 162 | `` literal 0 → 1 in `port.getIncomingEdges()[0]` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |
| 112 | 163 | `` condition `incoming !== undefined` → true `` | killed (CommentPostprocessorSites: CommentPostprocessor, box with an idle first port (Sc11) recon…) | = | killed |
| 113 | 163 | `` condition `incoming !== undefined` → false `` | killed (CommentPostprocessorTest: CommentPostprocessorTest testSpacings [graphFile(labels/tests/l…) | = | killed |
| 114 | 163 | `` `incoming !== undefined`: !== → === `` | killed (CommentPostprocessorSites: CommentPostprocessor, box with an idle first port (Sc11) recon…) | = | killed |
| 115 | 165 | `` delete `incoming.setSource(nodePort);` `` | killed (CommentPostprocessor: CommentPostprocessor (oracle rows) replays scenarios/CommentPostpro…) | = | killed |

## Why the survivors are equivalent

- **P1** (3). `processNode` tests both lists again and does nothing without them.
- **P2** (56, 96). The degree is always 1: the port had one edge, the preprocessor removed it and `getBoxPort` attaches it again (`plans/layered-labels/unreached.md`, the entry for `:98` and `:135`).
