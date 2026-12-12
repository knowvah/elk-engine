<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: docs, the runbook line, gates 1-6

## Context

[D5](../decisions.md#d5). The cold run (T4) must see the final bytes of every salted file, so the header edit to
`vector-cache.sh` and every review fix happen here, before T4.

## Write-set

- `packages/elk-engine/tools/vectors/vector-cache.sh` (header comment `:3-34` only)
- `packages/elk-engine/tools/oracle/README.md` (after `:40-42`)
- `docs/architecture/grandom.md`, `docs/architecture/elk-json-text.md`, `docs/architecture/alg-common.md`,
  `docs/architecture/core-engine.md`, `docs/architecture/elk-upgrade.md` (the lines D5 names)
- `packages/elk-engine/tools/codeql/accepted.json` (only for an accepted finding, journaled)
- `plans/vector-cache-key/decision-journal.md` (append)

## Read-set

The D5 line ranges. `docs/conformance.md:466-473` (read only; it stays).

## Steps

1. Rewrite the header of `vector-cache.sh` so it describes D1's salt and D2's marker and digest, including the
   refusal and the row programs' exemption.
2. Add the runbook line to `tools/oracle/README.md` (D5 wording, maintainer's terms).
3. Edit the five docs per D5. Then run the D5 grep and fix any other present-tense claim. Run
   `npx prettier --write` on the touched markdown, then `npx vitest run test/docs` from `packages/elk-engine/`.
4. Self-review the whole diff against D1-D3 before freezing the tree. Is any salt part dropped besides `builtAt`? Does
   any path escape the fail-closed rule? Is any new function over the complexity limits? Fix findings now: after this
   step, an edit to a salted file means rerunning T4.
5. Run queue gates 1-6 (README "Quality gates"), detached where long, and journal each with numbers: test counts
   (R1: the new tests raise the file and test counts; journal old → new), the four coverage percentages, the typedoc
   warning count against 200, the CodeQL result.
6. Journal `git rev-parse HEAD` as the frozen tree. Commit (temporary): `docs(vectors): describe the per-program
   vector cache key`.

## Acceptance criteria

- Given `tools/oracle/README.md`, then it says that adopting a bundle for recorders costs a cold run of every recorder,
  and that a `--record-only` with unchanged jars keeps the cache warm.
- Given the D5 grep, when rerun, then no present-tense line describes the whole-tree digest or a `builtAt`-sensitive
  salt.
- Given gates 1-6, then all are green and journaled with their numbers.

## Observability

N/A: docs.

## Rollback

Reversible: revert the commit.
