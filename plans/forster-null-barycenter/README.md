<!-- SPDX-License-Identifier: EPL-2.0 -->

# forster-null-barycenter: mission brief (issue #117)

## Objective

`ForsterConstraintResolver.findViolatedConstraint` (Java `alg.layered/…/p3order/ForsterConstraintResolver.java:237-240`)
assigns `lastValue = group.getBarycenter();`. `getBarycenter()` returns a `Double` (`:472`), so a null barycenter is a
`NullPointerException` at `:240` on every JVM, with or without `-ea`. The port carries the line as
`lastValue = group.getBarycenter()!;` (`src/alg/layered/p3order/ForsterConstraintResolver.ts:301`, restored by #113 with
`lastValue`). The `!` assigns `null`, so the port goes on where the Java throws. This mission ports the unboxing through
the existing shim `src/java/lang/Unbox.ts` ([D1](decisions.md#d1-port-the-unboxing-at-240-through-unboxdouble)), as the
port does for its other unboxings, and then audits the same construct across `alg.layered` (D4).

A planning probe on the oracle jars (`8bca22f4`, patches 0001-0004, JDK 21.0.1, under `$TMPDIR`, not committed) gave:

| JVM | First null group | Throws |
| --- | ---------------- | ------ |
| no `-ea` | 2nd of 2 | `java.lang.NullPointerException: Cannot invoke "java.lang.Double.doubleValue()" because the return value of "org.eclipse.elk.alg.layered.p3order.ForsterConstraintResolver$ConstraintGroup.getBarycenter()" is null` at `:240` |
| `-ea` | 2nd of 2 | `java.lang.AssertionError` (message `null`) at `:239` |

Exit (#117, "Scope", first branch):

- `:240` throws `TypeError` with the JVM's message when assertions are off, and the `AssertionError` of `:239` still comes
  first when they are on. Tests for both cases take their expected values from the JVM probe that T1 runs again (D3).
- Each of the other `getBarycenter()` unboxings of the class (`:260`, `:265`, `:309-310`, `:323`) has a journaled
  proof that `:240` dominates it, or a counter-example (D2).
- Every null-unboxing site of `alg.layered` is classified in `plans/forster-null-barycenter/unboxing-audit.md`. Divergent
  sites are fixed up to D4's cap, and one `follow-up` audit issue lists the rest, the sites in other bundles, and the
  drafted translation rule (D4).
- No expected value of an existing test changes, and no ref, vector or golden changes. New tests are additive.
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base, with `Refs: #117`.
  `plans/roadmap.md` gains `## Revision <date> (forster-null-barycenter)`.

**Not in this mission:**

- A `docs/conformance.md` deviation for `:240`. The issue's second branch is rejected (D0).
- A new recorder, vector or golden for the message (D5), and any change to an oracle patch or `ELK_COMMIT`.
- Null-unboxing sites outside `alg.layered`: they are listed in D4's audit issue, not fixed.
- A new row in `docs/translation-rules.md`: queue policy drafts it in the audit issue (D4).
- Any edit to an earlier line of `plans/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/forster-null-barycenter-planning.md`. Then run `gh issue view 117 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/forster-null-barycenter .agent-notes/forster-null-barycenter-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add forster-null-barycenter mission brief"`. Record the squash
   base in the journal. Use the driver's base if the prompt names one; otherwise use that commit's parent (`07c40480` at
   planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` and patches 0001-0004
   (it did at planning, built 2026-11-25T00:05:58Z). Journal it, and the output of
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered` (stop 3).
5. Baseline: see the journal's `plan` row. Rerun it only if the base sha differs from `07c40480`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model and API contracts.** `ForsterConstraintResolver` is not exported from `src/index.ts`
  (`docs/architecture/public-api.md`). No signature changes. A T2 fix changes no signature either: it wraps a read in
  `unboxInteger`/`unboxDouble`/`unboxBoolean`.
- **Behaviour.** Visible only on an invalid state: a null barycenter reaching `processConstraints`, which
  `BarycenterHeuristic.fillInUnknownBarycenters` prevents on every valid path (no vector row, sweep case or test has
  one). The port then throws a `TypeError` where it went on. T2 fixes change behaviour only where the Java throws an NPE.
- **Service dependencies.** None. The JVM probe reads the oracle jars only.

| File | Action | Task |
| ---- | ------ | ---- |
| `src/alg/layered/p3order/ForsterConstraintResolver.ts` | Modify (`:301` and a module constant for the null source) | T1 |
| `src/alg/layered/p3order/ForsterConstraintResolver.test.ts` | Modify (append a `describe` for D3) | T1 |
| `plans/forster-null-barycenter/unboxing-audit.md` | Create (D4 inventory) | T2 |
| Up to six `src/alg/layered/**` sources and their colocated tests | Modify (D4 fixes, named in the audit) | T2 |
| This mission's journal, the README's batch table and summary | Modify | T1-T3 |
| `plans/roadmap.md` (appended section), `.agent-notes/forster-null-barycenter.md` | Modify / Create | T3 |

No package, env var or database change.

## Quality gates

- After T1: `npm run typecheck`, `npx prettier --check <changed files>`, `npm run complexity` (read the output for the
  touched file; never trust the exit code), and `npx vitest run src/alg/layered/p3order`. At planning it ran 41 files,
  575 passed and 10 skipped. After T1 only the new tests account for a higher count. Run the same suite again with
  `ELK_DEV_ASSERTIONS=off`: it must also be green.
- After T2, if it changed a source: the same checks over the touched directories, both assertion modes.
- T3 runs queue gates 1-7 ([T3](batch-1/T3-close-out.md)). Start `npm run coverage` detached with
  `nohup ... ; echo "exit $?"` and poll it for at most 9 minutes at a time. Check `uptime` first: it was 160+ at planning.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest stops are stop 1 (an existing test that runs
`processConstraints` with a null barycenter and assertions off; planning found none) and stop 2 (a D2 counter-example).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Port `:240`, audit the construct in `alg.layered`, gates and squash | T1, T2, T3 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns all three tasks, every commit and every `gh` call. No subagents:
T1 is one line, a constant and one test block. T2's audit is mostly reading, and its fixes must follow T1's form.

**Time:** about 2 h 30 min: 30 min for T1, up to 75 min for T2 (D4 caps it), and 45 min for T3, most of it the coverage
run.

## Landing

1. Tag the tip `forster-null-barycenter/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T3's
   message. The footer is `Refs: #117`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md) holds D0-D6 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md) and [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents:
  - `src/alg/layered/p1cycles/ModelOrderCycleBreaker.ts:17-18,75-85` and its test `:73-90`: an `unboxInteger` site with
    the oracle's message pinned (issue #83).
  - `src/alg/vertiflex/p2relative/NodeComparator.ts`: an unboxing site in another bundle.
  - `plans/self-loop-assert-arms/README.md` § Mission summary: the throwaway JVM probe on the oracle jars.
  - `test/helpers/with-assertions.ts`, `test/helpers/assertion-error-of.ts`: the assertions-off / assertions-on test pair.

## Mission summary (2026-11-26)

Completed 2026-11-26: 3 of 3 tasks. No halt. Two stop conditions fired and were handled as the brief prescribes: stop 2
(a D2 counter-example) and stop 1 (AD-13, three T2 sites).

- **Result.** `ForsterConstraintResolver.java:240` throws in the port as on the JVM: a `TypeError` with HotSpot's message
  when assertions are off, and the `AssertionError` of `:239` first when they are on. The audit of the construct across
  `alg.layered` is [unboxing-audit.md](unboxing-audit.md).
- **Landed.**
  - T1: `lastValue = unboxDouble(group.getBarycenter(), CONSTRAINT_GROUP_BARYCENTER)`, and the same for the two
    `floatValue()` calls of `:260` (below). 10 additive tests in `ForsterConstraintResolver.test.ts`.
  - T2: six `Integer` unboxings of `InteractiveLayeredGraphVisitor.java` (`:225`, `:322-323`, `:334`, `:575`, `:622`,
    `:642`) through `unboxInteger`, and 14 additive tests in the new `InteractiveLayeredGraphVisitorUnboxing.test.ts`.
  - The roadmap revision, `.agent-notes/forster-null-barycenter.md`, and a comment on #117 (labels unchanged).
  - No existing expected value, ref, vector or golden changed.
- **Not as planned.**
  - **Stop 2, D2 amended.** `:240` unboxes only the groups of the list being sorted. A successor outside that list reaches
    `:260`, where the JVM throws the `Double.floatValue()` NPE (probe, both operands). `:260` is wrapped; `:265`,
    `:309-310` and `:323` keep their `!` with a proof row each (`:265` and `:309-310` are dominated by `:260`, `:323` by
    `:240`).
  - **Stop 1, three sites left alone.** 16 existing unit tests pass only while the port carries a null where the Java
    throws: `MedianHeuristic.java:158`, `ModelOrderBarycenterHeuristic.java:85-86`, `ModelOrderNodeComparator.java:268-269`
    (#189, `needs-ruling`). The first is reached by a layout run: the oracle throws on a `MEDIAN_LAYER_SWEEP` graph with
    `INCLUDE_CHILDREN`, and the port lays it out.
  - **`hasProperty` is `containsKey`.** An `.elkt` `key: null` keeps the key with a null value, so a `hasProperty` guard
    does not prove a non-null value. The six fixed rows, and `layered.spacing.baseValue: null` (the oracle throws, the port
    does not; unfixed, #190), are of that kind. Planning expected most rows to be `non-null`.
  - **Subagents.** Two read-only agents classified part of the audit in parallel (journal `deviation`); the orchestrator
    re-ran every probe it relied on.
- **Audit counts** (rows of [unboxing-audit.md](unboxing-audit.md), 70 in all): 9 `shimmed` through `Unbox.ts` (2 from T1,
  6 from T2, 1 from #83), 4 `shimmed (inline)`, 3 `blocked`, 13 `diverges` and unfixed, 8 `non-null (key)`, 26 `non-null`,
  7 `no-unboxing`.
- **Decisions.** D0, D1, D3, D5 and D6 as planned. D2 amended (stop 2). D4 as planned, with the six fixes chosen by the
  stop-conditions order after the blocked rows; rows seven and eight of the visitor (`:698`, `:848-849`) wait in #190.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation after a one-line comment trim);
  - coverage: 1,259 files, 51,988 tests, 98.88 / 97.05 / 98.67 / 98.92;
  - docs build (200 typedoc warnings, as at the base), and CodeQL with no new accepted entry;
  - `test/golden/refs/` untouched against the base.
- **Open.** #189 (`needs-ruling`): may the 16 tests change so the three reads can throw as the Java does. #190
  (`follow-up`): the unfixed rows, the `hasProperty` family, the other bundles, and the drafted `docs/translation-rules.md`
  row.
