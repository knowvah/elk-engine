<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: graphviz-layouter (issues #177, #178 items 1-3, 2026-12-16)

Planning-time notes are in `graphviz-layouter-planning.md`. Journal: `plans/graphviz-layouter/decision-journal.md`.

## Observation: the JVM sends one more newline than the serialized DOT text

- **Context**: T7, the replay of `graphviz-layouter.json` failed on the last byte of all 40 runner calls.
- **Finding**: `GraphvizLayoutProvider.writeDotGraph` writes `resource.save` (the serializer's text, which already
  ends `}\n`) and then `outputStream.write('\n')` (`:205`), so Graphviz receives `}\n\n`. A fake `dot` that stops at
  the depth-0 `}` plus one newline (D6's rule) records `}\n`. A draining fake (read until 2 s of silence) captured
  `}\n\n` on the oracle. The replay asserts `request + '\n'`; #249 proposes a full capture.
- **Impact**: a fake process that cannot read to EOF (the JVM never closes stdin) must model every byte the Java
  writes after the payload, not only the payload's own end. Check the write side of the Java before choosing the read
  rule.
- **Confidence**: High

## Observation: `org.eclipse.elk.algorithm` is not inherited by compound nodes

- **Context**: T3, the `hierarchy` rows of the layouter recorder.
- **Finding**: a compound node without its own algorithm resolves to `org.eclipse.elk.layered`. With only core and
  Graphviz registered, every hierarchy row threw `UnsupportedConfigurationException: Unable to load default layout
algorithm org.eclipse.elk.layered for unconfigured node …`. The recorder sets the Graphviz id on the root and every
  compound node; the engine then keeps such nodes in one `INCLUDE_CHILDREN` run when the resolved algorithms are equal.
- **Impact**: a recorder or test with a reduced registry must set the algorithm on every node with children.
- **Confidence**: High

## Observation: `tools/oracle/run.sh` cannot run Graphviz algorithms

- **Context**: the R2 repro of knowvah/elk#62.
- **Finding**: the harness registers an explicit provider list (`tools/oracle/harness/ElkOracle.java:217`) without
  `GraphvizMetaDataProvider`, and its classpath lacks `org.eclipse.core.runtime`/`org.eclipse.osgi`. A first attempt
  idled at 0% CPU and was killed. A scratch probe on `graphviz-layouter-vectors.sh`'s classpath (built by sourcing its
  `build_classpath`) with real `dot` on `PATH` reproduced it in seconds.
- **Impact**: Graphviz fork issues need that probe route until #178 item 4 brings Graphviz into the oracle build.
- **Confidence**: High

## Observation: the generator resolves every manifest file, so vendoring a `.melk` breaks `test/melk` at once

- **Context**: T1 vendored `Graphviz.melk`; 18 `test/melk` tests then failed with `ModelError: option type
'NeatoModel' is not in the generator's class index`.
- **Finding**: `resolveAll` reads the whole manifest; the option types of a new file must be in `model-types.ts`
  before any freshness test passes. `test/melk/helpers.ts` `MELK_NAMES` is a separate hand list.
- **Impact**: vendor a new `.melk` in the same commit as its generator support, or accept a red `test/melk` until then.
- **Confidence**: High

## Observation: the complexity hook blocks any growth of a file already over 500 lines, under `tools/` too

- **Context**: T4, `tools/melk/emit.ts` was 538 lines at the base.
- **Finding**: every edit that grew it was blocked; its shared helpers moved verbatim to `tools/melk/emit-common.ts`.
- **Impact**: budget a split before adding emission code to `emit.ts`.
- **Confidence**: High

## Observation: Vitest's `toThrow(errorInstance)` compares the message only, not the class

- **Context**: the code review of the mission, finding "`toThrow(NO_OUTPUT)` checks no class".
- **Finding**: `expect(fn).toThrow(new GraphvizException(m))` passes for any error whose message is `m`; the class
  needs its own `toThrow(GraphvizException)` or an `instanceof` guard. The layouter tests now do both where a class is
  part of the expected value.
- **Impact**: a port test that pins an exception class must assert it separately.
- **Confidence**: High

## Observation: `String(value)` throws for a null-prototype object

- **Context**: the review's runner-throw finding; `GraphvizTool` turned a thrown value into text with `String()`.
- **Finding**: `String(Object.create(null))` raises `TypeError: Cannot convert object to primitive value`, so a
  runner that throws such an object would have replaced its own failure. `errorText` falls back to
  `Object.prototype.toString.call`, which gives `[object Object]`.
- **Impact**: any port-local code that stringifies a caller-supplied thrown value needs the same fallback.
- **Confidence**: High

## Observation: the layouter recorder's capture of a fake fault used to look like Graphviz stderr

- **Context**: the review of `graphviz-fake-dot.mjs`.
- **Finding**: anything the fake printed on stderr with exit 1 or 2 became `GraphvizException("Graphviz error: …")`
  in the JVM, a class the ref may hold, so a missing fixture could be frozen as a row. The fake now writes
  `call-<n>.fault` for every fault and the recorder fails the row on it; a JVM-side exception class outside
  `RECORDED_EXCEPTIONS` fails the run too.
- **Impact**: a new fake-process recorder should signal its own faults out of band (a file), never on the channel the
  system under test reads.
- **Confidence**: High
