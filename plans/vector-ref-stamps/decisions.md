<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: vector-ref-stamps (issue #214)

Already decided, not reopened here: ELK-dependent vector refs keep their stamp and the stamp is checked (maintainer,
2026-12-10, quoted in #214); counts of evidence are not frozen (R1, and #173). None of the decisions below is irreversible, and
none needs a ruling.

## Auto-confirmed (unattended)

### D1. A new test file, `test/golden/vector-ref-stamps.test.ts`

It parses every `test/golden/refs/java/*.json` and compares the top-level `oracle` or `elkCommit` with
`readPinnedCommit(repoRoot())`. The rule is a pure exported function from (file name → parsed content, pin, exempt list) to a
sorted list of offender lines, so each failure mode has a unit case on made-up refs, and the live case is
`expect(...).toEqual([])`.

- **Rejected:** a fourth rule in `elk-pin.fitness.test.ts`. That file is about copies of the pin under `tools/`; the sibling
  checks of recorded stamps (`oracle-refs.test.ts`, `algorithm-refs.test.ts`) are in `test/golden/`.
- **Rejected:** a regular expression over the first lines of each file, to save the parse. All 71 files (167 MB) parse in
  0.7 s, and a pattern could match a nested key.

### D2. The exempt list is a `ReadonlyMap` of file name to reason in that test

14 entries. JDK only: `awt`, `character`, `regex`, `regex-boundary`, `stream-sum` (`CoreJdkVectors`); `collections`, `hash`,
`lang`, `numeric`, `random`, `random-setseed`, `text` (`JavaVectors`). Third-party only: `gson` (`GsonVectors`), `guava`
(`GuavaVectors`). An offender is:

1. a ref that is not listed and has no stamp;
2. a ref whose stamp is not the pin;
3. a listed ref that has a stamp;
4. a listed name with no file;
5. a ref with both keys.

Items 4 and 5 go a little beyond the issue's text: 4 keeps the list honest after a rename, 5 makes "the stamp" unambiguous.
`graphviz-dot-jdk.json` is JDK only and stamped (#173), so it is not listed, as the issue says.

- **Rejected:** a JSON file for the list. Only this test reads it, and a reason beside each name needs no schema.

### D3. `EXPECTED_STAMPING_RECORDERS` (49) is removed, not raised to 51

The issue says the new rule replaces it. The count was a guard against an empty selection, so the case keeps one that does not
move with the evidence: the stamping recorders include `tools/vectors/AlgCommonVectors.java`. `unfedRecorders(...)` stays as
it is and covers the two new stamping recorders. R1 and the issue allow the edit; journal the old value, "removed" and the
reason.

### D4. How the two recorders stamp

Both programs gain the private `elkCommit()` of `AlgCommonVectors.java` (the issue number in its comment is #214), call it
first in `main` so that a missing property refuses before anything is recorded, and write `"oracle"` as the second header key,
after `jdk`. Both scripts put `-Delk.commit="$pinned"` on the `java` line itself: `launchesWithoutPin` in
`elk-pin.fitness.test.ts` reads that line and does not see the `props` array of `label-sizing-vectors.sh`.

### D5. The `--corpus` output gains the stamp too, and section 9 of the runbook compares without it

`label-sizing.json` and `label-sizing-corpus.json` share `header()`. Section 9 compares the corpus file across two pins with
`cmp`, which would then always say `DIFF`. It compares with the header's `oracle` line left out on both sides instead, which
also works when the "before" file has no stamp yet, as it will not at #248.

- **Rejected:** a separate unstamped header for this mode: two headers to keep in step, and a sweep file that does not say
  which pin it is from.
- The file in the shared oracle directory (`sweep/label-sizing/`) is not rewritten by this mission. Nothing reads its header,
  and T1 proves the mode in a scratch directory.

### D6. `awt-remeasure.json` gains the same line, so section 7.2's `cmp` stays a byte comparison

The program's third mode exists to be compared with `layered-label-metrics.json`. Without this change the runbook's command
fails for good as soon as that ref is stamped. On a pin move the remeasure carries the new pin, so section 7.2 must re-record
`layered-label-metrics.json` first (its diff against the old ref is the stamp line only) and compare second. Today's text has
the opposite order.

### D7. `layered-label-metrics.json` is stamped although its recorder runs no ELK class

The issue's acceptance names it. `LayeredLabelMetricsVectors.java` calls only the JDK, but it repeats the font, the size and
the measuring calls of ELK's `TestConfiguration.computeLabelSize`, so the ref can go stale with ELK. The stamp therefore means
"the pin whose `computeLabelSize` this table stands for"; the `--remeasure-awt` mode, which goes through the real class, is the
proof. The recorder's header comment says this. The script reads `ELK_COMMIT` and does not look at the oracle, because it does
not need one.

- **Rejected:** putting it on the exempt list: contrary to the issue's task 3 and acceptance.
- **Rejected:** refusing without a matching oracle build: the recorder would gain a dependency it does not use.

### D8. Docs

Prose that becomes false is corrected; history is not. "57 files at the last rehearsal (44 vector refs, …)" in section 11 and
the counts in finished-mission sections stay.

## Operational readiness

- **Observability:** N/A, a test and two recorders. The signal is the test's failure message, which names the ref, its stamp
  and the pin.
- **Rollback:** Reversible. One commit, no migration.
- **Scale:** the test parses 167 MB in under a second.
- **Likeliest failure later:** the pin moves and a ref is not re-recorded. The test fails naming it; the remedy is the
  recorder in section 7 of the runbook.
- **Compatibility:** no public API, option or package content changes.
