<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: bundle-null-unboxing (auto-confirmed at planning, 2026-12-18)

If a stop blocks only part of the work, check the standing rulings, file `needs-ruling` with one `cause:` label naming the
exact part, journal it and finish the rest. If it blocks everything, journal it, commit the work as a temporary commit and end
with the driver's halted line and the question.

## Stops

1. **AD-13.** An existing test fails after a wrap and could pass only with another expected value, or a ref or vector would change.
   Revert that site and report the row. A hand-built fixture that lacks a value the Java always sets may gain it
   (`docs/translation-rules.md` § 6.7) when a JVM run gives the test's unchanged expected values; journal the run.
2. **The JVM disagrees** with [sites.md](sites.md) in class, message or place. Diagnose first; the JVM's output wins.
3. **The corpus sweep** shows a verdict other than `docs/parity-report.md`. Diagnose the case on the oracle.
4. **A published signature or export** would have to change, or a decision here turns out to be wrong.
5. **More than 12 `diverges` rows,** or one that needs a redesign of a class: fix E1-E7, file the rest as one issue that lists
   every row (`follow-up`, `cause:translation-gap`), and journal why.
6. **Repeated failure.** The same gate fails after two diagnosed fixes, or one location is edited three times for the same check.
   A test timeout under load that passes alone does not count (#236: rerun with `VITEST_MAX_WORKERS=4`).

## Push forward (decide and journal)

- Constant names, test titles, grouping and file placement, comment wording, the commit subject.
- A helper split that the 30-line or 500-line limits force (`unboxX(…, SOURCE)` can add three lines per read).
- Line numbers in `tools/arm-search/arms.json` and the Math call-site table of `docs/conformance.md` that an added line moves:
  correct them by the text of the old line, and check every entry of that file, not only the one the test names.
- How the audit classes a row, when a cited default, test or assignment backs it.
- Extra JVM probes.
