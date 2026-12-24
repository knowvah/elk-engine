<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: elk-pin-move-6949e704 (issue #248)

Locked inputs: AD-1...AD-18, UP1-UP9 (`plans/elk-upgrade-runbook/decisions.md`), rulings R1 and R2, and the maintainer
ruling in #248 (2026-12-16): move now; it is the AD-13 ruling for regenerating the stamped refs and the AD-3 ruling for
dropping patch `0004`.

## Auto-confirmed (unattended)

Planned by an unattended `/plan-mission` run on 2026-12-22.

### D1: the target is `6949e704e37c770ea3c08a9769451562286bf88b`, not today's `origin/master`

- **Evidence.** #248's title, its range (24 commits), its diff counts and its triage table all describe `6949e704`. Its text
  also says to take the sha from `rev-parse origin/master`, but that is now `b00ee8ad`: #1282 (prose), #1289
  (`GraphStats.java`) and #1288 (`ElkUtil.java`) merged on 2026-12-18 and 2026-12-21, after the ruling. The abbreviation
  `6949e704dd5c` in the issue is not an object (`git cat-file -t` fails); the commit is `6949e704e37c...`, and
  `git rev-list --count 8bca22f4..6949e704` prints 24.
- **Decision.** Use the full sha above. In the runbook's variables set `NEW` to it literally; never use
  `rev-parse origin/master`. Journal the three later commits (queue rule) and file one `follow-up` issue for the next move.
- **Rejected.** `b00ee8ad`: it would bring changes #248's table does not list, and #248 makes any ref change without a row a
  STOP.

### D2: the "before" side follows each script's own freshness check

- **Evidence.** `$B` (`${TMPDIR%/}/elk-upgrade-before/8bca22f4`, the issue's path) does not exist. All outputs exist, but
  `elkj`, `elkt`, `json` and `label-sizing` date from 2026-11-18, before patch `0004`, and `oracle-build.json` was rewritten on
  2026-12-19. The stamps hash that file whole, `builtAt` included (#257), so the scripts will call the older ones stale.
- **Decision.** Run each sweep script on the old oracle. One that prints `fresh` is copied; one that reruns is copied after.
  That includes `elkj` (about 5.8 h): #248 says to run a stale sweep first, and after the worktree is removed nothing can
  repeat it. Journal whether each rerun equals the older file (evidence for #257).
- **Rejected.** Copying the 2026-11-18 `elkj` output on the argument that spore code cannot reach it: likely right, but it
  contradicts the instruction and cannot be checked later.

### D3: JUnit tests before the re-record, `src/` after it

T2 ports the JUnit classes from the Java while T1 waits; their expected values come from the Java (AD-13). No `src/` port
starts before T5 has re-recorded the refs that cover it, so that no expected value is recorded after its implementation.
T2 writes nothing under `tools/`: recorder sources are part of the sweep stamps T1 depends on.

### D4: which assertion changes #248 allows

1. **Allowed now:** script-regenerated refs whose content traces to #248's table; `patches` arrays and pin stamps; counts and
   lists of evidence (R1); new ported tests; Java line numbers in titles and comments.
2. **Listed first, made after an answer:** every other changed expected value. #248 says to list each one there for the
   maintainer before making it. The planning comment on #248 holds the first list:

   | Test | What the new Java contradicts | PR |
   | ---- | ----------------------------- | -- |
   | `src/alg/layered/components/ComponentsCompactorAnchored.test.ts`, block "with an external edge shorter than 1 (issue #148)": both `gives the NaN of the oracle` tests, and perhaps the 0.5-spacing test | `NaN` becomes finite; the block's own comment asks for a ruling | #1253, #1255 |
   | `src/alg/layered/intermediate/wrapping/ARDCutIndexHeuristic.test.ts`: the two seeded `twin` tests | `twinCuts` restates the old loop; the cut count is no longer `rows - 1` | #1245 |
   | `src/alg/layered/intermediate/wrapping/MSDCutIndexHeuristic.test.ts`: the three seeded `twin` tests | `twinCuts` lacks the new `isCutAllowedForWrapping` condition | #1245 |
   | `test/corpus/ts-layout-shards.test.ts`, "runs the live pipeline in the worker under the flag": the `portRow` verdicts | the side is inferred, so knowvah/elk#32's repro no longer throws | #1277 |

   These were found by reading, not by running. T5 and T6-T10 confirm each one and add what they find.
3. **While there is no answer:** leave the test as it is, prepare the edit as
   `plans/elk-pin-move-6949e704/needs-ruling-assertions.patch`, prove it (test plus `npm run codeql` on the patched tree), post
   before and after values on #248, and go on. An answer is a comment on #248 that rules on the list; comments that queue
   sessions wrote do not count (they share the maintainer's account). If none has come when only these tests are red, halt
   (stop 5).
- **Rejected.** Reading "before making it" as notice only: AD-13's STOP rule stays in force for hand-written expectations, and
  #105 set the precedent of a ruling.

### D5: lanes

Never two `elkj` jobs at once. The `elkj` sweeps run alone; the `elkj` recorder may have one other JVM job beside it. Check
`uptime` before each start (above 12, wait); `nice -n 10`.

### D6: port shapes the diff forces

- `CyclicConstraintsException` is a nested class of `LongestPathCompaction`: its own file
  `src/alg/layered/compaction/oned/algs/LongestPathCompactionCyclicConstraintsException.ts`, extending the
  `IllegalStateException` shim. `src/alg/common/compaction/oned/` has its own copies of the class names; the diff does not
  touch them.
- `RectangleStripOverlapRemover` uses `src/java/util/PriorityQueue.ts`. The Java iterates the queue, whose order the Javadoc
  leaves open; the shim's order is vector-proven. No OpenJDK source (AD-9). If a row differs only by that order, extend the
  JVM vectors.
- `(int) Math.round(...)` uses the existing shims; the `(long)` distances of `SingleEdgeGraphWrapper` become plain `number`
  subtraction without the int32 wrap; `comparingDouble` uses the `Double.compare` shim.
- `EnumSet.copyOf` must give a new set per label: the point of the `GraphTransformer` change is that a shared set is not
  mutated.

### D7: asserts that waited for these fixes

`BoxLayoutProvider.java` `setWidth`/`setHeight` changed to `>=`: restore both as `devAssert`. The `SingleEdgeGraphWrapper`
assert was removed upstream: remove its comment. The two `ThresholdStrategy.java` asserts wait on knowvah/elk#29, which this pin
brings: restore them if the suite and a `--assertions on` corpus run stay clean, else keep the comments and say why.
Update `docs/translation-rules.md` § 6.8 to match.

### D8: closing issues

Comment on #248, #235 and #209. #248 allows closing #235 and #209 "only if the sweeps settle them"; #235 covers ten
mechanisms this pin does not fix, so it stays open. Close nothing else: issues close when the branch merges.
