<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: mission start, site confirmation, scan, oracle probes

**Agent:** orchestrator. **Budget:** 90 min, most of it detached JVM runs.

## Task

1. **Mission start**, as the [README](../README.md#mission-start) says: the brief commit, the base sha, the oracle
   check, `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.{layered,common,spore}`
   (journal it; for each in-scope Java method, `git -C ~/git/knowvah/elk log -L` or `-S` on its name shows whether a
   later commit touches it. A touch is journaled; the pin stays the spec).
2. **Confirm each row** of [sites.md](../sites.md) against the pinned Java (`$ELK_SOURCE_DIR`, default `../elk`):
   record the Java `File.java:line` of the method and of its self-call (or tail call), and the port loop's frame-push
   lines. A row that is iterative in the Java becomes `out` (stop 5).
3. **Run the scan** of [sites.md § Scan](../sites.md#scan) and classify every hit (stop 5). Journal the output.
4. **Oracle probes** (D5). Under `$TMPDIR/stack-depth-ruling/probe/`:
   - Write a generator for a layered path of `N` nodes (`n0 → n1 → … → n(N-1)`) as ELK JSON or `.elkt`, with an
     optional option map. Write a spore compaction chain the same way, after the shape #76's recorder used (read
     `plans/spore-recursion-depth/` for it).
   - For each configuration of D5, run `packages/elk-engine/tools/oracle/run.sh <out> <file>` (read the script's usage
     first; `--cases` takes several inputs in one JVM) at `N` = 100,002. Run under `nice -n 10`, detached, after
     `uptime` ≤ 12, with a 20-minute cap per configuration (`ELK_SWEEP_TIMEOUT_MS=1200000`: the default per-case bound is 30 s, and a
     JVM that hits it exits 75 and restarts).
   - Record per configuration: the exception class, the topmost repeating Java frame (the overflowing method), and the
     time. A configuration that times out or runs out of memory is journaled as such. It is evidence of "does not lay
     out", but name the phase if the output shows it.
   - Map each site to the probe that reached it, or to the frame-bound argument (MEDIUM) if no probe did.
5. Fill the `sites.md` columns T1 owns. Mark batch 1 `[x]`.

## Write-set

The journal, [sites.md](../sites.md), scratch files under `$TMPDIR/stack-depth-ruling/`.

## Read-set

- [decisions.md](../decisions.md) D2, D5; [sites.md](../sites.md).
- The Java for each row: `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/...`, and the matching
  `alg.common` and `alg.spore` paths.
- `packages/elk-engine/tools/oracle/run.sh`, `tools/oracle/harness/TimedRunner.java` (read only).
- `.agent-notes/component-dfs-depth.md` (cold versus warm JVM: a cold JVM overflows sooner, which only strengthens
  D5).

## Acceptance criteria

- Given each row of sites.md, when T1 ends, then the row names the Java method's line and self-call line, or is `out`
  with the Java line that shows it is iterative.
- Given the D5 configurations, when the probes end, then each has a journaled result (exception class and frame, or
  timeout/OOM), and every in-scope site maps to a probe or to the MEDIUM bound.
- Given a probe that completes at 100,002, when T1 ends, then stop 3 is journaled and its sites are marked `stop-3`.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (nothing committed but the journal).
