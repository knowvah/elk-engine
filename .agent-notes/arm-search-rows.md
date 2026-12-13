<!-- SPDX-License-Identifier: EPL-2.0 -->

# arm-search-rows (issue #156)

## Observation: a recording kept under a tag predicts a later ref byte for byte

- **Context**: Landing ten rows that an earlier mission had recorded and withheld.
- **Finding**: The earlier mission's refs were still in git under its local pre-squash tag. With the same pin, patches and row encoding,
  putting those rows into today's refs and correcting `rowCounts` gave files whose SHA-256 the new recordings matched exactly.
- **Impact**: For rows that were recorded before, build the predicted ref first. A different hash then points at the recorder input. The
  prediction is a cross-check only; the committed ref comes from the recorder. The tags are local, so this works on one machine.
- **Confidence**: High

## Observation: a recorder helper over 500 lines gets a new helper class

- **Context**: `LayeredOrderVectorsScenarios.java` (664 lines) and `LayeredCompoundVectorsSites.java` (564) needed more rows. The edit
  hook of this machine refuses to lengthen a file over 500 lines; the repository's own cap for a helper is 1,000
  (`docs/architecture/elk-upgrade.md` § 7).
- **Finding**: A new class in the chain of superclasses is enough: `jp_sources` compiles every `*.java` of the helper directory and the
  cache salt covers the same list, so no script changes. The "Helper k of n" lines and the list in the entry file's header are prose that
  nothing checks.
  A helper that holds only constants fails `npm run codeql` (`java/constants-only-interface`), so the table sits beside `site()`, which
  reads its rows.
- **Impact**: Add rows to `LayeredOrderVectorsArmSearch.java` or `LayeredCompoundVectorsSiteRows.java`, or add another class. The docs
  count the helper files (`docs/architecture/alg-layered*.md`).
- **Confidence**: High

## Observation: an arm table is named in prose in several places

- **Context**: Adding `test/helpers/layered-order-search-arms.json`.
- **Finding**: `docs/translation-rules.md` and `docs/architecture/elk-upgrade.md` count and list the tables that name source lines, and
  the runbook lists the tests to run after a port edit. No test ties that prose to the tables.
- **Impact**: A fifth table has to be added to both pages and to the header of `test/helpers/source-arms.ts`.
- **Confidence**: High
