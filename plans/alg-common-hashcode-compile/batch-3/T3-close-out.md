<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

- `plans/roadmap.md` (append only).
- `plans/alg-common-hashcode-compile/README.md` (mission summary at the end, batches `[x]`).
- The journal.
- `.agent-notes/alg-common-hashcode-compile.md`.
- `tools/codeql/accepted.json`, only for an accepted finding, journaled.

## Steps

1. Run queue gates 1-7 (README "Quality gates"), and journal each one with its numbers: test counts, the four coverage
   percentages, the typedoc warning count against the base's, the CodeQL result (its Java suite scans `tools/vectors`),
   and gate 7's empty diff. Gate 7's rerun scope is [D3](../decisions.md#d3), and T2's runs cover it.
2. File any finding outside #135 as `follow-up` with one `cause:` label, after searching open issues first. The stale
   `TriangulationVectors.test.ts:36` line reference (README "Not in this mission") counts: search
   `gh issue list --state open --search "TriangulationVectors"` before filing it as `cause:stale-doc`.
3. Append `## Revision <date> (alg-common-hashcode-compile)` to `plans/roadmap.md`, in the form of earlier revisions
   (the last at planning was `run-lines-name-scripts`, `:4913`). Include: the source (#135, found in #96); the
   mechanism and its JDK-only repro (D5); the edit (D2); the T1 and T2 `cmp` results; no ref change; the flag still not
   pinned (D1); the class sweep (D4); the cold vector cache (D3); the `../elk` log check; any issues filed. Never edit
   an earlier line.
4. Write `.agent-notes/alg-common-hashcode-compile.md` for anything novel, using the template in
   `~/.claude/rules/memory.md`. If nothing beyond the planning note is novel, journal that.
5. Add the mission summary at the end of `README.md`, and mark the batches `[x]`. Squash per README "Landing", and
   journal the tag and the commit. Comment on #135 with the summary, D1's evidence (the ref is byte-identical under the
   flag, so pinning it later needs no re-record), and the squash sha. Do not close it (the queue closes issues on
   merge).

## Acceptance criteria

- Given gates 1-7, when T3 ends, then all are green and journaled with their numbers, and gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #135`, and the tag
  `alg-common-hashcode-compile/pre-squash` holds the per-task history.
- Given `git diff --stat <base>`, then only the README's file table is listed (plus `tools/codeql/accepted.json` if
  journaled), and nothing under `test/golden/refs/`, `src/` or `tools/vectors/*.sh`.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
