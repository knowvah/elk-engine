<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: mission start, site confirmation, scan, oracle probes

One task, run by the orchestrator. Batch 2 starts when every row of [sites.md](../sites.md) is confirmed or `out`, and
the D5 probes have a result for each track's sites. A track whose probes are still running may start its tests, but
adds no call before its probe result (stop 3).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-confirm-and-probe.md) | Mission start; confirm each site against the Java; run the scan; oracle probes at 100,002 | orchestrator | the journal, [sites.md](../sites.md), `$TMPDIR/stack-depth-ruling/` | — | [x] |
