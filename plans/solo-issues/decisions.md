<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions (approved 2026-12-26)

- **Order: #250, #211, #254, #194.** #250 changes the `vite` that every later test run uses. #194 adds rows to a recorder
  that #211 rewrites. #250 and #254 both change the lockfile. #194 is the longest and can stop early without cost to the rest.
- **A (#250).** `npm audit fix` within the declared ranges, at the root and in `tools/typedoc`. The highs inside the `npm`
  that `@semantic-release/npm` bundles are accepted, with the reason on the issue. Rejected: semantic-release 26, which needs
  Node 26.13 or later and whose `npm` 12.2.3 still bundles `tar` 7.5.22.
- **#211.** One shared source with options for the known differences. `java-program.sh` compiles and hashes it. Every
  cache and sweep stamp goes cold once; `elkj-vectors.sh` (3.3 to 3.8 h before) runs detached.
- **B (#254).** Pin `@knowvah/dot-engine` 2.21.4 (`yInvert` exists since 2.20.0). Cases that meet AD-17's bar are held to it.
  The others are listed as known failures with their cause; the bar is not loosened. Whether to report the `overlap=prism`
  change of 2.17.0 to dot-engine is the maintainer's decision.
- **C (#254).** The adapter is a private workspace package, `packages/elk-graphviz`. It is not published now.
- **D (#254).** Graphviz is pinned at 16.1.2, not the 16.1.0 that AD-17 names: the fixtures came from it. The pin has its
  own file, not `oracle-build.json`, so no cache goes cold for it.
- **E (#194).** All 14 classes, in the issue's order. If the work stops early, finished classes are committed and the issue
  stays open.
