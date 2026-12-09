<!-- SPDX-License-Identifier: EPL-2.0 -->

# chore: move the engine into packages/elk-engine

## Summary

The repository becomes a private npm-workspaces root, and `@knowvah/elk-engine` moves, unchanged, into
`packages/elk-engine/`. Nothing a consumer sees changes: the package name, the 72 exports, the tarball file list and
the dist bytes are identical, and the `v<version>` tag line continues from `v1.1.2`. Every commit uses a non-releasing
type, so merging publishes nothing. This is PR 1 of 2; PR 2 adds `packages/elk-svg` beside the engine.

Decision record: [AD-18](https://github.com/knowvah/elk-engine/blob/chore/monorepo-layout/plans/elk-engine-skeleton/decisions.md) (D1-D9 in [decisions.md](https://github.com/knowvah/elk-engine/blob/chore/monorepo-layout/plans/monorepo-layout/decisions.md)); journal:
[decision-journal.md](https://github.com/knowvah/elk-engine/blob/chore/monorepo-layout/plans/monorepo-layout/decision-journal.md).

## What changed

- **Layout (D1, D6).** `src/`, `test/`, `tools/`, `package.json`, the tsconfigs, the vitest config and the README moved
  as renames (5,509 entries, history follows with `git log --follow`). `LICENSE` and `NOTICE.md` are copied into the
  package; a test keeps the copies byte-identical.
- **Root workspace (D4, D9).** The root `package.json` keeps every gate command name: the engine's gates delegate with
  `-w @knowvah/elk-engine`. The root vitest config owns coverage over `test.projects ['packages/*', 'docs-site']` at
  the same 90% thresholds. Docs-only devDependencies sit at the root, the engine's in the package. One lockfile; no
  resolved version changed.
- **External directories (D2).** `REPO_ROOT` (`tools/lib/repo-root.sh`, `tools/repo-root.ts`) resolves two levels
  above the package, so the AD-15 defaults (`../elk`, `../elk-oracle`, `../../eclipse-elk/elk-models`) resolve to the
  same directories. A fitness test forbids new package-anchored defaults.
- **docs-site tests (D3).** The site's tests and fixtures moved to `docs-site/test/` (their own vitest project).
- **Boundary paths (D7).** Executable and resolving paths that cross the package boundary are re-anchored: tests
  (vitest projects run with cwd at the repository root), docs-site copy scripts, snippet imports, Markdown links,
  `.gitignore`, `.prettierignore`, `.gitattributes` (keeps the `-text` protection of byte-meaningful vector inputs),
  CI. Prose `src/`, `test/`, `tools/` paths are package-relative and were not rewritten.
- **Release (D8).** `.releaserc.json` is in the package with an explicit `"tagFormat": "v${version}"`. In
  `release.yml` the semantic-release and GitHub Packages mirror steps run with `working-directory:
packages/elk-engine`. The file name, the `release` environment and the permissions are unchanged, so the npm
  trusted publisher needs no edit.
- **Docs.** Root README is a monorepo index; CLAUDE.md, CONTRIBUTING.md and PUBLISHING.md describe the layout,
  the D7 convention, and recovery if the first release from the new directory fails.

## Tarball proof

| Check                                       | Baseline (pre-move, `2459b0da`) | Branch tip    |
| ------------------------------------------- | ------------------------------- | ------------- |
| `npm pack --dry-run` files                  | 4,392                           | 4,392 (0 ± 0) |
| `dist/index.js` SHA-256                     | `af2685b9…`                     | identical     |
| `dist/index.d.ts` SHA-256                   | `1badddf7…`                     | identical     |
| semantic-release dry run, last release      | —                               | `v1.1.2`¹     |
| semantic-release dry run, releasable commit | —                               | none          |

¹ With `main` merged in (rehearsed in a scratch clone; the branch was cut before `v1.1.2`, so on its own it reports
`v1.1.1`). `main` merges into the branch without conflicts.

## Gates (branch tip, from the repository root)

| Gate                     | Result                                                                    |
| ------------------------ | ------------------------------------------------------------------------- |
| `npm run format:check`   | clean on tracked files                                                    |
| `npm run typecheck`      | 0                                                                         |
| `npm run complexity`     | 0                                                                         |
| `npm run coverage`       | 0: 1,260 files, 52,055 tests, 0 failed; 98.88 / 97.04 / 98.67 / 98.92 (baseline equal) |
| `npm run codeql`         | 0; `tools/codeql/accepted.json` byte-identical                            |
| `npm run docs:build`     | 0                                                                         |
| `npm run docs:linkcheck` | 0 (515 links)                                                             |
| `npm run publish:check`  | 0                                                                         |
| `npm run pack:smoke`     | 0 (the packed tarball lays out build-and-layout equal to the oracle, 1e-6) |
| Golden refs vs `main`    | rename-only                                                               |

## Before merging

- Merge `main` into this branch (it is behind by PR #202, which adds three root `overrides`; no conflicts).
- Land with a merge commit (per-task commits are referenced by the journal).

## After merging (hand-off)

- **Contributors:** run `npm ci` after pulling; every workspace installs into the one root `node_modules/`.
- **Local queue tooling** (untracked `.claude/`, not in this PR):
  - `.claude/issue-queue-custom/scripts/report.mjs:15,49`: `REFS_DIR = 'test/golden/refs/'` and its message →
    `packages/elk-engine/test/golden/refs/` (git-diff paths are repository-relative); the fixtures in
    `.claude/issue-queue-custom/tests/report.test.mjs` follow.
  - `.claude/settings.json` (and `settings.autonomous.json`) permission rules that name `tools/…` or `test/…` scripts
    (`bash tools/oracle/*`, `bash tools/vectors/*`, `npx tsx tools/corpus/*`, `test/corpus/fetch.sh`, …): prefix
    `packages/elk-engine/`, or run them from the package. The `npm run` rules keep working (names unchanged).
  - `.claude/mission-driver.sh`, `.claude/elk-queue/{driver.sh,policy.md,tools/*}`: no change found. Their `src/` and
    `test/` paths point into the ELK fork, and `.tools/` stays at the root.
- **Residual risk (D8):** the first releasable merge is the first production release from `packages/elk-engine`. Watch
  that Release run; recovery is in PUBLISHING.md ("Release from packages/elk-engine").
- **PR 2 starting point:** `feature/elk-svg-package` rebased on `main`; `packages/elk-svg` from
  `docs-site/.vitepress/theme/elkSvg.ts` and `docs-site/test/elk-svg.test.ts`; semantic-release-monorepo with the
  engine's explicit `tagFormat`; a docs-site playground page.

🤖 Generated with [Claude Code](https://claude.com/claude-code)
