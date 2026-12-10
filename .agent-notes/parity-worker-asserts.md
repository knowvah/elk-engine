<!-- SPDX-License-Identifier: EPL-2.0 -->

# parity-worker-asserts (#137): observations

## Observation: the oracle harness hides an `AssertionError`'s stack in case mode

- **Context**: Running one corpus case on the oracle with `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk...` through
  `tools/oracle/run.sh --cases`.
- **Finding**: `CaseRunner` catches `Exception`, so an `AssertionError` (an `Error`) escapes it; `TimedRunner` wraps
  it as `IllegalStateException: case runner failed: ... AssertionError: <message>`, the result line is
  `oracle-error`, its `id` is the whole case line, and no stack is printed. Two ways to get the throwing line:
  positional mode (`run.sh <outDir> <file.elkt>`), where the uncaught `AssertionError` prints the full JVM stack; or
  `-Xlog:exceptions=info` in `JAVA_TOOL_OPTIONS`, which names the method and bci, mapped to a line with `javap -c -l`
  on the class from the oracle jar.
- **Impact**: An `-ea` triage needs one of those two; the case-mode result line alone does not prove the Java line.
- **Confidence**: High.

## Observation: a tsx probe script outside the package must be `.mts`

- **Context**: Running the planning note's probe from `$TMPDIR` with `npx tsx`.
- **Finding**: A `.ts` file outside the package (no `"type": "module"` above it) is compiled as CJS; importing
  `tools/corpus/ts-layout-compare.ts` then fails with "Top-level await is currently not supported with the "cjs" output
  format". Naming the probe `.mts` fixes it.
- **Impact**: Any scratch probe that imports the compare module.
- **Confidence**: High.

## Observation: the end-label rule hides non-assert throws too, but they are unchanged

- **Context**: Counting the rule's selection for #138 by laying out its 587 selected rows with assertions on and no rule.
- **Finding**: Besides the 94 `AssertionError`s, 70 selected rows throw `IllegalArgumentException`,
  `UnsupportedConfigurationException` or (one vertiflex row) a `TypeError` from the `Unbox.ts` NPE stand-in. None is
  an assert: the off-run and the on-run classify every non-layered case alike, and the `TypeError` row is
  `both-throw` `NullPointerException` in both, as in the oracle.
- **Impact**: A "fires without the rule" count must filter on `AssertionError`, not on any throw.
- **Confidence**: High.
