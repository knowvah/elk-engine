<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: value-equals-audit (issue #121)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **Red is not as the probe says.** Before a fix, the new case passes, or fails some other way than the probe
   predicts. Diagnosis mode: instrument both sides at the call site. Never adjust the expected value. If the row turns
   out `same`, correct its verdict in the table and journal it. Otherwise halt that row with the artifact, move it to
   the D3 follow-up issue, and go on.
2. **Green is not as the probe says.** After a fix, the new case still fails. Diagnosis mode, as in stop 1. If the cause
   is outside the call-site file, halt that row (stop 7) and go on.
3. **An existing test or ref changes.** A case outside the new ones fails after a fix, or gate 7 shows a ref diff.
   That is an AD-13 STOP for that row: keep the row and the fix, journal it, and file a `needs-ruling` issue naming the
   rows. If the row is a pinned count, ruling R1 applies: change the count, and journal the old value, the new value
   and the reason. Then finish the rest.
4. **Decision contradicted.** The Java at the pin differs from a cited line, the `tsc` LSP route stops working, or
   `EqCalls2` no longer resolves the bundles. For the LSP, fall back to ast-grep plus a hand read of the files that
   import each of the 20 classes. Journal the fallback and mark item 3 "not type-driven". For anything else, halt with
   the evidence.
5. **Umbrella approved.** #185 carries `queue:ready`, or #121 carries `queue:subsumed`, at mission start. Halt before
   any edit. The final line is the question "#185 is approved; run it instead of value-equals-audit?".
6. **Oracle stale.** `oracle-build.json` does not name `ELK_COMMIT` and patches 0001-0004. Rebuild with
   `tools/oracle/build.sh` before the first probe, and journal it.
7. **Write-set.** A fix needs a file other than its call site and the colocated test, for example a new strategy in
   `src/java/util/HashStrategy.ts` or a change to a shared helper. Stop that row: list it in the D3 follow-up issue and
   finish the rest.
8. **Too many rows.** The tables yield more than six `differs` rows (D3's cap). Fix six; file the rest in one
   `follow-up` issue. This is not a halt.
9. **Java defect.** A row where both the port and the Java misbehave (a Java `equals` that breaks its own contract,
   and the port reproduces it). Apply ruling R2: keep the port verbatim, file on `knowvah/elk`, and mark the row
   `same` with the fork issue's link.
10. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.

## Push-forward (decide, journal, continue)

- The narrowing of `filt.mjs`, the LSP client's code and output format, and the order of rows within a table.
- A verdict, once the evidence in the row supports it. A `same` row needs a one-line reason; a `differs` row needs the
  input that separates the two.
- The titles and constants of new test cases, and the wording of fix comments (name the Java `equals` being matched,
  as the precedents do).
- The order of fixes within D3's "reach" rule.
- Formatting changes made by prettier in touched files.
- A timeout in an unrelated file during coverage: rerun that file alone (`.agent-notes/test-helper-consolidation.md`).
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
- The squash subject: `fix(<scope>): compare <…> by java equals` if any fix landed, otherwise
  `docs(plans): audit java value equals in collection calls`.
- The wording of journal rows, issue comments and the roadmap revision.
