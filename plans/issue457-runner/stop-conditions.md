<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: issue457-runner (issue #118)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **Re-record changes an old entry (AD-13, G8).** `git diff test/golden/refs/` after T1 shows any change besides the
   two appended entries and the comma before them, or the append-only test fails. Restore the ref from `HEAD`, do not
   commit it, and halt: the whole issue depends on the table. Journal the diff.
2. **Wrong JDK.** `java -version` is not 21.0.1 (the table's `jdk`). Do not record; halt with the question (the
   reference platform is fixed: macOS arm64, JDK 21.0.1).
3. **Assertion fails on the runner.** `Issue457Test` or a D3 case fails after conversion. Diagnosis mode: instrument
   (node sizes, label sizes, option values before and after layout) and find where the port departs from the Java's
   `TestConfiguration.apply` sequence. Never edit an expected value. If the cause is found and lies outside the
   write-set, keep the harness and that suite as they are, file a `follow-up` with the diagnosis artifact, and finish
   T1 and the other parts.
4. **Decision contradicted.** The Java, the runner's order or the probe contradicts a decision (for example
   `Issue457Test.java` lacks `@DefaultConfiguration`, or the configurator does not run before layout). Halt with the
   evidence.
5. **Write-set.** A file outside the README's table needs a change (for example the runner, the measurer, or another
   test that names the harness). Stop that part, file a `follow-up`, and finish the rest.
6. **Oracle stale.** `oracle-build.json` does not name `ELK_COMMIT` and patches 0001-0004. The recorder does not use the
   oracle, so journal it and go on; rebuild only if a later step needs the oracle.
7. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.

## Push-forward (decide, journal, continue)

- The titles of the three ported cases, their local constants, and where in the describe they sit (appended).
- Comment wording in `Issue457Test.test.ts` and the exact sentence in `core-engine.md` §7.2.
- Formatting changes made by prettier in the touched files.
- A timeout in an unrelated file during coverage: rerun that file alone (`.agent-notes/test-helper-consolidation.md`).
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
- The wording of journal rows, the #118 comment and the roadmap revision.
