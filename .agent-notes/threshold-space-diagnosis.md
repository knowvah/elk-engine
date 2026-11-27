<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: threshold-space-diagnosis (issue #128, 2026-11-26)

## Observation: shadow classes on the recorder classpath instrument the oracle without touching it

- **Context**: tracing `ThresholdStrategy.java:395` on one loops sweep case (T1, D1).
- **Finding**: copy the pinned `.java` files into `$TMPDIR/<dir>/src/<package path>/`, add `System.err` lines behind an
  environment variable, compile with `javac -cp "$CP" -d <classes>`, and run
  `jp_run java -cp "<classes>:$CP" tools/vectors/LayeredLoopsVectors.java --dump <case> <models> <out>`. `$CP` is
  `build_classpath` of `tools/oracle/loops-sweep.sh`, read by sourcing the script without its last line
  (`source <(sed '$d' tools/oracle/loops-sweep.sh)`; set `ROOT` afterwards, the script computes it from
  `BASH_SOURCE`). A shadow class may add a new helper class in the same package and call package-private members. A
  line number in a stack then counts the added lines (`:395` showed as `:410`). With the variable unset the dump's
  hash was the recorded one after every round (the dump file ends in a newline the hash does not cover).
- **Impact**: any "instrument the oracle" step is minutes, with no oracle patch, no rebuild and no write outside
  `$TMPDIR`. Six shadow copies, two helper classes and four trace rounds found this mechanism.
- **Confidence**: High

## Observation: a scan for non-finite values after every processor finds where a NaN is born

- **Context**: the failing value was NaN, and BK only received it (T1).
- **Finding**: a shadow `ElkLayered.layout` that scans the LGraph after each `processor.process` (graph size, offset,
  layer sizes, node positions, sizes, margins, ports, labels, bend points) and prints when the count of non-finite
  values changes named the processor (`HorizontalGraphCompactor`) and the graph (a component of a grandchild) in one
  run. The same scan after `componentsProcessor.combine` shows the step between a component and its parent graph.
- **Impact**: for a NaN or an infinity seen late in a hierarchical layout, bisect by processor first; do not read
  backwards from the symptom.
- **Confidence**: High

## Observation: rows of the loops sweep that knowvah/elk#29 explains

- **Context**: measuring how far the origin reaches (T2).
- **Finding**: of the 256 hierarchical ptolemy models, 30 get `minSpacing=Infinity` in
  `EdgeAwareScanlineConstraintCalculation` when post-compaction is on. Their `postCompaction.strategy` rows in
  `test/corpus/.loops-sweep/results.jsonl` are: 19 models whose `ok` hash covers NaN coordinates, 10 models recorded
  as `throws IllegalStateException ScanlineConstraintCalculator.java:177`, and `tdl_activerearsteeringct` (NaN, and the
  `:395` assert under `-ea`). The other eight `throws` rows at that frame (four self-loop `.elkt` models) have no
  infinite spacing: another cause (eclipse-elk/elk#542). The 30 models are listed in
  `plans/threshold-space-diagnosis/diagnosis.md` § "Reach of the origin".
- **Impact**: when a fix for knowvah/elk#29 is carried as an oracle patch, about 60 loops sweep rows change (hashes
  and `throws` statuses), and the two `ThresholdStrategy` sites can become live `devAssert`s. That is expected, not a
  regression.
- **Confidence**: High for the `EDGE_LENGTH` half (run); Medium for the `LEFT_RIGHT_CONNECTION_LOCKING` half (inferred
  from the cache's equal `throws` rows and the strategy-independent constraint calculation)

## Observation: a sweep test at its default stride reports a sample

- **Context**: #112 said one case fires; two do (T1, T2).
- **Finding**: eight of the nine layered sweep tests replay every second case by default (`DEFAULT_STRIDE = 2`;
  `compound-sweep` uses 1). Two neighbouring rows of `results.jsonl` (here the two post-compaction strategies of one
  model) are never both replayed. `<NAME>_SWEEP_STRIDE=1` replays all; the nine tests in one vitest run take about
  6.5 minutes.
- **Impact**: "only this case fails" from a default run means "of the sampled half". Run stride 1 before reasoning
  about why a sibling case passes.
- **Confidence**: High

## Observation: vitest hides the console summary of a passing sweep test

- **Context**: collecting "cases checked" per sweep (T2).
- **Finding**: with vitest 5.0.3 the `console.log` summary of a sweep test appears in the output only when the test
  fails, unless the run has `--silent=false`. `phase`, `order`, `placement` and `routing` have no `*_SWEEP_REPORT`
  variable, so without that flag a green run leaves no count.
- **Impact**: pass `--silent=false` whenever a sweep's counts are evidence.
- **Confidence**: High

## Observation: a batch harness shrinks a corpus model in minutes; `run.sh` cannot batch under `-ea`

- **Context**: the minimal repro (T3).
- **Finding**: `tools/oracle/harness/CaseRunner.java:65` catches `Exception | StackOverflowError`, so an
  `AssertionError` ends the JVM at the first case that trips it: `run.sh` works for one file under `-ea`, not for a
  batch. A 40-line `Shrink.java` on the oracle classpath (import with `ElkGraphJson`, `RecursiveGraphLayoutEngine`,
  catch `Throwable`, print the class and top frame, or `ok` / `ok-nan`) lays out hundreds of candidates per second. A
  greedy "remove one node / edge / port / label / property, keep what still fails, halve on conflict" loop took the
  103 KB model from 2,294 removable elements to 26 in three rounds (under 4 minutes). The last steps (sizes, option
  value) and the per-element record were done on the `.elkt` through `run.sh` itself, one JVM per variant.
- **Impact**: stop 6 ("no minimal repro") is unlikely for a JSON corpus model; shrink mechanically before trying to
  build a graph by hand from a trace.
- **Confidence**: High

## Observation: external port dummies need one port with an inside edge

- **Context**: the element record of the 9-line repro (T3).
- **Finding**: a hierarchical node whose ports have no edge on the inside gets a clean layout; with one connected
  port, the other, unconnected ports get external port dummies too, each a connected component of its own.
- **Impact**: a repro that needs an external port dummy needs an inside edge on some port of the node.
- **Confidence**: Medium (seen on the oracle through the shrink; `ElkGraphImporter` was not read for it)

## Observation: `layout()` cannot return a result that holds NaN

- **Context**: laying the repro out through the port (T3 cross-check).
- **Finding**: `src/layout.ts:92` runs `JSON.parse` on the exporter's text; the exporter writes a bare `NaN`, as the
  Java's does, so the promise rejects with a JSON `SyntaxError`. Filed as #195 (`follow-up`, `cause:platform`).
- **Impact**: a script that checks a NaN-producing graph through the port must use the engine and the exporter
  directly, or a NaN-tolerant reader, not `layout()`.
- **Confidence**: High

## Observation: a foreground poll needs an explicit tool timeout

- **Context**: waiting for the detached sweep passes.
- **Finding**: the shell tool's default limit is 120 s; a `timeout 500 bash -c 'while …'` poll without the tool's own
  timeout raised was moved to the background after 120 s.
- **Impact**: give every poll of more than two minutes the tool timeout it needs (up to 600 s), as the queue rules'
  "foreground polls of at most 9 minutes" assume.
- **Confidence**: High
