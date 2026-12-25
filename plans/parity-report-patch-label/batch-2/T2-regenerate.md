<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: regenerate `docs/parity-report.md` by script

## Context

The committed report was made from the oracle sweep of 2026-12-09, before the oracle listed Graphviz. D4 keeps that sweep. Runbook:
`docs/architecture/parity-dashboard.md` § 7, steps 1 and 3-5. **Skip its step 2** (stop 3, #256).

## Task

Commands run from `packages/elk-engine`.

1. Load at 12 or less. `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-final.json"`: exit 1, 18,930 cases, one
   finding, the accepted radial case of #68. `ps` then shows no `ts-layout-worker`.
2. `npx tsx tools/corpus/parity-report.ts --write --ts-summary "$TMPDIR/ts-final.json"`: exit 0. The same command without `--write`:
   exit 0.
3. **Check `git diff docs/parity-report.md`** against this list, and journal it:

   | Change | Expected |
   | ---- | ---- |
   | Intro | "plus the patches listed"; line breaks may move |
   | Header | the label; the same four patch names |
   | `TS sweep:` header line | at most the wall time |
   | `## Matrix` | five new rows `graphviz.*`, every cell a "no …" text or "not in TS sweep" |
   | Models-per-folder table | five new rows `graphviz.*`, all empty cells |
   | `## TS sweep` | timing columns only |

   Compare the other rows by script, not by eye: every old row of the matrix and of the folder table is still there byte for byte,
   and every `## TS sweep` row is equal apart from its timing columns. The findings section is unchanged. Anything else is stop 2.
4. `docs/conformance.md`, the paragraph at line 132 ("The full sweep cache and `docs/parity-report.md` were regenerated …"): add one
   sentence. The report was regenerated again on the day's date (#209) from the same oracle sweep: verdicts unchanged, plus a row
   without cases for each of the five Graphviz algorithms that the oracle lists since 2026-12-16 (#256).
5. `.agent-notes/ts-summary-oracle-identity.md`, last sentence of **Impact** ("The regeneration belongs to #209"): say that #209 did
   it, and that a new full oracle sweep would add the Graphviz cases (#256).
6. `npx prettier --check` on the two hand-edited files; `npx vitest run test/docs` from the package. Temporary commit.

## Write-set

`docs/parity-report.md` (by script only), `docs/conformance.md`, `.agent-notes/ts-summary-oracle-identity.md`, the journal.

## Read-set

[decisions.md](../decisions.md) D4, D5; `docs/conformance.md:130-136`; `docs/architecture/parity-dashboard.md` § 7; the agent note.

## Interface contracts

Input: T1's label. Output: none.

## Acceptance criteria

- Given the default sweep and a fresh TS summary, when the report is written, then the check without `--write` exits 0.
- Given the old and the new report, when their rows are compared, then no count, percentage or finding of an existing row moved.
- Given the sweep directory, when the task ends, then its `summary.json` and `results.jsonl` still have their old modification times.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
