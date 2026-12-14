<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: gates and close-out

## Steps

1. Run the gates of the [README](../README.md#quality-gates) in order and journal the numbers. No recorder's inputs changed, so none
   is rerun. Journal the test counts before and after (R1). Do not commit a regenerated parity report unless a verdict changed, which
   is stop 4.
2. Tick the status of every row in [sites.md](../sites.md) in a new table of the journal: fixed, left (ruling 2), or proven non-null.
   Do not edit `plans/forster-null-barycenter/`.
3. Append `## Revision <date> (layered-null-unboxing)` to `plans/roadmap.md`: mechanism, what #189 and each section of #190 asked and how it
   was met, the partition sort, the fork issues, the audit issue, test counts.
4. Write `.agent-notes/layered-null-unboxing.md` with what is new beyond the planning note.
5. Comment once on #205 with what landed. Leave its labels.
6. Mark the batches done, write the mission summary in the README, and squash as its Landing section says.

## Acceptance

- Given gates 1-7 and the sweep, then all pass, and refs and recorders are byte-identical to the base.
- Given `git diff <base>` of the four test files of #189, then no expected value differs.
- Given the squash, then exactly one commit lies on the base, with `Refs: #205` and `Subsumes: #189 #190`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
