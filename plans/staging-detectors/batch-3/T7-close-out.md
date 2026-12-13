<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: close-out

**Context.** [D6](../decisions.md#d6), [assertions.md](../assertions.md).

## Steps

1. **Title diff** of the final tree against the base. Explain every removed title by a row of `assertions.md`.
2. **Assertion check.** List the `expect` lines removed since the base, and account for each:
   `git diff -U0 <base> -- '*.test.ts' | grep -E '^(---|-.*expect\()'`. An unlisted one is stop 3.
3. `git diff --name-only <base> -- packages/elk-engine/src | grep -v '\.test\.ts$'` prints nothing.
4. **Gates** 1-7 from the README, in order, journaled with numbers.
5. Append `## Revision <date> (staging-detectors)` to `plans/roadmap.md`: per member, how each acceptance item was met; the
   sites beyond the lists (D1), the third filter first; the tests moved out of `SelfLoopRouter.test.ts`; counts before and
   after; the follow-up.
6. Write `.agent-notes/staging-detectors.md` with what is novel beyond the planning notes. In
   `.agent-notes/staging-text-cleanup.md`, append a line to the observation "no layered arm throws …" that the detectors are
   gone and that a third filter existed.
7. Mark the batches done, write the mission summary in the README, then squash as its Landing section says.

## Acceptance

- Given steps 1-3, then no unexplained test or assertion is missing, and no library file changed.
- Given gates 1-7, then all are green, and refs and recorders are byte-identical to the base.
- Given the squash, then exactly one commit lies on the base, with `Refs: #206` and `Subsumes: #197 #198`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
