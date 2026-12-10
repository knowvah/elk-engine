<!-- SPDX-License-Identifier: EPL-2.0 -->

# staging-text-cleanup: mission brief (issue #130)

## Objective

Missions 7f, 7f2 and 7h ended the staged state of `alg.layered` (every `IntermediateProcessorStrategy` arm ported,
`staged-classes.json` empty, no `// @staged` marker), but comments and docs still describe it: "staged until 7f",
"throws until mission 7f", "the enum arm stays staged until T8", "U until 7h's nested rows". #130 lists five checked
sites, ten-plus candidates and (in its comment) two p3order test headers. This mission rewrites every such
present-tense claim in the bundle to what the code does now, comment-only and prose-only.

Exit:

- Every row of [sites.md](sites.md) groups A-C (and any `C19+` the rerun grep adds) is journaled as `rewritten`,
  `kept (reason)` or `follow-up #N`; group D is journaled as `kept`.
- The diff touches only comment lines and `docs/architecture/*.md` prose, proven by [D4](decisions.md#d4).
- `LayeredOrderVectors.java`'s comment edit is backed by a cold rerun whose output is byte-identical to
  `test/golden/refs/java/layered-order.json` ([D2](decisions.md#d2)).
- One `follow-up` issue (`cause:tooling`) lists the staging scaffolding code that stays ([D3](decisions.md#d3)).
- Queue gates 1-7 green and journaled. One squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (staging-text-cleanup)`.

**Not in this mission:** removing scaffolding code (injection maps, skip-until-recorded paths, the comparator
fallback); changing any test title, string literal or assertion; `docs/conformance.md` bullets and `plans/`
([D5](decisions.md#d5)); other bundles (the planning grep found no stale staging text there).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [sites.md](sites.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/staging-text-cleanup-planning.md`. Then
   `gh issue view 130 --comments`. If #130 carries `queue:subsumed` or an umbrella lists it in `Subsumes:`, halt
   before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/staging-text-cleanup .agent-notes/staging-text-cleanup-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add staging-text-cleanup mission brief"`. Record the squash
   base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`7e79e7b2` at
   planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004 (it did at planning, built 2026-11-25), and run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`
   (empty at planning). Journal both. If the stamp is stale, rebuild with `tools/oracle/build.sh` before T3 and journal it.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.
6. Rerun the planning grep and journal the hit count (44 files at planning):

   ```bash
   grep -rnE "staged until|until 7[a-h]|until mission 7|U until|U for the rows|staged 7f2|still throw|stays? throwing|keeps throwing|throws? until|arms? (stay|are) staged|staged arm|staged enum|until T[0-9]+|absent until|false until" \
     src test tools docs --include=*.ts --include=*.java --include=*.md --include=*.sh --include=*.mjs
   ```

## Blast radius

- **Data model.** None. No ref, vector or golden changes; D2 proves the one recorder edit leaves its output equal.
- **API contracts.** None. TSDoc text of internal classes changes (`src/index.ts` exports none of them); no code.
- **Service dependencies.** One cold JVM run of `layered-order-vectors.sh` (about 10-25 s) against the existing oracle.

| File | Action | Task |
| ---- | ---- | ---- |
| `src/alg/layered/{ElkLayeredTestExecutionState,DebugUtil}.ts`, `src/alg/layered/p5edges/orthogonal/OrthogonalRoutingGenerator.ts`, `src/alg/layered/intermediate/IntermediateProcessorStrategy.ts`, `src/alg/layered/compound/CompoundGraphPreprocessorSections.ts` (comments only) | Modify | T1 |
| `docs/architecture/{alg-layered,alg-layered-placement}.md`; `alg-layered-{labels,loops,pipeline}.md` only if C18's check finds a stale line | Modify | T1 |
| the test files of sites.md B1-B10, B13, B14, C3-C10 (comments only) | Modify | T2 |
| `test/helpers/{layered-pipeline-replay-ops,layered-loops-replay-rows,layered-compound-replay-rows,layered-labels-replay-rows,layered-replay-factories,layered-loops-replay-ops,layered-compound-replay-dump}.ts`, `test/helpers/layered-labels-replay-full.test.ts` (comments only) | Modify | T2 |
| `tools/vectors/LayeredOrderVectors.java` (lines 26-27, comment only) | Modify | T3 |
| a `C19+` site's file, if the rerun grep finds one (same rules, journaled) | Modify | T1/T2 |
| `plans/staging-text-cleanup/decision-journal.md` | Modify (append) | T1-T4 |
| `plans/roadmap.md` (append), `plans/staging-text-cleanup/README.md` (summary), `.agent-notes/staging-text-cleanup.md` | Modify / Create | T4 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T4 |

## Quality gates

After each task: `npm run typecheck`, `npx prettier --check <changed files>`, and for T2 `npx vitest run <changed test
files>` (they must pass unchanged in count). T4 runs D4's two checks and queue gates 1-7, and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count (200 at the last base)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: no ref changes; T3's cmp covers the recorder
```

Baseline at planning (`7e79e7b2`, sweep dirs off, 2026-11-27): `npx vitest run` 1,255 files passed, 9 skipped; 52,016
tests passed, 92 skipped, 0 failed; `npm run typecheck` and `npm run format:check` exit 0. The previous mission's
gates on that tree: coverage 98.92 / 97.04 / 98.67 / 98.88, 200 typedoc warnings, CodeQL clean. A comment-only diff
must leave the test and coverage numbers exactly equal; any difference is a finding to diagnose.

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`) and poll each for at most 9
minutes at a time. Check `uptime` before the full-suite run and the recorder; above 12, wait, and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 3 (a site's code is not what sites.md
says), which is partial: leave that site, journal it, and list it in the follow-up issue.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Rewrites: src and docs, tests and helpers, the recorder comment | T1, T2, T3 | — | [x] |
| [2](batch-2/overview.md) | Close-out: proofs, gates, follow-up issue, roadmap, notes, squash | T4 | 1 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: the edits are short comment
rewrites in about 35 files, each needing a read of the code it describes, and one person keeps the wording consistent
across them. T1-T3 have disjoint write sets and no data dependency; run them in order. The orchestrator owns every
commit (one temporary commit per task), every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 2 h. T1 25 min; T2 50 min; T3 10 min; T4 35 min, most of it the coverage run.

## Landing

Subject `docs(layered): drop stale staging text from comments and docs` (≤ 72, lowercase). The body gives the why:
7f, 7f2 and 7h ended the staging (59 arms ported, 0 pending; `staged-classes.json` `[]`), yet comments still said
"staged until", "throws until", "U until"; #130's sites plus the same-class sites found by the sweep; comment-only,
proven by D4's two checks; the recorder comment backed by a cold rerun equal to the committed ref; scaffolding code left
for the follow-up issue (its number); no code, title, assertion or ref change. Footer `Refs: #130`, no attribution lines
(queue rule). Tag `staging-text-cleanup/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [sites.md](sites.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-27)

- **Tasks:** 4 of 4 (T1-T4). Base `7e79e7b2186c77bb73f1d1388f1de4444384b566`; per-task history under the tag
  `staging-text-cleanup/pre-squash`.
- **Sites:** 47 rows rewritten (A1-A5, B1-B14, C1-C17 and the new rows C19-C29), about 70 comments and sentences in 44
  files; kept: C18, group D, the conformance records and the attribution comments; follow-up: #197 (scaffolding code),
  #198 (titles and skip messages). C29 is item 1 of #150.
- **Decisions:** D1-D5 followed as written. Journaled departures from the brief's wording, for review: A1 (the "only
  writer" is of `graphs`; the run methods advance `step`), C1 (the throw is the `default` arm of `create`'s switch,
  not `valueOf`), B12 (the placement recorder still refuses `HYPEREDGE_DUMMY_MERGER`; the new text says so), and the
  wider sweep that added C19-C29 under the queue rule "fix the class".
- **Proofs:** D2's cold rerun of `layered-order-vectors.sh` is byte-identical to the committed ref (3,761,948 bytes).
  D4 check 1: 171 changed lines, 0 non-comment; check 2: 39 of 39 `.ts` files equal after the esbuild transform.
- **Gates 1-7:** green. 1,255 test files and 52,016 tests passed, 92 skipped, 0 failed; coverage 98.92 / 97.04 /
  98.67 / 98.88; 200 typedoc warnings; CodeQL clean with no new accepted entry; no ref changed. All equal to the base.
- **Open:** nothing blocks. #130 stays open for the maintainer to close; no `needs-ruling` was filed.
