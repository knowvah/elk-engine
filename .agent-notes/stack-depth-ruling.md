<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: stack-depth-ruling (issue #167, 2026-12)

## Observation: `run.sh` names the exception class, not the overflowing method

- **Context**: D5 oracle probes at 100,002 activations, one layered strategy per JVM.
- **Finding**: the harness's result line carries only the class and the message (`CaseResult`), and a
  `StackOverflowError` has no message. A scratch `FrameProbe.java`, compiled against the classpath that `run.sh`'s own
  `build_classpath` builds (evaluate its function block with `ELK_ORACLE_DIR` set), runs `RecursiveGraphLayoutEngine`
  on `new Thread(task, "elk-oracle-case")` (the same default 2 MB stack as `TimedRunner`). It counts the 1,024 recorded
  frames (`MaxJavaStackTraceDepth`). The most frequent `class.method:line` is the self-call of the recursion that
  overflowed. Each probe overflows in under 1 s to 40 s.
- **Impact**: to name the site the oracle overflows in, read the trace in a scratch runner. The harness result line
  cannot show it.
- **Confidence**: High

## Observation: a layered probe reaches only the first recursion on its path

- **Context**: routing a 100,002-node input to each layered site.
- **Finding**: the default configuration overflows in `ComponentsProcessor.dfs`. Probes need
  `separateConnectedComponents=false` to get past it. `BF_MODEL_ORDER` layering is not recursive, so it lets a probe
  reach placement. Shapes that worked:
  - a reversed path for `LongestPathSourceLayerer.visit`: a forward path stays 2 deep, because `visit` recurses over
    sources;
  - a path plus one long edge for `fillSegment` and `follow`;
  - a 17-degree node with an outgoing path for `isTreeRoot`;
  - one port carrying two edges for `HyperedgeDummyMerger.dfs`: without such a port there are no hyperedges and the
    merger never runs.

  Paths, ladders and zigzags never drove BK's `placeBlock` past depth 1 (measured on the port with a temporary
  counter). The network-simplex placer overflows in the verbatim `NGraph.dfs` on a ladder graph.

- **Impact**: probe evidence covers 14 of the 23 sites. The rest rest on the frame bound. A future probe of BK or of
  `addPortPositions` needs a purpose-built block or port chain, and the hyperedge merger overflows first on any port
  chain.
- **Confidence**: High

## Observation: the SCC cycle breakers hang on paths of 129 nodes or more

- **Context**: probing `Tarjan.stronglyConnected` with `cycleBreaking.strategy=SCC_CONNECTIVITY`.
- **Finding**: a 128-node path lays out in 0.2 s, and a 129-node path does not finish in 60 s (`SCC_NODE_TYPE` is the
  same). `Tarjan.java:86` compares boxed `Integer`s with `==`, so the comparison fails from id 128 on, outside the
  `Integer.valueOf` cache. The port reproduces this by design. Filed on the fork as knowvah/elk#61 (R2).
- **Impact**: any SCC-strategy test or sweep case needs fewer than 129 nodes in one Tarjan pass, or it hangs in both
  implementations. A Tarjan probe at depth must run alone, in a cold JVM, at the target depth: one pass overflows before
  the loop repeats.
- **Confidence**: High (the trigger); Medium (why the outer `while (true)` never ends)

## Observation: not every count is `stack.length`

- **Context**: the 23 calls of batch 2.
- **Finding**: four sites count something else:
  - `HighDegreeNodeLayeringProcessor.moveTree` holds pending children, so it checks `depth + 1` at the pop;
  - `isTreeRoot` pushes no frame for a leaf, so it counts one activation fewer than the Java;
  - the N6 loops `fillSegment` and `follow` count iterations.

  For `InteractiveLayeredGraphVisitor.shiftOtherNodes`, a chain of overlapping nodes is quadratic: about 2,200 s
  projected at 100,002 activations. A single self-loop node in layer 0 of 100,002 layers reaches the depth in 0.3 s.

- **Impact**: when adding a site, read whether a frame stands for one activation before writing `stack.length`. A deep
  case may need a synthetic input that the real caller never builds.
- **Confidence**: High

## Observation: depth-limit tests use `test/helpers/depth-check.ts`

- **Context**: the code review of this mission's 21 `*.stack-depth.test.ts` files.
- **Finding**: the files first asserted `toThrow(new RangeError(STACK_OVERFLOW_MESSAGE))`. Vitest 5.0.3 compares the
  name and the message there, not `instanceof` and not the site, so a native V8 overflow anywhere on the path would also
  pass. Mission tree-option-recursions had already added `expectDepthCheck(thrownBy(run), frame)`, which asserts
  `instanceof RangeError`, the message, and a stack frame that names the converted loop. The review moved every case
  onto it. V8 names a frame by the receiver's class: a method called through a test subclass prints `Probe.method`, so
  the frame there is the method name alone (`calculateBarycenter`).
- **Impact**: a new depth case should use `expectDepthCheck` with the hosting function's name, and check the printed
  stack once for the frame text.
- **Confidence**: High
