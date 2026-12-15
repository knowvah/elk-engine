<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: tree-option-recursions (issue #166)

These are locked for this mission. A contradiction found during execution is stop 6
([stop-conditions.md](stop-conditions.md)).

## D0: the ruling this mission executes

Issue #67's "Ruling needed" comment (2026-11-21) covered every tree recursion that overflows V8's default stack. The
maintainer answered "again, yes, so long as results are the same": such a recursion becomes an explicit-stack loop
proven against a verbatim recursive reference (AC6, `plans/alg-common/decisions.md:90`). #67 executed it for the six
default-option shapes (`05d24ea3`), and #70 and #76 did the same for force, disco and spore. Its close-out filed #166
with the question "Probe these with their options ... and convert the ones that overflow below the oracle's depth, by
the same recipe?" The maintainer labelled #166 `queue:ready` on 2026-12-12. This mission takes that label as the answer:
probe each site's option, and convert what overflows below the oracle.

## D1: the configurations and the bar

**Configurations.** Each configuration is an algorithm, a set of options and a shape. Nodes are 10 × 10. A path is
`n0 → n1 → …`. A caterpillar is a spine with one leaf per spine node, as in #67's `gen.mts`. Options not listed keep
their defaults.

| ID | Algorithm | Options | Shapes | Sites it reaches (lead list) |
| -- | --------- | ------- | ------ | ---------------------------- |
| V-BEND | vertiflex | `org.eclipse.elk.vertiflex.layoutStrategy=BEND` | path, caterpillar | `recursiveBentlinePlacement`, `BendEdgeRouter.routeEdges` |
| R-LEAF | radial | `org.eclipse.elk.radial.wedgeCriteria=LEAF_NUMBER` | path, caterpillar | `RadialUtil.getNumberOfLeaves` |
| R-POLAR | radial | `org.eclipse.elk.radial.sorter=POLAR_COORDINATE` | path, caterpillar | `PolarCoordinateSorter.setIDForNodes`, `RadialUtil.findRootOfNode` |
| R-RCOMP | radial | `org.eclipse.elk.radial.compactor=RADIAL_COMPACTION` | path, caterpillar | `RadialCompaction.contract` |
| R-WCOMP | radial | `org.eclipse.elk.radial.compactor=WEDGE_COMPACTION` | path, caterpillar | `AnnulusWedgeCompaction.contractWedge` |
| M-FAN | mrtree | `org.eclipse.elk.mrtree.weighting=FAN` | path, caterpillar | `NodeOrderer.orderLevelFanDescendants`, `BasicProgressMonitor.internalWorked` (D8) |
| M-DESC | mrtree | `org.eclipse.elk.mrtree.weighting=DESCENDANTS` | path, caterpillar | the same |
| M-CONS | mrtree | `org.eclipse.elk.mrtree.weighting=CONSTRAINT` | path, caterpillar | `NodeOrderer.orderLevelConstraint`, `internalWorked` (D8) |
| M-LEAN | mrtree | defaults | lean | `TreeUtil.getLeftMost` |

That makes 17 configurations. The **lean** shape for depth `D` is a root `r` with two out-edges in this order. The first
goes to a path `a1 … a(D-1)`. The second goes to `b`, and `b` has two out-edges in this order: one to a path
`c1 … c(D-3)`, one to a path `d1 … d(D-2)`. At planning, on the base, `NodePlacer.apportion` at `b` reached
`getLeftMost` 299 calls deep at `D = 300`. At `D = 1,500` on `--stack-size=140` it overflowed in `getLeftMost` (journal,
`plan` rows).

**The oracle's depth.** T1 measures each configuration in two warm-up ladders: one JVM per ladder, ascending over 2,000,
4,000, 6,000, 8,000 and 10,000. `D_oracle(config)` is the deepest depth any run completed, and the order of the cases is
recorded. 10,000 is the top, #67's bar. If a configuration's oracle throws `StackOverflowError` at every depth of the
grid, its ladder restarts at 500 in steps of 500 (push-forward).

**Time cap.** T1 times the oracle and the base port at 2,000 and 4,000 per configuration and fits the growth. A depth
enters a configuration's grid only if the port's estimated run there is at most 60 minutes. mrtree took 36 to 54 minutes
at 10,000 in #67. If the cap, not the stack, ends a grid, `D_oracle(config)` is the deepest capped depth the oracle
completed, journaled as a time bar. The method-level deep cases of D4 then carry the depth beyond it.

**Done.** A configuration is **done** when the converted port, on Node's default stack with JIT and no node flags,
completes at `D_oracle(config)`, equals the oracle at 1e-6, and is byte-identical to the D5 reference. If the base port
already completes a configuration at `D_oracle`, that configuration is done without a conversion, provided the final run
still meets all three conditions.

**Rejected.**

- (a) A fixed 10,000 for every configuration. The oracle may overflow below it with some options, and the issue asks for
  "below the oracle's depth".
- (b) No time cap. Seven mrtree configurations at 10,000 would need about 14 port runs of 36 to 54 minutes each.
- (c) Option combinations, for example a compactor together with `POLAR_COORDINATE`. Each site is reached by one option.
  Combinations multiply runs and reach no further site; the landed replays cover combinations at shallow depth.

## D2: convert in probe order, only what the bar needs

**Decision.** This is #67's D2. Per configuration: probe at `D_oracle`, take the innermost repeating frame in the bundle
as the next site, convert it (D3, D4), and probe again. [sites.md](sites.md) is the lead list, not a to-do list. A
lead-list site whose configuration completes without converting it stays verbatim, marked `not needed` with the depth it
reached.

**Stays verbatim, no conversion:**

- `OrderBalance.orderLevel`: nothing at the pin constructs `OrderBalance`. The only TS reference is its own helper
  `OrderBalanceSortTEdgeTargetProperty.ts`.
- `TreeUtil.depth`, `rootDistance` and `getSubtree`: there is no in-scope caller; each calls only itself.
- The non-depth recursions #166 lists: `findLargestNodeInGraph`, `AngleRotation.rotate`, the two `sort`s and
  `EdgeRouter.middleToMiddleEdgeRoute`.

No input can reach the first two groups, so no pipeline can prove a conversion "results the same". The docs name them,
with the reason.

**Rejected.** Converting every lead-list site up front. TR7 and #67's D2 reject that: a conversion no probe needed has
no depth evidence and is only churn.

## D3: the conversion recipe

**Decision.** Follow #67's D3 (`plans/tree-recursion-depth/decisions.md`, D3) and the landed loops in the same bundles:
`RelativeXPlacer.recursiveStraightlinePlacement`, `StraightEdgeRouter.routeEdges`,
`AnnulusWedgeByNodeSpace.calculateWedgeSpace`, `RadiusExtensionOverlapRemoval.extend`, `NodePlacer.firstWalk`, and
`LevelProcessor.setLevel`.

- Each method keeps its name, signature, return value and `@see`. One frame is one suspended Java activation. The JSDoc
  names the Java line of the recursive call and says "AC6 (#166): explicit stack, same visit, side-effect and
  accumulation order".
- A **tail call** becomes a loop over its arguments, with the iterations counted for D7. The tail calls are `contract`,
  `contractWedge`, `findRootOfNode`, both calls of `getLeftMost`, and `internalWorked`.
- **Value-returning walks** keep the value in the frame and fold it on the child's return in the Java order:
  `getNumberOfLeaves` (`leafs += …`), and `setIDForNodes`, whose child's `nextLayerId` becomes the parent's.
- **`recursiveBentlinePlacement`** mirrors the landed straight placement. The child's activation runs before the child
  joins `children`, `getOutgoingEdges().size()` is re-read per step, and the post-order block runs once.
- **`BendEdgeRouter.routeEdges`** mirrors `StraightEdgeRouter.routeEdges`. Its frame holds a live iterator over
  `allOutgoingEdges(node)`. The per-edge step (sections, the null-unboxing `TypeError`, `createBendPoint`) runs before
  the push, in the Java order.
- **`NodeOrderer.orderLevel*`**: `getChildrenCopy()`, then `progressMonitor.subTask(Int32.div(1, size))`, are evaluated
  at the push, as the Java evaluates the call's arguments. The child's `begin` runs at its entry and its `done` at its
  exit. The parent's post-call steps (`sortList`, `resetOutgoingEdges`, `fillGapsWithLeaves`) run when the child's frame
  pops, before the next inner node. `pos` is the parent frame's state.
- Helpers may be extracted to meet the limits (CCN 10, 30 NLOC, 5 parameters, 500 lines per file). `TreeUtil.ts` has 484
  lines, so `getLeftMost`'s loop may move to a sibling `TreeUtilLeftMost.ts` that `TreeUtil.getLeftMost` delegates to.
  That move is a push-forward.
- An exception thrown inside the recursion propagates from the same point. No catch is added.

## D4: the proof per site

**Decision.** This is #67's D4, per converted site, in `<Class>.explicit-stack.test.ts` beside the source. Where one
exists already (`RelativeXPlacer`), use a second file `<Class>.bent.explicit-stack.test.ts`, because the write hook caps
colocated test files at 500 lines.

1. A test-local verbatim recursive transcription of the Java method (the twin).
2. Equality of every observable effect between port and twin on at least 60 seeded trees mixing path, caterpillar, star,
   binary and random shapes, using the bundle's `test/helpers/<bundle>-tree-fixtures.ts`. Compare positions, properties
   written, list orders, return values and raw double bits.
   - For `orderLevel*`, compare the final child order of every node, every `POSITION`, and the sequence of `begin`,
     `done` and `worked` calls on a recording monitor.
   - For `internalWorked`, compare the `doWorked` call sequence and every `completedWork` as float bits.
3. A deep case of 15,000 that completes. Write it first: it must be red (`RangeError`) before the conversion. Run the
   twin there too; it must be equal or a `RangeError`, the B8 pattern.
4. A test that the depth check fires. Where an endless input can exist (vertiflex and radial cyclic successor structures
   that pass `findRoot`), the port and the recursive twin both throw `RangeError`. Where none can exist, the test states
   why and asserts the `RangeError` on a chain of `MAX_STACK_DEPTH + 2`, if that runs in under 10 s. Two cases cannot be
   endless: mrtree after `DFSTreeifyer`, and a monitor chain built by `subTask`.

The landed replays (`mrtree*.json`, `radial*.json`, `vertiflex*.json`) cover every option of D1 at shallow depth. They
must pass unchanged after each conversion: this is the whole-pipeline proof at the recorded shapes.

## D5: whole-pipeline equality against the unconverted port

**Decision.** T1 runs the base (`git archive caa9e037`, the unconverted port for every site of this mission) on each
configuration at `D_oracle` with `node --stack-size=7000` (under `ulimit -s` 8176). It raises `--max-old-space-size` if
the heap runs out, as #67's mrtree runs needed. T1 keeps the exported JSON and its `shasum` as the reference. After the
last conversion, the converted port on the default stack must produce **byte-identical** output. If the reference
already differs from the oracle beyond 1e-6, the divergence is pre-existing: stop 2.

**Rejected.** An oracle-only comparison. 1e-6 hides a reordered sum, and the ruling asks for the same results.

## D6: the probe harness is scratch, journaled verbatim

**Decision.** `$TMPDIR/tree-option-recursions/probe/` starts as a copy of #67's harness
(`plans/tree-recursion-depth/decision-journal.md` § Scratch harness, from line 41).

- Paths follow AD-18: the corpus pipeline is `packages/elk-engine/tools/corpus/ts-layout-pipeline.ts` and the oracle
  runner is `packages/elk-engine/tools/oracle/run.sh`.
- `gen.mts` gains an options argument (`key=value` pairs) and the `lean` shape.
- The planning probes `probe.mts`, `lean.mts` and `monitor.mts` (under `$TMPDIR/tree-option-recursions/plan/`, journaled
  in the `plan` rows) may be reused.
- Scaled probes find the sites: depth 1,500 on `--stack-size=140` for mrtree, 2,000 on `--stack-size=190` for radial.
  Real runs are the evidence (`.agent-notes/tree-recursion-depth.md`).

T1 journals the changed scripts verbatim. Nothing is committed.

## D7: the depth check

**Decision.** Every new loop calls `checkStackDepth` (`src/java/lang/StackDepth.ts`, limit 100,000) after each frame
push, or on each iteration of a tail-call loop, as every #67, #70 and #76 site does. On #167 the maintainer endorsed
100,000 ("seems like a good 'too big' value"). #167's Q3, whether loops that cannot run without end need the check, is
still open, so the landed convention holds. T7 comments on #167 listing the new call sites.

**Rejected.** Leaving the check off the bounded loops (`orderLevel*`, `internalWorked`). They would then differ from
every landed site of the same ruling, before #167 Q3 is answered.

## D8: `BasicProgressMonitor.internalWorked`, the core site

**Context.** #166 does not list this site; planning found it. `orderLevelFanDescendants` and `orderLevelConstraint` pass
`progressMonitor.subTask(1 / size)` down each level (`NodeOrderer.java:154, 280`). On a path or caterpillar each level
has one inner node, so the work is 1 and the monitor chain is as deep as the tree. When the deepest monitor's `done()`
runs, `internalWorked` (`BasicProgressMonitor.java:253-260`, a tail call at `:258`) recurses up the whole chain, because
every ancestor still has `completedWork < totalWork` and `currentChildWork = 1`. `maxLevels` is infinite for the
`new BasicProgressMonitor()` of both pipelines (`CaseRunner.java:59`, `test/helpers/unsized-end-labels.ts:111`).
Planning probe (`monitor.mts`, base, default stack): a 5,000-deep chain completes; 10,000 overflows in `internalWorked`.

**Decision.** T5 converts `internalWorked` into a loop over the parent chain, in Java order:

- Each step does `completedWork` (Float32 add), then `doWorked`, then the parent test.
- The parent's work is `Float32.mul(Float32.div(work, totalWork), parent.currentChildWork)`.
- Each iteration is depth-checked (D7).

T5 runs only if T1 finds an mrtree weighting configuration whose `D_oracle` lies above the depth at which the base
`monitor.mts` chain overflows on the default stack. Otherwise T5 is skipped and journaled. The site lives in core, which
every algorithm imports. The proof is D4 on the method, plus the full suite: every landed replay with a recording
monitor (`test/helpers/layered-compound-replay-sites.ts` `WorkRecorder`, `radial-replay-run.ts`, the rectpacking
monitors) must pass unchanged.

**Rejected.**

- (a) A `follow-up` instead. The mrtree weighting configurations then cannot meet D1, and the ruling covers any
  recursion on the path.
- (b) Changing `NodeOrderer` to pass a flatter monitor. That changes behaviour the Java defines.

## D9: what does not change

- No landed ref, golden, vector or expected value changes.
- No oracle patch, no `ELK_COMMIT` change, no write to `~/git/knowvah/elk`.
- No change to algorithm behaviour, ordering, signatures or options.
- No change outside the write-sets of T2 to T7. An overflow frame outside `src/alg/{mrtree,radial,vertiflex}/` and
  `BasicProgressMonitor` (EMF, graph, json, guava `Iterables`) is stop 8.
- The translated `docs-site/` pages stay as they are (#133).

## Auto-confirmed (unattended)

Planned 2026-12-14 by `/plan-mission --unattended next --branch chore/issue-queue`.

- **Selection.** `next` resolved to #166. No open issue is `queue:planned`. #166 is the lowest-numbered open
  `queue:ready` issue and has no "Blocked by" line. The maintainer added `queue:ready` on 2026-12-12T22:45Z, which
  answers the issue's own question (D0).
- **D1** chose 17 configurations (one per site option, two shapes, plus the lean shape), warm ladders, and a 60-minute
  time cap per port run. Evidence: #166's table; #67's T1 timings (mrtree 36 to 54 minutes at 10,000); the spore
  time-cap precedent; the planning probes, in which every lead-list site except `findRootOfNode` overflowed at scaled
  depth on the base. Rejected: a fixed 10,000, no cap, option combinations.
- **D2** kept #67's probe order and left the four uncalled methods verbatim. Evidence: an `OrderBalance` reference
  search (the helper only) and a `TreeUtil.{depth,rootDistance,getSubtree}` search (self-calls only). Rejected:
  converting them all.
- **D5** requires byte identity against the base on a raised stack, the reading of "results the same" used by #67, #70
  and #76.
- **D7** follows the landed `checkStackDepth` convention. Evidence: every #67, #70 and #76 site; the maintainer's #167
  comment on the value.
- **D8** brings a core site into scope, conditional on T1. Evidence: the planning `monitor.mts` probe (5,000 ok, 10,000
  overflow), `BasicProgressMonitor.java:253-260`, `NodeOrderer.java:154, 280`. Rejected: a follow-up, or changing the
  monitor passed.
- **Parallel tracks.** T2 to T5 own disjoint files: the three bundles do not import each other, and core is T5's alone.
- **No `.claude/settings.autonomous.json`.** The queue driver supplies permissions.
