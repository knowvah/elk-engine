<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: decisions (issue #167)

| ID | Decision | Short form |
| -- | -------- | ---------- |
| [D0](#d0-the-ruling-this-mission-executes) | The ruling of 2026-11-24 | fixed limit, 100,000, reasoning by the constant |
| [D1](#d1-q3-every-loop-that-stands-in-for-a-java-recursion-checks) | Q3 | every loop that stands in for a Java recursion calls `checkStackDepth` |
| [D2](#d2-the-inventory-criterion) | Which loops are in scope | the Java method calls itself (directly, mutually, or as a tail call) |
| [D3](#d3-the-call) | Where and what to count | `checkStackDepth(<activations>)` after each push, as #70 and #76 do |
| [D4](#d4-the-proof-per-site) | The test per site | a new `<Name>.stack-depth.test.ts`, `MAX_STACK_DEPTH + 2`, RangeError |
| [D5](#d5-oracle-evidence-at-100002) | The oracle never lays out what the check stops | oracle probes at 100,002, one per reachable site |
| [D6](#d6-the-constants-comment) | The comment the ruling asks for | rewrite the JSDoc of `MAX_STACK_DEPTH` |
| [D7](#d7-the-translation-rule-is-drafted-not-adopted) | A translation rule for the construct | drafted in a `follow-up` issue; adoption is the maintainer's |
| [D8](#d8-docs) | Docs | the stale "needs-ruling" text and the site lists |
| [D9](#d9-files-at-the-500-line-limit) | Files at the 500-line limit | move a helper into a sibling file |

## D0. The ruling this mission executes

#167 asked three questions. On 2026-11-24 the maintainer commented "For the ruling, 100000 seems like a good 'too big'
value. I know it's a 'magic number', but the reasoning can and should be included as a comment near the constant", and
in the same minute removed `needs-ruling` and added `queue:ready` (issue timeline, `15:00:30Z`). Read as:

- **Q1:** a fixed depth limit stays; no re-entry detection.
- **Q2:** `MAX_STACK_DEPTH` stays 100,000, and its reasoning goes in a comment beside it (D6).
- **Q3:** not answered in words. Since the label went to `queue:ready` with no further question, the queue decides it
  (D1).

## D1. Q3: every loop that stands in for a Java recursion checks

**Question.** Should the explicit-stack loops that predate #67, which stop on visited marks or follow acyclic structures,
call `checkStackDepth` too? (#70, #76 and #166 already gave their bounded loops the call, pending this answer.)

- **A. Every loop that stands in for a Java recursion calls it** (adds the call to 23 sites in `alg/layered`,
  `alg/common` and `alg/spore`).
- B. Only loops that can run without end call it (removes the call from the bounded #67, #70, #76 and #166 sites).
- C. Leave the sites as they are, and document the split.

**Auto-confirmed: A.** Evidence:

- The maintainer framed 100,000 as the "too big" depth, without naming any subset of loops. A bounded loop over a
  100,001-deep chain is just as "too big": the recursive Java overflows long before it (D5).
- The queue rule "fix the class, not the site": the construct is a Java recursion run on an explicit stack. Today 29
  files check (93 calls) and 23 sites do not, so the same input depth throws in mrtree and completes in layered.
- B deletes landed test cases (the `MAX_STACK_DEPTH + 2` cases of #70, #76 and #166), a STOP under AD-13. C keeps the
  inconsistency the issue was filed about.
- A changes no result below 100,000 activations. Every landed case is far below that: the deepest is
  `NetworkSimplexTree.test.ts`'s 50,000-node path, and each track runs its bundle's suite to show it.

**Consequences.** One import and one call per push site, plus one new test case per site. A site where an oracle probe
completes at 100,002 (D5) would become a new divergence, so it is not converted (stop 3).

## D2. The inventory criterion

A port loop is **in scope** when the Java method it replaces calls itself, directly or through a mutual cycle, or it is
a loop that replaced a tail call (the N6 loops of `LinearSegmentsNodePlacerCreation` and `NetworkSimplexPlacerPaths.follow`, as with `TreeUtil.getLeftMost` and
`BasicProgressMonitor.internalWorked`). Each is confirmed against the pinned Java, by method, before any edit
([sites.md](sites.md), T1).

**Out of scope:**

- A loop that is iterative in the Java too: `NetworkSimplex.removeSubtrees` (`subtreeNodesStack`,
  `NetworkSimplex.java:330-377`) and the `Stack<Path>` of `NetworkSimplexPlacer.java:1088`. The JVM throws no
  `StackOverflowError` there, so a check would be a translation gap.
- A recursion the port keeps verbatim (`CompoundGraphPreprocessor.transformHierarchyEdges`, hierarchy depth). V8
  already throws `RangeError` there.
- Test-only recursions (`BasicCycleBreakerTest`'s own `dfs`).
- Every site that already checks (29 files outside `src/java`, `grep -rl checkStackDepth packages/elk-engine/src`).

T1 runs the scan of [sites.md § Scan](sites.md#scan) to find any in-scope site the list misses, and adds it to the
track that owns its directory.

## D3. The call

- `import { checkStackDepth } from '<relative>/java/lang/StackDepth.js'`, then `checkStackDepth(<count>)` right after
  each push of a frame that stands for one Java activation, as `force/ComponentsProcessor.openDfs` does. A site that
  pushes in two places (a root frame and a child frame) calls the check after each push.
- `<count>` is the number of activations the Java would hold at that point: normally `stack.length`. A stack holding
  more than one entry per activation (pushed iterators and nodes, for example) divides, or counts a separate depth
  variable. A tail-call loop counts its iterations, as `TreeUtil.getLeftMost` does. Each site's count is stated in a
  comment at the call and pinned by its test.
- Nothing else in the loop changes: no reordering, no signature change, no new export (stop 4).
- `src/java/` imports nothing from ELK directories. An algorithm importing `src/java/lang` is allowed
  (`test/architecture/bundle-deps.json`).

## D4. The proof per site

- A **new** file `<Name>.stack-depth.test.ts` beside the site, so that no landed test file changes. It holds, per in-scope
  method:
  1. `a <shape> of MAX_STACK_DEPTH + 2 <elements> throws the Java's StackOverflowError as a RangeError`: build the
     smallest input that drives the loop to `MAX_STACK_DEPTH + 2` activations (a path, chain or long-edge run), call
     the method at the level the landed twin test uses, and assert
     `toThrow(new RangeError(STACK_OVERFLOW_MESSAGE))`.
  2. A comment stating why the Java recursion is bounded (visited mark, acyclic input) or not, as the force test's
     closing comment does.
- Write the case first and run it before the edit. The bounded loops complete without the check, so the case fails: it
  completes, or runs out of time or memory. Then add the call, and it passes.
- A per-test timeout above vitest's default is a push-forward, journaled with the measured time. It is not a tolerance.
  Target: at most 5 s per case on the planning machine under load.
- Graph builders: inline in the test file, or imported from an existing `test/helpers/` file. A new helper goes in a
  file named for the track (`test/helpers/stack-depth-<track>.ts`), so that no two tracks write one file.

## D5. Oracle evidence at 100,002

The check must never stop an input the oracle lays out. The oracle runs each case on a thread with the JVM's default
stack (`tools/oracle/harness/TimedRunner.java`, `new Thread(task, "elk-oracle-case")`, 2 MB on this machine per #67).
100,001 activations in 2 MB leave under 21 bytes a frame. That is a bound, not a proof: C2 inlining can fold
recursive calls.

T1 therefore probes the oracle on inputs that reach the sites with 100,002 activations: one layered path per
configuration that routes the layout to a different first site (default; `cycleBreaking.strategy` `DEPTH_FIRST`,
`MODEL_ORDER`/DFS node order and `INTERACTIVE`; `layering.strategy` `LONGEST_PATH`, `LONGEST_PATH_SOURCE`,
`COFFMAN_GRAHAM`; `nodePlacement.strategy` `LINEAR_SEGMENTS`, `NETWORK_SIMPLEX` and `BRANDES_KOEPF`; one spore compaction chain). It
records the exception class and the overflowing Java method. Expected: `StackOverflowError` everywhere.

- A site no configuration reaches before an earlier site overflows rests on the frame bound, journaled as MEDIUM, with
  the deepest oracle depth any earlier mission measured for that bundle.
- A probe that completes at 100,002 is stop 3 for every site on its path.
- The probes are scratch under `$TMPDIR/stack-depth-ruling/`, journaled verbatim, never committed.

## D6. The constant's comment

Rewrite the JSDoc of `MAX_STACK_DEPTH` in `src/java/lang/StackDepth.ts` to carry the reasoning the ruling asks for, by
name and issue (no `.ts:<n>` citation; the repo-ts-citations fitness test rejects them):

- the ruling (#167, 2026-11-24) and what it settles (Q1 fixed limit; Q2 the value; Q3 every loop that stands in for a
  Java recursion, D1);
- the oracle depths measured: #67 15,000 (trees, 2 MB case thread, about 60,000 scaled to 8 MB); #70 force and stress
  16,000 to 17,000, disco 40,000 to 44,000; #76 spore 9,750 to 10,000; #166 at most 10,000; this mission's D5 probes;
- why not 1,000,000: a cyclic vertiflex case took about 4 s and over 500 MB to throw, and the tree sweep's vertiflex
  time went from 8 s to 733 s;
- what the limit costs: a legitimate input deeper than 100,000 throws, where the recursive JVM would have thrown much
  earlier.

The value, the message and `checkStackDepth`'s behaviour stay exactly as they are. `StackDepth.test.ts` stays
unchanged.

## D7. The translation rule is drafted, not adopted

`docs/translation-rules.md` has no rule for a recursion at input depth. The precedent (#121's audit drafted § 6.10,
the maintainer adopted it on #185) leaves adoption to the maintainer. T6 files one `follow-up` issue with
`cause:platform` (JVM versus V8 stack). It holds the draft of a § 6.11, "Recursion at input depth": the explicit-stack
recipe (AC6), the verbatim twin, the `checkStackDepth` call and count, the out-of-scope cases of D2, and the precedent
sites. T6 searches first.

## D8. Docs

- `docs/conformance.md`: the "(limit 100,000; issue #167, `needs-ruling`)" text and every other "pending #167" wording
  becomes the ruling. The § 2 / AC6 entry states that every explicit-stack loop standing in for a Java recursion
  checks.
- `docs/architecture/alg-layered.md` § 8.3 and its routing, placement, labels and pipeline pages,
  `alg-common.md` § 5, `alg-packing.md` § 3.4, `alg-force-disco.md` § 5, `alg-trees.md` § 7, `core-engine.md`: one
  sentence each, where they describe a site or the check.
- Cite symbols, never `.ts` lines. `plans/` of earlier missions are not edited.

## D9. Files at the 500-line limit

`BarycenterHeuristic.ts` has 500 lines and `BKCompactor.ts` 494 (`LIMITS.fileLines` 500,
`tools/complexity/evaluate.ts`). If the call takes a file over the limit, move one Java-bounded helper into a sibling
file, as #166's `TreeUtilLeftMost.ts` precedent allows, with its `@see`. Do not compress code or join lines.

## Auto-confirmed (unattended)

Planned unattended (`/plan-mission --unattended next --branch chore/issue-queue`, 2026-12-16).

| Decision | Taken | Rejected, with evidence |
| -------- | ----- | ----------------------- |
| D0 reading of the ruling | fixed limit, 100,000, comment | Reopening Q1 or Q2: the maintainer's comment and the label change answer them |
| D1 Q3 | A: every loop | B: deletes landed cases (AD-13). C: the inconsistency #167 exists to settle, against "fix the class" |
| D4 new test files | `<Name>.stack-depth.test.ts` | Adding cases to the landed `<Name>.test.ts`: allowed, but new files keep every landed file byte-identical |
| D5 oracle probes | per reachable site | The frame bound alone: C2 inlining makes it a hypothesis |
| D7 rule | drafted in a `follow-up` | Writing § 6.11 directly: #185 shows adoption is the maintainer's |
