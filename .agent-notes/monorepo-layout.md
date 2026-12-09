<!-- SPDX-License-Identifier: EPL-2.0 -->

# monorepo-layout observations

## Observation: vitest projects keep the process cwd at the repository root

- **Context**: T5, first gate run after the move (root `vitest.config.ts` with `test.projects`).
- **Finding**: A test that reads a file by a cwd-relative path (`readFileSync('test/…')`) or anchors on the package
  root for a root-level file fails at import with ENOENT. The file reports no failed test, so `npm run coverage` exits
  1 with "0 failed" and the test total silently drops (1,660 tests in two files here). A per-file count diff against a
  baseline JSON report finds them.
- **Impact**: Anchor in-package reads on `PACKAGE_ROOT` and root files on `REPO_ROOT` (`tools/repo-root.ts`); compare
  test totals, not only exit codes, after any config change.
- **Confidence**: High

## Observation: root files that keep their name are not recorded as renames

- **Context**: T5 staging (`git diff --cached -M`).
- **Finding**: `package.json`, `README.md`, `tsconfig.json` and `vitest.config.ts` exist again at the root after the
  move, so git records the root file as modified and the package copy as added. `git log --follow` on the package
  copies does not reach their pre-move history; it stays with the root files. Files with no root successor rename
  cleanly (`R100`).
- **Impact**: Read the history of those four engine files at their root path before `a1c71a98`.
- **Confidence**: High

## Observation: the local vector cache goes stale silently

- **Context**: T5, re-keying `$ELK_ORACLE_DIR/vector-cache` from `main`'s keys to the post-move keys.
- **Finding**: Keys hash the calling script, `vector-cache.sh`, the program and helpers, the classpath, `java -version`
  and every file under `tools/vectors` and the curated corpora. The gates replay committed refs and never run the
  recorders, so entries are only written when someone records. Of 44 programs, 1 had an entry at `main`'s keys; the
  other 43 were last recorded under earlier input states.
- **Impact**: Expect a full re-record (not cache hits) after any change under `tools/vectors`; a cache is not evidence
  that refs are current.
- **Confidence**: High

## Observation: semantic-release dry runs need the branch on the remote

- **Context**: T6 dry run from `packages/elk-engine` on an unpushed branch.
- **Finding**: `--dry-run --branches <unpushed>` fails with `ERELEASEBRANCHES` ("These branches must exist on the
  remote repository"). `--repository-url file://<local repo>` with `--plugins @semantic-release/commit-analyzer`
  proves tag discovery without pushing. Tag discovery is by reachability: a branch cut before the newest release tag
  reports the previous tag as the last release. `DEBUG=semantic-release:config` prints which config file was loaded.
- **Impact**: Rehearse in a `git clone --local` scratch copy with `main` merged in to see the post-merge last release.
- **Confidence**: High

## Observation: `npm run <script> --dry-run` runs the script

- **Context**: T6 verification one-liner.
- **Finding**: `npm run` does not honour `--dry-run`; the script runs (npm only sets `npm_config_dry_run`).
  semantic-release outside CI without `--no-ci` falls back to dry-run mode on its own, which is why nothing happened.
- **Impact**: Never pass `--dry-run` to `npm run release`; call `npx semantic-release --dry-run` directly.
- **Confidence**: High

## Observation: `npm install` relabels npm's bundled dependencies in the lockfile

- **Context**: T5 lockfile regeneration; T6 rehearsal merge with `origin/main`.
- **Finding**: Re-resolving flips about 143 `node_modules/npm/node_modules/*` entries between `dev: true` and
  `extraneous: true`, with no version, `resolved` or `integrity` change.
- **Impact**: Judge lockfile diffs by version, `resolved` and `integrity`, not by line count.
- **Confidence**: Medium (seen on two runs, cause inside npm not traced)

## Observation: timing-bound tests fail under machine load

- **Context**: T5 second gate run, load average 91–211 from other repositories' test runs.
- **Finding**: Spore `full/overlap/chain2000/default` rows (in `ElkGraphImporter.test.ts` and
  `SporeLayoutVectors.test.ts`) hit the 60 s timeout and the `ImportedNamespaceAwareLocalScopeProvider` performance
  budget measured 1,204 ms against 1,000; all pass alone and on a quiet machine.
- **Impact**: Check `uptime` before treating these three as regressions.
- **Confidence**: High
