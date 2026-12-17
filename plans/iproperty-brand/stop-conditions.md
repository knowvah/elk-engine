<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: iproperty-brand (issue #191)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **AD-13.** An existing test other than `Property.test.ts:214` (D3) would need a changed expected value, for example a
   test elsewhere in the suite that compares a `Property` with a plain object. STOP for that part. Revert the guard
   change if it is the cause, file `needs-ruling` naming the test and its row, and finish the rest. Halt if the brand
   cannot land without it.
2. **Write-set.** A file outside the README's table needs a change, for example a fitness test, the converters or
   `src/index.ts`. Stop that part, file a `follow-up`, and finish the rest.
3. **Decision contradicted.** The probe (D4) gives a value that differs from #191's seven. Or a third Java implementer of
   `IProperty` turns up at the pin. Or `oracle-build.json` no longer names `8bca22f4` with 0001-0004, and a rebuild with
   `tools/oracle/build.sh` does not restore it. Halt with the evidence.
4. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.
5. **Diagnosis.** Any unexpected test failure enters diagnosis mode before a fix: mechanism, origin `file:line`, causal
   chain, ruled out.

## Push-forward (decide, journal, continue)

- The names `IPROPERTY_BRAND` and `isIPropertyInstance`, if a lint or fitness rule wants others.
- The wording of comments, test titles, doc bullets and journal rows.
- Formatting changes made by prettier in the touched files.
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
- A new coverage-gate entry: none is expected (both files have no entry at planning). If one appears, enter diagnosis.
