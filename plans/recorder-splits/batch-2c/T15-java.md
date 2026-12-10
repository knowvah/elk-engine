<!-- SPDX-License-Identifier: EPL-2.0 -->

# T15: split `JavaVectors` (1,845 lines, pinned on its `java` line)

Follow [split-procedure.md](../split-procedure.md), with these differences. Inline: the control and the launch change
are one step.

- **Launch first.** `tools/vectors/java-vectors.sh:26` runs `java -XX:+UnlockExperimentalVMOptions -XX:hashCode=2
  "$VECTORS_DIR/JavaVectors.java" "$1"` itself. Source `java-program.sh` and prefix the line with `jp_run` (no
  `-cp`: `jp_run` handles a missing classpath; check `jp_run_compiled` for that path and journal what it does).
- **Control (D3, done here, not in T1):** with the launch edit in place and an empty `tools/vectors/JavaVectors/`,
  run `java-vectors.sh "$TMPDIR/pm143/control/JavaVectors"` and `cmp` its seven files (`collections.json`,
  `hash.json`, `numeric.json`, `lang.json`, …: every file it writes) with the refs. Different: stop 3 (the script is
  pinned, so `.agent-notes/recorder-identity-hash.md` predicts equal).
- **Keep in the entry** every line that names `doubleToRawLongBits`: `test/architecture/canonical-nan.fitness.test.ts`
  allows `tools/vectors/JavaVectors.java` by path, and a helper naming it would be an offence (D2).
- The `IDENTITY_DEPENDENT` skip list and the TS expectations on `collections.json` do not change: the ref must be
  byte-identical.
- Extra write-set: `tools/vectors/java-vectors.sh`.

Acceptance: the procedure's criteria (ref check through `java-vectors.sh`, which has no cache); and
`npx vitest run test/architecture/canonical-nan.fitness.test.ts` passes unedited. Observability N/A.
Rollback: Reversible (revert).
