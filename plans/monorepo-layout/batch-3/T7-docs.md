<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: documentation for the new layout

## Context

D6, D7. Readers (and Claude sessions, via CLAUDE.md) must find the engine under `packages/elk-engine/` and know that
`src/…` in prose is package-relative. Only executable or resolving paths change; prose paths stay (D7).

## Write-set

- `README.md` (root): short monorepo index — what the repo is, the package table (`packages/elk-engine` →
  `@knowvah/elk-engine`, link to its README and npm), docs site link, contributing link, license. PR 2 adds elk-svg.
- `CLAUDE.md`: Layout & Naming (packages, `src/` mirrors Java packages inside `packages/elk-engine/`), D7's prose
  convention, gate commands (unchanged names, run from the root), External Directories (defaults relative to the repo
  root through `REPO_ROOT`, AD-18), Boundaries (browser-safe `packages/elk-engine/src/`), the `tools/oracle/` paths it
  names. Keep it under 200 lines.
- `docs/architecture/overview.md`: the layout section and any executable path.
- `CONTRIBUTING.md`: layout, `npm ci` after pulling (workspace `node_modules`), where tests and tools live; relative
  links that resolve (`../../tools/…` style links found at planning).
- `PUBLISHING.md`: paths outside T6's section (`npm run publish:check` and friends are unchanged root scripts).

## Read-set

- `CLAUDE.md` (whole), `README.md` (now `packages/elk-engine/README.md`), `CONTRIBUTING.md`, `PUBLISHING.md`,
  `docs/architecture/overview.md` (layout parts); `git grep -n -E "\]\((\.\./)+(src|test|tools)/" -- docs CONTRIBUTING.md`

## Steps

1. Edit. Links that resolve on GitHub must still resolve (`npm run docs:linkcheck` covers the site; check root
   markdown links by hand or with linkinator on the files).
2. `npm run format:check`, `npm run docs:build`, `npm run docs:linkcheck`.
3. Commit: `docs: describe the packages/ layout`.

## Acceptance criteria

- Given CLAUDE.md, when read, then it states the package layout, D7's convention, and that AD-15 defaults are
  repo-relative via `REPO_ROOT`.
- Given the root README, when rendered, then it links the engine package README, the docs site and CONTRIBUTING.
- Given `format:check` and `docs:linkcheck`, when run, then both pass.

## Observability / rollback

N/A — no new observable operations. Reversible.
