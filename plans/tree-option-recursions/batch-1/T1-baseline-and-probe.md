<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: probe harness and baseline measurements

**Agent:** orchestrator. **Budget:** 120 min wall, most of it detached JVM and mrtree runs. **Commit:** none; the
journal rows land with the squash.

## Context

Issue #166 lists recursions that #67 left verbatim because its six default-option shapes did not overflow in them. The
planning probes (journal, `plan` rows) show that on the base every lead-list site except `findRootOfNode` overflows at
scaled depth, and `recursiveBentlinePlacement` overflows at a real 10,000. Whether the **oracle** completes these
configurations, and how deep, is not yet known. That number is the bar (D1).

## Task

1. **Harness (D6).** Copy #67's harness (`plans/tree-recursion-depth/decision-journal.md` from line 41) to
   `$TMPDIR/tree-option-recursions/probe/`. Update its paths to AD-18 (`packages/elk-engine/tools/...`). Give `gen.mts`
   an options argument and the `lean` shape (D1). Run a smoke test of one configuration per algorithm at 200 through the
   oracle and the base port, and compare them at 1e-6.
2. **Oracle ladders (D1).** Check `uptime` first; if it is above 12, wait. Run under `nice -n 10`, detached with
   `nohup ... ; echo "exit $?"`, and poll for at most 9 minutes at a time.
   - For each of the 17 configurations, run two ladders, each one JVM ascending over 2,000, 4,000, 6,000, 8,000 and
     10,000, each case with its timing.
   - Up to four ladders may run side by side while `uptime` stays ≤ 12.
   - Run mrtree last; first time 2,000 and 4,000 on the oracle and on the base port, then apply the time cap before the
     higher rungs.
   - Record `D_oracle(config)` and the raw rows.
3. **Base probes.** For each configuration, probe the base at `D_oracle` on the default stack. For mrtree, use a scaled
   probe first (`--stack-size=140` at 1,500), then one real run. Record per configuration `ok`, or the overflow with its
   innermost repeating `src/` frame. Compare the result with [sites.md](../sites.md)'s planning column. A configuration
   that is already `ok` needs no track work.
4. **T5 decision (D8).** Run `monitor.mts` (planning) on the base at `D_oracle` for each mrtree weighting configuration.
   If any chain overflows, T5 goes; otherwise T5 is skipped. Journal the decision.
5. **D5 references.** Make a `git archive caa9e037` snapshot under `$TMPDIR/tree-option-recursions/base/` with
   `node_modules` linked. Run every configuration at `D_oracle` with `node --stack-size=7000`, adding
   `--max-old-space-size=48000` for mrtree if the heap runs out. Keep the outputs under `ref/` with their `shasum`, and
   compare each against the oracle output at 1e-6 (stop 2). The mrtree references may run on, detached, while batch 2
   works.
6. **Journal.** Record the harness diffs verbatim, both ladders per configuration, the time-cap fits, the base probe
   frames, the T5 decision, the D5 settings and hashes, the stop-2 results, and the pinned-Java check:
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.{mrtree,radial,vertiflex} plugins/org.eclipse.elk.core`.
   It was empty at planning.
7. Mark batch 1 `[x]` in the README.

## Read-set

- [decisions.md](../decisions.md) D1, D5, D6 and D8.
- `gh issue view 166`.
- `plans/tree-recursion-depth/decision-journal.md:41-250` (harness) and its T1 rows (`:13-19`).
- `.agent-notes/tree-recursion-depth.md` and `.agent-notes/component-dfs-depth.md`.
- `packages/elk-engine/tools/oracle/run.sh:1-30`.
- `packages/elk-engine/tools/corpus/ts-layout-pipeline.ts:93-120`.
- `packages/elk-engine/test/golden/compare-json.ts`.

## Write-set

`plans/tree-option-recursions/decision-journal.md`, the README batch table and `$TMPDIR/tree-option-recursions/**`.

## Interface outputs (consumed by T2 to T6)

- `D_oracle` per configuration (number), and whether it is a stack bar or a time bar.
- The base probe result per configuration: `ok`, or `{ frame: "<file>:<line> <method>" }`.
- The harness paths: `gen.mts`, `ts-run.mts`, `compare.mts`, `oracle.sh`, and the scaled-probe command per bundle.
- The D5 reference path and `shasum` per configuration.
- T5: `go` or `skip`, with the chain depth that decided it.

## Acceptance criteria

- Given the two ladders per configuration, when T1 ends, then the journal holds `D_oracle` for all 17 configurations
  with the raw per-depth status and order.
- Given the base, when probed at `D_oracle`, then each configuration's status and innermost frame is journaled.
- Given the raised stack, when the base runs at `D_oracle`, then each configuration has a reference output with its hash
  and an oracle comparison result (mrtree may finish during batch 2).
- Given the harness, when T1 ends, then its changed text is in the journal and no harness file is under the repository.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible; nothing is committed.
