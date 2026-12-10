<!-- SPDX-License-Identifier: EPL-2.0 -->

# vector-cache-key: mission brief (issue #183, umbrella of #134 #136 #179)

## Objective

`packages/elk-engine/tools/vectors/vector-cache.sh` keys every whole-program cache entry on two things no single
recorder reads. The first is a digest of every file under `tools/vectors/`, `test/corpus/elkt-curated/` and
`test/corpus/elkj-curated/`. The second is a salt over the raw bytes of `oracle-build.json`, which includes the
`builtAt` that `tools/oracle/build.sh --record-only` rewrites on every run. So a comment edit, or a re-record that
changes nothing, colds all 28 namespaces, and the `.elkj` recorder alone then takes hours. Key each program on what it
can observe instead: the salt without `builtAt` ([D1](decisions.md#d1)), and a per-program digest of the data files
that program declares in its own source ([D2](decisions.md#d2)). Prove it with tests ([D3](decisions.md#d3)), a full
cold run with no ref change, and a live warm run after `--record-only` ([D4](decisions.md#d4)).

#183's other two members are already done on this branch, each run alone while #183 waited for a ruling: #134 as
`5031acbe` and #136 as `2631c723` (see the comments on #183). This mission does #179's item and the final cold run.
The squash still carries `Subsumes: #134 #136 #179` (queue rule for umbrellas).

Paths below without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18). Line numbers cite
the base `2ab3cbb3`.

Exit:

- With D1's salt, `--record-only` that changes only `builtAt` leaves every entry warm. Every other field of
  `oracle-build.json` stays in the salt.
- Every whole-program `vc_run` program (42 at planning) carries a `// vector-cache inputs:` marker. Its entry key
  hashes only those paths. Row programs are unchanged.
- `test/vectors/vector-cache.test.ts` proves (a) a `builtAt`-only change stays warm, (b) a recorder edit colds that
  recorder, (c) an edit to another recorder does not, plus D3's edges. The fitness test
  `test/architecture/vector-cache-inputs.fitness.test.ts` holds every declaration to the program's literals.
- `tools/oracle/README.md` carries the runbook line (D5), and every present-tense description of the key is updated.
- The cold run of all 28 `vc_run` scripts leaves `test/golden/refs/` byte-identical to the base. After
  `--record-only`, every program prints `hit` (or `rows <n>/0`).
- Queue gates 1-7 are green and journaled. One squashed commit lands on the base, with footer `Refs: #183` and
  `Subsumes: #134 #136 #179`. `plans/roadmap.md` gains `## Revision <date> (vector-cache-key)`.

**Not in this mission:** env-driven options in the key and the `$ELK_MODELS_DIR` contents (one follow-up, D6); the
sweep cache (#139); `tools/oracle/build.sh` (D1 rejects changing it); any ref.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/vector-cache-key-planning.md`. Run
   `gh issue view 183 --comments`, and journal that it still carries `queue:ready` or `queue:planned`, and the approval
   comment D1 relies on.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/vector-cache-key .agent-notes/vector-cache-key-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add vector-cache-key mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`2ab3cbb3` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004. Save a copy to `$TMPDIR/oracle-build.before.json` (D4 diffs against it). Run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/` and journal it. It was not empty at planning;
   the mission ports nothing, so journal it and continue.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** The cache layout under `$ELK_ORACLE_DIR/vector-cache/<ns>/<Program>/<salt>/<inputs>/` keeps its
  shape. The values of `<salt>` and `<inputs>` change, so every entry goes cold once. Old salts stay on disk, never
  pruned (as today). No repository data changes, and no ref may change.
- **API contracts.** `vc_run`, `vc_salt` and `vc_init` keep their arguments and their stderr lines. The new contract is
  the marker line in each whole program's entry source. `vc_run` refuses a whole program without one ([D2](decisions.md#d2)).
- **Service dependencies.** None new. The proof runs the JVM recorders against the oracle, the p2 cache and `~/.m2`.
  It runs `build.sh --record-only` once against `~/git/knowvah/elk-oracle`, the only allowed writer.

| File | Action | Task |
| ---- | ------ | ---- |
| `packages/elk-engine/tools/vectors/vector-cache.sh` | Modify (salt part, per-program inputs, header) | T1, T3 |
| `packages/elk-engine/test/vectors/vector-cache.test.ts` | Create | T1 |
| `packages/elk-engine/tools/vectors/<Program>.java`, the 42 whole-program entries (list: T2) | Modify (marker comment only) | T2 |
| `packages/elk-engine/test/architecture/vector-cache-inputs.fitness.test.ts` | Create | T2 |
| `packages/elk-engine/tools/oracle/README.md` (`:40-42`) | Modify (runbook line) | T3 |
| `docs/architecture/{grandom,elk-json-text,alg-common,core-engine,elk-upgrade}.md` (lines in D5) | Modify | T3 |
| `packages/elk-engine/tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |
| `plans/vector-cache-key/{README,decision-journal}.md`, `plans/roadmap.md` (append), `.agent-notes/vector-cache-key.md` | Modify / Create | T1-T5 |

Read-only: `test/vectors/java-program.test.ts` (frozen; harness model), `test/architecture/elk-pin.fitness.test.ts`
(frozen; finds `vc_run` scripts the same way), `tools/vectors/java-program.sh` (`jp_sources`), `tools/oracle/build.sh:150-158`,
the 28 `vc_run` scripts.

## Quality gates

Per task: `npx vitest run test/vectors test/architecture` from `packages/elk-engine/`, plus `bash -n` and
`shellcheck` on `vector-cache.sh` (prettier has no `.sh` parser). T3 runs queue gates 1-6 from the repository root
before the cold run. T4 runs gate 7. Journal every gate with its numbers:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: 200 at the last mission
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7, after T4's cold run
```

The baseline at planning (`2ab3cbb3`) was green: 1,260 files and 52,136 tests passed
([decisions.md § Baseline](decisions.md#baseline)). Start coverage, `docs:build`, `codeql` and every JVM run
detached (`nohup nice -n 10 bash -c '…; echo "exit $?"'`). Poll each in the foreground for at most 9 minutes at a time,
and never end a turn while one runs. Check `uptime` before each; above 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 4 (a frozen salt test fails under D1's
framing) and stop 5 (`--record-only` rewrites more than `builtAt`).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Cache layer: salt without `builtAt`, per-program inputs, tests first | T1 | — | [x] |
| [2](batch-2/overview.md) | Markers on the 42 whole programs, fitness test | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Docs, runbook line, gates 1-6 | T3 | 2 | [x] |
| [4](batch-4/overview.md) | Full cold run (gate 7), live warm proof | T4 | 3 | [x] (live (a) substituted; #216) |
| [5](batch-5/overview.md) | Close-out: follow-up, roadmap, notes, squash | T5 | 4 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: T1 and T2 share
`vector-cache.sh`'s contract, and T2's 42 one-line markers depend on T1's syntax. It owns every commit, every `gh`
call, `plans/` and `.agent-notes/`.

**Time:** about 7 h wall, most of it unattended. T1 90 min, T2 60 min, T3 50 min (coverage, CodeQL), T4 about 4 h
(`elkj` detached for about 3 h 20 min; the other 27 scripts and the live proof run beside it or after it), T5 20 min.

**Order matters:** nothing that can move a salt (`vector-cache.sh`, `java-program.sh`, any program source or calling
script, any declared input) may change after T4's cold run starts. A late edit means rerunning T4 for every program it
reaches.

## Landing

Subject: `fix(vectors): key the vector cache on what each recorder reads` (≤ 72 characters, lowercase; the wording is
push-forward). The body gives the why: `builtAt` and the whole-tree digest made every edit and every re-record cold
everything; D1 (the maintainer's acceptance of a cold run per adopted bundle); D2 (the marker, and the widened keys for
`test/golden/inputs/` and `test/corpus/generated/`); the cold run, with no ref change, and the live warm proof. Footer
lines: `Refs: #183` and `Subsumes: #134 #136 #179`, with no attribution lines (queue rule). Tag
`vector-cache-key/pre-squash`, run `git reset --soft <base>`, then make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md)
· [diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-10)

- **Tasks:** 5 of 5 done. T4's live (a) ran as a substitute: `build.sh --record-only` refused the oracle worktree
  (exit 2) because an IDE's Java language server had rewritten 46 `.project` files there on 2026-12-01. Stop 5
  applied (no rebuild, nothing restored); #216 (`needs-ruling`) asks the maintainer how to proceed. The substitute, a
  scratch `ELK_ORACLE_DIR` whose `oracle-build.json` differs only in `builtAt`, gave 42 `hit` and 2 `rows n/0`, every
  output `cmp`-identical to its ref.
- **Exit criteria:** D1 salt (test (a), substitute live run); 42 markers, refusal on a missing or bad one; 25
  cache-layer tests and 7 fitness tests; runbook line and five docs (plus `alg-common.md:135-136`, found by the D5
  grep); cold run of all 28 scripts with gate 7 empty (`elkj` 14,454 s); one-recorder probe colded only
  `ElktLexerVectors`.
- **Gates:** format, typecheck, complexity clean; coverage 1,262 files / 52,168 tests, 98.88 / 97.04 / 98.67 /
  98.92 (a first run lost two 60 s spore tests to external load, rerun green); `docs:build` 200 warnings; CodeQL ok;
  gate 7 empty.
- **Decisions journaled:** marker spelling and column-0 rule, refusal in both cache modes, `vc_salt` failure now
  returns, declaration granularity, the coarser `LayeredFramework` declaration, the extra doc line, the stop 5
  diagnosis and substitute.
- **Filed:** #215 (`follow-up`, `cause:tooling`, D6), #216 (`needs-ruling`, `cause:tooling`).
