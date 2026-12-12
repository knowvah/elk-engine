<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: vector-cache-key (auto-confirmed at planning, 2026-12-10)

These follow the queue form. If a stop blocks only part of the work, check the standing rulings first. Then run
`gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it and finish the rest.
If a stop blocks the whole mission, journal it, commit the work as a temporary commit, and end with the driver's halted
line, with the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** Any write outside the README's file table and `$TMPDIR`. Examples: a code
   line, not a marker comment, of any recorder; any `tools/vectors/*.sh` script other than `vector-cache.sh`;
   `tools/oracle/build.sh`; any file under `test/golden/refs/` that a recorder rewrites to different bytes;
   `~/git/knowvah/elk`; the main checkout; `~/.claude`. The one write to `~/git/knowvah/elk-oracle` is
   `build.sh --record-only` (D4), plus the cache entries the recorders write.
2. **Baseline does not reproduce.** Before T1, `npm test` or `npx vitest run test/vectors test/architecture` fails on
   the unedited tree. Enter diagnosis mode and halt with what was ruled out.
3. **A decision contradicted.** D1-D6 cannot be followed as written. For example, a whole program reads a file it
   cannot declare under D2's rules, or the maintainer has commented on #183 with another choice since planning.

## Partial or whole, by AD-13

4. **A frozen test or a ref.** `test/vectors/java-program.test.ts` or `test/architecture/elk-pin.fitness.test.ts` can
   pass only by changing an expected value. Or T4's cold run changes a byte under `test/golden/refs/`. Never edit the
   assertion, and never commit the ref. For a ref, enter diagnosis mode: a cache key cannot change what a JVM computes.
   So check first whether the base reproduces the ref cold (`ELK_VECTORS_CACHE=off` in a scratch
   `git worktree add --detach "$TMPDIR/…" <base>`). Then file `needs-ruling` (`cause:tooling`) naming the file and the
   first differing byte. A frozen test failing is a halt, since D1 depends on it.

## Mechanics

5. **`--record-only` changes more than `builtAt`** (D4 live proof), or it exits non-zero. Do not rebuild. Restore
   nothing by hand. Journal the diff, and skip live (a) with the reason, since the cold proof stands without it. If
   the identity changed (commit, patches, jars), every recorder is now cold against a different oracle: halt.
6. **Repeated failure.** The same gate fails twice in a row after fix attempts, or one location is edited three times
   in a row for the same check: halt that task, with the diagnosis so far. A vitest "timed out in 5000ms" under load
   that passes when its file is rerun alone does not count.
7. **Load.** Check `uptime` before every JVM run and before the full suite. Above 12, wait. Run under `nice -n 10`.
   Run long jobs detached, polled in the foreground for at most 9 minutes at a time. The load stays high for minutes
   after a coverage run (`.agent-notes/run-lines-name-scripts.md`), and that counts.

## Push-forward (decide and journal, do not stop)

- The marker's exact spelling, provided it is one prefix used by every program and the fitness test, and is parsed
  from the entry file only.
- The granularity of a declaration (a directory or its files), within D2's rule that it must never be narrower than
  what the program reads.
- The name of the new `vc_digest` part kind, and the wording of `vc_run`'s refusal lines.
- The wording and wrap of the doc edits and the runbook line (D5). The commit subject.
- One `follow-up` (one `cause:` label, not `queue:ready`) for any defect found outside #183, after searching open
  issues.
