<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: docs, hand-back, gates and squash

## Task

1. `docs/conformance.md`, the item "An oracle throw the port reproduces, without a row" (`:1692-1696`): remove "inside a cycle" if T1 confirms that no cycle
   is needed, replace "`needs-ruling`" and link the fork issue.
2. `docs/architecture/alg-layered-labels.md`: one or two sentences on the unzipper and in-layer edges, with the fork issue. If
   `docs/architecture/alg-layered-loops.md` is the better place for item 2, add one row to its "Copied ELK oddities" table (components compaction, `NaN`,
   eclipse-elk/elk#1249). Both files are outside the translated pages; check with `npm run docs:i18n-status`.
3. Comment on #148: the answer to the maintainer's three questions for item 1 (the source, the pull requests that introduced it, what should happen), the
   fork issue, the result for item 2, the pin, and what was not checked. Short texts the maintainer can post on eclipse-elk/elk#1249, if T3 adds something.
   Leave labels and state of #148 alone.
4. Append `## Revision <date> (unzip-in-layer-edges)` to `plans/roadmap.md`. Write `.agent-notes/unzip-in-layer-edges.md` (novel facts only).
5. Run queue gates 1-7 ([README](../README.md#quality-gates)) and journal each result.
6. Mark the batches done, add the mission summary to the README, tag and squash ([README](../README.md#landing)).

## Write-set

`docs/conformance.md`, `docs/architecture/alg-layered-labels.md`, `docs/architecture/alg-layered-loops.md`, `plans/roadmap.md` (append),
`.agent-notes/unzip-in-layer-edges.md`, this brief; one comment on #148.

## Read-set

`docs/conformance.md:1680-1700`; `docs/architecture/alg-layered-loops.md` ("Copied ELK oddities"); the last revision of `plans/roadmap.md`; `diagnosis.md`;
`components-nan.md`; the journal.

## Interface input

T4's journal row, T3's result and T5's test.

## Acceptance criteria

- Given #148, when a reader opens the last comment, then each of the maintainer's questions has an answer with its evidence.
- Given `git diff --stat <base>`, then only `docs/`, `plans/`, `.agent-notes/` and `ComponentsCompactorAnchored.test.ts` changed.
- Given the branch, then exactly one new commit is on `<base>`, with `Refs: #148`, and the pre-squash tag exists.

## Quality bar

- Queue gates 1-7 green; results in the journal.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
