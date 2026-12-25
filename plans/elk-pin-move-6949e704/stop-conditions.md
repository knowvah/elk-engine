<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: elk-pin-move-6949e704 (auto-confirmed at planning, 2026-12-22)

## Halts (the whole mission)

1. **Writes outside the allowed set.** `../elk` may be written only by `build.sh`'s worktree metadata and by one
   `git -C ~/git/knowvah/elk worktree remove --force ~/git/knowvah/elk-oracle` (#248's grant), and that only after T1's
   acceptance criteria hold. No `prune`, `fetch`, `checkout` or cleanup there. If the removal is denied by the permission
   check, halt as blocked; do not delete the directory another way.
2. **The oracle does not build,** or `oracle-build.json` differs from the exit criterion. Diagnose from `.oracle-build.log`;
   a patch of 0001-0003 that does not apply is the maintainer's (AD-3). Never edit `build.sh` or a patch to force it.
3. **A font-metrics hit** in an in-scope plugin (runbook § 7.2). At planning the only hit was `TestConfiguration.java`.
4. **A ref, verdict or JUnit count change that no #248 row explains.** Diagnosis mode against the new oracle and `$B`. Do not
   commit that ref. Halt if the stamp tests then cannot go green.
5. **Only unanswered assertion changes (D4.2) are left red.** Finish everything else, commit unsquashed, and halt with the
   question and the patch path in the final line.
6. **A port that cannot reach a re-recorded row** after two fix attempts: halt that task with the diagnosis artifact.

## Partial stops (file `needs-ruling`, finish the rest)

7. A new TS finding in the corpus sweep that is no port defect (a proven last-ulp `Math.*` case or another irreducible cause).
8. A `.melk` regeneration that changes more than the three expected options (T3).
9. A shared surface changes: an export added to or removed from `src/index.ts` or `src/graphviz.ts`.

## Mechanics

10. **Load.** Above 12 on the 1-minute average, wait. At planning it stood between 19 and 127 from other programs. Never stop
    a process this mission did not start.
11. **The same gate fails twice in a row,** or one location is edited three times for the same check: halt that task with
    the diagnosis. A load timeout recognised by its message does not count.
12. **The knowvah/elk queue is active** (a Maven or JUnit process working in `~/git/knowvah/elk-fixes/`): wait before
    `build.sh`, which replaces the `0.13.0-SNAPSHOT` jars in `~/.m2`.

## Push-forward (decide and journal)

Recorder order; file and helper splits for the complexity limits (keep Java method boundaries traceable); T6-T10 inline or as
subagents; prose wording; renumbered Java line references; `follow-up` issues with one cause label; an ELK defect goes to
`knowvah/elk` under R2.
