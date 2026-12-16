<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: gates and landing

**Context.** README § Quality gates and § Landing. The queue rules in the system prompt win over this file.

**Write.** `plans/repo-line-citations/decision-journal.md`, `plans/repo-line-citations/README.md` (status, summary),
`plans/roadmap.md` (append `## Revision 2026-12-<dd> (repo-line-citations)`; never edit an earlier line),
`.agent-notes/repo-line-citations.md`.

## Steps

1. Gates 1-3 and 6 from the root; coverage and `docs:build` detached, polled ≤ 9 min at a time. Journal each with
   numbers (tests passed, the four coverage percentages).
2. Built page check after `npm run docs:build`:
   `grep -o '<h2 id="[^"]*"' docs-site/.vitepress/dist/guide/architecture.html` lists `key-flows`;
   the page references `overview-1.svg`, `overview-2.svg`, `component-map-1.svg`, `component-map-2.svg`; no
   `<div class="language-` block holds the "Key flows" text. Journal the heading list.
3. Gate 7: `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` empty (T5's recorder run journaled).
4. `node scripts/docs-i18n-status.mjs`: no locale `guide/architecture.md` page stale that was not stale at the base.
5. Follow-ups: a construct class found on the way (for instance line citations in `.sh` or `.json` free text that no
   test sees) is one `follow-up` issue with one `cause:` label, after `gh issue list --state open --search`.
6. README: tick the batches, add `## Summary (<date>)` as the previous mission did. Roadmap revision. Agent note with
   anything novel (or "none").
7. Tag `repo-line-citations/pre-squash`, `git reset --soft <base>`, one commit per README § Landing with
   `git -c commit.gpgsign=false commit -F <file>`. `git log --oneline <base>..HEAD` shows one commit. Never push.

## Acceptance

- Given the gates, when journaled, then each shows exit 0 and the numbers.
- Given the built page, when its `<h2>` ids are listed, then `key-flows` is among them and all four diagrams appear.
- Given the squash, when `git log -1 --format=%B` is read, then its footer has `Refs: #241` and `Subsumes: #222 #223`.

**Quality bar.** Gates 1-7 green. **Observability:** N/A, no new observable operations. **Rollback:** Reversible; the
pre-squash tag keeps per-task history.
