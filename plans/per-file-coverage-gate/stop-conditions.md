<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: per-file-coverage-gate (auto-confirmed at planning, 2026-12-13)

The queue rules in the system prompt win over this file. A stop on part of the work: check the standing rulings, then
file `needs-ruling` with one `cause:` label and finish the rest. A stop on the whole mission: journal it, make a
temporary commit, and end with the driver's halted line and the question.

## Halts

1. **A write outside the README's file table**, `$TMPDIR` and the `gh` actions it names. `src/`, `tools/melk/`, existing
   tests, refs, vectors and recorders are outside it.
2. **Coverage is not repeatable.** If two clean-clone runs on the same commit differ in any listed file, find the
   mechanism (a random draw, a clock, test order). Never add a tolerance or lower a value to get green.
3. **The gate can pass only by lowering a global threshold, narrowing the coverage `include`, or adding
   `/* v8 ignore */` to ported code.**
4. **An existing assertion would have to change.** The classifier tests in `coverage-gate.test.ts` are frozen (AD-13).
5. **Two failed fixes of one gate.** Journal both outputs and the mechanism. A timeout under outside load is rerun when
   `uptime` is below 12; it is not a fix attempt.

## Handled, then continue

6. **A low file turns out to be a port defect** (an arm the Java has and the port gets wrong): do not fix it. File
   `follow-up` with `cause:translation-gap` and keep the entry as `needs-evidence` with that number.
7. **A low file hides an ELK defect:** ruling R2.
8. **A file cannot be classified from the Java:** use `needs-evidence` and say in the note what is not known.
9. **`gh` fails.** Retry once after 60 s. `gh issue create` is not idempotent: search the exact title first and adopt a match.

## Push forward (decide and journal)

- Names, message wording, the order of the JSON fields, and how the follow-ups are grouped.
- Which of `unreachable` and `debug-only` a mixed entry gets when the counts tie.
- An entry count other than 151, when the recorded run shows it (ruling R1: evidence, not behaviour).
