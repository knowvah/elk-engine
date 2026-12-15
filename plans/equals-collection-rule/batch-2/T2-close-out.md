<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: follow-up issue, notes, roadmap, gates, squash

**Agent:** inline. **Writes:** `docs/translation-rules.md` (the `#TBD` placeholder only), `.agent-notes/equals-collection-rule.md`,
`plans/roadmap.md` (append), this mission's `decision-journal.md` and `README.md` (summary). **Needs:** T1.

## Interface input (from T1)

- `docs/translation-rules.md` § 6.10 with one `follow-up #TBD` placeholder.
- Journal rows `probe` and `precedents`.

## Steps

1. **Follow-up issue.** Search first: `gh issue list --state open --search "identity shortcut"`, `"JavaVectors
   equals"`, `"non-reflexive"`. If none has this cause, file one with labels `follow-up` and `cause:evidence-gap`,
   title `vectors: record list and hash lookups of a non-reflexive equals`. Body: the probe and its output (T1's
   journal row), the § 6.10 sentence it backs, the port sites that rely on it (`JavaHashMap`'s lookup;
   `HypernodesProcessor`'s `removeEqual`, which a `KVector` holding `NaN` reaches), and the ask: a case in
   `tools/vectors/JavaVectors.java` with a ref and a TS test. Replace `#TBD` with the number; journal it.
2. **Notes.** `.agent-notes/equals-collection-rule.md` with one observation: the Javadoc-versus-JDK-21 difference of
   [D3](../decisions.md#d3) (lists: no identity shortcut; hashed: identity first), confidence Medium until the vector.
3. **Roadmap.** Append `## Revision 2026-12-14 (equals-collection-rule)` to `plans/roadmap.md` (never edit an earlier
   line): ruling adopted, § 6.10, the follow-up number, #185 done on the branch.
4. **Gates 1-7** from the repository root (README "Quality gates"); journal each as a `gate` row with its result.
   Coverage must report the per-file and total 90/90/90/90 floor met; gate 7 must print nothing.
5. **Squash.** `git tag equals-collection-rule/pre-squash`, `git reset --soft <base>`, one commit per README "Landing"
   (`git -c commit.gpgsign=false commit -F <file>`; subject ≤ 72, lines ≤ 80, footer `Refs: #185` and
   `Subsumes: #120 #121`, no attribution). Never push.
6. **Comment on #185:** the commit subject and that it is unsigned and not pushed; § 6.10 and the corrections against
   the draft (D2 to D5); the follow-up number; gates. Change no label. Append a "Mission summary" to the README.

## Acceptance

- Given the open issues, when the search finds none with this cause, then exactly one `follow-up` issue with
  `cause:evidence-gap` exists and § 6.10 names its number.
- Given gates 1-7, when run on the final tree, then each passes and is journaled.
- Given `git log <base>..HEAD`, when listed after the squash, then there is exactly one commit, with `Refs: #185` and
  `Subsumes: #120 #121` in its footer.
- Given `git diff --stat <base>`, when listed, then only the files of README "Blast radius" and this brief appear.

## Quality bar

Queue gates 1-7. Observability: N/A, no new observable operations. Rollback: reversible; the follow-up issue can be
closed by hand.
