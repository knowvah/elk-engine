<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the shared reader and the cache layer

## Task

Test first: write `test/vectors/oracle-identity.test.ts`, see it fail, then write the code. Decisions D1-D3 give the exact shapes.

1. **`tools/lib/oracle-identity.sh`** (mode 100644, SPDX header, `# shellcheck shell=bash`): `oracle_pin`, `oracle_manifest` and
   `ORACLE_IDENTITY`. The header says who sources it, what it expects (`ROOT`; `ELK_ORACLE_DIR` for the manifest), why `builtAt` is
   left out (#183, #257), and that `vc_run` hashes it. Move here the "Code review:" comment of `vc_digest` about the exact `builtAt` form.
2. **`tools/vectors/vector-cache.sh`:**
   - source the reader beside `java-program.sh` (D2), with a `# shellcheck source=` line;
   - remove `vc_elk_commit`; the three launch lines pass `-Delk.commit="$(oracle_pin)"`;
   - `vc_salt` reads `manifest="$(oracle_manifest)" || return` and passes `"o:$manifest"`; `vc_digest`'s `o:` takes that text and
     frames it as `f`, with one final newline (D3). The regular expression leaves the node program;
   - `vc_run` folds `f:$ORACLE_IDENTITY` into the salt (D3);
   - bring the header comment in line: the salt list, the pin paragraph, "Expects from the caller".

## Write-set

`packages/elk-engine/tools/lib/oracle-identity.sh`, `packages/elk-engine/tools/vectors/vector-cache.sh`,
`packages/elk-engine/test/vectors/oracle-identity.test.ts`.

## Read-set

`packages/elk-engine/tools/vectors/vector-cache.sh`; `packages/elk-engine/tools/vectors/java-program.sh:1-50` (`VC_JAVA_PROGRAM`);
`packages/elk-engine/test/vectors/vector-cache.test.ts:60-200` (stub `java`, driver file, scratch root);
`packages/elk-engine/test/vectors/java-program.test.ts:246-320` (the frozen `vc_salt` parts).

## Interface contracts

Output for T3: `oracle_pin` and `oracle_manifest`, as D1 describes them. Each prints text and a final newline, returns 0, or
prints the tool's own message on stderr and returns non-zero.

## Acceptance criteria

The new test drives the real files with bash, from a driver file and not `bash -c` (CodeQL reads paths in `-c` as a command).

- Given an `ELK_COMMIT` with a trailing newline or spaces, when `oracle_pin` runs, then it prints the 40 digits and a newline.
- Given no `ELK_COMMIT`, or no `oracle-build.json`, when its function runs, then the status is not 0 and stdout is empty.
- Given two manifests that differ only in `builtAt`, when `oracle_manifest` runs, then the texts are equal and hold no `builtAt`; given
  manifests that differ in the commit, the patches, the JDK or the jars, or a `builtAt` in another form, then the texts differ.
- Given a scratch copy of `tools/lib/oracle-identity.sh` and `tools/vectors/{vector-cache,java-program}.sh` with a recorded entry, when
  a comment is added to the copy of the reader, then the next `vc_run` prints `recorded`, and `hit` after that. Do the same for a
  row program: its `rows/` directory moves.
- Given `test/vectors/vector-cache.test.ts` and `test/vectors/java-program.test.ts` unedited, when they run, then they pass.

## Observability

N/A — the `cache: <Program> …` lines stay as they are.

## Rollback

Reversible: revert the commit. Entries recorded under the old salts are still on disk.
