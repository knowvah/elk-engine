<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: mission start, oracle record, sources

**Owner:** orchestrator. **Budget:** 30 min plus the detached rerun. **Commit:** `chore(graphviz): record the layouter
jar and vendor graphviz.melk`.

## Context

#178 items 2 and 3, and D7. The layouter jar is built but not recorded. `Graphviz.melk` is excluded from the 13
vendored sources. `XTEXT_CLIENT_BUNDLES` lists only `src/alg/graphviz/dot`. T2 to T7 need all three, and D2's runner
type is the interface contract for T4, T5 and T7.

## Write-set

`tools/oracle/build.sh` (`BUNDLES`), `tools/melk/sync-sources.sh` (`UPSTREAM_PATHS` and the header count),
`tools/melk/sources/Graphviz.melk` and `manifest.json` (by the script), `test/melk/sources.test.ts` (13 → 14, R1),
`test/architecture/module-boundaries.fitness.test.ts` (`XTEXT_CLIENT_BUNDLES`), the new
`src/alg/graphviz/layouter/GraphvizRunner.ts`, and the journal.

## Steps

1. Mission start (README steps 1-5).
2. Add `alg.graphviz.layouter` to `BUNDLES` after `alg.graphviz.dot`. Run `packages/elk-engine/tools/oracle/build.sh
   --record-only`. Journal the new record: 18 jars, the 17 earlier entries unchanged, patches unchanged. If it exits 2,
   that is stop 1.
3. Add `$PLUGINS.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/Graphviz.melk` to `UPSTREAM_PATHS`.
   Run `tools/melk/sync-sources.sh`, then `--check` (exit 0). Update `sources.test.ts` and the "13" in the script header.
   Journal the old and new count (R1). Search the repo for other "13 in-scope" assertions
   (`grep -rn "13 in-scope\|13 \.melk" packages/elk-engine/test packages/elk-engine/tools`): prose in `docs/` is T8's.
4. Add `'src/alg/graphviz/layouter'` to `XTEXT_CLIENT_BUNDLES`, with a comment citing `MANIFEST.MF:11`.
5. Write `GraphvizRunner.ts` exactly as D2 states. It needs the SPDX header, a TSDoc naming #177 and AD-17 point 2 and
   saying it has no Java counterpart, and no `@see` to a Java file.
6. Start the cold rerun (D7), detached under `nice -n 10`, into a scratch output dir. Run every `vc_run` script except
   `metadata-vectors.sh` (T2 reruns it). Use the list and the runner in `plans/vector-cache-key/decision-journal.md` T4
   rows: 27 scripts behind a load gate, plus `elkj` started separately with the runbook's
   `JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -Xmn3g -Xmx16g"`. Each script's log ends with `exit $?`. Journal the pids and
   log paths; T9 checks them.
7. `npx vitest run packages/elk-engine/test/melk/sources.test.ts packages/elk-engine/test/melk/sync-sources.test.ts
   packages/elk-engine/test/architecture` green; typecheck; prettier.

## Acceptance criteria

- Given `--record-only`, when it runs, then `oracle-build.json` lists 18 jars including
  `org.eclipse.elk.alg.graphviz.layouter`, and the commit and patches are unchanged.
- Given `sync-sources.sh --check`, when run, then it exits 0 with 14 files, and `sources.test.ts` passes.
- Given a file under `src/alg/graphviz/layouter` importing `src/xtext`, when the module-boundaries test runs, then it
  passes.

## Interface contracts

Output: `GraphvizRunner` (D2), consumed by T4 (generated constructors), T5 (`GraphvizTool`) and T7.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (revert; `--record-only` again
without the bundle restores the record).
