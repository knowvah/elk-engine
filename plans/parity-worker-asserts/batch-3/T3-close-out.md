<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

- `plans/roadmap.md`: append only.
- `plans/parity-worker-asserts/README.md`: a mission summary at the end, and every batch marked `[x]`.
- The journal.
- `.agent-notes/parity-worker-asserts.md`.
- `packages/elk-engine/tools/codeql/accepted.json`: only for an accepted finding, journaled.

## Steps

1. **Queue gates 1-7** (README "Quality gates"). Journal each with its numbers.
   - Test counts rise by T1's new tests (R1: journal the old value, the new value and the reason).
   - Coverage must stay at least 90/90/90/90. `tools/corpus` is outside the coverage include, so the figures should
     equal the base's unless T2 changed `src/`. Journal any change with its cause.
   - Journal the typedoc warning count against 200.
2. **Gate 7.** `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/`
   must be empty. No recorder input changed, so no recorder is rerun.
3. **Search before filing.** Each issue T2 filed or commented on is journaled. Anything else found on the way is a
   `follow-up` with one `cause:` label (never `queue:ready`), after `gh issue list --state open --search` for its file
   or symbol.
4. **Roadmap.** Append `## Revision <date> (parity-worker-asserts)` to `plans/roadmap.md`, in the form of earlier
   revisions. Include:
   - the source (#137);
   - the switch;
   - the first run's delta and sites;
   - the outcome of each triage;
   - the rule count for #138;
   - the gates and the issues filed.

   Never edit an earlier line.
5. **Notes.** Write `.agent-notes/parity-worker-asserts.md` for anything novel, using the template in
   `~/.claude/rules/memory.md`. If nothing is novel, journal that. Mark the planning note superseded where the run
   contradicts it.
6. **Summary and squash.** Add the mission summary to `README.md` and mark the batches `[x]`. Squash per
   [D7](../decisions.md#d7):
   - tag `parity-worker-asserts/pre-squash`;
   - `git reset --soft <base>`;
   - one commit with `git -c commit.gpgsign=false commit -F <file>`, footer `Refs: #137` and no attribution lines.
   - Journal the tag and the sha.
7. **Issue comment.** Comment on #137 with:
   - the summary;
   - the two run lines (off, on);
   - the delta list;
   - each triage outcome with its url.

   Do not close the issue.

## Acceptance criteria

- Given gates 1-7, then all are green and journaled, and gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #137`, and the tag
  `parity-worker-asserts/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, then only appended lines differ from the base.
- Given #137, then it has the results comment and is still open.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.
