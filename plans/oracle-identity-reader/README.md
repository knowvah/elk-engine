<!-- SPDX-License-Identifier: EPL-2.0 -->

# oracle-identity-reader: mission brief (issue #260, subsumes #199 and #257)

## Objective

The shell scripts under `packages/elk-engine/tools/` each carry their own copy of two reads: the pin (`ELK_COMMIT`, 45 inline
reads in 44 scripts, #199) and the oracle's build manifest (`oracle-build.json`, 12 sweep stamps, #257). The 12 stamps hash
`builtAt`, so a `build.sh --record-only` that changes nothing makes every sweep record again. This mission puts both reads in one
sourced file, `tools/lib/oracle-identity.sh`, and moves every site to it. The maintainer approved the ticket (`queue:ready`).

Exit:

- `grep -rn 'ELK_COMMIT")' tools --include=*.sh` (from `packages/elk-engine`) prints one line, in `tools/lib/oracle-identity.sh`;
  `vector-cache.sh` keeps no copy of either read.
- Sweep, then `build.sh --record-only`, then the same sweep: it prints `fresh`. Shown for 11 sweeps; `dot-export-sweep.sh` has no
  such line and is shown another way (D6).
- An edit of the new file turns the vector cache cold (D3), shown by a test.
- Every vector ref and every sweep's results are byte-identical to before.
- No existing assertion changes. Queue gates 1-7 are green and journaled; one squashed commit sits on the base;
  `plans/roadmap.md` has `## Revision <date> (oracle-identity-reader)`; #260 has a hand-back comment.

**Not in this mission:** the other copies in the same scripts (`oracle_field`, `newest_jar`, `build_classpath`); what the vector
cache key leaves out (#215); `build.sh` still writes `builtAt`; any change in `src/`, a ref, a recorder `.java` or an oracle patch.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md) and [decision-journal.md](decision-journal.md), and run `gh issue view 260 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/oracle-identity-reader` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add oracle-identity-reader mission brief"`. Journal the squash base: the
   driver's base if the prompt names one, otherwise that commit's parent (`c9291912` at planning).
4. Journal that `../elk-oracle/oracle-build.json` names `6949e704…` (the content of `tools/oracle/ELK_COMMIT`) with patches
   `0001`-`0003`. If not, halt (stop 1).
5. Find the first batch below marked `[ ]` and resume at its first incomplete task. Before starting a long run, check whether an
   earlier session left it running or finished (its log under `$TMPDIR`, `pgrep -fl elkj`).

## Blast radius

Paths are under `packages/elk-engine/`.

- **Data model:** no format changes. Every vector cache salt moves once (`vector-cache.sh` and the scripts are in it), and all 12
  stamps move once. Old cache entries stay on disk, unused.
- **API contracts, service dependencies, `src/`, refs:** none.

| File | Action | Task |
| ---- | ------ | ---- |
| `tools/lib/oracle-identity.sh` | Create (mode 100644, sourced only) | T2 |
| `tools/vectors/vector-cache.sh` | Modify | T2 |
| `test/vectors/oracle-identity.test.ts` | Create | T2 |
| 37 `tools/vectors/*-vectors.sh` (all but `core-jdk` and `java`) | Modify, the pin read | T3 |
| `tools/oracle/{build,java-tests}.sh`, `tools/melk/sync-sources.sh`, `tools/arm-search/instrument.sh` | Modify, the pin read | T3 |
| 12 `tools/oracle/*-sweep.sh` (all with `compute_stamp`) | Modify, the stamp; 3 also the pin read | T3 |
| `test/architecture/oracle-identity.fitness.test.ts` | Create | T3 |
| `tools/oracle/README.md`; `docs/architecture/{grandom,elk-json-text,elk-upgrade}.md` at the repository root | Modify | T4 |
| `.agent-notes/{oracle-record-only-live,corpus-sweeps-asserts,vector-cache-key,elk-pin-reader}.md` | Append a "superseded" line | T4 |
| `../elk-oracle/` (sweeps, `vector-cache/`, `oracle-build.json`), `test/corpus/.*-sweep/` (ignored by git) | Through the scripts only | T6-T8 |
| `plans/oracle-identity-reader/`, `plans/roadmap.md` (append), `.agent-notes/oracle-identity-reader.md` (if novel) | Modify | all |

**Issue versus code,** checked on `c9291912`: the counts (45 reads, 44 scripts, 12 stamps, 0 sweeps that source `vector-cache.sh`)
still hold after the pin move of #248. Two things the issue does not say: `java-program.test.ts` pins the output of `vc_salt` (D3),
and `dot-export-sweep.sh` never prints `fresh` (D6). The order "before #248" is moot, because #248 has landed.

## Quality gates

Per task, from `packages/elk-engine`: `bash -n` and `shellcheck -x` of each touched script (no new finding), and
`npx vitest run test/vectors test/architecture test/melk`.

**T9,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/src   # gate 7
```

**Baseline at planning:** the "planning" rows of the journal.

**Long runs** start detached (`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`), under
`caffeinate -i -w <pid>`, and are polled at most 9 minutes at a time. Never end a turn while one runs. Do not run `coverage` while a
sweep rewrites its directory: the tests read `test/corpus/.*-sweep/` and `../elk-oracle/sweep/`.

## Stop conditions

Halts:

1. **The oracle's identity is not the pin with patches `0001`-`0003`,** `--record-only` changes anything besides `builtAt`, or
   `build.sh` calls the worktree stale. Restore nothing by hand.
2. **A vector output differs from its ref, or a sweep result from its "before" digest** (AD-13). Never commit it. Diagnose first.
3. **An existing test can pass only with a changed assertion** (AD-13). D3 is there to avoid this; do not edit
   `java-program.test.ts` or `vector-cache.test.ts`.
4. **A cache or sweep is cold after `--record-only` in T8.** That is a defect in this mission's fix: diagnose it.
5. A file outside the write-set needs a change, or the same gate fails twice after a diagnosed fix.

Waits: 1-minute load above 12 before a JVM run or `coverage`. If other programs keep it there for hours, journal it and go on with
one job at a time, as the pin move did. Never stop a process this mission did not start.

**Push forward** (decide and journal): comment wording, the runner's shape, the order of the short recorders and sweeps, the
helpers inside the two new tests.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The shared reader and its callers | T1-T3 | — | [x] |
| [2](batch-2/overview.md) | Prose, then a review before the cold runs | T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | Cold runs and the record-only proof | T6-T8 | 2 | [x] |
| [4](batch-4/overview.md) | Gates, records, squash | T9 | 3 | [x] |

## Execution model

Recommended executor: `fable`. Work inline: the edits are one mechanical change across files that must agree. One temporary commit
per task. **Time:** the machine runs decide it, not the edits. Recorded runs of the two long ones: `elkj-vectors.sh` cold 4 h 51 min
and `elkj-sweep.sh --jobs 6` 5 h 30 min to 9 h 50 min by load. The ticket names this cost, and D5 says why both are run.

## Landing

Subject: `chore(tools): read the oracle identity in one shell file` (≤ 72 characters, lowercase). The body gives the why: every
script had its own copy of the read, so #183's fix (leave `builtAt` out) reached the vector cache and not the 12 sweep stamps.
Footer, both lines: `Refs: #260` and `Subsumes: #199 #257`; no attribution lines (queue rule). Tag
`oracle-identity-reader/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-24)

**State: done.** One squashed commit on `c9291912`; tag `oracle-identity-reader/pre-squash` keeps the per-task history. Not pushed,
unsigned.

- **Tasks.** T1-T9 complete, none blocked.
- **Reader.** `tools/lib/oracle-identity.sh` holds the only pin read (45 before) and the only manifest text for the vector cache salt and
  the 12 sweep stamps. A fitness test keeps the pin read and the sweep stamps so.
- **Record-only proof.** After a `--record-only` that changed only `builtAt`: 11 sweeps `fresh`, `dot-export` as D6 describes, 43 whole
  programs `hit`, rows `281/0` and `126/0`.
- **Unchanged evidence.** All 37 recorder scripts byte-equal to their refs; all 13 sweeps equal to `before.sha256` (`json` without its
  `ms` field, which holds a time).
- **Assertions.** None changed; three new test files (one, `sweep-stamps.test.ts`, and two helper files from the review).
- **Beyond the brief.** A sweep now stops when the manifest cannot be read (T5). Two more notes have a "superseded" line.
- **Decisions.** D1-D7 applied as written. The maintainer's "one chunk at a time", relayed by another session, replaced `--jobs 6` in T7.
- **Interruptions.** A reboot during T7; the sweep resumed under its stamp.
- **Gates.** 1-7 green (journal).
- **Issues.** Filed: #265 (`follow-up`). Commented: #260, #263. Closed: none.
- **Open for the maintainer.** Closing #260, #199 and #257; signing the commit.
