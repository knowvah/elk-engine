<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: compound-models-rows (auto-confirmed at planning, 2026-12-14)

The queue rules in the system prompt win over this file. A stop on the whole mission: journal it, make a temporary commit, and end with the
driver's halted line and the question.

## Halts

1. **A base row changes**: one of the 561 landed rows differs in its bytes or its order after a recording.
2. **A quality gate stays red** after two fix attempts.
3. **A test can pass only by changing an expected value** other than the two inventories of [D2](decisions.md#d2) (AD-13). Another count or id
   list that a full run turns up falls under R1: change it with the evidence and journal the old value, the new value and the reason.
4. **`layered-compound-replay-ref.test.ts` fails** with the six rows. It passed at planning.
5. **A write outside the README's file table**, `$TMPDIR` and the `gh` actions named in the tasks is needed.
6. **The oracle does not match** `8bca22f4` with patches 0001-0004, and a rebuild does not fix it.
7. **The port differs from the oracle on a new row.** Diagnose it (mechanism, origin, causal chain, ruled out) and file it; do not fix `src/` here.

## Not a stop, but diagnose first

- **The recorded ref differs from the predicted SHA-256.** Compare rows by id. A difference inside one of the six rows means the recorder input
  differs from the withheld patch.

## If the maintainer has ruled on the 18 rows

Read the comments of #165 at mission start. If the maintainer answered there that the 18 rows may land with the two checks changed, apply the
withheld patch in T1 too, expect the first SHA-256 of [decisions.md](decisions.md#measured-at-planning), and file nothing. Any other answer wins over D1 as written.

## Push forward without asking

- Word the header, the comments, the docs and the question.
- Correct a count or a line citation in a paragraph that this mission edits anyway.
