<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning observations: ELK pin move 8bca22f4 → 6949e704 (issue #248, 2026-12-22)

## Observation: the target sha in #248 is misspelled past eight digits, and `origin/master` has moved

- **Context**: resolving the target.
- **Finding**: `6949e704dd5c` is no object in `../elk`; the commit is `6949e704e37c770ea3c08a9769451562286bf88b`. `origin/master` is
  `b00ee8ad`, three commits later (#1282, #1289, #1288), two of them in-scope Java changes.
- **Impact**: `NEW="$(git rev-parse origin/master)"` from the runbook would pin a commit the ruling does not describe.
- **Confidence**: High

## Observation: no "before" side exists and several sweep outputs predate patch 0004

- **Context**: runbook section 5 step 1.
- **Finding**: `${TMPDIR%/}/elk-upgrade-before` is absent. `elkj`, `elkt`, `json` and `label-sizing` outputs are of 2026-11-18;
  `oracle-build.json` is of 2026-12-19, and the sweep stamps hash its `builtAt` (#257).
- **Impact**: expect reruns on the old oracle, `elkj` (5.8 h) among them, before the worktree may go.
- **Confidence**: High for the dates; the scripts were not run at planning.
- Superseded 2026-12 by oracle-identity-reader (#260): the sweep stamps leave `builtAt` out.

## Observation: four test files hold expectations the new Java contradicts

- **Context**: reading the tests of the 21 changed Java files (no test was run against the new Java).
- **Finding**: `ComponentsCompactorAnchored.test.ts` (#148 block), `ARDCutIndexHeuristic.test.ts` and `MSDCutIndexHeuristic.test.ts`
  (twins that restate the old loops), `ts-layout-shards.test.ts` (knowvah/elk#32's repro).
- **Impact**: AD-13 sites; listed on #248 at planning. The list may be incomplete.
- **Confidence**: Medium

## Observation: patch 0004 equals its merge

- **Context**: deciding what #1247 still needs.
- **Finding**: `ScanlineOverlapCheck.java` and `ScanlineOverlapRemovalTest.java` at `1bf1da95` (the patch) and `6949e704` are identical.
- **Impact**: dropping the patch changes no computed value.
- **Confidence**: High
