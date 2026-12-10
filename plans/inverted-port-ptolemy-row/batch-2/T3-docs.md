<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: docs

## Context

Two docs count the rows of `layered-order.json` and name its inputs. T2 changed both counts. Their oracle sha
(`8aaa3c14`) is also stale: the ref's header says `8bca22f4`.

## Task

Use T2's journaled values only.

1. `docs/conformance.md:1268-1275`: the ref's byte size, the oracle `8bca22f4`, the total row count, and the
   `models` count. Change "the nine vendored ptolemy models" to name the tenth, `ptango_cookies_Cookies` (#140, vendored
   under `order/realworld/`, with inverted edges for `InvertedPortProcessorTest`). Also update "replays all 808" to the
   new total.
2. `docs/architecture/alg-layered.md:386` (the `models/*` count and "the nine ptolemy models") and `:447` (the table row:
   rows, `models`, bytes, oracle, "replays all 808").
3. Search for any other prose that states these numbers:
   `grep -rn "808\|657\|3,761,948" docs docs-site --include=*.md`. Change only sites that describe `layered-order.json`,
   and journal each one.
4. Run `npx prettier --check` on both files.

## Write-set

- `docs/conformance.md`
- `docs/architecture/alg-layered.md`

## Read-set

- `docs/conformance.md:1257-1295`
- `docs/architecture/alg-layered.md:378-392, 440-450`
- `plans/inverted-port-ptolemy-row/decision-journal.md` (T2's values)

## Acceptance criteria

- Given both docs, when a reader looks up `layered-order.json`, then the row counts, byte size and oracle sha equal the
  committed ref's header and size.
- Given the `models` description, when read, then it names ten ptolemy models and says why the tenth was added.

## Observability

N/A: docs only.

## Rollback

Reversible: revert the commit.
