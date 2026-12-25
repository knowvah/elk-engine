<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: evidence sweep, regenerated report, docs

## Context

Runbook: `docs/architecture/parity-dashboard.md` § 7. Its step 2 runs here into a scratch directory only (stop 1).

## Task

Commands run from `packages/elk-engine`. Wait for a load of 12 or less before each sweep.

1. **Evidence sweep,** detached:
   `JAVA_TOOL_OPTIONS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2" nice -n 10 tools/oracle/sweep.sh --out "$TMPDIR/sweep-256"`.
   Expected: exit 0, 18,930 cases, no `oracle-error`. Compare `caseId` and `verdict` of its `results.jsonl` with the default sweep's by
   script, in both directions: no difference. `random` is the one algorithm with `nondeterministic` cases (372). The single `vertiflex` `timeout`
   also depends on load; if only such a case differs, rerun it alone before calling it stop 2.
2. **TS sweep** over the default directory: `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-final.json"`. Expected: exit 1,
   18,930 cases, one finding, the accepted radial case of #68. `ps` then shows no `ts-layout-worker` of this run.
3. **Report:** `npx tsx tools/corpus/parity-report.ts --write --ts-summary "$TMPDIR/ts-final.json"`, exit 0; the same without `--write`, exit 0.
   Check `git diff docs/parity-report.md` by script and journal it. Allowed: the new section; the `TS sweep:` header line; the `TS ms` column
   of `## TS sweep`. Anything else is stop 3.
4. **Docs:**
   - `docs/conformance.md`, the paragraph at line 132: one sentence for this regeneration (#256): same oracle sweep, same verdicts, a new
     section.
   - `docs/conformance.md` § 1a: the retarget row and line 161. The oracle lists 19 ids; the sweep plans the 14 its harness can run; say why.
   - `docs/architecture/parity-dashboard.md` § 5: replace the text on the `graphviz.*` rows, which says a new full sweep would end them as
     `oracle-error`; name the new section.
   - `tools/oracle/README.md`, the corpus sweep paragraph: one sentence on the algorithms left out.
   - `.agent-notes/ts-summary-oracle-identity.md`, last sentence of **Impact**: the same correction.
5. Check that the default sweep's `summary.json` and `results.jsonl` keep their modification times, then delete `$TMPDIR/sweep-256` (about
   860 MB, made by step 1).
6. `npx prettier --check` on the hand-edited files; `npx vitest run test/docs`. Temporary commit.

## Write-set

`docs/parity-report.md` (by script only), `docs/conformance.md`, `docs/architecture/parity-dashboard.md`,
`packages/elk-engine/tools/oracle/README.md`, `.agent-notes/ts-summary-oracle-identity.md`, the journal.

## Read-set

[decisions.md](../decisions.md) D3-D5; `docs/conformance.md:126-168`; `docs/architecture/parity-dashboard.md:153-168` and § 7;
`packages/elk-engine/tools/oracle/README.md:114-133`; the agent note.

## Interface contracts

Inputs: T1's plan and T2's section. Output: none.

## Acceptance criteria

- Given the evidence sweep, when it ends, then the exit code is 0 and its cases and verdicts equal the default sweep's.
- Given the old and the new report, when their rows are compared, then no count, percentage or finding moved.
- Given the docs, when they are searched for `#256` and "14 today", then no sentence still says that a full sweep fails on Graphviz.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
