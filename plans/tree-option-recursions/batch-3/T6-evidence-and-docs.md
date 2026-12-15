<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: evidence and docs

**Agent:** orchestrator. **Budget:** 150 min wall, mostly detached mrtree runs; run up to four side by side while
`uptime` stays ≤ 12.

## Task

1. **Stop-8 sites.** For each out-of-bundle frame a track reported (other than `internalWorked`, which is T5's), decide
   by stop 8. Either convert it serially with the batch-2 loop (one site, in a file no track wrote, every algorithm that
   calls it with its landed replays green afterwards), or leave it for the follow-up. Journal the choice.
2. **Final evidence (D1, D5).** For every configuration, on the final source, run on the default stack with no node
   flags at `D_oracle(config)`. The port must be `ok`, `compare.mts` against the T1 oracle output must pass (1e-6), and
   `cmp` against the T1 D5 reference must pass (byte-identical). Record the time, and the time of the D5 reference run,
   per configuration. A failure is stop 2 or 3. Journal one `evidence` row per algorithm.
3. **Corpus sweep, tree algorithms, converted against base**, as #67 did:
   `npx tsx packages/elk-engine/tools/corpus/ts-layout-compare.ts --algorithms mrtree,radial,vertiflex --shards 4`, run
   on the worktree and on the T1 base snapshot. Every case must keep its category and detail. #67's counts: mrtree 817
   `ok` and 89 `both-throw`; radial 540 `ok`, 1 accepted `mismatch` and 365 `both-throw`; vertiflex 352 `ok`, 553
   `both-throw` and 1 excluded. A changed case is stop 3.
4. **Docs.**
   - `docs/architecture/alg-trees.md` § 7:
     - add an "Explicit-stack loops (issue #166)" paragraph with the configurations, `D_oracle`, the sites converted and
       their test files;
     - rewrite the "Still verbatim" paragraph to keep only the D2 `verbatim` sites, with the reason, plus any
       `not needed` or `follow-up` row;
     - add the new sites to the input-depth table;
     - update the § 8 row for #166.
   - `docs/conformance.md`: the recursion bullet near `:2056-2060`, with the count of converted sites and that the
     option-gated ones are now converted, or which ones remain.
   - `docs/architecture/core-engine.md`, if T5 ran: one line under progress monitors saying `internalWorked` is a loop
     (AC6, #166), with the reason.
   - `plans/alg-trees/decision-journal.md`: append one closing row for #166 (never edit an earlier line).
   - Fill every Outcome cell of [sites.md](../sites.md).
5. Run `npx prettier --check` on the changed docs.

## Read-set

- The T1 to T5 journal rows.
- `docs/architecture/alg-trees.md:289-345` and `docs/conformance.md:2040-2066`.
- `docs/architecture/core-engine.md:20-90`.
- The last rows of `plans/alg-trees/decision-journal.md`, for the style of the closing row.

## Write-set

- `docs/architecture/alg-trees.md`, `docs/conformance.md`, `docs/architecture/core-engine.md` (only if T5 ran);
- `plans/alg-trees/decision-journal.md` (one appended row), [sites.md](../sites.md), the journal;
- a stop-8 site and its test, only if step 1 converts one (journaled).

## Acceptance criteria

- Given each of the 17 configurations, when run at `D_oracle` on the default stack, then it is `ok`, equals the oracle
  at 1e-6 and is `cmp`-identical to its D5 reference. Any other result is journaled as a partial with its issue.
- Given the tree corpus sweep on worktree and base, when compared, then every case has the same category and detail.
- Given the docs, when T6 ends, then no doc says an option-gated site is verbatim when it has been converted, and every
  sites.md row has an outcome.

**Observability:** N/A. **Rollback:** Reversible.
