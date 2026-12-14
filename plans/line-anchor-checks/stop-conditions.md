<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: line-anchor-checks (auto-confirmed at planning, 2026-12-12)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:`
label naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a
temporary commit, and end with the driver's halted line and the question.

## Stops

1. **Writes outside the allowed set.** Anything outside the README's file table and `$TMPDIR`: in particular a non-test
   file under `src/`, a recorder, `tools/vectors/compound-site-arms.mjs`, or anything under `test/golden/refs/`.
2. **A table needs more than line numbers.** An entry can pass only by changing its arm, its file or its row id, or by
   being removed.
3. **The tool disagrees.** `compound-site-arms.mjs` reports a corrected entry as not taken. Diagnose before changing the
   number again: planning saw 78 of 78 taken.
4. **A frozen assertion** in `LayeredCompoundSites.test.ts` or `math-call-sites.fitness.test.ts` would have to change.
   Both files only gain cases. Comments may change.
5. **The TS sweep differs** from [D5](decisions.md#d5): anything other than `findings=1`, or a changed report cell that
   is neither a time nor the `sloppy_overlaps_2` line. Do not commit the report; diagnose.
6. **A decision contradicted**, or the maintainer has commented on #186 or #207 since planning with another choice.
7. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for
   the same check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
8. **More than the planned files.** More than five files beyond the README's table would have to change.

## Push-forward (decide and journal)

- Names and signatures in `source-arms.ts`; titles and grouping of the new tests; the commit subject.
- Wording of the failure messages, as long as they carry D1's three steps.
- Reusing `lineStartsOf` and `lineOf` from `tools/complexity/inventory.ts`.
- A stale cell beyond the 21 and the seven arms, if the sources moved after planning: correct it by the same method.
- Doc wording that the new checks make false, in the files of the table.
- One `follow-up` issue per defect found outside #186, after searching open issues.
