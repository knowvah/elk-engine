<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: type witness, three-way cold proof

## Context

#135, [D2](../decisions.md#d2) and [D3](../decisions.md#d3). The edit removes javac's inference at the one site
that fails under the flag ([D4](../decisions.md#d4)). The ref must not move.

## Write-set

| File | Lines | Change |
| ---- | ----- | ------ |
| `tools/vectors/AlgCommonVectors.java` | 363-364 (becomes about 363-366) | one `//` line naming #135 above the `for`; `List.of(` becomes `List.<Map.Entry<String, ICostFunction>>of(`, wrapped at 120 columns with the 8-space continuation indent |

Plus a journal append.

## Read-set

`tools/vectors/AlgCommonVectors.java:355-380`; `.agent-notes/alg-common-hashcode-compile-planning.md`.

## Steps

1. Make the edit. Then `git diff -U0` must show only the comment line and the `for` header. Every new line must be
   120 columns or less.
2. Compile-check both ways, with the script's classpath (copy `build_classpath` from the script into a scratch file
   under `$TMPDIR`, or reuse the planning note's recipe). Run `javac -d "$(mktemp -d)" -cp "$CP" …` without the flag
   and with `-J-XX:+UnlockExperimentalVMOptions -J-XX:hashCode=2`. Both must exit 0.
3. Cold proof, `uptime` first, each run into a **new** `mktemp -d`:
   - (a) `ELK_VECTORS_CACHE=off tools/vectors/alg-common-vectors.sh "$T1"`;
   - (b) the same with `JAVA_TOOL_OPTIONS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2"`;
   - (c) cache on (the default), which is cold under the new digest, so it prints `cache: AlgCommonVectors recorded`;
     then once more, which prints `cache: AlgCommonVectors hit`.
   `cmp` every `alg-common.json` against `test/golden/refs/java/alg-common.json`. Journal all four results, the
   `cache:` lines, and the new `vc_inputs_digest`. Any difference: stop 4.
4. Run `git diff --exit-code -- test/golden/refs/` (it must be empty), then
   `npx vitest run src/alg/common test/architecture`.
5. Task commit: `git -c commit.gpgsign=false commit -F <file>`, with subject
   `fix(vectors): compile the alg-common recorder with identity hashes pinned`.

## Acceptance criteria

- Given the edited recorder, when javac compiles it with `-J-XX:hashCode=2` on the script's classpath, then it exits
  0. Without the flag, it also exits 0.
- Given the edited tree, when `alg-common-vectors.sh` runs cache-off without the flag, cache-off with the flag, and
  cached (cold, then a hit), then every `alg-common.json` is `cmp`-identical to the ref.
- Given `git diff <base> -- tools/vectors/`, then only `AlgCommonVectors.java` changed, by one comment line and the
  `for` header. `alg-common-vectors.sh` is untouched.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit. No ref is touched. The cache entries written under the new digest are harmless.
