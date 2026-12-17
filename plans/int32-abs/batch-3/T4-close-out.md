<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: rule § 1.9, gates, records, squash

## Context

T1-T3 landed `Int32.abs`, its vectors and five converted sites. `docs/translation-rules.md:252-254` names the shim
but not its sites or the bare row 1. [D6](../decisions.md#d6).

## Task

1. **Rule.** Edit the § 1.9 bullet per D6 (repository root `docs/translation-rules.md`). Keep the table row and every
   other bullet. If a docs test pins § 1.9 text (`grep -rn "Int32.abs" packages/elk-engine/test/docs docs-site`), it
   is an expected value: stop 2.
2. **Follow-up.** `gh issue list --state open --search "alg-common.md"` and `--search "Int32.shr/and"`. If nothing has
   the same cause, file one `follow-up` with `cause:stale-doc`: `docs/architecture/alg-common.md:156` names an
   `Int32.and` that `Int32.ts` does not export (name the real index helpers after checking `PlanarGrid.ts` and
   `TwoBitGrid.ts`). Do not edit that doc here.
3. **Gates 1-7** from the repository root, as the README lists them, detached where long; journal each with exit code
   and counts (tests passed/skipped, the four coverage percentages, typedoc warnings, CodeQL result). Gate 7:
   `git diff --stat <base> -- packages/elk-engine/test/golden/refs/` lists exactly `java/lang.json`,
   `java/alg-common.json` and `java/layered-loops.json`, each journaled by T1-T3.
4. **Records.**
   - `plans/roadmap.md`: append `## Revision <date> (int32-abs)` in the form of the last revision (`iproperty-brand`):
     what landed, the three ref regens with row counts, the R1 inventory edits (558 → 568, sites 79 → 80), that the two
     "open" `abs` notes in `plans/int32-wrap-audit/sites/` are closed by this mission, and what was filed. Never edit an
     earlier line.
   - `.agent-notes/int32-abs.md` for anything novel (for example: a pure `Successor*` function is testable at
     `MIN_VALUE` though no layout reaches it), or say in the journal that nothing was novel.
   - This README: tick the batches and add `## Mission summary (<date>)`.
5. **Hand-back.** Comment on #192: what landed, the three rows' JVM evidence, the row-1 decision (D3) with its reason,
   and the follow-up number. Leave labels to the driver.
6. **Squash.** `git tag int32-abs/pre-squash`, `git reset --soft <base>`, one commit with
   `git -c commit.gpgsign=false commit -F <file>` using the README's Landing text (`Refs: #192`, no attribution).
   Check `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`docs/translation-rules.md`, `plans/roadmap.md` (append), `plans/int32-abs/README.md`,
`plans/int32-abs/decision-journal.md`, `.agent-notes/int32-abs.md` (new), `packages/elk-engine/tools/codeql/accepted.json`
(only for an accepted finding, journaled).

## Read-set

`docs/translation-rules.md:105-115` and `:224-256`; the tail of `plans/roadmap.md` (last revision); this brief's
journal.

## Interface contract

Inputs: T1-T3's journal rows (commands, counts). Output: none.

## Acceptance criteria

- Given the converted sites, when § 1.9 is read, then it names `Int32.abs`, its vector source, the five files, and why
  `CubicSplineInterpolator.ts:205` stays bare.
- Given the final tree, when gates 1-7 run, then each exits 0 and gate 7 lists only the three refs.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #192` and a
  `int32-abs/pre-squash` tag keeps the per-task history.

## Quality bar

Prose: lines ≤ 120 (prettier), no edit to earlier roadmap lines or to `plans/int32-wrap-audit/`.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
