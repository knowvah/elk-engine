<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: close-out

## Write-set

- `plans/roadmap.md` (append only)
- `plans/vector-cache-key/README.md` (mission summary at the end, batches `[x]`)
- `plans/vector-cache-key/decision-journal.md`
- `.agent-notes/vector-cache-key.md`

None of these is salted or declared, so the cold run stands.

## Steps

1. D6: run `gh issue list --state open --search "vector-cache"` and `--search "JAVA_TOOL_OPTIONS"`. If nothing open
   covers it, file one `follow-up` with `cause:tooling` (not `queue:ready`) titled like "vectors: the cache key omits
   env-driven options and the models dir". List `JAVA_TOOL_OPTIONS` from the caller (the #135 comment on #183),
   `*_FILTER`, `MRTREE_ONLY`, `MRTREE_FILE`, `*_CAP_MB` and `DISCO_UNPINNED`, each with the script line that reads it,
   and the `$ELK_MODELS_DIR` contents. Say what was checked: the scripts' headers advise `ELK_VECTORS_CACHE=off` for
   the evidence modes. Say what was not checked. Verify each script line before filing.
2. Append `## Revision <date> (vector-cache-key)` to `plans/roadmap.md` in the form of earlier revisions. Include:
   #183 and its members (#134 `5031acbe`, #136 `2631c723`, #179 here), D1 with the maintainer's comment, D2 and the
   widened keys, the R1 counts (fitness inventory 42; the suite's file and test counts old → new), gate 7, the live
   proof, the `../elk` log check, and the issue filed. Never edit an earlier line.
3. Write `.agent-notes/vector-cache-key.md` for anything novel. At least: how to print one program's inputs digest
   without a JVM under the new API, which supersedes the second observation in `.agent-notes/run-lines-name-scripts.md`
   (mark that one superseded); and that a warm hit skips a recorder's own sha-table check.
4. Add the mission summary at the end of `README.md` and mark the batches `[x]`. Squash per README "Landing", then
   journal the tag and the commit.
5. Comment on #183 with the summary, the squash sha and the follow-up issue number. Do not close it, and do not
   relabel the members: the driver does that. Comment once on #179 that its item is done in the squash on
   `chore/issue-queue`.

## Acceptance criteria

- Given the branch, then exactly one commit sits on the base. Its footer has `Refs: #183` and
  `Subsumes: #134 #136 #179`, and the tag `vector-cache-key/pre-squash` holds the per-task history.
- Given `git diff --stat <base>`, then only the README's file table is listed, and nothing under `test/golden/refs/`
  or `src/`.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A.

## Rollback

Reversible: revert the squashed commit.
