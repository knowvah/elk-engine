<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: classify, convert, test (four parallel groups)

Four subagents (`sonnet`, effort `high`) run in one message, one per bundle group. Each owns disjoint `src/`
directories, its own table files and the colocated tests of the files it converts. None of them commits, runs the
oracle, calls `gh`, or edits a file outside its write-set. The orchestrator gives each its task file plus
[common.md](common.md) as the prompt (subagents start blank), and starts T6 on each group as it returns.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-core-and-text.md) | Group A: `core`, `core.debug.grandom`, `graph`, `graph.json`, `graph.text`, `graph.json.text` | subagent `t2-core` | `src/core/**`, `src/graph/**`, six tables | T1 | [x] |
| [T3](T3-algorithms.md) | Group B: `alg.common` and the ten other non-layered algorithm bundles | subagent `t3-algs` | `src/alg/{common,mrtree,radial,force,disco,rectpacking,spore,topdownpacking,vertiflex,graphviz}/**`, eleven tables | T1 | [x] |
| [T4](T4-layered-intermediate.md) | Group C: `alg.layered` `intermediate/` (not `greedyswitch/`) | subagent `t4-layered-int` | `src/alg/layered/intermediate/**` except `greedyswitch/`, one table | T1 | [x] |
| [T5](T5-layered-other.md) | Group D: the rest of `alg.layered` (not `intermediate/`, not `p3order/`) | subagent `t5-layered-rest` | `src/alg/layered/**` except `intermediate/`, `p3order/`; one table | T1 | [x] |

Planning sizes (hand-written rows): A 453 (+ 383 generated, mostly one row per parser file), B 534, C 373, D 475.

## What the orchestrator adds to each prompt

1. The absolute path of the group's TSV and of `java-to-ts.tsv` (write `$TMPDIR` out in full).
2. The journal's T1 list of Java files with no TS match, for the group.
3. "Return only the structured result: table paths, row counts per verdict, the list of converted rows (TS
   `file:line`, Java `file:line`), each wrap case with its red line, and any `blocked`/`deferred` row with its reason.
   No preamble, no trailing summary."

## Exit

Each agent has handed back; its tables exist and pass `npx prettier --check`; every TSV row of its group is in a table
row; its typecheck and scoped suites were green at hand-back. T6 verifies before anything is committed.
