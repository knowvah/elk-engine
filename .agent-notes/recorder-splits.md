<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: recorder-splits (issue #143, 2026-12-09)

Journal: `plans/recorder-splits/decision-journal.md`. Method of #50: `.agent-notes/vector-recorder-debts.md`.

## Observation: the tool method, rebuilt for #143

- **Context**: T2, the pilot split of `LayeredLabelsVectors`; the #50 cutter was a throwaway script.
- **Finding**: four small Python tools (not committed, D7) carried the 13 splits. A cut plan names helper sections as
  line ranges of the unsplit entry (lines no section claims stay in the entry). The cutter writes the helpers as one
  `abstract class <P><Suffix> extends <P><Previous>` chain, filters imports by use in code (not comments), collapses
  blank lines only outside text blocks, then loops javac (`-Xmaxerrs 100000`) and inserts at each caret only `<P>.`,
  `<P><Suffix>.` (a later helper) or `()` (a record component). The checker rebuilds the bodies in the original order
  from the cutter's segment map and fails on anything but an insertion of those strings, on a qualifier naming an
  EARLIER class, on a non-base import or class-line change. Insertions are intra-line, so line counts are stable and
  the segment map stays valid after the compile loop.
- **Impact**: a later split of any recorder (e.g. `MrTreeVectors`) can reuse the method; the plan is the only
  per-recorder input.
- **Confidence**: High

## Observation: a qualifier to a later helper inside a static initializer reorders initialization

- **Context**: T2. `MAX_BYTES = (System.getenv("LABELS_CAP_MB") == null ? 16L : parseLongArg(...)) * ...` sits in
  the first helper; `parseLongArg` is declared in a later section.
- **Finding**: the cut makes it `LayeredLabelsVectorsSteps.parseLongArg(...)`. Invoking a static method of a later
  chain class initializes it, and its superclasses, while the first helper is still initializing (JLS 12.4.2: the
  in-progress superclass is skipped), so the static initializers of the helpers in between would run before the rest
  of the first helper's. The refs cannot show it: the branch runs only with the diagnosis variable set. #50 left the
  same site qualified in `LayeredLoopsVectors`. Moving the METHOD into the initializer's helper keeps the order (a
  method has no initialization order). `inits.py` finds such sites: a qualifier naming a method or a non-type field
  of a later class, reached on a name-based call graph from an earlier class's static initializer.
  `-Xlog:class+init=info` logs only the start of each initialization, so it cannot show the interleaving.
- **Impact**: check every split for these sites; constants (text blocks, `case` labels) are inlined and safe.
- **Confidence**: High (JLS; the site found by the tool)

## Observation: the two ways a shrunken scope could still compile to something else

