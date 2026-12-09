<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning observations — monorepo-layout (2026-12-04)

## Observation: repo-root computations are package-root computations

- **Context**: Measuring the blast radius of moving the engine into `packages/elk-engine/`.
- **Finding**: ~60 shell scripts set `ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"`, and TS tests use
  `join(import.meta.dirname, '../..')`. Every in-package use (`$ROOT/src`, `$ROOT/test`, `$ROOT/tools`) stays valid if
  `src/`, `test/`, `tools/` move together. Only the AD-15 defaults (`$ROOT/../elk`, `$ROOT/../elk-oracle`,
  `$ROOT/../../eclipse-elk/elk-models`, ~129 grep hits with comments) mean "repository root".
- **Impact**: Anchor AD-15 defaults on a separate `REPO_ROOT`; leave `ROOT` as the package root.
- **Confidence**: High

## Observation: tools/bundle-deps.ts REPO_ROOT has two meanings

- **Context**: Same scan.
- **Finding**: `tools/bundle-deps.ts:134-141` uses one `REPO_ROOT` to resolve `../elk` (repo-relative, AD-15) and
  `tools/oracle/ELK_COMMIT` (package-relative after the move).
- **Impact**: Split into `REPO_ROOT` and `PACKAGE_ROOT` before the move (T3).
- **Confidence**: High

## Observation: semantic-release sees every commit on main

- **Context**: Planning a second published package.
- **Finding**: `.releaserc.json` has no commit filtering; PRs land as merge commits (#187, #188), so every task commit
  is analysed. A `feat(elk-svg)` commit would release `@knowvah/elk-engine`.
- **Impact**: Mission commits use non-releasing types; PR 2 adds semantic-release-monorepo (path-based) and needs the
  engine's explicit `tagFormat: v${version}` to keep finding `v1.1.2`.
- **Confidence**: High

## Observation: format:check flags untracked local files

- **Context**: Planning baseline.
- **Finding**: `npm run format:check` (prettier over `.`) reports untracked files such as
  `.agent-notes/elk-fork-queue-2026-11.md` and planning scratch files, so it is red on a dirty tree while the committed
  tree is clean.
- **Impact**: Run prettier on the changed files, or on a clean checkout, when judging the gate.
- **Confidence**: High
