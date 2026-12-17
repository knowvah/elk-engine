<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: real-provider JVM recorder, fake `dot`, real Graphviz fixtures

**Owner:** subagent (`claude`, opus). **Budget:** 120 min. **Commit:** `test(graphviz): record the layouter against a
replaying dot`.

## Context

D6 items 2-4, D8. The real `GraphvizLayoutProvider` finds `dot` through `PATH` (the static `DEFAULT_LOCS` of
`GraphvizTool`). It runs `dot -q -y -K<cmd>`, writes the request and flushes it without closing stdin, and reads the
output through `GraphvizStream`. The planning probe (journal `plan` row) proved the classpath and the fake-`dot` route
on `flat-basic` and `hierarchy`. These rows are the spec for T5, T6 and T7, so no TS code exists yet.

## Write-set

Under `packages/elk-engine/`: `tools/vectors/graphviz-layouter-vectors.sh`, `tools/vectors/GraphvizLayouterVectors.java`
(+ `tools/vectors/GraphvizLayouterVectors/*.java` if needed), the fake `dot` it installs (e.g.
`tools/vectors/graphviz-fake-dot.mjs`), `tools/vectors/graphviz-layouter-fixtures.sh` (one-time fixture maker),
`tools/vectors/graphviz-layouter-output/` (fixtures + `README.md`), `tools/vectors/graphviz-layouter-scenarios/` (only
if new `.elkt` scenarios are needed), `test/golden/refs/java/graphviz-layouter.json` (by script). Also
`docs/architecture/elk-upgrade.md`: one row in the § 7 recorder table, because `test/docs/elk-upgrade-runbook.test.ts`
requires every `*-vectors.sh` to be named there.

## Read-set

`$ELK_SOURCE_DIR/plugins/org.eclipse.elk.alg.graphviz.layouter/src/.../{GraphvizLayoutProvider,GraphvizTool,LayoutDotExporter}.java`
at the pin; `tools/vectors/dot-vectors.sh`; `tools/vectors/DotExportVectors.java` and
`DotExportVectors/{DotExportVectorsProfiles,DotExportVectorsDumps}.java` (scenarios, profiles, graph dump `G`);
`tools/vectors/dot-graphviz-output/README.md`; `tools/vectors/vector-cache.sh` and
`test/architecture/vector-cache-inputs.fitness.test.ts` (inputs marker); `test/helpers/elkt-canon.ts`.

## Steps

1. **Script.** Model it on `dot-vectors.sh`: the oracle jars (18 after T1), the same `THIRD_PARTY` plus
   `org.eclipse.core.runtime` and `org.eclipse.osgi`, the `vc_run` cache with a declared inputs marker, and
   `-Delk.commit`. It creates a scratch dir holding an executable `dot` that `exec`s the fake with an absolute
   interpreter path. It starts the JVM with `PATH=<that dir>:/usr/bin:/bin` and the control directory in an env var.
2. **Fake `dot`.** It writes its argv and the request to the control dir. The request is read up to the closing `}` at
   depth 0 outside double-quoted strings (honour `\"`), plus the following `\n`. It does not wait for EOF. Then it acts
   on the mode the recorder wrote for the row: `replay <fixture>` (stdout = file), `stderr <file>` (stderr = file, empty
   stdout, exit 1), `empty` (no output, exit 0), `garbage <file>` (stdout = an unparsable file).
3. **Rows** (D6 item 4). For each `layouter-*` profile of `DotExportVectorsProfiles` and its scenarios, set the same
   options on the root as layout options. Set `org.eclipse.elk.algorithm` to the Graphviz id; for `COMMAND` set and no
   other options, use defaults. Run `new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor())` with
   `GraphvizMetaDataProvider` registered. Add the rows below:

   | Row | What it reaches |
   | --- | --------------- |
   | empty graph | the early return; no fake call |
   | `GraphvizLayoutProvider.initialize("INVALID")`, then `layout` | `IllegalArgumentException("Invalid Graphviz command.")` from `GraphvizTool` |
   | an uninitialized provider's `layout` | `IllegalStateException` |
   | `initialize("BOGUS")` | `IllegalArgumentException` from `Command.valueOf` |
   | `stderr`, `empty` and `garbage` modes, once each | the three `GraphvizException` texts |
   | `hierarchy.dot` | the `\`-newline join |
   | `INCLUDE_CHILDREN` with dot and with fdp | the HIERARCHY flag |
   | one `interactive` row | `TRANSFORM_NODE_LAYOUT` |
   | head and tail labels with `labelDistance` -1 and 2 | both `setEdgeLabels` arms |

   Record per row: id, scenario, options, the fake's argv, the exact request text, then the canonical graph after
   layout (the `G` form `DotExportVectors` uses) or `{ exception: class, message }`.
4. **Fixtures.** `graphviz-layouter-fixtures.sh` reruns the recorder in capture mode. Its fake forwards each request
   to the real `dot` (`command -v dot` outside the scrubbed `PATH`, so `/opt/homebrew/bin/dot`) and saves stdout to
   `graphviz-layouter-output/<row>.dot`, or stderr to `<row>.stderr` when Graphviz exits non-zero. Run it once. Write
   the README: Graphviz version (`dot -V`), date, platform, and that fixtures are inputs (copy the wording of
   `dot-graphviz-output/README.md`). A rejected request is stop 7: keep the row in `stderr` mode, journal it, and hand
   it back for the orchestrator's R2 filing.
5. Run the recorder twice into scratch dirs, `cmp`, then into `test/golden/refs/java`. Add the `elk-upgrade.md` row.
   `npx vitest run packages/elk-engine/test/docs packages/elk-engine/test/architecture` green.

## Acceptance criteria

- Given the five algorithms on `flat-basic`, when recorded, then each row's argv is `-q -y -K<alg>`, and its request
  ends in `}\n`, and the layout differs from the input positions.
- Given `hierarchy` with dot, when recorded, then edge5's point split across the `\`-newline is present in its section.
- Given the `stderr` mode with a text over 512 characters, when recorded, then the message is `Graphviz error: ` plus
  exactly the first 512 characters.
- Given two runs, when compared, then the ref is byte-identical.

## Interface contracts

Output: `graphviz-layouter.json` rows `{ id, scenario, options, argv, request, fixture: { mode, file },
result: G | { exception, message } }`. The final field names are the recorder's choice; they are documented in its
header comment and consumed by T7's replay and T6's spot checks.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (new files; one doc row).
