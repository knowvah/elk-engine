<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: REPO_ROOT / PACKAGE_ROOT helpers and the AD-15 defaults

## Context

AD-15: `ELK_SOURCE_DIR` (default `../elk`), `ELK_ORACLE_DIR` (`../elk-oracle`), `ELK_MODELS_DIR`
(`../../eclipse-elk/elk-models`) are relative to the **repository** root. ~60 scripts compute
`ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"` and write `$ROOT/../elk…`; TS tests compute
`join(import.meta.dirname, '../..')`. After T5, `ROOT` is `packages/elk-engine`, which keeps `$ROOT/src`,
`$ROOT/test` valid but would point `$ROOT/../elk` at `packages/elk`. Introduce the anchor now (D2), with
`REPO_ROOT == PACKAGE_ROOT`, so T5 flips only the two helpers.

## Write-set

- Create `tools/lib/repo-root.sh`: expects `ROOT` set by the caller; sets `REPO_ROOT="$ROOT"` with a comment that T5
  (AD-18) changes it to `"$ROOT/../.."`. SPDX header.
- Create `tools/repo-root.ts`: exports `PACKAGE_ROOT` (directory holding `src/`, `test/`, `tools/`) and `REPO_ROOT`
  (AD-15 anchor; equal for now). `@see` not applicable (port-local); cite AD-15/AD-18.
- Modify every AD-15 default site in `tools/**` and `test/**` (code and the comments describing the default).
- Modify `tools/bundle-deps.ts:20,134-141`: its `REPO_ROOT` anchors both `../elk` (→ `REPO_ROOT`) and
  `PINNED_COMMIT_RELATIVE` (`tools/oracle/ELK_COMMIT`, → `PACKAGE_ROOT`). Keep `resolveElkDir`'s signature; its tests at
  `test/architecture/module-boundaries.fitness.test.ts:255-260` must pass unchanged.
- Create `test/architecture/repo-root.fitness.test.ts`.

## Read-set

- Sites: `git grep -n -E '\$ROOT/\.\./|DEFAULT_ELK_|\.\./elk-oracle|\.\./\.\./eclipse-elk|\.\./elk\b' -- tools test ':!test/golden/refs'`
  (~129 hits at planning, comments included); TS roots: `git grep -n "REPOSITORY_ROOT\|REPO_ROOT" -- tools test`
- Examples: `tools/oracle/build.sh:9-12`, `tools/oracle/compound-sweep.sh:19-21`, `test/melk/force-disco-options.test.ts:19`,
  `test/corpus/vendor-elkt-curated.sh:13-17`, `tools/corpus/ts-layout-pipeline.ts:107`
- Fitness test style: `test/architecture/spdx-header.fitness.test.ts` (walker, pure finder + unit tests)

## Steps

1. Write both helpers. In each script with an AD-15 default, add `source "$ROOT/tools/lib/repo-root.sh"` right after
   the `ROOT=` line and rewrite the default as `$REPO_ROOT/../…`. Uses of `$ROOT` for in-package paths stay.
2. TS: replace AD-15 defaults built from a local root with `REPO_ROOT` from `tools/repo-root.ts`; in-package paths
   keep their local root or use `PACKAGE_ROOT`.
3. Fitness test: a pure `findPackageAnchoredDefaults(relPath, source)` flags `$ROOT/../elk`, `$ROOT/../../eclipse-elk`
   and TS `join(<non-REPO_ROOT>, '../elk…')`; unit tests on planted strings; the tree scan expects `[]`.
4. Prove equivalence: with no `ELK_*` set, print each script's resolved default (a dry `bash -c 'source …; echo'` per
   distinct pattern, or `tools/oracle/build.sh`'s early path resolution) before and after; journal the absolute paths.
5. Gates: `npx vitest run test/architecture`, `npm run typecheck`, `npm run complexity`, prettier on changed files.
   Commit: `refactor(tools): anchor ad-15 defaults on repo_root`.

## Acceptance criteria

- Given any `.sh`/`.ts` under `tools/` or `test/`, when it builds an AD-15 default, then it uses `REPO_ROOT`; the
  fitness test fails a planted `$ROOT/../elk`.
- Given no `ELK_*` env vars, when each default resolves, then the absolute path equals the pre-change path (journaled).
- Given the current layout, when the task's gates run, then all are green and `module-boundaries` tests pass unchanged.

## Interface contract (consumed by T5)

`tools/lib/repo-root.sh` sets `REPO_ROOT` from `ROOT`; T5 changes its one assignment. `tools/repo-root.ts` exports
`PACKAGE_ROOT: string` and `REPO_ROOT: string` (absolute); T5 changes `REPO_ROOT` to `resolve(PACKAGE_ROOT, '../..')`.

## Observability / rollback

N/A — no new observable operations. Reversible.
