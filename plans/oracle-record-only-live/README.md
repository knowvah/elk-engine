<!-- SPDX-License-Identifier: EPL-2.0 -->

# oracle-record-only-live: mission brief (issue #216)

## Objective

`tools/oracle/build.sh --record-only` refused the oracle worktree because an IDE had rewritten 46 `.project` files there. That
blocked one proof of #183: a live `--record-only` followed by a warm rerun of every cached recorder (live (a) of
`plans/vector-cache-key/`). The maintainer chose option 1 of #216 on 2026-12-12, "I'm ok with 1. I've done the maintainer
actions": the files are restored, `--record-only` is expected to pass, and live (a) is rerun as written. This mission runs it
and records the result.

Exit:

- `build.sh --record-only` exits 0 and changes only `builtAt` in `oracle-build.json`.
- After it, all 29 `vc_run` scripts run: 43 whole programs print `hit`, the two row programs print `rows 281/0` and
  `rows 126/0`, and all 51 output files are `cmp`-identical to `test/golden/refs/java/` (D1).
- `packages/elk-engine/tools/oracle/README.md` says to keep IDEs out of the worktree and how to recover (D4).
- The sweep stamps that still hash `builtAt` are filed as one follow-up (D6).
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (oracle-record-only-live)`; #216 has a hand-back comment.

**Not in this mission:** any edit of `build.sh` or `vector-cache.sh` (option 2 of #216 was not chosen); the sweep stamps' fix;
what the vector cache key leaves out (#215); the pin move (#248); any change in `src/`, a test or a ref.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md) and [decision-journal.md](decision-journal.md), and run `gh issue view 216 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/oracle-record-only-live` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add oracle-record-only-live mission brief"`. Journal the squash base:
   the driver's base if the prompt names one, otherwise that commit's parent (`a06de2d0` at planning).
4. Journal that `../elk-oracle/oracle-build.json` names `8bca22f4…` (the content of
   `packages/elk-engine/tools/oracle/ELK_COMMIT`) with patches `0001`-`0004`. If not, halt (stop 2).
5. Find the first batch below marked `[ ]` and resume at its first incomplete task.

## Blast radius

- **Data model:** `oracle-build.json` gets a new `builtAt` and nothing else. The vector cache ignores that member (#183). The
  12 `tools/oracle/*-sweep.sh` stamps (`compute_stamp`) do not, so each of those scripts re-records on its next run (D6; run for
  the compound sweep, read for the other 11). No test reads a stamp.
- **API contracts, service dependencies, `src/`, tests, refs:** none.

| File | Action | Task |
| ---- | ------ | ---- |
| `../elk-oracle/oracle-build.json`, `../elk-oracle/vector-cache/` | Through the scripts only | T1 |
| `packages/elk-engine/test/corpus/.compound-sweep/` (ignored by git) | Through `compound-sweep.sh` only | T1 |
| `packages/elk-engine/tools/oracle/README.md` | Modify (one paragraph) | T2 |
| `plans/oracle-record-only-live/`, `plans/roadmap.md` (append) | Modify | T1-T3 |
| `.agent-notes/oracle-record-only-live.md`, only if novel | Create | T3 |

**Issue versus code,** checked at planning on `a06de2d0`:

- The issue counts 28 scripts, 42 whole programs and 50 outputs. #178 added `graphviz-layouter-vectors.sh`, so the numbers are
  29, 43 and 51 (R1).
- `--record-only` already passed once, on 2026-12-16 (`plans/graphviz-layouter/`, row 13:44), but that run also added a jar, so
  every salt moved and it proved nothing about `builtAt` alone.
- "About 2 minutes, warm" holds for all but one program: `GraphvizLayouterVectors` has no entry for its committed sources (D2).

## Quality gates

**T3,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/src   # gate 7
```

Gate 7 must print nothing. No recorder's input changes, and T1 reruns every `vc_run` recorder anyway.

**Baseline at planning:** the "planning" rows of the journal.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.

## Stop conditions

Halts:

1. **The oracle worktree is dirty again,** or `--record-only` exits non-zero. Restore nothing by hand: queue sessions write
   there only through `build.sh`. Comment the file list on #216 and halt.
2. **The oracle's identity is not the pin with patches `0001`-`0004`,** or `--record-only` changes anything besides `builtAt`.
3. **A recorder misses after `--record-only`.** That would be a defect in #183's key. Do not start `elkj-vectors.sh` (D3);
   diagnose first (mechanism, origin, causal chain, ruled out).
4. **An output differs from its ref** (AD-13). Never commit it.
5. A file outside the write-set needs a change, or the same gate fails twice after a diagnosed fix.

Waits: 1-minute load above 12 before a JVM run or `coverage`. A `phase-sweep.test.ts` time limit under load is #236; rerun with
`VITEST_MAX_WORKERS=4`.

**Push forward** (decide and journal): the wording of the README paragraph and of the follow-up issue, the runner's shape.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The live run | T1 | — | [x] |
| [2](batch-2/overview.md) | README paragraph and follow-up | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Gates, records, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: the tasks are small and sequential. One
temporary commit per task. **Time:** the recorder runs take seconds when warm (all 29 scripts took 28 s at planning, and 27
exited 0); the gates set the length, and `coverage` took 527 s at planning.

## Landing

Subject: `docs(oracle): keep ides out of the oracle worktree` (≤ 72 characters, lowercase). The body gives the why: a Java
language server that opens the worktree rewrites tracked `.project` files, and `build.sh` then refuses it; with the files
restored, a record-only run changed only `builtAt` and every cached recorder stayed warm, which closes the open proof of #183.
Footer `Refs: #216`, no attribution lines (queue rule). Tag `oracle-record-only-live/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-18)

- **Tasks:** 3 of 3 done (T1-T3); nothing blocked.
- **Result:** `build.sh --record-only` exits 0 and changed only `builtAt`. After it, 43 whole programs hit, the row programs
  printed `rows 281/0` and `rows 126/0`, and all 51 outputs equal their refs.
- **Decisions:** D1-D6 applied as written; none needs a ruling.
- **Gates:** 1-7 green (journal).
- **Follow-up:** #257, the sweep stamps that still hash `builtAt`.
