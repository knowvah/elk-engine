<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: docs-locale-refresh (auto-confirmed at planning, 2026-12-13)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:` label naming the
exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a temporary commit, and end with
the driver's halted line and the question.

## Stops

1. **Writes outside the README's file table.** In particular anything under `packages/elk-engine/`, `scripts/`,
   `docs-site/.vitepress/` or `docs-site/test/`.
2. **A frozen assertion** or a lint rule would have to change to get green.
3. **The English sources moved**: `overview.md`, `component-map.md` or `java-foundations.md` differs from the base in more than T1's
   edits. Then re-scope the translation from the diff before any hash is written.
4. **A decision contradicted**, or the maintainer has commented on #218, #169, #200 or #210 since planning with another choice.
5. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for the same
   check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.

## Push-forward (decide and journal)

- The wording of each translation, following the terms the same page already uses (see T2).
- Line wrapping of the inserted text, following the page's own habit (CJK pages: one line per paragraph).
- A table that prettier realigns because a cell is wider than its column. Read the diff with `git diff -w`.
- The shape of the edit script and of the translation table in `$TMPDIR`; neither is committed.
- A wrong translation next to an edited line: correct it if it is one phrase, else file it as a follow-up.
- The commit subject.
