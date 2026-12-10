<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: tools, and the pilot split of `LayeredLabelsVectors`

Follow [split-procedure.md](../split-procedure.md). This file adds the tools and the labels specifics.

## The tools (before step 3)

Under `$TMPDIR/pm143/tool/`, any language present on the machine (the #50 cutter was Python; node is fine):

- **Cutter.** Input: an entry file and a cut plan (line ranges → `<P><Section>`). Output: helper files with the
  SPDX line, the entry's imports that each file uses, the class line `class <P><Section> extends <P><Previous>`
  (the first extends nothing), and the verbatim range; the entry keeps the rest and `extends` the last helper. Then
  the compile loop: run `javac`, parse `cannot find symbol` / `has private access` errors, insert the D2 string at
  the caret, repeat until clean or a round makes no progress (then stop and read the errors).
- **Move checker.** Reassemble the class bodies in chain order, normalise nothing but blank lines, diff against the
  base entry with `difflib`-style opcodes, and fail on any opcode other than `equal` or `insert`, or on an inserted
  string that is not a D2 kind. Prints counts by kind.
- A `README` in the tool directory with the usage of both. Journal both sha256.

Self-test the checker before use: a copy of a split with one deleted character must fail.

## Labels specifics

- Observable name at planning: `LayeredLabelsVectors$ShrinkWidthManager`, 25 times under `test/golden/refs/java/`;
  it stays nested. `test/helpers/layered-labels-replay-ops.ts:41` and `layered-site-replay-dump.ts` name it as data.
- Launch sites (D4):
  - `tools/vectors/layered-labels-vectors.sh:103-107`: `--sweep | --dump` `exec java -cp "$cp" "$PROGRAM" "$@"` →
    through `jp_run`, as `layered-loops-vectors.sh` does (it cannot `exec` a function: run it and `exit $?`).
  - `tools/oracle/labels-sweep.sh`: source `java-program.sh`; `run_program` through `jp_run`; `compute_stamp` cats
    every `jp_sources "$PROGRAM"` source and `$VC_JAVA_PROGRAM` (copy `tools/oracle/loops-sweep.sh:98-123`).
- Sweep after-side: `labels-sweep.sh` (10 s), then `--dump` of the T1 cases.

## Extra write-set

`tools/vectors/layered-labels-vectors.sh`, `tools/oracle/labels-sweep.sh`, `.agent-notes/recorder-splits.md`
(start it: the tool method, anything T2 found that the procedure missed).

## Extra acceptance criteria

- Given the tool README, when a later task reads it, then it can cut and check a recorder without reading T2's code.
- Given `labels-sweep.sh` after the split, then it reruns (stamp moved) and `results.jsonl` is `cmp`-equal to the
  before-side.

## After T2

Update [split-procedure.md](../split-procedure.md) only by appending a "Learned in T2" section (never rewrite the
steps) if the pilot found a trap the procedure misses. Journal it.

## Observability

N/A: tooling only (the procedure's section applies).

## Rollback

Reversible: revert the commit; the tools live only in `$TMPDIR`.