- **Context**: T2, reasoning about "scopes only shrink, so a name resolves as before or fails" (#50).
- **Finding**: two exceptions to that argument: (1) an overload set split across files (a call in an earlier file
  sees fewer overloads and may bind another one without an error), (2) a simple name declared in a later file that an
  earlier file can also resolve through an import, `java.lang` or a local (capture). `hazards.py` lists both.
  In the labels recorder the only split overload was `dump()` / `dump(String, Path, Path)` (different arity), and
  every capture was a local, a parameter or a nested class's own member.
- **Impact**: review both lists per split; a method name like `dump`, `box` or `labels` recurs across recorders.
- **Confidence**: High

## Observation: the JDK source launcher replaces an exception thrown off the main thread

- **Context**: T3, the `--dump` of a refused pipeline case (`backtrack_trialmodule_TrialModule/root/ORTHOGONAL`).
- **Finding**: run as a single source file, the recorder printed `IllegalArgumentException: 0 > -1` from
  `jdk.compiler/com.sun.tools.javac.launcher.Main.execute`: the launcher trims the stack trace of the exception `main`
  throws to the frames above `main`, and the recorder's `Refusal` comes from a worker thread (`FutureTask.run`), so the
  trim index is -1 and the launcher's own exception replaces the program's. The unsplit file compiled with `javac` and
  run as a class prints the real `LayeredPipelineVectors$Refusal` line, as the split does.
- **Impact**: a stderr line from a single-file recorder that names `launcher.Main` is not the recorder's failure; run
  it as a class (any multi-file program already is) before diagnosing. No ref or sweep byte depends on it.
- **Confidence**: High (controlled run of the unsplit file)

## Observation: scripts read the entry file by text, so some code cannot leave it

- **Context**: T14, a subagent's cut of `ForceVectors` moved `CORPUS_TABLE` into a helper.
- **Finding**: the scripts' `check_models` greps `^[[:space:]]*[0-9a-f]{64}  repo:` in the entry file only; with the
  table in a helper it reads an empty table and passes, so the corpus check is lost silently and every ref stays
  equal. The same holds for the line naming `doubleToRawLongBits` (`canonical-nan.fitness.test.ts` allows files by
  path), a nested class whose binary name a ref or test shows (`LayeredLabelsVectors$ShrinkWidthManager`), and
  `elkCommit()`. Five recorders split here (`DiscoVectors`, `ForceVectors`, `LayeredCompoundVectors`,
  `RectPackingVectors`, `SporeLayoutVectors`; `LayeredLoopsVectors` too, split by #50) also select stack frames by
  `startsWith("<Program>")`, which the helpers' prefixed names keep matching; ten recorders do in all, four of them
  single-file.
- **Impact**: after any split, compare the entry's `repo:` lines with the base's (a byte-equal ref does not prove the
  check ran), and grep the scripts and tests for every text they read from the entry.
- **Confidence**: High

## Observation: `private` members make a recorder unsplittable by moves

- **Context**: T15, `JavaVectors`.
- **Finding**: 214 member declarations are `private`; a private member is neither inherited nor reachable from
  another top-level class (JLS 6.6.1, 8.2), so a scratch cut gave 183 `has private access` errors that no inserted
  qualifier fixes. The other 13 recorders declare members package-private. Declined; a later split needs a separate,
  journaled change of the modifiers first. Also: the cutter's `()` insertion misfires on such errors (it is meant for
  record accessors), so it must not run on a recorder with private members.
- **Impact**: check `grep -c 'private '` before planning a split.
- **Confidence**: High

## Observation: cold times of the split recorders

- **Context**: step 7 of each split, `ELK_VECTORS_CACHE=off`, `nice -n 10`, reference platform, load below 12.
- **Finding**: wall time including the `javac` build: labels 50 s, pipeline 14 s, compound 9 s, routing 12 s, order
  9 s, placement 8.6 s, phase 4 s, site 2-3 s, framework 4 s, spore 64 s, disco 5 s, rectpacking 5 s, force 49 s. The
  sweeps after the splits: phase 468 s for 32,652 results.
- **Impact**: a baseline for the runbook's "Cold" column at the next move. No before-side cold times were taken, so
  these show no speed comparison with the single-file launchers.
- **Confidence**: Medium (single runs on a shared machine)

## Observation: prettier moves a markdown line that starts inside a code span

- **Context**: rewrapping a runbook bullet of `docs/architecture/elk-upgrade.md` with Python's `textwrap` (review of
  #143).
- **Finding**: with `proseWrap: preserve`, prettier leaves wrapped list text alone, except that a continuation line
  which begins inside an inline code span (`` `git `` on one line, `` show ...` `` on the next) loses its two-space
  indent, so `format:check` fails. Treating each code span as one unbreakable token when wrapping avoids it.
- **Impact**: a script that rewraps docs prose must not break inside backticks.
- **Confidence**: High

## Observation: the Java SARIF lists non-Java files under tools/vectors

- **Context**: rechecking the "143 `tools/vectors/` files" of the CodeQL gate (review of #143).
- **Finding**: `.codeql/java.sarif` lists 143 artifacts under `tools/vectors/`: the 142 `.java` files and
  `compound-site-arms.mjs`. Its artifact list is not limited to Java sources.
- **Impact**: count `.java` files with `git ls-files`, not from the SARIF artifacts, when a row names Java sources.
- **Confidence**: High
