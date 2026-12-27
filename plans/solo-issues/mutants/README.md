<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutant tables of 14 label, comment and debug classes (#194)

Mission 7f2 checked these classes with mutants but kept only labels and counts. These tables keep the edits.

| Class | Mutants | Killed before | Killed by #194 | Equivalent | Open |
| ----- | ------: | ------------: | -------------: | ---------: | ---: |
| [LabelSideSelector](LabelSideSelector.md) | 219 | 197 | 5 | 17 | 0 |
| [EndLabelPreprocessor](EndLabelPreprocessor.md) | 218 | 189 | 18 | 11 | 0 |
| [LabelDummySwitcher](LabelDummySwitcher.md) | 205 | 169 | 11 | 25 | 0 |
| [InteractiveLayeredGraphVisitor](InteractiveLayeredGraphVisitor.md) | 566 | 481 | 69 | 16 | 0 |
| [CommentPreprocessor](CommentPreprocessor.md) | 165 | 138 | 20 | 7 | 0 |
| [CommentNodeMarginCalculator](CommentNodeMarginCalculator.md) | 52 | 45 | 3 | 4 | 0 |
| [CommentPostprocessor](CommentPostprocessor.md) | 115 | 106 | 6 | 3 | 0 |
| [LabelDummyInserter](LabelDummyInserter.md) | 57 | 44 | 7 | 6 | 0 |
| [LabelDummyRemover](LabelDummyRemover.md) | 56 | 53 | 3 | 0 | 0 |
| [LabelManagementProcessor](LabelManagementProcessor.md) | 79 | 60 | 14 | 5 | 0 |
| [EndLabelPostprocessor](EndLabelPostprocessor.md) | 19 | 13 | 2 | 4 | 0 |
| [DebugUtil](DebugUtil.md) | 6 | 6 | 0 | 0 | 0 |
| [DotDebugUtil](DotDebugUtil.md) | 87 | 76 | 2 | 9 | 0 |
| [JsonDebugUtil](JsonDebugUtil.md) | 346 | 322 | 12 | 12 | 0 |
| **Total** | 2190 | 1899 | 172 | 119 | 0 |

## How it was done

- **Edits.** A script made every edit from the syntax tree of the port files at `1a3ccdac`, which are unchanged by this
  mission. The kinds: a condition set to true or false, an operand dropped, a comparison or an arithmetic operator
  changed, a literal changed, a statement deleted, a switch arm emptied. One edit per mutant. [mutants.jsonl](mutants.jsonl)
  has the exact replacement: `text` goes in place of the characters `start` to `end` of `file`.
- **Before.** Each mutant ran, in a scratch copy, against every test file that executes the edited block, found by
  coverage. `test/corpus/ts-layout-shards.test.ts` was left out: it asserts on elapsed time.
- **Search.** For each survivor, thousands of random graphs were laid out with the port and with the mutant. A graph with
  a different layout was cut down while the difference held, and became a row of the recorder. The search only picks
  graphs. What a row expects comes from the pinned ELK.
- **After.** Each survivor ran against the seven new test files and the 48 new rows. A mutant killed before was not run
  again, since tests were only added.

## Columns

`M` is the number within the class, `Line` the line in the port file. `Before` and `After` name the first failing test.
`=` means killed before, not run again. "never ends" is a run stopped by a time limit, and "the test run breaks" one that
fails outside a single test, for example by running out of memory. `P…` is a proof below the tables of the class.

## New evidence

- `sites/<Class>/mutants/<n>` in `layered-labels.json`: 48 small graphs, from
  `tools/vectors/LayeredLabelsVectors/LayeredLabelsVectorsMutants.java`, which names the mutants each one kills.
- `LabelProcessorsMonitor`, `EndLabelPreprocessorPlacement`, `LabelDummySwitcherLayers`, `CommentPreprocessorPortDummy`,
  `LabelManagementProcessorSizes`, `DebugUtilEdgeCases` and `InteractiveLayeredGraphVisitorThrows` (`.test.ts`): cases a
  row cannot hold. These are an exception, a nested graph, a label manager that changes heights, and states that no layout
  shows. Expected values come from the Java source, and for the exceptions from a run of the pinned ELK.

## Found on the way

- **A correction.** `plans/layered-labels/unreached.md` calls the origin test of `EndLabelPreprocessor.gatherLabels`
  (`:145`) unreachable, because all ports of a port dummy share one origin. With `INCLUDE_CHILDREN` and hierarchical ports
  they need not. `EndLabelPreprocessorPlacement.test.ts` covers the test now.
- **Three ELK defects**, reproduced by the port, drafted for the fork queue (ruling R2): head and tail labels ignore
  `edgeLabels.sideSelection`; circular in-layer constraints exhaust the memory; a self loop port can get lost in crossing
  minimization with `INCLUDE_CHILDREN`.
- **One port difference**, not fixed here: where the lost port makes ELK throw `ArrayIndexOutOfBoundsException`
  (`RoutingDirector.java:330`), the port reads `undefined` and does not return.
- Of 967 other random graphs, laid out by the port and by the pinned ELK, none differed.
