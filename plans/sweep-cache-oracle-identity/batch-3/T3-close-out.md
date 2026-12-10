<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Context

T1 landed the oracle check, and T2 the fresh sweep and report. Three doc sites still describe the stale cache or the old
data flow, and #108, #139 and the D4 follow-ups need their `gh` writes.

## Task

1. **Docs ([D5](../decisions.md#d5)).**
   - `docs/conformance.md:128-129`: replace the "predate the patch" sentence with the fresh state (date, 880 `ok` / 26
     `throws`, regenerated report).
   - `docs/conformance.md` § 3, at `:425`: the `oracle` field of `summary.json`, the writer's pin check, and the readers'
     refusal with its remedy.
   - `docs/architecture/parity-dashboard.md:30-50`: add `oracle-build.json` as a participant, read by `sweep.ts`,
     `ts-layout-compare` and `parity-report.ts`, with the check labelled on the reader arrows. Keep PlantUML.
   - Leave the historical sites D5 names as they are.
2. **Follow-ups ([D4](../decisions.md#d4)).** For each, first run
   `gh issue list --state open --search "<symbol>"` (`assertSameCommits`, `seam patches`). Comment on a match.
   Otherwise run `gh issue create --label follow-up --label <cause>` with the mechanism and `file:line`. Journal the
   numbers.
3. **Gates.** Run queue gates 1-7 and the § 6 corpus gates as the README lists them. Journal each result: the counts,
   coverage figures, typedoc warnings, CodeQL, gate 7, census, and generated stability.
4. **Roadmap.** Append `## Revision 2026-12-<dd> (sweep-cache-oracle-identity)` to `plans/roadmap.md`, as earlier
   revisions do. Never edit an earlier line.
5. **Notes.** Write `.agent-notes/sweep-cache-oracle-identity.md` for anything novel, for example the corpus sweep
   being the one oracle cache keyed without `oracle-build.json`. If nothing is novel, journal that instead.
6. **README summary.** Add `## Mission summary (<date>)` to this brief's README, and tick the batch rows.
7. **Squash.** Follow README § Landing: tag `sweep-cache-oracle-identity/pre-squash`, run `git reset --soft <base>`,
   and make one commit through `-F <file>` with `Refs: #139`.
8. **Comments ([D6](../decisions.md#d6)).**
   - On #108: the fresh `NaN` throw count (26), the case that left the set, and the squash sha.
   - On #139: the D2 mechanism, T2's counts, the follow-up numbers and the squash sha.

   Change no labels.

## Write-set

- `docs/conformance.md`
- `docs/architecture/parity-dashboard.md`
- `plans/roadmap.md` (append)
- `plans/sweep-cache-oracle-identity/README.md` (summary, checkboxes) and `batch-*/overview.md` (Done column)
- `plans/sweep-cache-oracle-identity/decision-journal.md` (append)
- `.agent-notes/sweep-cache-oracle-identity.md` (create)
- `packages/elk-engine/tools/codeql/accepted.json` (only for an accepted finding, journaled)

## Read-set

- `docs/conformance.md:115-130,420-436`
- `docs/architecture/parity-dashboard.md:20-55`
- The tail of `plans/roadmap.md` (the last revision's format)
- `plans/sweep-cache-oracle-identity/decision-journal.md` (T2's counts)

## Acceptance criteria

- Given `docs/conformance.md`, when a reader looks up the sweep cache, then § 3 says that `summary.json` records the
  oracle and that the readers refuse a mismatch. § 1's patch section no longer calls the report stale.
- Given gates 1-7 and § 6, when they run on the final tree, then each is green and journaled.
- Given the branch, when the mission ends, then there is exactly one new commit on the base, with footer
  `Refs: #139`, and the `sweep-cache-oracle-identity/pre-squash` tag holds the per-task history.

## Quality bar

Queue gates 1-7. The prose follows the existing docs' register and sentence length.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: the change is docs, plans and `gh` comments only.
