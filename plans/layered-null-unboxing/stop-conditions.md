<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: layered-null-unboxing (auto-confirmed at planning, 2026-12-12)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:` label
naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a temporary
commit, and end with the driver's halted line and the question.

## Stops

1. **AD-13.** A test outside the 16 of #189 fails after a wrap, or one of the 16 needs a changed expected value, or a ref, vector
   or recorder would change. Revert that site, leave the test, and report the row (ruling 1 says so).
2. **The JVM disagrees** with a row of [sites.md](sites.md): another class, message or place. Diagnose before changing anything; the
   JVM's output wins over the table.
3. **A pinned `'Cannot unbox …'` message** (B18, B19, B25, B26) would have to change (ruling 2).
4. **The corpus sweep** shows a verdict other than the report's, or more than `findings=1`. Diagnose the case on the oracle.
5. **A fix outside `alg.layered`** and `src/java/lang/JavaInteger.ts` is needed. List the site in T5's issue instead.
6. **A decision contradicted**, or the maintainer has commented on #205, #189 or #190 since planning with another choice.
7. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for the same
   check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
8. **More than five files** beyond the README's table would have to change.

## Push-forward (decide and journal)

- Names in `LayeredUnboxSources.ts`, test titles and grouping, the commit subject, comment wording.
- **Line-anchored tables.** An added import or line moves the branches and calls below it. `arm-search-arms.fitness.test.ts`
  (`ModelOrderBarycenterHeuristic.ts`, `ModelOrderPortComparatorOutgoing.ts`) and `math-call-sites.fitness.test.ts`
  (`BreakingPointInserter.ts`) then fail with the steps to take. Correct the line number only, by the text of the old line, in the
  task that moved it; also the copies `docs/conformance.md` and `tools/arm-search/` give.
- A helper split or a shorter comment that the 500-line or complexity limits force. `InteractiveLayeredGraphVisitorPositions.ts` is at
  500 lines and `BKCompactor.ts` at 492.
- Probing a site again when a test's state differs from the probe's.
- A null-receiver site of the same options in `alg.layered` found on the way: probe it, and fix it like D3 if it takes a few lines.
- How the audit classes a row, when a cited default, test or assignment backs it.
- One `follow-up` issue per defect found outside #205, after searching open issues.
