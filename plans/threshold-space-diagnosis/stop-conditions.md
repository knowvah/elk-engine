<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: threshold-space-diagnosis (auto-confirmed at planning, 2026-11-26)

These use the queue form. A stop that blocks only part of the work: check the standing rulings first, then run
`gh issue create --label needs-ruling` (one `cause:` label) naming the exact part, journal it, and finish the rest. A
stop that blocks the whole mission: journal it, commit the work as a temporary commit, and end with the driver's
halted line, with the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** A write in `~/git/knowvah/elk`, `~/git/knowvah/elk-oracle` (beyond `build.sh`),
   `$ELK_MODELS_DIR`, `~/.claude`, the main checkout or another repository. Shadow classes live under `$TMPDIR` only.
2. **Baseline red.** A queue gate fails at mission start on the untouched tree.
3. **Oracle mismatch.** `oracle-build.json` does not name `8bca22f4…` and patches 0001-0004, and a `build.sh` rebuild
   does not fix it. Also a halt: the case does **not** fire on the oracle under D1's `-ea` switch (the #112 evidence
   does not reproduce). Journal the command and output.
4. **No mechanism.** D2's trace points plus two further rounds of trace points do not yield a mechanism with an origin
   `file:line`. Finish T2 first. Then halt with the partial artifact: what is ruled out with its numbers, and what to
   instrument next. "Overlap exists at `postProcess` entry" without the line that created it is not a mechanism.

## Partial stops (file and continue)

5. **A port-only hit** (T2): a case where the live port site throws but D1's probe on the JVM does not. Diagnosis
   mode. File a `follow-up` issue with `cause:translation-gap` and the artifact, or `needs-ruling` if the artifact
   cannot be stated, and continue with the rest.
6. **No minimal repro.** No `.elkt` derived from the model fires under `-ea` (for example, the case needs the corpus
   JSON's exact hierarchy and the text form loses it). File the fork issue with the smallest JSON that fires, inline in
   a collapsed code block of the issue body, and say why `.elkt` failed. If that is also too
   large to post (over 60 KB), file a `needs-ruling` (`cause:evidence-gap`) on elk-engine asking how to file it, and
   skip the fork issue.
7. **An existing report.** `eclipse-elk/elk` or `knowvah/elk` already has the defect. Comment the evidence there; do
   not file.

## Mechanics

8. **Repeated failure.** The same gate fails twice in a row after fix attempts (a vitest "timed out in 5000ms" under
   load that passes when its file is rerun alone does not count), or one location is edited three times in a row for
   the same check: halt that task with the diagnosis so far.
9. **Load.** Before a JVM probe series or a stride-1 sweep pass, check `uptime`; above 12, wait. Run under
   `nice -n 10`. Detach anything that can pass 9 minutes and poll in the foreground for at most 9 minutes at a time.
10. **Scratch leak.** `git diff 0569fc8f -- src/` shows the D4 scratch edit at the end of T2, or anything in `src/`
    besides D7's comment text at T4. Restore before any commit.

## Push-forward (decide and journal, do not stop)

- Extra trace points, extra shadow classes, and the probe's output format.
- How the classpath is built for the shadow run, as long as nothing outside `$TMPDIR` is written.
- The shrink order and the repro's final form (flat or hierarchical, `.elkt` or JSON under stop 6).
- Which hit cases are JVM-confirmed when there are more than 10 (D4).
- The wording of the comment and doc updates within D7.
- A `follow-up` issue (one `cause:` label, not `queue:ready`) for any defect or cleanup outside #128 found along the
  way.
