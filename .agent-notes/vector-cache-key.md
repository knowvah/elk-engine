<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: vector-cache-key (issue #183, 2026-12-10)

Planning-time notes are in `vector-cache-key-planning.md`. Journal: `plans/vector-cache-key/decision-journal.md`.

## Observation: one program's cache key can be printed without a JVM

- **Context**: T1 and T4 needed the `<inputs>` directory name of an entry as evidence.
- **Finding**: From `packages/elk-engine/`:
  `ROOT=$PWD VECTORS_DIR=$PWD/tools/vectors ELK_ORACLE_DIR=… bash -c 'die(){ echo "$1" >&2; exit 1; }; . tools/vectors/vector-cache.sh; vc_program_inputs tools/vectors/ElktLexerVectors.java'`
  prints the `<inputs>` key of that program (the digest of its declared paths); `vc_inputs_digest <path>…` hashes
  any paths; `vc_digest o:"$ELK_ORACLE_DIR/oracle-build.json"` prints the oracle part of the salt. None starts `java`.
  A program that declares `none` keys on `e3b0c442…`, the sha-256 of nothing.
- **Impact**: Supersedes the second observation of `run-lines-name-scripts.md` (`vc_inputs_digest` with no argument
  no longer exists). The entry path is `vector-cache/<ns>/<Program>/<salt>/<inputs>/`.
- **Confidence**: High
- Superseded 2026-12 by oracle-identity-reader (#260): `vc_digest o:` takes the manifest's text, not a path; the oracle
  part of the salt is `vc_digest "o:$(oracle_manifest)"`, and `<salt>` is `vc_salt`'s digest with
  `tools/lib/oracle-identity.sh` folded in by `vc_run`.

## Observation: a warm hit skips the recorder's own sha-256 table check

- **Context**: D2's survey of what each recorder reads.
- **Finding**: `vc_run_whole` returns on `.done` before the program starts, so a recorder's `verifyTable()` over its
  `repo:` and `models:` rows never runs on a hit. Since #183 the in-package files are in the key through each
  program's declaration, so a changed golden input colds the program. `$ELK_MODELS_DIR` is still outside the key
  (#215): a changed model there is caught only by a cold run.
- **Impact**: After touching the models directory, or to prove a `models:` table, run with `ELK_VECTORS_CACHE=off`.
- **Confidence**: High

## Observation: the fitness test reads every `test/` literal, so a declaration can be coarser than the reads

- **Context**: T2, `LayeredFrameworkVectors`.
- **Finding**: `LayeredFrameworkVectorsModel.java:47` holds `INPUTS_DIR = "test/golden/inputs"`, used only to cut ids
  (`:79`); the files read are under `test/corpus/elkt-curated`, `test/golden/inputs/tickets/core` and
  `test/golden/inputs/realworld`. `test/architecture/vector-cache-inputs.fitness.test.ts` counts every literal that
  starts `test/`, so the program declares `test/golden/inputs`.
- **Impact**: An edit anywhere under `test/golden/inputs/` colds `LayeredFrameworkVectors` (and the Compound, Labels
  and Loops recorders, which hold a bare `"test/golden/inputs/"` prefix). Narrowing them means narrowing the literal
  in the recorder first.
- **Confidence**: High

## Observation: a 60 s vitest timeout under external load is not a regression

- **Context**: T3, first `npm run coverage` while WebStorm used about 540% CPU (load average up to 119).
- **Finding**: `src/alg/spore/ElkGraphImporter.test.ts` and `SporeLayoutVectors.test.ts` failed on
  `full/overlap/chain2000/default` with "Test timed out in 60000ms"; alone they passed in 9 s, and the rerun of the
  whole suite at load 10 was green.
- **Impact**: The chain2000 spore row is the suite's slowest; under heavy external load it is the first to time out.
  Rerun the file alone and then the suite after the load falls before diagnosing.
- **Confidence**: Medium (one occurrence)

## Observation: exact-string refusal assertions freeze the wording under AD-13

- **Context**: The review of this mission found the `vc_declared_inputs` refusal wording imprecise (`./tools` reported
  as "not a relative path in the package"; an indented marker reported as "no ... line").
- **Finding**: `test/vectors/vector-cache.test.ts` pins every refusal message with `toBe`, so a wording fix is an
  expected-value change, which AD-13 forbids without a ruling (R1 covers counts only). The review left the wording and
  asked the maintainer. Resolved 2026-12-11: the maintainer ruled the fix in; the messages now name the failed rule
  (decision journal, row "ruling: refusal wording").
- **Impact**: A tooling test that pins diagnostic prose freezes that prose for every later mission. Pin the reason
  class (a stable prefix or a code) where the wording is likely to improve, or settle the wording before the test lands.
- **Confidence**: High
