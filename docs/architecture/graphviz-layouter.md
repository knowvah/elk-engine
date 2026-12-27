<!-- SPDX-License-Identifier: EPL-2.0 -->

# Graphviz layouter (`alg.graphviz.layouter`)

How `org.eclipse.elk.alg.graphviz.layouter` ("ELK Layout Bridge for Graphviz") became `src/alg/graphviz/layouter/`
(mission graphviz-layouter: issue #177 and items 1-3 of #178, which is #95 step 3). In ELK the bundle starts the
Graphviz `dot` executable as a process. Here, a runner function that the caller supplies takes the place of the
process (AD-17 point 2, #177 option 1). The five algorithms `org.eclipse.elk.graphviz.{dot,neato,fdp,twopi,circo}` are
registered only when a runner is given. The public entry point is `@knowvah/elk-engine/graphviz` (`src/graphviz.ts`,
#247); `src/index.ts` exports nothing of it.
Decisions D0-D10 are `plans/graphviz-layouter/decisions.md`; what landed, and every departure, is journaled in
`plans/graphviz-layouter/decision-journal.md`. The DOT language underneath is [graphviz-dot.md](graphviz-dot.md).
Package status is in the [port map](port-map.md#alg-graphviz-layouter); measured conformance is in
[conformance.md](../conformance.md#graphviz-layouter).

| Section                                                    | Answers                                                         |
| ---------------------------------------------------------- | --------------------------------------------------------------- |
| [1. The runner contract](#runner)                          | What a runner receives, returns and throws                      |
| [2. Registration](#registration)                           | The one call that makes the five algorithms available           |
| [3. If you see "Layout algorithm … not found"](#not-found) | Cause and fix of the error you get without a runner             |
| [4. Failure modes](#failure-modes)                         | Every exception a Graphviz layout can raise, with its message   |
| [5. Flow](#flow)                                           | One Graphviz layout from registration to the transferred result |
| [6. Port map](#port-map)                                   | Which TS file stands for which Java file; what is omitted, why  |
| [7. Departures from the Java](#departures)                 | D2, D3 and D9 as landed                                         |
| [8. Evidence](#evidence)                                   | The refs, their row counts and what each replay asserts         |
| [9. Known ELK defect: knowvah/elk#62](#elk-62)             | The neato `randomSeed: 0` request that Graphviz rejects         |
| [10. Evidence gap: #249](#gap-249)                         | The request byte the recorder does not capture                  |
| [11. Graphviz end to end](#item-4)                         | The dot-engine adapter, its suite and the Graphviz pin          |
| [12. Runbook](#runbook)                                    | Regenerating the refs and the fixtures, running the replays     |

## 1. The runner contract {#runner}

```ts
// src/alg/graphviz/layouter/GraphvizRunner.ts (port-local, no Java counterpart)
export type GraphvizRunner = (dot: string, command: string) => string;
```

| Part         | Contract (D2, as landed)                                                                                                                                                                                                                                                                                                                                                                                      |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Input        | `dot` is exactly what ELK writes to the process: `GraphvizDot.serialize(model)` (unformatted, not validated), which ends `}\n`, followed by one more `'\n'` (`GraphvizLayoutProvider.java:205`). It is data for Graphviz's standard input, never part of a command line                                                                                                                                       |
| Command      | `command` is the `-K` value, `Command.toString()`: `dot`, `neato`, `fdp`, `twopi` or `circo`. ELK runs `dot -q -y -K<command>`; `-q -y` are fixed (`ARG_NOWARNINGS`, `ARG_INVERTYAXIS`). The public type is `string` too: it can be narrowed to the five names later without breaking a runner (graphviz-entry D5)                                                                                            |
| Output       | the runner returns, as a string, what `dot -q -y -K<command>` prints in its default output format (DOT with layout attributes). The runner must answer as that command line does: without `-y` the layout comes out mirrored, and `-q` keeps warnings off. The fixtures in `packages/elk-engine/tools/vectors/graphviz-layouter-output/` are reference answers                                                |
| Failure      | the runner throws with a non-empty message. `GraphvizTool.run` turns it into `GraphvizException("Graphviz error: " + the first 512 characters of the message, cause)`; the `cause` is the throw itself, untruncated, and may carry stderr text or host paths, so do not forward it to an external client                                                                                                      |
| Empty        | a throw whose message is empty counts as an empty error stream: no exception there, and an empty output for the checks of `readDotGraph`, whose "No output…" exception then carries the throw as its `cause` (port-local). A runner that returns `""` reaches "No output…" with no cause                                                                                                                      |
| Not a string | a runner that returns anything but a string (a `Promise` from an `async` runner, `undefined`) raises `GraphvizException("The Graphviz runner must return a string synchronously, but returned <type>.")` (port-local)                                                                                                                                                                                         |
| Timing       | synchronous, because ELK's `layout(ElkNode, IElkProgressMonitor)` is; the runner owns the process, the executable path and any timeout. The library cannot interrupt the call: a runner that starts a process passes `command` and the flags as an argument array (no shell), and bounds it with its own timeout and output cap. A timeout should throw with a message, so it surfaces as `Graphviz error: …` |
| Trust        | the answer is trusted, as the Java trusts Graphviz: an element name the request did not contain or a non-finite coordinate is not checked, and fails or propagates as on the JVM (`DotExporterTransfer`)                                                                                                                                                                                                      |
| Call count   | one call per provider invocation, which the engine makes per hierarchy level: in the ref, `layout/hierarchy/layouter-dot-right` and `layout/hierarchy/layouter-neato-opts` make four calls each, bottom-up; every other row at most one                                                                                                                                                                       |

The message is the thrown value's `message` when it is an `Error` or an object with a string `message`, otherwise
`String(value)` (or `Object.prototype.toString`'s text when `String` itself throws, as for a null-prototype object).
The 512 is `MAX_ERROR_OUTPUT` (`GraphvizTool.java:346`), counted in UTF-16 code units (section 7).

## 2. Registration {#registration}

The five algorithms exist only after this call, on the service the layout runs against (D4, #177 rulings 1 and 2):

```ts
LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
```

`GraphvizMetaDataProvider` is generated from `Graphviz.melk` ([melk-codegen.md](melk-codegen.md#injected-parameters)).
Its constructor takes the runner, and `apply` passes it to `DotOptions`, `NeatoOptions`, `FdpOptions`, `TwopiOptions`
and `CircoOptions`. Each of those hands it to its factory, whose `create()` is
`new GraphvizLayoutProvider(this.runner)` followed by `initialize('DOT')` (or `NEATO`, `FDP`, `TWOPI`, `CIRCO`).

- Nothing registers Graphviz by default: `LayoutMetaDataService.getInstance()` and `src/layout.ts` `allProviders()`
  are unchanged.
- `LayoutMetaDataService.unload()` drops the registration with the service; register again on the new instance.
- Registering a second `GraphvizMetaDataProvider` on the same service replaces the five algorithm entries, but an
  algorithm name that a layout has already used keeps its old runner: `getAlgorithmDataBySuffix` caches the entry by the
  name it was asked for (`dot` and the full id are two names), and a registration does not clear that cache. This is ELK's behaviour (`LayoutMetaDataService.java:200, 236`,
  [knowvah/elk#71](https://github.com/knowvah/elk/issues/71)), pinned in `src/graphviz.test.ts`. To change the runner,
  call `LayoutMetaDataService.unload()` and register again. The category listing keeps the first `LayoutAlgorithmData`
  in any case (`LayoutMetaDataService.assignAlgorithmsToCategories` adds an id only once).

<!-- Code review: registering GraphvizMetaDataProvider twice replaces the
algorithm entries in the service map only; see the bullet above for the two
places that keep the first entry. Revisit if a consumer needs more than one
runner on one service. There is no public registration helper: the ruling on
the entry names three exports (graphviz-entry D8). -->

- `GraphvizMetaDataProvider`, `GraphvizException` and the type `GraphvizRunner` are imported from
  `@knowvah/elk-engine/graphviz`, whose surface is in [public-api.md](public-api.md#the-graphviz-entry). The root entry
  stays free of Graphviz code: the fitness test `test/architecture/graphviz-unreachable.fitness.test.ts` keeps every
  module under `src/alg/graphviz/` out of the import graph of `src/index.ts`.
- `layout(json)` uses the same singleton and only adds its providers to it (`ensureAlgorithmsRegistered`), so a provider
  registered first stays. `src/graphviz.test.ts` tests that path, and `npm run pack:smoke` tests it on the packed
  package, where the two entries are separate files that must share one registry.

## 3. If you see `Layout algorithm 'org.eclipse.elk.graphviz.<alg>' not found` {#not-found}

The full message is `Layout algorithm 'org.eclipse.elk.graphviz.<alg>' not found for <element path>`, for example
`Layout algorithm 'org.eclipse.elk.graphviz.dot' not found for Root Node root`. The class is
`UnsupportedConfigurationException`, thrown by `LayoutAlgorithmResolver` (`src/core/data/LayoutAlgorithmResolver.ts`),
as the JVM does when the Graphviz provider is not loaded.

- **Cause.** The graph names a Graphviz algorithm (`org.eclipse.elk.algorithm`), and no `GraphvizMetaDataProvider`
  with a runner is registered on the service the layout uses: none was registered, or it was registered before
  `LayoutMetaDataService.unload()`.
- **Fix.** Before the layout, register a provider over your runner:
  `LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner))`.
  Graphviz must actually run behind the runner (section 1); section 11 has the runner over `@knowvah/dot-engine`.
- **From the published package**, the provider is imported from `@knowvah/elk-engine/graphviz` and
  `LayoutMetaDataService` from `@knowvah/elk-engine`. The user-facing version of this section is
  [the reference of the entry](https://elk-engine.knowvah.com/reference/graphviz/); its text is the module comment of
  `src/graphviz.ts`.
- `org.eclipse.elk.algorithm` is not inherited: set the Graphviz id on every compound node too, or a child level
  resolves to the default `layered` (journal, T3 ELK facts). The exception is `dot` with `INCLUDE_CHILDREN`: a compound
  child without an algorithm of its own is a cluster in its parent's run (`RecursiveGraphLayoutEngine.ts`,
  `LayoutDotExporter.ts`).
- The registration makes two short option names ambiguous, so they are ignored for every algorithm: `epsilon`
  (`org.eclipse.elk.stress.epsilon`) and `layerSpacingFactor`
  (`org.eclipse.elk.layered.edgeRouting.splines.sloppy.layerSpacingFactor`). `getOptionDataBySuffix` returns nothing for
  a suffix with two matches, as in ELK. Longer names still work.
- The DOT text can hold unescaped input: the exporter writes the `font.name` of an edge label as it is, as in ELK
  (`DotExporter.java:538`, [knowvah/elk#72](https://github.com/knowvah/elk/issues/72)). The reference of the entry tells a
  host with untrusted graphs what to do about it.

Pinned by `GraphvizLayoutProvider.test.ts`, "Graphviz absent from the default registry (#177 ruling 3)": no
`org.eclipse.elk.graphviz.*` id in `getInstance()`, and `layout(json)` rejects with the message above.

## 4. Failure modes {#failure-modes}

The three `GraphvizException` texts, from `GraphvizTool.ts` and `GraphvizLayoutProvider.ts`, equal to the Java
(`GraphvizTool.java:415`, `GraphvizLayoutProvider.java:277-288`) and to the recorded rows:

| When                                                                   | Exception and message                                                                                                                                         |
| ---------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| the runner throws with a non-empty message                             | `GraphvizException`: `Graphviz error: ` followed by the first 512 characters of the runner's message                                                          |
| the output parses to no model or a model with no graph (`""` included) | `GraphvizException`: `No output from the Graphviz process. Try increasing the timeout value in the Eclipse Diagram Layout preferences.`                       |
| the output has DOT syntax errors                                       | `GraphvizException`: `Errors in Graphviz output:` followed by one `\n<line>: <message>` per diagnostic of `GraphvizDot.load`, e.g. `1: missing EOF at 'this'` |

The "timeout value in the Eclipse Diagram Layout preferences" is ELK's text, kept verbatim (D8). The port has no
timeout and no preferences: the runner owns both. "No output" here means the runner returned nothing usable.

**Debugging a bad response.** None of these messages holds the request, the command or the runner's answer, and the
Java's debug files (`CoreOptions.DEBUG_MODE`, D9) are omitted. To see them, wrap the runner and log its arguments and
answer before returning it:

```ts
const logged: GraphvizRunner = (dot, command) => {
  const answer = runner(dot, command);
  console.debug({ command, dot, answer });
  return answer;
};
```

Raised before Graphviz runs, reachable only by using the provider directly:

| When                                                   | Exception and message                                                                                    |
| ------------------------------------------------------ | -------------------------------------------------------------------------------------------------------- |
| `initialize('INVALID')`                                | `IllegalArgumentException`: `Invalid Graphviz command.` (from the `GraphvizTool` constructor)            |
| `initialize` with a name that is not a `Command`       | `IllegalArgumentException`: `No enum constant org.eclipse.elk.alg.graphviz.dot.transform.Command.<NAME>` |
| `layout` on a provider left uninitialized by the above | `IllegalStateException`: `The Graphviz layout provider is not initialized.`                              |

An edge label without `font.size` makes the exporter fail on a null unboxing, where the JVM throws a
`NullPointerException` ([graphviz-dot.md § 10](graphviz-dot.md#quirks)); the replay maps that class to `TypeError`
and compares by class only, because the JVM message is JDK wording.

## 5. Flow {#flow}

```plantuml
@startuml
actor Caller
participant LayoutMetaDataService as LMS
participant RecursiveGraphLayoutEngine as RGLE
participant GraphvizLayoutProvider as GLP
participant LayoutDotExporter as LDE
participant GraphvizDot as GD
participant GraphvizTool as GT
participant "runner\n(the caller's)" as R

Caller -> LMS : registerLayoutMetaDataProviders(\nnew GraphvizMetaDataProvider(runner))
Caller -> RGLE : layout(graph, monitor)
RGLE -> LMS : resolve org.eclipse.elk.graphviz.<alg>
alt no provider registered
  LMS --> RGLE : not found
  RGLE --> Caller : UnsupportedConfigurationException\n"Layout algorithm '…' not found for …"
else registered
  RGLE -> GLP : factory create(): new GraphvizLayoutProvider(runner),\ninitialize("<ALG>")
  RGLE -> GLP : layout(parent, monitor)
  GLP -> LDE : transform(transData)
  GLP -> GD : serialize(model) + "\\n" ("Serialize model")
  GLP -> GT : run(request) ("Parse output")
  GT -> R : runner(request, "<alg>")
  alt runner throws, non-empty message
    GT --> Caller : GraphvizException\n"Graphviz error: " + 512 chars
  else output
    R --> GT : standard output
    GT -> GT : GraphvizStream filter\n(drops escaped line breaks)
    GT --> GLP : filtered text
    GLP -> GD : load(text)
    alt syntax errors
      GLP --> Caller : GraphvizException\n"Errors in Graphviz output: …"
    else no graph
      GLP --> Caller : GraphvizException\n"No output from the Graphviz process. …"
    else model
      GLP -> LDE : transferLayout(transData)
      GLP --> RGLE : layout written to the ElkGraph
    end
  end
end
@enduml
```

The progress monitor sees `Graphviz layout (<command>)` with two sub-tasks, `Serialize model` and `Parse output`, in
the Java's order; the `finally` ends the outer task on the exception paths too (D9). An empty parent returns before
any runner call.

## 6. Port map {#port-map}

Java: `$ELK_SOURCE_DIR/plugins/org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/` at
the pin. TS: `packages/elk-engine/src/alg/graphviz/layouter/`, a bundle that imports `src/alg/graphviz/dot` and, as an
Xtext client (`MANIFEST.MF:11`), sits in `XTEXT_CLIENT_BUNDLES`.

| Java                                                                  | TS                                                                                                                       | Notes                                                                                                                                            |
| --------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| `Graphviz.melk`                                                       | `GraphvizMetaDataProvider.ts`, `DotOptions.ts`, `NeatoOptions.ts`, `FdpOptions.ts`, `TwopiOptions.ts`, `CircoOptions.ts` | generated (AD-12), each with the runner as constructor parameter (D4); 10 options, 5 algorithms, 73 option supports                              |
| —                                                                     | `GraphvizRunner.ts`                                                                                                      | port-local type, the D2 contract                                                                                                                 |
| `GraphvizException.java`                                              | `GraphvizException.ts`                                                                                                   | extends `RuntimeException` (AD-16); both constructors, told apart by argument count                                                              |
| `GraphvizTool.java`                                                   | `GraphvizTool.ts`                                                                                                        | constructor check, `MAX_ERROR_OUTPUT`, the `Graphviz error: ` message, `GraphvizStream`; the port-local `run(dot)` replaces the process I/O (D3) |
| `LayoutDotExporter.java`                                              | `LayoutDotExporter.ts`                                                                                                   | `setGraphAttributes` split into private block methods sharing one read-only scope, statement order kept                                          |
| `GraphvizLayoutProvider.java`                                         | `GraphvizLayoutProvider.ts`                                                                                              | port-local `constructor(runner)`; `layout`, `writeDotGraph`, `readDotGraph` keep their order and monitor calls; `dispose()` is a no-op           |
| `GraphvizLayouterPlugin.java`, `EclipseRuntimeDetector.java`          | none                                                                                                                     | OSGi activator and Eclipse runtime detection (out of scope, like `core.service`)                                                                 |
| `preferences/*` (4 files), `plugin.xml`                               | none                                                                                                                     | Eclipse preference page, store and initializer                                                                                                   |
| `util/ForkedOutputStream.java`, `util/ForwardingInputStream.java`     | none                                                                                                                     | the debug-mode tees only (D9)                                                                                                                    |
| `META-INF/services/org.eclipse.elk.core.data.ILayoutMetaDataProvider` | none                                                                                                                     | service loading is replaced by the explicit registration (D4)                                                                                    |

Omitted inside the ported classes, each journaled with its Java lines:

- `GraphvizTool` (D3, journal T5): `Process`, `Watchdog`, `nextJob`, the timeouts (`PROCESS_DEF_TIMEOUT`,
  `PROCESS_MIN_TIMEOUT`, `PROC_ERROR_TIME`), `DEFAULT_LOCS`, `PROGRAM_FILES_FOLDERS` and the static `PATH` scan,
  `getDotExecutable`, `handleExecPath`, `PREF_*`, `initialize()`/`input()`/`output()`, `exitValueError`, and `Cleanup`
  with `cleanup(...)`. `Cleanup` is not kept as a no-op: its one observable effect, the throw on a non-empty error
  read, is already raised by `run`, and the provider's call sites only order process teardown.
- `GraphvizLayoutProvider` (D9, journal T7): the debug-mode tees and files (`~/tmp/graphviz`, the `System.out`
  fallback), `serialCallNo`, `myCallNo`, `debugFileBase`, `PREF_GRAPHVIZ_REUSE_PROCESS` and the
  `Platform.isRunning()` read, the `IOException` catches, and the Guice injector with `DotResourceSetProvider`
  (replaced by `GraphvizDot.serialize` and `GraphvizDot.load`, graphviz-dot D5). The write resource
  `output.graphviz_dot` is kept; the read resource is not created.

There is no JUnit test for either Graphviz bundle at the pin, so no suite is ported (D1).

## 7. Departures from the Java {#departures}

- **The runner (D2).** A runner throw stands for a non-empty error stream and raises at once. The Java reads the error
  stream only in `cleanup(Cleanup.ERROR)`, after `readDotGraph` found no output or bad output, so on the JVM an error
  stream next to valid output still lays out. The result is the same on every recorded error row (journal T5). The
  port's `GraphvizException` carries the runner's throw as `cause`; the Java's `Graphviz error: ` exception has none.
- **Port-local runner checks (code review of the mission).** Neither has a JVM input to compare. A throw with an empty
  message, read as an empty error stream, becomes the `cause` of the "No output…" exception that follows (the message
  is ELK's, unchanged). A runner answer that is not a string (a `Promise`, `undefined`) raises
  `GraphvizException("The Graphviz runner must return a string synchronously, but returned <type>.")` instead of the
  misleading "No output…" or a raw `TypeError`.
- **The 512-character cut (D2).** Java casts up to 512 bytes of the error stream to characters (Latin-1); the port
  cuts the message at 512 UTF-16 code units. They agree on ASCII, and every fixture is ASCII.
- **No process (D3).** No timeout, no executable search, no exit-value message, no process reuse; `dispose()` does
  nothing, so the Java's `NullPointerException` for `dispose()` before `initialize` is not reproduced.
- **No watchdog, so not its race (#254).** `GraphvizTool.cleanup(STOP)` sets `watchdog` to `null` and interrupts the
  thread, which ends only if it still reads `null`. When the next request starts first, the field holds the new thread, so
  the old one goes on, and nobody interrupts it again. One timeout later (20 s by default) it destroys whatever process
  runs then, and that request throws "No output from the Graphviz process.". It needs several requests in one JVM within
  the timeout, as a nested graph makes them. On 110 such cases with a real `dot`: 20 failures at a timeout of 5 s, 5 at
  20 s, none at 600 s. The oracle harness raises the timeout (`GRAPHVIZ_TIMEOUT_MS` in `ElkOracle.java`).
- **No debug output (D9).** `CoreOptions.DEBUG_MODE` stays a supported option, but writes no files: `src/` is
  browser-safe, AD-8 forbids the module-level call counter, and the layout does not depend on it.

## 8. Evidence {#evidence}

All expected values were recorded on the JVM before the code that replays them (AD-13). Counts below are recomputed
from the refs.

| Ref                                               | Content                                                                                                                                                                                                   | Replayed by                                                |
| ------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------- |
| `metadata.json`, 6 new `providers` keys           | `GraphvizMetaDataProvider`: 88 calls (10 `registerOption`, 5 `registerAlgorithm`, 73 `addOptionSupport`); `DotOptions` 16, `NeatoOptions` 19, `FdpOptions` 16, `TwopiOptions` 13, `CircoOptions` 14 calls | `test/melk/graphviz-options.test.ts`                       |
| `graphviz-layouter.json`                          | 47 rows (`rowCounts`: layout 38, provider 5, error 4); 40 rows call the runner, 46 calls in all; 36 rows end in a graph, 11 in an exception                                                               | `GraphvizLayoutProvider.replay.test.ts`                    |
| `graphviz-dot-export.json`, the `layouter-*` rows | 55 rows: 39 `transform`, 16 `transferLayout`, recorded through the recorder's mimic of `LayoutDotExporter`                                                                                                | `LayoutDotExporter.replay.test.ts`, through the real class |

**The layouter recorder (D6).** `tools/vectors/graphviz-layouter-vectors.sh` runs `GraphvizLayouterVectors.java` on
the oracle jars (18 since T1 recorded the layouter jar) with the real `RecursiveGraphLayoutEngine` and
`GraphvizMetaDataProvider` registered. A fake `dot` first on `PATH` (`tools/vectors/graphviz-fake-dot.mjs`) records
the arguments and the request, then answers from a fixture. The 46 calls answer in four modes: 41 `replay`, 3
`stderr`, 1 `empty`, 1 `garbage`. Each row records the request, the `-K` argument, and the resulting graph (in
`canonGraph` form) or the exception class and message. All 46 recorded argument lists are `-q -y -K<command>`.

**The fixtures.** `tools/vectors/graphviz-layouter-output/` holds 40 `.dot` and 2 `.stderr` files captured once from
real Graphviz (`dot - graphviz version 16.1.2 (20261121.0218)`) on the requests the JVM recorded, plus
`hand-written/{long.stderr,garbage.dot,no-graph.dot}` for the error rows. They are inputs: the Graphviz version enters
no comparison.

**What the replays assert.** For every row: the request text byte for byte (with the one extra `'\n'` of section 10),
the command, the graph at 1e-6 with exact ids, counts, sections and bend-point counts (AD-4), and the exception class
and message exactly (D8). The one exception is the JDK-worded `NullPointerException` of
`layout/edge-label-no-font-size/layouter-dot`, compared by class. The DOT syntax message of `error/flat-basic/garbage`
matches exactly, so graphviz-dot D4's looser bar for those messages was not needed. The 55 `layouter-*` rows match the
real `LayoutDotExporter` unchanged (D10); the mimic (`test/helpers/dot-layout-mimic.ts`) stays.

The rows cover the five algorithms and every arm of `setGraphAttributes` the `layouter-*` profiles reach, the
`\`-newline continuation that only `GraphvizStream` joins (`hierarchy` dot `edge5`), an empty graph, the invalid and
unknown `initialize` arguments, and the four error modes, among them an error text longer than 512 characters
(`error/flat-basic/stderr`: 16 + 512 characters).

## 9. Known ELK defect: knowvah/elk#62 {#elk-62}

With neato and `randomSeed: 0`, `LayoutDotExporter.java:143-148` (since `629b5f4c`, 2015) writes the unquoted
`start = random-1`, which Graphviz rejects: `Error: <stdin>: syntax error in line 2 near ','`. ELK then throws
`GraphvizException: Graphviz error: Error: <stdin>: syntax error in line 2 near ','` plus a newline. The port keeps
the Java: `layout/flat-basic/layouter-neato-opts` and the fourth (root) call of `layout/hierarchy/layouter-neato-opts`
replay real Graphviz's stderr and expect that exception. The fix belongs to the ELK fork queue (ruling R2): knowvah/elk#62.

## 10. Evidence gap: #249 {#gap-249}

The fake `dot` stops reading at the first `'\n'` after the depth-0 `}` (D6's read rule), because the JVM never closes
the process's standard input. The serialized model already ends `}\n`, and the Java writes one more `'\n'`
(`GraphvizLayoutProvider.java:205`), so each of the 40 rows that call the runner records its request one byte short.
A draining probe on the oracle confirmed the JVM sends `}\n\n` (journal, T7 stop 6). No ref was re-recorded: the replay
asserts that every recorded request ends `}\n` and that the runner receives the recorded bytes plus `'\n'`, citing
both. #249 (`follow-up`) proposes a full capture and a re-record for the maintainer.

## 11. Graphviz end to end (#254) {#item-4}

**The adapter.** `packages/elk-graphviz` is a private workspace package, not published. Its `dotEngineRunner` is a
`GraphvizRunner` over `@knowvah/dot-engine`: `render(parse(dot), 'dot', { engine: command, yInvert: true })`, with the
engine's messages silenced for the call, as `-q` does. `@knowvah/elk-engine` keeps zero runtime dependencies (AD-17
point 3). The dependency is the exact npmjs tarball, not a version: the `@knowvah` scope of this repository resolves to
GitHub Packages, whose metadata drops `peerDependenciesMeta`, so npm would install dot-engine's optional peer `canvas`, a
native module.

**The suite.** `packages/elk-graphviz/test/end-to-end.test.ts` sends the recorded requests to dot-engine and compares the
answers with the fixtures. The bar, the known failures and their causes are in
[conformance.md](../conformance.md#graphviz-end-to-end).

**The pin.** `packages/elk-engine/tools/oracle/graphviz/VERSION` holds the Graphviz version of the oracle, 16.1.2, the one the
fixtures came from. It is not in `oracle-build.json`, so a new version makes no recorder cache go cold. `run.sh` and the
runner of the TS sweep refuse a `dot` of another version, with both versions in the message. To move the pin: install that
Graphviz, change the file, capture the fixtures again (section 12), then rerun both corpus sweeps.

## 12. Runbook {#runbook}

Prerequisites: a built oracle whose `oracle-build.json` records the `alg.graphviz.layouter` jar
(`tools/oracle/build.sh --record-only` after a `BUNDLES` change), `P2_BUNDLES` holding Xtext 2.36.0, and `node`,
`java` and `javac` on `PATH` (the recorder links them into its scratch `PATH` for the fake `dot`). Steps 2-4 need no
Graphviz; the fixture capture of step 5 needs `dot` on `PATH`.

Every step runs from the repository root.

1. **Replay**: `npx vitest run packages/elk-engine/src/alg/graphviz/layouter packages/elk-engine/test/melk/graphviz-options.test.ts`.
2. **Regenerate the layouter ref**:
   `packages/elk-engine/tools/vectors/graphviz-layouter-vectors.sh packages/elk-engine/test/golden/refs/java`
   (`ELK_VECTORS_CACHE=off` for a cold run). A differing rerun is a finding, never a ref to accept (AD-13).
3. **Regenerate the metadata ref**:
   `packages/elk-engine/tools/vectors/metadata-vectors.sh packages/elk-engine/test/golden/refs/java`
   ([melk-codegen.md § 6](melk-codegen.md#regenerating)).
4. **Check the refs**: `git diff --exit-code packages/elk-engine/test/golden/refs/`.
5. **Fixtures**: `packages/elk-engine/tools/vectors/graphviz-layouter-fixtures.sh` is the one-time capture from real
   Graphviz. Do not rerun it for a new Graphviz version; the fixtures are inputs (the directory's README). It captures
   into a scratch directory and replaces the fixtures only when the capture succeeds.
