<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: unzipper-mutants (issue #125)

AD-1…AD-17 (`plans/elk-engine-skeleton/decisions.md`), the queue rules and standing rulings R1/R2 apply. D1-D8 were
auto-confirmed at planning (unattended run, 2026-11-26). The evidence and the rejected options are under
[Auto-confirmed](#auto-confirmed-unattended).

## D1. One table for the Java class: both port files

The Java class `AlternatingLayerUnzipper` (`intermediate/unzipping/AlternatingLayerUnzipper.java`, 314 lines) is
ported as `AlternatingLayerUnzipper.ts` (`process`, the split, the heuristic, the three property readers) and
`AlternatingLayerUnzipperShift.ts` (`shiftNode`, `createDummyNode`, split out for the complexity limits).
[mutants.md](mutants.md) holds one table for both: A-rows for the first file, S-rows for the second, one single-token
or single-statement edit per decision point. It covers every edit 7f2 could have labelled U3/U4 (`:168,172` of
2026-11-06, which are `getLayerSplitProperty`'s initial value and guard, now `:168-175`). T1 adds rows for any decision
point the table misses (push-forward). V2 is a separate row (D6).

## D2. Kill suite: the test files that reach the class, found by a throw

Before the baseline, T1 finds every test file that executes either unzipper file: in the scratch copy, make
`AlternatingLayerUnzipper.process` and `shiftNode` throw on entry, run the full suite once with the nine sweep dirs
off and `--reporter=json`, and list the files with a failing case. That list (expected at least
`intermediate/unzipping/*.test.ts`, `intermediate/AlternatingLayerUnzipperTest.test.ts` (the 12 JUnit cases),
`LayeredLabelsVectors.test.ts`, and possibly `p5edges/splines/SplineEdgeRouter.sites.test.ts`) is the kill suite,
journaled with its file and case counts. A mutant is `killed` when at least one kill-suite case fails. For V2 the kill
suite is the visitor's test files plus `LayeredLabelsVectors.test.ts`, found the same way with a throw in
`initialLayers`.

## D3. Mutation runs happen in a scratch copy

As at #48: `rsync -a --exclude .git --exclude coverage --exclude node_modules --exclude dist` to
`$TMPDIR/alu-mutants/repo/`, `node_modules` symlinked (copy `test/helpers` and `test/corpus`, never symlink them: the
7f2 batch-8 note). A driver under `$TMPDIR/alu-mutants/` applies one row by exact-string replacement that must match
exactly once (fail loudly otherwise), runs D2 with `--reporter=json`, restores, and `cmp`s the file against the
original. Quote the driver log's summary line in the journal; commit neither driver nor log. The worktree is never
mutated.

## D4. New rows are sites rows in the labels recorder, appended to the landed ref

Only for a mutant that survives the baseline and is not proven equivalent. Add `site(...)` calls after Sc15 in
`labelSites()` of `tools/vectors/LayeredLabelsVectors.java`, ids `sites/AlternatingLayerUnzipper/<arm>` (siblings of
`mixedSplit`), stop `ALU`, built like Sc15 or with `gUnzip` (`:2491`). Fewest rows that kill the killable set; one
comment line per row names the mutants it targets.

The ref `test/golden/refs/java/layered-labels.json` is the one ref this brief names (gate 7). The change is
**append-only**: a script compares every base row by id, byte for byte (`JSON.stringify`), and the header fields other
than `rowCounts.sites`. Any other difference is stop 4. The file stays under the recorder's 16 MiB cap (14,353,655
bytes at planning).

The two literals that count the header, `LayeredLabelsVectors.test.ts:123` and
`test/helpers/layered-labels-replay-rows.test.ts:96` (`sites: 44` at planning), are inventories: ruling R1 lets them
follow the header. Journal old → new under `ruling R1`. No other existing assertion changes.

## D5. Anchored cases in `AlternatingLayerUnzipperSites.test.ts`

For each new row, a `describe` in the Sc15 pattern of that file (`replay(id)`, `actual.layers`, the edge list, and
`diffs` empty), literals copied from the row, a comment `// oracle: <row id>; AlternatingLayerUnzipper.java:<line>`.
Existing cases stay as they are. No assertion the Java lacks.

## D6. Proof standard for `equivalent`

A mutant is `equivalent` only with an argument from the code that holds for **every** input, written in its row. An
argument that rests on a runtime fact (for example, a property default, or which node types can reach the layer) is
valid only after the fact is shown: from generated metadata or Java source for defaults
(`LayeredOptions` defaults 2, `true`, `false`, as `AlternatingLayerUnzipper.ts:65` states), on the oracle for runtime
facts (one probe in T1, a single-file `java` program on the oracle classpath, no oracle source change).

**V2.** 7f2's V2 is a mutant of the arm `unreached.md:133` marks U-dead:
`InteractiveLayeredGraphVisitorLayers.ts` `initialLayers`, `if (!hasLayerChoice(node))` (`:394` at planning, `:387`
in 2026-11-06 numbering; Java `InteractiveLayeredGraphVisitor.java:454`). The edit is lost; this mission fixes V2 as
"delete the guard (always assign)" and adds V3 "negate it" if T1 finds the negation survives too. Its proof is the
argument of `unreached.md:133`, rechecked line by line against the Java at the pin (`:157-169`, `:224-231`,
`:811-820`, and every caller of `initialLayers`), written in one or two sentences beside the mutant.

## D7. No `src/` change unless a port defect is diagnosed

The mission adds rows and tests. If a new row does not replay, diagnosis mode applies: instrument the oracle and the
port and find where the port first departs. A fix inside the two unzipper files is allowed only with the full artifact
(mechanism, origin, causal chain, ruled out) and stays Java-faithful. See stop 5.

## D8. The other T17a/T17b classes get no table here; one follow-up lists them

#125 item 2 asks whether the remaining T17a/T17b classes get a mutant table. Decision: not in this mission. T4 files
**one** `follow-up` issue (`cause:evidence-gap`, not `queue:ready`) that lists every such class with its port files,
NLOC (`npm run complexity` output or `lizard`), a rough count of decision points, the evidence rows that reach it
(`unreached.md`), and the per-mutant cost this mission measured. Classes: T17a's `LabelDummyInserter`,
`LabelDummySwitcher` (facade, `…Targets`, `…Swapping`, `…LabelDummyInfo`, `…Support`; not `…SpaceEfficient`, done by
#48), `LabelManagementProcessor`, `EndLabelPreprocessor`/`EndLabelPostprocessor`; T17b's `CommentPreprocessor`,
`CommentPostprocessor`, `CommentNodeMarginCalculator`, the debug utilities (`DebugUtil`, `DotDebugUtil`,
`JsonDebugUtil*`) and `InteractiveLayeredGraphVisitor*`. T4 checks the list against
`plans/layered-labels/batch-8/T17{a,b}-*.md` and `unreached.md:9,20`. Search open issues first and comment instead of
filing if one covers it.

## Auto-confirmed (unattended)

Recorded by `/plan-mission --unattended` on 2026-11-26. Evidence was retrieved during this run.

- **D1.** Rejected: `AlternatingLayerUnzipper.ts` alone, as #125 item 1 names it. The Java class is one unit; the TS
  split is a complexity artifact (`AlternatingLayerUnzipperShift.ts:12`, "5-parameter limit"), and `unreached.md:20`
  lists `AlternatingLayerUnzipperShift` among the T17b classes with no table. The extra file adds about 22 mutants at
  10-15 s each.
- **D2.** Rejected: (a) #48's fixed list of files: it missed a reaching full row there (`.agent-notes/label-switcher-
  mutants.md`, "a full row reaches it too"); a throw finds all reachers in one run. (b) The full suite per mutant:
  about 60 × 200 s. Note: `AlternatingLayerUnzipperTest.test.ts` has cases with split 3
  (`simpleThreeSplit`, `mixedTwoThreeLayerSplit`, node1 = 3), so U3/U4's edits may already be killed there; 7f2's
  suite for T17b is not recorded. Either way the verdict cites the case.
- **D3.** Rejected: StrykerJS (new devDependency, licence review, YAGNI); the project precedent is scratch copies
  (7f, 7f2, 7g, #48).
- **D4.** Rejected: (a) adding a min-split-3 row whether or not it kills a survivor, as #125 suggests "one or two oracle
  site rows". #125's stated goal is what the evidence shows; a row that kills nothing new adds ref churn. If U3/U4's
  edits survive the baseline, they get that row. (b) A new scenario or a separate ref file: #48's D4 rejected both
  (vendored input and SHA table; a second loader). The count literals are inventories under R1 (in force
  2026-11-26), so #124's halt does not recur.
- **D5.** Follows `AlternatingLayerUnzipperSites.test.ts:35-47` (Sc15) and #48's D5.
- **D6.** From the diagnosis rule and #48's finding that seven of ten "row-equivalent" survivors were killable. V2's
  edit cannot be recovered (7f2 kept labels only, #125: "a scratch copy that is gone"); the guard deletion is the one
  edit whose only effect is the U-dead arm.
- **D7.** CLAUDE.md "The Java Is Sacred" and the queue's diagnosis rule.
- **D8.** Rejected: (a) tables for all of them here: about 15 port files, the visitor alone over 1,000 lines, several
  hours beyond a 2-3 h mission. (b) Deciding "never": #48 and this mission are the evidence that row-equivalence is
  usually wrong, so the gap is real. (c) Parking #125 for the maintainer: item 2 is phrased as a decision for the
  mission, and the queue rule "new work → `follow-up`, the maintainer decides what joins the queue" answers it.
