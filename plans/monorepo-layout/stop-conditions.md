<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward — monorepo-layout

Approved 2026-12-04. On a stop: journal the case (what, evidence, what was ruled out) and wait for the maintainer.

## Stop

1. **Tarball changes.** `npm pack --dry-run --json` file list, or SHA-256 of `dist/index.js` / `dist/index.d.ts`,
   differs from T1's baseline.
2. **A test can pass only by editing an assertion, vector or golden** (AD-13). Path-only edits (imports, file
   locations, root anchors) are allowed; expected values are not.
3. **The same gate fails twice in a row** after two fix attempts. The diagnosis artifact
   (`~/.claude/rules/diagnosis.md`) goes in the journal.
4. **More than 15 files need changes outside a task's write-set**, excluding T3's AD-15 sites.
5. **An approved decision (D1-D9) or AD-1…AD-17 proves wrong**, or `plans/**` would need an edit beyond the AD-18
   append.
6. **Release dry run fails**: the last release is not `v1.1.2`, or `release.yml` would need a new filename,
   environment or permissions.
7. **The test count drops** without a journaled reason (moved, not lost).
8. **A new dependency or environment variable** is needed.

Also: never run `npx semantic-release` without `--dry-run`; never `npm publish`; never push or open the PR unless the
maintainer asks.

## Push forward (decide, journal, continue)

- `REPO_ROOT` helper wording; which grep hits are comments (update them to match).
- Relative import fixes in moved tests and tools.
- Root tsconfig / vitest layout details that meet D3-D4 (project names, include globs).
- `.gitignore` / `.prettierignore` entries; the CI typedoc lock path.
- README index and CLAUDE.md wording.
- Commit scopes, within the non-releasing types.
- A 1-3 line pre-existing violation in a file already being edited (`~/.claude/rules/pr-workflow.md`).
