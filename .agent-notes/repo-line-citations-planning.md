<!-- SPDX-License-Identifier: EPL-2.0 -->

# repo-line-citations: planning notes (2026-12-15, base `3f01d0f7`)

## Observation: baseline at planning

- **Context**: Planning #241 unattended.
- **Finding**: `npm run format:check`, `npm run typecheck` exit 0; `npm run complexity` prints no violation;
  `env $SWEEPS npm run coverage` exit 0, 98.93 / 97.14 / 98.67 / 98.97, 1,285 files and 53,427 tests passed (9 files,
  91 tests skipped). Oracle stamp names the pin and patches 0001-0004. `docs:build` and `codeql` not run.
- **Impact**: the executor's gate numbers compare against these.
- **Confidence**: High

## Observation: generated typedoc pages carry `X.ts:<n>`

- **Context**: Choosing the scan directories of the TypeScript citation test.
- **Finding**: `docs-site/reference/` (typedoc output of `npm run docs:api`, untracked) holds "Defined in" lines such as
  `ILayoutMetaDataProvider.ts:24`. A filesystem walk of `docs-site/` would read them after any docs build.
- **Impact**: keep `docs-site/` out of the scanned directories, or exclude `reference/` explicitly.
- **Confidence**: High

## Observation: VitePress include semantics (1.6.4)

- **Context**: Designing the include-range test.
- **Finding**: `processIncludes` in `node_modules/vitepress/dist/node/chunk-D3CUZ4fa.js`: `{a,b}` is 1-based inclusive,
  `{a,}` to the end, `{,b}` from 1; the path is relative to the page, `@/` to the source dir; a missing file leaves the
  directive in the page unexpanded and logs only under `DEBUG`. With a range, front matter is not stripped.
- **Impact**: a renamed include target fails silently in the build; the site test checks existence too.
- **Confidence**: High

## Observation: a coverage log shows a MODULE_NOT_FOUND stack

- **Context**: Reading the coverage log.
- **Finding**: the log starts with `Cannot find module …/ts-layout-silent-*/missing.mjs`: a test spawns a missing module
  on purpose. The run still ends `exit 0`.
- **Impact**: not a failure; check the last line.
- **Confidence**: High
