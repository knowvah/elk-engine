<!-- SPDX-License-Identifier: EPL-2.0 -->

# range-error-docs: mission brief (issue #193)

## Objective

The port throws `RangeError` in places where the JVM throws a JDK exception, for example `Random.nextInt(0)`
(`IllegalArgumentException` in Java). The maintainer ruled on #193 that `RangeError` stays, and that the APIs which may
throw it must be documented, with the reason, so that whoever meets the error can see what to change. This mission writes
that documentation, pins the inputs that reach the error, and adds a test that keeps the list complete. No behaviour
changes.

Exit:

- Every member of non-test `src/` with a `throw new RangeError`, and every caller through which input reaches one, has an
  `@throws RangeError` line: trigger, what Java does, what to change (D1, D2).
- `docs/conformance.md` has `## Port RangeErrors {#port-range-errors}` with one row per throwing member;
  `docs/translation-rules.md` § 6.7 records the ruling.
- `test/architecture/range-error-sites.fitness.test.ts` fails when the source and the table disagree (D3).
- Five additive tests pin the inputs of D5, one of them through the public object model (`randomSeed` 1.5).
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (range-error-docs)`; #193 has a hand-back comment.

**Not in this mission:** any change of an exception class, message or guard; the translation rule for recursion depth
(#246); new rows in a committed ref; the docs-site guide and its translations.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md) and
   [decision-journal.md](decision-journal.md). Run `gh issue view 193 --comments`. The comment of 2026-12-17 describes a
   withdrawn brief, `range-error-inventory`; ignore its decisions.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/range-error-docs` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add range-error-docs mission brief"`. Journal the squash base:
   the driver's base if the prompt names one, otherwise that commit's parent (`222de10b` at planning).
4. Journal that `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` with patches 0001-0004 (built
   2026-12-16T19:44:23Z at planning), and the output of
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.core.debug.grandom plugins/org.eclipse.elk.alg.common/src/org/eclipse/elk/alg/common/networksimplex`
   (empty at planning).
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model, service dependencies:** none. The oracle JVM runs a few scratch cases; no recorder runs.
- **API contracts:** none changes. The API reference gains `@throws` text on `layout` and the layout engine.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `src/java/util/{Random,PriorityQueue}.ts`, `src/java/lang/{JavaMath,StackDepth}.ts` | Modify (comments) | T2 |
| `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts` | Modify (comments) | T2 |
| `src/alg/common/networksimplex/NNodeChangeAwareArrayList.ts` | Modify (comments) | T2 |
| `src/core/debug/grandom/generators/RandomGraphGenerator{,Elements,TypesStructured}.ts` | Modify (comments) | T2 |
| `src/core/{IGraphLayoutEngine,RecursiveGraphLayoutEngine}.ts`, `src/layout.ts` | Modify (comments) | T2 |
| `src/java/util/Random.test.ts`, `src/core/debug/grandom/generators/RandomGraphGenerator.test.ts` | Modify (add cases) | T2 |
| `src/core/RecursiveGraphLayoutEngine.test.ts` or `src/index.test.ts` | Modify (add one case) | T2 |
| `test/architecture/range-error-sites.fitness.test.ts` | Create | T3 |
| `docs/conformance.md`, `docs/translation-rules.md` (repository root) | Modify | T3 |
| `plans/range-error-docs/` (journal, `sites.md`, this README), `plans/roadmap.md` (append) | Modify / Create | T1-T4 |
| `.agent-notes/range-error-docs.md` | Create | T4 |

**Docs versus code.** #193 counts 13 callers of `nextInt(bound)` outside `src/java`; `ast-grep` finds 14 calls on 13
lines in 10 files today (`connectBipartite` has two on one line), so its inventory holds. The withdrawn brief counted 9
throw statements in 7 files; there are 8 in 6.

## Quality gates

**Per task:** `npm run typecheck`; `npx prettier --check <changed files>`; from the package,
`npx tsx tools/complexity/check.ts <touched dirs>` and `npx vitest run <touched test files>`.

**T4,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build                                                # the new anchors must resolve
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: no ref changes
```

**Baseline at planning:** `222de10b`, 2026-12-18: `npm run format:check`, `npm run typecheck`,
`npm run complexity` and `npm run coverage` ("coverage gate: ok"; 1,327 files, 54,001 passed, 82 skipped) all exit 0.
The "planning" row of the journal has the detail.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.
Check `uptime` first (stop 7).

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). Likeliest to fire: stop 6 (an oracle probe that does not throw where the
port does) and stop 7 (load).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Settle the sites | T1 | — | [x] |
| [2](batch-2/overview.md) | Document the sites | T2, T3 | 1 | [x] |
| [3](batch-3/overview.md) | Gates, records, squash | T4 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: the tasks are small and each one reads the
previous one's output. One temporary commit per task; the orchestrator owns every commit, every `gh` call, `plans/` and
`.agent-notes/`. **Time:** about 35 minutes to an hour, nearly all of it gates. The last mission's full gate set took about 15
minutes on a quiet machine; the coverage gate alone took 21 minutes at planning, under load from another session.

## Landing

Subject: `docs(java): document where the port throws rangeerror and why` (≤ 72 characters, lowercase). The body gives the
why: the ruling on #193 keeps `RangeError` where the JVM throws `IllegalArgumentException`, so a reader needs the trigger,
the Java behaviour and the remedy at the API; and the table drifts unless a test reads the source. Footer `Refs: #193`,
no attribution lines (queue rule). Tag `range-error-docs/pre-squash`, run `git reset --soft <base>`, and make one commit
with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-18)

- **Tasks:** 4 of 4 planned (T1-T4), all done; no blocked task, no `needs-ruling`.
- **Landed:** `@throws RangeError` at the 8 throwing members and their reaching callers; the section "Port RangeErrors" in
  `docs/conformance.md`; one sentence in translation rule § 6.7; a fitness test; five pins. Only comments changed in
  non-test `src/`.
- **Evidence:** the three `.elkr` inputs throw `IllegalArgumentException` on the oracle (stop 6 clear). Two planning facts
  corrected: what `getLine` throws in Java, and that `JavaMath.round` is reachable with assertions enabled.
- **Decisions:** D1-D6 as planned. D6's case throws on both sides, so R2 applied (knowvah/elk#64). The write-set grew by six
  files, comments only. No decision flagged.
- **Gates:** 1-7 green. Gate 4 failed once: the new doc comment in `GraphConfigurator.ts` moved five branch locations that
  `test/helpers/layered-compound-site-arms.json` names by line; corrected by that test's own procedure, and the rerun is green.
- **Follow-ups:** #255 (computed negative array sizes; rule 6.7).
- **Review (2026-12-18):** 17 findings, all fixed, none above a suggestion: corrected triggers and remedies (a port offset
  above about 2^31, not 1e16; the hierarchy remedies that are sure; `bigint` seeds; Firefox's `InternalError`), a link to
  the published page, and ten more pins. Journal rows "review".
