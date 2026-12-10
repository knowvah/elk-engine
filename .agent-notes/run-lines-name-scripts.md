<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: run-lines-name-scripts (issue #134, 2026-11-27)

Planning-time notes are in `run-lines-name-scripts-planning.md`. Journal:
`plans/run-lines-name-scripts/decision-journal.md`.

## Observation: a one-line comment edit to `CoreJdkVectors.java` and `GuavaVectors.java` moved no ref

- **Context**: T2 changed the `// Run:` line of each program (same line count). Neither `core-jdk-vectors.sh` nor
  `guava-vectors.sh` pins `-XX:hashCode=2`, and the single-file launcher compiles in the recording JVM
  (`recorder-identity-hash.md`).
- **Finding**: The unedited tree wrote `awt`, `regex`, `character`, `regex-boundary`, `stream-sum` and `guava.json`
  `cmp`-identical to the refs (one run); the edited tree did so twice, each run into its own fresh directory. JDK
  21.0.1, Guava `33.3.0.jre`, failureaccess `1.0.2`. `core-jdk-vectors.sh` takes about 3.5 s, `guava-vectors.sh` about
  0.9 s.
- **Impact**: Same result as `recorder-identity-hash.md` gives for `JavaVectors.java` (a comment-only edit does not
  move a ref). It is evidence for a comment edit of these two programs only, not for a code edit: rerun both scripts
  cold and `cmp` after any edit, as before.
- **Confidence**: High (for the edit made)

## Observation: the vector cache's inputs digest can be printed without running a recorder

> **Superseded (2026-12-10, mission vector-cache-key, #183):** `vc_inputs_digest` now takes the paths to hash, and
> each whole program declares its own on `// vector-cache inputs:` lines. See `.agent-notes/vector-cache-key.md`.

- **Context**: D3 says any edit under `tools/vectors/` changes the key of every cached `vc_run` namespace; T3 wanted
  the two digests as evidence.
- **Finding**: `ROOT="$R" VECTORS_DIR="$R/tools/vectors" bash -c '. "$VECTORS_DIR/vector-cache.sh"; vc_inputs_digest'`
  prints the digest of tree `$R` and writes nothing. For a past commit, `git archive <sha> tools/vectors
test/corpus/elkt-curated test/corpus/elkj-curated | tar -x -C "$B"` gives a tree to point it at. Base `63c7c15e`:
  `a70b83d3…`; after this mission's four comment edits: `3705b8c4…`.
- **Impact**: A mission that edits `tools/vectors/` can show the cold cache it causes in two commands. The digest
  reads the working tree, so untracked files under the three input directories count too.
- **Confidence**: High

## Observation: `npx prettier --check` has no parser for `.java` or `.sh`

- **Context**: T2 step 2 asks for `npx prettier --check` on the six changed files.
- **Finding**: Given the two `.java` and two `.sh` paths by name, prettier exits non-zero with "No parser could be
  inferred for file". `npm run format:check` (`prettier --check .`) skips them without an error, so the gate is green
  on the same tree.
- **Impact**: Check edited recorders and scripts with `bash -n` and a `git diff -U0` read; pass only `.md`, `.ts`,
  `.json` and `.mjs` paths to a by-name prettier check.
- **Confidence**: High

## Observation: the load average stays above 12 for a few minutes after the full suite

- **Context**: `uptime` before the CodeQL gate, just after `npm run coverage` (160 s) and `npm run docs:build`.
- **Finding**: The 1-minute load was 29 to 32 with no test or JVM process left; `ps -Ao pcpu,command -r` showed
  WebStorm (about 270% CPU) and Spotlight's `mds_stores`, indexing the files the two runs had just written.
- **Impact**: A high load right after a coverage or docs run is the desktop indexers, not a stuck run. It still
  counts for the "above 12, wait" rule, so allow a few minutes between the full suite and a JVM gate.
- **Confidence**: Medium (one occurrence; the cause is read from `ps`, not measured)
