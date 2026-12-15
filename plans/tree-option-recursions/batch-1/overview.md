<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: mission start, probe harness, baseline measurements

The orchestrator does this batch alone. It produces `D_oracle` per configuration, the base probe sites, the timings for
the time cap, the D5 references, and the T5 go or skip. Batch 2 may start as soon as `D_oracle` is known for a track's
configurations and the harness smoke test passes. The D5 references for mrtree may still be running, detached, at that
point.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline-and-probe.md) | Harness, oracle ladders, base probes, timings, D5 references, T5 decision | orchestrator | the journal, README batch table, `$TMPDIR/tree-option-recursions/**` | — | [x] |
