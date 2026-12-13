<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: documents

## Task

| Place                                                          | Change                                                                        |
| -------------------------------------------------------------- | ----------------------------------------------------------------------------- |
| `CONTRIBUTING.md`, the command block and the text below it     | `npm run coverage` also gates every file; what to do when a file fails; a new file never gets a baseline entry |
| `docs/conformance.md`, row "Tests and coverage" of "Every change" | the bar holds for the totals and for each file, except the entries of `baseline.json`, which may only rise or leave |
| `docs/architecture/overview.md`, row "Tests" of "Tech stack"   | name the per-file gate                                                        |
| `.github/workflows/ci.yml`, the comment above `npm run coverage` | one sentence on the per-file check; the step stays as it is                   |

Keep it short, in the style of the text around it. Do not edit `docs-site/` (D7) or `CLAUDE.md`. State no entry count in prose.

## Write-set

The four files above.

## Read-set

D3, D4, D5, D7; the header of `check.ts`.

## Acceptance criteria

- Given `npm run format:check`, then it passes. Given `npm run docs:i18n-status`, then it lists nothing.
- Given a contributor with a failing file, then `CONTRIBUTING.md` says where the expected values come from (AD-13) and that
  lowering a baseline value is not the fix.

## Observability

N/A.

## Rollback

Reversible: revert the commit.
