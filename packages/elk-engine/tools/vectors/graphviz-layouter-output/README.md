<!-- SPDX-License-Identifier: EPL-2.0 -->

# Real Graphviz output fixtures (graphviz-layouter mission, D6)

Each `<scenario>.<profile>.dot` file is what the local Graphviz wrote for the DOT text that ELK's real
`GraphvizLayoutProvider` sent on call 1 of row `layout/<scenario>/<profile>` of
`test/golden/refs/java/graphviz-layouter.json`; `<scenario>.<profile>.call<n>.dot` is call `n` of that row (a row calls
Graphviz once per compound node the engine lays out separately). A `.stderr` file in place of a `.dot` is what Graphviz
wrote on stderr when it exited non-zero: it rejected that request, and the recorder replays the file in `stderr` mode.
The fixtures are **inputs**: `GraphvizLayouterVectors` replays them through the fake `dot`
(`tools/vectors/graphviz-fake-dot.mjs`) and records what ELK does with them. The Graphviz version enters no comparison;
do not regenerate them for a new Graphviz.

Graphviz: `dot - graphviz version 16.1.2 (20261121.0218)` (`dot -V`), Homebrew, macOS arm64, 2026-12-16.

## Input

The input of each fixture is the `request` of its row's call: the JVM's `writeDotGraph` text (the model saved without
validation, then one `\n`) as the fake read it from stdin.

## Command

`tools/vectors/graphviz-layouter-fixtures.sh`, run once. It runs the recorder in capture mode; for every call of every
`layout` row the fake runs the real Graphviz with the arguments `GraphvizTool.initialize` passes (`-q -y -K<command>`, no
`-T`, so the default `dot` output format), the request on stdin:

```sh
dot -q -y -K<command> < request > <scenario>.<profile>.dot   # exit 0
dot -q -y -K<command> < request 2> <scenario>.<profile>.stderr   # exit non-zero
```

## Rejected requests

| Fixture                                      | Graphviz stderr                                   | Cause                                                         |
| -------------------------------------------- | ------------------------------------------------- | ------------------------------------------------------------- |
| `flat-basic.layouter-neato-opts.stderr`      | `Error: <stdin>: syntax error in line 2 near ','` | `randomSeed: 0` becomes `start = random-1`, an invalid DOT ID |
| `hierarchy.layouter-neato-opts.call4.stderr` | `Error: <stdin>: syntax error in line 2 near ','` | the same, on the root call (the children's calls use seed 1)  |

## Hand-written

`hand-written/` holds the error rows' answers, written by hand, not by Graphviz: `long.stderr` (792 characters, more
than the 512 `GraphvizTool.cleanup` reads), `garbage.dot` (no DOT graph, a syntax error) and `no-graph.dot` (a
comment only: it parses, with no graph).
