<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: edit the headers and prose, cold proof

## Context

#134 and [D2](../decisions.md#d2). Every edit changes a comment or prose; no code line changes. Keep each file's
120-column wrap.

## Write-set

| File | Lines | Change |
| ---- | ----- | ------ |
| `tools/vectors/CoreJdkVectors.java` | 21 | `// Run: tools/vectors/core-jdk-vectors.sh test/golden/refs/java`, optionally followed by a short parenthesis on what the script runs (`java` on this file, no classpath, no flag) |
| `tools/vectors/GuavaVectors.java` | 11 | `// Run: tools/vectors/guava-vectors.sh test/golden/refs/java`, optionally followed by a short parenthesis (`java -cp` Guava + failureaccess, no flag) |
| `tools/vectors/core-jdk-vectors.sh` | 4-5 | state the command (`java tools/vectors/CoreJdkVectors.java <outDir>`) instead of "the command in the program's header" |
| `tools/vectors/guava-vectors.sh` | 6 | the same, with `java -cp "$GUAVA:$FAILUREACCESS" tools/vectors/GuavaVectors.java <outDir>` |
| `docs/translation-rules.md` | 72 | `(`tools/vectors/GuavaVectors.java`, run by `tools/vectors/guava-vectors.sh`, Guava 33.3.0-jre)` |
| `docs/architecture/elk-upgrade.md` | 358-359 | say what each script runs (the two commands, or "`java` on the recorder, with no extra JVM flag") instead of "the commands the headers … name" |

Plus a journal append.

## Read-set

The files above, at the lines given (± 5). `docs/architecture/core-engine.md:344-352` is read-only; it already names
the script. Planning notes: `.agent-notes/run-lines-name-scripts-planning.md`.

## Steps

1. Make the six edits. Then `git diff -U0` must show only comment or prose lines. In the `.java` files, every changed
   line starts with `//`.
2. Run `npx prettier --check` on the six files, then `bash -n` on both scripts.
3. Cold proof. Check `uptime` first. Use a **new** `mktemp -d` and the same commands as T1 step 2; `cmp` all six.
   Rerun once more into another fresh directory. Journal both sets of results. If any file differs, follow
   [D4](../decisions.md#d4) (stop 4).
4. `git diff --exit-code -- test/golden/refs/` (empty), then `npx vitest run test/architecture`.
5. Task commit: `git -c commit.gpgsign=false commit -F <file>`, with subject
   `docs(vectors): name the recording scripts in two recorder headers`.

## Acceptance criteria

- Given the edited `CoreJdkVectors.java` and `GuavaVectors.java`, when their `// Run:` lines are read, then each one
  names its script, and `git diff` shows no non-comment line changed.
- Given the edited tree, when both scripts run cold into a fresh directory (twice), then all six files are
  `cmp`-identical to `test/golden/refs/java/`.
- Given `docs/translation-rules.md:72`, then the sentence names `tools/vectors/guava-vectors.sh` beside
  `GuavaVectors.java`.
- Given the two script headers and `elk-upgrade.md:358-359`, then none of them refers to "the command in the
  program's header" or "the commands the headers … name".

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit. No ref is touched.
