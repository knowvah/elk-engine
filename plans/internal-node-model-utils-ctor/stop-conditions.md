<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: internal-node-model-utils-ctor (issue #180)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **AD-13.** An existing test would need a changed expected value. STOP for that part: leave the code and the test as they
   are, file `needs-ruling` naming the test, and finish the rest.
2. **Write-set.** A file outside the README's table needs a change. Stop that part, file a `follow-up`, and finish the rest.
3. **Decision contradicted.** The Java contradicts a decision, for example `InternalNodeModelUtils.java:46-48` in the 2.36.0
   source jar does not throw, or something in `src/` constructs or extends the class. Halt with the evidence.
4. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.
5. **Baseline.** After T1 the coverage gate still reports the file below 90% on a metric. Enter diagnosis mode (which function
   is uncovered, from `coverage/coverage-final.json`); keep the entry and file a `follow-up` only if the remaining function is
   unreachable and outside #180's scope.

## Push-forward (decide, journal, continue)

- The wording of comments, test titles, the audit issue and the journal rows.
- Whether the audit issue is a new issue or a comment on an existing one that a fresh search finds.
- Formatting changes made by prettier in the touched files.
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
