<!-- SPDX-License-Identifier: EPL-2.0 -->

# T18: gates, roadmap, notes, squash

## Write-set

`plans/roadmap.md` (append only), `.agent-notes/recorder-splits.md`, this brief's `README.md` (summary section and
batch checkboxes), the journal; `tools/codeql/accepted.json` only for a new finding that is a proven false positive
(fix it otherwise; journal any entry).

## Steps

1. Queue gates 1-7 from the repository root, journaling each: `npm run format:check`, `npm run typecheck`,
   `npm run complexity` (read the report, not the exit code), `npm run coverage` (detached; set the sweep dirs to
   `/nonexistent` as the README shows, since T17 ran the sweep tests on the real dirs), `npm run docs:build`
   (typedoc warning count: 200 at the last mission), `npm run codeql` (the Java suite scans the new helper files),
   gate 7 (T17).
2. `plans/roadmap.md`: append `## Revision 2026-12-<dd> (recorder-splits)`: what was split, what was declined and
   why, the proof, the follow-up number. Never edit an earlier line.
3. `.agent-notes/recorder-splits.md`: the tool method if it changed from #50's, each trap found, cold times of the
   javac builds; or a journal line that nothing novel was found.
4. README "Mission summary" section; batch checkboxes.
5. Squash: tag `recorder-splits/pre-squash`; `git reset --soft <base>`; one
   `git -c commit.gpgsign=false commit -F <file>`. Subject `refactor(vectors): split the multi-thousand-line recorders`
   (≤ 72 chars). Body (why): the 5,000-line single-file cap is gone with #50's multi-file build; pure moves, proven by
   insert-only reassembly and byte-identical refs and sweeps; declined recorders and why. Footer `Refs: #143`. No
   attribution lines (queue rule). Never push.
6. Comment on #143 with the squash sha, the split/declined table and the follow-up number. Labels unchanged.

## Acceptance criteria

- Given gates 1-7, then each is green and journaled.
- Given `git log <base>..HEAD`, then exactly one commit, with `Refs: #143`, and the tag holds the per-task history.
- Given #143, then each of the 14 recorders is split or declined with a reason, in the journal and the comment.

## Observability

N/A. **Rollback:** Reversible: revert the squash commit.
