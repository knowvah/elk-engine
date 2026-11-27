<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: verify and commit each group

**Owner:** orchestrator. **Budget:** 45 min (about 10 per group). **Decisions:** [D2](../decisions.md#d2)-[D5](../decisions.md#d5).

## Write-set

- each group's tables and `src/` write-set (corrections only)
- `plans/int32-wrap-audit/sites/README.md` (§ Summary)
- this mission's journal

## Steps, per group as it returns

1. **Coverage of rows.** Count the table rows' Java lines against the group's TSV: every row placed once. Journal the
   per-verdict counts.
2. **Converted hunks.** `git diff -- <group's src dirs>`: read every hunk beside its Java line. Check nesting order,
   Java grouping, no `double` subexpression wrapped, no non-`int` operand (a TS value that can be fractional or
   `Infinity` there is stop 3's mechanism even if no test caught it: revert that row, mark it `blocked`). Correct what
   is wrong; journal each correction (`deviation`).
3. **Kept rows.** Re-derive five `kept` rows per group from the Java (prefer `++`/`--` and unary `-` rows); a wrong
   verdict means rereading that agent's whole verdict class in the group.
4. **Wrap cases.** For each, confirm the red line is the JLS-unwrapped value and the derivation comment is right
   (D4). Rerun two of them against a scratch revert of the conversion to see the red yourself.
5. **Blocked and deferred rows.** For each `blocked` row, write the diagnosis artifact (mechanism, origin `file:line`,
   causal chain, ruled out) in the journal before anything else (stop 3). `deferred` rows go to T7's filing list.
6. **Gates.** `npm run typecheck`; `npx prettier --check` on the group's changed files; `npx vitest run` over every
   touched directory, plus the group's vector suites (for group C and D: `src/alg/layered/Layered*Vectors.test.ts`;
   for B: `src/alg/common`, `src/alg/*/` touched; for A: `src/core`, `src/graph`). Then `npm run complexity` and read
   its output for the touched files.
7. **Commit** with `git -c commit.gpgsign=false commit -F <file>`:
   `fix(<scope>): wrap java int arithmetic with int32` (scopes: A `core,graph`, B `alg`, C and D `layered`) or
   `docs(plans): tabulate java int arithmetic for <group>` when the group converted nothing.

After the last group: write `sites/README.md` § Summary (per bundle: rows, verdict counts, converted statements,
wrap cases; totals; blocked and deferred rows), prettier, commit with the T7 records or alone.

## Acceptance criteria

- Given each group's TSV and tables, when their Java lines are compared, then the sets are equal.
- Given every converted hunk, when read beside the Java, then it wraps exactly the Java `int` operations of the row.
- Given each group's commit, when the scoped suites run, then they are green and no existing expected value changed
  (`git diff <base> -- '*.test.ts'` shows only added cases).

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: one commit per group, revertible alone.
