<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: the calls, one track per directory group

Up to four parallel subagents. The tracks write disjoint files: each owns its rows of [sites.md](../sites.md), the
sibling files those rows need (D9), its new `*.stack-depth.test.ts` files and its own optional
`test/helpers/stack-depth-t<N>.ts`. No track edits a landed test file. The orchestrator writes sites.md from the
tracks' reports.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-layered-cycles-layerers.md) | Rows 1-7: layered cycle breakers and layerers | `claude` (sonnet, high) | the seven port files, a new `<Name>.stack-depth.test.ts` each, `test/helpers/stack-depth-t2.ts` (optional) | T1 | [x] |
| [T3](T3-layered-intermediate.md) | Rows 8-14: layered intermediate processors, Tarjan, components, interactive visitor | `claude` (sonnet, high) | the six port files, their new tests, `test/helpers/stack-depth-t3.ts` (optional) | T1 | [x] |
| [T4](T4-layered-order-place-route.md) | Rows 15-18a: barycenter, BK, linear segments, network-simplex placer paths, hyperedge segments | `claude` (sonnet, high) | the five port files, D9 siblings, their new tests, `test/helpers/stack-depth-t4.ts` (optional) | T1 | [x] |
| [T5](T5-common-spore.md) | Rows 19-22: network simplex, spore compaction and growth | `claude` (sonnet, high) | the three port files, their new tests, `test/helpers/stack-depth-t5.ts` (optional) | T1 | [x] |

All paths are under `packages/elk-engine/`.

## The loop (every track, per row)

1. Read the row's T1 entry (Java lines, frame-push lines, probe result). A `stop-3` row is skipped.
2. Write the D4 case in a new `<Name>.stack-depth.test.ts`, at the method level the landed twin test uses. Run it
   before the edit: it must fail (stop 2 if it passes). Quote the failure and the time.
3. Add the D3 call (the import, the call after each frame push, and a one-line comment stating the count). Run the new
   test: it must pass.
4. Run the landed tests of the file's directory (`npx vitest run packages/elk-engine/src/alg/<bundle>/<dir>`): all must
   pass unchanged (stop 1). Run `npm run typecheck`, `npx prettier --check <changed files>` and `npm run complexity`
   (read the report; D9 if a file passes 500 lines).
5. Report the row: count expression, test title, case time, outcome.

After the last row, run `npx vitest run packages/elk-engine/src/alg/<bundle>` once, replays included, and quote the
summary line.

## Common rules (include in every subagent prompt)

- The prompt is the task file, plus:
  - [decisions.md](../decisions.md) D1 to D4 and D9, and [stop-conditions.md](../stop-conditions.md);
  - the track's rows of [sites.md](../sites.md) and their T1 journal rows;
  - the precedent call and test: `src/alg/force/ComponentsProcessor.ts` (`openDfs`) and its
    `ComponentsProcessor.explicit-stack.test.ts` case `a path of MAX_STACK_DEPTH + 2 nodes throws …`;
  - `~/.claude/rules/model-routing.md`'s output-shape note: "Return only the structured result — no preamble, no
    trailing summary."
- Write only the track's write-set. Never edit a landed test, ref, vector or golden, nor `src/java/lang/StackDepth.ts`.
- Change nothing in a loop beyond the import, the call and its comment (D3). A depth field on a frame type is the only
  allowed structural change, and only when `stack.length` does not count activations.
- Comments cite Java as `File.java:line` and this repository by symbol name, never `<file>.ts:<n>`.
- Do not commit, push, use `git stash` or call `gh`. The orchestrator commits each track with
  `git -c commit.gpgsign=false commit -F <file>`.
- Report: one row per site (`# | count | test title | case time | outcome`), the directory and bundle test summary
  lines, and any stop with its diagnosis artifact. Nothing else.
