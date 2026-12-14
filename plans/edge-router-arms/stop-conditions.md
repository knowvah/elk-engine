<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: edge-router-arms (auto-confirmed at planning, 2026-12-13)

The queue rules in the system prompt win over this file.

## Halts

1. **An old row moves**: any change in `mrtree.json`, `mrtree-extra.json` or the first three rows of `mrtree-extra2.json`.
2. **The port differs from the oracle on a new row.** Planning saw no difference. Diagnose it first (mechanism, origin, causal chain, ruled out).
3. **A quality gate stays red** after two fix attempts. The journal then holds the diagnosis.
4. **An existing assertion outside [D4](decisions.md#d4) has to change** and it is not an inventory (AD-13, R1).
5. **A write outside the README's file table**, `$TMPDIR` and the `gh` actions named in the tasks is needed.
6. **The oracle does not match** `8bca22f4` with patches 0001-0004, and a rebuild does not fix it.

## Not a stop, but diagnose first

- **The new ref differs from the predicted SHA-256.** A different row id, shape name or order explains it. Any other difference means that the
  recorder or the oracle changed.
- **A test hits a wall-clock limit in `npm run coverage`** while other projects hold the load up (#236; `phase-sweep.test.ts` then logs
  `mismatches=0`). Wait until `uptime` is below 12 and run the gate again; this is no fix attempt. Do not raise a limit.

## Push forward without asking

- Word comments and docs. Correct a stale count or citation in a paragraph that this mission edits anyway.
- Lower a `baseline.json` entry that the coverage gate reports as `reached`.
