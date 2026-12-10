<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: elk-pin-reader (auto-confirmed at planning, 2026-11-27)

These use the queue form. A stop that blocks only part of the work: check the standing rulings first, then run
`gh issue create --label needs-ruling` (one `cause:` label) naming the exact part, journal it, and finish the rest. A
stop that blocks the whole mission: journal it, commit the work as a temporary commit, and end with the driver's
halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** Any write outside the README's file table and `$TMPDIR`, including
   `~/git/knowvah/elk`, `~/git/knowvah/elk-oracle`, `$ELK_MODELS_DIR`, `~/.claude`, the main checkout or another
   repository. The mission runs no oracle, recorder or sweep.
2. **Baseline red.** `npm run typecheck`, `npm run format:check` or the README's affected-file vitest run fails on the
   untouched tree.
3. **A decision contradicted.** A site does not read the pin as `readFileSync(<root>/tools/oracle/ELK_COMMIT,
   'utf8').trim()` (a different root, no `trim`, a different encoding), or D1-D4 cannot be followed as written.
   Partial: leave that site, journal it with the difference, and name it in the T3 issue comment.
4. **A test changes.** Any test file count, test count, skip count or coverage figure differs from the baseline, or a
   title, assertion or expected value would have to change (AD-13). Diagnosis mode: a same-value refactor cannot change
   a count, so find the mechanism (an import cycle, a module-load side effect, a skipped `describe`). Never accept the
   difference.

## Mechanics

5. **Repeated failure.** The same gate fails twice in a row after fix attempts (a vitest "timed out in 5000ms" under
   load that passes when its file is rerun alone does not count): halt that task with the diagnosis so far.
6. **Load.** Before the full-suite coverage run, check `uptime`; above 12, wait. Run it under `nice -n 10`, detached,
   and poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- Adding a grep hit sites.md lacks, as a new row in the right group.
- Removing an import or a local constant the change leaves unused.
- Whether a fixture `mkdir` uses `path.dirname` of the constant or keeps its literal directory (C2, C3).
- Import order and line wrapping, as Prettier and the files' style decide.
- Commenting new evidence on an existing open issue instead of filing, when the search finds one with the same cause.
