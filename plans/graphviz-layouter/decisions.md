<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: graphviz-layouter (issues #177 and #178, items 1-3)

These are locked for this mission. A contradiction found during execution is stop 6
([stop-conditions.md](stop-conditions.md)). Paths are under `packages/elk-engine/` unless they start with `docs/`,
`plans/` or `~`.

| ID | Decision |
| -- | -------- |
| [D0](#d0-source-and-scope) | #177's ruling plus #178 items 1-3; #178 item 4 and the public entry are out |
| [D1](#d1-port-map) | Java file → TS file, or omitted with a reason |
| [D2](#d2-the-runner-contract) | `GraphvizRunner = (dot: string, command: string) => string`; a throw becomes `GraphvizException("Graphviz error: …")` |
| [D3](#d3-graphviztool-without-a-process) | `GraphvizTool` keeps its constructor check and `GraphvizStream`; the process code goes |
| [D4](#d4-registration-only-with-a-runner) | Generated metadata takes the runner through its constructors; nothing registers it by default |
| [D5](#d5-no-public-entry-in-this-mission) | Nothing is exported; the entry point is a `needs-ruling` question filed at planning |
| [D6](#d6-evidence) | Metadata dump rows, a JVM recorder that runs the real provider against a fake `dot`, real Graphviz fixtures |
| [D7](#d7-oracle-record-and-the-cold-rerun) | `--record-only` adds the layouter jar; every recorder reruns cold (accepted cost) |
| [D8](#d8-messages-and-the-d4-bar) | Exception classes and messages compare exactly |
| [D9](#d9-debug-mode-and-the-eclipse-paths) | Debug files, preferences and `Platform.isRunning()` are omitted, journaled |
| [D10](#d10-the-mimic-rows) | The 39 + 16 mimic rows also replay through the real `LayoutDotExporter`; the mimic stays |

## D0: source and scope

- **#177 ruling (maintainer, on the issue):** (1) option 1: `GraphvizLayoutProvider` takes the runner, and the
  generated metadata provider gets its factory from a registration that closes over it; (2) Graphviz is registered
  only when a runner is supplied; (3) without a runner the algorithms are absent from the registry, with documentation
  that says what to do when the resulting error is raised.
- **#178 ruling (2026-12-15):** items 1-3 in this mission: port `alg.graphviz.layouter`; add `Graphviz.melk` to
  `tools/melk/sync-sources.sh` and the manifest and generate its metadata; add `src/alg/graphviz/layouter` to
  `XTEXT_CLIENT_BUNDLES`. Item 4 is out: the dot-engine adapter, the end-to-end suite with dot-engine's bar, and pinning
  Graphviz in the oracle build. It waits for knowvah/dot-engine#220.
- **Out as well:** any change to `src/index.ts`, `src/layout.ts`, `package.json` `exports` or `docs-site/` (D5). The
  same holds for any landed ref value, oracle patch, `ELK_COMMIT` change or write to `~/git/knowvah/elk`.

Neither issue is `queue:umbrella`. The squash footer is `Refs: #177` and `Refs: #178`.

## D1: port map

Spec: `$ELK_SOURCE_DIR/plugins/org.eclipse.elk.alg.graphviz.layouter/` at the pin. `git log 8bca22f4..HEAD` over it,
over `alg.graphviz.dot` and over `core/.../core/data` is empty at planning.

| Java (`src/org/eclipse/elk/alg/graphviz/layouter/`) | TS (`src/alg/graphviz/layouter/`) | Task |
| ----- | ----- | ---- |
| `Graphviz.melk` | generated `GraphvizMetaDataProvider.ts`, `DotOptions.ts`, `NeatoOptions.ts`, `FdpOptions.ts`, `TwopiOptions.ts`, `CircoOptions.ts` | T4 |
| — (port-local, the D2 contract) | `GraphvizRunner.ts` | T1 |
| `GraphvizException.java` | `GraphvizException.ts` (extends `RuntimeException`, AD-16; both constructors) | T5 |
| `GraphvizTool.java` | `GraphvizTool.ts` (D3) | T5 |
| `LayoutDotExporter.java` | `LayoutDotExporter.ts`, plus sibling files if the 500-line or function limits force a split | T6 |
| `GraphvizLayoutProvider.java` | `GraphvizLayoutProvider.ts` | T7 |
| `GraphvizLayouterPlugin.java`, `EclipseRuntimeDetector.java`, `preferences/*` (4 files) | omitted: OSGi activator, Eclipse runtime and preference UI (out of scope, like `core.service`) | — |
| `util/ForkedOutputStream.java`, `util/ForwardingInputStream.java` | omitted: the debug-mode tees only (D9) | — |
| `META-INF/services/…ILayoutMetaDataProvider` | none: registration is explicit (D4) | — |

The ELK tree has no JUnit test for either Graphviz bundle (`git ls-tree -r 8bca22f4` shows none), so there is no suite
to port.

## D2: the runner contract

```ts
/** Runs Graphviz as `dot -q -y -K<command>` (default output format) on `dot` and returns its standard output. */
export type GraphvizRunner = (dot: string, command: string) => string;
```

- `dot` is exactly what `writeDotGraph` sends to the process: `GraphvizDot.serialize(model)` (unformatted, no
  validation) followed by one `'\n'`.
- `command` is `Command.toString()` (`dot`, `neato`, `fdp`, `twopi`, `circo`), the `-K` value of
  `GraphvizTool.initialize`.
- It is synchronous, because ELK's `layout(ElkNode, IElkProgressMonitor)` is. `@knowvah/dot-engine` renders
  synchronously (#177).
- **Failure.** A runner reports a Graphviz failure by throwing. `GraphvizTool` catches the throw and rethrows
  `new GraphvizException("Graphviz error: " + text, cause)`. `text` is the first 512 characters of the thrown error's
  message (`MAX_ERROR_OUTPUT`). This mirrors `GraphvizTool.cleanup(Cleanup.ERROR)`, which reads up to 512 characters of
  the process's error stream into that message. An empty message falls through to `readDotGraph`'s checks, as an empty
  error stream does in Java. A runner that returns `""` reaches `"No output from the Graphviz process. …"`, as in Java.
- **Rejected.** (a) Propagating the throw unchanged: callers would lose the Java's `GraphvizException` for Graphviz-side
  failures, and the JVM's `Graphviz error: …` rows could not be compared. (b) A richer runner result
  (`{ stdout, stderr, exitValue }`) to port `exitValueError`: it adds API surface that #177 did not propose, and a
  synchronous JS runner has no separate exit-value channel worth mirroring. (c) An argument list instead of `command`:
  `-q -y` are fixed in the Java (`ARG_NOWARNINGS`, `ARG_INVERTYAXIS`), so only `-K` varies.

## D3: GraphvizTool without a process

AD-17 point 2 replaces the process with the runner. `GraphvizTool.ts` keeps:

- `constructor(command, runner)`. It throws `IllegalArgumentException("Invalid Graphviz command.")` for
  `Command.INVALID`.
- A method that hands the DOT text to the runner and returns the output, after it has gone through `GraphvizStream`.
  This replaces `input()`/`output()` and their stream pairing.
- `GraphvizStream` is ported char for char over a string-backed reader: brace depth, `finished`, the one-char `buf`,
  and the escaped line breaks it drops (`\` + `\n`, `\` + `\r`, `\` + `\r\n`). That last part is load-bearing:
  `tools/vectors/dot-graphviz-output/hierarchy.dot.dot` has `\`-newline continuations in `pos` values. Joining them is
  what lets the real provider keep the point that `DotExporter.transferLayout` alone drops. The probe journaled at
  planning shows this on the JVM. `available()` on a string reader is "characters left".
- `Cleanup` and `cleanup(...)` stay only if `GraphvizLayoutProvider`'s call sites need a no-op to keep their order.
  The executor decides and journals it (push-forward).

Omitted, journaled: `Process`, `Watchdog`, `nextJob`, the timeouts (`PROCESS_DEF_TIMEOUT`, `PROCESS_MIN_TIMEOUT`,
`PROC_ERROR_TIME`), `DEFAULT_LOCS` and its static PATH scan, `getDotExecutable`, `handleExecPath`, `PREF_*`, and
`exitValueError`. The runner owns process, path and timeout (D2).

## D4: registration only with a runner

- `tools/melk/config.ts` gains one table, keyed by the fully qualified metadata class
  `org.eclipse.elk.alg.graphviz.layouter.GraphvizMetaDataProvider`. It names a constructor parameter
  (`runner: GraphvizRunner`, imported from `./GraphvizRunner.js`). For a bundle in that table, `tools/melk/emit.ts`
  emits:
  - `GraphvizMetaDataProvider` with `constructor(runner)`; `apply` calls `new DotOptions(this.runner).apply(registry)`
    and its siblings;
  - each `*Options` with `constructor(runner)` and `.providerFactory(new DotFactory(this.runner))`;
  - each `*Factory` with `constructor(runner)`, and `create()` doing
    `const provider = new GraphvizLayoutProvider(this.runner); provider.initialize('DOT'); return provider;`.

  Every other bundle's output is byte-identical; the freshness tests prove it.
- `src/layout.ts` `allProviders()`, `LayoutMetaDataService.getInstance()` and `src/index.ts` are unchanged. A
  caller with a runner registers through the existing
  `LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner))`.
- Without that call, `org.eclipse.elk.graphviz.*` is not in the registry. A graph that asks for it fails in
  `LayoutAlgorithmResolver` with `UnsupportedConfigurationException("Layout algorithm '<id>' not found for …")`, as
  the JVM does without the provider. The documentation of ruling (3) names that message and the registration call
  (T8).
- While `GraphvizLayoutProvider` is unported (T4 to T6), it is held back through `PENDING_TYPES` (C1,
  `docs/architecture/melk-codegen.md` § 3). T7 removes the entry and regenerates.
- **Rejected.** (a) A hand-written `GraphvizMetaDataProvider`: AD-12 generates metadata, and #178 item 2 asks for it.
  (b) Post-processing the generated file: generated files are written only by the script. (c) A module-level runner
  slot: AD-8 forbids module-level mutable state.

## D5: no public entry in this mission

The ruling says how the runner is injected. It does not say where a consumer imports `GraphvizMetaDataProvider` and
`GraphvizRunner` from. `src/index.ts` is frozen at 72 exports (AD-14, `docs/architecture/public-api.md`, checked by
`src/index.test.ts`), and 1.2.3 is published. A new export or a subpath entry (`@knowvah/elk-engine/graphviz`, which
needs esbuild code splitting so the `LayoutMetaDataService` singleton is shared) cannot be withdrawn once published.
Both are the maintainer's call.

So the mission ports everything internally, as graphviz-dot D5 did. Planning files that one question as
`needs-ruling`. The user-facing page of ruling (3) waits on its answer; T8 writes the architecture doc and the TSDoc.
A fitness test pins the ruling's size intent: no module reachable from `src/index.ts` lies under `src/alg/graphviz/`.

**Rejected.** (a) Adding the exports now: irreversible on publish, and the ruling did not name it. (b) Parking the
whole mission: only the entry point waits on a person (unattended rules: plan the rest).

## D6: evidence

All refs are recorded before the code that replays them (AD-13).

1. **Metadata (T2).** `tools/vectors/MetaDataVectors.java` `PROVIDERS` gains the six Graphviz classes. Its classpath
   is every oracle jar, so it sees the layouter jar after T1. `metadata.json` is regenerated by
   `tools/vectors/metadata-vectors.sh`. The diff may only add the six `providers` keys; `service` and every other key
   stay byte-identical, because the parentless loader of `service()` sees no services file. That is R1 evidence,
   journaled. If class init needs more of the p2 cache, the needed bundles join `THIRD_PARTY`.
2. **Layouter (T3).** New: `tools/vectors/graphviz-layouter-vectors.sh` and `tools/vectors/GraphvizLayouterVectors.java`
   (plus a `GraphvizLayouterVectors/` directory if the 500-line limit needs it). They write
   `test/golden/refs/java/graphviz-layouter.json`. The recorder runs the real `RecursiveGraphLayoutEngine` on graphs
   whose root sets `org.eclipse.elk.algorithm` to a Graphviz id. `GraphvizMetaDataProvider` is registered, so the
   per-algorithm defaults apply. `PATH` starts with a fake `dot` that the script creates under `$TMPDIR`. It records its
   arguments and the request on stdin, then prints the fixture the recorder names for that row. The fake must end its
   read at the request's closing `}` at depth 0, outside quoted strings, plus the following `\n`: the JVM never closes
   stdin. The planning probe hung on a read to EOF and ended in "No output…" after the watchdog. Error rows use fake
   modes: stderr plus exit 1, empty stdout, unparsable stdout, and stdout with no graph.
3. **Fixtures (T3).** New: `tools/vectors/graphviz-layouter-output/<row>.dot` with a README, the way
   `dot-graphviz-output/` does it. They are made once by running the local real Graphviz (`dot -q -y -K<cmd>`, 16.1.2
   at planning) on the request the JVM recorded for that row. After that they are inputs, and the Graphviz version
   enters no comparison. A row whose request real Graphviz rejects keeps Graphviz's stderr as its fixture, and the
   error mode replays it. `export/flat-basic/layouter-neato-opts` (`start = random-1`) is expected to be one; if it
   is, file it to the fork queue under R2 (stop 7).
4. **Rows.** Mirror the `layouter-*` profiles of `tools/vectors/DotExportVectors/DotExportVectorsProfiles.java` as
   layout options on the root, over the `dot-export-scenarios/*.elkt` scenarios. That covers each of the five
   algorithms and every `setGraphAttributes` arm: direction, `iterationsFactor` below and above 1, compound, randomSeed
   null, 0, negative and positive, epsilon, neato model, maxiter, overlap mode, pack, the three spline modes,
   concentrate, and head/tail label distance and angle. Add the provider's own arms: an empty graph (no runner call),
   `initialize` with `INVALID` and with an unknown name, and the four error modes. Each row records the request text,
   the `-K` argument, the resulting graph (`test/helpers/elkt-canon.ts` `canonGraph` form, as `graphviz-dot-export.json`
   uses), or the exception class and message.
5. **TS replay (T7).** `GraphvizLayoutProvider.replay.test.ts` runs every row through the port with a runner that
   returns the row's fixture, or throws its stderr. It asserts: request text byte-equal; command equal; graph equal at
   1e-6 with exact ids, counts, sections and bend-point counts (AD-4); and exception class and message exact (D8).

## D7: oracle record and the cold rerun

The layouter jar exists in `~/git/knowvah/elk-oracle` from the same reactor run as the recorded jars (Nov 20 23:47,
like `alg.graphviz.dot`). T1 adds `alg.graphviz.layouter` to `tools/oracle/build.sh` `BUNDLES` and runs
`build.sh --record-only`. That needs the worktree clean apart from `OUTPUT_FILTER`; it was clean at planning (#216's 46
`.project` files are restored). Recording the jar changes every recorder's salt, so every `vc_run` script records cold
on its next run. That is about 4 h, dominated by `elkj`. The maintainer accepted the cost on #183. T1 starts the cold
rerun of every unchanged recorder detached, and T9 checks gate 7 against the base.

## D8: messages and the D4 bar

Exception class and message are frozen values (AD-4: non-numeric values match exactly). `readDotGraph`'s
`"Errors in Graphviz output:"` text holds Xtext diagnostics (`line: message`). The port's DOT syntax messages matched
the JVM on all 31 error rows of `graphviz-dot-parse.json` at planning, so the replay asserts them exactly. If a row
differs only in the wording of an Xtext syntax message, it falls under graphviz-dot D4, the landed bar for those
messages (presence and line). The prefix, the diagnostic count and every line number stay exact. Journal it, with the
row. This is not a loosening: it is the bar that governs those strings, chosen before the code.

## D9: debug mode and the Eclipse paths

- `CoreOptions.DEBUG_MODE` stays a supported option, as the metadata says. The debug tees (`ForkedOutputStream`,
  `ForwardingInputStream`, files under `~/tmp/graphviz`, the `System.out` fallback), `serialCallNo`, `myCallNo` and
  `debugFileBase` are omitted. `src/` is browser-safe, AD-8 forbids the module-level counter, and none of them affects
  the layout.
- `Platform.isRunning()` is always false outside Eclipse, so `reuseProcess` is false and the Java calls
  `cleanup(Cleanup.STOP)`. With no process, the preference read and the cleanup mode have no effect (D3).
- `getInjector()` and `DotResourceSetProvider` become `GraphvizDot.load` and `GraphvizDot.serialize` (graphviz-dot D5).
  `resource.getErrors()` becomes `DotLoadResult.errors`, and `getRootASTElement()` becomes `model`.
- `progressMonitor.begin("Graphviz layout (" + command + ")", 2)`, the two `subTask(1)` calls ("Serialize model",
  "Parse output") and every `done()` keep their order. The `finally` keeps `done()` on the exception paths.

## D10: the mimic rows

`test/helpers/dot-layout-mimic.ts` and the recorder's `DotExportVectorsMimic.java` stay as they are. T6 adds
`LayoutDotExporter.replay.test.ts`, which replays the 39 `transform` and 16 `transferLayout` `layouter-*` rows of
`graphviz-dot-export.json` through the real `LayoutDotExporter`. The mimic re-declares the `Graphviz.melk` ids with
their global defaults, and the real class reads the generated properties with the same defaults, so every row must
match unchanged. A row that does not is a discrepancy (diagnosis mode), not a ref change.

## Auto-confirmed (unattended)

Every decision above was the recommendation, taken under `--unattended` (plan-mission, 2026-12-16):

- D2 over (a), (b) and (c), for the reasons in D2. Evidence: `GraphvizTool.java:346-418` (`MAX_ERROR_OUTPUT`, `cleanup`)
  and `GraphvizLayoutProvider.java:233-293` (`readDotGraph`) at the pin.
- D4 over a hand-written provider or post-processing. Evidence: `docs/architecture/melk-codegen.md` § 1-3, and the
  generated `DotOptions$DotFactory` in `~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.alg.graphviz.layouter/src-gen/`.
- D5 over exporting now or parking. Evidence: `docs/architecture/public-api.md:7-16` and `:201`; npm reports 1.2.3.
- D6 over pinning Graphviz in the oracle, which #178 item 4 excludes. Evidence: the planning probe (journal `plan`
  row). On the oracle jars plus `org.eclipse.core.runtime` and `org.eclipse.osgi`, the real provider laid out
  `flat-basic` and `hierarchy` through a fake `dot`, with arguments `-q -y -Kdot`.
- D7 over keeping the jar out of the record (#178: "records against the real class once the layouter jar is in the
  oracle record"). Evidence: memory and #183 (cold cost accepted).

## Operational readiness

- **Observability:** none. It is a library with no service, endpoint or job. The progress monitor's task names are the
  only trace, and they are ported verbatim.
- **Rollback:** Reversible. Nothing is exported and the default registry is unchanged, so `git revert` of the squash
  restores the tree. Refs are only added: `graphviz-layouter.json`, plus six provider keys in `metadata.json`.
- **Scale:** each layout is one synchronous runner call. Cost is the runner's; there is no new bottleneck in the port.
- **Failure modes:** (1) a runner that throws → `GraphvizException("Graphviz error: …")`; (2) a runner that returns
  nothing or garbage → `"No output…"` or `"Errors in Graphviz output: …"`; (3) no runner registered →
  `UnsupportedConfigurationException` from the resolver. T8 documents all three.
- **Backwards compatibility:** no API, schema or JSON change. `metadata.json` gains keys; no consumer iterates all of
  them (`test/melk/helpers.ts` looks them up by class).
