<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: switcher-m11-nan (auto-confirmed at planning, 2026-11-26)

These use the queue form. A stop that blocks only part of the work: check the standing rulings first, then run
`gh issue create --label needs-ruling` (one `cause:` label) naming the exact part, journal it, and finish the rest. A
stop that blocks the whole mission: journal it, commit the work as a temporary commit, and end with the driver's
halted line, with the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** Any write outside the README's file table and `$TMPDIR`, including
   `~/git/knowvah/elk`, `~/git/knowvah/elk-oracle`, `$ELK_MODELS_DIR`, `~/.claude`, the main checkout, another
   repository, or any `src/` file other than the new test.
2. **Baseline red.** `npm run typecheck` or the kill suite (D5) fails on the untouched tree.
3. **A decision contradicted.** The Java, read again, gives an expected call other than `le3 → 1`, `le4 → 1`
   (#129: "If the Java says otherwise, STOP and journal it"), or D2-D5 cannot be followed as written.
4. **M11 survives** (AD-13). The new case passes under M11. Check D3 first (the stub must apply `java:544`). If the
   case can only kill M11 by changing an assertion of an existing test, halt: #129 forbids it. Do not change the
   expected value of the new case to match the mutant or the port.
5. **The port fails the case.** Diagnosis mode: the port then differs from the Java on a NaN width. Produce the
   artifact (mechanism, origin, chain, ruled out). A production change is out of scope for #129, so halt with the
   artifact; do not edit `LabelDummySwitcherSpaceEfficient.ts`.

## Mechanics

6. **Repeated failure.** The same gate fails twice in a row after fix attempts (a vitest "timed out in 5000ms" under
   load that passes when its file is rerun alone does not count), or one location is edited three times in a row for
   the same check: halt that task with the diagnosis so far.
7. **Load.** Before the full-suite coverage run, check `uptime`; above 12, wait. Run under `nice -n 10`, detached, and
   poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- Node names, the exact graph shape within D2's ranges, whether to use `TestGraphCreator`.
- The `it` titles and how the recorded calls are compared (info identity, or `[width, layer]` with `Object.is` for
  NaN).
- A second `it` that checks the stub's `layerWidths` after the run (`[0, NaN, 0, 0]`, from `java:544`), if it helps
  the reader; it is not required.
- An extra scratch run showing that a record-only stub lets M11 survive (supports D3); optional, journal it if run.
- The wording of the `mutants.md` section and the `docs/conformance.md` bullet.
- A `follow-up` issue (one `cause:` label, not `queue:ready`) for any defect or cleanup outside #129.
