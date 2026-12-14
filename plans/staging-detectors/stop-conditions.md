<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: staging-detectors (auto-confirmed at planning, 2026-12-12)

If a stop blocks only part of the work, check the standing rulings first, then file `needs-ruling` with one `cause:`
label naming the exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a
temporary commit, and end with the driver's halted line and the question.

## Stops

1. **Writes outside the allowed set.** Any non-test file under `src/`, any recorder, any file under `test/golden/refs/`.
2. **Baseline does not reproduce.** The per-task suite fails on the unedited tree. Diagnose, then halt.
3. **An assertion not in [assertions.md](assertions.md) would have to change**, or a listed one would need another value
   (AD-13).
4. **A row fails once its filter is gone.** This is a port defect or a replay difference: find the mechanism first. Never
   put the filter back to get green. Planning saw all 82 rows (117 tests) pass, so suspect the edit first.
5. **A decision contradicted.** D1-D6 cannot be followed as written, or the maintainer has commented on #206, #197 or #198
   since planning with another choice.
6. **Repeated failure.** The same gate fails twice after fix attempts, or one location is edited three times in a row for
   the same check: halt that task with the diagnosis. A vitest timeout under load that passes alone does not count.
7. **More than the planned files.** More than eight files beyond the README's table would have to change.

## Push-forward (decide and journal)

- Titles, comment wording and the commit subject.
- A further detector or filter of the same form in `src/alg/layered` or `test/helpers/`: include it, and journal it with
  the assertion it carries. If that assertion is on a port value, stop 3.
- Using the shared factories constant, or keeping a local one where an import order (E1) needs it.
- Stale staging comments in a file this mission edits. In a file it does not edit, list them in the follow-up issue.
- Removing a helper, constant or import left without a user by these edits, after a grep.
