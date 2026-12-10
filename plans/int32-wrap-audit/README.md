<!-- SPDX-License-Identifier: EPL-2.0 -->

# int32-wrap-audit: mission brief (issue #122)

## Objective

Java `int` `+ - *`, `op=`, `++`/`--` and unary `-` wrap at 32 bits; the port's `number` does not. #47 converted the
crossing-min directories (`plans/linkedlist-int32-cleanup/int32-sites.md`). #122 asks for every other directory of
`src/`. This mission:

1. enumerates every integral operation of the in-scope Java by type, with a javac Tree program, and maps each Java
   file to its port files by `@see` ([D1](decisions.md#d1));
2. classifies every row with #47's rule, extended to `++`/`--` and unary `-` ([D2](decisions.md#d2)), in one table per
   bundle under `sites/`;
3. converts every unbounded row to `Int32.add/sub/mul/neg` ([D3](decisions.md#d3)), with a JLS-derived wrap test where
   a pure seam exists ([D4](decisions.md#d4));
4. drafts the amended translation rule 1.1 in `sites/README.md` and on #122, without adopting it
   ([D6](decisions.md#d6)).

Exit (#122's "Done when"):

- `plans/int32-wrap-audit/sites/` holds `README.md` (method, program, counts, summary, draft rule) and one table per
  in-scope bundle (`alg.layered` in two files). Every row of T1's TSVs is in exactly one table row with a verdict.
- Every unbounded `int` operation goes through `Int32` (or `d2i` for `int op= double`); each converted function with a
  pure seam has a wrap case that was red first. No existing expected value, vector or golden changed.
- Queue gates 1-7 green and journaled. One squashed commit on the base with `Refs: #122`. `plans/roadmap.md` gains
  `## Revision <date> (int32-wrap-audit)`.

**Not in this mission:** #47's three directories (cited, not redone), the port's third-party shims (`src/java`,
`src/guava`, `src/gson`, `src/xtext`, `src/emf`, `src/equinox`), any edit to `src/java/lang/Int32.ts` or
`docs/translation-rules*.md`, null unboxing of `Integer` (another construct), any oracle patch or ref, and any edit to
an earlier line of `plans/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/int32-wrap-audit-planning.md` (program, counts, hazards). Then `gh issue view 122 --comments`.
   If #122 carries `queue:subsumed` or a new umbrella lists it in `Subsumes:`, halt before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/int32-wrap-audit .agent-notes/int32-wrap-audit-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add int32-wrap-audit mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`70bb9aaf` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` and patches
   0001-0004 (stop 5), and run `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins`. Journal both.
5. Baseline: see the journal's `plan` rows. Rerun the scoped baseline only if the base differs from `70bb9aaf`.
6. Find the first task marked `[ ]` in the batch table below and resume there.

## Blast radius

- **Data model.** None. No ref or recorded format changes. A conversion changes a value only above 2^31 in magnitude,
  where it now matches the JVM.
- **API contracts.** The public surface (`src/index.ts`, 72 exports) does not change shape. No signature changes.
- **Service dependencies.** None. The oracle worktree is read as Java source by T1; no layout runs on it.

| File | Action | Task |
| ---- | ------ | ---- |
| `plans/int32-wrap-audit/sites/README.md` | Create (method, program, counts; later summary and draft rule) | T1, T6, T7 |
| `plans/int32-wrap-audit/sites/{core,core.debug.grandom,graph,graph.json,graph.text,graph.json.text}.md` | Create | T2 |
| `plans/int32-wrap-audit/sites/{alg.common,alg.mrtree,alg.radial,alg.force,alg.disco,alg.rectpacking,alg.spore,alg.topdownpacking,alg.vertiflex,alg.graphviz.dot,alg.graphviz.layouter}.md` | Create | T3 |
| `plans/int32-wrap-audit/sites/alg.layered-intermediate.md`, `alg.layered-other.md` | Create | T4, T5 |
| `src/core/**`, `src/graph/**` (sources and colocated tests) | Modify | T2 |
| `src/alg/{common,mrtree,radial,force,disco,rectpacking,spore,topdownpacking,vertiflex,graphviz}/**` | Modify | T3 |
| `src/alg/layered/intermediate/**` except `greedyswitch/` | Modify | T4 |
| `src/alg/layered/**` except `intermediate/` and `p3order/` | Modify | T5 |
| `plans/int32-wrap-audit/*` (journal, README table and summary), `plans/roadmap.md` (appended), `.agent-notes/int32-wrap-audit.md` | Modify / Create | T1-T7 |

The `src/` write-sets are open by nature (the files that hold a converted row, and their colocated tests) but
disjoint by directory. No package, env var or database change.

## Quality gates

- Batch 2 agents, before hand-back: `npm run typecheck`, `npx prettier --check <changed files>`,
  `npx vitest run <each touched directory>` green; each wrap case red first (line recorded).
- T6, per group: reread every converted hunk against its Java row; the same three checks; one commit per group.
- T7 runs queue gates 1-7 ([T7](batch-4/T7-close-out.md)). Start `npm run coverage`, `docs:build` and `codeql`
  detached with `nohup ... ; echo "exit $?"` and poll each for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 3 (a conversion changes an existing
result, which means the port holds a non-`int` there) and stop 9 (time).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Enumerate and split by group | T1 | — | [x] |
| [2](batch-2/overview.md) | Classify, convert, test (four parallel groups) | T2, T3, T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | Verify and commit each group | T6 | 2 | [x] |
| [4](batch-4/overview.md) | Gates, filing, records, squash | T7 | 3 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns T1, T6, T7, every commit and every `gh` call. Batch 2 runs four
subagents in one message (`sonnet`, effort `high`), one per bundle group with disjoint write-sets
([D5](decisions.md#d5)); each writes its tables, conversions and wrap tests and hands back counts and its list of
converted rows. T6 can start on a group as soon as its agent returns.

**Time:** 3-4 h. T1 30 min; batch 2 about 75 min wall clock; T6 45 min; T7 60 min, most of it the coverage run.

## Landing

1. Tag the tip `int32-wrap-audit/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T7's
   message. The footer is `Refs: #122`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0-D7 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md), [diagrams/data-flow.md](diagrams/data-flow.md).
- `plans/linkedlist-int32-cleanup/int32-sites.md` (the table format and #47's rows), `.../decisions.md` D4, and
  `.agent-notes/linkedlist-int32-cleanup.md` (the `++` accumulator note).
- `docs/translation-rules.md` § 1.1; `src/java/lang/Int32.ts`; `src/java/lang/JavaMath.ts:196` (`d2i`).
- Precedents: `src/alg/layered/p3order/LayerSweepTypeDeciderNodeInfo.ts:19-21` and its test (a seam with a wrap case);
  `src/alg/layered/p1cycles/BFSNodeOrderCycleBreaker.ts:215-227` (nested `Int32`).

## Mission summary (2026-11-26)

Completed 2026-11-26: 7 of 7 tasks. No halt and no gate rerun. One question is open (#193), which blocks no row.

- **Result.** #122's tables exist under `sites/`: 19 tables over the 18 in-scope bundles, 2,198 Java rows, each in
  exactly one table row with a verdict (converted 34, converted (no seam) 82, kept 1,353, already `Int32` 374, not
  `int` 2, no port site 353). Every row judged unbounded goes through `Int32`.
- **Landed.**
  - `sites/README.md` (method, program, counts, summary, draft rule) and the 19 tables.
  - Conversions in 35 source files (about 95 `Int32.add/sub/mul/neg` calls) and 20 wrap cases in 17 test files (five
    new), each a JLS-derived literal, each red first (red lines in the tables).
  - Three fixes a conversion exposed: `IntStream.sum()` in `HyperEdgeCycleDetector` (the same construct behind a
    library call), the `IndexOutOfBoundsException` of `AbstractRandomListAccessor.getListItem`, and
    `NegativeArraySizeException` at the three converted array sizes.
  - #192 (`follow-up`): the `Math.abs(int)` audit, 12 calls in 6 files. #193 (`follow-up`, `needs-ruling`):
    `Random.nextInt`'s exception class.
  - The roadmap revision, `.agent-notes/int32-wrap-audit.md` (six observations and `IntCalls.java`), and a comment on
    #122 (counts, wrap cases, the draft rule).
- **Not as planned.**
  - T6 moved five rows from `kept` to `converted (no seam)` (`NetworkSimplex.java:424,802`,
    `LinearSegmentsNodePlacer.java:639,641`, `SingleEdgeGraphWrapper.java:135`) and replaced two agent wrap cases that
    asserted a shim's message (journal, T6 `deviation`).
  - The brief's "383 generated rows" of group A is 283, and the ANTLR files hold 287 generated rows, not 332 (journal,
    T1 `deviation`). Inventories only.
  - The brief's stop 6 (leave a row bare when it needs a file outside the write-set) never fired; the three exposed
    fixes are inside the groups' own directories.
  - `IntCalls.java` is new: the brief's D1 lists operators only (journal, T6 `deviation`).
  - Three complexity limits broke after prettier wrapped the `Int32` calls and were restored with locals and one
    module helper, no method boundary moved (journal, T6 `deviation`).
- **Decisions.** D0-D7 as planned. Journal `decision` row: what `kept` means for element counters and size sums
  (#47's rows 25 and 26 are the precedent), stated in `sites/README.md` § Summary and in the draft rule.
- **Write-set.** Beyond the brief's table: `.agent-notes/int32-wrap-audit-planning.md` (the planner's note, committed
  with the mission as the driver asked). Nothing under `docs/`, `tools/`, `test/` or `src/java/`.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation; 1,435 files, 11,418 functions);
  - coverage: 1,263 files, 52,018 tests, 98.88 / 97.05 / 98.67 / 98.92 (base: 1,258 files, 51,997 tests);
  - docs build (200 typedoc warnings, as at the base), and CodeQL with no new accepted entry;
  - `test/golden/refs/` byte-identical to the base; no recorder input changed; `git diff <base> -- '*.test.ts'` shows
    only added lines.
- **Open.** #192 and #193. #122 stays open until the branch merges.
