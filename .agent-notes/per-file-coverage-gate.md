<!-- SPDX-License-Identifier: EPL-2.0 -->

# per-file-coverage-gate (issue #146)

## Observation: coverage has to be recorded in a clean clone

- **Context**: Writing the baseline of the per-file gate.
- **Finding**: The queue worktree has the gitignored sweep caches, the oracle and `elk-models`, so it runs tests that CI skips. On
  `81cf06b9` one of 1,481 files measured higher there (`CoffmanGrahamLayerer.ts`, 54 against 53 of 56 branches). Four
  clean-clone runs on that code gave equal percentages in every file.
- **Impact**: Record a raised baseline value in a clean clone (the header of `tools/coverage-gate/check.ts` has the commands).
  A value from the worktree can be out of reach for CI.
- **Confidence**: High

## Observation: vitest hides rows of the text report from an agent

- **Context**: Checking that `skipEmpty` removes the 0% rows of files without statements.
- **Finding**: With `AI_AGENT` or `CLAUDECODE` set, vitest 5.0.3 turns on `skipFull` for the text reporter.
- **Impact**: To see the table a person sees, run under `env -u AI_AGENT -u CLAUDECODE`.
- **Confidence**: High

## Observation: an entry guard on argv[1] fails open through a symlink

- **Context**: A clone under macOS's `$TMPDIR`, which is a symlink to `/private/var/...`.
- **Finding**: `import.meta.url === pathToFileURL(process.argv[1]).href` is false there, so `main` never runs and the tool exits 0.
  `pathToFileURL(realpathSync(entry)).href === import.meta.url` is the form that works. Two tools still have the old one (#234).
- **Impact**: A new command-line check needs the `realpathSync` form, and a test that starts it through a symlink.
- **Confidence**: High

## Observation: docs/architecture/overview.md is a page of the site

- **Context**: A one-cell edit of its "Tech stack" table.
- **Finding**: The site publishes it as `guide/architecture.md`, so any edit makes that page stale in all 23 locales.
- **Impact**: Run `npm run docs:i18n-status` after editing `docs/`, not only after editing `docs-site/`.
- **Confidence**: High
