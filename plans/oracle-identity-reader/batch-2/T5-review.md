<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: review before the cold runs

## Context

A mistake found after batch 3 has begun costs up to 15 hours of machine time. One independent read now is cheap beside that, which is why this
task uses a subagent (a view not anchored on the author's) and the others do not.

## Task

1. Give `code-reviewer` the diff `git diff <base>`, [decisions.md](../decisions.md) and the ticket's acceptance list, wrapped as data
   (random-id tag). Ask it to verify, read-only and running no recorder or sweep:
   - a failed read never yields an empty part in a salt or a stamp unnoticed;
   - no script calls a reader function before it is defined, also under bash 3.2 and `set -euo pipefail`;
   - the framing of `vc_salt` is unchanged, and the reader's bytes reach both the whole and the row key;
   - each script changed only what T3 lists, and executable bits are unchanged.
   End the prompt with: "Return only findings, one per line, as `file:line — defect — evidence`. No preamble, no summary."
2. Check each finding against the source. Fix the real ones, rerun T2's and T3's tests, and journal the rest with the reason.
3. Journal that the salted files are now final: `shasum -a 256` of the reader, `vector-cache.sh` and `java-program.sh`.

## Write-set

The files of T2-T4, for fixes only; the journal.

## Read-set

The diff.

## Interface contracts

Output for batch 3: the salted files are final.

## Acceptance criteria

- Given the findings, when T5 closes, then each is fixed or journaled with a reason.
- Given the package tests of T2 and T3, when they run after the last fix, then they pass.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: nothing is written outside T2-T4's files.
