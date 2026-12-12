<!-- SPDX-License-Identifier: EPL-2.0 -->

# replay-dump-fallbacks: mission brief (issue #184, umbrella of #144 #158)

## Objective

The layered replay dump (`dumpLGraph`) names a value it has no encoder for by its TypeScript constructor. The recorders
encode the same value, or name its Java class. Three per-comparator patches hide the difference. Encode at the origin
instead: one shared fallback that both TypeScript encoders use ([D1](decisions.md#d1)), giving `Random`, `Spacings`,
`LayoutOptionProxy` and the `Map`/`HashMap` twin the recorder's form ([D2](decisions.md#d2)). This fixes #158 and
removes patch 2. Patch 3 shrinks from five classes with 60 importers to one case with one importer, with the reason in
its header ([D3](decisions.md#d3)), which is #144's second "done when".

Test tooling only. No `src/` library file, recorder, ref or comparator bar changes.

Paths without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18). Line numbers cite the base
`3f11258d`.

Exit:

- `dumpLGraph` and `Ctx.encode` share one fallback. New unit tests pin each of #144's five classes to the recorder's form.
- `compareOrderFullDump` accepts a replayed `Map` against a recorded `java.util.HashMap` and still rejects another class.
- The twin table exists once. `JAVA_HASH_MAP` / `isTsMapMarker` are gone from `layered-compound-replay-dump.ts`.
- `layered-site-replay-dump.ts` patches only LGraph elements outside the dumped graph, has exactly one importer
  (`layered-compound-replay-dump.ts`), and its header says why it stays. The other 59 importers use `dumpLGraph`.
- No assertion in an existing test changed (`frozen-check.sh`, [T2](batch-2/T2-retire-patches.md#frozen-check)).
- Queue gates 1-7 are green and journaled. One squashed commit on the base carries `Refs: #184` and
  `Subsumes: #144 #158`. `plans/roadmap.md` gains `## Revision <date> (replay-dump-fallbacks)`.

**Not in this mission** (from #184): any recorder or ref change; any replay assertion; shrinking #59's arm-search
candidates. Also not: what `compareFullDump` ignores ([D5](decisions.md#d5)), and the `changed` patches for elements
that left the graph (`withoutForeignRefs`, `withLeftRefsAsClass`).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/replay-dump-fallbacks-planning.md`. Run `gh issue view 184 --comments` and journal any comment newer
   than this brief.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/replay-dump-fallbacks .agent-notes/replay-dump-fallbacks-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add replay-dump-fallbacks mission brief"`. Journal the squash
   base: the driver's base if the prompt names one, otherwise that commit's parent (`3f11258d` at planning).
4. No JVM run is planned. Journal that `oracle-build.json` still names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004, since the refs are read as evidence, and the output of
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered` (not empty at
   planning; nothing is ported here).
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model / API / services:** none. The dump is an in-memory test structure. Its consumers are the replay
  comparators and the `changed` baseline (`recordImport` → `indexDump`, `layered-phase-replay-dump.ts`).
- **The baseline is the hidden coupling.** `changed` compares an import dump (`dumpLGraph`) with `Ctx.encode` by JSON
  text. If only one encoder learns a form, an unchanged property shows up as changed. That is why D1 shares the fallback.

| File | Action | Task |
| ---- | ------ | ---- |
| `test/helpers/layered-framework-replay.ts` (`:247-292`) | Modify (shared fallback, twin table, two arms) | T1 |
| `test/helpers/layered-site-replay-context.ts` (`:316`, `:353`) | Modify (`Ctx.encode` uses the fallback) | T1 |
| `test/helpers/layered-order-replay-compare.ts` (`:8-14`) | Modify (imports the table; comment) | T1 |
| `test/helpers/layered-framework-replay.test.ts`, `layered-order-replay-compare.test.ts` | Modify (add cases only) | T1 |
| `test/helpers/layered-compound-replay-dump.ts` (`:5`, `:27`, `:310-320`, `:378-411`) | Modify (patch 2 removed; comments) | T2 |
| `test/helpers/layered-site-replay-dump.ts` | Modify (narrowed; header) | T2 |
| The other 59 importers: 54 `src/alg/layered/**/*.test.ts`, 2 `test/helpers/*.test.ts`, 3 helpers (list: `grep -rl --include=*.ts layered-site-replay-dump src test`) | Modify (import and call name only) | T2 |
| `test/helpers/layered-phase-replay-compare.ts` (`:141-146`) | Modify (stale comment only, D5) | T2 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |
| `plans/replay-dump-fallbacks/**`, `plans/roadmap.md` (append), `.agent-notes/replay-dump-fallbacks.md` | Modify / Create | T1-T3 |

Read-only: `tools/vectors/LayeredFrameworkVectors/LayeredFrameworkVectorsDump.java:271-400` (`Encoder`),
`tools/vectors/LayeredSiteVectors/LayeredSiteVectorsEncoding.java:114-130`, `test/golden/refs/java/layered-*.json`,
`test/helpers/layered-compound-replay-mutation.test.ts` (frozen).

**Documentation against code** (the code wins): #144's table counts values the module visits, not values it changes;
four of its five classes come out unchanged. #144's open question says eight recorders leave `random` and `spacings`
out; they do so for `changed` only, and their full dumps hold both. Evidence for each is in D2 and D3.

## Quality gates

Per task, from `packages/elk-engine/`: `npx tsc --noEmit` and
`nice -n 10 npx vitest run src/alg/layered test/helpers` (about 1 minute; 499 files and 24,494 tests at planning). Set
the nine `*_SWEEP_DIR` variables to `/nonexistent` as below. Batch 3, from the repository root, journaled with numbers:

| Command | Pass | On fail |
| ------- | ---- | ------- |
| `npm run format:check` | exit 0 | fix and rerun |
| `npm run typecheck` | exit 0 | fix and rerun |
| `npm run complexity` | no violation printed (never trust the exit code alone) | fix and rerun |
| `env $SWEEPS npm run coverage` | exit 0, 90/90/90/90 | diagnose, then fix |
| `npm run docs:build` | exit 0 | fix and rerun |
| `npm run codeql` | exit 0 | fix the finding |
| `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/` | empty | stop 1 |

```bash
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
```

Baseline at planning (`3f11258d`): format, typecheck and complexity clean; coverage 1,262 files / 52,179 tests, 98.88 /
97.04 / 98.67 / 98.92. Start coverage, `docs:build` and `codeql` detached (`nohup nice -n 10 bash -c '…; echo "exit $?"'`),
poll in the foreground for at most 9 minutes at a time, and never end a turn while one runs. Above load 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 3: a frozen test fails once a value is encoded.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Shared fallback, tests first (#158 and the encodings of #144) | T1 | — | [x] |
| [2](batch-2/overview.md) | Retire patch 2, narrow patch 3, move 59 importers | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Evidence runs, gates, close-out, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`; no subagents (each task builds on the one before, and the 59 importer edits are one
scripted rename). About 2 h: T1 30 min, T2 30 min, T3 60 min, mostly coverage and CodeQL. Planning prototyped the whole
change in a scratch clone and it passed; the prototype is not kept, so write it again tests first.

## Landing

Subject: `test(layered): encode the replay dump's fallbacks at the dump` (wording is push-forward, ≤ 72 characters).
Body: why the fallback is shared (the `changed` baseline), what #144's open question turned out to be, and why one patch
stays. Footer: `Refs: #184` and `Subsumes: #144 #158`; no attribution lines (queue rule). Tag
`replay-dump-fallbacks/pre-squash`, run `git reset --soft <base>`, then one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-12)

All three tasks done; every exit item met. Both members are resolved: #158 by the shared twin table in the dump's
fallback, #144 by its second "done when" (the module stays for LGraph elements outside the dumped tree, with one
importer and the reason in its header).

- **Decisions:** D1-D5 followed as written; none needs review. One comment went further than D5 (journal, T2).
- **Gates:** 1-7 green, again after the review. 52,198 tests (19 added, 7 of them by the review), coverage 98.88 / 97.04 / 98.67 / 98.92. Refs and recorders unchanged.
- **Follow-up:** #219, `compareFullDump` could compare `random` and `spacings`.
- **Pre-squash history:** tag `replay-dump-fallbacks/pre-squash`; the commit before the review is
  `replay-dump-fallbacks/pre-review`. Both tags are local.
- **Issues:** the commit's footer (`Refs:`, `Subsumes:`) closes nothing on merge. #184, #144 and #158 are the maintainer's
  to close.
