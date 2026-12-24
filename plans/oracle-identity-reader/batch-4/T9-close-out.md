<!-- SPDX-License-Identifier: EPL-2.0 -->

# T9: gates, records, squash

## Task

1. Run gates 1-6 of the README and gate 7, and journal each result with its counts. If a gate needs an edit of `vector-cache.sh`, the reader or a
   recorder or sweep script, batch 3's evidence for the files it colds is void: rerun those parts, and journal which.
2. Append `## Revision <date> (oracle-identity-reader)` to `plans/roadmap.md` (never edit an earlier line): what moved into the one file; a
   record-only run keeps the sweeps fresh, with the evidence; why the salt covers the reader in `vc_run` (D3); the one-time cold cost and
   its measured hours; what is still copied (`oracle_field`, `newest_jar`, `build_classpath`) and #215; what was filed; the gates.
3. Write `.agent-notes/oracle-identity-reader.md` if something novel came up.
4. Mark the batch tables, add a "Mission summary" to the README, and squash as its "Landing" section says.
5. Comment on #260: what landed, the commit's subject, the evidence for both acceptance points, and that #199 and #257 are covered. Do not
   close anything and do not change labels.

## Write-set

`plans/roadmap.md` (append), `plans/oracle-identity-reader/`, `.agent-notes/oracle-identity-reader.md`.

## Read-set

The journal; the last three revisions of `plans/roadmap.md` for the form.

## Interface contracts

None.

## Acceptance criteria

- Given the squashed commit, when `git log <base>..HEAD` runs, then it lists one commit whose footer has `Refs: #260` and `Subsumes: #199 #257`.
- Given `git diff <base> -- packages/elk-engine/test`, when it is read, then it shows two new test files and no edit of an existing one.
- Given gate 7, when it runs, then it prints nothing and exits 0.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit; the caches then go cold once more.
