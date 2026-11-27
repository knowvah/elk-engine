<!-- SPDX-License-Identifier: EPL-2.0 -->

# run-lines-name-scripts: mission brief (issue #134)

## Objective

Mission recorder-pin-source (#96, D3) made `tools/vectors/core-jdk-vectors.sh` and `tools/vectors/guava-vectors.sh`
the documented way to record `awt`, `regex`, `character`, `regex-boundary`, `stream-sum` and `guava.json`. Three
places still give the bare `java` command, or name the program without its script. Point them at the scripts, and
reword the prose that cites those headers so it stays true. Then prove that the edited recorders still write
byte-identical refs.

Exit (#134 "Done when", plus [D2](decisions.md#d2)):

- `tools/vectors/CoreJdkVectors.java:21` and `tools/vectors/GuavaVectors.java:11` (`// Run:` lines) name their
  scripts.
- `docs/translation-rules.md:72` (the issue says `:70`; the line has moved) names `tools/vectors/guava-vectors.sh`
  beside `GuavaVectors.java`, as the same sentence already does for `java-vectors.sh`.
- The prose that says the scripts run "the command in the program's header" no longer refers to a header that has
  changed: `core-jdk-vectors.sh:3-5`, `guava-vectors.sh:6` and `docs/architecture/elk-upgrade.md:358-359`.
- A cold run of `tools/vectors/core-jdk-vectors.sh "$T"` and `tools/vectors/guava-vectors.sh "$T"` from the edited
  tree into a fresh `$T` matches `test/golden/refs/java/{awt,regex,character,regex-boundary,stream-sum,guava}.json`
  under `cmp`. No file under `test/golden/refs/` differs from the base. A changed byte is an AD-13 STOP
  ([D4](decisions.md#d4)).
- Queue gates 1-7 are green and journaled. The mission lands as one squashed commit on the base, with footer
  `Refs: #134`. `plans/roadmap.md` gains `## Revision <date> (run-lines-name-scripts)`.

**Not in this mission:** the vector-cache key (#179, #183); `label-sizing-vectors.sh` (#136); `AlgCommonVectors`
under `-XX:hashCode=2` (#135); pinning `-XX:hashCode=2` in these two scripts (that would be a ref re-record); the
translated `docs-site/guide/java-foundations.md:32` ([D5](decisions.md#d5)); any code change to a recorder.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md), `.agent-notes/run-lines-name-scripts-planning.md`,
   `.agent-notes/recorder-identity-hash.md` and `.agent-notes/recorder-pin-source.md` (first observation). Then run
   `gh issue view 134 --comments` and `gh issue view 183`. **If #134 carries `queue:subsumed`, or #183 has lost
   `needs-ruling` (it is approved), halt before any edit and ask whether to run #134 alone or under #183.**
   [D1](decisions.md#d1) explains why.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/run-lines-name-scripts .agent-notes/run-lines-name-scripts-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add run-lines-name-scripts mission brief"`. Record the squash
   base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`63c7c15e` at
   planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004. At planning it did, built 2026-11-25T00:05:58Z. `guava-vectors.sh` refuses to run otherwise.
   Run `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.core`; it was empty at
   planning. Neither recorder loads an ELK bundle; journal both checks anyway.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. The work edits comments and prose only. The six refs are the evidence, and they stay byte for
  byte.
- **API contracts.** None. No script changes its arguments, flags or outputs.
- **Service dependencies.** None. The two scripts run on the reference JDK (21.0.1), and Guava comes from the p2
  cache. The vector cache (`tools/vectors/vector-cache.sh`) hashes the whole `tools/vectors/` tree, so every cached
  `vc_run` namespace goes cold once ([D3](decisions.md#d3)). That costs the next recorder run time. No ref changes
  because of it.

| File | Action | Task |
| ---- | ---- | ---- |
| `tools/vectors/CoreJdkVectors.java` (line 21 only, a comment) | Modify | T2 |
| `tools/vectors/GuavaVectors.java` (line 11 only, a comment) | Modify | T2 |
| `tools/vectors/core-jdk-vectors.sh` (header comment, lines 3-6) | Modify | T2 |
| `tools/vectors/guava-vectors.sh` (header comment, lines 3-7) | Modify | T2 |
| `docs/translation-rules.md` (line 72, the "Proof:" bullet) | Modify | T2 |
| `docs/architecture/elk-upgrade.md` (lines 358-359) | Modify | T2 |
| `plans/run-lines-name-scripts/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), this README (summary), `.agent-notes/run-lines-name-scripts.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

Read-only: `docs/architecture/core-engine.md:344-352` (it already names the script, so it stays as it is),
`scripts/docs-i18n-status.mjs:31-42` (`guide/translation-rules.md` is excluded from translation, so editing
`docs/translation-rules.md` makes no locale page stale; #134's "marks 23 copies stale" is out of date),
`test/architecture/canonical-nan.fitness.test.ts:40` (it lists `CoreJdkVectors.java` by path; a comment edit keeps it
true).

## Quality gates

After T2: `npx prettier --check <changed files>`, the cold `cmp` proof (T2 step 3), and
`npx vitest run test/architecture`. T3 runs queue gates 1-7 and journals each one:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count against the base
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: no ref changes at all
```

Baseline at planning (`63c7c15e`): `format:check`, `typecheck` and `complexity` were green. `npm test` passed 1,264
files and 52,026 tests (83 skipped, 0 failed). Both scripts, run from the unedited tree into a fresh directory, wrote
all six refs `cmp`-identical (3.8 s for `core-jdk-vectors.sh`). Detail: [decisions.md § Baseline](decisions.md#baseline).

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`), and poll each one in the
foreground for at most 9 minutes at a time. Check `uptime` before the full suite and before the JVM runs. Above 12,
wait, and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 4: an edited recorder no longer
reproduces its ref.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Baseline proof on the unedited recorders | T1 | — | [x] |
| [2](batch-2/overview.md) | Edit the headers and prose, cold proof | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, roadmap, notes, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: six comment and prose edits
and two runs of 5 s each. It owns every commit, every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 45 min. T1 5 min, T2 10 min, T3 30 min (most of it the coverage run).

## Landing

Subject: `docs(vectors): name the recording scripts in two recorder headers` (≤ 72 characters, lowercase). The body
gives the why: #96 D3 made the scripts the documented entry points; the old `Run:` lines gave a bare command that skips
the scripts' JDK and Guava version checks; the scripts' own headers, and `elk-upgrade.md`, were reworded so they no
longer cite a header that has changed ([D2](decisions.md#d2)); the cold proof gave six refs `cmp`-identical and no ref
change; the one-time cold vector cache ([D3](decisions.md#d3)). Footer: `Refs: #134`, with no attribution lines (queue
rule). Tag `run-lines-name-scripts/pre-squash`, run `git reset --soft <base>`, then make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-27)

- **Tasks:** 3 of 3 (T1-T3). One executor, no subagent.
- **Sites:** six edited, all comments or prose. The two `// Run:` lines (`CoreJdkVectors.java:21`,
  `GuavaVectors.java:11`) name their scripts; `docs/translation-rules.md:72-73` names `guava-vectors.sh` beside
  `GuavaVectors.java`; the two script headers and `docs/architecture/elk-upgrade.md:358-360` state the command instead
  of citing "the program's header" (D2). No code line changed; `src/` and `test/` are untouched.
- **Proof:** T1 (unedited tree) six of six refs `cmp`-identical; T2 (edited tree, two runs into fresh directories)
  twelve of twelve. No ref changed. D4 and stop 4 were not used.
- **Decisions:** D1-D5 followed; D1's guard did not fire (#183 still `needs-ruling`, #134 not `queue:subsumed`).
  Push-forward choices, journaled: the wording; one-line `Run:` comments (the Guava one is 104 columns) so no program
  line moves; the two doc paragraphs re-wrapped at their own widths.
- **Gates 1-7:** green. 1,255 test files and 52,016 tests passed, 9 files and 92 tests skipped, 0 failed; coverage
  98.92 / 97.04 / 98.67 / 98.88 (lines / branches / functions / statements); 200 typedoc warnings; CodeQL clean with
  no new accepted entry; gate 7's diff is empty. All equal to the figures recorded on the base.
- **Vector cache (D3):** the inputs digest moved from `a70b83d3…` to `3705b8c4…`, so the next `vc_run` recorder run is
  cold once. Nothing was deleted.
- **Filed:** #200 (`follow-up`, `cause:stale-doc`): `docs-site/guide/java-foundations.md:32` (23 translations) and the
  `guava.json` cell at `docs/translation-rules-collections.md:265`.
- **Open:** nothing blocks. #134 stays open for the maintainer to close; no `needs-ruling` was filed.
