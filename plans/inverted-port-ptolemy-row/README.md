<!-- SPDX-License-Identifier: EPL-2.0 -->

# inverted-port-ptolemy-row: mission brief (issue #140)

## Objective

Give the port of `InvertedPortProcessorTest.testValidNodeOrder` a ptolemy row where its assertions run. The maintainer
ruled on #140: "add a ptolemy row". Today the 13 `models/ptolemy-*/…/INVERTED_PORT_PROCESSOR/default` rows of
`test/golden/refs/java/layered-order.json` reach no assertion. None of the nine vendored ptolemy inputs has an edge
that leaves a WEST port or enters an EAST port of a side-fixed node, so `InvertedPortProcessor` (`InvertedPortProcessor.java:122, :135`)
adds no dummy. This mission vendors one corpus ptolemy model that has such edges ([D1](decisions.md#d1)), records its rows
with the oracle, and makes the port's test prove that a ptolemy row asserts ([D5](decisions.md#d5)). New expected
values come only from the oracle (AD-13). No `src/` production change is planned.

Exit (#140): `models/ptolemy-cookies/root/INVERTED_PORT_PROCESSOR/default` exists in `layered-order.json`, recorded
by the oracle. The ported test runs at least one assertion on it and passes. The TS replay matches every new row at
the AD-4 bar. The ref differs from the base only by the rows this mission adds and its `rowCounts` header
([D4](decisions.md#d4)). Queue gates 1-7 are green, and the mission lands as one squashed commit on the base.
`plans/roadmap.md` gains `## Revision <date> (inverted-port-ptolemy-row)`, and `.agent-notes/inverted-port-ptolemy-row.md`
is written, or the journal says nothing novel was found.

**Not in this mission:** an `.elkg`→JSON converter. The corpus already ships a `.json` beside every `.elkg`, and the
vendored ptolemy inputs are byte copies of it ([D2](decisions.md#d2)). Also out: any other model, any edit to an
earlier mission's `plans/*` file, oracle patches, and any write to `~/git/knowvah/elk`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md),
   and `gh issue view 140 --comments`.
3. `git branch --show-current` must print `chore/issue-queue`. If the brief is not committed, commit it with
   `git add plans/inverted-port-ptolemy-row` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add inverted-port-ptolemy-row mission brief"`. Journal the
   squash base: the driver's base if the prompt names one, else that commit's parent (`da7bce7c` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004. That was true at
   planning (built 2026-11-25T00:05:58Z). If it does not, rebuild with `packages/elk-engine/tools/oracle/build.sh`
   and journal it. Journal the output of `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`.
5. The planning baseline is journal row `planning`. Rerun it only if the base sha differs from `da7bce7c`.
6. Before touching the ref, copy `packages/elk-engine/test/golden/refs/java/layered-order.json` to
   `$TMPDIR/inverted-port-ptolemy-row/layered-order.before.json`. Then write the id-keyed diff script of [D4](decisions.md#d4)
   (scratch, not committed).
7. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first task that is not done.

## Batches

| Batch | Tasks | Status |
| ----- | ----- | ------ |
| [batch-1](batch-1/overview.md) | T1 red test, T2 vendor + record + replay | [x] |
| [batch-2](batch-2/overview.md) | T3 docs, T4 close-out + squash | [x] |

All tasks run inline and in sequence. Nothing here passes the parallelism test: every task needs the one before it.

## Blast radius

No data model, API contract or service dependency changes. The published package does not change: no `src/`
production file and no export. Engine paths are relative to `packages/elk-engine/`.

| File | Action | Task |
| ---- | ------ | ---- |
| `src/alg/layered/intermediate/InvertedPortProcessorTest.test.ts` | Modify (new assertions) | T1 |
| `test/golden/inputs/order/realworld/ptolemy/flattened/ptango_cookies_Cookies.json` | Create (byte copy) | T2 |
| `test/golden/inputs/manifest.json` | Modify (one line) | T2 |
| `tools/vectors/LayeredOrderVectors.java` | Modify (sha line, model entry, header comment) | T2 |
| `tools/vectors/layered-order-vectors.sh` | Modify (comment count 45 → 46, R1) | T2 |
| `test/golden/refs/java/layered-order.json` | Regenerate (rows added only) | T2 |
| `test/golden/algorithm-refs.test.ts` | Modify (`LAYERED_ORDER_INPUTS` + title count, R1) | T2 |
| `src/alg/layered/intermediate/InvertedPortProcessor.test.ts` | Modify (`ROW_NAMES` + one id, R1) | T2 |
| Other tests that pin `layered-order.json` row lists or counts, found by the suite | Modify (R1 only) | T2 |
| `docs/conformance.md`, `docs/architecture/alg-layered.md` | Modify (counts, the new model) | T3 |
| `plans/roadmap.md`, `.agent-notes/inverted-port-ptolemy-row.md`, this brief, the journal | Append/Create | T4 |

Doc versus code conflicts found at planning:

- #140's body and `plans/layered-evidence-gaps/decisions.md` D1 both say a converter is needed first ("No tool under
  `tools/` converts a corpus `.elkg` into the vendored JSON form"). The code says otherwise: every corpus ptolemy
  `.elkg` has a sibling `.json`, and the vendored inputs are byte copies of it (sha-256 of `de_router_Router.json`
  and `sdf_htvq_HTVQ4.json` match the corpus). Do not edit the earlier plan. Journal the point and say it in the #140
  comment.
- `docs/conformance.md:1268` and `docs/architecture/alg-layered.md:447` name oracle `8aaa3c14` for `layered-order.json`.
  The ref's own header says `8bca22f4`. T3 updates both lines, because it edits them anyway.

## Quality gates

After each task, run its own tests (`npx vitest run <files>`), `npm run typecheck`, and `npx prettier --check <changed files>`.
After T2, also run the D4 diff. T4 runs queue gates 1-7 from the repository root and journals each one:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite
npm run docs:build                                                # journal the typedoc warning count (200 at the last mission)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --stat <base> -- packages/elk-engine/test/golden/refs/   # gate 7: only layered-order.json
```

Gate 7: T4 reruns `tools/vectors/layered-order-vectors.sh` on the final tree, warm cache allowed, and checks
`git diff --exit-code packages/elk-engine/test/golden/refs/` against T2's committed ref.

JVM runs: check `uptime` and wait while it is above 12. Run under `nice -n 10`, detached, with `echo "exit $?"` as the
log's last line, and poll in foreground waits of at most 9 minutes. The recorder's runtime was not measured at
planning: journal it.

## Landing

Subject: `test(layered): add a ptolemy row where the inverted port test asserts` (69 characters,
lowercase). The body gives the why:

- the 13 ptolemy rows of `InvertedPortProcessorTest` were vacuous: no vendored ptolemy model had an inverted edge;
- `ptango_cookies_Cookies` is a byte copy of the corpus `.json`, vendored outside `realworld/`;
- the counts: new rows, edges asserted on the new row, and the R1 edits.

Footer `Refs: #140`, and no attribution lines (queue rule). Tag `inverted-port-ptolemy-row/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-09)

- **Tasks:** 4 of 4 done (T1 red test, T2 vendor + record + replay, T3 docs, T4 close-out). No fallback model was
  needed (stop 4 clear), and no stop fired.
- **Result:** `models/ptolemy-cookies/root/INVERTED_PORT_PROCESSOR/default` recorded by the oracle; the ported
  `testValidNodeOrder` asserts on 10 of its edges and passes. `layered-order.json` gained 12 rows only (808 → 820,
  `models` 657 → 669). No `src/` production change.
- **Decisions journaled beyond the brief:** five more `ROW_NAMES` pins (R1); `docs/architecture/overview.md`, the 23
  locale pages' numeral (hash left stale, #210) and one shifted `LayeredOrderVectors.java` citation, all outside the
  write-set and journaled.
- **Gates:** 1-7 green (52,135 tests passed, coverage 98.92 / 97.05 / 98.67 / 98.88, 200 typedoc warnings, CodeQL ok,
  gate 7 diff empty).
- **Follow-ups:** #210.
