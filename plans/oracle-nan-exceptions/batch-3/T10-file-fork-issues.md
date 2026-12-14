<!-- SPDX-License-Identifier: EPL-2.0 -->

# T10: file the fork issues

## Context

Ruling R2 with [D1](../decisions.md#d1) to [D3](../decisions.md#d3): one `knowvah/elk` issue per unreported mechanism, with
`queue:ready`, to the fork-issue standard. A fix session starts from the issue alone, so it must stand on its own.

## Task

1. Read all mechanism files together. Merge those with one origin. Split one that has two.
2. For each group decide by D2's table: nothing, a comment on an existing fork issue, or a new issue. Search both
   repositories again just before filing, in all states.
3. Write each draft into its mechanism file under `## Fork issue`. Use the form of knowvah/elk#44 and #29: the
   `**Branch:**` line with `fix/<slug>`, the ELK shas, "Found by" with the journal link, the defect with its lines, the `.elkt` and
   the command, what was checked, what was not checked, the reports found (with how this one differs), a suggested direction
   labelled "not tried".
4. File with `gh issue create --repo knowvah/elk --label queue:ready --title … --body-file …`. Plain references such as
   `eclipse-elk/elk#542` leave a backlink on the upstream issue; knowvah/elk#29 and #44 do the same, so that is accepted. No
   bare `@name`.
5. Record each number in its file and in the journal.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/*.md`, the journal; issues and comments on `knowvah/elk` only.

## Read-set

`mechanisms/*.md`; `measurement.md`; knowvah/elk#29 and #44 (form); `decisions.md#d2`.

## Interface output

Journal rows `{ mechanism, action: none | comment | filed, issue, reason }`. Consumed by T11.

## Acceptance criteria

- Given a mechanism that upstream or the fork already covers, when T10 ends, then no new issue exists for it and the journal
  names the covering report.
- Given an unreported mechanism, then one open `knowvah/elk` issue has `queue:ready`, a `Branch` line, a repro that was run from
  the issue's own text, and a "Not checked" section.
- Given a mechanism without a traced origin, then nothing is filed with `queue:ready` for it (stop 6).

## Quality bar

- Copy each repro out of the filed issue and run it once with `tools/oracle/run.sh`.
- One commit: `docs(plans): file the fork issues of the oracle defects`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** a wrong issue is closed with a comment; the rest is prose.
