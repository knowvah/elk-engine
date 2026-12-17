<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: `LayoutDotExporter`; `GraphvizLayoutProvider` and registration

Serial: T7 needs T6's exporter. One subagent may run both in sequence, or the orchestrator may run them inline. The
common rules of [batch 2](../batch-2/overview.md#common-rules-include-in-every-subagent-prompt) apply.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-layout-dot-exporter.md) | `LayoutDotExporter`; the 55 mimic rows through the real class | subagent (`claude`, opus) | `src/alg/graphviz/layouter/LayoutDotExporter*.ts` + tests | T4 | [x] |
| [T7](T7-layout-provider.md) | `GraphvizLayoutProvider`; un-hold; replay `graphviz-layouter.json`; registration and absence; fitness | subagent (`claude`, opus) | `GraphvizLayoutProvider*.ts`, `tools/melk/config.ts`, regenerated `*Options.ts`, `test/melk/graphviz-options.test.ts`, `test/architecture/graphviz-unreachable.fitness.test.ts` | T3, T5, T6 | [x] |

## Batch gate

`npx vitest run packages/elk-engine/src/alg/graphviz packages/elk-engine/test/melk packages/elk-engine/test/architecture
packages/elk-engine/src/layout.test.ts packages/elk-engine/src/index.test.ts packages/elk-engine/src/core/data` green.
`git diff --exit-code <base> -- packages/elk-engine/src/index.ts packages/elk-engine/src/layout.ts packages/elk-engine/package.json`
empty. Typecheck, prettier and complexity clean.
