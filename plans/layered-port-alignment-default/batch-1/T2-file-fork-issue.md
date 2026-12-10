<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: file the fork issue

## Context

T1 left a ready issue body in `fork-issue.md`. R2 and the maintainer's comment on #142 authorise filing it on
`knowvah/elk` with `queue:ready` ([D1](../decisions.md#d1)). The fork's `issue-queue-elk` driver reads the
`**Branch:**` line to name its worktree.

## Read-set

- `plans/layered-port-alignment-default/fork-issue.md` (`## Issue body`)
- [stop-conditions.md](../stop-conditions.md) stops 2 and 6

## Write-set

`plans/layered-port-alignment-default/fork-issue.md` (append the issue number and URL), the journal; GitHub: one
`knowvah/elk` issue, one comment on #142.

## Steps

1. Re-run T1's `knowvah/elk` search once (another session may have filed meanwhile). A match: stop 2.
2. Check the journal link in the body: it names `plans/layered-port-alignment-default/decision-journal.md` on
   `chore/issue-queue` of knowvah/elk-engine, says the branch is not pushed, and says the rows arrive with the squash
   of #142.
3. Split the title and the body into `$TMPDIR/p142/title.txt` and `$TMPDIR/p142/body.md`, then run
   `gh issue create --repo knowvah/elk --label queue:ready --title "$(cat $TMPDIR/p142/title.txt)" -F $TMPDIR/p142/body.md`.
   Journal the URL it prints at once, before any other step. Failure: stop 6 (search for the title before a retry).
4. Append `Fork issue: knowvah/elk#<N> (<url>)` to `fork-issue.md` under its own `## Filed` heading, after
   `## Issue body`, and journal it as `ruling R2`, with the row of #142 it resolves.
5. Comment on #142: the fork issue, the repro in one line, that the port stays verbatim and the existing rows pin it,
   and that the elk-engine commit follows on `chore/issue-queue`. Change no labels. Commit `wip(T2): …`.

## Interface contracts (output for T3, T4)

The journal and `fork-issue.md` carry `knowvah/elk#<N>`. T3 cites that number.

## Acceptance criteria

- Given the filed issue, when `gh issue view <N> --repo knowvah/elk --json labels,body` runs, then it has the label
  `queue:ready` and the body equals `fork-issue.md`'s `## Issue body`, apart from the title line and with soft line
  breaks joined (GitHub renders a single newline in an issue as a line break).
- Given R2, then no elk-engine issue and no `needs-ruling` is filed for this defect.
- Given #142, then it has the comment and its labels are unchanged.

## Observability

N/A: no new observable operations.

## Rollback

Reversible for the repository. The GitHub issue is outward-facing, authorised by R2 and the #142 comment. A wrong
issue is closed with a comment, never deleted.
