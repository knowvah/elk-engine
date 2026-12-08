<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: release wiring from the package directory

## Context

D8. semantic-release publishes `pkgRoot` (default `.`, the working directory) and finds the last release as the newest
tag matching `tagFormat` (default `v${version}`). The engine's tags are `v1.0.0` … `v1.1.2`. The npm trusted publisher
is bound to repo + `release.yml` + environment `release`; those names must not change (stop 6).

## Write-set

- `git mv .releaserc.json packages/elk-engine/.releaserc.json`; add `"tagFormat": "v${version}"` explicitly (it is the
  default today; PR 2's semantic-release-monorepo changes the default)
- `.github/workflows/release.yml`: `working-directory: packages/elk-engine` on the `npx semantic-release` step (`:80`)
  and the "Mirror to GitHub Packages" step (`:100-…`, reads `./package.json` at `:105`); update the comments that
  describe it. Do not change `name`, triggers, `environment`, `permissions`, the npm-version check or the auth steps.
- `PUBLISHING.md`: a "Release from packages/elk-engine" section: what moved, and recovery if the first release from
  the new location fails (semantic-release pushes the tag before npm publish: delete the new `v*` tag locally and on
  origin, fix, rerun via `workflow_dispatch`)

## Read-set

- `.github/workflows/release.yml` (whole), `.releaserc.json`, `PUBLISHING.md:1-60`
- [decisions.md](../decisions.md) D8

## Steps

1. Edit as above.
2. Dry run from the package (never without `--dry-run`, stop list):
   `cd packages/elk-engine && GITHUB_TOKEN="$(gh auth token)" npx semantic-release --dry-run --no-ci --branches chore/monorepo-layout`.
   Do not echo the token. Expected: it finds `v1.1.2` as the last release and analyses this branch's commits (all
   non-releasing, so "no release"). If the GitHub plugin refuses the branch or auth, journal the output and retry with
   `--plugins @semantic-release/commit-analyzer` to prove tag discovery alone.
3. `git diff main -- .github/workflows/release.yml` shows only `working-directory` lines and comments.
4. Commit: `ci(release): run semantic-release from packages/elk-engine`.

## Acceptance criteria

- Given the package directory, when the dry run executes, then the log names `v1.1.2` as the last release and
  `@knowvah/elk-engine` as the package.
- Given `release.yml`, when diffed, then filename, `environment: release` and permissions are unchanged.
- Given PUBLISHING.md, when read, then it holds the recovery steps for a failed first release.

## Observability / rollback

Observable via the Release workflow run on the first releasable merge after this PR (journal it as the residual risk).
Reversible.
