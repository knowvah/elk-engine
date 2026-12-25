<!-- SPDX-License-Identifier: EPL-2.0 -->

# bundle-null-unboxing: mission brief (issue #220)

## Objective

Java throws a `NullPointerException` where it unboxes a null `Integer`, `Double` or `Boolean`. Issue #205 ported that for the
property reads of `alg.layered`. This mission does the rest of the class:

1. The eleven property reads E1-E7 of #220 in `alg.common`, `alg.vertiflex` and `core`, where the port takes the null as 0 and
   lays out (or fails elsewhere on) a graph that ELK rejects.
2. The search #220 § 2 asks for in all in-scope bundles, `alg.layered` included: boxes that come out of a collection, an
   array, a `Pair` or a method. Every hit gets a class and a reason; a site that diverges is fixed here.

Exit:

- Every row of [sites.md § 1](sites.md#property-reads) throws a `TypeError` with the JVM's message at the Java position. Each
  has a test whose expected value comes from a JVM run, and which fails without the wrap.
- The port and the oracle agree on the 14 graphs of `plans/layered-null-unboxing/probes/graphs-bundles/`.
- `unboxing-collections.md` (new, in this directory) classes every hit of the searches in [D3](decisions.md#d3). No row is
  left "not searched".
- Every `diverges` row of that file is fixed and tested, or is a `needs-ruling` issue (stop 1).
- The docs no longer call these sites open ([T6](batch-3/T6-docs.md)).
- Queue gates 1-7 are green and journaled; one squashed commit on the base, `Refs: #220`; `plans/roadmap.md` has
  `## Revision <date> (bundle-null-unboxing)`; #220 has a hand-back comment.

**Not in this mission:** the inline shims that throw `'Cannot unbox …'` (ruling 2 of #205); `PROPERTY_RETURN_VALUE('ElkNode')`
texts that tests pin; null receivers in general; the pin move (#248); a fix in ELK.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [sites.md](sites.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md), `.agent-notes/layered-null-unboxing.md`, and the null-unboxing bullet of
   `docs/translation-rules.md` § 6.7. Run `gh issue view 220 --comments` and journal any comment newer than this brief.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/bundle-null-unboxing .agent-notes/bundle-null-unboxing-planning.md` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add bundle-null-unboxing mission brief"`. Journal the squash base: the
   driver's base if the prompt names one, otherwise that commit's parent (`f63121f9` at planning).
4. Check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and patches 0001-0004.
   **Read Java from that worktree.** `~/git/knowvah/elk` is past the pin; its `7da82fb1` and later change
   `TopdownSizeApproximator.java`, `GraphStats.java` and others. Port the pin (AD-2).
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model, service dependencies:** none. **API signatures and exports:** none.
- **Behaviour:** `layout()` throws where ELK throws: for `^port.borderOffset: null` on a port under `layered`, for
  `vertiflex.verticalConstraint: null`, and for a `LOOKAHEAD_LAYOUT` node with only one of the two child area options. ELK
  JSON cannot carry a null option value. #205 set this precedent, and #220 asks for it. No successful layout of a graph that
  ELK accepts changes.

Paths are under `packages/elk-engine/` unless they start with `docs/`, `plans/` or `.agent-notes/`.

| File | Action | Task |
| ---- | ------ | ---- |
| `src/alg/common/nodespacing/internal/algorithm/{NodeLabelAndSizeUtilities,PortPlacementCalculator,PortLabelPlacementCalculatorSimpleInside}.ts` | Modify | T1 |
| `src/alg/common/CommonUnboxSources.ts` | Create ([D1](decisions.md#d1)) | T1 |
| `src/alg/layered/LayeredNullUnboxing.test.ts`; `NodeLabelAndSizeUtilities.test.ts`, `PortPlacementCalculator.test.ts`, `PortLabelPlacementCalculatorInside.test.ts` beside the sources | Modify (added cases) | T1 |
| `src/alg/vertiflex/VertiFlexLayoutProvider.ts`, `src/alg/vertiflex/p1yplacement/NodeYPlacer.ts` | Modify | T2 |
| `src/alg/vertiflex/VertiFlexNullUnboxing.test.ts` | Create | T2 |
| `src/core/options/TopdownSizeApproximator.ts` and its test | Modify | T2 |
| `test/helpers/null-unboxing.ts` | Modify (names the messages need) | T1, T2 |
| `plans/bundle-null-unboxing/unboxing-collections.md` | Create | T3, T4 |
| the files of the `diverges` rows T3 and T4 find, with tests | Modify | T5 |
| `docs/conformance.md`, `docs/translation-rules.md`, `docs/architecture/alg-trees.md` | Modify | T6 |
| `plans/bundle-null-unboxing/**`, `plans/roadmap.md` (append), `.agent-notes/bundle-null-unboxing.md` | Modify / Create | T1-T7 |

**Issue against code** (the code wins):

- § 2 names `GraphStats.java:311` as not probed. The review of #205 fixed it (`GraphStats.ts`, `ITERATOR_NEXT`).
- § 2's type search misses three sources: boxed arrays (`BKAlignedLayout.java:40-58`), methods that return a box, and lambdas
  that return one. [D3](decisions.md#d3) adds them.
- The search gives 1 line in `alg.graphviz.layouter`, a bundle #220 does not list (ported since, in #178).

## Operational readiness

Observability: N/A, a library with no runtime telemetry. Rollback: **reversible** by reverting the commit. Scale: one call per
read. Consumers see a new `TypeError` for graphs ELK rejects; `docs/conformance.md` states it.

## Quality gates

Per task, from the repository root: `npm run typecheck`, `npm run complexity`, `npx prettier --check <changed files>`, and
`npx vitest run` over the directories the task names plus `packages/elk-engine/test/architecture`.

T7, from the repository root, each journaled with its numbers:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # fix a finding; accept only a Java-faithful quirk
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/   # gate 7: empty
(cd packages/elk-engine && nice -n 10 npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-220.json")
```

The last command is the corpus sweep against the cached oracle. It passes when its findings and verdict counts equal
`docs/parity-report.md`; its exit code is 1 while the report lists a finding. Planning did not run it, `docs:build` or `codeql`.

**Baseline at planning** (`f63121f9`): the "planning" rows of the [journal](decision-journal.md).

**Long runs.** Start them detached (`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll in
the foreground, at most 9 minutes at a time. Never end a turn while one runs. Above a 1-minute load of 12, wait.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The property reads E1-E7 | T1, T2 | — | [x] |
| [2](batch-2/overview.md) | Boxes out of collections: audit, then fixes | T3, T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | Docs, gates, squash | T6, T7 | 2 | [x] |

## Execution model

Recommended executor: `fable`, inline, no subagent: T3 and T4 write one file and share their criterion, and T1 and T2 share a
helper. One temporary commit per task.

## Landing

Subject: `fix(core): throw where the java unboxes a null outside layered` (wording is push-forward, ≤ 72 characters). Body: what
a caller sees, and that the rest of the class was searched, with what that found. Footer: `Refs: #220`, no attribution lines
(queue rule). Tag `bundle-null-unboxing/pre-squash`, run `git reset --soft <base>`, then make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [sites.md](sites.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [probes/README.md](probes/README.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-19)

- **E1-E7:** the eleven property reads throw the `TypeError` with the JVM's message. Port and JVM agree on the 14 graphs.
- **Audit:** `unboxing-collections.md` classes every box of the 18 bundles that is not a property read, from the 477 such unboxing
  calls in the byte code. Seven places diverged (C1-C7), none reached by a layout; all are fixed, with tests from JVM runs.
- **Departures:** search 6 (byte code) added to D3; D5 was wrong for `blockSize`; `MAP_GET_RETURN_VALUE` went to `Unbox.ts`; the coverage
  entry of `NaiveMinST.ts` was raised.
- **Filed:** nothing; no row needs a ruling. Gates 1-7 and the corpus sweep are green (journal).

## Corrections by the review (2026-12-19)

- **`PROPERTY_RETURN_VALUE('ElkNode')`** (Objective): no test of a site pins the short name; only the unit test of `Unbox.ts` uses it, as a
  sample. The sites stay out of this mission, are listed in `docs/conformance.md` and filed as #258.
- **Blast radius:** the exported `layout(json)` reaches none of the three states, because ELK JSON can write neither a null nor the approximator. Graph
  text reaches the first two, the object model the third. A null vertical constraint on a child threw an
  `UnsupportedConfigurationException` before. The fixes C1-C7 change direct calls of internal classes only.
