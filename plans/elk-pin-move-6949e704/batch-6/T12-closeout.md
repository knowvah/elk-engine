<!-- SPDX-License-Identifier: EPL-2.0 -->

# T12: close-out

**Runbook:** §§ 12, 13. **Decisions:** D1, D4, D7, D8.

## Task

1. `git grep -n 8bca22f4 -- . ':!plans' ':!.agent-notes'`: change it where it names the current pin (`CLAUDE.md`, `NOTICE.md`,
   `docs/`, the translated `docs-site/*/guide/{overview,architecture}.md`, `tools/corpus/parity-report.ts`). Keep it where it is
   history or says which oracle a value came from; a value re-measured in this mission names the new pin.
2. Append an AD-2 amendment to `plans/elk-engine-skeleton/decisions.md` in the form of the 2026-11-18 one. Edit no earlier line.
3. `docs/conformance.md`: patch `0004` ends (the series table, "carried upstream patches", the parity prose); upstream typos,
   if the new `edgeEndTextureLength` text closes one; the behaviour notes of the changed areas. The rows of
   `docs/architecture/alg-layered-loops.md` that list fixed defects; `alg-layered-pipeline.md` (port alignment);
   `alg-layered-placement.md` and `docs/translation-rules.md` § 6.8 (D7); `alg-trees.md` (mrtree). Renumber Java line references.
4. `docs/architecture/elk-upgrade.md`: the "Last move" paragraph and the "Cold"/"Wall" columns. If D1's hazard (a moving
   `origin/master`) is not covered in § 2, add one sentence.
5. § 12 checks, among them `math-call-sites.json` with its Java lines read again, the branch-arm tables, and
   `compound-site-arms.mjs` for both tables.
6. Issues: comment on #248 (result, final assertion list), #235 (T11 step 7) and #209 (D8); the `follow-up` for the commits after
   `6949e704`.
7. Roadmap revision, `.agent-notes/elk-pin-move-6949e704.md`, a "Mission summary" section in this brief's README.
8. Queue gates 1-7, then the landing steps of the README. If D4.2 edits are still unanswered, stop 5 applies instead of the squash.

**Write-set:** `CLAUDE.md`, `NOTICE.md`, `docs/**`, `docs-site/**` (pin and mirrored references), `test/architecture/*.json` and arm
tables (line references), `tools/codeql/accepted.json` (only with a reason), `plans/**` (append), `.agent-notes/`.

## Acceptance criteria

- Given step 1's grep, when run again, then every hit is history or provenance.
- Given gates 1-7 and § 12, when each runs, then it is green and journaled.
- Given the squash, when `git rev-list --count <base>..HEAD` runs, then it prints 1, and the tag holds the per-task history.

## Observability / rollback

N/A: no new observable operations. Reversible.
