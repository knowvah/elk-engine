<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `CommentNodeMarginCalculator`

52 mutants: 45 killed before #194, 3 more by its new tests and rows, 4 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `CommentNodeMarginCalculator.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 24 | `` delete `monitor.begin('Node margin calculation', 1);` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 2 | 24 | `` literal 1 → 2 in `monitor.begin('Node margin calculation', 1)` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentNodeMar…) | killed |
| 3 | 29 | `` delete `this.processComments(lnode);` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 4 | 33 | `` delete `monitor.done();` `` | survived | killed (LabelProcessorsMonitor: label and comment processors: the progress monitor CommentNodeMar…) | killed |
| 5 | 47 | `` condition `topBoxes === null && bottomBoxes === null` → true `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 6 | 47 | `` condition `topBoxes === null && bottomBoxes === null` → false `` | survived | survived | equivalent, P1 |
| 7 | 47 | `` `topBoxes === null && bottomBoxes === null`: drop `topBoxes === null` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 8 | 47 | `` `topBoxes === null && bottomBoxes === null`: drop `bottomBoxes === null` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 9 | 47 | `` `topBoxes === null`: === → !== `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 10 | 47 | `` `bottomBoxes === null`: === → !== `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 11 | 49 | `` delete return `` | survived | survived | equivalent, P1 |
| 12 | 57 | `` literal 0 → 1 in `topWidth = 0` `` | survived | killed (LayeredLabelsVectors: sites/CommentNodeMarginCalculator/mutants/1) | killed |
| 13 | 58 | `` condition `topBoxes !== null` → true `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 14 | 58 | `` condition `topBoxes !== null` → false `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 15 | 58 | `` `topBoxes !== null`: !== → === `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 16 | 60 | `` delete `topWidth = extent.width + commentCommentSpacing * (topBoxes.length - 1` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 17 | 60 | `` `extent.width + commentCommentSpacing * (topBoxes.length - 1)`: + → - `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 18 | 60 | `` `commentCommentSpacing * (topBoxes.length - 1)`: * → / `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 19 | 60 | `` `topBoxes.length - 1`: - → + `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 20 | 60 | `` literal 1 → 2 in `topBoxes.length - 1` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 21 | 61 | `` delete `margin.top += extent.maxHeight + commentNodeSpacing;` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 22 | 61 | `` `margin.top += extent.maxHeight + commentNodeSpacing`: += → -= `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 23 | 61 | `` `extent.maxHeight + commentNodeSpacing`: + → - `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 24 | 65 | `` literal 0 → 1 in `bottomWidth = 0` `` | killed (LayeredLabelsVectors: full rows full/labels/comment_boxes-multiple_comments/default) | = | killed |
| 25 | 66 | `` condition `bottomBoxes !== null` → true `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 26 | 66 | `` condition `bottomBoxes !== null` → false `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 27 | 66 | `` `bottomBoxes !== null`: !== → === `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 28 | 68 | `` delete `bottomWidth = extent.width + commentCommentSpacing * (bottomBoxes.leng` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 29 | 68 | `` `extent.width + commentCommentSpacing * (bottomBoxes.length - 1)`: + → - `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 30 | 68 | `` `commentCommentSpacing * (bottomBoxes.length - 1)`: * → / `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 31 | 68 | `` `bottomBoxes.length - 1`: - → + `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 32 | 68 | `` literal 1 → 2 in `bottomBoxes.length - 1` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 33 | 69 | `` delete `margin.bottom += extent.maxHeight + commentNodeSpacing;` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 34 | 69 | `` `margin.bottom += extent.maxHeight + commentNodeSpacing`: += → -= `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 35 | 69 | `` `extent.maxHeight + commentNodeSpacing`: + → - `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 36 | 74 | `` `Math.max(topWidth, bottomWidth)`: max → min `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 37 | 75 | `` condition `maxCommentWidth > node.getSize().x` → true `` | survived | survived | equivalent, P2 |
| 38 | 75 | `` condition `maxCommentWidth > node.getSize().x` → false `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 39 | 75 | `` `maxCommentWidth > node.getSize().x`: > → >= `` | survived | survived | equivalent, P2 |
| 40 | 76 | `` `(maxCommentWidth - node.getSize().x) / 2`: / → * `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 41 | 76 | `` `maxCommentWidth - node.getSize().x`: - → + `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 42 | 76 | `` literal 2 → 3 in `(maxCommentWidth - node.getSize().x) / 2` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 43 | 77 | `` delete `margin.left = Math.max(margin.left, protrusion);` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 44 | 77 | `` `Math.max(margin.left, protrusion)`: max → min `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 45 | 78 | `` delete `margin.right = Math.max(margin.right, protrusion);` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 46 | 78 | `` `Math.max(margin.right, protrusion)`: max → min `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 47 | 84 | `` literal 0 → 1 in `width: 0` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 48 | 84 | `` literal 0 → 1 in `maxHeight: 0` `` | killed (LayeredLabelsVectors: full rows full/labels/examples-general-spacing-comments/default) | = | killed |
| 49 | 86 | `` delete `extent.maxHeight = Math.max(extent.maxHeight, commentBox.getSize().y);` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 50 | 86 | `` `Math.max(extent.maxHeight, commentBox.getSize().y)`: max → min `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 51 | 87 | `` delete `extent.width += commentBox.getSize().x;` `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |
| 52 | 87 | `` `extent.width += commentBox.getSize().x`: += → -= `` | killed (CommentNodeMarginCalculator: CommentNodeMarginCalculator (oracle rows) replays scenarios/…) | = | killed |

## Why the survivors are equivalent

- **P1** (6, 11). Without boxes both widths are 0. 0 is not greater than the width of the node, and no margin changes.
- **P2** (37, 39). For a comment not wider than the node the protrusion is 0 or negative, and `Math.max` keeps the margin, which is not negative.
