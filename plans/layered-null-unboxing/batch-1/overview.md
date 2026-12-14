<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: #189 and the direct-call rows

T1 creates the constants T2 uses. One commit each.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-issue-189.md) | B8, B9, B22 with the fixtures of ruling 1 | inline | `LayeredUnboxSources.ts`, three sources, four tests, `LayeredNullUnboxing.test.ts` | — | [x] |
| [T2](T2-direct-call-rows.md) | B2-B7, B10, B28, B29 | inline | eight sources and their tests | T1 | [x] |
