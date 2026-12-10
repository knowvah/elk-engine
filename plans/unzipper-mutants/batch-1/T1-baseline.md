<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: reach check, kill suite, mutant baseline

## Context

7f2's lists are lost (D1). This task makes the table executable, finds which test files reach the class (D2), and
finds which mutants today's evidence already kills. Evidence that reaches the class today: the ported JUnit
`AlternatingLayerUnzipperTest.test.ts` (12 cases, Java-authored expectations), the labels ref's
`scenarios/AlternatingLayerUnzipper/*`, the `models/*/ALTERNATING_LAYER_UNZIPPER/alternating` rows, the
`full/unzipping/*` rows (`LayeredLabelsVectors.java:2599-2609`, including `minimize-true|false`), and Sc15
`sites/AlternatingLayerUnzipper/mixedSplit`.

## Read-set

`src/alg/layered/intermediate/unzipping/*.ts`, `src/alg/layered/intermediate/AlternatingLayerUnzipperTest.test.ts`,
`src/alg/layered/InteractiveLayeredGraphVisitorLayers.ts:360-400`; Java
`intermediate/unzipping/AlternatingLayerUnzipper.java` (all 314 lines), `InteractiveLayeredGraphVisitor.java:150-235,
420-470,800-825`; `plans/layered-labels/unreached.md:94,133`; decisions D1, D2, D3, D6.

## Write-set

`plans/unzipper-mutants/mutants.md` (`baseline`, rewritten hints, added rows), `plans/unzipper-mutants/decision-journal.md`.
Scratch: `$TMPDIR/alu-mutants/` (copy, driver, logs) and `$TMPDIR/alu-probe/`. Nothing in the worktree outside
`plans/unzipper-mutants/`.

## Steps

1. Build the scratch copy and driver (D3).
2. Reach run (D2): in the scratch copy add `throw new Error('ALU-REACH')` as the first statement of
   `AlternatingLayerUnzipper.process` and of `shiftNode`, check `uptime`, run the full suite once detached under
   `nice -n 10` with the sweep dirs off and `--reporter=json`, restore, and list every file with a failing case whose
   message contains `ALU-REACH` (journal files whose failures do not mention it separately: they are noise, not
   reach). Repeat with a throw in `initialLayers` for V2/V3, restricted to `src/alg/layered` and `test/`. Journal both
   lists with file and case counts.
3. Run each kill suite unmutated in the scratch copy and in the worktree: green, same counts.
4. Apply each row alone, run its kill suite, record `killed (<first three failing cases>)` or `survived`, restore,
   and `cmp` the file against the original. If an anchor text does not match exactly once, rewrite the edit to the
   same intent (push-forward) and journal it.
5. Add rows for decision points the table misses (A39+, S23+), and run them too.
6. For each survivor: confirm or rewrite its `Hint` with a cite (Java line, JUnit case, or probe output), and draft
   the D6 proof for every `equivalent` candidate (A31, A33, A36, S1, S11, V2, and any other). Facts a proof needs:
   property defaults from `LayeredOptions`/metadata; `LNode.setLayer(index, layer)` versus `setLayer(layer)` for S1
   and S19 from the port and `java.util.List.add(int, E)` Javadoc (AD-9: no OpenJDK source). One oracle probe is
   allowed if a runtime fact cannot be shown from the code; journal its output.
7. Journal: kill-suite lists, baseline counts (killed / survived), the survivor list with hints, and the V2 proof
   draft checked against the Java line by line.

## Interface contracts

To T2: `mutants.md` with `baseline` filled in; for each survivor not drafted as `equivalent`, a `Hint` naming the
graph property a row needs (layer sizes, split values, node sizes and spacings for the heuristic, edge fan-in/out).
The kill-suite file lists are in the journal.

## Acceptance criteria

- Given the throw-instrumented scratch copy, when the full suite runs, then the journal lists every test file that
  reaches the class (and the visitor arm), and the unmutated kill suite is green in scratch and worktree.
- Given each row of `mutants.md`, when applied alone, then it records `killed (…)` or `survived`, and the restored file
  is byte-identical to the original.
- Given every survivor, then its `Hint` is confirmed or rewritten with a cite, or a D6 proof is drafted.

## Observability

N/A: no new observable operations. The scratch logs are evidence, quoted in the journal.

## Rollback

Reversible: no worktree change except plan files.
