<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the question on the 18 rows, and the docs

## Context

[D1](../decisions.md#d1), [D4](../decisions.md#d4) and [D5](../decisions.md#d5) apply. If stop-conditions § "If the maintainer has ruled" holds, skip steps 1 and 2.

## Task

1. Check the withheld patch against the tree of T1 with `git apply --check plans/compound-models-rows/withheld/resizer-models-rows.patch` from the repository root. It was made
   against a scratch copy with the same code; if your wording moved its context, make it again from the three files. Apply it in a scratch copy, record there
   and run the suites of [decisions.md](../decisions.md#measured-at-planning) item 4, so that the issue states today's result.
2. Search first (`gh issue list --state open --search "layered-compound-replay-ref"`), then `gh issue create` with labels `needs-ruling` and `cause:evidence-gap`.
   Start the body with **"Ruling needed:"** and one question: may the two structural checks take runs whose engine root is not the compound graph? Give both
   options (change them as the patch does and land the 18 rows; or keep them, and the rows stay withheld), the mechanism, the 18 row ids, the patch path, and what the
   rows add over the `sites` rows `resizerTopLevel*` (the tree right after the resizer, and the flat root's stops; no mutant that only they catch). Say that #165 named one
   failing test and that there are four. Recommend the first option, since both checks stay strict.
3. `docs/architecture/alg-layered-compound.md`: the ref's bytes and row count (§ 3), the `models` line of the group table (79, with the inline `evidence` run 6), the passage
   "The `models` form the issue names … is withheld" (the thickness form landed, the resizer form waits for the new issue), § 5 "26 ids", and the "Rows" line of
   § 8 (`models` 79, the test count of `LayeredCompoundVectors.test.ts`, 569 at planning).
4. `docs/conformance.md`: the same figures in the 7h "Evidence" list (by processor: resizer 44, preprocessor 11, postprocessor 11, `LAYER_SWEEP` 10, the others
   unchanged) and the "**Withheld.**" item of the #60 block.
5. Append to `plans/layered-compound/unreached.md` a section "Merged thickness at its stops (issue #165, compound-models-rows, <date>)": the six rows, what they show, the
   inventories that grew, and the 18 rows with the new issue's number.
6. `grep -rn "#165\|12,671,618\|561 rows" docs packages/elk-engine/src packages/elk-engine/test packages/elk-engine/tools --include='*.md' --include='*.ts' --include='*.java'`
   for what is left. Leave `docs/architecture/overview.md` alone. `npm run docs:i18n-status` must not show a stale page that was not stale at the base.

## Write-set

The two docs pages, `plans/layered-compound/unreached.md` (append), `plans/compound-models-rows/withheld/`, the journal, one GitHub issue.

## Read-set

`alg-layered-compound.md:124-215`, `:284-292`, `:374-380`; `conformance.md:1770-1790`, `:1925-1947`; the last section of `unreached.md`.

## Interface output

The number of the new issue, used by T3.

## Acceptance criteria

- Given the new issue, when the maintainer reads only its first paragraph, then the question and both options are clear, and it carries `needs-ruling` and exactly one cause label.
- Given the two pages, then every count equals the committed ref, and neither says that #165 waits for a ruling.
- Given `git diff` of `unreached.md`, then it only adds lines.

## Quality bar

- `npx prettier --check` on the changed files.
- Commit: `docs(layered): describe the thickness stops and the rows that wait`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit; close the issue).
