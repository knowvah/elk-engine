<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: controls, before-sides, and the pilot split

Inline, in order. T2 needs T1's controls and before-sides; every later split needs T2's tools.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-controls-and-before-sides.md) | `javac` controls for 13 recorders; sweep and dump before-sides at the base | inline | journal | — | [x] |
| [T2](T2-pilot-labels.md) | Build the cut/check tools; split `LayeredLabelsVectors`; labels launch sites | inline | `LayeredLabelsVectors*`, `layered-labels-vectors.sh`, `labels-sweep.sh` | T1 | [x] |

Interface outputs of T1 (consumed by T2-T15): one journal row per recorder, `control <P>: equal|different (<files>)`;
`$TMPDIR/pm143/before/<sweep>.jsonl` for the seven sweeps; `$TMPDIR/pm143/before/dump/<sweep>/<case>/` for the dump
cases; `$TMPDIR/pm143/base/` (the `git archive` of the base).

Interface outputs of T2: `$TMPDIR/pm143/tool/` with a cutter (inputs: entry path, cut plan; output: helper files) and a
move checker (inputs: base entry text, split sources; output: insert-only verdict with counts by kind), documented in
a `README` there, each tool's sha256 journaled.
