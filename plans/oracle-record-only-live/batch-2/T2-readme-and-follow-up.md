<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the README paragraph and the follow-up issue

## Task

1. In `packages/elk-engine/tools/oracle/README.md`, after the paragraph that starts "Exit codes:", add one paragraph (D4):
   - keep IDEs out of `$ELK_ORACLE_DIR`: a Java language server that opens it rewrites tracked `.project` files
     (issue #216), and `build.sh`, with or without `--record-only`, then exits 2 although the jars are intact;
   - `git -C "$ELK_ORACLE_DIR" status --porcelain` shows it;
   - when only those files are listed, `git -C "$ELK_ORACLE_DIR" checkout -- '*.project'` restores them, with no need
     to remove the worktree as the message says. The pathspec of #216, `'plugins/*/.project'`, matches 32
     files and #216 counted 46.
2. Search once more for an open issue on the sweep stamps (`compute_stamp`, `sweep stamp`, `builtAt`). If there is none, file
   one with the labels `follow-up` and `cause:tooling` (D6): the mechanism, the 12 sites with their line numbers
   (`grep -n 'cat "$ELK_ORACLE_DIR/oracle-build.json"' packages/elk-engine/tools/oracle/*-sweep.sh`, in `compute_stamp`), T1's
   evidence, the cost (each sweep re-records after a `--record-only`; no test reads a stamp), and the fix #183 used
   (`vc_digest o:<path>` in `tools/vectors/vector-cache.sh`) as a possible change. Say that `docs/translation-rules.md` needs
   no rule: this is no Java construct.
3. Journal both.

## Write-set

`packages/elk-engine/tools/oracle/README.md`, `plans/oracle-record-only-live/decision-journal.md`.

## Read-set

`packages/elk-engine/tools/oracle/README.md:26-56`; `packages/elk-engine/tools/oracle/build.sh` (`stale`, `verify_worktree`);
[decisions.md](../decisions.md) D4 and D6; T1's journal rows.

## Interface contracts

Input: T1's result. Output for T3: the number of the follow-up issue.

## Acceptance criteria

- Given a reader whose `build.sh` exits 2 over `.project` files, when they read the exit codes, then the next paragraph names
  the cause and the command that restores them.
- Given the README, when `npm run format:check` and `npx vitest run test/docs test/architecture` (from `packages/elk-engine`)
  run, then both pass.
- Given the follow-up, when it is read alone, then it lists all 12 sites and carries exactly one cause label.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
