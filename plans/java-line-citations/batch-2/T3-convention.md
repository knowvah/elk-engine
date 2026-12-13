<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the convention, the stale prose line, the audit issue

**Context.** [D3](../decisions.md#d3), [D5](../decisions.md#d5).

**Read.** `docs/translation-rules.md:59-82`; `docs/conformance.md:1300-1308`; `docs/architecture/elk-upgrade.md` § 12 and the
paragraph that starts "A port edit that moves lines"; the header of `test/helpers/source-arms.ts`.

## Steps

1. **Convention.** Add it to § Conventions, directly after the citation form and its `cite` block, with the four cases of D3.
   At most 15 lines. Name the fitness test. Write examples so that D2's test does not match them (`<File>.java:<n>` is safe).
2. **`conformance.md:1308`.** The line names three arms: `LayerSweepCrossingMinimizer.ts:163 if[1]` and
   `SwitchDecider.ts:94,97 cond-expr[0]`. The second pair moved to `:95` and `:98`. Replace both by the method and what the arm
   is: the not-taken branch of the `if` in `LayerSweepCrossingMinimizer.setPortOrderOnParentGraph`, and the two conditionals for
   the left and the right layer in `SwitchDecider.initParentCrossingsCounters`, where that layer exists. Read both methods and their
   Java first, and check that `if[1]` and `cond-expr[0]` mean these branches.
3. **Runbook.** One row in the § 12 table: the new test, its command, and the bar (no comment or doc cites a line of a Java
   file under `tools/`). Check whether `test/docs/elk-upgrade-runbook.test.ts` reads that table.
4. **Audit issue.** List the sites: `git grep -nE '[A-Za-z0-9_.-]+\.(ts|mjs)`?:[0-9]+'` over `docs/`, `src/`, `test/` and `tools/`,
   without `test/golden/refs/`, the § Math call sites table, test fixtures and lines that are input positions. Planning counted about
   66 before step 2. Print each cited line and say whether it still holds what the sentence names. Search first
   (`gh issue list --state open --search "line citations"`); if none covers it, file one issue with `follow-up` and
   `cause:stale-doc`: the mechanism, every site with its verdict, the choice for the maintainer (rewrite all to names, or only
   the stale ones), and `Refs: #207, #196`. Not `queue:ready`. Bodies go through `--body-file`.

## Acceptance

- Given a reader who wants to cite a line of a repository file, when they read § Conventions, then they find which of the four
  cases applies and which test checks it.
- Given `docs/conformance.md`, then no `SwitchDecider.ts:<n>` or `LayerSweepCrossingMinimizer.ts:<n>` is left in that entry.
- Given the new text, when T1's test runs, then it passes.
- Given the audit issue, then every remaining site is in it exactly once.

**Quality bar.** `npx prettier --check` on the three docs; `npx vitest run test/docs test/architecture`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs: state how to cite files this repository edits` (per task; squashed at the end).
