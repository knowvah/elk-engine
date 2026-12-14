<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: describe the rows as landed

## Context

[D7](../decisions.md#d7): current prose says what is true now, history stays.

## Task

1. `docs/conformance.md`: the evidence entry of `layered-order.json` (`:1269-1277`: bytes, rows, counts), that of `layered-compound.json` (`:1774-1787`: bytes,
   rows, the `sites` family, test counts), and "The 25 handed-over arms" (`:1882-1912`): the 17 arms have rows. Correct the arm lines there against
   `tools/arm-search/arms.json`.
2. `docs/architecture/alg-layered.md:449` and `:478`; `alg-layered-compound.md:128-139`, `:288-293` (22 -> 26 ids), `:378`, `:400-409`;
   `alg-layered-loops.md:285-286`. Take every count from the refs and the test output, not from this brief.
3. `tools/arm-search/README.md:74`, `:119-132`, `tools/arm-search/north-south/README.md:23` and the comment `tools/arm-search/screen.spec.ts:12`: the table moved to
   `LayeredCompoundVectorsSiteRows.java`, and the rows are recorded.
4. Append a dated section to `plans/layered-compound/unreached.md`: the rows of § "Search outcomes" landed under the ruling on #156, with the ten ids and
   the result of the per-row check. Change no line above it.
5. `grep -rn '#156' docs packages/elk-engine/tools packages/elk-engine/src` and read each hit: none may still say "withheld" or "waits".

## Write-set

The files named above and the journal. Not `docs/architecture/overview.md`.

## Read-set

The passages named above.

## Acceptance criteria

- Given the grep of step 5, then every remaining hit describes the ruling as given.
- Given every number in an edited passage, when it is checked against its ref or test run, then it is right.
- Given `npm run docs:i18n-status` from the root, then no translated page became stale.

## Quality bar

- `npm run format:check` and `npm run docs:build` exit 0.
- Commit: `docs(layered): say that the arm search rows are recorded`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
