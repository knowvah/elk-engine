<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: forster-null-barycenter (issue #117)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **AD-13.** An existing test, golden, vector or sweep row fails after a T1 or T2 edit, for example one that runs
   `processConstraints` with a null barycenter and assertions off, or that relies on a T2 site going on with null. STOP
   for that site: revert that edit, leave the test as it is, file `needs-ruling` naming the test and the site, and finish
   the rest. When it is `:240` itself, halt (the whole issue depends on it).
2. **Counter-example (D2).** A D2 site can see a null group that `:240` has not unboxed first. Diagnosis mode applies.
   Instrument the oracle with the probe to confirm what the JVM throws there. Then wrap that site as D1 does, with its
   own probe line and test, and journal the change as a D2 amendment. If the JVM does not throw there, halt with the
   evidence: the decision is wrong.
3. **Upstream drift.** `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered`
   lists a commit that touches `ForsterConstraintResolver.java` or a T2 site. Journal it, and keep porting the pin
   (AD-2).
4. **Write-set.** A file outside the README's table needs a change. For a type-only edit in `src/alg/layered/p3order/`,
   make it and journal it. Otherwise stop that part, file a `follow-up`, and finish the rest. A T2 fix in a seventh
   source file is a write-set breach: list the site in the D4 issue instead.
5. **Decision contradicted.** The Java at the pin, or the probe, contradicts a decision. Examples: the probe's message
   differs from D1's constant in its source text, or `:240` does not throw without `-ea`. Halt with the evidence.
6. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.
7. **Oracle stale.** `oracle-build.json` does not name `ELK_COMMIT` and patches 0001-0004. Rebuild with
   `tools/oracle/build.sh`, and journal it before running the probe.

## Push-forward (decide, journal, continue)

- The name of the module constant and of any T2 constant, as long as it holds the JVM's null-source text.
- How a test builds its layer (the file's `layerOf`, or a local builder), and the test titles.
- D4 classification calls backed by a cited default or assignment, and the order of the audit's rows.
- Which six sites T2 fixes when more than six diverge: prefer those the corpus can reach, then those in `p3order`, then
  file order.
- The wording of comments, journal rows, the audit issue and the #117 comment.
- Formatting changes made by prettier in the touched files.
- A complexity split forced by a touched function, following the file's existing helper-split pattern.
- A new CodeQL finding on a touched line: fix it. Accept it only as a Java-faithful quirk or a proven false positive,
  journaled.
