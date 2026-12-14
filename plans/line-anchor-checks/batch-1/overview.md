<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the arm tables

T1 writes the helper T2 uses. One commit each.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-compound-arm-table.md) | AST arm check; the compound site table (#157) | inline | `source-arms.ts`, `source-arms.test.ts`, `LayeredCompoundSites.test.ts`, `layered-compound-site-arms.json`, `alg-layered-compound.md` | — | [x] |
| [T2](T2-arm-search-table.md) | `arms.json` under the same check; arm 24; the audit | inline | `arm-search-arms.fitness.test.ts`, `tools/arm-search/**` (four files), `docs/conformance.md:1888` | T1 | [x] |
