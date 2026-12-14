<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: java-line-citations (auto-confirmed at planning, 2026-12-12)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:`
label naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a
temporary commit, and end with the driver's halted line and the question.

## Stops

1. **A change that is not text.** A diff outside comments and Markdown, apart from the new test file.
2. **Writes outside the allowed set.** Anything outside the README's file table and `$TMPDIR`, in particular
   `tools/oracle/**` (an edit there can change the oracle's identity) and `test/golden/refs/`.
3. **A ref changes** in T2's recorder runs. Do not commit it and do not rerun until it matches: diagnose. A comment cannot
   change a ref, so the cause lies elsewhere (oracle build, models checkout, JDK).
4. **A frozen assertion** would have to change. No existing test file gains, loses or changes an assertion.
5. **A decision contradicted**, or the maintainer has commented on #207 or #201 since planning with another choice.
6. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for
   the same check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
7. **More than the planned files.** More than five files beyond the README's table would have to change.

## Push-forward (decide and journal)

- Names, titles and helper signatures in the new test; the wording of its failure message; the commit subject.
- Wording at each site, as long as it names the construct in T1's table and the sentence stays true.
- A citation of the same form that appears beyond the 32 (sources moved after planning): replace it the same way.
- Rewrapping a comment in a `.ts` or `.md` file. Not in a `.java` file (D4).
- The exact place and wording of the convention within § Conventions, as long as it says what D3 lists.
