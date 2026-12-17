<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: graphviz-layouter (#177, #178 items 1-3, 2026-12-16)

## Observation: the real Graphviz layouter runs headless with a fake `dot`

- **Context**: Checking whether JVM evidence could come from the real `GraphvizLayoutProvider` without Graphviz in the
  oracle build (#178 item 4 is out).
- **Finding**: On the 17 recorded oracle jars plus the layouter jar, the `dot-vectors.sh` third-party list,
  `org.eclipse.core.runtime` and `org.eclipse.osgi`, the real engine laid out `flat-basic` and `hierarchy` with a
  shell `dot` first on `PATH` printing a fixture. `GraphvizTool` scans `PATH` in a static initializer, so `PATH` must be
  set when the JVM starts. Outside Eclipse, `Platform.isRunning()` is false, so each layout starts a new process.
- **Impact**: Recorders for the layouter can drive the real class with canned output; per-algorithm `.melk` defaults
  apply through the engine, which the mimic of `DotExportVectorsMimic.java` does not do.
- **Confidence**: High

## Observation: the JVM never closes the Graphviz process's stdin

- **Context**: The same probe.
- **Finding**: A fake that read stdin to EOF blocked until the watchdog destroyed the process (`PROCESS_DEF_TIMEOUT`, 20 s, read from the code, not timed), and the layout failed with
  `GraphvizException: No output from the Graphviz process…`. `writeDotGraph` writes the request and `'\n'` and flushes,
  but does not close the stream. Real `dot` answers once it has read a complete graph. The request spans several lines
  and starts with `" digraph {"`.
- **Impact**: A fake `dot` must end its read at the closing brace at depth 0 (outside quoted strings) and its newline.
- **Confidence**: High
