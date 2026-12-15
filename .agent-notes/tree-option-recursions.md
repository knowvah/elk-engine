<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: tree-option-recursions (issue #166, 2026-12-14/15)

## Observation: a cold oracle JVM reports no depth above 2,000 for vertiflex BEND and the mrtree weighting paths

- **Context**: the D1 ladders, one JVM ascending 2,000, 4,000, ..., 10,000 per configuration.
- **Finding**: vertiflex `layoutStrategy=BEND` (path and caterpillar) and mrtree `weighting` FAN, DESCENDANTS and
  CONSTRAINT on the path threw `StackOverflowError` at 4,000 and every depth above, in both ladders. A JVM that ascends
  from 500 in steps of 500 completed every rung to 10,000 in all ten ladders. mrtree DESCENDANTS on the caterpillar
  likewise stopped at 4,000 from 2,000 and completed 10,000 from 500. Radial completes 10,000 from a 2,000 start, except
  `POLAR_COORDINATE` on a path (9,000 in four ladders) and WEDGE_COMPACTION on a path (10,000 in one ladder of four).
- **Impact**: a 2,000 start is too cold for these walks. Start depth ladders at 500 in steps of 500; the earlier notes
  (`tree-recursion-depth.md`, `component-dfs-depth.md`, `spore-recursion-depth.md`) found the same for other walks.
- **Confidence**: High

## Observation: the unconverted port's mrtree time per configuration

- **Context**: the D1 time cap and the D5 references (`--stack-size=7000 --max-old-space-size=48000`, JIT, load 8 to 40
  from other sessions).
- **Finding**: mrtree weighting configurations at 10,000: about 42 minutes on a path and about 60 minutes on a
  caterpillar (2,000 → 4,000 grows by a factor of 6 to 8). The lean tree (about 3D nodes) grows faster: 51 s at 2,000,
  471 s at 4,000, 26 minutes at 6,000, an estimated 72 minutes at 8,000. The converted port took 39 minutes on the
  paths. Radial: 2.5 to 8 minutes at 10,000, except `POLAR_COORDINATE` on a positioned caterpillar (24 minutes on the
  base, 35 converted, side by side with other runs). Vertiflex: 2 to 5 seconds. The oracle: mrtree 4 to 9 minutes at
  10,000, radial under a minute, vertiflex under a second.
- **Impact**: budget a whole mrtree option sweep at 10,000 in hours, run several side by side, and set a time cap before
  the higher rungs. Issue #168 holds the speed question.
- **Confidence**: High for the measured times (load varied); Medium for the extrapolations

## Observation: a polar-sorted caterpillar throws before any recursion

- **Context**: the R-POLAR configuration of D1.
- **Finding**: `sorter=POLAR_COORDINATE` on a graph where a node has two successors throws `NullPointerException` in the
  oracle (`TypeError` in the port) at the first sort, unless every node has the `org.eclipse.elk.position` option. A
  node's x/y is not enough. A path never calls the comparator. The probe used a caterpillar with
  `org.eclipse.elk.position` set (`gen.mts` `caterpillarpos`) to reach `setIDForNodes`. Filed as knowvah/elk#60 (R2).
- **Impact**: a probe of a radial position-based option needs positions on every node, or it measures a throw.
- **Confidence**: High

## Observation: the radial compactors can contract a node through the root's center for ever

- **Context**: T3's twin test of `AnnulusWedgeCompaction.contractWedge` ran out of heap on one seeded tree.
- **Finding**: two ELK mechanisms, both outside the recursion. (A) A node landing exactly on the root's center makes
  `contractLayer` divide by a zero length, so its position becomes `NaN` and no overlap test is ever true again; a
  2-node path with WEDGE_COMPACTION, radius 30, step 10 and `spacing.nodeNode` 0 hangs the oracle. (B) A node whose
  center distance is below the step oscillates across the center (eclipse-elk/elk#254's graph). Filed as knowvah/elk#59
  (R2). A synchronous endless loop in a vitest twin test shows up as a heap abort; T3 gave port and twin the same call
  cap and compared effects up to it.
- **Impact**: a twin test that drives a compactor on random positions needs a call cap. The sweep has no row that hangs.
- **Confidence**: High (oracle timeouts and port traces)

## Observation: the mrtree FAN orderer sorts leaves first, despite the Java comment

- **Context**: T4's 15,000-deep caterpillar case for `orderLevelFanDescendants`.
- **Finding**: `PropertyHolderComparator.with` sorts ascending, so FAN-0 leaves come first, although `NodeOrderer.java`
  says "so the leaves are at the end". `findFirstLeave` then usually returns the full size, and leaves among the inner
  nodes get empty-level activations. This is Java behaviour and was kept; on a caterpillar the spine gets POSITION 1 and
  the leaf 0, except at the last level.
- **Impact**: derive expected positions from the code, not from the comment.
- **Confidence**: High (from the Java; the deep-case assertions confirm it)

## Observation: Agent tool calls ran in the background, and the agents then idled

- **Context**: four track subagents spawned in one message, expected to run in the foreground.
- **Finding**: the calls returned at once (background). Each agent soon reported "waiting on its own background work"
  and then did nothing for an hour, with no file change and no test process. A `SendMessage` asking each to finish in
  the foreground resumed them, and they reported within 10 to 30 minutes.
- **Impact**: pass `run_in_background: false` explicitly. Watch for tracks idle on background work by file times and the
  process list, not by waiting.
- **Confidence**: High

## Observation: two shell traps in the probe harness

- **Context**: launching ladders through `xargs -L 1`, and rewriting a script during a run.
- **Finding**: macOS `seq -s ' '` leaves a trailing blank, and `xargs -L 1` joins a line that ends in a blank to the
  next, so three ladders became one job with an invalid argument. Rewriting a bash script while a detached run is still
  executing it breaks the run (bash reads scripts as it goes).
- **Impact**: build job lines with `tr '\n' ' ' | sed 's/ $//'`, and write a new script file instead of editing a
  running one.
- **Confidence**: High

## Observation: a worker thread does not inherit tsx through `execArgv`

- **Context**: running a test-local twin on a raised stack (`test/helpers/raised-stack.ts`, code review of the mission).
- **Finding**: a `worker_threads` Worker created with `execArgv: ['--import', 'tsx']` under vitest (Node 26.3.1, tsx
  4.23.15) still fails to resolve `./X.js` to `./X.ts` (`ERR_MODULE_NOT_FOUND`). Registering inside the worker works:
  `(await import(<resolved tsx/esm/api>)).register()`, then a `module.registerHooks` resolve hook that maps `vitest` to
  a data-URL stub, so the worker can import a test file and call its exports without running its tests. The async
  `module.register` works too but prints DEP0205 (deprecated in Node 26) once per worker in the coverage log.
  `resourceLimits.stackSizeMb: 256` completes a 200,000-frame plain recursion that overflows the default stack.
- **Impact**: a verbatim recursive twin can be compared with the port at a depth the default stack cannot reach, on
  every run, without moving the twin out of the test file.
- **Confidence**: High
