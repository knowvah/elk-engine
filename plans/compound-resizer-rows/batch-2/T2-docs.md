<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: docs and notes

## Context

The pages under `docs/` give the ref's figures and call the 18 rows withheld. [D4](../decisions.md#d4-plans-history-stays) applies: `plans/` only gains text.

## Task

1. `docs/architecture/alg-layered-compound.md`:
   - § 3: the ref's bytes and row count (`:131-132`); the `models` line of the group table (97; the inline graphs `evidence` 24: thickness 6, resizer 18).
   - § 3, the stop and tree description (`:141-150`): the tree of a `models` stop is the tree of its own layered run, so under a flat engine root it starts
     at the compound node, or holds the root alone, and `crossHierarchyMap` is null in the flat run.
   - § 3, "The three `resizerTopLevel*` rows are the only rows whose engine root is not the compound graph" (`:206`): the 18 new rows join them.
   - § 3, "**Withheld: the resizer runs.**" (`:220-224`): replace it by what the rows show (EAST `(288, 18)` and SOUTH `(98, 238)` right after the resizer
     of `c`; read the values from the ref), what the two checks require now, and the ruling (#237).
   - § 5 (`:282`): the rows that came after mission 7h now include the 18.
   - § 8, the "Rows" line (`:391`): 97 and T1's test count, with #237 in the label.
2. `docs/conformance.md`: the same figures in the 7h "Evidence" list (`:1816-1827`; by processor, see
   [decisions.md](../decisions.md#measured-at-planning) item 7), "The `models` form" (`:1997`) and the "**Withheld.**" item (`:2000-2003`), which goes.
3. Append to `plans/layered-compound/unreached.md` a section "The resizer runs (issue #237, compound-resizer-rows, <date>)": the two graphs, the 18 row ids, what
   they observe (the mutants of decisions item 6), the changed checks and the ruling, the inventory 11 → 14.
4. `.agent-notes/compound-models-rows.md`: "Open question: #237" and "fails those two checks until #237 is answered" are outdated. Say what holds now: a new
   `models` graph with a flat engine root passes both checks. Leave the rest.
5. `git grep -n "#237\|12,772,159\|567 rows\|(569 tests" -- . ':!plans'` for what is left. `npm run docs:i18n-status` must not name a stale page that was
   not stale at the base (`guide/architecture.md` was, in 23 locales).

## Write-set

`docs/architecture/alg-layered-compound.md`, `docs/conformance.md`, `plans/layered-compound/unreached.md` (append), `.agent-notes/compound-models-rows.md`, the journal.

## Read-set

The line ranges above; the last section of `unreached.md`.

## Interface input

T1's bytes, row counts and test counts.

## Acceptance criteria

- Given the two pages, when their figures are compared with the committed ref by script, then bytes, rows per group and `models` rows per processor agree.
- Given step 5's search, then nothing outside `plans/` says that the rows are withheld or that #237 waits for a ruling.
- Given `git diff <base> -- plans/layered-compound/unreached.md`, then it only adds lines.

## Quality bar

- `npx prettier --check` on the changed pages; `npx vitest run packages/elk-engine/test/docs`.
- Commit: `docs(layered): describe the resizer runs of the compound ref`.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
