<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: label-sizing-classpath-comment (issue #136)

These were pre-made at planning, in an unattended run on 2026-12-09. Each one binds the executor, and contradicting
one is stop 3. The rulings in force were checked. R1 does not apply, because no count assertion changes. R2 does not
apply, because there is no ELK defect.

Paths without a leading `docs/` or `plans/` are relative to `packages/elk-engine/`.

## Auto-confirmed (unattended)

### D1. Run #136 alone, even though umbrella #183 proposes to subsume it {#d1}

Umbrella #183 (`needs-ruling`, `queue:umbrella`) lists `Subsumes: #134 #136 #179` and wants #179 done first, so that
the comment edits after it make only their own programs cold. The maintainer left #136 `queue:ready` and re-queued it
on 2026-12-09 for re-planning after AD-18.

- **Chosen:** plan and run #136 now, as #134 ran alone (`97fee0f2`, mission run-lines-name-scripts, its D1).
- **Rejected:** park #136 as `needs-ruling` until #183 is ruled on. That leaves an approved issue waiting on a
  proposal. The cost it avoids is one cold vector cache ([D3](#d3)), and #183's acceptance already ends with a full
  cold run of every `vc_run` recorder, which absorbs it.
- **Guard:** README "Mission start" step 2 halts before any edit if #183 has been approved, or #136 marked
  `queue:subsumed`, by then.

### D2. The new sentence claims only what the two classpaths share {#d2}

Evidence at planning (`74e98b4a`): the two `THIRD_PARTY` arrays are textually identical (`diff` of
`label-sizing-vectors.sh:28-34` and `java-tests.sh:28-34` is empty). Both build the classpath the same way: the
oracle jars of `oracle-build.json`, then each `TEST_BUNDLES` entry's `target/classes`, then `newest_jar` of each
`THIRD_PARTY` bundle from `P2_BUNDLES`, then junit 4.13.2 from `M2_REPO`. The recorder's `TEST_BUNDLES` are the first
two of `java-tests.sh`'s thirteen. The JVM flags differ: both export `-XX:hashCode=2` through `JAVA_TOOL_OPTIONS`, but
the recorder also passes `-Djava.awt.headless=true` and, except in `--remeasure-awt`, `-Dorg.eclipse.elk.alg.test.textMeasurer`.

- **Chosen:** keep the sentence about the classpath only. Example (the exact wording and wrap are push-forward):
  "The classpath is built as tools/oracle/java-tests.sh builds it (oracle jars, the same THIRD_PARTY list, junit
  4.13.2), but with only two of its test bundles: alg.layered.test and alg.test." Lines 27 and 108 stay as they are.
- **Rejected:** the issue's example wording ("The third-party list and the JVM flags are those of
  tools/oracle/java-tests.sh"). The JVM-flag half is not exact, for the two `-D` properties above.
- **Rejected:** delete the sentence. It is the reader's pointer to where the list and the build come from.
- **Rejected:** share the list through a sourced file. That is a behaviour change to two scripts, outside #136.

### D3. Gate 7 reruns this script in all three modes; the vector cache goes cold once {#d3}

The script calls `java` directly (`:110`), not through `vc_run`. Its comment cannot reach the JVM: the command line,
`LabelSizingVectors.java` and the inputs are unchanged. The proof is still run, because #136 asks for it.

- **Chosen:** T1 and T2 run all three modes into fresh directories under `$TMPDIR` and `cmp` each output: the default
  mode's `label-sizing.json` against `test/golden/refs/java/label-sizing.json`; `--remeasure-awt`'s
  `awt-remeasure.json` against `test/golden/refs/java/layered-label-metrics.json` (as
  `docs/architecture/elk-upgrade.md:336-337` does); `--corpus ~/git/eclipse-elk/elk-models`'s
  `label-sizing-corpus.json` against `~/git/knowvah/elk-oracle/sweep/label-sizing/label-sizing-corpus.json`, read only
  and never written (the corpus mode's output lands in `$TMPDIR`, not in the oracle dir). Journal that every cached
  `vc_run` namespace is now keyed on a new digest (print it per `.agent-notes/run-lines-name-scripts.md`, second
  observation). Nothing in the cache is deleted.
- **Rejected:** a cold run of every `vc_run` recorder (hours). It would prove a cache key this mission does not
  change; #183 owns that proof.
- **Rejected:** only the default mode. `--corpus` and `--remeasure-awt` take under 4 s each, and #136 names "the cold
  re-records".

### D4. An output that stops reproducing: revert, diagnose, file {#d4}

- **Chosen:** if T2's edited tree gives a `cmp` difference, rerun that mode once more from the edited tree and once
  from the base in a scratch `git worktree add --detach "$TMPDIR/…" <base>`, to tell a flaky run from an
  environmental one. A comment in a shell script cannot change the JVM's input, so a reliable difference points at the
  environment (oracle, p2 cache, JDK, models dir), not the edit. Enter diagnosis mode, write the artifact (mechanism,
  origin, chain, ruled out) to the journal, and file one `needs-ruling` issue (`cause:tooling`) naming the mode, the
  file and the first differing byte. Revert the edit only if the base run reproduces and the edited run does not.
- **Rejected, always:** regenerating a ref, rewriting the oracle's sweep file, or adding a JVM flag. Each is a ref
  decision for the maintainer (AD-13).

### D5. Fix the stale row in `docs/architecture/alg-layered.md:486` in this mission {#d5}

#136's "Checked" paragraph says no other tracked file outside `plans/`, `.agent-notes/` and the past-tense records of
`docs/conformance.md` describes the old two-bundle list. That is not so: the `java-tests.sh exits before any class`
row of the troubleshooting table, `docs/architecture/alg-layered.md:486`, says "the classpath needs the oracle jars,
both test bundles' `target/classes`, …" in the present tense. No open issue covers it (searched: `alg-layered.md`,
`both test bundles`; #130 and #201 cite other lines of that file). `docs/architecture/alg-layered.md` feeds no
translated page (`scripts/i18n-hash.mjs` `INCLUDED_SOURCES` maps only `conformance.md`, `overview.md` and
`component-map.md`).

- **Chosen:** reword that cell to "the `target/classes` of every bundle in its `TEST_BUNDLES`" (or equivalent), keep
  the rest of the cell, and run `npx prettier --write docs/architecture/alg-layered.md` so the table stays aligned.
  The issue's intent is that every present-tense description of the old list is fixed; its own check missed this one.
- **Rejected:** file a `follow-up` and leave it. That leaves the very claim #136 targets in a second place, and ruling
  P4 is not needed: the cell is inside #136's own stated scope.
- `docs/conformance.md:2656` stays: it is a past-tense record ("the committed script covers … only. Later …").

## Baseline {#baseline}

On the base `74e98b4a` (`chore/issue-queue`), during planning:

- `npm run format:check`, `npm run typecheck` and `npm run complexity` were green (complexity printed no violation
  line).
- `npm test` with the nine sweep dirs set to `/nonexistent`: 1,257 files passed, 9 skipped; 52,025 tests passed, 92
  skipped, 0 failed (143 s).
- Oracle current: commit `8bca22f4`, patches 0001-0004, built 2026-11-25T00:05:58Z, JDK 21.0.1. `../elk` had no
  commits after the pin under `plugins/org.eclipse.elk.{core,alg.layered}` or `test/org.eclipse.elk.{alg,alg.layered}.test`.
  Models repo at `ac5af2ba…` (the corpus pin).
- The unedited script into a fresh `mktemp -d`: default mode 119 models recorded, 3 s; `--remeasure-awt` 2,323 texts,
  2 s; `--corpus` 759 models, 21,753 label rows, 0 failures, 3 s. All three outputs `cmp`-identical to their
  references.
- `vc_inputs_digest` of the working tree: `cacfded589536c08…`.
