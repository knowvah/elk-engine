<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: close-out

## Write-set

`plans/roadmap.md` (append only), `plans/staging-text-cleanup/README.md` (mission summary at the end, batches `[x]`),
the journal, `.agent-notes/staging-text-cleanup.md`, `tools/codeql/accepted.json` (only for an accepted finding,
journaled). Scratch scripts under `$TMPDIR`.

## Steps

1. **Comment-only proof** ([D4](../decisions.md#d4)). Check 1 over `git diff -U0 <base> -- src test tools`. Check 2:
   a script in `$TMPDIR` that, for each changed `.ts` file, runs
   `require('esbuild').transformSync(src, { loader: 'ts', legalComments: 'none', minifyWhitespace: true }).code` on
   `git show <base>:<file>` and on the working file and compares. Run it from the repo root with the path of the
   script as an argument (`node "$TMPDIR/…/check.cjs" <files…>`). Journal the file count and both results.
2. **Rerun the planning grep** (README step 6). Every remaining hit is in sites.md group D, a `kept` row, or the D3 list.
3. **Queue gates 1-7** (README "Quality gates"); journal each with its numbers. Test and coverage figures must equal
   the base's exactly (comment-only diff); typedoc warnings against 200.
4. **Follow-up issue** ([D3](../decisions.md#d3)): search first (`gh issue list --state open --search "<file>"` for each
   file of the D3 list, and for "staged"); then `gh issue create --label follow-up --label cause:tooling` titled like
   "cleanup: staging scaffolding left in the layered replay tests after 7f, 7f2 and 7h", listing each site
   (`file:line`, what it does, why it no longer has a job, what removing it would change in the suite's runs or skips).
   Not `queue:ready`. A second issue (`cause:stale-doc`) only for stale test titles, if any.
5. Append `## Revision <date> (staging-text-cleanup)` to `plans/roadmap.md` in the form of earlier revisions: source
   (#130 and its comment), the class rule and the site counts (rewritten / kept / follow-up), D2's rerun and `cmp`,
   D4's proofs, the gates, the oracle and `../elk` log checks, issues filed. Never edit an earlier line.
6. `.agent-notes/staging-text-cleanup.md` for anything novel (template of `~/.claude/rules/memory.md`); if nothing is
   novel, journal that.
7. Mission summary at the end of `README.md`; mark batches `[x]`. Squash per README "Landing"; journal the tag and the
   commit. Comment on #130 with the summary, the per-group counts and the follow-up issue number (do not close it).

## Acceptance criteria

- Given D4's checks, when T4 ends, then both pass over every changed `src`/`test`/`tools` file and are journaled.
- Given gates 1-7, then all are green and journaled; test and coverage numbers equal the base's; gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, footer `Refs: #130`, and the tag
  `staging-text-cleanup/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.
