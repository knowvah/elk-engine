<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: replay-dump-fallbacks (auto-confirmed at planning, 2026-12-12)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:`
label naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a
temporary commit, and end with the driver's halted line and the question.

## Stops

1. **Writes outside the allowed set.** Anything outside the README's file table and `$TMPDIR`: in particular any recorder,
   any file under `test/golden/refs/`, any non-test file under `src/`.
2. **Baseline does not reproduce.** The per-task suite fails on the unedited tree. Diagnose, then halt.
3. **A frozen test fails** once a value is encoded, or can pass only by changing its picker, fixture or expected value
   (AD-13). Never edit it. State the mechanism first: planning saw the whole design pass, so suspect a difference from
   [decisions.md](decisions.md). If the recorder's form really is what fails, it is a finding: file it, leave that value's
   encoding as it was, and finish the rest.
4. **A decision contradicted.** D1-D5 cannot be followed as written, or the maintainer has commented on #184 since
   planning with another choice.
5. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for
   the same check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
6. **More than the planned files.** More than five files beyond the README's table would have to change.

## Push-forward (decide and journal)

- Names of the fallback functions, and whether they live in `layered-framework-replay.ts` or a small new helper beside
  it (then add an SPDX header, and the file to the table).
- Titles and grouping of the new tests; comment wording; the commit subject.
- Merging or keeping two import lines from one module, where prettier and `tsc` accept both.
- A third importer that turns out to need the narrowed module: stop 3 if a frozen test needs it, otherwise move it.
- One `follow-up` issue per defect found outside #184, after searching open issues.
