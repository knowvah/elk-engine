<!-- SPDX-License-Identifier: EPL-2.0 -->

# vector-ref-stamps: mission brief (issue #214)

## Objective

Most JVM vector refs under `packages/elk-engine/test/golden/refs/java/` carry the ELK pin they were recorded at, but no test
reads that stamp, so a ref left un-re-recorded after a pin move passes everything. This mission adds the check, makes "which
refs carry no stamp" a committed list with reasons, and stamps the two label refs that lack one.

Exit:

- A test reads every ref in that directory and fails on a stamp that is not the pin, on a ref without a stamp that is not on
  the exempt list, and on a listed ref that has one (D1, D2). It replaces `EXPECTED_STAMPING_RECORDERS` (D3).
- `label-sizing.json` and `layered-label-metrics.json` differ from the base by one added header line each, and no other ref
  has a diff (D4).
- The runbook stays correct for the next pin move, which is #248: sections 5, 7, 9 and 11 (D5, D6, D8).
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (vector-ref-stamps)`; #214 has a hand-back comment.

**Not in this mission:** renaming the 18 `elkCommit` keys to `oracle`; a shared shell reader of the pin (#199); the pin move
(#248); any change in `src/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md) and [decision-journal.md](decision-journal.md), and run `gh issue view 214 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/vector-ref-stamps` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add vector-ref-stamps mission brief"`. Journal the squash base: the
   driver's base if the prompt names one, otherwise that commit's parent (`ccebfb4f` at planning).
4. Journal that `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` (the content of
   `packages/elk-engine/tools/oracle/ELK_COMMIT`) with patches `0001`-`0004`. If not, halt (stop 3).
5. Find the first batch below marked `[ ]` and resume at its first incomplete task.

## Blast radius

- **Data format:** two committed refs and two uncommitted recorder outputs (`awt-remeasure.json`,
  `label-sizing-corpus.json`) gain the header key `oracle`. Their readers take named fields (`measurer`, `texts`, `models`,
  `sizes`) or match the four-space entry lines, so none sees the new key.
- **API contracts, service dependencies, `src/`:** none.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `test/golden/vector-ref-stamps.test.ts` | Create | T1 |
| `test/architecture/elk-pin.fitness.test.ts` | Modify (the count goes) | T1 |
| `tools/vectors/LabelSizingVectors.java`, `tools/vectors/label-sizing-vectors.sh` | Modify | T1 |
| `tools/vectors/LayeredLabelMetricsVectors.java`, `tools/vectors/layered-label-metrics-vectors.sh` | Modify | T1 |
| `test/golden/refs/java/label-sizing.json`, `test/golden/refs/java/layered-label-metrics.json` | Re-record by script | T1 |
| `docs/architecture/elk-upgrade.md`, `docs/architecture/text-sizing-seam.md`, `docs/conformance.md` (root) | Modify | T2 |
| `.agent-notes/last-ulp-bar.md` (root; one superseded note) | Modify | T2 |
| `plans/vector-ref-stamps/`, `plans/roadmap.md` (append) | Modify | T1-T3 |
| `.agent-notes/vector-ref-stamps.md` (root), only if novel | Create | T3 |

**Issue versus code,** checked at planning on `ccebfb4f`:

- The directory holds 71 refs, not 70: 37 stamped `oracle`, 18 stamped `elkCommit`, 16 without a stamp. The count constant is
  49, not 48. `graphviz-layouter.json` (#178) came in between. The 16 are the ones the issue names.
- The issue calls `layered-label-metrics.json` ELK output. Its recorder calls the JDK only (D7). It is stamped all the same.
- `test/docs/elk-upgrade-runbook.test.ts` pins no list of tests, so the new entry in section 11 needs no edit there.
- The issue does not mention runbook section 7.2, which compares `awt-remeasure.json` byte for byte with
  `layered-label-metrics.json` (D6), or section 9, which compares `label-sizing-corpus.json` across pins (D5).

## Quality gates

**Per task:** `npm run typecheck`; `npx prettier --check <changed files>`; from `packages/elk-engine`,
`npx vitest run test/golden/vector-ref-stamps.test.ts test/golden/label-sizing.test.ts test/architecture test/docs test/helpers/layout-test-labels.test.ts test/helpers/layout-test-labels.append-only.test.ts test/helpers/layout-test-text-measurer.test.ts`.

**T3,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --numstat <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/src   # gate 7
```

Gate 7 must print exactly two rows, `1 0` for each of the two label refs. The only recorders whose inputs change are the two
label scripts. They do not run through `vector-cache.sh`, so no cache salt moves and no other recorder has to be rerun.

**Baseline at planning:** the "planning" rows of the journal.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.

## Stop conditions

Halts:

1. **A ref diff beyond one added line** in the two label refs, or any diff in another ref (AD-13). Do not commit it.
2. **An existing expected value has to change,** other than the count of D3. Counts and lists of evidence follow R1.
3. **The oracle is not the pinned one with patches `0001`-`0004`,** or the platform is not macOS arm64 with JDK 21.0.1. The
   label refs are never recorded anywhere else.
4. A file outside the write-set needs a change that the issue does not cover.
5. The same gate fails twice after a fix. Journal the diagnosis (mechanism, origin, causal chain, ruled out) first.

Waits: 1-minute load above 12 before a JVM run or `coverage`. A `phase-sweep.test.ts` time limit under load is #236; rerun with
`VITEST_MAX_WORKERS=4`.

**Push forward** (decide and journal): names and wording inside the new test, the wording of docs and comments, splitting a
function for the complexity limits, inventories that follow the evidence (R1), and a stale sentence about vector stamps in a
file the mission already edits.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The check and the two stamps | T1 | — | [x] |
| [2](batch-2/overview.md) | Runbook and docs | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Gates, records, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: the tasks are small and sequential. One
temporary commit per task; the orchestrator owns every commit, every `gh` call, `plans/` and `.agent-notes/`. **Time:** the
edits are minutes of work and each label recorder runs 1 to 3 seconds; the gates set the length (the coverage time is in the
journal's planning row).

## Landing

Subject: `test(vectors): check the pin stamp of every jvm vector ref` (≤ 72 characters, lowercase). The body gives the why: a
vector ref left behind by a pin move passed every test; the exempt list replaces the count of stamping recorders; the two
label refs gain the stamp and nothing else. Footer `Refs: #214`, no attribution lines (queue rule). Tag
`vector-ref-stamps/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary

Done, 3 of 3 tasks. Every vector ref's stamp is checked, the two label refs carry one, the count of stamping recorders is
gone, and the runbook is ready for #248. Gates 1-7 are green (journal). No departure from the decisions, nothing blocked,
nothing filed. For review: D3 (an existing assertion edited under R1) and D7 (what the stamp of
`layered-label-metrics.json` means).
