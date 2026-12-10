<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: recorder-splits (auto-confirmed at planning, 2026-12-09)

The queue rules in the system prompt win over this file. Check the standing rulings (R1, R2) before filing anything.

- **A stop that blocks only part of the work** (one recorder): revert that recorder's uncommitted edits, journal the
  evidence, decline it under D1 or file `needs-ruling` with one `cause:` label as the stop says, and finish the rest.
- **A stop that blocks the whole mission:** journal it, keep the work as a temporary commit, and end with the
  driver's halted line, the question in the final line.

## Halts and partial stops

1. **Writes outside the allowed set.** Allowed: the README's file table, `$TMPDIR`, the vector cache under
   `~/git/knowvah/elk-oracle` only through the scripts, the sweep dirs under `packages/elk-engine/test/corpus/.*-sweep/`
   (local, not committed), and `gh` issues the stops name. A file outside the table that a split needs (a test, a
   script not listed) is journaled with the reason before the edit; more than three such files in one task is a halt.
   Never write `~/git/knowvah/elk` or `~/git/eclipse-elk/elk-models`.
2. **An unpinned control differs** (T1, D3): partial. Decline the recorder, journal the differing ref rows.
3. **A split changes a recorded byte** (ref, sweep `results.jsonl`, `--dump` file). Diagnosis mode: compare against the
   T1 `javac` control of the same recorder (same compiler, unsplit), find the moved member or initializer whose order
   changed, and fix the cut. If the cause is found but no pure-move cut keeps the bytes, decline the recorder with the
   mechanism journaled (partial). If no cause is found after instrumenting, halt with the evidence. Never regenerate
   a ref (AD-13).
4. **A frozen test needs a new expected value** to pass (anything beyond R1's counts and lists): AD-13 STOP for that
   recorder. Leave the test, file `needs-ruling` naming the assertion, decline the recorder, and finish the rest.
5. **The oracle stamp or the models pin is off** at mission start: rebuild only with `tools/oracle/build.sh` and journal
   it; a failed rebuild halts.
6. **A decision in [decisions.md](decisions.md) is contradicted by evidence** (for example the chain does not keep a
   static initializer's order, or a fitness test cannot stay green with its expectations unchanged): halt with the
   question, unless the contradiction is local to one recorder (then partial: decline it).

## Triage (then continue)

7. **Two consecutive failures of one gate.** Journal both outputs and the mechanism. A failure in a file this mission
   did not touch is a baseline drift: file `follow-up` with `cause:tooling`, and halt if the gate cannot go green.
8. **A subagent hand-back fails the audit** (the move check shows a non-insert difference, a ref was not compared, a
   file outside its write-set changed): redo that task inline. Two failed hand-backs: stop using subagents.
9. **Load above 12** before a JVM run: wait (the `wait_for_load` loop of the `.agent-notes/recorder-pin-source.md`
   form); never start a sweep at a higher load. The phase sweep goes last.

## Push forward (decide and journal)

- Cut points, helper section names, and the number of helpers per recorder.
- The cutting tool's language and form (it stays under `$TMPDIR/pm143/tool/`).
- Which three `--dump` cases per recorder (one `throws` case where the sweep has one).
- Whether a task runs inline or as a subagent, and the order of T3-T15.
- Header wording of each split entry (follow `LayeredLoopsVectors.java`'s header).
- Doc phrasing (D8) and the follow-up issue's wording (D5).
