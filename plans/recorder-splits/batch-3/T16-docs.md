<!-- SPDX-License-Identifier: EPL-2.0 -->

# T16: docs and the follow-up (D5, D8)

## Write-set

- `docs/architecture/elk-upgrade.md` § 7.1 (the table and the "Multi-file recorders" paragraph)
- the per-algorithm docs that call a split recorder single-file, with a line count (planning grep
  `single-file` over `docs/architecture/*.md`): `alg-layered-compound.md:127`, `alg-layered-labels.md:53`,
  `alg-layered-pipeline.md:46`, `alg-layered-routing.md:189`, `alg-layered-placement.md:173`, `alg-layered.md:477`
  (order recorder), `alg-force-disco.md:138`, `alg-packing.md:148`; re-grep for any the splits made stale
- moved line citations: `alg-layered.md:351`, `alg-packing.md:408`, `test/helpers/layered-phase-replay-ops.ts:113`,
  `test/helpers/layered-phase-replay-rows.ts:161`, `test/helpers/layered-phase-replay-ops.test.ts:93`,
  `test/helpers/layered-phase-replay-rows.test.ts:112,121` (comments only; new `file:line` from the T8/T11 journal rows)
- `packages/elk-engine/tools/vectors/dot-vectors.sh` header (`:4` says the `Dot*Vectors` run as single-file programs;
  three are multi-file)
- GitHub: one `follow-up` issue

## Steps

1. Runbook § 7.1 (D8): the paragraph lists every multi-file program (`LayeredLoopsVectors`, `DotExportVectors`,
   `DotImportVectors`, `DotWriteVectors`, and each recorder split here) and each declined recorder with its reason;
   the table marks the multi-file scripts; the "check two things before splitting" bullet gains the traps this
   mission found (arm-search, routing's second program, the stack-frame prefix). Keep every `tools/…` path the
   runbook names existing (`test/docs/elk-upgrade-runbook.test.ts` `danglingPaths`).
2. Algorithm docs: "multi-file since #143 (entry plus N helpers in `tools/vectors/<P>/`)"; drop the stale line count
   or give the entry's count. Prose only, under `docs/` (never `plans/`).
3. Line citations: comment text only; no code or expectation in those test files changes.
4. Follow-up (D5): `gh issue list --state open --search "Dump Encoder layered recorders"` first; if none, `gh issue
   create --label follow-up --label cause:tooling` titled `cleanup: share one LGraph Dump and Encoder across the layered
   recorders` (or better), body: the ten copies (paths after the splits), "copies diverged by design" (#143's
   candidate paragraph), and "needs a diff of the ten copies first". Journal the number.
5. `npx prettier --check` on changed Markdown and TS; `npx vitest run test/docs test/helpers/layered-phase-replay-*`.
   Commit: `docs(vectors): name the multi-file recorders after the splits`.

## Acceptance criteria

- Given the runbook, when `test/docs` runs, then it passes, and § 7.1 names every multi-file program and every
  declined recorder.
- Given `grep -rn "single-file" docs/architecture`, then no hit describes a recorder this mission split.
- Given the moved citations, then each names a file and line that holds the cited code.
- Given the follow-up search, then exactly one open issue tracks the shared `Dump`.

## Observability

N/A. **Rollback:** Reversible (revert; close the follow-up issue if the mission is abandoned).
