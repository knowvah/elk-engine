<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: arm-search-rows (auto-confirmed at planning, 2026-12-13)

The queue rules in the system prompt win over this file. A stop on one row: take that row and its ids out, file the question, and finish the
other rows. A stop on the whole mission: journal it, make a temporary commit, and end with the driver's halted line and the question.

## Halts

1. **A base row changes**: a landed row of either ref differs in its bytes or its order after a recording.
2. **A quality gate stays red** after two fix attempts.
3. **A test can pass only by changing an expected value that is not an inventory** (AD-13). The three lists of the ruling and other counts or id
   lists (R1) are inventories.
4. **A write outside the README's file table**, `$TMPDIR` and the `gh` actions named in the tasks is needed.
5. **The oracle does not match** `8bca22f4` with patches 0001-0004, and a rebuild does not fix it.

## Stops on one row

6. **The port differs from the oracle on a new row.** Diagnose it (mechanism, origin, causal chain, ruled out), file it (`follow-up`,
   `cause:translation-gap`), and leave the row out. Do not fix `src/` here.
7. **A row no longer takes one of its arms.** Find out why before anything else. Do not drop the arm from a table to get green.

## Not a stop, but diagnose first

- **The recorded ref differs from the predicted SHA-256.** Compare rows by id with the refs of `71d29035`. A difference in position, header or
  whitespace is harmless: journal it. A difference inside one of the ten rows means the recorder input differs from November's: find it.

## Push forward without asking

- Name and word the new helpers, headers and test titles.
- Extend an inventory that the full suite turns up (R1), with the journal row it asks for.
- Word the docs, and correct a count or a line citation in a paragraph that this mission edits anyway.
- Correct counts of helper files ("five helper sources") where the split changes them.
