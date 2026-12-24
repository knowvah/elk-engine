<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal: elk-pin-move-6949e704 (issue #248)

Append only. Kinds: `start`, `plan`, `gate`, `fix`, `ruling`, `note`, `finding`. Write each row's time as `date` prints it.

| Time | Task | Kind | Entry |
| ---- | ---- | ---- | ----- |
| Tue Dec 22 20:12:43 CST 2026 | — | start | Squash base `207774701f00a8aea00f14d9e6ce19e8ac0ddb22` (named by the driver). Branch `chore/issue-queue`, tree clean apart from the brief, committed first. |
| Tue Dec 22 20:12:43 CST 2026 | T1 | note | Preconditions: Darwin arm64; JDK 21.0.1 (Microsoft 21.0.1+12-LTS); Maven 3.9.11 from `.tools/`; `6949e704e37c…` is a commit in `../elk` (`HEAD` there is `b00ee8ad`), 24 commits past `8bca22f4`; models at `ac5af2ba…` (equal to the manifest); `oracle-build.json` names `8bca22f4…`, patches 0001-0004, JDK 21.0.1, built 2026-12-19T03:42:46Z; 383 GiB free, `~/.m2/repository` 808 MB. `B=${TMPDIR%/}/elk-upgrade-before/8bca22f4`. |
| Tue Dec 22 20:12:43 CST 2026 | T1 | note | Three upstream commits after the target, not taken (D1): `c59fa9f2` (#1282, prose), `49b45574` (#1289, `GraphStats.java`), `b00ee8ad` (#1288, `ElkUtil.java`). |
| Tue Dec 22 20:12:43 CST 2026 | T1 | note | knowvah/elk queue idle: its four worktrees under `~/git/knowvah/elk-fixes/` exist, but no Java or Maven process runs on the machine (stop 12). |
| Tue Dec 22 20:12:43 CST 2026 | T1 | note | The net diff is 23 plugin files (21 `.java`, 2 `.melk`) and 19 test files; no `MANIFEST.MF`, `pom.xml` or target path; `build/RELEASE.md` is out of scope. |
| Tue Dec 22 20:18:53 CST 2026 | T2 | note | 19 JUnit files ported (18 written or extended, `ScanlineOverlapRemovalTest` already carried with patch 0004: its four tests equal the Java, unchanged). `@Test` counts equal per class; parameters: CompoundNodeMinimumSize and NodeLabelOrder 16 rows each, Issue1230 4, LookBackValidify 2, MrTreeEdgeEndRouting 4. New shared helper `test/helpers/compound-node-configurations.ts` (NodeLabelOrderTest calls CompoundNodeMinimumSizeTest.configurations() in the Java). GraphStatsTest's two layout-only tests also assert the node count (the Java asserts only that nothing throws). |
| Tue Dec 22 20:18:53 CST 2026 | T2 | finding | Red on the unported `src/` (79 of 199): MrTreeEdgeEndRouting 20 of 32, CompoundNodeMinimumSize 8 of 48, NodeLabelOrder 18 of 64, PortAlignmentDefault 2 of 2, TouchingNodes 1 of 1, ElkMath 1 of 23, Compaction 2 of 18, ExternalPortUndefinedSide 2 of 2, Issue1230 2 of 8, Issue1249 3 of 3, Issue1250 2 of 2, Issue1251 2 of 4, PostCompactionExternalPort 3 of 3, GraphStats 3 of 12, GraphWrappingCutIndex 6 of 6, LookBackValidify 4 of 4. Green ones: `LGraphAdaptersLabelTest` is a characterisation test (a detached node must keep working under the new label reversal); `BoxLayoutProviderTest` passes because the port left the two asserts out (D7 restores them); `GraphStatsTest`'s two labeled layouts do not reach the `BreakingPointRemover` throw here (the 8-node path); the other green rows are the directions the change does not touch. |
| Tue Dec 22 20:18:53 CST 2026 | T2 | note | The commit of T2 is red by design (tests first, D3): typecheck names `isCutAllowedForWrapping`, `isCutAllowedForMultiEdge` and the class file of `CyclicConstraintsException`, which T7 and T8 add. |
| Tue Dec 22 21:12:41 CST 2026 | T1 | note | Queue of the old-oracle runs waited 11 minutes for the load (other programs held it at 25-107), then ran one at a time, each after the 1-minute load was at most 12. |
| Tue Dec 22 21:12:41 CST 2026 | T1 | finding | Every sweep script called its output stale, as D2 expected (the stamps hash `oracle-build.json` with its `builtAt`, #257), and reran on the oracle `8bca22f4` + 0001-0004: json 9 s, elkt 478 s, phase 8 min, order 38 s, placement 38 s, routing 42 s, pipeline 53 s, labels, loops, compound 13 s, label-sizing 3 s, dot-export (refused, then `--force`), corpus 124 s (18,930 cases, exit 0). Each rerun equals the older file: byte-equal for elkt (tree too), phase, order, placement, routing, pipeline, labels, loops, compound, dot-export (tree); json equal without `ms`; label-sizing equal without the `oracle` line the older file did not have; corpus: no changed verdict (17,122 ok, 1,435 throws, 372 nondeterministic, all `random`, 1 timeout). Evidence for #257: a new `builtAt` alone reran twelve sweeps with no change. |
| Tue Dec 22 21:12:41 CST 2026 | T1 | note | JUnit on the old oracle: 143 classes from `git grep` at `20777470`, 51,579 runs, 0 failures, 437 s; saved as `$B/java-tests.txt` with `$B/ported-classes.txt`. |
| Wed Dec 23 02:49:30 CST 2026 | T1 | note | The machine went to idle sleep from 02:10 to 02:49 on 2026-12-23 while the old-oracle `elkj` sweep ran its write and convert chunks (no wall-clock timeout there; every `parse-elkj` chunk was already queued and done). The lane went on by itself. From then on each long job runs under `caffeinate -i -w <pid>`, which ends with the job. |
| Wed Dec 23 04:56:00 CST 2026 | T1 | note | Correction: the assertion of the row above ended with the poll that started it, so the machine kept falling asleep out of 'dark wake' (power log: `Dark Wake Thermal Emergency`) until 04:46, about 2 h of sleep in all since 02:10. Lid open, on AC. At 04:46 `caffeinate -u -t 10` woke it fully and a detached `caffeinate -i -w <pid of the lane>` keeps it from idle sleep until the lane ends. Reason: the later `parse` chunks have a wall-clock timeout, which a sleep inside a chunk could trip. |
| Wed Dec 23 05:23:09 CST 2026 | T1 | finding | `elkj` rerun on the old oracle: 2,192 results, 0 nondeterministic, exit 0, wall 8 h 10 min (21:12 to 05:21, about 2 h of it asleep). `results.jsonl` byte-equal to the 2026-11-18 file; the tree differs only in `.stamp`, `wall.tsv` and `timings/`. So all thirteen sweeps give the same results for the oracle built on 2026-12-19 as for the older files (#257). |
| Wed Dec 23 05:23:09 CST 2026 | T1 | note | **`$B` complete**: 13 sweep files, the trees `elkj-tree` (1,893 files), `elkt-tree` (3,797), `dot-export` (1,722), `corpus-tree` (17,496), `java-tests.txt` and `ported-classes.txt` (143 classes); each copy checked with `cmp` or `diff -r`. T3 may remove the worktree. |
| Wed Dec 23 05:23:09 CST 2026 | T8 | note | Java line references past each hunk renumbered by a script from the hunk table of the net diff (comments and test titles only, no code): 47 files under `src/`, `test/` and `docs/`; the references that point into a changed hunk were read and set by hand, and the few that wait for the port are listed in their tasks. `tools/` follows in T5, before the recorders run. |
| Wed Dec 23 05:49:46 CST 2026 | T3 | ruling | Oracle patch `0004-Report-all-overlaps-of-a-node-inserted-into-the-over.patch` dropped: upstream `8932783e` (eclipse-elk/elk#1247) is in the new pin (AD-3 ruling in #248). `ELK_COMMIT` = `6949e704e37c770ea3c08a9769451562286bf88b`; the old sha then stood only in the `.melk` manifest under `tools/`. |
| Wed Dec 23 05:49:46 CST 2026 | T3 | note | The worktree held only build output and the cache roots (`census/`, `sweep/`, `vector-cache/`, `oracle-build.json`), no process used it. `git worktree remove --force` ran once, exit 0; `git worktree list` of `../elk` keeps its master and the four `elk-fixes` entries. |
| Wed Dec 23 05:49:46 CST 2026 | T3 | gate | `build.sh` exit 0 in 1,469 s (about 22 min of it with the machine asleep, a few minutes of work). `oracle-build.json`: `6949e704e37c…`, patches 0001-0003, JDK 21.0.1, builtAt 2026-12-23T11:48:03Z. A `caffeinate -i -s` tied to this session's process now holds the machine awake between jobs too. |
| Wed Dec 23 05:49:46 CST 2026 | T3 | finding | § 6: `.melk` copies, `metadata.json` and the regenerated option classes change in exactly the three expected options: `cmEnforcedGroupOrders` ADVANCED (#1260), the layered `portAlignment.default` JUSTIFIED → DISTRIBUTED (the core default; #1274), the `edgeEndTextureLength` description (#1279). `bundle-deps.json`: stamp only. `test/melk` + `PortAlignmentDefaultTest`: 337 of 338 pass; the red one compares the registry with `layered-framework.json` (visibility of option 183), which T5 re-records. |
| Wed Dec 23 06:13:11 CST 2026 | T5 | note | Recorders that restate Java (step 1): none copies a changed class; the hits in `tools/vectors` are `<Name>.java:N` citations, renumbered with the net diff's hunk table in ten files (`LayeredLoopsVectorsSites`, `LayeredCompoundVectors*`, `LayeredFrameworkVectorsModel`, `MrTreeVectors`, `MrTreeUnitVectors`, arm-search north-south, `coverage-gate/baseline.json`, `codeql/accepted.json`) before their recorders ran. § 7.2 grep at the new pin: only `TestConfiguration.java` under `test/` (stop 3 does not apply). |
| Wed Dec 23 06:13:11 CST 2026 | T5 | gate | All recorders of §§ 7.1-7.3 but `elkj`, and all of § 8, exit 0 (one at a time beside the `elkj` lane, each at load ≤ 12): seconds each, spore 63 s, force 41 s, elkj-refs 334 s. No self-check refused a planned row (step 4 not needed). § 7.2 `cmp` silent; the JDK, Guava and Gson refs of § 7.3 unchanged, `layered-label-metrics.json` stamp only; `test/corpus/generated` byte-stable; census stamp only. |
| Wed Dec 23 06:13:11 CST 2026 | T5 | finding | `graphviz-layouter-vectors.sh` took 600 s instead of 25 s, exit 0, stamp only. `jstack`: `main` had ended (`DestroyJavaVM`), one non-daemon `GraphvizTool$Watchdog` thread slept in `GraphvizTool.java:566` for the 600,000 ms the recorder sets as `PROCESS_DEF_TIMEOUT` (`WATCHDOG_MS`), and the JVM ended with it. Harness wait, no effect on the data; follow-up issue (cause:tooling). |
| Wed Dec 23 06:13:11 CST 2026 | T5 | finding | Tool-side: `elk-force-disco/stress--epsilon-0.5.json` now names the root option `stress.epsilon` instead of `epsilon`; nothing else in it changed. Mechanism: `JsonExporter.getShortOptionKey` takes the shortest suffix that `LayoutMetaDataService.getOptionDataBySuffix` finds unique, and since `39b9b689` (2026-12-16) the oracle's classpath holds `alg.graphviz.layouter`, whose `org.eclipse.elk.graphviz.epsilon` shares the suffix; the ref was last recorded before that. Proof: the same input on the new oracle gives `epsilon` with that one jar left out of a scratch `oracle-build.json` and `stress.epsilon` with it. Ruled out: the pin move (no `.melk` option added). The golden test registers the oracle's providers itself and now registers `GraphvizMetaDataProvider` too; no expected value edited by hand. |

### T5: content of the re-recorded files

82 files changed so far (the six `graph-json-text-*` refs of T4 follow); 51 are stamp-only after normalizing the pin and the `patches`
arrays. Java lines are at the new pin. Rows are counted by row id.

| Files | Rows changed | #248 row | Mechanism |
| ----- | ------------ | -------- | --------- |
| `metadata.json` (T3), `layered-framework.json` | 4 leaves; row `metadata/service` | #1260, #1274, #1279 | the three `.melk` options of T3 |
| `mrtree.json`, `mrtree-extra.json`, `mrtree-extra2.json`, `mrtree-units.json`; 13 `elk-trees/mrtree--*` goldens; `elk-examples/tree-layout.json` | 146, 124, 5, 64 rows; 13 + 1 goldens | #1279 | `EdgeRouter.routeEdgeBetweenAdjacentLevels` (`EdgeRouter.java:610-675`) ends edges between adjacent levels with a segment along the layout direction |
| `layered-loops.json`, group wrapping (`full/wrapping`, `BREAKING_POINT_*`, `chain-labels-*`) | 28 changed, 2 added (`chain12/SINGLE_EDGE-ARD-NO`, `-MSD-NO`: `full` 731 → 733) | #1245 | cuts next to label dummy layers are no longer legal (`GraphStats.isCutAllowedForWrapping`), so the cut indexes move; the recorder leaves out rows that throw in ELK, so the two added rows threw before and lay out now |
| `layered-loops.json`, group components (`full/components-compaction`, `ComponentsCompactor`, `ticket-213_componentsCompaction`) | 40 changed | #1253, #1255 | the hull spacing is checked and each axis is undone when it is not kept or not finite (`OneDimensionalComponentsCompaction.compactAxis`); `NaN` in `ticket-213` becomes finite |
| `layered-compound.json`: `ticket-160`, `ports-fixed-order`, `hierarchicalPortFIXED_POS`, `inside-self-loop*` | 13 | #1231, #1277 | `FIXED_SIDE` no longer overwrites a stricter constraint (`CompoundGraphPreprocessor.java:137`); inside self loops keep the node's constraints and port positions |
| `layered-compound.json`: other `UP` and `DOWN` rows, `minimum-size-down`, `defaultMinimum`; `layered-labels.json`, `layered-pipeline.json` (9), four `elk-layered/*--direction-up` goldens | 30; 1; 9; 4 | #1280 | the mirrored label placement is written back (`GraphTransformer`), the label order is reversed for UP, the minimum size is swapped for vertical directions and copied before it is changed |
| `alg-common.json` (`overlaps` 25, 27), `node-micro-layout.json` | 2; 6 | #1254 | rectangles with one right border are all kept (`PriorityQueue` in `RectangleStripOverlapRemover`) |
| `spore-layout.json` | 30 changed, 1 added (`minst/overlap/randO20/default/i5`: `minst` 95 → 96) | #1269 | touching rectangles have the distance `max(vert, horz)` instead of `-0.0` (`ElkMath.shortestDistance`), so the minimum spanning tree weights change; one more iteration in `randO20` |
| `elk-force-disco/stress--epsilon-0.5.json` | 1 key | none: tool-side | the registry of the oracle, see the row above |

`topdownpacking.json` and the packing goldens are stamp-only: no row sets a minimum size in a topdown layout (#1252). `layered-sites.json` too.
T6-T10 confirm the assignment: each group must go green with the port of its own PR.

## Batch 4: the port

### T6: core and alg.common (#1252, #1265, #1269, #1254, #1247)

Ported as the task table says. Notes:

- `RecursiveGraphLayoutEngineTopdown.ts`: the approximator branch is now `applySizeApproximator` (30-line limit); its Java lines past the hunk moved
  by 4. `hasProperty(NODE_SIZE_MINIMUM)` guards the engine's read and the one at the start of `LAYOUT_NEXT_LEVEL`; the other two read the default.
- `RectangleStripOverlapRemover.computeOverlaps` iterates the `PriorityQueue` shim in heap-array order. Every `alg-common` overlap row, ties included,
  equals the oracle, so no new vector is needed (D6).
- D7: both `BoxLayoutProvider.Group` asserts are `devAssert`s with `>=`; the whole `src/core` suite runs with assertions on and stays green.
- R1 counts, all from `spore-layout.json` (one more `minst` row, `overlap/...`, order-sensitive, #1269 changes which iterations run):

  | Test | Old | New |
  | ---- | --- | --- |
  | `SporeLayoutVectors.test.ts`, `MinSTPhase.test.ts`: `minst` rows (and titles) | 95 (35 overlap) | 96 (36 overlap) |
  | the same two files: order-sensitive rows (and title) | 76 | 77 |

- D4.2, new entries (left red, not in #248's first list):

  | Test | Old | New (oracle at 6949e704) | PR |
  | ---- | --- | ------------------------ | -- |
  | `src/alg/common/overlaps/RectangleStripOverlapRemover.test.ts`, "drops a rectangle with an equal right border from the scanline set" | overlap counts `[2, 1, 1]` | `[2, 2, 2]`: the queue keeps both rectangles (the `tie-equal-right-*` rows show the same) | #1254 |
  | `src/alg/spore/OverlapRemovalLayoutProvider.sites.test.ts`, "lays the same graph out when both start at size 1" | node 1 at (16, 116), graph height 140 | node 1 at (23.99935841245296, 116.00000000002215), height 140.00000000002217 (`run.sh`) | #1269 |

Checks: `src/core`, `src/alg/{common,spore,topdownpacking,disco}` and `Issue1250Test` green but for the two entries above; format and complexity clean;
typecheck red only for the T7 and T8 symbols the T2 tests name.

### T7: graph wrapping (#1245, #1267)

Ported as the task table says. Splits for the limits: the ARD search is `#nearestLegalCut`, the left-or-right choice of the `improveCuts` scan is
`closerCut`. The `(long)` distances of `LOOK_BACK` are plain subtractions (D6); the lower-bound assert is gone, with its comment (D7).

- Every wrapping row of `layered-loops.json` equals the oracle, the two added ones and the seven #235 candidates in it included.
- A null cut: the statement moves for `MULTI_EDGE` without improved cuts, from `applyCuts` (`:134`, `:237`) to the unboxing loop of
  `removeLabelAdjacentCuts` (`:252`). The message is the same, so only the two titles of `LayeredNullUnboxingDirect.test.ts` change.
- `WrappingAnchored.test.ts`: the `GraphStats` stub gets `isCutAllowedForWrapping: () => true` (a chain without labels); expected values unchanged.
- `GraphWrappingCutIndexTest.test.ts` (new in T2): a non-null mark for the type check only.
- R1 counts: `WrappingRows.test.ts` 156 → 158 (`chain12/SINGLE_EDGE-ARD-NO`, `-MSD-NO`), `LayeredLoopsVectors.test.ts` group `full` 731 → 733.
- D4.2, confirmed and new (left red):

  | Test | Old | New | PR |
  | ---- | --- | --- | -- |
  | `ARDCutIndexHeuristic.test.ts`, "with a tiny aspect ratio cuts between every pair of layers like the twin" and "matches the twin" | the twin of the old loop, `rows - 1` cuts | a twin of the new loop; at most `rows - 1` cuts (e.g. seed 2: `[1, 2, 3, 4]` → `[1, 3]`) | #1245 |
  | `MSDCutIndexHeuristic.test.ts`, the three seeded `twin` tests | the twin without the legal-cut condition | the condition added (e.g. seed 4: `[1, 2]` → `[1]`) | #1245 |
  | `WrappingAnchored.test.ts`, "MSD heuristic cuts a labelled chain where the row shows breaking points" | the row shows `[5, 12]` | the re-recorded row shows `[6, 12]`: `improveCuts` skips index 5, next to a label layer. Not in #248's first list | #1245 |

### T8: components compaction and post-compaction (#1253, #1255, #1271)

Ported as the task table says. Splits for the limits: the four axis methods are functions in `OneDimensionalComponentsCompactionAxis.ts`; the
temporary nodes of `ComponentsCompactor` are in `ComponentsCompactorDummyNodes.ts` (`createDummyNode` stays a method that delegates, the tests
instrument it); the sink loop body of `LongestPathCompaction` starts with `positionGroup`.

- Every components row of `layered-loops.json` equals the oracle; `CompactionTest`, `Issue1249Test`, `Issue1251Test` and
  `PostCompactionExternalPortTest` pass, the first one covers the cycle: placement and size stay, no temporary node or edge is left.
- D7: both `ThresholdStrategy.java` asserts (`:395`, `:403`) are `devAssert`s now. The layered suites run with assertions on and stay clean; the
  corpus run with `--assertions on` follows in T11.
- `CompactionAnchored.test.ts` instruments `compactBothAxes` instead of `compactRun`, and reads the horizontal sum only inside `prepareVertical`
  (a restored axis calls `calculateGroupOffsets` too). No expected value changed.
- `force-disco-goldens.test.ts` (T5): `GraphvizMetaDataProvider` gets a runner argument; a type error only.
- D4.2, confirmed and new (left red; every new value is from `run.sh` or a re-recorded row):

  | Test | Old | New | PR |
  | ---- | --- | --- | -- |
  | `ComponentsCompactorAnchored.test.ts` (#148), "gives the NaN of the oracle for a SOUTH and a WEST component without spacing", both paddings | `NaN` in 18 of 24 values | all finite: root 98.5 x 136.50004 and 98.5 x 160, `x` at (32.5, 72), `y` at (12, 12) | #1253 |
  | the same block, "draws the SOUTH edge through the other component with a spacing of 0.5" | root height 96.00004, the edge at y 71 crosses `y` | root height 137.00004, the edge at y 112.5 lies below `y` | #1253 |
  | the same block, "gives the NaN of the oracle for NORTH components with direction DOWN, only without spacing" | root height `NaN` | root height 136.00003814697266, all values finite | #1253 |
  | `CompactionAnchored.test.ts`, "stops at the first run past the second without improvement" (4 rows). New | asserts the `run` argument of `compact(int)`: 0, 1, 2, ..., then 0 | the argument is gone (`compactBothAxes(hulls)`): the two `run` assertions go, the others stay | #1253 |
  | `CompactionAnchored.test.ts`, "adds the horizontal and the vertical movement of a run (flat01/on)". New | some run moves horizontally | no run does: `hasRequiredSpacing` rejects the horizontal axis each time. The re-recorded row agrees; the sum still holds | #1253 |

  knowvah/elk#58, which these `NaN` tests cite, is fixed by #1253.

### T9: compound graphs, label order, node resizing (#1231, #1277, #1280)

Ported as the task table says. The shared locals of `processInsideSelfLoops` are `InsideSelfLoopArgs` (5-parameter limit).

- Every row of `layered-compound.json`, `layered-sites.json`, `layered-labels.json` and `layered-pipeline.json` equals the oracle;
  `Issue1230Test`, `ExternalPortUndefinedSideTest`, `CompoundNodeMinimumSizeTest`, `NodeLabelOrderTest` (the shared placement set too) and
  `LGraphAdaptersLabelTest` pass.
- knowvah/elk#32's repro: the new oracle lays it out, the same with `-ea` and `-da`, and the port does too, with assertions on and off.
- Java line references of `CompoundGraphPreprocessor.java` in the port files renumbered by the diff's line map (they were still the old ones);
  `layered-compound-site-arms.json` line numbers moved (the text of each line was matched), `compound-site-arms.mjs` prints "every named arm is taken".
- Inventories (R1): `exception-hierarchy.fitness.test.ts` lists `LongestPathCompactionCyclicConstraintsException` (43 → 44 classes, T8);
  `docs/conformance.md`, `Math.pow` of `BreakingPointInserter.ts`: line 337 → 360 (T7).
- **D7, corrects the T8 entry.** The two `ThresholdStrategy.java` asserts are comments again. With them on, five tests of
  `AlternatingLayerUnzipperSites.test.ts` fail (T8 did not run that directory). Mechanism: `AlternatingLayerUnzipper.shiftNode` splits an edge
  inside a layer (knowvah/elk#55, open), BK then gets overlapping blocks and `checkSpaceAbove`/`checkSpaceBelow` return a negative space (-20 to
  -61, traced). The oracle does the same: `run.sh` with `-ea` throws `AssertionError` at `:403` for the WEST-port graph and at `:395` for the
  wrapped chain. Ruled out: the NaN of knowvah/elk#29 (fixed by #1253; no NaN in the trace). The comments now name knowvah/elk#55.
- Corrects the T7 table: of `ARDCutIndexHeuristic.test.ts` only the "with a tiny aspect ratio" seeds are red, of `MSDCutIndexHeuristic.test.ts`
  only the "initial guess is the maximum number of cuts" seeds.
- D4.2, confirmed and new (left red):

  | Test | Old | New (oracle at 6949e704) | PR |
  | ---- | --- | ------------------------ | -- |
  | `test/corpus/ts-layout-shards.test.ts`, "runs the live pipeline in the worker under the flag", `portRow` | `ts-only-throw`, `AssertionError` / `IllegalArgumentException` | the graph is laid out in both modes | #1277 |
  | `HierarchicalNodeResizingProcessor.test.ts`, "defaults an unset minimum to the ElkUtil default only under DEFAULT_MINIMUM_SIZE". New | the graph's `NODE_SIZE_MINIMUM` is overwritten with (20, 20) | the option keeps (0, 0): the Java works on a copy | #1280 |

### T10: mrtree final edge segments (#1279)

`routeEdgeBetweenAdjacentLevels` and `approachCrossesNode` are in the new `EdgeRouterAdjacentLevels.ts`; the end-point code of
`EdgeRouterEndPoints.ts` is unchanged and runs only where the new method returns `false`. Splits for the limits: `targetEndOf` (the `switch`),
`addApproach`, `targetInsetOf`, `routeEndPoint`. No new non-strict `Math.*` call.

- `MrTreeEdgeEndRoutingTest`, every row of `mrtree.json`, `mrtree-extra.json`, `mrtree-extra2.json`, `mrtree-units.json` and the tree goldens
  equal the oracle, bend-point counts included. No D4.2 entry.

### Batch 4 close

- The whole suite in three shards: 53,442 passed, 97 skipped, 41 failed. 40 are the D4.2 entries of T6-T9, one is
  `vector-ref-stamps.test.ts`, which waits for the `elkj` recorder (T4).
- The patch `needs-ruling-assertions.patch` holds the edits of all twelve D4.2 entries. On the patched tree the nine files pass (289 tests)
  and `npm run codeql` is ok. The edits are reverted here; the list with old and new values is a comment on #248.
- CodeQL found two imports in `ComponentsCompactor.ts` that T8 left unused; removed.

### T11: sweeps and suites

All sweeps ran on the new oracle beside the `elkj` recorder, exit 0: json 8 s, elkt 421 s, phase 480 s, order 37 s, placement 37 s,
routing 40 s, pipeline 53 s, labels 9 s, loops 60 s, compound 14 s, label-sizing 3 s, dot-export 42 s, corpus 120 s.

- **Same as `$B`:** json (without `ms`), elkt (results and tree), phase, order, placement, routing, pipeline, label-sizing, dot-export (every
  file but the stamp and the pin in `summary.json`).
- **Different, each by a row of #248:**

  | Sweep | Cases | #248 row | Mechanism |
  | ----- | ----- | -------- | --------- |
  | labels | 3 of 1,105, all `UP` | #1280 | label order and written-back placement for `UP` |
  | compound | 6 of 1,169: `701_portLabels` and `316_wrongGraphSizeWithIncludeChildren`, `UP` and `DOWN` | #1280 | mirrored label placement; minimum size swapped for vertical directions |
  | loops | 5: `213_componentsCompaction` in every direction | #1253 | the `NaN` of knowvah/elk#45 is gone |
  | loops | 44 stay `ok`, 20 throw no more: post-compaction, two strategies, 32 models | #1271 | the infinite spacing of knowvah/elk#29 is dropped; the 44 had `NaN` (`plans/oracle-nan-exceptions/measurement.md`), the 20 threw at `ScanlineConstraintCalculator.java:177` |
  | loops | 56 stay `ok`, `SINGLE_EDGE`; 1 `ok` and 2 throws no more, `MULTI_EDGE` with labels (`BreakingPointRemover.java:116`) | #1245 | ARD and MSD move a cut to the nearest legal index; no cut next to a label layer |
  | loops | 8 throw now, `SINGLE_EDGE`, `LongEdgeJoiner.java:125` | #1245 | the moved cut falls inside a long edge: the known defect knowvah/elk#48, fixed after this pin by eclipse-elk/elk#1289 (#262) |

  These loops counts are the ones #147 measured in December with the three fixes laid over the old oracle (23 → 31 throws at
  `LongEdgeJoiner`, 28 → 8 at `ScanlineConstraintCalculator`, 2 → 0 at `BreakingPointRemover`, 49 → 0 `NaN` rows).
- **Corpus verdicts:** one of 18,930 changed, `native/layered/hierarchy-include/tickets/layered/297_sameSideInsideSelfLoop`, `ok` → `throws`
  (`IllegalStateException`, "Expected 2 hierarchical ports, but found only 0."). Row #1231. Diagnosis below. 17,121 `ok`, 1,436 `throws`, 372
  nondeterministic (all `random`), 1 timeout.
- **Corpus outputs of cases that stay `ok`:** mrtree 735 + 8 generated (#1279); layered `UP` 594, of which 582 + 6 differ only in the
  `nodeLabels.placement` that is written back and 3 in a label's y as well (#1280); `213`, `316` and `701` (#1253, #1280); `298` and `548` under
  hierarchy-include (inside self loops, #1231); sporeOverlap 78 + 8 generated (#1269); the 372 `random` cases, which draw unseeded. Nothing else.
- **Port:** the TS sweep has one finding, the accepted case of #68, so it agrees on the new throw too. All sweep consumer tests pass with 0
  mismatches; loops (3,073) and labels (950) were replayed again without their stride of 2. `PIPELINE_SUITES_FULL=1` over `src/alg/layered`:
  28,546 pass, 37 fail, all D4.2 entries.
- **`--assertions on` (D7):** one more finding, `port_labels/variants` under hierarchy-include, the same case as in #137's run: `AssertionError`
  where the oracle without `-ea` throws `IllegalArgumentException`. So the restored asserts add nothing. The case shows that #1277 fixed
  knowvah/elk#32 only for a port with an edge; `docs/translation-rules.md` § 6.8 corrected.
- **#209:** already fixed on this branch: the report says "Oracle patches". Regenerated, it lists 0001-0003.

**Diagnosis of the new throw** (R2, an ELK defect that the port copies):

- Mechanism: since #1231 `processInsideSelfLoops` gives the external port dummies of an inside self loop the constraints and sides of the node's
  ports; before, they were `FREE`. Two WEST ports then give a nested graph with one layer that holds only WEST dummies. The backward sweep takes
  that layer as the EAST end and asks for the node's EAST ports: none.
- Origin: `CompoundGraphPreprocessor.java:641` and `:659` (the dummies); the throw is `LayerSweepCrossingMinimizer.java:539`
  (`sortPortDummiesByPortPositions`).
- Chain, traced in a scratch copy of the port: `sweepInHierarchicalNode`, backward, start layer 0 of 1, both dummies WEST, 0 ports on EAST.
- Same change, other inputs: two NORTH ports, or NORTH and SOUTH, leave the nested graph with an empty layer (traced) and throw at
  `LayerSweepTypeDecider.java:226`; ports without a side throw in the size calculator.
- Ruled out: #1277 (the ports have sides), a port defect (the oracle throws the same), the model (the port at `20777470` lays out every one of
  these graphs).
- Filed under R2: knowvah/elk#73 (inside self loops, three repros) and knowvah/elk#74 (`port_labels/variants`: a side-fixed port with
  neither a side nor an edge; older than this move). The oracle throws on all five repro graphs, the port the same.

**JUnit:** 158 classes, 51,770 runs, 0 failures, 520 s. Against `$B/java-tests.txt`: the 15 new classes of T2 with `failures=0`, and three classes
upstream extended: `CompactionTest` 16 → 18 (#1253), `GraphStatsTest` 7 → 12 (#1245), `ElkMathTest` 21 → 23 (#1269). No other line differs.

**#235, M1 to M12.** The graphs in `plans/oracle-nan-exceptions/mechanisms/` on the new oracle (`run.sh`) and on the port. Before = `8bca22f4`
(#147). The port throws at the same place or gives the same numbers (largest difference 0, the same `NaN` positions).

| Mechanism | Fork issue | Before | At `6949e704`, oracle and port | Loops sweep, before → after |
| --------- | ---------- | ------ | ------------------------------ | --------------------------- |
| M1 | knowvah/elk#29 | `NaN`; "Invalid hitboxes" | **finite** (#1271) | 20 throws, 44 `NaN` rows → 0, 0 |
| M2 | knowvah/elk#45 | `NaN` | **finite** (#1253) | 5 `NaN` rows → 0 |
| M3 | knowvah/elk#46 | "Invalid hitboxes"; `NaN` | the same (14 values) | 8 → 8 |
| M4 | knowvah/elk#47 | three null exceptions; `-Infinity` | the same (8 values) | 0 → 0 |
| M5 | eclipse-elk/elk#1079 | `BreakingPointRemover.java:116` | **both graphs lay out** (#1245) | 2 → 0 |
| M6 | knowvah/elk#48 | `LongEdgeJoiner.java:125` | the same | 23 → 31 (#1245 moves cuts there); fixed after the pin by #1289 |
| M7 | knowvah/elk#49 | `LayerSweepTypeDecider.java:226` | the same, both graphs | 9 → 9 |
| M8 | knowvah/elk#50 | `MapPropertyHolder.java:67` | the same, both graphs | 13 → 13 |
| M9 | knowvah/elk#52 | `FinalSplineBendpointsCalculator.java:617` | the same | 1 → 1 |
| M10 | knowvah/elk#53 | "Invalid hitboxes" | the same, both graphs | 0 → 0 |
| M11 | knowvah/elk#54 | `BreakingPointRemover.java:116` | the same | 0 → 0 |
| M12 | knowvah/elk#51 | `NaN` | the same (79 values) | 0 → 0 |

The `elkj` sweep runs last and alone, after the `elkj` recorder (T4).

### T12: close-out, before the `elkj` results

- **Coverage per file.** On the tree with the D4.2 patch and without `vector-ref-stamps.test.ts` (waits for T4), every test passed, but the per-file
  check was red for three files of T8: `ComponentsCompactor.ts` (`createDummyNode` moved out and took covered lines with it; the rethrow of the new
  `catch` had no test), `ComponentsCompactorDummyNodes.ts` (the arm for a side without a case) and the layered `TreeSet` stand-in (no equal element is
  inserted since #1253's comparator with ids). Tests added, none changed: `ComponentsCompactorArms.test.ts` (7) and
  `ScanlineConstraintCalculatorTreeSet.test.ts` (4); expected values from the Java and the Javadoc. Two baseline entries leave, their files are above 90%
  (145 → 143, R1).
- **Gates on the patched tree:** typecheck, complexity, codeql, coverage (54,437 tests; per-file check ok) exit 0; docs:build (typedoc 200 and 5
  warnings, as in its README), docs:linkcheck and pack:smoke exit 0. The patch is reverted after each run.
- **§ 12:** `math-call-sites.json`: all 36 Java lines read again at the new pin by script, each holds its `Math.*` call. Both arm tables print
  "every named arm is taken".
- **Docs:** U3 of the compound pages named the wrong call: #1231 passes the size at `:184-187`, the throw comes from `createExternalPortDummy`
  (`:915-920`, `:933-938`). Corrected.
- **Filed:** #262 (the three upstream commits after the pin), #263 (the Graphviz recorder's 600 s), knowvah/elk#73, knowvah/elk#74. Comments on #235, #209 and #257.
- **D4.2 answered.** Comment https://github.com/knowvah/elk-engine/issues/248#issuecomment-7997239854 (2026-12-23 14:57Z): "Ruling (maintainer,
  2026-12-23): apply 1-12", for the 12 rows of the 12:45Z comment only; posted by the queue supervisor session "on the maintainer's
  instruction", not by a queue mission. `needs-ruling-assertions.patch` applied as it is (unchanged since the commit that added it). Stop 5 no longer applies.
- **T4.** `elkj-vectors.sh` exit 0, 4 h 51 min (05:49 to 10:40, from 09:00 on under a load of 100 and more from other programs). The six
  `graph-json-text-*` refs change in one line each, the stamp. `vector-ref-stamps.test.ts` passes. Batch 3 is done.

### T11: the `elkj` sweep, and batch 5 close

- `elkj-sweep.sh --jobs 6`, alone, exit 0, 9 h 50 min (10:41 to 20:31; load 100 to 300 from other programs for most of it). 2,192 results, 0
  nondeterministic, no timeout.
- Against `$B`: `results.jsonl` and every output file are byte-equal. Only the stamp, the pin in `summary.json`, `wall.tsv` and `timings/` differ.
- `test/corpus/elkj-sweep.test.ts` (8 tests) passes: parse 378/378, validate 378/378, tier 2 666/666, writer 385/385, reparse 349/349, 0 diffs.
- No JVM or layout worker is left running. Batch 5 is done.

### T12: final gates

- **Row 10 of the ruled patch also changes a matcher:** `toBe(140)` became `toBeCloseTo(140.00000000002217, 6)`, the form of the width check above
  it. The table on #248 gives the values and links the patch, but does not name the matcher. Applied as ruled ("as it is"); named on #248 in the
  final comment so that the maintainer can object.
- **Coverage, first official run on the final tree: exit 1,** 54,460 passed, 2 failed, both on time and not on a value, under a load of 160 to
  170 from other programs and with `docs:build` beside it: `ts-layout-shards.test.ts` (10.87 s against `WALL_LIMIT_MS` 10 s) and
  `ElkGraphImporter.test.ts` `chain2000` (60 s test timeout). Alone, both files pass (220 tests, 36 s). No limit changed; run again.
- **Coverage, second run, nothing of this mission beside it: exit 0,** 54,462 passed, 95 skipped, 0 failed; 98.93 / 97.17 / 98.71 / 98.98
  (statements, branches, functions, lines), every file at its bar (`coverage-logs/coverage-20261223-205447-2943.log`; load 160 to 240).
- **Gates 1, 2, 3, 5, 6:** format:check, typecheck, complexity, docs:build (typedoc 200 and 5 warnings, as before), docs:linkcheck and codeql exit
  0. `accepted.json` has one changed line, the Java line of an entry that was there.
- **Gate 7:** no uncommitted ref. Against `20777470`, 86 files under `test/golden/refs/` changed. By script, with the pin and the `0004` entry
  normalized: 54 are stamp-only, 32 have changed content, and all 32 are in the T5 table.
- **§ 12:** no JVM or layout worker left. The hits of `8bca22f4` outside `plans/` and `.agent-notes/` are history, provenance or test fixtures.
- **Squash base** `207774701f00a8aea00f14d9e6ce19e8ac0ddb22`, tag `elk-pin-move-6949e704/pre-squash`. Batch 6 is done.

### Review of the landed commit (2026-12-23)

`/code-review` over `20777470..1cd65f0d`: 0 critical, 2 warnings, 25 suggestions, 3 notes. Two reviewers compared the net diff with the port (21 Java
files, 2 `.melk`, 19 JUnit files) and found no departure. No expected value, ref or tolerance changed.

- **Stale Java citations (a class).** T8's script had renumbered only part of the `:N` citations: 53 were left at the old pin, often beside a
  renumbered one on the same line. Found with a script that maps each citation of a changed Java file through the hunks of the net diff;
  corrected in `docs/`, in comments under `src/` and in two test titles (D4.1). Two more are in comments of `tools/vectors/LayeredCompoundVectors.java`
  (`java:207-220` → `:213-226`, `java:205` → `:211`). Those two are left as they are: a changed recorder has
  to be rerun, and the load was 60 to 280 from other programs, above the limit of 12. They are listed on #264.
- **Tests added, none changed in value.** The expected values are from the oracle (`6949e704`, 0001-0003), read with a scratch Java program:

  | Test | What it proves |
  | ---- | -------------- |
  | `TopdownSizeApproximator.test.ts` (2), `RecursiveGraphLayoutEngineTopdown.test.ts` (1) | every `NODE_SIZE_MINIMUM` clamp of #1252, which no row or test reached |
  | `OneDimensionalComponentsCompactionAxis.test.ts` (8, new file) | the restore of `compactAxis` after each of its three passes, the mirrored one included (#1253) |
  | `BreakingPointInserterLabelCuts.test.ts` (6, new file) | `removeLabelAdjacentCuts` with manual cuts, no improvement and no validation (#1245) |
  | `HierarchicalNodeResizingProcessor.test.ts` (5) | the size a small graph gets from its minimum and from the default, swapped for `DOWN` (#1280) |

  Sixteen one-token mutants of these lines (each clamp, the undo, the finite check, the filter, the default, the swap) all fail a test.
- **`ts-layout-shards.test.ts`, live run under `--assertions`.** Since the ruled change both of its rows expected `ok` with the flag on and off, so the test no
  longer showed that the flag reaches the pipeline. A third row, the graph of knowvah/elk#74, throws `AssertionError` with the flag and
  `IllegalArgumentException` without. The ruled rows are as they were.
- **Docs.** The inside self loop throw of knowvah/elk#73 is no longer listed as part of U3; the 23 translations of `guide/overview.md` carry the hash of the
  English page they match; `docs/translation-rules.md` counts 23 files like the count beside it.
- **Refuted or not this commit's.** `package-lock.json` (`npm audit`): not touched here, and tracked in #250. The commit type stays
  `chore(oracle)`, which the brief sets; the body now names the new `LongEdgeJoiner` throws. Older gaps of the runbook: #264.
- **Coverage ratchet.** The new tests raise two entries of `tools/coverage-gate/baseline.json`, with the values of a clean clone:
  `layered/compaction/oned/OneDimensionalCompactor.ts` lines 89.33 → 92, statements 88.15 → 90.78, functions 85.71 → 90.47 (its note no longer names
  `setCompactionAlgorithm`, which a test now calls); `EdgeAwareScanlineConstraintCalculation.ts` lines 97.93 → 97.97, statements 98.07 → 98.09. Both
  stay in the list, because their branches are below 90%.
- **Gates after the fixes.** `format:check`, `typecheck`, `complexity`, `docs:build`, `docs:linkcheck` and `codeql` exit 0. Coverage: 54,484 passed, 95 skipped,
  98.95 / 97.18 / 98.72 / 99 (statements, branches, functions, lines), gate ok. Gate 7: the fixes change no ref and no recorder.
