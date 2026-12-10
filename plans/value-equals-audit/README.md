<!-- SPDX-License-Identifier: EPL-2.0 -->

# value-equals-audit: mission brief (issue #121)

## Objective

Java's collection calls compare with `equals`. The port's arrays, `Set`s, `Map`s and `LinkedList` shim compare with
`===` (or SameValueZero). #47 audited the shim's callers and the direct `List` calls, and found one `differs` row, #120,
which has landed on this branch (`d08b115b`). #121 asks for the rest of the construct. This mission:

1. enumerates both sides by type, not by grep: the Java with a javac Tree program, the TS with the `tsc` language
   server ([D1](decisions.md#d1));
2. writes the three tables #121 asks for, one row per container or call site, each with a Java cite, a TS cite and a
   verdict ([D2](decisions.md#d2)): item 1 (other equality entry points), item 2 (`Set`/`Map` receivers against the
   AD-10 inventories), item 3 (the 20 `equals` overrides whose instances the port may compare with `===`);
3. fixes every `differs` row, test first, with an oracle value ([D3](decisions.md#d3)), or files the rest in one audit
   issue;
4. drafts the missing translation rule in the audit and on #121, without adopting it ([D4](decisions.md#d4)).

Exit (#121's "Done when"):

- `plans/value-equals-audit/audit/` holds `README.md` (method, counts, programs, summary, draft rule) and the three
  item tables `1-entry-points.md`, `2-containers.md`, `3-overrides.md`. Every row has a Java `file:line`, a TS
  `file:line` (or "no port site" with the reason) and one verdict from D2.
- Every `differs` row is either fixed (a test that failed first with the oracle's value, then the fix at the call site)
  or listed in one `follow-up` issue with `cause:translation-gap`. No existing expected value changed.
- Queue gates 1-7 green and journaled. One squashed commit on the base with `Refs: #121`. `plans/roadmap.md` gains
  `## Revision <date> (value-equals-audit)`.

**Not in this mission:** Java `int` wrap (#122), a change to `docs/translation-rules*.md` (D4), any oracle patch, any
change to `JavaHashMap`/`JavaHashSet`/`HashStrategy` behaviour, any edit to an earlier line of `plans/`, and the
umbrella #185's approval (stop 5).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/value-equals-audit-planning.md` (programs, counts, the LSP route, the candidate row). Then run
   `gh issue view 121 --comments` and `gh issue view 185`. If #185 carries `queue:ready`, or #121 carries
   `queue:subsumed`, stop 5 fires.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/value-equals-audit .agent-notes/value-equals-audit-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add value-equals-audit mission brief"`. Record the squash base
   in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`d08b115b` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` and patches
   0001-0004 (stop 6), and run `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins`. Journal both.
5. Baseline: see the journal's `plan` rows. Rerun the scoped baseline only if the base differs from `d08b115b`.
6. Find the first task marked `[ ]` in the batch table below and resume there.

## Blast radius

- **Data model.** None planned. No ref or recorded format changes; the audit is prose under `plans/`. A fix replaces
  a plain `Map`/`Set`/`includes` at one site with the Java's comparison (`equals`, or `JavaHashMap`/`JavaHashSet` with
  an existing strategy). Where that changes an iteration order (a value-hashed container that is iterated, AD-10), the
  new order is the oracle's.
- **API contracts.** The public surface (`src/index.ts`, frozen at 72 exports) does not change shape. A fix in `core`
  (for example the planning candidate `GraphValidator.getIssues()` order) changes an observable result to match the
  Java. No signature change.
- **Service dependencies.** None. The oracle is used for the evidence probes only.

| File | Action | Task |
| ---- | ---- | ---- |
| `plans/value-equals-audit/audit/README.md` | Create (method, counts, programs, summary, draft rule) | T1, T5, T6 |
| `plans/value-equals-audit/audit/1-entry-points.md` | Create (item 1 table) | T2 |
| `plans/value-equals-audit/audit/2-containers.md` | Create (item 2 table) | T3 |
| `plans/value-equals-audit/audit/3-overrides.md` | Create (item 3 table) | T4 |
| `src/**/<call site>.ts` and its colocated `<call site>.test.ts`, one pair per fixed row | Modify | T5 |
| `plans/value-equals-audit/*` (journal, README table and summary) | Modify | T1-T6 |
| `plans/roadmap.md` (appended section), `.agent-notes/value-equals-audit.md` | Modify / Create | T6 |

T5's source write-set is open by nature: it is the call-site file and its colocated test for each `differs` row, and
nothing else (stop 7). No package, env var or database change.

## Quality gates

- After T1-T4 (prose only): `npx prettier --check plans/value-equals-audit`.
- After each T5 fix: `npm run typecheck`, `npx prettier --check <changed files>`, and `npx vitest run <the call site's
  directory>` green. Before the fix, the new case fails with the probe's value (red), journaled.
- T6 runs queue gates 1-7 ([T6](batch-4/T6-close-out.md)). Start `npm run coverage`, `docs:build` and `codeql`
  detached with `nohup ... ; echo "exit $?"` and poll each for at most 9 minutes at a time.
- Planning baseline (`d08b115b`, load 2.3): `npm run typecheck` 0; `npm run format:check` clean apart from the planning
  progress file (deleted at handoff); `npx vitest run src/java/util src/guava src/core/data src/core/validation
  src/graph/properties src/alg/common src/alg/spore/p2processingorder`: 144 files, 2,419 tests, all passing. The full
  suite was green on this tree at the previous mission's gate 4 (51,990 tests).

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 3 (a fix changes an existing expected
value, for example an issue order a test pinned from the port) and stop 8 (more `differs` rows than D3's cap).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Enumerate both sides by type | T1 | — | [x] |
| [2](batch-2/overview.md) | Three item tables (parallel) | T2, T3, T4 | 1 | [x] |
| [3](batch-3/overview.md) | Diagnose and fix each `differs` row | T5 | 2 | [x] |
| [4](batch-4/overview.md) | Gates, filing, records, squash | T6 | 3 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns T1, T5, T6, every commit, every oracle run and every `gh` call.
Batch 2 runs three read-only subagents in parallel (`sonnet`, effort `high`), one per item table. Each writes only its
own audit file and hands back its candidate `differs` rows; the orchestrator verifies a sample (T2-T4 acceptance) and
commits. Prompts follow `~/.claude/rules/parallelism.md`; [batch-2/overview.md](batch-2/overview.md) lists what each
prompt must carry.

**Time:** 2-4 h. T1 40 min; batch 2 about 45 min wall clock; T5 30 min per `differs` row (0-6 rows); T6 45 min, most
of it the coverage run.

## Landing

1. Tag the tip `value-equals-audit/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T6's
   message. The footer is `Refs: #121`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md) holds D0-D6 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md) and [diagrams/data-flow.md](diagrams/data-flow.md).
- `plans/linkedlist-int32-cleanup/audit.md`: #47's audit, its verdict vocabulary (§ 3) and its program (§ 5).
- `docs/translation-rules-collections.md` §§ 2.1-2.3 (the AD-10 inventories V1-V10, I1-I41) and
  `docs/translation-rules.md` § 6.1 (`equals`/`hashCode` keys).
- Precedents for a fix: `LinearSegmentsNodePlacerCreation.ts:347-351`, `CompactionProcessor.ts:199-201`,
  `NodeLabelLocation.ts:403`, `LayoutMetaDataService.ts:140` (`equals` at a list call); `MapPropertyHolder.ts:17-23`,
  `DotImporter.ts:41`, `MinSTPhase.ts:36` (`JavaHashMap` with a strategy).
- The previous mission, #120: `plans/layouter-equals/` (an oracle probe of `core` on the one-line classpath).

## Mission summary (2026-11-26)

Completed 2026-11-26: 6 of 6 tasks. No halt and no gate rerun. One question is open (#191), which blocks two rows only.

- **Result.** #121's three tables exist under `audit/`, every row with a Java cite, a TS cite and a verdict: 288 rows
  and 18 zero-call rows. Four `differs` rows over three defects: one fixed, two waiting for a ruling.
- **Landed.**
  - `audit/README.md` (method, counts, the five programs, summary, draft rule), `audit/1-entry-points.md` (158 rows and
    18 zero-call rows), `audit/2-containers.md` (48 rows), `audit/3-overrides.md` (82 rows).
  - The fix for rows C1 and O12.6 (inventory V5): `GraphValidator.ts:42` keys its validator cache with a `JavaHashMap`
    and `hashable()`, as the Java's `HashMap<LayoutAlgorithmData, …>` does. Seven new cases in `GraphValidator.test.ts`
    with the oracle probe's values; five were red first (`[FIRST s, SECOND s, SECOND l]` where the oracle has
    `[SECOND s, SECOND l, FIRST s]`; `expected 2 to be 1` validators), all 57 cases of `src/core/validation` are green.
  - #191 (`needs-ruling`, `cause:translation-gap`) for rows O11.1 and O14.1, the `isIProperty` duck type.
  - The roadmap revision, `.agent-notes/value-equals-audit.md` (the probe and five observations), and comments on #121
    (counts, the draft rule) and #185 (labels unchanged).
- **Not as planned.**
  - The planning candidate (C1) was judged `unreachable-differs` by one table agent and `differs` by another:
    `GraphValidator` has no caller in the port outside its test. It is fixed anyway (journal, T2-T4 `decision`): the
    Java's one caller is in an out-of-scope bundle, and inventory V5 already prescribes the value-hashed container.
  - Rows O11.1 and O14.1 are not fixed: every guard that follows the Java more closely either changes an existing
    assertion (AD-13) or is a design choice on the frozen public surface. They are #191, not a D3 follow-up.
  - `ts-typed.tsv` has one row per site instead of one per operand, and two patterns were added to D1's list
    (`.equals`, `Object.is`); the hover is requested as markdown (journal, T1 `deviation`).
  - The "20 classes" are 20 files with 21 classes (`ExclusiveBounds.java` has two), so § 6.1's count is right and no
    stale-doc issue was needed (D5).
  - No D3 follow-up issue: the cap of six was not reached, and the six `unreachable-differs` rows have typed
    (AST-level) proofs.
- **Decisions.** D0-D6 as planned. Journal `decision` rows: the C1 verdict, and the `needs-ruling` route for O11.1 and
  O14.1. Push-forward rows (filter narrowing, client format, test titles and constants) are in the journal.
- **Write-set.** Beyond the brief's table: nothing. The one source pair is `src/core/validation/GraphValidator.ts` and
  its test (T5's call site).
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation; 1,435 files, 11,416 functions, as at the base);
  - coverage: 1,258 files, 51,997 tests, 98.88 / 97.05 / 98.67 / 98.92 (base: 1,258 files, 51,990 tests);
  - docs build (200 typedoc warnings, as at the base), and CodeQL with no new accepted entry;
  - `test/golden/refs/` byte-identical to the base; no recorder input changed.
- **Open.** #191. #121 stays open until the branch merges; #185 still waits for its ruling.
