<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: conversions, one track per bundle, plus the core monitor

Up to four parallel subagents. The three bundles do not import each other (`test/architecture/bundle-deps.json`), and
`BasicProgressMonitor` belongs to T5 alone, so the write-sets are disjoint. T4 and T5 interact only through probes.
After T4's conversions the mrtree weighting configurations overflow in `internalWorked`. T4 then reports those
configurations as "waiting on T5", and the orchestrator reruns their probes once T5 lands.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-vertiflex.md) | vertiflex V-BEND | `claude` (opus) | `RelativeXPlacer.ts`, new `RelativeXPlacer.bent.explicit-stack.test.ts`, `BendEdgeRouter.ts`, new `BendEdgeRouter.explicit-stack.test.ts`, `test/helpers/vertiflex-tree-fixtures.ts` (additive) | T1 | [x] |
| [T3](T3-radial.md) | radial R-LEAF, R-POLAR, R-RCOMP, R-WCOMP | `claude` (opus) | `RadialUtil.ts`, `PolarCoordinateSorter.ts`, `RadialCompaction.ts`, `AnnulusWedgeCompaction.ts`, a new `*.explicit-stack.test.ts` per class, `test/helpers/radial-tree-fixtures.ts` (additive) | T1 | [x] |
| [T4](T4-mrtree.md) | mrtree M-FAN, M-DESC, M-CONS, M-LEAN | `claude` (opus) | `NodeOrderer.ts`, `TreeUtil.ts` (optional sibling `TreeUtilLeftMost.ts`), new `NodeOrderer.explicit-stack.test.ts` and `TreeUtil.explicit-stack.test.ts`, `test/helpers/mrtree-tree-fixtures.ts` (additive) | T1 | [x] |
| [T5](T5-core-monitor.md) | `BasicProgressMonitor.internalWorked` (only if T1 says `go`) | `claude` (opus) | `src/core/util/BasicProgressMonitor.ts`, new `BasicProgressMonitor.explicit-stack.test.ts` | T1 | [x] |

All paths are under `packages/elk-engine/`. Source paths are under `src/alg/<bundle>/` (see each task).

## The loop (T2, T3, T4)

1. Probe the track's configurations at `D_oracle` with the T1 harness on the default stack. All `ok`: go to step 5.
2. Take the innermost repeating frame in the track's bundle as the site. A frame in `BasicProgressMonitor` goes to T5
   (report it). Any other frame outside the bundle is stop 8.
3. Write the site's `*.explicit-stack.test.ts` first (D4). Run it: the deep case must fail with `RangeError` before the
   change, and the twin-equality cases must pass against the recursive port. Then convert (D3) and run it again: all
   pass.
4. Run the bundle's tests,
   `npx vitest run packages/elk-engine/src/alg/<bundle> packages/elk-engine/test/helpers/<bundle>-*.test.ts`, including
   the landed replays: all must pass unchanged. Update the site's row in your report. Go to step 1.
5. Final probe per configuration at `D_oracle`: TS `ok`. Leave the oracle comparison and the D5 `cmp` to T6. Run the new
   test files once under `--jitless` (`npx vitest run <files> --pool=forks --execArgv=--jitless`) and quote the result.

## Common rules (include in every subagent prompt)

- The prompt is the task file, plus:
  - [decisions.md](../decisions.md) D0 to D9 and [stop-conditions.md](../stop-conditions.md);
  - the track's rows of [sites.md](../sites.md);
  - the T1 journal rows (`D_oracle`, base frames, harness paths and commands);
  - `.agent-notes/tree-recursion-depth.md`;
  - the Opus scope compensation of `~/.claude/rules/model-routing.md`;
  - the CLAUDE.md sections "The Java Is Sacred", "Tests Are Immutable", "Translation Rules" and "Layout & Naming".
- Read the Java of each site at `~/git/knowvah/elk` (read only) before converting it. Keep the `@see` tags. A new helper
  file carries the SPDX header and an `@see` to the same Java file.
- Write only your write-set. Never run the full suite or `npm run coverage`, and never `git commit`, `git stash` or
  `gh`. Never edit an existing test's assertions or `test/golden/refs/**`. Run probes under `nice -n 10` after `uptime`
  (wait above 12).
- After each site, run `npm run typecheck`, `npx prettier --check <changed files>` and `npm run complexity`, and read
  the complexity report, not the exit code. A colocated test file stays under 500 lines; split it per D4.
- Report a structured result, with no prose:
  - a site table: site, probe that named it, test file, twin-equality count, deep depth, endless or limit case, result;
  - per configuration, the final probe status at `D_oracle`;
  - the jitless run;
  - any stop, with its diagnosis artifact.

The orchestrator commits each track's work (one commit per track, or per site if it was reported that way) and fills
[sites.md](../sites.md). Run the tracks in one message as parallel `Agent` calls. If the headless session forces the
foreground, run them side by side as #76 did; otherwise run T4 first, then T5, T2 and T3.

**Observability (all four):** N/A, no new observable operations. **Rollback (all four):** Reversible: reverting a
conversion restores the verbatim recursion. No data or contract changes.
