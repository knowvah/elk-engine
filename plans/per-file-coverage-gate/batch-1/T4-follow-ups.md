<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: file the follow-ups

## Task

1. Group the `needs-evidence` rows by what one mission would close together. Expect 6 to 10 groups; the issue names layered
   compaction `oned`, self-loop ordering, model-order cycle breaking and the N/S routing strategies. The compiler-generated
   enum methods are one construct, so one issue lists every file (queue rule: one issue per construct).
2. Before each: `gh issue list --state open --search "<file or class>"`. If an open issue has the same cause, comment the
   files and items there and use its number. Known neighbours: #163 (mrtree `EdgeRouter`), #149 (hull arm), #180 (xtext
   constructor), #219.
3. File each group with labels `follow-up` and `cause:evidence-gap`, never `queue:ready`. The body: the files with their four
   percentages, the uncovered items, where the expected values come from (oracle row, vector or Java line; AD-13), and that
   the entries leave `packages/elk-engine/tools/coverage-gate/baseline.json` when done. Link #146.
4. Write the numbers into the Follow-up column of `classification.md`, and journal them.

## Write-set

GitHub issues and comments; `plans/per-file-coverage-gate/classification.md`; the journal.

## Read-set

`classification.md`, D5, and the queue policy's "Before filing anything".

## Acceptance criteria

- Given a `needs-evidence` row, then its Follow-up cell holds the number of an open issue that names the file.
- Given any other row, then the cell is empty.

## Observability

N/A.

## Rollback

Outward-facing: a wrong issue is closed with a comment, never deleted.
