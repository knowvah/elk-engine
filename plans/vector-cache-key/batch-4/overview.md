<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 4: the full cold run (gate 7) and the live warm proof

One task, orchestrator only. Depends on T3's frozen tree. It writes no tracked file: the recorders rewrite their
refs in place, and those must come out byte-identical.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T4](T4-cold-and-live.md) | 28 `vc_run` scripts cold into `test/golden/refs/java`, gate 7; `--record-only`, then all warm; one-recorder edit | orchestrator | journal only (+ oracle `oracle-build.json` through `build.sh`) | T3 | [x] (live (a) substituted; #216) |

Interface output (consumed by T5): journal rows with each script's exit, its `cache:` lines, its wall time, gate 7's
empty diff, the `oracle-build.json` diff, and the warm-run `hit` counts.
