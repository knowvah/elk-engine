<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: file the fork issue

## Context

R2 authorises one `knowvah/elk` issue labelled `queue:ready`. The fork's driver reads the `**Branch:**` line.

## Read-set

`fork-issue.md` (`## Issue body`), [stop-conditions.md](../stop-conditions.md) 6 and 7.

## Write-set

`fork-issue.md` (append `## Filed`), the journal; GitHub: one `knowvah/elk` issue, one comment on #108.

## Steps

1. Search `knowvah/elk` and `eclipse-elk/elk` again (D1's terms, all states). A match: stop condition 6.
2. Join soft line breaks in the body (GitHub renders them), write title and body to `$TMPDIR/p108/`, and run
   `gh issue create --repo knowvah/elk --label queue:ready --title … -F …`. Journal the URL at once.
3. Append `Fork issue: knowvah/elk#<N> (<url>)` under `## Filed`, and journal it as `ruling R2`.
4. Comment on #108: the fork issue, repro A in one line, the answer to its second question (D2), and that the commit
   follows on `chore/issue-queue`. Change no labels.

## Interface contract (output for T3, T4)

`knowvah/elk#<N>`, in the journal and `fork-issue.md`.

## Acceptance criteria

- Given the filed issue, then it has the label `queue:ready` and the body of `fork-issue.md`.
- Given R2, then no elk-engine issue is filed for this defect.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: a wrong issue is closed with a comment.
