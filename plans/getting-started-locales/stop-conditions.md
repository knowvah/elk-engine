<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: getting-started-locales (auto-confirmed at planning, 2026-12-13)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:` label naming the
exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a temporary commit, and end with
the driver's halted line and the question.

## Stops

1. **Writes outside the README's file table**, in particular anything under `packages/elk-engine/`.
2. **An assertion or lint rule beyond the two of [G1](decisions.md#g1)** would have to change to get green.
3. **The English page is wrong or has moved.** If it differs from the hash in [G6](decisions.md#g6), re-scope from the diff. If it states
   something false, translate it as it stands and file a `follow-up`.
4. **A decision contradicted**, or the maintainer has commented on #92 since planning with another choice.
5. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for the same
   check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.

## Push-forward (decide and journal)

- The wording of each translation, following the terms the locale's other pages use.
- A better label than the one listed in T5, when the locale's pages use it; page title, `#` heading and label stay the same words.
- Line wrapping, following the locale's habit (ja, zh-cn, zh-tw: one line per paragraph).
- A small script for the 69 link edits and the 23 module edits; it stays in `$TMPDIR`.
- A wrong translation next to an edited line: correct it if it is one phrase, else file it as a follow-up.
- The commit subject.
