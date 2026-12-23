<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the entry and its package

T2 builds what T1 exports. Both run inline, one after the other.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-entry.md) | `src/graphviz.ts`, its table and its tests | inline | `src/graphviz*.ts`, `tsconfig.json`, `vitest.config.ts`, two fitness tests, TSDoc, `public-api.md` | — | [x] |
| [T2](T2-package.md) | Shared build, `exports`, packed-package test | inline | `package.json`, `tools/release/*`, `test/release/*` | T1 | [x] |
