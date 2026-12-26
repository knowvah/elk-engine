<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `EndLabelPostprocessor`

19 mutants: 13 killed before #194, 2 more by its new tests and rows, 4 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `EndLabelPostprocessor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 26 | `` delete `monitor.begin('End label post-processing', 1);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 2 | 26 | `` literal 1 → 2 in `monitor.begin('End label post-processing', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor EndLabelPostpr…) | killed |
| 3 | 32 | `` condition `(node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXT` → true `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 4 | 32 | `` condition `(node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXT` → false `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 5 | 32 | `` `(node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXT`: drop `(node.getType() === NodeType.NORMAL \|\| node.getTy… `` | survived | survived | equivalent, P1 |
| 6 | 32 | `` `(node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXT`: drop `node.hasProperty(InternalProperties.END_LABELS)` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 7 | 32 | `` `node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXTE`: drop `node.getType() === NodeType.NORMAL` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 8 | 32 | `` `node.getType() === NodeType.NORMAL \|\| node.getType() === NodeType.EXTE`: drop `node.getType() === NodeType.EXTERNAL_PORT` `` | killed (LayeredLabelsVectors: full rows full/labels/ticket-905_beginLabelAboveEdge/default) | = | killed |
| 9 | 32 | `` `node.getType() === NodeType.NORMAL`: === → !== `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 10 | 32 | `` `node.getType() === NodeType.EXTERNAL_PORT`: === → !== `` | killed (LayeredLabelsVectors: full rows full/labels/ticket-905_beginLabelAboveEdge/default) | = | killed |
| 11 | 35 | `` delete `this.processNode(node);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 12 | 40 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor EndLabelPostpr…) | killed |
| 13 | 45 | `` delete `devAssert(() => node.hasProperty(InternalProperties.END_LABELS));` `` | survived | survived | equivalent, P3 |
| 14 | 49 | `` delete `devAssert(() => endLabelCells.size > 0);` `` | survived | survived | equivalent, P3 |
| 15 | 49 | `` `endLabelCells.size > 0`: > → >= `` | survived | survived | equivalent, P2 |
| 16 | 49 | `` literal 0 → 1 in `endLabelCells.size > 0` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 17 | 55 | `` delete `labelCellRect.move(nodePos);` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 18 | 57 | `` delete `labelCell.applyLabelLayout();` `` | killed (LayeredLabelsVectors: full rows full/labels/edge_label_placement-edgeLabelSideSelection01…) | = | killed |
| 19 | 61 | `` delete `node.setProperty(InternalProperties.END_LABELS, null);` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |

## Why the survivors are equivalent

- **P1** (5). `END_LABELS` is set only by `EndLabelPreprocessor`, on nodes of these two types.
- **P2** (15). The comparison is inside an assertion that holds with `>`, so it holds with `>=`.
- **P3** (13, 14). The mutant deletes or weakens an `assert` (`devAssert`, off outside tests). It can only show in a state in which the assertion fails, and no such state is known: with assertions on, 6,000 random graphs fired none of them.
