<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: docs-site tests move to docs-site/test/

## Context

D3: tests of the docs site belong with the docs site, which stays at the repo root. Moving them now (current layout)
keeps T5 to moves and flips. Engine doc-example tests (`test/docs/examples*`, the examples under `test/docs/examples/`)
and the ELK upgrade runbook test stay with the engine.

## Write-set

- `git mv` into `docs-site/test/`: `test/docs/{i18n-status,site-config,locale-complete,translation-lint,goldens-i18n,copy-reports,elk-svg}.test.ts`
  and `test/helpers/docs.ts` (→ `docs-site/test/helpers/docs.ts`)
- Fix relative imports in the moved files (e.g. `../../docs-site/.vitepress/theme/elkSvg.js` →
  `../.vitepress/theme/elkSvg.js`; `test/helpers/docs.ts:9,17`; golden refs read by `elk-svg.test.ts:7` via
  `../golden/refs/elk/` → the repo-relative path to `test/golden/refs/elk/`, which T5 re-anchors)
- `vitest.config.ts`: add `docs-site/test/**/*.test.ts` to `include`
- `tsconfig.json`: add `docs-site/test/**/*` to `include`
- The SPDX fitness test's `SCAN_DIRS` (`test/architecture/spdx-header.fitness.test.ts:17`) if the moved files would
  otherwise leave its scope: add `docs-site/test`

## Read-set

- The seven tests and `test/helpers/docs.ts` (imports only); `git grep -n "helpers/docs" -- test docs-site`
- `vitest.config.ts:14-15`, `tsconfig.json:17`

## Steps

1. Record per-file test counts: `npx vitest run test/docs --reporter=json --outputFile.json=$TMPDIR/t4-before.json`.
2. Move, fix imports, update configs.
3. `npx vitest run docs-site/test test/docs --reporter=json --outputFile.json=$TMPDIR/t4-after.json`; per-file counts
   equal (titles unchanged). `npm run typecheck`, prettier.
4. Commit: `test(docs-site): colocate docs-site tests with the site`.

## Acceptance criteria

- Given the moved tests, when run, then each file has the same test count and titles as before.
- Given `test/docs/`, when listed, then only engine doc-example and runbook tests remain.
- Given the SPDX fitness test, when run, then it covers `docs-site/test`.

## Interface contract (consumed by T5)

Docs-site tests live under `docs-site/test/**/*.test.ts`; T5's root vitest config names `docs-site` as a project
(with its own small `docs-site/vitest.config.ts` or an inline project), and its root `tsconfig.json` includes
`docs-site/test/**/*`.

## Observability / rollback

N/A — no new observable operations. Reversible.
