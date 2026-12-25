<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the prose that describes salt and stamps

## Task

1. `packages/elk-engine/tools/oracle/README.md`, the paragraph "The vector cache … salts": say that the sweep stamps leave out `builtAt`
   too, that both read it through `tools/lib/oracle-identity.sh`, and that a `--record-only` keeps the sweeps fresh.
2. `docs/architecture/grandom.md` ("Why `vector-cache.sh` must not be edited casually") and `docs/architecture/elk-json-text.md` (the
   "Cache" paragraph): add the new file to the salt list, and to the warning in the first.
3. `docs/architecture/elk-upgrade.md`: section 5's bullet "Every cached recorder is cold after a build …" and the bullet "The cache salt and
   every sweep's stamp cover …": the same rule now holds for the sweeps; name the new file. A text that says a rebuild alone makes the
   sweeps stale is out of date: `grep -rn -i 'stamp' docs/architecture docs/conformance.md` finds candidates.
4. `docs/architecture/{alg-layered,alg-common}.md` say "Never edit `tools/vectors/vector-cache.sh`": leave them, they are still true.
5. Agent notes: append one line "Superseded 2026-12 by oracle-identity-reader (#260): …" under the observations that are no longer true, in
   `oracle-record-only-live.md` (second one), `corpus-sweeps-asserts.md` (stamps go stale on every rebuild), `vector-cache-key.md` (the
   `vc_digest o:<path>` command) and `elk-pin-reader.md` (the inline shell reads). Delete nothing.

Never edit an earlier line under `plans/`.

## Write-set

`packages/elk-engine/tools/oracle/README.md`; `docs/architecture/{grandom,elk-json-text,elk-upgrade}.md`;
`.agent-notes/{oracle-record-only-live,corpus-sweeps-asserts,vector-cache-key,elk-pin-reader}.md`.

## Read-set

The named paragraphs; [decisions.md](../decisions.md) D1, D3, D4, D6.

## Interface contracts

None.

## Acceptance criteria

- Given the docs, when a reader asks what makes a sweep or a recorder record again, then they name the same manifest rule and the new file.
- Given `npm run format:check` (root) and `npx vitest run test/docs test/architecture` (package), when they run, then both pass.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
