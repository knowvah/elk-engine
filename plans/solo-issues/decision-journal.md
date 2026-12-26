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
