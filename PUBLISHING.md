<!-- SPDX-License-Identifier: EPL-2.0 -->

# Publishing @knowvah/elk-engine

**`1.0.0` was published by hand on 2026-11-23** from commit `304ef29f` (the `gitHead` npm recorded), with the export
surface of `docs/architecture/public-api.md` (72 exports). Steps 1 to 4 of the bootstrap below are done (the `v1.0.0`
tag is on `304ef29f`) and step 6, the trigger switch, is in this change. Step 5, the trusted publisher, is the
**maintainer's** ([#91](https://github.com/knowvah/elk-engine/issues/91)) and must be in place before the first
semantic-release run.

> **The first publish froze the ElkGraph API (AD-14) and cannot be undone.** A published version can be deprecated but
> not changed, and after 72 hours not removed. Removing an export from the surface is a major version.

Once the bootstrap below is done, releases are automated with **semantic-release and npm Trusted Publishing (OIDC)**, as
in [`@knowvah/dot-engine`](https://github.com/knowvah/dot-engine): no long-lived token, and nobody runs `npm publish` by
hand again.

## What is in place

| Piece                                              | State                                                                                                                                                                                      |
| -------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `packages/elk-engine/.releaserc.json`              | Branch `main`, tags `v<version>`, plugins commit-analyzer, release-notes-generator, npm, github                                                                                            |
| `.github/workflows/release.yml`                    | Runs on every push to `main`, job limited to `main`, environment `release`                                                                                                                 |
| `packages/elk-engine/package.json` `publishConfig` | `access: public`; `registry` and `@knowvah:registry` both `https://registry.npmjs.org/` (see below)                                                                                        |
| `npm run publish:check`                            | Typecheck, build, `npm pack --dry-run`: shows exactly what would ship                                                                                                                      |
| `npm run pack:smoke`                               | Packs the tarball, installs it in a clean project, imports it, lays out a graph, lays out with a Graphviz runner registered through `/graphviz`, and type-checks the example of that entry |
| `prepublishOnly`                                   | Typecheck and build before any publish, so a stale `dist/` cannot ship                                                                                                                     |

**Why the two registry pins matter.** The repository's `.npmrc` maps the `@knowvah` scope to GitHub Packages, because
the docs theme installs from there. npm prefers a scope registry over `registry`, so without
`publishConfig["@knowvah:registry"]` a plain `npm publish` of this package would go to GitHub Packages, not to npmjs.
The pin was checked with npm's own resolver (`npm-registry-fetch` `pickRegistry`): before the pins it returns
`https://npm.pkg.github.com`, with them `https://registry.npmjs.org/`.

## Bootstrap (once, maintainer only)

Done for 1.0.0, before the monorepo layout (AD-18). Run again today, its commands run in `packages/elk-engine/`.

### 1. Rule on the export surface

Accept, amend or reject `docs/architecture/public-api.md` ([#90](https://github.com/knowvah/elk-engine/issues/90)) and apply its "On acceptance" steps, so that `src/index.ts`
exports the surface. Until then the package builds to an empty module.

### 2. Choose the first version

`package.json` holds `0.0.0-development` and stays that way: with semantic-release the version lives in the git tag,
on npm and in the GitHub Release. For the first, manual publish the version must be set by hand (step 3). Two things to
weigh:

- `0.x` signals an unstable API; `1.0.0` says the frozen surface is a commitment. AD-14 freezes the surface either way.
- semantic-release continues from the highest `v<version>` tag on `main`. With no such tag, its first run would publish
  `1.0.0`, whatever was published by hand. Step 4 prevents that.

### 3. First publish, by hand

The `@knowvah` npm organization already exists (dot-engine publishes under it). Trusted publishing is configured on a
package's settings page, which exists only once the package does, so the first publish is manual and interactive:

```sh
git checkout main && git pull            # publish from the merged tree
npm run publish:check                    # typecheck + build + the dry-run file list
npm run pack:smoke                       # the tarball installs, lays out and type-checks in a clean project
npm version <first-version> --no-git-tag-version   # sets package.json for this publish only
npm login                                # once per machine
npm publish                              # prompts for the 2FA one-time password
git checkout package.json package-lock.json   # back to 0.0.0-development; do not commit the bump
```

`publishConfig.access` is `public`, so no `--access` flag is needed.

### 4. Tag the published commit

```sh
git tag v<first-version> <the commit that was published>
git push origin v<first-version>
```

semantic-release reads this tag as the last release and computes the next version from the commits after it.

### 5. Configure the trusted publisher

npmjs.com → **@knowvah/elk-engine → Settings → Trusted Publishers → Add → GitHub Actions**:

| Field                | Value         |
| -------------------- | ------------- |
| Organization or user | `knowvah`     |
| Repository           | `elk-engine`  |
| Workflow filename    | `release.yml` |
| Environment          | `release`     |

### 6. Switch the release trigger

**Done.** `.github/workflows/release.yml` now has

```yaml
on:
  push:
    branches: [main]
  workflow_dispatch:
```

Every merge to `main` runs semantic-release; `workflow_dispatch` stays for a manual retry. A run before step 5 fails at
the publish step.

### 7. Optional: require an approval per release

The `release` environment is created without protection on the first workflow run. To require an approval before each
publish: GitHub → repository **Settings → Environments → `release` → Required reviewers**.

## Day to day, after the bootstrap

semantic-release analyzes **every commit that reaches `main`** since the last tag. This repository merges pull requests
with merge commits, not squashes (`CONTRIBUTING.md`), so that is the merge commit, whose subject is the PR title, **and
each per-task commit the PR brings in**. The highest bump among them wins:

| Commit                                               | Release |
| ---------------------------------------------------- | ------- |
| `fix: …`, `perf: …`                                  | patch   |
| `feat: …`                                            | minor   |
| `feat!: …` or a `BREAKING CHANGE:` footer            | major   |
| `docs:`, `chore:`, `ci:`, `test:`, `refactor:`, etc. | none    |

A `docs:` pull request that contains one `feat(...)` commit therefore releases a minor version. Write commit types with
that in mind once the trigger is switched.

When a release is cut, the workflow publishes to npm with provenance, pushes the `v<version>` tag, creates the GitHub
Release with generated notes, and mirrors the tarball to GitHub Packages (for consumers whose `@knowvah` scope points
there). Nothing is committed back to `main`.

## Release from packages/elk-engine

Since the monorepo layout (AD-18), the package lives in `packages/elk-engine/` and the repository root is a private
npm workspace that is never published. What moved:

- `.releaserc.json` is now `packages/elk-engine/.releaserc.json`. Its `"tagFormat": "v${version}"` is explicit, so
  the tag line `v1.0.0` … continues unchanged.
- In `.github/workflows/release.yml`, the semantic-release step and the GitHub Packages mirror run with
  `working-directory: packages/elk-engine`. The workflow file name, the `release` environment and the permissions are
  unchanged, so the npm trusted publisher (bound to repository, workflow file and environment) needs no edit.
- `npm run release` at the root delegates to the package (`-w @knowvah/elk-engine`); still do not run it by hand
  (Notes).

The first releasable merge after the move is the first production run from the new directory. If it fails after
semantic-release has pushed the new `v<version>` tag but before npm has the version (semantic-release tags first,
then publishes):

1. Check npm: `npm view @knowvah/elk-engine versions`. If the new version is there, the release succeeded; only the
   GitHub Release or the mirror step needs attention.
2. Otherwise delete the new tag, locally and on origin, so the next run computes the same version again:

   ```sh
   git tag -d v<version>
   git push origin :refs/tags/v<version>
   ```

   Delete the GitHub Release for that tag too, if one was created.

3. Fix the cause on a branch and merge it, or, when nothing in the repository needs to change (a transient registry
   or OIDC failure), rerun the Release workflow by hand (`workflow_dispatch`, on `main`).

## What gets published

`package.json` `files`: `dist/` (the esbuild ESM output, its source maps, and the `.d.ts` tree), `src/` without tests,
and `NOTICE.md`. npm always adds `package.json`, `README.md` and `LICENSE` (EPL-2.0). On 2026-12-22 the tarball holds
4,444 files, 4.9 MB packed, 25.8 MB unpacked (the three source maps of the bundles are 9.0 MB of that).

| import                         | bundle                      | types                |
| ------------------------------ | --------------------------- | -------------------- |
| `@knowvah/elk-engine`          | `dist/index.js` (3.3 MB)    | `dist/index.d.ts`    |
| `@knowvah/elk-engine/graphviz` | `dist/graphviz.js` (0.4 MB) | `dist/graphviz.d.ts` |

Both bundles import one shared `dist/chunk-<hash>.js` (0.6 MB), so they use the same algorithm registry. **`dist/index.js`
does not work alone**: whoever copies the file out of the package must copy the chunk too. An import by package name, and
a CDN that serves the whole package, need nothing. `npm run build` empties `dist/` first, because the chunk's name
changes with its content and an old one would ship.

There are no runtime dependencies. The `exports` map blocks deep imports such as `@knowvah/elk-engine/src/...`, so only
what `src/index.ts` and `src/graphviz.ts` export is API.

## Removing a published version

- Within **72 hours** of publishing: `npm unpublish @knowvah/elk-engine@<version>`.
- A version number can **never be reused**; cut a new one with a new releasable commit.
- After 72 hours, use `npm deprecate @knowvah/elk-engine@<version> "<message>"`: the version stays installable and
  warns on install.

## Notes

- Trusted publishing requires npm 11.5.1 or newer. The workflow uses Node 26, which bundles a newer npm, and fails
  early if a runner ever ships an older one.
- Provenance is automatic with trusted publishing; no `--provenance` flag.
- `npm run release` runs semantic-release locally. Do not use it: releases are cut by the workflow, which holds the
  OIDC identity.
