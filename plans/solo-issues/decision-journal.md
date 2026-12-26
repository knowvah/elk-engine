<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal: solo-issues

Append-only.

| Time | Batch | Kind | Entry |
| ---- | ----- | ---- | ----- |
| Sat Dec 26 06:22:01 CST 2026 | start | base | Base `1a3ccdac` (`origin/main`), all its CI runs green. Plan approved unchanged by the maintainer. |
| Sat Dec 26 06:22:01 CST 2026 | start | load | 1-minute load near 155 on 12 cores, from another session's dot-engine work, which is not touched. Timing-sensitive gates wait for a lower load. |
| Sat Dec 26 07:09:01 CST 2026 | batch-1 | decision | #250: in-range `npm audit fix` in the root lockfile only (vite 8.4.6, domutils 4.1.2, rolldown 1.6.0). `npm audit`: 28 findings before; now 26, 0 critical, 4 high, 22 moderate. The typedoc lockfile is unchanged: 4 moderate, no high or critical. |
| Sat Dec 26 07:09:01 CST 2026 | batch-1 | decision | #250: the four highs left (`npm`, `tar`, `promzard`, `init-package-json`) are all under `node_modules/npm`, the copy that npm bundles and semantic-release's npm plugin installs. A lockfile cannot replace bundled packages. semantic-release 26 needs Node 26.13 or later, and its npm 12.2.3 still bundles `tar` 7.5.22. Accepted as approved (decision A). |
| Sat Dec 26 07:09:01 CST 2026 | batch-1 | gate | #250: format:check, typecheck, complexity exit 0; coverage 54,544 passed, 94 skipped, lines 99 %, gate ok; codeql ok; docs:build, docs:linkcheck, publish:check, pack:smoke exit 0. `npm ci` exit 0 in a fresh clone with this lockfile. Coverage started at load 49 and had no timing failure. |
| Sat Dec 26 07:23:42 CST 2026 | batch-2 | finding | #211: the ten `Dump`/`Encoder` copies compared. Every difference is intended, none is drift: the properties a dump leaves out, the tree dump of the compound recorder, extra steps after a path or the layers, the `namer` of the site recorder's `Encoder`, and the exception class each recorder throws (`IllegalStateException` in the framework recorder, its own `Bug` in the others). |
| Sat Dec 26 07:23:42 CST 2026 | batch-2 | decision | #211: one shared source, `tools/vectors/shared/LayeredGraphRecorder.java`, the root of each recorder's superclass chain. The differences are small `Dump` subclasses, `namer` and `bug`. An entry names its shared sources on a `// java-program shared:` line, which `java-program.sh` compiles and hashes; a missing one is refused. |
| Sat Dec 26 07:23:42 CST 2026 | batch-2 | gate | #211: the ten recorders run cold with the cache off: all 11 layered refs byte-identical. The eight sweeps against the base code's results, byte-identical (lines): labels 1105, compound 1169, loops 3073, order 6728, routing 6728, pipeline 7246, placement 8410, phase 32652 (595 timeouts on both sides). Only comments in the Java changed after those runs. |
| Sat Dec 26 07:23:42 CST 2026 | batch-2 | note | #211: every recorder cache and sweep stamp of the ten goes cold once. `elkj-vectors.sh` (3.3 to 3.8 h) was not run: the maintainer asked to hold the long runs. |
| Sat Dec 26 07:39:56 CST 2026 | batch-2 | gate | #211: CodeQL found 5 new `java/class-name-matches-super-class`: the `Dump` subclasses of the compound, labels, loops, pipeline and routing recorders. Fixed by renaming them to `RecorderDump`, not accepted. The sweeps were not repeated: the five programs, compiled before and after, have the same bytecode instruction for instruction, apart from that name. |
| Sat Dec 26 07:45:52 CST 2026 | batch-2 | gate | #211, final tree: format:check, typecheck, complexity exit 0; coverage 54,550 passed, 94 skipped, gate ok; codeql ok. |
