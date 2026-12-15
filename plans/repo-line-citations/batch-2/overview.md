<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: a name at every site

Needs T1 (its failure list is the checklist). The three tasks write disjoint files; run them inline, one after the
other. After T5, T1's tree check is green.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-docs-architecture.md) | `docs/architecture/` prose | inline | 11 files of T3's table | T1 | [x] |
| [T4](T4-conformance.md) | `docs/conformance.md`, one `translation-rules.md` site | inline | `docs/conformance.md`, `docs/translation-rules.md` | T1 | [x] |
| [T5](T5-package-files.md) | Package comments and prose fields; recorder rerun | inline | 12 files of T5's table | T1 | [x] |

**Method for every site** ([D1](../decisions.md#d1)): find the construct the citation meant. Right today: read the
cited line. Stale: `git blame -L <line>,<line> <citing file>`, then `git show <sha>:<cited file> | sed -n '<n>p'`; #222's
"Now" column has it for its 14. Write the name (method, constant, test title, arm with its method, section), keep the
sentence true, drop the line. A bare `:<n>` in the same sentence or table that means the same TypeScript file goes too;
one that means the pinned ELK Java stays.

Each task ends with `npx vitest run test/architecture/repo-ts-citations.fitness.test.ts` (its files gone from the list)
and `npm run format:check`.
