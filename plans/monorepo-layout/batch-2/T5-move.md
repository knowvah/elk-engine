<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: move the engine into packages/elk-engine/

## Context

D2-D6, D9. After batch 1, every in-package path is relative to `ROOT`/`PACKAGE_ROOT` and every AD-15 default goes
through `REPO_ROOT`, so moving `src/`, `test/`, `tools/` together keeps the engine internally valid. This commit moves,
creates the workspace root, flips the two helpers, fixes the few paths that cross the package boundary, and proves the
tarball is byte-identical.

## Write-set

- `git mv src test tools package.json tsconfig.json tsconfig.build.json vitest.config.ts packages/elk-engine/`
- `git mv README.md packages/elk-engine/README.md` (D6); create a short root `README.md` placeholder (T7 writes it)
- Copy `LICENSE`, `NOTICE.md` into `packages/elk-engine/` (D6); add a byte-identity test to
  `packages/elk-engine/test/release/` (e.g. extend `pack-contents.test.ts` or a new `license-copies.test.ts`)
- `packages/elk-engine/package.json`: drop docs scripts and docs-only devDeps (D9); keep name, version
  `0.0.0-development`, `files`, `exports`, `publishConfig`, `repository` (add `"directory": "packages/elk-engine"`),
  `engines`, `volta`, `prepublishOnly`
- Create root `package.json`: `"private": true`, `"workspaces": ["packages/*"]`, scripts per D4, docs devDeps (D9),
  `volta`, `engines`, `overrides` (the vitepress→vite pin applies to docs)
- Create root `vitest.config.ts` (`test.projects: ['packages/*', 'docs-site']`, coverage owned here: include
  `packages/*/src/**`, `packages/elk-engine/tools/melk/**/*.ts`, exclude `**/*.test.ts`, thresholds 90×4, reporters as
  today); the engine's `vitest.config.ts` keeps alias, include, `testTimeout`, `setupFiles`; add
  `docs-site/vitest.config.ts` if a project needs its own file
- Create root `tsconfig.json` for `docs-site/test/**/*` (D4's root `tsc`)
- Flip `packages/elk-engine/tools/lib/repo-root.sh` to `REPO_ROOT="$(cd "$ROOT/../.." && pwd)"` and
  `tools/repo-root.ts` to `resolve(PACKAGE_ROOT, '../..')`
- Boundary paths: `docs-site/copy-goldens.mjs:43-45`, `docs-site/copy-reports.mjs` (repo-relative `test/corpus` link
  rewrite → `packages/elk-engine/test/corpus`, GitHub blob URL included), `packages/elk-engine/tools/typedoc/typedoc.json:4,7`
  (`out` → `../../../../docs-site/reference`), `tools/typedoc/package.json`, `tools/corpus/parity-report.ts`
  (`docs/parity-report.md` → via `REPO_ROOT`), engine tests reading root docs
  (`test/architecture/{elk-pin,math-call-sites}.fitness.test.ts`, `test/release/pack-contents.test.ts`,
  `tools/release/pack-contents.ts`, `test/vectors/java-program.test.ts`, `test/docs/elk-upgrade-runbook.test.ts`),
  `docs-site/test/*` (golden-ref and helper paths)
- `.prettierignore`, `.gitignore`: prefix engine paths with `packages/elk-engine/`; add `packages/*/dist`, `.codeql/`
  under the package
- `.github/workflows/ci.yml:29` typedoc lock path; any CI step not covered by root scripts
- `package-lock.json`: regenerate with `npm install` (no version changes: `git diff` of resolved versions must be
  empty apart from workspace entries)
- Added at execution (maintainer ruling 2026-12-09, journal): `.gitattributes` (engine paths of the `-text` rules);
  resolving Markdown links in `docs/conformance.md`, `docs/architecture/elk-upgrade.md` and the package `README.md`;
  `docs-site/guide/getting-started.md` (`<<<` snippet imports); `scripts/docs-i18n-status.mjs` (`MANIFEST_FILE`);
  in the package, paths re-anchored for vitest projects' repository-root cwd: `src/index.test.ts`,
  `src/alg/layered/LayeredLoopsVectors.test.ts`, `test/architecture/{coverage-gate,oracle-build}.test.ts`,
  `test/architecture/spdx-header.fitness.test.ts`, `tools/coverage-gate/run.sh`

## Read-set

- [decisions.md](../decisions.md) D2-D6, D9; T1 baseline files; T3/T4 interface contracts
- `package.json` (whole), `vitest.config.ts`, `tsconfig.json`, `tsconfig.build.json`
- Boundary refs at planning: `git grep -n -E "(docs-site|docs/|plans/|\.github|CLAUDE\.md|README\.md|NOTICE\.md|LICENSE|scripts/)" -- tools test ':!test/golden/refs' ':!*.md'`

## Steps

1. Move and create files as above; `npm install`; `git status` shows renames (`R`) for the moved trees.
2. Tarball: `npm run build -w @knowvah/elk-engine`; `npm pack --dry-run --json` from the package; compare the sorted
   file list with `baseline/pack-manifest.json` and `shasum -a 256` of both dist files with `baseline/dist-sha256.txt`.
   Any difference: stop 1.
3. Full gate block (README), including `codeql` (accepted.json unchanged, D5), `docs:build`, `docs:linkcheck`,
   `publish:check`, `pack:smoke`. Test totals equal T1's (stop 7).
4. AD-15: with no `ELK_*` set, `bash packages/elk-engine/tools/oracle/build.sh` resolves `../elk` and `../elk-oracle` to
   T3's journaled absolute paths (it is a no-op when the oracle is current; if it would rebuild, check only the path
   resolution and journal).
5. Commit: `chore: move the engine into packages/elk-engine`, with a body (why, D-refs, tarball proof).

## Acceptance criteria

- Given T1's baseline, when the package is built and packed, then the file list and both dist hashes match exactly.
- Given the root, when `npm run typecheck`, `coverage`, `complexity`, `codeql`, `format:check` run, then all are green
  with T1's test total, and `accepted.json` is unchanged.
- Given the root, when `npm run docs:build` and `docs:linkcheck` run, then both pass; goldens, reports and the API
  reference are generated.
- Given no `ELK_*` env vars, when `tools/oracle/build.sh` resolves its defaults, then they equal T3's absolute paths.
- Given `git log --follow packages/elk-engine/src/index.ts`, when run, then history continues through the rename.

## Observability / rollback

N/A — no new observable operations. Reversible: `git revert` of the merge restores the layout; nothing is published.
