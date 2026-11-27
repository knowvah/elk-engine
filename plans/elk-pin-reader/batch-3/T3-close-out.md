<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

`plans/roadmap.md` (append only), `plans/elk-pin-reader/README.md` (mission summary at the end, batches `[x]`), the
journal, `.agent-notes/elk-pin-reader.md`, `tools/codeql/accepted.json` (only for an accepted finding, journaled).

## Steps

1. Rerun D2's done-greps and the planning grep (README step 5); every remaining hit is a group D row or the module.
2. Queue gates 1-7 (README "Quality gates"); journal each with its numbers. Test and coverage figures must equal the
   base's exactly (stop 4); typedoc warnings against 200.
3. Search before filing: `gh issue list --state open --search "ELK_COMMIT"`. #96 (closed) covered the Java recorders;
   a shell-script reader cleanup, if wanted, is a `follow-up` issue (`cause:tooling`, not `queue:ready`) only when
   T1/T2 found a concrete repeated literal worth it. Journal the decision either way.
4. Append `## Revision <date> (elk-pin-reader)` to `plans/roadmap.md` in the form of earlier revisions: source (#132),
   the module, the row counts (A/B/C changed, D kept), the gates, issues filed. Never edit an earlier line.
5. `.agent-notes/elk-pin-reader.md` for anything novel (template of `~/.claude/rules/memory.md`); if nothing is novel,
   journal that.
6. Mission summary at the end of `README.md`; mark batches `[x]`. Squash per README "Landing"; journal the tag and the
   commit. Comment on #132 with the summary and the done-grep output (do not close it).

## Acceptance criteria

- Given gates 1-7, then all are green and journaled; test and coverage numbers equal the base's; gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, footer `Refs: #132`, and the tag
  `elk-pin-reader/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.
