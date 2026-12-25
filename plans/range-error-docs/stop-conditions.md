<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: range-error-docs (auto-confirmed at planning, 2026-12-18)

The queue rules in the system prompt win over this file. A stop that blocks part of the work becomes a `needs-ruling`
issue (check the standing rulings first) and the rest is finished. A stop that blocks everything is journaled and goes
in the final line.

## Halts

1. **Behaviour would change.** Any edit to an executable line of non-test `src/`: an exception class, a message, a
   guard. The ruling keeps all of them. This mission changes comments, docs and tests only.
2. **An existing test would change (AD-13).** R1 inventories are the exception, journaled with old and new value.
3. **A committed ref changes.** `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` must be clean.
4. **Writes outside the README's file table**, beyond 1-3 line same-file fixes. A reaching caller that T1 adds joins
   the table; journal it. More than five files beyond the table: halt.
5. **The same gate fails twice after fix attempts.** Halt the task with the diagnosis so far.

## Triage (diagnose, then continue)

6. **An oracle probe contradicts D5:** the JVM does not throw where the port does. That is a port defect, not this
   mission's documentation: state the mechanism, file it with `cause:translation-gap` (search first), and describe the
   row as it behaves today with the issue number.
7. **Load.** Before a JVM probe or the coverage gate, check `uptime`; above 12, wait. The withdrawn brief failed on
   vitest time limits at load 100-400 (#236). A timeout under load that passes when the file runs alone is not a defect.

## Push-forward (decide and journal)

- Wording of TSDoc, table cells and the rule sentence; test names; which existing test file takes a new case.
- How the fitness test finds the enclosing member, within the complexity limits.
- A further reaching caller that T1 proves with a probe or by reading: document it.
