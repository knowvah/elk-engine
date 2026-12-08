<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: pre-move preparation (current layout)

Every task here runs in the **current** layout and leaves all gates green, so T5's move commit only moves files and
flips two helpers. Sequential, inline (shared `package.json`/vitest/tsconfig and `plans/`).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline.md) | Record tarball, dist hashes, gate results | inline | `plans/monorepo-layout/baseline/*` | — | [x] |
| [T2](T2-adr.md) | AD-18 ADR | inline | `plans/elk-engine-skeleton/decisions.md` (append) | T1 | [x] |
| [T3](T3-repo-root.md) | `REPO_ROOT`/`PACKAGE_ROOT` helpers; repoint every AD-15 default; fitness test | inline | `tools/lib/repo-root.sh`, `tools/repo-root.ts`, AD-15 sites in `tools/**` `test/**`, `test/architecture/repo-root.fitness.test.ts` | T2 | [ ] |
| [T4](T4-docs-tests.md) | Docs-site tests → `docs-site/test/` | inline | `docs-site/test/**`, `test/docs/*` (moved out), `test/helpers/docs.ts` (moved), `vitest.config.ts`, `tsconfig.json` | T3 | [ ] |
