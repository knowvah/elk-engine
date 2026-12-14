<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: resize-zero-size-nan (auto-confirmed at planning, 2026-12-13)

The queue rules in the system prompt win over this file. A stop on part of the work: check the standing rulings, then
file `needs-ruling` with one `cause:` label and finish the rest. A stop on the whole mission: journal it, make a
temporary commit, and end with the driver's halted line and the question.

## Halts

1. **A write outside the README's file table**, `$TMPDIR`, and the `gh` actions it names (plus `follow-up` or
   `needs-ruling` issues). Non-test `src/`, refs, and recorders are outside it. Nothing is written to
   `~/git/knowvah/elk` or any `eclipse-elk` repository.
2. **The trace contradicts the mechanism.** If T1's oracle trace shows the `NaN` starting anywhere but the ratio in
   `ElkUtil.resizeNode`, do not file. Diagnose to the real origin, correct D1-D3 in the journal, then file. Halt only
   if the origin cannot be found.
3. **The port differs from the oracle** on a repro (beyond AD-4, or another exception class or message). That is a port
   defect: diagnose it, file `follow-up` with `cause:translation-gap`, and halt.
4. **A pin test fails against the oracle's value.** Same as 3. Never change the expected value (AD-13).
5. **Two failed fixes of one gate.** Journal both outputs and the mechanism. A timeout under outside load is rerun when
   `uptime` is below 12; it is not a fix attempt.

## Handled, then continue

6. **The fork already has a report** (T2 searches again before filing): comment the new evidence there and use its number.
7. **`gh` fails.** Retry once after 60 s. `gh issue create` is not idempotent: search the exact title first and adopt a
   match. If it still fails, keep the body in `fork-issue.md` and halt with "file the drafted fork issue by hand?".

## Push forward (decide and journal)

- The shrink order, further shrinking past the planning repros, and the wording and title of the issue.
- Test names, and whether the sized control is its own test.
- The exact phrasing of the doc edits.
