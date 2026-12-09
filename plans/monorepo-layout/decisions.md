<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions — monorepo-layout

Approved by the maintainer on 2026-12-04 (all nine as recommended). T2 records them as **AD-18** in
`plans/elk-engine-skeleton/decisions.md`; this file is the mission's working copy.

Prior user decisions (same session): full move of the engine into `packages/elk-engine` as its own PR before the
elk-svg work; releases via semantic-release-monorepo in PR 2; the package is published (`@knowvah/elk-svg`, PR 2);
reorganizing files is allowed.

Docs verified this session (web-fetch agent): semantic-release default `tagFormat` is `v${version}` and the last
release is the newest git tag in that format (HIGH); `@semantic-release/npm` publishes `pkgRoot`, default `.` (HIGH);
npm always packs `package.json`, `README`, `LICENSE` (HIGH), taken from the package directory (MEDIUM, not stated); a
trusted publisher binds org, repository, workflow filename and optional environment, package location not mentioned
(MEDIUM); vitest `coverage` is root-config only when `projects` are used (HIGH); `--workspace` takes a name (HIGH).

## D1: ADR location

AD-18 is appended to `plans/elk-engine-skeleton/decisions.md` (as AD-16 and the AD-13 amendment were). Appending is
not rewriting `plans/`.

## D2: AD-15 defaults through REPO_ROOT

External-dir defaults stay relative to the **repository** root. Shell scripts keep `ROOT=<script>/../..` (the
package root, which keeps `$ROOT/src`, `$ROOT/test` valid) and source `tools/lib/repo-root.sh`, which sets `REPO_ROOT`;
defaults read `$REPO_ROOT/../elk`, `$REPO_ROOT/../elk-oracle`, `$REPO_ROOT/../../eclipse-elk/elk-models`. TypeScript
imports `PACKAGE_ROOT` and `REPO_ROOT` from `tools/repo-root.ts`. **Refinement approved in Phase 5:** the helpers are
introduced before the move with `REPO_ROOT` equal to the package root, and T5 flips only the two helpers. A fitness
test bans a new `$ROOT/../elk*` / `PACKAGE_ROOT`-anchored AD-15 default.

Note: `tools/bundle-deps.ts:20,134-141` already has a `REPO_ROOT` that anchors both `../elk` (AD-15, repo-relative)
and `tools/oracle/ELK_COMMIT` (package-relative after the move). T3 splits the two meanings.

## D3: docs-site tests move to docs-site/test/

`test/docs/{i18n-status,site-config,locale-complete,translation-lint,goldens-i18n,copy-reports,elk-svg}.test.ts` and
`test/helpers/docs.ts` move to `docs-site/test/` (T4, before the move). Engine doc-example tests
(`test/docs/examples*`) and the ELK upgrade runbook test stay with the engine. After T5 the root `vitest.config.ts`
uses `test.projects: ['packages/*', 'docs-site']` and owns `coverage` (vitest allows coverage only at the root).

## D4: root scripts keep every name

`typecheck`, `build`: `--workspaces --if-present` (plus root `tsc` for `docs-site/test`). `test`, `coverage`: root
vitest (projects). `complexity`, `codeql`, `publish:check`, `pack:smoke`, `melk:generate`: `-w @knowvah/elk-engine`.
`docs:*`, `format*`, `release`: root (release moves in T6). CI, CLAUDE.md gates and queue tooling keep their commands.

## D5: CodeQL paths stay package-relative

`tools/codeql/scan.sh` already uses `--source-root="$ROOT"`; after the move that is the package directory, so
`tools/codeql/accepted.json` is unchanged. Whether PR 2 scans elk-svg is a PR 2 question.

## D6: README, LICENSE, NOTICE

The full `README.md` moves into the package (npm shows it). The root gets a short monorepo index README. `LICENSE` and
`NOTICE.md` are **copied** into the package; a test in the engine's `test/release/` asserts each copy is
byte-identical to the root file.

## D7: prose paths are package-relative

A `src/`, `test/` or `tools/` path in prose (`.agent-notes/`, `docs/`, `docs-site/`, `plans/`) is relative to its
package. Written into CLAUDE.md and AD-18. No prose rewrites; only executable paths change (scripts, configs, CI, links
that resolve).

## D8: release wiring

`.releaserc.json` moves into the package with an explicit `"tagFormat": "v${version}"` (semantic-release-monorepo's
default `<name>-v${version}` would otherwise lose `v1.1.2` in PR 2). `release.yml`: the semantic-release and mirror
steps get `working-directory: packages/elk-engine`; filename, `environment: release`, permissions unchanged.
Verification: semantic-release dry run from the package reports the last release `v1.1.2`. Residual risk: the first
real release after merge is the first production run from the new location (trusted publishing's location
independence is MEDIUM); recovery in PUBLISHING.md.

## D9: devDependencies

Docs-only devDeps (`vitepress`, `linkinator`, `@knowvah/theme`, `@fontsource/jetbrains-mono`) in the root
`package.json`; the engine's build, test and release devDeps in `packages/elk-engine/package.json`. One lockfile at
the root. No new dependency (stop 8).
