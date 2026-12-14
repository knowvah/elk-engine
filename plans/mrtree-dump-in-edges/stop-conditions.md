<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: mrtree-dump-in-edges (auto-confirmed at planning, 2026-12-13)

The queue rules in the system prompt win over this file. A stop on the whole mission: journal it, make a temporary commit, and end with the
driver's halted line and the question.

## Halts

1. **An old field moves**: a new ref with the two keys stripped is not byte-equal to the committed one.
2. **A quality gate stays red** after two fix attempts. The journal entry then holds the diagnosis (mechanism, origin, causal chain, ruled out).
3. **An existing assertion outside [D4](decisions.md#d4) has to change** and it is not an inventory (AD-13, R1).
4. **A write outside the README's file table**, `$TMPDIR` and the `gh` actions named in the tasks is needed.
5. **The oracle does not match** `8bca22f4` with patches 0001-0004, and a rebuild does not fix it.

## Stop on one row

6. **The port differs from the oracle on `in` or `direction`**, or an isolated replay of a graph that was refused before fails. Planning saw
   neither. First check the helper (the rebuild, then the dump). If the port is wrong, diagnose it, file it (`follow-up`,
   `cause:translation-gap`) with the row ids, leave those rows failing nowhere by a named skip that cites the issue, and finish the rest. Do not
   fix `src/` here.

## Not a stop, but diagnose first

- **A new ref differs from the predicted SHA-256.** Compare with the strip of halt 1 and by key. A different name, position or encoding of the two
  keys explains it: return to D1. Any other difference means that the recorder or the oracle changed.
- **`phase-sweep.test.ts` times out at 900 s in `npm run coverage`** and its log line says `mismatches=0`. It is the load of other processes
  (journal row `baseline`). Wait until `uptime` is below 12 and run the gate again; this is no fix attempt. Do not raise the limit.
- **The coverage gate reports an entry as `reached`.** The whole-pipeline replay ran these graphs already, so no gain is expected.

## Push forward without asking

- Name helpers and constants, and word comments, test titles and docs.
- Move another count that only follows the evidence (R1), with the journal row it asks for.
- Correct a stale count or line citation in a paragraph that this mission edits anyway.
