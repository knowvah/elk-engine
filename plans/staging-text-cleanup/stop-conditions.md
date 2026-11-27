<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: staging-text-cleanup (auto-confirmed at planning, 2026-11-27)

These use the queue form. A stop that blocks only part of the work: check the standing rulings first, then run
`gh issue create --label needs-ruling` (one `cause:` label) naming the exact part, journal it, and finish the rest. A
stop that blocks the whole mission: journal it, commit the work as a temporary commit, and end with the driver's
halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** Any write outside the README's file table and `$TMPDIR` (the recorder's scratch
   output goes under `$TMPDIR`), including `~/git/knowvah/elk`, `$ELK_MODELS_DIR`, `~/.claude`, the main checkout or
   another repository. `ELK_VECTORS_CACHE=off` keeps the recorder out of `~/git/knowvah/elk-oracle/vector-cache`.
2. **Baseline red.** `npm run typecheck`, `npm run format:check` or the suites of the touched test files fail on the
   untouched tree.
3. **A decision contradicted.** A site's code turns out not to match the facts of sites.md (for example an arm that
   still throws), or D1-D5 cannot be followed as written. Partial: rewrite nothing at that site, journal it, and list
   it in the D3 follow-up issue.
4. **The recorder output differs** (D2, AD-13). `cmp` of the scratch `layered-order.json` with the committed ref
   fails. Diagnosis mode: a comment edit cannot change the output, so the cause is elsewhere (oracle stamp, inputs,
   load). Produce the artifact; never copy the scratch output over the ref. Revert the Java comment, file
   `needs-ruling` for A5 alone (`cause:tooling`), and finish the rest.
5. **A non-comment change.** D4 check 1 or 2 fails. Fix the edit so it is comment-only; if the stale text can only be
   fixed by a code or title change, revert it and list the site in the D3 follow-up issue.

## Mechanics

6. **Repeated failure.** The same gate fails twice in a row after fix attempts (a vitest "timed out in 5000ms" under
   load that passes when its file is rerun alone does not count): halt that task with the diagnosis so far.
7. **Load.** Before the recorder and the full-suite coverage run, check `uptime`; above 12, wait. Run both under
   `nice -n 10`, detached, and poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- The wording of each rewrite, within D1 (true now, no claim beyond the code or a measurement).
- Whether a site is history (keep) or a present-tense staged claim (rewrite); journal the call per site.
- Adding a grep hit sites.md lacks as a `C19+` row.
- Commenting new evidence on an existing open issue instead of filing, when the search finds one with the same cause.
- Reflowing a rewritten comment to the 120-column width the files use (Prettier does not wrap comments).
