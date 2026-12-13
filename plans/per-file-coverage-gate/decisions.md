<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: per-file-coverage-gate (issue #146)

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**The per-file gate is our own check over `coverage/coverage-summary.json`, in `tools/coverage-gate/check.ts`.**

- Evidence: vitest 5.0.3 (`node_modules/vitest/dist/chunks/index.*.js`, `resolveThresholds`, `checkThresholds`) applies
  `perFile` to every file of a threshold set, and "Global threshold is for all files, even if they are included by glob
  patterns". A baseline would need 151 glob keys plus one negated glob that names the same 151 files.
- Evidence: vitest has no way to report a file that reached 90%, or an entry without a file. The issue asks for the first.
- Precedent: `tools/codeql/check.ts` with `accepted.json`: pure functions, a small `main`, entries with a reason.
- Rejected: `thresholds.perFile: true` (fails 151 files at once); per-file glob keys in `vitest.config.ts`.

### D2

**Baseline values are the four percentages of the JSON summary, compared exactly (`measured < baseline` fails).**

- The summary floors to two decimals and gives 100 for 0 of 0, so a file without statements passes with no special case.
- Rejected: a tolerance. Coverage did not vary between runs (see D3), so a tolerance would only hide a drop.
- Rejected: counts of uncovered items. The issue asks for "current four values" of a bar given in percent.
- "Below its baseline values" covers all four metrics: a listed file recorded at 100% of functions fails at 99%.
- Consequence: deleting covered lines from a listed file can lower its percentage and fail the gate. Then the entry leaves
  by added tests, or the change is the maintainer's decision. The gate does not guess.

### D3

**The baseline is recorded in a clean clone, which is the environment CI has.**

- Evidence: 13 test files (the corpus sweeps) and some curated cases skip without the gitignored sweep caches, the oracle
  or `elk-models`. In the queue worktree most of them run, so the two environments can measure different coverage.
- Evidence: on `81cf06b9` the clone and the worktree differ in one of 1,481 files: `CoffmanGrahamLayerer.ts`, 53 against 54
  of 56 branches. It is above 90% in both. All 151 low files have equal counts in both.
- Evidence: two clone runs on `81cf06b9` have equal counts in every file, the random graph generator included.
- Evidence: CI's Cobertura report for `main` (run 49012256561, `3f11258d`, linux) equals the worktree's in lines, branches
  and functions in all but 15 files. The only low one among them is `NaiveMinST.ts`, 13 against 14 of 16 branches. A
  worktree run just before `81cf06b9` added its sporeOverlap test also had the lower value.
- A value recorded in the worktree could be higher than CI can reach, and CI would fail with nothing wrong.
- Rejected: record in the worktree. It gives the same 151 entries today, by luck and not by rule.

### D4

**A listed file at 90% on all four, and an entry without a file in the report, are printed and do not fail the gate.**

- Evidence: the issue separates "a file fails if it drops" from "the gate reports a file that has reached 90%".
- Evidence: by D3 a file can be at 90% in the worktree and below it on CI. A failure would ask for a removal that breaks CI.
- Rejected: failing as `codeql/check.ts` does for stale entries. Its findings do not depend on the environment.
- For the maintainer: to make it fail is a one-line change in `main`.

### D5

**One reason per entry, chosen by a rule.** Count every item the pinned Java makes unreachable, and every debug-only item,
as covered. If all four metrics are then at 90% or more, the reason is `unreachable` or `debug-only` (the one with more
items). Otherwise it is `needs-evidence`. The `note` names the items, with `<Java file>:<line>` for each unreachable one.

- A port-local arm without a Java counterpart (an `?? []`, a compiler-generated enum method such as `valueOf`) is
  `needs-evidence`: a test can reach it, with the expected value from the JLS or the Java source.
- A Java private constructor, the `default:` arm of an exhaustive enum `switch`, and code behind a constant `false` are
  `unreachable`.
- Rejected: one reason per uncovered item. The issue asks for a reason per entry.

### D6

**No `--update` or `--init` mode.** The first baseline is written by a scratch script in `$TMPDIR`.

- Evidence: "A file that is not listed never gets an entry", "entries only go up or leave". A mode that rewrites the file
  would make breaking both rules the easy way out. The header of `check.ts` states the rules.

### D7

**`docs-site/guide/contributing.md` is not edited.** Its table row stays true, and an edit makes 23 translations stale
(#218 has just refreshed them). `CONTRIBUTING.md`, `docs/conformance.md` and `docs/architecture/overview.md` get the rule.

### D8

**`run.sh` runs the check only after vitest exits 0.** With failed tests vitest writes no report, and a partial run
(`run.sh <filter>`) already fails the global thresholds. The check's output goes to the terminal and to the log.

### D9

**The text reporter gets `skipEmpty: true`, checked with the agent variables unset.**

- Evidence: in a clone, 138 all-zero rows leave the table (files and directories) and no other row changes.
- Evidence: vitest sets `skipFull: true` for the text reporter when it detects an agent (`AI_AGENT`, `CLAUDECODE`), which
  hides these rows already. A comparison made in this session without `env -u` shows no difference.
