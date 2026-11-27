<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: layouter-equals (issue #120)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **Red is not as D1 says.** Before the fix, a new case fails some other way than "length 2", or passes. Diagnosis
   mode: instrument the category list and the algorithm map after each registration. Do not adjust the expected values.
   Halt with the diagnosis artifact if the cause contradicts the issue's mechanism.
2. **Green is not as D1 says.** After the fix a new case still fails, for example `[0]` is not `first`. Diagnosis mode:
   compare with the planning probe's oracle lines and find where the port departs. Never edit an expected value. If
   the cause is outside the write-set, halt with the artifact.
3. **An existing test or ref changes.** A case outside the two new ones fails after the fix, or gate 7 shows a ref diff.
   That is an AD-13 STOP for that row: keep the row and the fix, journal it, and file a `needs-ruling` issue naming the
   rows. If the row is a pinned count, ruling R1 applies: change the count, journal the old value, the new value and the
   reason. Then finish the rest.
4. **Decision contradicted.** The Java at the pin differs from the cited lines, or `PlainJavaInitialization` is not
   register-once. Halt with the evidence.
5. **Umbrella approved.** #185 carries `queue:ready` (or #120 carries `queue:subsumed`) at mission start. Halt before any
   edit: the umbrella's mission owns #120 then. The final line is the question "#185 is approved; run it instead of
   layouter-equals?".
6. **Oracle stale.** `oracle-build.json` does not name `ELK_COMMIT` and patches 0001-0004. No step needs the oracle after
   planning, so journal it and go on. Rebuild only if a stop needs a fresh probe.
7. **Write-set.** A file outside the README's table needs a change. Stop that part, file a `follow-up`, and finish the
   rest.
8. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.

## Push-forward (decide, journal, continue)

- The titles of the two new cases, their local constant names, and the lambda's parameter name.
- The wording of the comment at `:139`, of the runner comment and of the doc sentence (D3 fixes their content).
- Formatting changes made by prettier in the touched files.
- A timeout in an unrelated file during coverage: rerun that file alone (`.agent-notes/test-helper-consolidation.md`).
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
- The wording of journal rows, the #120 and #185 comments, and the roadmap revision.
