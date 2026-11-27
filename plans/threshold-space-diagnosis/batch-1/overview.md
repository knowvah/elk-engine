<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: probe the oracle, state the mechanism

| Task | File | Writes | Depends on |
| ---- | ---- | ---- | ---- |
| T1 | [T1-probe-and-mechanism.md](T1-probe-and-mechanism.md) | `plans/threshold-space-diagnosis/{diagnosis,decision-journal}.md`; scratch under `$TMPDIR/p128/` | — |

Exit: `diagnosis.md` holds the D3 artifact, or stop 4 is journaled with the partial artifact (then run batch 2 and
halt). Commit: `docs(plans): record the threshold strategy probe and mechanism` (temporary; squashed at T4).
