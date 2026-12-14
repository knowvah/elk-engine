<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: evidence and close-out

**Context.** [D3](../decisions.md#d3), [D5](../decisions.md#d5). #144 asks for the instrumentation to be rerun.

## Steps

1. **Instrumentation** (temporary; restore the file after). In the narrowed module, append one line per patched value to a
   file under `$TMPDIR`: class, property id, test file (`expect.getState().testPath`). Run the per-task suite and journal
   the counts by class. Expected: only `LEdge`, `LNode` and `LPort`, only from suites that use `dumpTree`. Planning
   counted 739 such values before the importers moved, 8 of them `LPort` from `EndLabelPreprocessor.test.ts`, which no
   longer reaches the module.
2. **Probe** (temporary; restore the file after). In `comparable` of `layered-phase-replay-compare.ts`, ignore
   `processors` only, so `random` and `spacings` are compared. Run the per-task suite. Expected: all green, which shows
   D2's forms equal every replayed recording. A failure is a finding: diagnose it before landing.
3. Confirm with `git status` that both temporary edits are gone.
4. **Gates** 1-7 from the README, in order, journaled with numbers. Run the [frozen check](../batch-2/T2-retire-patches.md#frozen-check) again.
5. **Follow-up** (D5): search open issues first, then file one `follow-up` with `cause:evidence-gap`:
   `compareFullDump` could compare `random` and `spacings`. Cite the probe's counts.
6. Append `## Revision <date> (replay-dump-fallbacks)` to `plans/roadmap.md`: both members and how each "done when" was
   met, the answer to #144's open question, what stays patched and why, test counts before and after, the follow-up.
7. Write `.agent-notes/replay-dump-fallbacks.md` with what is novel beyond the planning notes; mark the observation
   "`dumpLGraph` leaves five more classes as `{ class }`" in `.agent-notes/vector-recorder-debts.md` as superseded, by an
   appended line.
8. Mark the batches done, write the mission summary in the README, then squash as the README's Landing section says.

## Acceptance

- Given the instrumented run, then no patched value is of a class other than an LGraph element.
- Given the probe run, then every test passes, and the tree has no trace of the probe.
- Given gates 1-7, then all are green, and refs and recorders are byte-identical to the base.
- Given the squash, then exactly one commit lies on the base, with `Refs: #184` and `Subsumes: #144 #158`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
