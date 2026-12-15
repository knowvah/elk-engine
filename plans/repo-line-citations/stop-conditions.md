<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: repo-line-citations (auto-confirmed at planning, 2026-12-15)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:`
label naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a
temporary commit, and end with the driver's halted line and the question.

## Stops

1. **A change that is not text.** A diff outside comments, Markdown, the two JSON prose fields of D1 and the three
   include ranges, apart from the files T1 and T2 create and the `collect` move.
2. **Writes outside the allowed set.** Anything outside the README's file table and `$TMPDIR`, in particular
   `tools/oracle/**`, `test/golden/refs/`, `docs/architecture/overview.md` and `component-map.md` (their bytes feed 23
   locale `sourceHash` values) and any locale page.
3. **A ref changes** in T5's recorder run. Do not commit it: diagnose (oracle build, JDK, models checkout).
4. **A frozen assertion** would have to change. No existing test gains, loses or changes an assertion; the
   `tool-java-citations` diff is its import and the removed local `collect` only.
5. **A decision contradicted**, or the maintainer has commented on #241, #222 or #223 since planning with another choice.
6. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for
   the same check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
7. **More than the planned files.** More than five files beyond the README's table would have to change.

## Push-forward (decide and journal)

- A site whose cited line held no single nameable construct when it was written: name the nearest enclosing function,
  test title or section, and journal the site.
- Names, titles and helper signatures in the two tests; failure-message wording; the commit subject.
- Wording at each site, as long as it names the construct and the sentence stays true.
- A hit of the same form beyond the planned sites (a source moved after planning): replace it the same way.
- A bare `:<n>` beside a rewritten site that points into a repository TypeScript file: replace it; one that means the
  pinned ELK Java stays.
- Rewrapping prose in `.md` and comments in `.ts`. Not in the `.java` recorder (D5).
- The exact wording and place within § Conventions, as long as it says what D6 lists.
