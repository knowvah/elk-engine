<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: mission start, oracle record, sources; JVM evidence (before any code)

T1 runs first (orchestrator, about 30 min). T2 and T3 then run in parallel: their write-sets are disjoint and both read
only T1's oracle record. No TypeScript under `src/` is written in this batch except T1's one-type contract file
(AD-13: expected values exist before the code).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-mission-start.md) | Oracle record, `Graphviz.melk` vendored, `XTEXT_CLIENT_BUNDLES`, runner type, cold rerun started | orchestrator | `tools/oracle/build.sh`, `tools/melk/sync-sources.sh`, `tools/melk/sources/{Graphviz.melk,manifest.json}`, `test/melk/sources.test.ts`, `test/architecture/module-boundaries.fitness.test.ts`, `src/alg/graphviz/layouter/GraphvizRunner.ts` | — | [x] |
| [T2](T2-metadata-vectors.md) | Metadata dump rows for the six Graphviz classes | subagent (`claude`, opus) | `tools/vectors/MetaDataVectors.java`, `metadata-vectors.sh` (if needed), `metadata.json` | T1 | [x] |
| [T3](T3-layouter-vectors.md) | Real-provider JVM recorder, fake `dot`, real Graphviz fixtures | subagent (`claude`, opus) | `tools/vectors/graphviz-layouter-*`, `GraphvizLayouterVectors*`, `graphviz-layouter.json`, `docs/architecture/elk-upgrade.md` | T1 | [x] |

## Common rules (include in every subagent prompt)

- Read the task file, `plans/graphviz-layouter/decisions.md` (D6, D7, D8) and the pattern recorders
  `tools/vectors/metadata-vectors.sh`, `tools/vectors/dot-vectors.sh` with `DotExportVectors.java` and
  `DotExportVectors/*.java`, and `tools/vectors/vector-cache.sh` (each program's inputs marker).
- Refs are written only by their script into `test/golden/refs/java`, never by hand. Each is deterministic: run twice
  and `cmp` before handing back. A new program stamps the pin as the landed recorders do (`-Delk.commit`, #214).
- Never write to `~/git/knowvah/elk`, `~/git/eclipse-elk/elk-models` or `~/git/knowvah/elk-oracle` except through
  `tools/oracle/` and `tools/vectors/` scripts. Never read OpenJDK source (AD-9); Xtext and EMF EPL source are allowed.
- Check `uptime` before each JVM run; wait while it is above 12; run under `nice -n 10`.
- Do not commit; the orchestrator commits. Do not run `gh`.
- Hand back: files written, row counts per ref, the `git diff --stat` of `test/golden/refs/`, and any surprise in ELK's
  behaviour, one line each. Return only the structured result — no preamble, no trailing summary.

## Batch gate

Each script twice → byte-identical outputs. `git diff --stat packages/elk-engine/test/golden/refs/` lists only
`metadata.json` (additions only, checked with `git diff -U0 | grep '^-[^-]'` empty) and the new
`graphviz-layouter.json`. `npx vitest run packages/elk-engine/test/architecture packages/elk-engine/test/melk
packages/elk-engine/test/docs` green. `npm run format:check` green.
