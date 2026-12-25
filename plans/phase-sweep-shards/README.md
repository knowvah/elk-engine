<!-- SPDX-License-Identifier: EPL-2.0 -->

# phase-sweep-shards: mission brief (issue #236)

## Objective

`test/corpus/phase-sweep.test.ts` replays 15,101 cases in one `it` with a 900 s limit. Under coverage it takes 567 s on a quiet
machine, so a slowdown of 1.6 fails `npm run coverage` with `mismatches=0`. This mission splits the sweep into four test files
that run in parallel, each with a quarter of the cases and the same 900 s limit. No case, hash or limit changes.

Exit:

- Four files `test/corpus/phase-sweep-<n>.test.ts` replace `phase-sweep.test.ts` (D1, D2). Together they check the same cases:
  15,101 at stride 2 (1,320 of them `throws`) and 30,265 at stride 1, `mismatches=0`.
- Unit tests prove that the shards are a partition and that every shard has its file (D3).
- In the coverage gate no phase shard takes longer than `pipeline-sweep.test.ts`, the slowest of the other files.
- The docs name the new files, and `CONTRIBUTING.md` says what to do with a time-limit failure under load (D5).
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (phase-sweep-shards)`; #236 has a hand-back comment.

**Not in this mission:** any change in `src/`, a ref, a recorder or sweep data; any time limit; splitting another sweep (D4);
making the replay itself faster.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md) and [decision-journal.md](decision-journal.md), and run `gh issue view 236 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/phase-sweep-shards` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add phase-sweep-shards mission brief"`. Journal the squash base: the
   driver's base if the prompt names one, otherwise that commit's parent (`251d4e77` at planning).
4. Find the first batch below marked `[ ]` and resume at its first incomplete task.

No JVM runs. The recorded sweep is already in `packages/elk-engine/test/corpus/.phase-sweep/` (gitignored); without it the
shards skip and this mission has no evidence, so check that it is there.

## Blast radius

- **Data model, API contracts, service dependencies, `src/`, refs:** none. The format of `results.jsonl` does not change.
- **Test tooling:** one sweep and the prose that names its file.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ------ | ---- |
| `test/helpers/layered-phase-sweep-shard.ts` | Create | T1 |
| `test/helpers/layered-phase-sweep-shard.test.ts` | Create | T1 |
| `test/corpus/phase-sweep-1.test.ts` to `phase-sweep-4.test.ts` | Create | T1 |
| `test/corpus/phase-sweep.test.ts` | Delete | T1 |
| `tools/oracle/phase-sweep.sh` | Modify (header comment) | T2 |
| `docs/architecture/alg-layered.md`, `docs/architecture/elk-upgrade.md` (root) | Modify | T2 |
| `CONTRIBUTING.md` (root) | Modify (one paragraph) | T2 |
| `.agent-notes/resize-zero-size-nan.md`, `.agent-notes/compound-models-rows.md` (root) | Modify (one observation each) | T2 |
| `plans/phase-sweep-shards/`, `plans/roadmap.md` (append) | Modify | all |
| `.agent-notes/phase-sweep-shards.md` (root), only if novel | Create | T3 |

**Documentation versus code,** found at planning: `docs/architecture/alg-layered.md`, section 8.5, gives 15,003 and 30,074 cases
from the recording of mission 7b. Today's recording gives 15,101 and 30,265, because cases that throw are replayed too. The row
is that mission's record; leave its numbers.

_Correction (review, 2026-12-19):_ the reason above is incomplete. Mission 7b's recording had no case that throws. In today's, at
the pin `8bca22f4`, 2,648 cases throw `UnsupportedGraphException`: 27,617 are ok (2,457 fewer) and 1,792 refused (191 fewer). The
sweep replays ok and throws cases, so it checks 191 more. The row now says whose numbers it holds.

## Quality gates

**T1 and T2,** from the repository root: `npm run typecheck`; `npx prettier --check <changed files>`; and the runs their task
files name.

**T3,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/src   # gate 7: prints nothing
```

**Baseline at planning:** the "planning" rows of the journal.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.

## Stop conditions

Halts:

1. **A shard reports a mismatch, or the shards' `checked` or `throws-checked` counts do not add up** to the exit's numbers. The
   split lost or changed a case: diagnose it (mechanism, origin, causal chain, ruled out). Never touch a hash or the data.
2. **It would take a higher limit, a higher default stride or a dropped case** to get green (AD-13).
3. A file outside the write-set needs a change, a decision turns out to be wrong, or the same gate fails twice after a
   diagnosed fix.

Waits: 1-minute load above 12 before `coverage`. If a run fails on a time limit alone, rerun it with `VITEST_MAX_WORKERS=4` and
journal both runs; which test hit its limit is evidence for #236.

**Push forward** (decide and journal): names of helpers and test titles, the wording of prose, whether the shard count needs to
be five because the exit's timing is missed with four.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Split the sweep, correct the prose | T1, T2 | — | [x] |
| [2](batch-2/overview.md) | Gates, records, squash | T3 | 1 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: three small sequential tasks, one temporary
commit each. **Time:** the edits are small and the gates set the length; `coverage` took 328 s with the prototype's warm order.

## Landing

Subject: `test(corpus): split the phase sweep into four files` (≤ 72 characters, lowercase). The body gives the why: one `it`
replayed every case in 567 s of its 900 s limit and held the gate open alone, so outside load failed a run without a mismatch;
four files share the cases and each keeps the limit. Footer `Refs: #236`, no attribution lines (queue rule). Tag
`phase-sweep-shards/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-19)

- **Tasks:** 3 of 3 done (T1, T2, T3). Nothing is blocked.
- **Result:** four shards of 177 to 180 s replace one test of 567 s; the coverage gate takes 326 s instead of 579 s. The shards
  check the same 15,101 cases (30,265 at stride 1), `mismatches=0`.
- **Decisions:** D1 to D5 as planned; two small ones in the journal (two extracted functions, the place of the new paragraph).
- **Gates:** 1-7 green.
- **Follow-ups:** none filed. The wall-clock limits of other tests stay sensitive to outside load (D5).
- **Review:** 14 findings, all fixed (journal, rows `review`). A shard now fails instead of passing when the stride is invalid or the
  recording selects no case, and the verdicts and the log line have unit tests.
