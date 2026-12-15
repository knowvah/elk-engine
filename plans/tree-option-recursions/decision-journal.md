<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal: tree-option-recursions (issue #166)

| Date | Task | Kind | Entry |
| ---- | ---- | ---- | ----- |
| 2026-12-14 | plan | note | `next` resolved to #166. No open issue is `queue:planned`. #166 is the lowest open `queue:ready` issue and has no "Blocked by" line. The maintainer added `queue:ready` on 2026-12-12T22:45Z, which answers the issue's question: probe each site's option and convert by #67's recipe (D0). Related, not blocking: #167 (the maintainer endorsed the 100,000 limit; Q3 is still open, see D7). |
| 2026-12-14 | plan | note | Oracle `oracle-build.json`: `8bca22f4` with patches 0001-0004, built 2026-11-25T00:05:58Z. `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.{mrtree,radial,vertiflex}`: empty. |
| 2026-12-14 | plan | probe | Scaled base probes (`$TMPDIR/tree-option-recursions/plan/probe.mts <alg> <shape> <depth> <key=value>`, the queue worktree at `caa9e037`; frames counted over `Error.stackTraceLimit = 400`). mrtree path 1,500 `--stack-size=140`: `weighting=FAN` overflow, 386 frames `NodeOrderer.orderLevelFanDescendants`; `weighting=CONSTRAINT` overflow, 385 frames `orderLevelConstraint`. vertiflex 10,000, default stack, `layoutStrategy=BEND`: path and caterpillar overflow, 395 frames `RelativeXPlacer.recursiveBentlinePlacement`. radial path 2,000 `--stack-size=190`: `wedgeCriteria=LEAF_NUMBER` overflow in `RadialUtil.getNumberOfLeaves`; `sorter=POLAR_COORDINATE` in `PolarCoordinateSorter.setIDForNodes`; `compactor=RADIAL_COMPACTION` in `RadialCompaction.contract`; `compactor=WEDGE_COMPACTION` in `AnnulusWedgeCompaction.contractWedge` (innermost `contourOverlap`). The load during the radial and vertiflex probes was up to 150 (this session's baseline coverage run). No oracle run was made at planning. |
| 2026-12-14 | plan | probe | Lean shape (`plan/lean.mts <D>`, mrtree defaults, a counting wrapper on `TreeUtil.getLeftMost`): D = 300 `ok`, deepest `getLeftMost` chain 299 (D − 1); D = 1,500 on `--stack-size=140` overflowed in `getLeftMost` (the wrapper doubles the frames, so T1 reprobes without it). |
| 2026-12-14 | plan | probe | Monitor chain (`plan/monitor.mts <D>`: `D − 1` nested `subTask(1)` monitors, each `begin(…, 1)`, then `done()` from the deepest up; default stack): 5,000 `ok`, 10,000 and 20,000 overflow (`RangeError`). Mechanism: `BasicProgressMonitor.internalWorked` (`BasicProgressMonitor.ts:171-179`, Java `:253-260`) passes the work to the parent through a tail call while `parent.currentChildWork > 0` and `maxLevels !== 0`. `NodeOrderer` passes `subTask(1 / size)` with `size = 1` on a path or caterpillar, and both pipelines use `new BasicProgressMonitor()` (infinite levels). This is the core site of D8. |
| 2026-12-14 | plan | note | Planning searches. `OrderBalance` is referenced only by its own helper `OrderBalanceSortTEdgeTargetProperty.ts`. `TreeUtil.depth`, `rootDistance` and `getSubtree` call only themselves. `extends BasicProgressMonitor`: 10 test or tool subclasses (`BasicProgressMonitor.test.ts`, `MrTree.test.ts`, `RectPackingLayoutProvider.test.ts`, `layered-site-replay-ops-transform.ts`, `layered-compound-replay-sites.ts`, `rectpacking-replay-provider.ts`, `radial-replay-run.ts`, and the Java `LayeredSiteVectorsOpsUtil`). Landed refs cover every D1 option at shallow depth: `BEND` (`vertiflex*.json`), `LEAF_NUMBER`, `POLAR_COORDINATE` and `RADIAL_COMPACTION` (`radial*.json`), `WEDGE_COMPACTION` (`radial.json`), and `FAN`, `DESCENDANTS` and `CONSTRAINT` (`mrtree*.json`). Open issues searched by symbol: only #65 (upstream defects) and #166 touch these files. |
| 2026-12-14 | plan | baseline | Base `caa9e037`, branch `chore/issue-queue`, tree clean apart from the brief. `npm run format:check` 0; `npm run typecheck` 0; `npm run coverage` exit 0 (gate ok; 1,280 files passed; 52,701 tests passed, 82 skipped; statements 98.93 %, branches 97.13 %, functions 98.67 %, lines 98.97 %; log `coverage-logs/coverage-20261214-213720-99953.log`), run under `nice -n 10` at load 5 to 150 (the planning probes ran beside it). |
| 2026-12-14 | T1 | start | Brief committed as `c808db88` (`docs(plans): add tree-option-recursions mission brief`); squash base `caa9e03798f986ac8eba54852231427a3d941f46` (named by the driver). Branch `chore/issue-queue`. Oracle `oracle-build.json`: `8bca22f4` + patches 0001-0004, built 2026-11-25T00:05:58Z, equal to `tools/oracle/ELK_COMMIT` and `tools/oracle/patches/`; no rebuild. `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.{mrtree,radial,vertiflex} plugins/org.eclipse.elk.core`: three core commits, none in a file this mission touches: `910cc78f` (`ElkMath.java`), `42db3aa6` (`BoxLayoutProvider.java`), `7da82fb1` (`RecursiveGraphLayoutEngine.java`, `TopdownSizeApproximator.java`); the three algorithm bundles: empty. They are after the pin, so the oracle does not run them. Node 26.3.1, `ulimit -s` 8176 KB. Baseline not rerun: the base is `caa9e037`, as at planning. |
| 2026-12-14 | T1 | harness | D6 harness under `$TMPDIR/tree-option-recursions/probe/`, its text in [Scratch harness](#scratch-harness-d6) below. Changes from #67's: AD-18 paths; configurations named by id (`cfg.sh`); `gen.mts` takes `key=value` options and the `lean` and `caterpillarpos` shapes; `ts-run.mts` counts the repeating frames and accepts `src/core/` frames; per-case oracle timeout 60 min; `ladder-job.sh`/`ladders.sh` run N load-gated ladders side by side. Smoke (all 17 configurations at 200, one JVM, and the base port): 16 `equal at 1e-6`; R-POLAR caterpillar is a both-throw (below). Nothing of the harness is in the repository. |
| 2026-12-14 | T1 | deviation | **Stop 6 on D1, pushed forward: R-POLAR on the caterpillar cannot complete at any depth.** The oracle throws `NullPointerException` ("Cannot read field "x" because "position1" is null") at 200, 2,000, 4,000, 6,000, 8,000 and 10,000 in both ladders, and the port throws the matching `TypeError` at `RadialUtil.ts:136` (`RadialUtil.java:154`). Mechanism: `PolarCoordinateSorter.initialize` sorts the root's successors with the polar comparator, which reads `CoreOptions.POSITION` (no default); a caterpillar's root has two successors, so the comparator runs on the first sort, before `setIDForNodes`; a path's lists have one element and never call it. This is the known quirk `docs/conformance.md:2119` records ("Radial position-based options need `org.eclipse.elk.position` on every node"), depth-independent, so it is no depth question. Push-forward: R-POLAR caterpillar stays a configuration whose bar is "both throw the same", and an added configuration, **R-POLAR caterpillarpos** (the caterpillar with `org.eclipse.elk.position` (20i, 0) on spine node i and (20i, 20) on its leaf), carries the caterpillar evidence for `setIDForNodes`. No expected value changes. Not refiled under R2: the earlier radial mission recorded it in `docs/conformance.md`, and a search of `knowvah/elk` and `eclipse-elk/elk` ("polar", "radial", "createPolarComparator") found no report; filing is left to the close-out (T7). |
| 2026-12-14 | T1 | measure | Oracle ladders, vertiflex and radial (`ladders.sh`: one JVM per ladder ascending 2,000, 4,000, 6,000, 8,000, 10,000; four side by side; each JVM waited for a 1-minute load below 12, load at start 2.9 to 9.8; `nice -n 10`). Status per depth (`SOE` = `StackOverflowError`), run1 / run2: V-BEND path 2,000 ok, 4,000-10,000 SOE / same; V-BEND caterpillar the same / same; R-LEAF path ok, ok, SOE, ok, SOE / ok, ok, SOE, ok, ok; R-LEAF caterpillar all ok / all ok (22.7 s at 10,000); R-POLAR path ok, ok, SOE, ok, SOE / same; R-POLAR caterpillar NPE at every depth / same; R-POLAR caterpillarpos all ok (130 s at 10,000) / ok, ok, SOE, ok, SOE; R-RCOMP path ok, ok, SOE, ok, ok / ok, ok, SOE, ok, SOE; R-RCOMP caterpillar all ok / all ok; R-WCOMP path ok, ok, SOE, ok, SOE / same; R-WCOMP caterpillar ok, ok, ok, ok, SOE / all ok (49 s at 10,000). Raw rows: `$TMPDIR/tree-option-recursions/ladders-vr.log`. |
| 2026-12-14 | T1 | measure | Refinement ladders (push-forward, D1 grid refinement), two JVMs each. V-BEND path and caterpillar, 500 to 10,000 step 500: every depth ok in all four ladders (0.1 s to 0.9 s): a JVM warmed from 500 compiles the bent placement before it overflows; one that starts at 2,000 never recovers after 4,000 (above). R-POLAR path 2,000, 4,000, 6,000, 8,000, 8,500, 9,000, 9,500, 10,000: ok, ok, SOE, ok, ok, ok, SOE, SOE in both. R-WCOMP path, same depths: ok, ok, SOE, ok, ok, ok, SOE, SOE / all ok. A first refinement attempt produced no rows: macOS `seq -s ' '` leaves a trailing blank, and `xargs -L 1` joins a line ending in a blank to the next, so three ladders became one job with an invalid depth (journaled for the harness; rerun with the blank stripped). Where two runs completed the same depth, the outputs are `cmp`-identical (R-LEAF caterpillar 10,000, R-RCOMP caterpillar 10,000, V-BEND both shapes 10,000, R-POLAR path 9,000, R-LEAF path 8,000). |
| 2026-12-14 | T1 | decision | **`D_oracle`, vertiflex and radial (stack bars, the deepest depth any ladder completed):** V-BEND path 10,000, caterpillar 10,000; R-LEAF path 10,000, caterpillar 10,000; R-POLAR path **9,000** (9,500 and 10,000 threw in all four ladders), caterpillarpos 10,000, caterpillar none (both-throw at every depth); R-RCOMP path 10,000, caterpillar 10,000; R-WCOMP path 10,000, caterpillar 10,000. Oracle outputs used: V-BEND `oracle/ref1`, R-LEAF path `oracle/run2`, R-LEAF caterpillar, R-POLAR caterpillarpos, R-RCOMP both `oracle/run1`, R-POLAR path `oracle/ref1` (9,000), R-WCOMP path `oracle/ref2`, R-WCOMP caterpillar `oracle/run2`. |
| 2026-12-14 | T1 | measure | Base probes, vertiflex and radial, default stack, JIT, at `D_oracle` (`baseprobe.sh`; frames over `Error.stackTraceLimit = 400`): R-LEAF path and caterpillar overflow, `RadialUtil.getNumberOfLeaves` 390 / 392 frames; R-POLAR path (9,000 — probed at 8,000 before the refinement, overflow) and caterpillarpos overflow, `PolarCoordinateSorter.setIDForNodes` 397 / 395; R-RCOMP both overflow, `RadialCompaction.contract` 390; R-WCOMP both overflow, `AnnulusWedgeCompaction.contractWedge` 398 / 392. V-BEND ok at 2,000 (before the refinement raised `D_oracle`); the planning probe at 10,000 overflowed in `recursiveBentlinePlacement` (395 frames), both shapes. Each matches [sites.md](sites.md)'s planning column. |
| 2026-12-14 | T1 | measure | Time cap (D1), base port, `--stack-size=7000 --max-old-space-size=48000`, JIT, load 8 to 12 (`basetime.sh`): at 2,000 / 4,000, M-FAN path 21.6 s / 133 s, M-FAN caterpillar 30.8 s / 199 s, M-DESC path 17.7 s / 135 s, M-DESC caterpillar 25.1 s / 200 s, M-CONS path 16.3 s / 135 s, M-LEAN lean 51.2 s / (see below). Growth 2,000 → 4,000 is a factor 6 to 8 (exponent 2.6 to 3.0); fitted at exponent 3.0, 10,000 is 15.6 × the 4,000 time: 35 min for the paths and 52 min for the caterpillars, so every weighting rung up to 10,000 is inside the 60-minute cap. A first timing run was cut short when its script was rewritten while it ran (bash reads a script as it goes); all rows above are the rerun. |
| 2026-12-14 | T1 | decision | **T5: go.** The base `monitor.mts` chain (default stack) completes 2,000, 4,000, 5,000 and 6,000 and overflows at 7,000, 8,000 and 10,000. The oracle completed M-FAN caterpillar at 8,000 (`oracle/run1`), above 7,000, so an mrtree weighting configuration's `D_oracle` lies above the chain's overflow depth (D8). |
| 2026-12-14 | T1 | measure | D5 references, vertiflex and radial (`ref.sh`: the base snapshot `git archive caa9e037` under `$TMPDIR/tree-option-recursions/base/`, `node_modules` linked, `node --stack-size=7000 --max-old-space-size=48000`, JIT), sha1: V-BEND path 10,000 `c12bca9af62497cd6faf67482ef17d82fac8a0cc` (2.1 s), V-BEND caterpillar 10,000 `6e9b7e02ae2bea3a27bd324c30a66c3ede0e234c` (3.7 s), R-LEAF path 10,000 `aa7406ee56d40068dea5494e761fc41a03fab20d` (218 s), R-LEAF caterpillar 10,000 `c1ad015685f1c389b4a2c5931a2e37fec606a795` (368 s). |
| 2026-12-14 | T1 | measure | D5 references, radial (continued; same settings): R-POLAR path 9,000 `e43d08459fa67403703b22297ef33b80050e3f56` (307 s), R-RCOMP path 10,000 `01202b74a5a638fc6eb2cf373ce497dda3411fdd` (148 s), R-RCOMP caterpillar 10,000 `641cd22ea92847e3602f2e39800bbba6695080af` (384 s), R-WCOMP path 10,000 `b65971886123f7d4580f057b74583af62e4ce316` (153 s), R-WCOMP caterpillar 10,000 `f1ae46d7e2b99b800a27825b8e3dc63d8dce5e62` (368 s). R-POLAR caterpillar 10,000: `TypeError` "Cannot read properties of null (reading 'x')" at `RadialUtil.ts:136` under `PolarCoordinateSorter.initialize` (`:40`), no output, as the oracle's NPE. **Stop 2 check:** each reference above is `equal at 1e-6` to its oracle output (`compare.mts`), the two V-BEND and two R-LEAF references included. |
| 2026-12-14 | T1 | decision | Time cap, M-LEAN (D1): the base port takes 51.2 s at 2,000 and 471 s at 4,000 (exponent 3.2; the lean tree has about 3D nodes). Fitted: 6,000 about 29 min, 8,000 about 72 min, 10,000 about 148 min. So the M-LEAN grid is 2,000, 4,000 and 6,000, and its `D_oracle` is a **time bar** at the deepest of these the oracle completes. Scaled base probe (`--stack-size=140`, the stricter probe): 900 (about 6,000 on the default stack), 1,000, 1,200 and 1,500 all overflow in `TreeUtil.getLeftMost` (396 of 400 frames; the innermost frames `Iterables.size` → `TNode` iterator are the leaf call, and `Iterables.concat` nests only as wide as one level, at most 3 here, so stop 8 does not apply). |
| 2026-12-14 | T1 | measure | Oracle ladders, mrtree weighting, run1 / run2 (2,000 … 10,000, one JVM each, load-gated): M-FAN path ok, SOE, SOE, SOE, SOE / same; M-DESC path and M-CONS path the same / the same. M-FAN caterpillar ok, ok, SOE, ok, ok (527 s at 10,000); M-DESC caterpillar ok, ok, SOE, SOE, SOE (465 s to the throw at 10,000); M-CONS caterpillar ok, SOE, SOE, SOE, ok (463 s at 10,000). The paths throw at 4,000 and above in a JVM started at 2,000, as V-BEND did; warm refinement ladders (500 step 500 to 10,000, two per weighting) follow. |
| 2026-12-14 | T1 | measure | Refinement ladders, mrtree (two JVMs each, 500 to 10,000 step 500): M-FAN, M-DESC and M-CONS path, every rung ok in all six ladders (10,000 in 223 s to 272 s). M-LEAN lean, cold, 2,000, 4,000, 6,000: ok, ok, ok (180 s at 6,000; run2). R-POLAR caterpillarpos D5 reference 10,000: `cbfa8c2ff1dcaae44bfb10ea2ed9040ea68b6f22` (1,451 s on the base), `equal at 1e-6` to `oracle/run1`. M-LEAN lean 6,000 D5 reference: `ccf7a44b57da5112819282d6267d79a611680d17` (1,564 s), `equal at 1e-6` to `oracle/run2`. |
| 2026-12-14 | T1 | decision | **`D_oracle`, mrtree:** M-FAN path 10,000 (warm ladders), caterpillar 10,000 (`oracle/run1`); M-DESC path 10,000 (warm), caterpillar 4,000 so far (both cold ladders threw from 6,000; warm 500-step ladders running); M-CONS path 10,000 (warm), caterpillar 10,000 (`oracle/run1`); M-LEAN lean **6,000, a time bar** (the cap ends the grid; the D4 method-level deep cases carry the depth beyond). |
| 2026-12-14 | T1 | measure | M-DESC caterpillar warm ladders (500 to 10,000 step 500, two JVMs): every rung ok in both (10,000 in 525 s and 561 s). **`D_oracle`(M-DESC caterpillar) = 10,000**, so every weighting configuration's bar is 10,000. D5 references, mrtree weighting paths (base, `--stack-size=7000 --max-old-space-size=48000`, three side by side): M-FAN path `9aba367483be3140fac168ca7ce5f5ab7d2d70ee` (2,519 s), M-DESC path `607a767b5f8541005c1c0e2ebb74703e8168f2e7` (2,517 s), M-CONS path `7e7eb813fd6efaba36cfb43e176a271dd08cd789` (2,514 s); each `equal at 1e-6` to `oracle/ref1`, and `oracle/ref1` and `oracle/ref2` are `cmp`-identical for all three. |
| 2026-12-14 | batch 2 | plan | Execution plan (parallelism rule, autonomous): T2 to T5 as four `claude` subagents (opus), spawned in one message at 22:23 with disjoint write-sets; the orchestrator commits one commit per track. The Agent calls returned at once and ran in the background (the brief asked for the foreground); the turn was kept open until all four reported. All four stopped at about 22:30 to 22:35 waiting on background work of their own that had already ended; at 23:39 the orchestrator, seeing no file change and no test process for an hour, messaged each to finish in the foreground, and T2, T4 and T5 reported within 10 minutes. The track budgets (stop 7) were overrun in wall time by that idle hour, not by work: no configuration was below D1 when the tracks reported, so stop 7 did not fire. |
| 2026-12-14 | T5 | report | Core monitor (commit `84168b53`). `BasicProgressMonitor.internalWorked` is a loop up the parent chain; each step in Java order: `checkStackDepth(++iterations)`, the `totalWork > 0 && completedWork < totalWork` test, `Float32.add`, `doWorked`, the parent test, then `Float32.mul(Float32.div(work, child.totalWork), parent.currentChildWork)`. Test `src/core/util/BasicProgressMonitor.explicit-stack.test.ts` (67 tests): verbatim recursive twin on 64 seeded monitor trees (`maxLevels` −1/0/1/3; work from {0, −1, −0.5, 0.1, 0.25, 1/3, 1, 2.5, 7, 1e-7, 1e7}; 20 to 99 random `subTask`/`begin`/`worked`/`done` steps, closed and unbegun monitors included), comparing the `doWorked` sequence and every `completedWork` as Float32 bits; a 15,000-deep chain (red before the change, 15,000 `doWorked` calls after); a chain of `MAX_STACK_DEPTH + 2` throws `RangeError` (the D7 convention: a `subTask` chain cannot be cyclic). `monitor.mts 15000`: overflow before, `ok` after. `src/core/util` 34 files 485/485; the 97 test files that use a `BasicProgressMonitor` subclass, 11,492/11,492 (stop 12 did not fire). Jitless: 67/67. Typecheck, prettier, complexity (NLOC 19, CCN 7) clean. Orchestrator review: the loop reads `parentMonitor` and the fields in the Java order; `internalWorked` is private in Java, so the tail call is not virtual and a loop is the same dispatch. |
| 2026-12-14 | T4 | report | Mrtree (commit `60b0658d`). Sites in planning-probe order: `NodeOrderer.orderLevelFanDescendants` (call `NodeOrderer.java:154`; `FanDescendantsFrame`), `orderLevelConstraint` (call `:280`; `ConstraintFrame`), each with an entry helper holding the Java up to the inner loop; at each inner node POSITION (FAN/DESCENDANTS), `getChildrenCopy()`, `subTask(Int32.div(1, n))`, then the push; on the child's pop the sort, `resetOutgoingEdges` and `fillGapsWithLeaves`; `done()` at each activation's end. `TreeUtil.getLeftMost` (tail calls `TreeUtil.java:423, 443`): a loop over `(level, levelDepth)`, `Iterables.concat`/`size` kept, `checkStackDepth(++activations)` per tail call; kept in `TreeUtil.ts` (496 lines), no `TreeUtilLeftMost.ts`. Tests: `src/alg/mrtree/p2order/NodeOrderer.explicit-stack.test.ts` (60 FAN + 60 DESCENDANTS + 60 CONSTRAINT seeded trees, real `FanProcessor`, debug on every 7th seed; compares POSITION, FAN, DESCENDANTS, edge and child orders, property order, error, and the recording monitor's `new/begin/worked/doWorked/subTask/done/log` sequence with work as float bits; 15,000-level caterpillar per weighting, red before; `MAX_STACK_DEPTH + 2` path throws `RangeError`; the deep and limit cases use `new BasicProgressMonitor(1)` so the chain does not propagate and the case measures the orderer alone), `src/alg/mrtree/TreeUtil.explicit-stack.test.ts` (60 trees, every (level, depth) pair, depths −7 to n+2; 15,000 path and lean `b` subtree, red before; `MAX_STACK_DEPTH + 2` limit). Scaled probes (1,500 on `--stack-size=140`) with T5 in the tree: all seven configurations `ok`. Lean evidence: base 1,500/140 overflow at `getLeftMost` nesting 277; converted nesting 1, same deepest depth argument (1,499). mrtree suite 57 files, 1,217/1,217, replays unchanged; jitless 251/251; typecheck, prettier, complexity clean. Orchestrator review: same visit and evaluation order as `NodeOrderer.java:107-163, 198-288` and `TreeUtil.java:404-447`; `concat` nests only as wide as one level. |
| 2026-12-14 | T2 | report | Vertiflex (commit `25a4c8dd`). Sites in probe order (real runs at 10,000, default stack): `RelativeXPlacer.recursiveBentlinePlacement` (395 of 400 frames; call `RelativeXPlacer.java:307`), then, reprobed, `BendEdgeRouter.routeEdges` (397 of 400; call `BendEdgeRouter.java:77`). Bent loop: `enterBentlinePlacement` (`:297-304`) and the post-order block `placeBentlineChildren` (`:311-399`, `childrenSize` once after the loop); the frame type `StraightFrame` is renamed `PlacementFrame` and shared (push-forward, frame layout). Router: a `RouteFrame` with a live `allOutgoingEdges` iterator, per-edge step `routeEdge` (`:58-76`) with the null-unboxing `TypeError` before `createBendPoint`, target pushed after it. The router's `@see BendEdgeRouter.java:46` was wrong and is now `:56` (same-file one-line fix). Tests: `RelativeXPlacer.bent.explicit-stack.test.ts` (60 seeded BEND layouts in four modes, ≥ 40 reaching the method; 15,000 path and caterpillar, red before; cyclic a→b→c→b: port and twin `RangeError`; 64 tests), `BendEdgeRouter.explicit-stack.test.ts` (60 seeded layouts plus 60 direct routings, ≥ 5 throwing the unboxing `TypeError` mid-walk; 15,000 path, red before; the cycle: both `RangeError`; 124 tests); twin effects are the full `dumpVertiFlex` (outlines, `EDGE_BEND_HEIGHT`, sections and bend points as hex bits), property-key order and thrown class and message. A harness slip in the new router test (its deep case read a thrown twin through the result tuple) was fixed before the test was ever green; no expected value changed. Vertiflex suite 21 files 937/937, replays unchanged; jitless 188/188; prettier and complexity clean. Fixtures: additive builders in `test/helpers/vertiflex-tree-fixtures.ts`. |
| 2026-12-14 | T6 | evidence | Vertiflex final evidence (snapshot `git archive 25a4c8dd` in `$TMPDIR/tree-option-recursions/final-src/`, default stack, JIT, no node flags): V-BEND path 10,000 `ok` 1.5 s, caterpillar 10,000 `ok` 3.0 s; each `cmp`-identical to its D5 reference (`c12bca9a…`, `6e9b7e02…`; base 2.1 s and 3.7 s on the raised stack) and `equal at 1e-6` to the oracle. **V-BEND done (both shapes).** |
| 2026-12-15 | T3 | report | Radial (commit `a5f72919`). Sites from the T1 base probes: `RadialUtil.getNumberOfLeaves` (call `RadialUtil.java:135`; `LeafFrame` with the successors list, which `getSuccessors` builds fresh per call; a frame without successors returns 1, each child's count added in successor order), `PolarCoordinateSorter.setIDForNodes` (call `:88`; `IdFrame`; ORDER_ID `id++`, `getSuccessors`, the quadrant sort, then the push; the child starts at the parent's `nextLayerId` and its return becomes it; the quadrant step split off as `sortByQuadrant` for the limits), `RadialCompaction.contract` (tail call `:81`; public signature kept; body `contractLevel`, `lastRadius` set before the next level) and `AnnulusWedgeCompaction.contractWedge` (tail call `:118`; the arguments shift per iteration; body `contractWedgeLevel`). Each depth-checked per push or per level. `findRootOfNode` **not needed**: R-POLAR completes without it (it runs once per sorter, on a list of depth 1). Tests (`*.explicit-stack.test.ts` beside each): `RadialUtil` 60 trees, every node; `PolarCoordinateSorter` 64 trees (every 4th drops one position, both throw the same `TypeError` part-way with equal writes); `RadialCompaction` 60 trees through `compact` (3 sorters × radius / spacing / step; `contractLayer`/`moveNode` order, `lastRadius` and location bits, ORDER_IDs); `AnnulusWedgeCompaction` 60 trees through `compact` with a shared 20,000-call cap (one tree reaches it: the ELK defect below). Deep cases 15,000, each red before the change; cyclic successor structures: port and twin `RangeError` (for `contractWedge` at method level, since `compact` on a cycle loops for ever in the contour `while` first). Radial suite 39 files, 1,556/1,556, replays unchanged; jitless 12/12; typecheck, prettier, complexity clean. Orchestrator review: same visit and evaluation order as `RadialUtil.java:128-139`, `PolarCoordinateSorter.java:68-91`, `RadialCompaction.java:63-83`, `AnnulusWedgeCompaction.java:97-120`; nothing in Java or TS extends either compactor or the sorter, so turning the self-call into a loop changes no dispatch. |
| 2026-12-15 | T3 | fix | Write-set (the mission prompt makes it a plan): T3's line shifts broke the landed fitness test `test/architecture/math-call-sites.fitness.test.ts` ("cites the line of every call in the TS column"). `docs/conformance.md` rows 295, 296, 302: `RadialUtil.ts:138` → `:165`, `:151` → `:178`, `PolarCoordinateSorter.ts:57` → `:98` (the moved `Math.atan2` calls). No assertion changed; 19 architecture files, 283/283 after. Also moved by T3, for the T1 rows above: the comparator's `TypeError` line is now `RadialUtil.ts:163` (was `:136`). In the T3 commit. |
| 2026-12-15 | T3 | divergence | **ELK defect, both hang (R2), found by T3's twin test and diagnosed by the orchestrator.** **Mechanism A:** a node contracted toward the root center lands exactly on it; `contractLayer` divides by the zero length (`AbstractRadiusExtensionCompaction.java:57-61`, `x *= compactionStep / length`, `0 * Infinity`), the position becomes `NaN`, every overlap test is false, and `while (!isOverlapping)` (`AnnulusWedgeCompaction.java:102`; `RadialCompaction.java:67`) never ends. **Origin:** `AbstractRadiusExtensionCompaction.java:57-61`, reached because `overlap` (`:140-151`, strict `<` only) is false for coincident rectangles and for two on one horizontal line. **Causal chain:** a 2-node path with WEDGE_COMPACTION, radius 30, step 10, spacing 0: `n1` at (-35, -5) steps to (-25, -5), (-15, -5), (-5, -5) = the root, then `(NaN, NaN)` for ever (port trace). **Mechanism B** (T3's twin seed 20,261,217 tree 35, and eclipse-elk/elk#254's never-finishing graph): a center distance `L` below the step flips between `L` and `step − L` (#254's `n10`: centers 0.70 and 0.30 from the root's, step 1, 1,000,000 calls without `NaN`). **Ruled out:** the conversion (the hang reproduces on the base, T3 found it while still recursive) and depth (one activation). **Evidence on the oracle:** the 2-node repro times out at 10 s; without radius, step or spacing it completes; RADIAL_COMPACTION times out on 3 nodes; the port hangs on the same inputs (30 s `timeout`). Filed **knowvah/elk#59** (`queue:ready`, fork standard: minimal `.elkt` repro, shrink table, mechanism, `git log -L` → `8d889383` 2017-06-02, what was and was not checked, `fix/radial-compaction-center-nan`), citing eclipse-elk/elk#254 as the upstream report of the symptom. Nothing is commented on eclipse-elk (queue rule). Resolved for elk-engine (R2): no elk-engine issue. |
| 2026-12-15 | T6 | evidence | Radial final evidence (snapshot `git archive a5f72919` in `final-src2/`, default stack, JIT, no flags): R-LEAF path 10,000 `ok` 240 s, caterpillar 10,000 `ok` 404 s; each `cmp`-identical to its D5 reference (base 218 s and 368 s on the raised stack) and `equal at 1e-6` to the oracle. **R-LEAF done (both shapes).** |
| 2026-12-15 | T6 | evidence | mrtree and radial final evidence (continued; snapshots `final-src/` = `25a4c8dd` for mrtree and core, `final-src2/` = `a5f72919` for radial; default stack, JIT, no flags): M-FAN path 10,000 `ok` 2,311 s, M-DESC path 10,000 `ok` 2,314 s, M-CONS path 10,000 `ok` 2,314 s (three side by side; base references 2,519 s, 2,517 s, 2,514 s on the raised stack); R-RCOMP path 10,000 `ok` 238 s (base 148 s); R-POLAR path 9,000 `ok` 459 s (base 307 s). Each `cmp`-identical to its D5 reference and `equal at 1e-6` to the oracle. |
| 2026-12-15 | T6 | evidence | Corpus sweep, tree algorithms, converted against base (`ts-layout-compare.ts --algorithms mrtree,radial,vertiflex --shards 4`, on `final-src2/` and on the base snapshot, `ELK_MODELS_DIR` and `ELK_ORACLE_DIR` set because the snapshots live under `$TMPDIR`): mrtree 817 `ok`, 89 `both-throw`; radial 540 `ok`, 1 `mismatch` (the accepted last-ulp case), 365 `both-throw`; vertiflex 352 `ok`, 553 `both-throw`, 1 excluded; 0 `ts-only-throw`, `oracle-only-throw`, `ts-aborted` — #67's counts. All 2,718 cases have the same category and detail on both sides (`sweep/base.json`, `sweep/after.json`). Exit 1 on both sides is the one accepted finding. |
| 2026-12-15 | T6 | evidence | Radial final evidence (continued): R-WCOMP path 10,000 `ok` 235 s (base 153 s), R-RCOMP caterpillar 10,000 `ok` 504 s (base 384 s), R-WCOMP caterpillar 10,000 `ok` 489 s (base 368 s); each `cmp`-identical to its D5 reference and `equal at 1e-6` to the oracle. R-POLAR caterpillar (unpositioned) 10,000: `TypeError` "Cannot read properties of null (reading 'x')" at `RadialUtil.ts:163` (the comparator, `RadialUtil.java:154`), as the oracle's `NullPointerException` at every depth; unchanged from the base. **R-LEAF, R-RCOMP, R-WCOMP done (both shapes); R-POLAR path done (9,000).** |
| 2026-12-15 | T6 | issue | R2, the R-POLAR caterpillar both-throw (T1 stop-6 row): filed **knowvah/elk#60** (`queue:ready`, fork standard): minimal repro a root with two children and `radial.sorter: POLAR_COORDINATE` (oracle `NullPointerException`; without the sorter ok; a 2-node path ok; node x/y via `layout [ position: … ]` still throws, since the comparator reads the `org.eclipse.elk.position` option), mechanism (`PolarCoordinateSorter.java:51-58` → `RadialUtil.java:149-156`, `getProperty(POSITION)` has no default), history `8d889383` (2017-06-02), searches of both repositories empty, branch `fix/radial-polar-sorter-position-npe`. Resolved for elk-engine (R2). |
| 2026-12-15 | T6 | gate | Gates on the final source so far: `npm run typecheck` exit 0; `npm run complexity` report read, no violation (only the two AST-only notes `ElkGraphReferences.ts:113`, `ElkGraphUtil.ts:173`, untouched); `npm run codeql` exit 0, "codeql: ok, every finding is accepted" (no new entry in `tools/codeql/accepted.json`). |
| 2026-12-15 | T6 | evidence | R-POLAR caterpillarpos 10,000 (final-src2): `ok` 2,126 s (base reference 1,451 s), `cmp`-identical to `cbfa8c2f…`, `equal at 1e-6` to the oracle. **R-POLAR caterpillarpos done; every radial configuration is done.** T3's own run of it was ended at about 20 minutes by its tool's limit, before it printed a status; this run is the evidence. D5 reference M-DESC caterpillar 10,000: `17d489f746e5b0e5a143378ebe036509a1ee06ba` (3,706 s), `equal at 1e-6` to `oracle/ref1` (`ref1` and `ref2` `cmp`-identical). |
| 2026-12-15 | T6 | evidence | mrtree final evidence (concluded; `final-src/` = `25a4c8dd`, default stack, JIT, no flags): M-LEAN lean 6,000 `ok` 1,813 s (base 1,564 s); M-FAN caterpillar 10,000 `ok` 3,437 s, M-CONS caterpillar 10,000 `ok` 3,442 s, M-DESC caterpillar 10,000 `ok` 3,378 s (bases 3,609 s, 3,609 s, 3,706 s); each `cmp`-identical to its D5 reference and `equal at 1e-6` to the oracle. **Every mrtree configuration is done.** Source check: `git diff --name-only 25a4c8dd a5f72919` names only radial files and `docs/conformance.md`, which no mrtree, vertiflex or core run executes; `packages/` is unchanged since `a5f72919`, the radial snapshot. |
| 2026-12-15 | T6 | decision | **All 17 configurations of D1 are done** (plus R-POLAR caterpillarpos): ok on Node's default stack at `D_oracle`, `equal at 1e-6` to the oracle, `cmp`-identical to the D5 reference; R-POLAR caterpillar is a both-throw at every depth (knowvah/elk#60). No partial, so no close-out `follow-up` (T7 step 1 skipped). Stop 8 never fired: no probe overflowed in a frame outside the three bundles and `BasicProgressMonitor` (T6 step 1 has nothing to decide). |
| 2026-12-15 | T7 | gate | Queue gates 1-7 on the final tree (`131f64da`, before the README summary): `npm run format:check` exit 0 ("All matched files use Prettier code style!"); `npm run typecheck` exit 0; `npm run complexity` report read, no violation (the two AST-only notes `ElkGraphReferences.ts:113`, `ElkGraphUtil.ts:173`, untouched); `npm run coverage`, detached, exit 0 ("coverage gate: ok"; 1,289 files passed; 53,219 tests passed, 82 skipped; statements 98.93, branches 97.14, functions 98.67, lines 98.97; "every file is at its bar"); `npm run docs:build` exit 0 ("build complete"); `npm run codeql` exit 0 ("codeql: ok, every finding is accepted"; no new `accepted.json` entry); `git diff --exit-code caa9e037 -- packages/elk-engine/test/golden/refs/` exit 0. Test files 1,280 → 1,289 (the nine new `*.explicit-stack.test.ts`), tests 52,701 → 53,219 (R1: inventory). |
| 2026-12-15 | T7 | note | Follow-up issue (T7 step 1): none filed. No configuration is partial, sites.md has no `follow-up` row, and no doc names a D2 `verbatim` site as open. Comments: #166 (outcome, `D_oracle` per configuration, sites, fork issues), #167 (the 13 new `checkStackDepth` call sites with line numbers, for Q3). Roadmap revision appended; README summary written; squash next, tag `tree-option-recursions/pre-squash`. |
| 2026-12-15 | review | note | Code review of `caa9e037..ebcb1d1f` (`/code-review`, 11 Sonnet reviewers, Sonnet dedup and scoring): APPROVE WITH NITS, 29 items in `code-review-tasks.md` (2 Warnings, 23 Suggestions, 4 Notes); 20 findings scored below the cut are not in the task file. Each item was checked against the source before a change; none was refuted. The task file is kept at `.claude/mission-logs/tree-option-recursions-review-tasks.md` of the main checkout, not committed. |
| 2026-12-15 | review | fix | Docs. `sites.md`: the doubled pipe of ten Outcome rows is now a single pipe, so the Outcome column renders. `docs/conformance.md`: a radial quirk bullet, `getNumberOfLeaves` (`RadialUtil.java:128-139`) walks every path with no memo and radial runs no tree check, so shared children (a chain of diamonds) cost time exponential in depth that `checkStackDepth` does not bound; untrusted input must be a tree (Java-faithful, no code change). The recursion bullet names `RadialUtil.findRootOfNode` as a called recursion kept verbatim; a cost sentence links #168. `docs/architecture/alg-trees.md`: the `RelativeXPlacer.ts` row says the two placements are explicit-stack loops (§ 7); the ladder sentence says two initial plus two refinement ladders and that 10,000 is the top of the grid, not a measured limit, with the WEDGE_COMPACTION 1-of-4 caveat; a cost sentence with #168 and the note that the evidence is Node-only. Mission prose added over 120 columns is reflowed to 120 (code fences, tables and inline code spans kept whole). |
| 2026-12-15 | review | fix | Source comments, no behaviour change. `StackDepth.ts`: the `MAX_STACK_DEPTH` doc says the limit bounds depth, not work (a level list that grows on a cyclic, branching successor structure exhausts time or memory first, as the Java does before its stack overflows); the `checkStackDepth` doc pins the count convention (a site may count one or two activations fewer than the Java holds: a leaf that pushes no frame, or the last, empty-level activation of a tail-call loop), each site's count pinned by a test. `RadialCompaction.contract` and `AnnulusWedgeCompaction.contractWedge` docs carry the same narrowing; `contractWedge` documents that `wedgeParent` is no longer read and stays for signature parity with `AnnulusWedgeCompaction.java:97`. `FanDescendantsFrame` documents that `tPNode` is set with `children` and read only while `children` is non-null. `@see` tags on the nine new private helpers. The four Notes are added verbatim: the twin-install comment (`AnnulusWedgeCompaction.explicit-stack.test.ts`), the file-size comment at the head of `TreeUtil.ts` (now 498 lines), the endless-contraction comment above both `while (!isOverlapping)` loops, and the monitor-ceiling comment in `BasicProgressMonitor.internalWorked`. |
| 2026-12-15 | review | fix | Source idiom. `RadialUtil.getNumberOfLeaves` and `PolarCoordinateSorter.setIDForNodes`: `as LeafFrame` / `as IdFrame` / `as ElkNode` on stack pops and list reads become `!`, as at the other converted sites (the pre-existing `nodes[0] as ElkNode` of `PolarCoordinateSorter.sort` is not the mission's and stays). `BendEdgeRouter.routeEdge` reads no instance state, so it is `private static` (the sibling `StraightEdgeRouter.routeEdge` is untouched). |
| 2026-12-15 | review | decision | The splits `RadialCompaction.contractLevel` and `AnnulusWedgeCompaction.contractWedgeLevel` (T3, recorded only as "body" above): each holds the body of one Java activation (`RadialCompaction.java:65-80`, `AnnulusWedgeCompaction.java:99-117`) and returns the argument of its tail call; the public or private Java method keeps its signature and becomes the level loop with the depth check. Reason: `contractWedge` with its body inline is about 44 NLOC (lizard: loop 20, body 24), over the 30-NLOC limit; `RadialCompaction` (8 + 18) is split the same way so the two compactors read alike. No logic moves across the boundary: the statements and their order are the Java's. |
| 2026-12-15 | review | fix | Tests. Deep vertiflex (D4.3): new "a 15000-deep %s equals the twin run on a raised stack" (path and caterpillar, BEND): the port on the default stack equals the twin run in a worker with a 256 MB stack (`test/helpers/raised-stack.ts`, which imports the test file itself under a `vitest` stub, so the twin stays test-local per D4.1), compared by a summary linear in depth (each node's id, x bits, scalar properties and property keys, the root outlines); a full dump grows as O(n²) through the outline chains. Same for `BendEdgeRouter` on a 15,000-node path. The four radial depth cases and the TreeUtil, NodeOrderer and monitor cases assert through one helper `test/helpers/depth-check.ts` (`RangeError`, `STACK_OVERFLOW_MESSAGE`, the site's frame on the stack). New fault cases: `NodeOrderer` (a `doBegin` throw part-way, every effect equal to the twin's, power check ≥ the tree count) and `BasicProgressMonitor` (a `doWorked` throw at each of 8 chain levels, log and `completedWork` equal to the twin's). The boundary finding: `StackDepth.test.ts:24,31` already pins MAX passes and MAX + 1 throws; new `test/explicit-stack/site-depth-counts.test.ts` pins how many activations each of the 11 sites counts on a 12-deep input against the Java's count (three counts, `RadialCompaction.contract` and the two vertiflex placements, are one fewer, documented by the convention above), so each site's boundary follows without a 100,000-deep run. Named `MIN_INNER_NODES = 200`; `NodeOrderer` cases carry the weighting value (no lookup by name); both twin headers state that the twin shares the port's step helpers. Sanity tests for the new helpers: `radial-tree-fixtures.test.ts`, `vertiflex-tree-fixtures.test.ts`, `raised-stack.test.ts` (a 200,000-deep recursion that overflows the default stack completes in the worker; the stub's `expect` throws), `depth-check.test.ts`. R1: counts only grow (new cases), no expected value changed. |
| 2026-12-15 | review | fix | Gate fix, attempt 1 of 2: the first coverage run failed only `math-call-sites.fitness.test.ts` ("cites the line of every call"). Mechanism: the two-line `@see` blocks added above `RadialUtil.enterLeafFrame` and `PolarCoordinateSorter.sortByQuadrant` moved the `Math.atan2` calls below them by 2 lines; `docs/conformance.md` (#math-call-sites) cited the old lines. The TS cells now read `RadialUtil.ts:167`, `:180` and `PolarCoordinateSorter.ts:100` (was 165, 178, 98); the Java cells are unchanged. The same run printed DEP0205 (`module.register()` deprecated, Node 26) once per raised-stack worker (5): the helper's resolve hook now uses the in-thread `module.registerHooks` (tsx 4.23 already does), and the rerun prints none. |
| 2026-12-15 | review | gate | Queue gates 1-7 on the reviewed tree: `npm run format:check` exit 0 (run after `code-review-tasks.md` left the tree); `npm run typecheck` exit 0; `npm run complexity` report read, no violation (only the AST-only notes `ElkGraphReferences.ts:113`, `ElkGraphUtil.ts:173`, untouched); `npm run coverage` exit 0, 1,294 files, 53,437 passed, 82 skipped, every file at its bar (statements 98.93%, branches 97.14%, functions 98.67%, lines 98.97%); `npm run docs:build` exit 0; `npm run codeql` exit 0, "every finding is accepted", no new `accepted.json` entry; `git diff --exit-code packages/elk-engine/test/golden/refs/` exit 0, no recorder input changed (the source edits are comments, `!` for casts and a `static`). |

## Scratch harness (D6)

The probe scripts as they ran, under `$TMPDIR/tree-option-recursions/probe/` (none is in the repository). `cfg.sh` maps
a configuration id to its algorithm and options; `ts.sh` and `oracle.sh` run one case; `compare.mts` applies the AD-4
bar.

### `cfg.sh`

```sh
# cfg.sh <cfg>: sets ALG and OPTS for a D1 configuration (sourced).
case "$1" in
  V-BEND) ALG=vertiflex; OPTS="org.eclipse.elk.vertiflex.layoutStrategy=BEND" ;;
  R-LEAF) ALG=radial; OPTS="org.eclipse.elk.radial.wedgeCriteria=LEAF_NUMBER" ;;
  R-POLAR) ALG=radial; OPTS="org.eclipse.elk.radial.sorter=POLAR_COORDINATE" ;;
  R-RCOMP) ALG=radial; OPTS="org.eclipse.elk.radial.compactor=RADIAL_COMPACTION" ;;
  R-WCOMP) ALG=radial; OPTS="org.eclipse.elk.radial.compactor=WEDGE_COMPACTION" ;;
  M-FAN) ALG=mrtree; OPTS="org.eclipse.elk.mrtree.weighting=FAN" ;;
  M-DESC) ALG=mrtree; OPTS="org.eclipse.elk.mrtree.weighting=DESCENDANTS" ;;
  M-CONS) ALG=mrtree; OPTS="org.eclipse.elk.mrtree.weighting=CONSTRAINT" ;;
  M-LEAN) ALG=mrtree; OPTS="" ;;
  *) echo "unknown cfg $1" >&2; exit 2 ;;
esac
```

### `gen.mts`

```ts
// gen.mts <alg> <shape> <depth> <out.json> [key=value...]: a deep path, caterpillar or lean tree as ELK JSON (D6, D1).
// alg: mrtree | radial | vertiflex; shape: path | caterpillar | caterpillarpos | lean. caterpillarpos is a caterpillar
// whose nodes carry org.eclipse.elk.position (spine (20i, 0), leaf (20i, 20)), for the polar sorter's comparator. Nodes 10 x 10; options not given keep defaults.
import { writeFileSync } from 'node:fs';

const [alg, shape, depthArg, out, ...opts] = process.argv.slice(2);
const depth = Number(depthArg);
if (!['mrtree', 'radial', 'vertiflex'].includes(alg ?? '') || !['path', 'caterpillar', 'caterpillarpos', 'lean'].includes(shape ?? '')) {
  throw new Error('usage: gen.mts <mrtree|radial|vertiflex> <path|caterpillar|caterpillarpos|lean> <depth> <out.json> [key=value...]');
}
if (!Number.isInteger(depth) || depth < 4 || out === undefined) throw new Error('bad depth or out');
const SIZE = 10;
const children: unknown[] = [];
const edges: unknown[] = [];
let edgeCount = 0;
const node = (id: string, pos?: [number, number]) =>
  children.push(
    pos === undefined
      ? { id, width: SIZE, height: SIZE }
      : { id, width: SIZE, height: SIZE, layoutOptions: { 'org.eclipse.elk.position': `(${String(pos[0])},${String(pos[1])})` } },
  );
const edge = (id: string, s: string, t: string) => edges.push({ id, sources: [s], targets: [t] });
if (shape === 'lean') {
  // D1: r -> a1..a(D-1); r -> b; b -> c1..c(D-3); b -> d1..d(D-2); out-edges in that order.
  const chain = (p: string, from: string, n: number) => {
    let prev = from;
    for (let i = 1; i <= n; i++) {
      node(`${p}${String(i)}`);
      edge(`e${String(edgeCount++)}`, prev, `${p}${String(i)}`);
      prev = `${p}${String(i)}`;
    }
  };
  node('r');
  chain('a', 'r', depth - 1);
  node('b');
  edge(`e${String(edgeCount++)}`, 'r', 'b');
  chain('c', 'b', depth - 3);
  chain('d', 'b', depth - 2);
} else {
  const spine = shape === 'path' ? 'n' : 's';
  const pos = shape === 'caterpillarpos';
  for (let i = 0; i < depth; i++) {
    node(`${spine}${String(i)}`, pos ? [20 * i, 0] : undefined);
    if (i > 0) edge(`e${String(i)}`, `${spine}${String(i - 1)}`, `${spine}${String(i)}`);
    if (shape !== 'path') {
      node(`l${String(i)}`, pos ? [20 * i, 20] : undefined);
      edge(`f${String(i)}`, `${spine}${String(i)}`, `l${String(i)}`);
    }
  }
}
const layoutOptions: Record<string, string> = { 'elk.algorithm': `org.eclipse.elk.${alg}` };
for (const o of opts) {
  const eq = o.indexOf('=');
  if (eq < 1) throw new Error(`bad option ${o}`);
  layoutOptions[o.slice(0, eq)] = o.slice(eq + 1);
}
const graph = { id: 'root', layoutOptions, children, edges };
writeFileSync(out, JSON.stringify(graph) + '\n');
```

### `ts-run.mts`

```ts
// ts-run.mts <in.json> <out.json>: one case through the TS pipeline in this process (D6). REPO = the checkout to load.
// Prints one JSON line: {"status":"ok"|"overflow"|"threw","frame":...,"counts":...,"ms":...}.
import { readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const [input, output] = process.argv.slice(2);
const repo = process.env['REPO'];
if (input === undefined || output === undefined || repo === undefined) throw new Error('usage: REPO=<checkout> ts-run.mts <in.json> <out.json>');
Error.stackTraceLimit = 400;
const pipeline = (await import(pathToFileURL(path.join(repo, 'packages/elk-engine/tools/corpus/ts-layout-pipeline.ts')).href)) as {
  layoutToJson: (text: string, source: string, row: unknown) => string;
};
const row = { caseId: path.basename(input), tier: 'native', algorithm: '', variant: 'default', modelId: input, verdict: 'ok', ms: 0 };
const start = performance.now();
let result: Record<string, unknown>;
try {
  const text = pipeline.layoutToJson(readFileSync(input, 'utf8'), 'json', row);
  writeFileSync(output, text.endsWith('\n') ? text : text + '\n');
  result = { status: 'ok' };
} catch (err) {
  const e = err as Error;
  const lines = (e.stack ?? '').split('\n').filter((l) => l.includes('    at '));
  const first = lines.find((l) => l.includes('/src/alg/') || l.includes('/src/core/')) ?? null;
  const counts = new Map<string, number>();
  for (const l of lines) {
    const m = /at (\S+)/.exec(l);
    if (m) counts.set(m[1]!, (counts.get(m[1]!) ?? 0) + 1);
  }
  const isOverflow = e instanceof RangeError && /call stack/i.test(e.message);
  result = {
    status: isOverflow ? 'overflow' : 'threw',
    name: e.name,
    message: e.message.slice(0, 200),
    frame: first === null ? null : first.trim().replace(repo, ''),
    top: lines.slice(0, 4).map((l) => l.trim().replace(repo, '')),
    counts: [...counts].sort((a, b) => b[1] - a[1]).slice(0, 5),
  };
}
result['ms'] = Math.round(performance.now() - start);
console.log(JSON.stringify(result));
```

### `ts.sh`

```sh
#!/usr/bin/env bash
# ts.sh <cfg> <shape> <depth> [node flags...]: generate the input if missing and run the TS pipeline in a fresh node.
# cfg names a D1 configuration (cfg.sh). REPO (default: the queue worktree) is the checkout whose src/ runs;
# OUT (default out-ts) the output directory.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO="${REPO:-$HOME/git/knowvah/elk-engine-queue}"
OUT="${OUT:-$HERE/../out-ts}"
cfg="$1"; shape="$2"; depth="$3"; shift 3
. "$HERE/cfg.sh" "$cfg"
mkdir -p "$HERE/../in" "$OUT"
in="$HERE/../in/$cfg-$shape-$depth.json"
cd "$REPO"
# shellcheck disable=SC2086
[ -f "$in" ] || node --import tsx "$HERE/gen.mts" "$ALG" "$shape" "$depth" "$in" $OPTS
printf '%s %s %s ' "$cfg" "$shape" "$depth"
REPO="$REPO" nice -n 10 node --import tsx "$@" "$HERE/ts-run.mts" "$in" "$OUT/$cfg-$shape-$depth.json"
```

### `oracle.sh`

```sh
#!/usr/bin/env bash
# oracle.sh <runName> <cfg> <shape> <depth>...: one JVM lays out the listed depths of one configuration, in order.
# Output: ../oracle/<runName>/<cfg>-<shape>-<depth>.json and one result line per case on stdout.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO="${REPO:-$HOME/git/knowvah/elk-engine-queue}"
run="$1"; cfg="$2"; shape="$3"; shift 3
. "$HERE/cfg.sh" "$cfg"
out="$HERE/../oracle/$run"
mkdir -p "$HERE/../in" "$out"
cases="$out/$cfg-$shape.cases.jsonl"
: >"$cases"
cd "$REPO"
for depth in "$@"; do
  in="$HERE/../in/$cfg-$shape-$depth.json"
  # shellcheck disable=SC2086
  [ -f "$in" ] || node --import tsx "$HERE/gen.mts" "$ALG" "$shape" "$depth" "$in" $OPTS
  printf '{"id":"%s-%s-%s","input":"%s","mode":"layout"}\n' "$cfg" "$shape" "$depth" "$in" >>"$cases"
done
ELK_SWEEP_TIMEOUT_MS="${ELK_SWEEP_TIMEOUT_MS:-3600000}" nice -n 10 bash packages/elk-engine/tools/oracle/run.sh --cases "$cases" "$out" 2>/dev/null
```

### `compare.mts`

```ts
// compare.mts <expected.json> <actual.json>: compareLayout at 1e-6 (AD-4); exit 1 on diffs. REPO = the checkout.
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const [expected, actual] = process.argv.slice(2);
const repo = process.env['REPO'];
if (expected === undefined || actual === undefined || repo === undefined) throw new Error('usage: REPO=<checkout> compare.mts <expected> <actual>');
const cmp = (await import(pathToFileURL(path.join(repo, 'packages/elk-engine/test/golden/compare-json.ts')).href)) as {
  compareLayout: (e: unknown, a: unknown) => { ok: boolean; diffs: unknown[] };
  formatDiffs: (d: unknown[]) => string;
};
const result = cmp.compareLayout(JSON.parse(readFileSync(expected, 'utf8')), JSON.parse(readFileSync(actual, 'utf8')));
if (result.ok) {
  console.log('equal at 1e-6');
} else {
  console.log(`${String(result.diffs.length)} diffs\n${cmp.formatDiffs(result.diffs.slice(0, 20))}`);
  process.exit(1);
}
```

### `ladder-job.sh`

```sh
#!/usr/bin/env bash
# ladder-job.sh <run> <cfg> <shape> <depth>...: wait for 1-min load < 12, then one oracle JVM over the depths in order.
set -uo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
run="$1"; cfg="$2"; shape="$3"; shift 3
while :; do
  l=$(uptime | sed 's/.*load averages: //' | cut -d' ' -f1)
  [ "$(echo "$l < 12" | bc)" = 1 ] && break
  sleep 20
done
start=$(date +%s)
res=$(bash "$HERE/oracle.sh" "$run" "$cfg" "$shape" "$@" | tr '\n' ' ')
echo "# $run $cfg $shape load-at-start $l wall $(( $(date +%s) - start ))s :: $res"
```

### `ladders.sh`

```sh
#!/usr/bin/env bash
# ladders.sh <jobs file> [parallel]: runs ladder-job.sh over each line ("run cfg shape depth..."), N side by side.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
xargs -P "${2:-4}" -L 1 bash "$HERE/ladder-job.sh" < "$1"
```

### `baseprobe.sh`

```sh
#!/usr/bin/env bash
# baseprobe.sh <cfg> <shape> <depth> [node flags]: the base snapshot (default: Node's default stack), one whole line out.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
line=$(REPO="${REPO:-$HERE/../base}" OUT="${OUT:-$HERE/../out-baseprobe}" bash "$HERE/ts.sh" "$@" 2>&1 | tr '\n' ' ')
echo "$line"
```

### `basetime.sh`

```sh
#!/usr/bin/env bash
# basetime.sh <cfg> <shape> <depth>: the base snapshot on a raised stack and heap (timing, D1 time cap), one line out.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
line=$(REPO="$HERE/../base" OUT="$HERE/../out-basetime" bash "$HERE/ts.sh" "$1" "$2" "$3" --stack-size=7000 --max-old-space-size=48000 2>&1 | tr '\n' ' ')
echo "$line"
```

### `ref.sh`

```sh
#!/usr/bin/env bash
# ref.sh <cfg> <shape> <depth>: the D5 reference, the base snapshot on --stack-size=7000 (heap raised), with sha1.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
line=$(REPO="$HERE/../base" OUT="$HERE/../ref" bash "$HERE/ts.sh" "$1" "$2" "$3" --stack-size=7000 --max-old-space-size=48000 2>&1 | tr '\n' ' ')
f="$HERE/../ref/$1-$2-$3.json"
sha=$( [ -f "$f" ] && shasum "$f" | cut -d' ' -f1 )
echo "$line sha1=${sha:-none}"
```

### `final.sh`

```sh
#!/usr/bin/env bash
# final.sh <cfg> <shape> <depth> <oracleRun>: T6 evidence; the converted source (REPO, default final-src) on the default
# stack, no node flags; then cmp with the D5 reference and compare.mts with the oracle output.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO="${REPO:-$HERE/../final-src}"
id="$1-$2-$3"
line=$(REPO="$REPO" OUT="$HERE/../final" bash "$HERE/ts.sh" "$1" "$2" "$3" 2>&1 | tr '\n' ' ')
f="$HERE/../final/$id.json"
if [ -f "$f" ]; then
  c=$(cmp -s "$f" "$HERE/../ref/$id.json" && echo cmp-identical || echo CMP-DIFFERS)
  o=$(cd "$REPO" && REPO="$REPO" node --max-old-space-size=16000 --import tsx "$HERE/compare.mts" "$HERE/../oracle/$4/$id.json" "$f" 2>&1 | head -2 | tr '\n' ' ')
else c=no-output; o=-; fi
echo "$line | $c | $o | sha1=$( [ -f "$f" ] && shasum "$f" | cut -d' ' -f1 )"
```

### `tab.py`

```python
import sys,json,re
for line in open(sys.argv[1]):
    if not line.startswith('#'): continue
    head, res = line.split('::')
    h=head.split()
    items=[json.loads(x) for x in re.findall(r'\{"id".*?"ms":\d+\}', res)]
    cells=[]
    for it in items:
        d=it['id'].rsplit('-',1)[1]
        s=json.dumps(it)
        st='ok' if it['status']=='ok' else ('SOE' if 'StackOverflow' in s else 'NPE' if 'NullPointer' in s else 'TIMEOUT' if 'imeout' in s else it['status'])
        cells.append(f"{d}:{st}({it['ms']/1000:.1f}s)")
    print(h[1],h[2],h[3],'load',h[5],h[7],' '.join(cells))
```
