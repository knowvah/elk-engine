<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: file item 1 on the fork

## Context

Ruling R2 with [D1](../decisions.md#d1). A fix session starts from the issue alone, so it must stand on its own.

## Task

1. If T2 says it is not a bug, file nothing: write the reason into `diagnosis.md` and go on.
2. Run the repro with the classes upstream `master` changed ([D7](../decisions.md#d7)).
3. Search `eclipse-elk/elk` and `knowvah/elk` again, in all states. Comment on a fork issue that already covers it instead of filing.
4. Write the text into `diagnosis.md` under `## Fork issue`. Use the form of knowvah/elk#54: the `**Branch:**` line with `fix/<slug>`, the ELK shas, "Found by"
   with the journal row, the defect with its lines, the `.elkt` and the command, the history, what was checked, what was not checked, and the suggested
   direction with what T2 tried.
5. File with `gh issue create --repo knowvah/elk --label queue:ready --title … --body-file …`. No bare `@name`.
6. Copy the repro out of the filed issue and run it once with `packages/elk-engine/tools/oracle/run.sh`.

## Write-set

`plans/unzip-in-layer-edges/diagnosis.md`, the journal; issues on `knowvah/elk` only.

## Read-set

`diagnosis.md`; `components-nan.md`; knowvah/elk#54 (form); `decisions.md#d5`, `#d7`.

## Interface output

Journal row `{ item, action: none | comment | filed, issue, reason }`. Consumed by T6.

## Acceptance criteria

- Given the filed issue, then it has `queue:ready`, a `Branch` line, a repro that was run from its own text, and a "Not checked" section.
- Given the detour of D3 has the same origin, then the issue names both symptoms and says that a null check in the router does not fix it.
- Given a mechanism without a traced origin, then nothing is filed with `queue:ready` (stop 6).

## Quality bar

- One commit: `docs(plans): file the fork issue of the unzipping defect`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** a wrong issue is closed with a comment; the rest is prose.
