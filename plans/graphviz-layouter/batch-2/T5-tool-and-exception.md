<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: `GraphvizException` and `GraphvizTool`

**Owner:** subagent (`claude`, opus). **Budget:** 45 min. **Commit:** `feat(graphviz): port graphviztool over the
injected runner`.

## Context

D2, D3. `GraphvizTool.java` manages a `dot` process. In the port, the runner replaces the process, and what stays is
the constructor's command check, the call, and `GraphvizStream`'s character filter. `GraphvizException.java` is a
`RuntimeException` with two constructors.

## Write-set

`packages/elk-engine/src/alg/graphviz/layouter/GraphvizException.ts`, `GraphvizException.test.ts`, `GraphvizTool.ts`,
`GraphvizTool.test.ts`.

## Read-set

`GraphvizTool.java` (whole; `:332-345` `output`, `:346-418` `cleanup`, `:466-525` `GraphvizStream`) and
`GraphvizException.java` at the pin; `src/java/lang/{RuntimeException,IllegalArgumentException}.ts`;
`test/architecture/exception-hierarchy.fitness.test.ts`; `src/alg/graphviz/dot/transform/Command.ts`;
`graphviz-layouter.json` (the `stderr` row and `hierarchy.dot`'s request and fixture).

## Steps

1. Tests first:
   - the `GraphvizStream` filter on strings: `\`+`\n`, `\`+`\r`, `\`+`\r\n`, `\` + other char (kept, and not
     brace-counted), braces, two graphs, and the `hierarchy.dot.dot` fixture;
   - `new GraphvizTool(Command.INVALID, r)` throws `IllegalArgumentException` with `"Invalid Graphviz command."`;
   - the runner receives `(text, 'dot')` for `Command.DOT`;
   - a throwing runner gives `GraphvizException` with `"Graphviz error: "` + 512 characters, and the cause kept;
   - an empty-message throw falls through;
   - `GraphvizException` has the `RuntimeException` parent chain and both constructors.
2. Port. `GraphvizStream` stays a class with `read()`/`available()` over a string reader, ported statement for
   statement. Journal each omission of D3 with its Java line.

## Acceptance criteria

- Given `hierarchy.dot.dot`, when filtered, then the continuation in edge5's `pos` is joined (no `\` + newline left).
- Given a runner throwing `new Error('x'.repeat(600))`, when the tool runs, then a `GraphvizException` with message
  `'Graphviz error: ' + 'x'.repeat(512)` is thrown.
- Given `Command.INVALID`, when constructed, then `IllegalArgumentException("Invalid Graphviz command.")` is thrown.

## Interface contracts

Input: `GraphvizRunner` (T1). Output, for T7: `new GraphvizTool(command: Command, runner: GraphvizRunner)` and one
method (name the executor's, journaled) taking the DOT text and returning the filtered output string; `GraphvizException`.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (new files).
