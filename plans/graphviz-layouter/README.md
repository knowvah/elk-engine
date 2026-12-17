<!-- SPDX-License-Identifier: EPL-2.0 -->

# graphviz-layouter: mission brief (issues #177 and #178, items 1-3)

## Objective

Port `alg.graphviz.layouter` ("ELK Layout Bridge for Graphviz") to `src/alg/graphviz/layouter/` with the runner seam of
#177's ruling. `GraphvizLayoutProvider` takes a synchronous `GraphvizRunner`, and the metadata generated from
`Graphviz.melk` passes it from `new GraphvizMetaDataProvider(runner)` down to each algorithm factory. Nothing registers
Graphviz by default, so without a runner its five algorithms are absent from the registry
([D0](decisions.md#d0-source-and-scope), [D4](decisions.md#d4-registration-only-with-a-runner)). The mission also does
#178 items 1-3: `Graphviz.melk` joins `tools/melk/sync-sources.sh` and the manifest, and `src/alg/graphviz/layouter`
joins `XTEXT_CLIENT_BUNDLES`. Evidence is recorded before the code (AD-13): new metadata dump rows, and a JVM recorder
that runs the real provider against a fake `dot` replaying real Graphviz fixtures
([D6](decisions.md#d6-evidence)).

Exit:

- Every Java file of the bundle is ported or omitted with a journaled reason ([D1](decisions.md#d1-port-map)).
- `metadata.json` gains only the six Graphviz provider keys. `graphviz-layouter.json` is new and replays green: request
  text byte-equal, command equal, layout at 1e-6, exceptions exact ([D8](decisions.md#d8-messages-and-the-d4-bar)). The
  55 `layouter-*` mimic rows also replay through the real `LayoutDotExporter` ([D10](decisions.md#d10-the-mimic-rows)).
- The default registry, `src/index.ts`, `src/layout.ts` and `package.json` are unchanged. A fitness test proves
  `src/index.ts` reaches nothing under `src/alg/graphviz/` ([D5](decisions.md#d5-no-public-entry-in-this-mission)).
- `docs/architecture/graphviz-layouter.md` is written and indexed: the runner contract, the registration call, and what
  to do when `Layout algorithm '…' not found` is raised. `melk-codegen.md`, `graphviz-dot.md` § 11, `inventory.md`,
  `port-map.md`, `conformance.md` and `elk-upgrade.md` are current.
- Queue gates 1-7 are green and journaled, gate 7 after the cold rerun of every recorder
  ([D7](decisions.md#d7-oracle-record-and-the-cold-rerun)). There is one squashed commit on the base.
  `plans/roadmap.md` gains `## Revision <date> (graphviz-layouter)`, and `.agent-notes/graphviz-layouter.md` is written.

**Not in this mission:**

- #178 item 4: the dot-engine adapter, the end-to-end suite with dot-engine's bar, and Graphviz in the oracle build.
- The public entry (export or subpath) and the user-facing docs-site page. Both wait on #247 (`needs-ruling`, filed at
  planning).
- Any change to `src/index.ts`, `src/layout.ts`, `package.json`, `docs-site/` or a landed ref value. Also out: an oracle
  patch, an `ELK_COMMIT` change, and any write to `~/git/knowvah/elk`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/graphviz-layouter-planning.md`. Then read `.agent-notes/graphviz-dot.md`,
   `.agent-notes/vector-cache-key.md` and `docs/architecture/graphviz-dot.md`. Run `gh issue view 177 --comments`,
   `gh issue view 178 --comments` and `gh issue view 247 --comments`. If #247 has a ruling by then, journal it; it does
   not change this mission's write-set (stop 11).
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/graphviz-layouter .agent-notes/graphviz-layouter-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add graphviz-layouter mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`8ab4cccc` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning,
   `builtAt` 2026-11-25T00:05:58Z). T1 then adds the layouter jar (D7).
5. Baseline: see the journal's `plan` rows. Rerun it only if the base sha differs from `8ab4cccc`.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

**Data model:** none persisted. **API contracts:** none. Nothing is exported, and the default registry is unchanged.
**Service dependencies:** none at runtime; the oracle records one more jar (no patch, no rebuild). **Files** (each owned
by one task):

| File | Action | Task |
| ---- | ------ | ---- |
| The journal, the README batch table | Modify | orchestrator (every task) |
| `tools/oracle/build.sh` (`BUNDLES`), `test/architecture/module-boundaries.fitness.test.ts` (`XTEXT_CLIENT_BUNDLES`), `tools/melk/sync-sources.sh`, `tools/melk/sources/{Graphviz.melk,manifest.json}`, `test/melk/sources.test.ts` (13 → 14, R1), `src/alg/graphviz/layouter/GraphvizRunner.ts` | Modify / Create | T1 |
| `tools/vectors/MetaDataVectors.java`, `tools/vectors/metadata-vectors.sh` (only if `THIRD_PARTY` needs a bundle), `test/golden/refs/java/metadata.json` (by script) | Modify | T2 |
| `tools/vectors/graphviz-layouter-vectors.sh`, `GraphvizLayouterVectors.java` (+ `GraphvizLayouterVectors/`), `tools/vectors/graphviz-layouter-output/` (fixtures, README), `tools/vectors/graphviz-layouter-fixtures.sh` (one-time fixture maker), `test/golden/refs/java/graphviz-layouter.json` (by script), `docs/architecture/elk-upgrade.md` (recorder row) | Create / Modify | T3 |
| `tools/melk/config.ts`, `tools/melk/emit.ts` (and any `tools/melk/model-*.ts` the new bundle needs), `test/melk/emit.test.ts`, `test/melk/graphviz-options.test.ts`, generated `src/alg/graphviz/layouter/{GraphvizMetaDataProvider,DotOptions,NeatoOptions,FdpOptions,TwopiOptions,CircoOptions}.ts` | Modify / Create | T4 |
| `src/alg/graphviz/layouter/{GraphvizException,GraphvizTool}.ts` with tests | Create | T5 |
| `src/alg/graphviz/layouter/LayoutDotExporter.ts` (+ siblings), `LayoutDotExporter.test.ts`, `LayoutDotExporter.replay.test.ts` | Create | T6 |
| `src/alg/graphviz/layouter/GraphvizLayoutProvider.ts` with `.test.ts` and `.replay.test.ts`, `tools/melk/config.ts` (`PENDING_TYPES` entry removed), the regenerated `*Options.ts`, `test/architecture/graphviz-unreachable.fitness.test.ts` | Create / Modify | T7 |
| `docs/architecture/graphviz-layouter.md` (new), `overview.md`, `melk-codegen.md`, `graphviz-dot.md` § 11, `inventory.md`, `port-map.md`, `docs/conformance.md` | Create / Modify | T8 |
| `plans/roadmap.md` (appended section), `.agent-notes/graphviz-layouter.md`, `tools/codeql/accepted.json` (only per gate 6) | Modify / Create | T9 |

There is no new package, env var or database change.

## Quality gates

After each task, run its own tests, `npm run typecheck`, `npx prettier --check <changed files>` and `npm run complexity`
(read the report, not the exit code). After T4 and T7, also run `npx vitest run packages/elk-engine/test/melk`: every
landed freshness test must pass with the other bundles byte-identical. After T2 and T3, run
`git diff --stat packages/elk-engine/test/golden/refs/`: only `metadata.json` (additions) and `graphviz-layouter.json`.
T9 runs queue gates 1-7. Before a JVM run, check `uptime`; wait while it is above 12, and run under `nice -n 10`. Start
the cold rerun and the coverage run detached with `nohup ... ; echo "exit $?"`, and poll for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 4 (a JVM row the fake `dot` cannot drive)
and stop 7 (`start = random-1`, R2).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Mission start, oracle record, sources; JVM evidence (before any code) | T1, T2, T3 | — | [x] |
| [2](batch-2/overview.md) | Generated metadata; `GraphvizTool` and `GraphvizException` | T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | `LayoutDotExporter`; `GraphvizLayoutProvider` and registration | T6, T7 | 2 | [x] |
| [4](batch-4/overview.md) | Docs; close-out and squash | T8, T9 | 3 | [x] |

## Execution model

Recommended executor: `fable`.

- The orchestrator owns T1, T8 and T9, every commit, every `gh` call, `plans/` and `.agent-notes/`.
- T2 ∥ T3 and T4 ∥ T5 have disjoint write-sets. Run each pair as parallel subagents (`claude`, opus, with the Opus scope
  compensation of `~/.claude/rules/model-routing.md`, plus the reminder that ported source is not ambiguous scope).
  Prompt each with its task file and its batch's common rules. If a headless session forces them into the foreground,
  run them in task order. T6 → T7 run serially.
- Track each budget from the subagent's spawn time, and check in at least every 9 minutes.
- Commit after each task with `git -c commit.gpgsign=false commit -F <file>`, subject `<type>(graphviz): <desc>`. T9
  squashes the commits.

**Time:** about 7-9 h of work. The cold recorder rerun (about 4 h) runs detached from T1 alongside. T1 takes 30 min.
T2 takes 30 min and T3 120 min, side by side. T4 takes 90 min, T5 45 min. T6 takes 60 min, T7 90 min. T8 takes 60 min.
T9 takes 60 min plus the wait for the cold rerun.

## Landing

1. Tag the tip `graphviz-layouter/pre-squash`.
2. Run `git reset --soft <base>`, then one `git -c commit.gpgsign=false commit -F <file>` with the message of T9. The
   footer has `Refs: #177` and `Refs: #178`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md) holds D0-D10, the auto-confirmed record and operational readiness.
- [stop-conditions.md](stop-conditions.md), [diagrams/component-map.md](diagrams/component-map.md) and
  [diagrams/data-flow.md](diagrams/data-flow.md).
- Spec: `$ELK_SOURCE_DIR/plugins/org.eclipse.elk.alg.graphviz.layouter/src/` at the pin. The generated Java metadata is
  in `~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.alg.graphviz.layouter/src-gen/`.
- Precedent: `plans/graphviz-dot/` (D5 internal entry, D6 recorders, D8 jar record), `tools/vectors/DotExportVectors*`,
  `tools/vectors/dot-graphviz-output/README.md`, and `test/helpers/dot-layout-mimic.ts`.

## Mission summary (2026-12-16)

Completed 2026-12-16: 9 of 9 tasks. No halt and no blocked task. Two stops fired and were resolved inside the mission:
stop 7 (R2, knowvah/elk#62) and stop 6 (the fake's read rule, #249). The write-set grew where the work needed it, each
time journaled.

- **Result.** `alg.graphviz.layouter` is ported to `src/alg/graphviz/layouter/` with the #177 runner seam, and is exact
  against the JVM on everything recorded: the 47 rows of the new `graphviz-layouter.json` (request, command, layout at
  1e-6, exceptions) and the 55 `layouter-*` rows of `graphviz-dot-export.json` through the real `LayoutDotExporter`.
  `metadata.json` gained only the six Graphviz provider keys. Nothing is exported (D5, #247).
- **Not as planned.**
  - Vendoring `Graphviz.melk` (T1) breaks `test/melk` until the generator knows its types, so T2 and T4 ran as one
    serial subagent beside T3, and the batch-1 gate was taken after T4.
  - D6's fake read rule drops the `'\n'` the JVM writes after the model (`GraphvizLayoutProvider.java:205`). The ref was
    not re-recorded: the replay asserts the extra byte from the Java source, confirmed by an oracle probe; the recorder
    header now states the rule; #249 asks for a full capture (T7 `stop 6`).
  - `Cleanup` was omitted, not kept as a no-op (T5). `tools/melk/emit.ts` was split (`emit-common.ts`) for the 500-line
    hook (T4). Landed helpers gained small seams: `test/helpers/dot-export-rows.ts` (an exporter factory, T6) and
    `test/helpers/import-graph.ts` (T7). Fitness inventories followed R1 (exception hierarchy, stamping recorders,
    whole programs).
  - `tools/oracle/run.sh` cannot run Graphviz, so the R2 repro used a probe on the recorder's classpath.
  - T8 was delegated to a subagent; the orchestrator also fixed two sentences of `graphviz-dot.md` this mission made
    stale.
- **Decisions.** D0-D10 as planned, D6's read rule corrected in the test and the recorder header (not the ref).
- **Gates.** Queue gates 1-7 green on the final tree, after the cold rerun of every recorder (journal `T9` rows).
- **Follow-ups.** #247 (public entry and user page, `needs-ruling`), #249 (full request capture), knowvah/elk#62, and
  #178 item 4 (waits on knowvah/dot-engine#220).
