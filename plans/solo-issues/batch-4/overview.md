<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 4: #194

Writes: `plans/solo-issues/mutants/`, tests of the 14 classes, `LayeredLabelsVectors` and its refs (added rows only).

Per class, in the order of the issue: find the kill suite with a planted throw; write the table (one edit per mutant, in a
scratch copy); run it; search for a graph that tells each survivor apart; then add an oracle row, write a proof, or mark
it open. Expected values come from the oracle only.

| Class | Done |
| ----- | ---- |
| `LabelSideSelector` | [x] |
| `EndLabelPreprocessor` | [x] |
| `LabelDummySwitcher` | [x] |
| `InteractiveLayeredGraphVisitor` | [x] |
| `CommentPreprocessor` | [x] |
| `CommentNodeMarginCalculator` | [x] |
| `CommentPostprocessor` | [x] |
| `LabelDummyInserter` | [x] |
| `LabelDummyRemover` | [x] |
| `LabelManagementProcessor` | [x] |
| `EndLabelPostprocessor` | [x] |
| `DebugUtil` | [x] |
| `DotDebugUtil` | [x] |
| `JsonDebugUtil` | [x] |
