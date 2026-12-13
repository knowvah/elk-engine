<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: gates and close-out

## Steps

1. **The landed members.** Confirm that #157 and #174 still hold at the tip: `node tools/vectors/compound-site-arms.mjs` from
   `packages/elk-engine/` exits 0 with every named arm taken (about 2 min, run by hand), `npx vitest run
   test/architecture/math-call-sites.fitness.test.ts src/alg/layered/LayeredCompoundSites.test.ts` passes, and
   `tools/corpus/ts-findings.json` says 4.55e-13. A later commit on the branch (`ab727f15`) edited layered sources, so the first run
   is evidence, not ceremony. A failure there is a defect of the landed part: diagnose it and journal it.
2. Run gates 1-7 of the [README](../README.md#quality-gates) in order and journal the numbers, with the test counts before and
   after (R1: one new test file).
3. Append `## Revision <date> (java-line-citations)` to `plans/roadmap.md`: the mechanism, each member of #207 and how it was
   met (#157 and #174 through #186), the convention in one sentence, what the test cannot see (a renamed method), what was filed.
4. Write `.agent-notes/java-line-citations.md` with what is new beyond the planning note. If nothing is, journal that and skip it.
5. Mark the batches done, write a short mission summary in the README, and squash as its Landing section says.

## Acceptance

- Given gates 1-7, then all are green and the refs are byte-identical to the base.
- Given `git diff <base> -- packages/elk-engine/src packages/elk-engine/tools`, then only comments differ.
- Given the squash, then exactly one commit lies on the base, with `Refs: #207` and `Subsumes: #157 #174 #201`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
