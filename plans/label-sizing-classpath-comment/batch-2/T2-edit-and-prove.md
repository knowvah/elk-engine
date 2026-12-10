<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: edit the comment and the doc row, cold proof

## Context

#136, [D2](../decisions.md#d2) and [D5](../decisions.md#d5). Both edits are comment or prose; no code line changes.
Keep the script's 120-column comment wrap.

## Write-set

| File | Lines | Change |
| ---- | ----- | ------ |
| `packages/elk-engine/tools/vectors/label-sizing-vectors.sh` | 11 (rewrap within 10-12 if needed) | Replace "The classpath is the one of tools/oracle/java-tests.sh." with a sentence that says the classpath is built as `java-tests.sh` builds it (oracle jars, the same `THIRD_PARTY` list, junit 4.13.2) with only its `alg.layered.test` and `alg.test` bundles. Say nothing about JVM flags. |
| `docs/architecture/alg-layered.md` | 486, third cell | Replace "both test bundles' `target/classes`" with "the `target/classes` of every bundle in its `TEST_BUNDLES`" (or equivalent); then `npx prettier --write docs/architecture/alg-layered.md` |

Plus a journal append.

## Read-set

The two sites above (± 5 lines); `packages/elk-engine/tools/oracle/java-tests.sh:24-41` and `:100-110`, to check
each claim of the new sentence. Planning notes: `.agent-notes/label-sizing-classpath-comment-planning.md`.

## Steps

1. Make the two edits. `git diff -U0` must show only lines starting with `#` in the script, and only the one table row
   (plus any separator realignment prettier makes) in `alg-layered.md`.
2. `bash -n packages/elk-engine/tools/vectors/label-sizing-vectors.sh`, `npx prettier --check docs/architecture/alg-layered.md`.
3. Cold proof. Check `uptime` first. Run T1 step 2 again with a **new** `mktemp -d` (prefix `lscc-edit`), then once
   more into another fresh directory. `cmp` all three outputs both times and journal the six results. A difference
   is stop 4: follow [D4](../decisions.md#d4).
4. `git diff --exit-code -- packages/elk-engine/test/golden/refs/` (empty); then, from `packages/elk-engine/`,
   `npx vitest run test/architecture`.
5. Task commit: `git -c commit.gpgsign=false commit -F <file>`, subject as README "Landing".

## Acceptance criteria

- Given the edited script, when `git diff -U0` is read, then every changed line is a `#` comment, `:11` no longer says
  "the one of", and the new text names the two test bundles it keeps.
- Given the edited tree, when the three modes run cold into a fresh directory (twice), then all six outputs are
  `cmp`-identical to their references.
- Given `docs/architecture/alg-layered.md`, when `git grep -n "both test bundles"` runs outside `plans/` and
  `.agent-notes/`, then it finds nothing.
- Given `npx vitest run test/architecture`, then it passes.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit. No ref is touched.
