<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: alg-common-hashcode-compile (issue #135, 2026-11-27)

The planning note (`alg-common-hashcode-compile-planning.md`) holds the javac repro, the compile-only shim and the
hash-independence of `alg-common.json`. Execution confirmed all three and found the two things below.

## Observation: JAVA_TOOL_OPTIONS is enough to test an unpinned recorder script under a JVM flag

- **Context**: Proving the edited recorder under `-XX:hashCode=2` without editing `alg-common-vectors.sh` (D1).
- **Finding**: setting `JAVA_TOOL_OPTIONS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2"` in the environment of
  `ELK_VECTORS_CACHE=off tools/vectors/alg-common-vectors.sh <dir>` passes the flag to the source launcher's JVM (it
  prints a `Picked up JAVA_TOOL_OPTIONS` line), so the in-JVM javac sees it too. With the cache on, the flag is not
  part of the cache key: a cached run under the flag is a hit from an unflagged recording. Use `ELK_VECTORS_CACHE=off`
  for any flag experiment.
- **Impact**: a pinning decision for any of the unpinned scripts can be tested in seconds, with no script edit.
- **Confidence**: High. Pass-through: observed (the compile error on the unedited source, the clean run on the edited
  one). Cache key: `vc_init` drops the `Picked up …` line from the Java version it salts
  (`tools/vectors/vector-cache.sh:92`), and a run with the flag and the cache on printed `cache: AlgCommonVectors hit`
  right after an unflagged recording.

## Observation: line citations into tools/**/*.java drift, and nothing checks them

- **Context**: Checking that the one inserted line moves no cited line of `AlgCommonVectors.java`.
- **Finding**: 32 comments and docs cite `<File>.java:<line>` for the repo's own recorder and harness Java; 11 no
  longer point at what they name (#201 lists every site). Example: `967d6d0f` (#96) added 9 lines to the head of
  `AlgCommonVectors.java`, so `TriangulationVectors.test.ts:36`'s `:130-131` is now `:139-140`.
- **Impact**: before inserting or deleting a line in a recorder, grep `src/ test/ docs/ tools/` for
  `<File>.java:` and check whether a citation sits below the edit. This mission's edit is at `:363`; the only
  citation of the file is above it.
- **Confidence**: High (each cited range was printed and read)
