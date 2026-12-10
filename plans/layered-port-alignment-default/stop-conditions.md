<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: layered-port-alignment-default (auto-confirmed at planning, 2026-12-09)

These use the queue form, and the queue rules in the system prompt win over this file.

- **A stop that blocks only part of the work:** check the standing rulings first. Then run
  `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and finish the
  rest.
- **A stop that blocks the whole mission:** journal it, commit the work as a temporary commit, and end with the
  driver's halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** The allowed set is the README's file table, `$TMPDIR`, T4's write-set (its
   `accepted.json` entry only for an accepted CodeQL finding), and `gh`: one `knowvah/elk` issue, or under stop 2 a
   comment on the existing one; comments on #142; and the `follow-up` or `needs-ruling` issues that stops 4 and 5,
   the partial-stop form above and T4 step 2 name. A stale oracle is rebuilt only through
   `packages/elk-engine/tools/oracle/build.sh`, which writes `~/git/knowvah/elk-oracle` and the worktree metadata of
   `~/git/knowvah/elk` (the queue rules' one exception); a failed rebuild halts with its log, and a non-empty
   `8bca22f4..HEAD` log over the three plugins is journaled, not a halt (the oracle is built at the pin). Nothing else
   is written to `~/git/knowvah/elk`, `~/git/eclipse-elk/elk-models` or any `eclipse-elk` repository. A `src/`, test
   or ref change is a halt: this mission changes none.
2. **An existing fork report.** T1's search finds an open or closed `knowvah/elk` issue for the same defect. Comment
   the new evidence there instead of filing, journal it, and carry on with T3 using that number.
3. **The repro does not reproduce.** On the current oracle, the unset node no longer places its ports at the
   DISTRIBUTED positions, or node-level JUSTIFIED does not change them. Enter diagnosis mode: instrument
   `NodeContext.getPortAlignment` on the oracle (scratch copy, never the pinned tree) and find what changed. If the
   cause is not found, halt with the evidence.
4. **The port does not reproduce.** The scratch port run of T1 differs from the oracle beyond AD-4. That is a port
   defect, not this issue: diagnosis mode, then file `follow-up` with `cause:translation-gap` and halt.

## Triage (partial, then continue)

5. **Two consecutive failures of one gate.** Journal both outputs and the mechanism (diagnosis artifact). A failure in
   a file this mission did not touch is a baseline drift: file `follow-up` with `cause:tooling`, journal it, and halt
   if the gate cannot go green.
6. **`gh` fails** (auth, rate limit, a missing label). Retry once after 60 s. `gh issue create` is not idempotent: a
   timeout may follow a filed issue, so before re-running it search `knowvah/elk` (`--state all`) for the exact title
   and adopt a match instead of filing again; read and comment calls are retried as they are. Then journal it, naming
   the step that failed and the issue number if one was filed, keep the issue body in `fork-issue.md`, and halt with
   the question "file the drafted fork issue by hand?" (or, when the issue exists, "finish T2's remaining steps by
   hand?").

## Push forward (decide and journal)

- The shrink order, and which of several minimal repros to use (one is enough; report siblings in one line).
- The issue title (prefix `layered:`, one-line mechanism), the wording, and the slug in `**Branch:** \`fix/<slug>\``.
- The exact phrasing of the two doc additions.
- Whether to add a second repro for a north or south side (only if it adds information).
