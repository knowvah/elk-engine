<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: generated metadata; `GraphvizTool` and `GraphvizException`

T4 and T5 run in parallel. Their write-sets are disjoint, and both import only T1's `GraphvizRunner.ts`. T4 holds
`GraphvizLayoutProvider` back through `PENDING_TYPES` until T7 ports it (D4).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T4](T4-graphviz-metadata.md) | Generator's injected-runner support; generated Graphviz metadata | subagent (`claude`, opus) | `tools/melk/{config,emit}.ts` (+ `model-*.ts` as needed), `test/melk/*`, six generated files | T1, T2 | [x] |
| [T5](T5-tool-and-exception.md) | `GraphvizException`, `GraphvizTool` with `GraphvizStream` | subagent (`claude`, opus) | `src/alg/graphviz/layouter/{GraphvizException,GraphvizTool}.ts` + tests | T1, T3 | [x] |

## Common rules (include in every subagent prompt)

- Read the task file and `plans/graphviz-layouter/decisions.md` (D1-D4, D9). The Java at the pin is the spec: port
  every branch, keep method boundaries and side-effect order, `@see` each ported symbol
  (`org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/<Name>.java`), and put the SPDX
  header on every file.
- Tests first (TDD). Expected values come from `graphviz-layouter.json`, `metadata.json` or the Java source, never from
  running the new code. Never edit a landed assertion (AD-13); counts follow R1 and are reported to the orchestrator.
- Generated files are written only by `npm run melk:generate`, never by hand.
- Limits: 500-line files, 30 NLOC and CCN 10 per function, 5 parameters (hook-enforced). Browser-safe `src/`: no Node
  built-ins, no module-level mutable `let`.
- Gates per task: own tests, `npm run typecheck`, `npx prettier --check <files>`, `npm run complexity` (read the
  report).
- Do not commit; do not run `gh`. Hand back: files written, test counts, any count you changed (old → new, reason),
  and any departure from the Java, one line each. Return only the structured result — no preamble, no trailing summary.

## Batch gate

`npx vitest run packages/elk-engine/test/melk packages/elk-engine/src/alg/graphviz packages/elk-engine/test/architecture`
green; every non-Graphviz freshness test unchanged and green; typecheck, prettier and complexity clean on the
combined tree.
