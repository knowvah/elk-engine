<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the two tests and the three ranges

T1 and T2 share no file; run them one after the other, inline. T1's last `it` is red by design until batch 2 ends: its
failure list is batch 2's checklist. T2 ends green.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-ts-citation-test.md) | Shared walker, `repo-ts-citations` fitness test | inline | `test/helpers/repo-text-files.ts`, `test/architecture/tool-java-citations.fitness.test.ts`, `test/architecture/repo-ts-citations.fitness.test.ts` | — | [x] |
| [T2](T2-include-ranges.md) | Include-range site test, fixed ranges | inline | `docs-site/test/helpers/docs.ts`, `docs-site/test/include-ranges.test.ts`, `docs-site/guide/architecture.md` | — | [x] |

Commit each task on its own (`git -c commit.gpgsign=false commit`), T1 with its red `it` named in the message body.
