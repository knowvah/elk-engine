<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: probe the oracle and state the mechanism

## Context

#112's comment of 2026-11-20 reproduced the assert on the JVM: `tools/oracle/loops-sweep.sh --dump <case> <out>`
with `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk...` throws at `ThresholdStrategy$SimpleThresholdStrategy.process`
(`:395`), from `postProcess` (`:358`), `BKCompactor.horizontalCompaction` (`:154`) and `BKNodePlacer.process`
(`:226`). Without `-ea` the layout completes, and the port's hash equals the oracle's. The facts and the planning
lead are listed at the top of [decisions.md](../decisions.md).

Case id:
`c/model/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json/org.eclipse.elk.layered.compaction.postCompaction.strategy=LEFT_RIGHT_CONNECTION_LOCKING`.

## Read-set

- `~/git/knowvah/elk/plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p4nodes/bk/`:
  `ThresholdStrategy.java:180-410`, `BKAlignedLayout.java:140-300`, `BKCompactor.java:60-160`,
  `BKNodePlacer.java:180-240`, `NeighborhoodInformation.java`.
- `tools/oracle/loops-sweep.sh` (classpath, `--dump`), `tools/vectors/java-program.sh`,
  `tools/vectors/LayeredLoopsVectors.java` header (case id format).
- `.agent-notes/layouter-equals-planning.md` (probe classpath in one line), `.agent-notes/forster-null-barycenter.md`
  § "the probe classpath for a text-format state".
- Port, for the optional cross-check only: `src/alg/layered/p4nodes/bk/{ThresholdStrategySimpleThresholdStrategy,BKAlignedLayout}.ts`.

## Write-set

`plans/threshold-space-diagnosis/diagnosis.md` (create), `plans/threshold-space-diagnosis/decision-journal.md`.
Scratch: `$TMPDIR/p128/`.

## Steps

1. `uptime` (above 12: wait). Reproduce the #112 evidence unmodified: run the case's `--dump` with
   `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy` and the dump directory under
   `$TMPDIR/p128/`. Never point it at `test/corpus/.loops-sweep`. Journal the stack. Not reproduced: stop 3.
2. Build the shadow classes of D1. Check that the shadow is the class that runs (a start-up trace line), and that
   without trace output the dump's hash equals the sweep cache's line for this case (the shadow changes nothing but
   logging).
3. Trace D2's five groups. Read the output against the Java and decide which hypothesis holds: a pre-existing overlap
   from `horizontalCompaction`, an overlap made by an earlier post-processing shift, a residue, or something else.
   Follow the cause back until you reach the line that first makes the state wrong (or makes the assert's premise
   false). That line is the origin.
4. Explain why only the hierarchical `LEFT_RIGHT_CONNECTION_LOCKING` case fires. Compare the failing graph's BK inputs
   with the `EDGE_LENGTH` case and with the flattened model (D2 item 5). The planning lead (a child's compacted size
   feeding an ancestor's BK) is confirmed or ruled out here.
5. Optional cross-check: the same numbers from the port with a scratch log, to show the port follows the same path.
   Journal it as a cross-check and restore the file (`git checkout -- <file>`).
6. Write `diagnosis.md`: the D3 artifact, probe excerpts, and the trace edits needed to rebuild the probe. Classify the
   outcome by D5's table. Commit (batch-1 overview).

## Interface contracts (output for T3 and T4)

`diagnosis.md` begins with a block that T3 and T4 read:

```text
Mechanism: <1-2 sentences>
Origin: <bundle path>/<File>.java:<line>
Outcome: elk-layout-defect | elk-assert-wrong | port-only | none (stop 4)
Graph: <the graph whose BK run fails (parent node id or root)>, layout <vdir>/<hdir>
Block: <node ids>; neighbour: <node ids>; worst gap: <value>
```

## Acceptance criteria

- Given the case under D1's `-ea` switch, when the shadow probe runs, then the trace shows the failing `process` call
  with `availableSpace < -1e-4` and every D2 item for that call.
- Given the trace, when T1 ends, then `diagnosis.md` states the mechanism, the origin `file:line`, the causal chain,
  and rules out each #128 hypothesis it does not confirm, with numbers.
- Given the shadow classes without `-ea`, then the case's dump hash equals the oracle's recorded hash (the probe does
  not change the layout).
- Given the worktree after T1, then `git status --short` lists only the write-set.

## Observability

N/A: no runtime code is added. The probe's trace lives in `$TMPDIR/p128/` and its excerpts in `diagnosis.md`.

## Rollback

Reversible: `plans/` documents only.
