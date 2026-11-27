<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: rewrites

Three tasks with disjoint write sets and no dependency between them; the orchestrator runs them in order, one temporary
commit each.

| Task | Writes | Done when |
| ---- | ---- | ---- |
| [T1](T1-src-and-docs.md) | five `src/alg/layered` production files (comments), `docs/architecture/alg-layered*.md` | sites A1-A4, B12, C1, C2, C18 journaled; typecheck and prettier green |
| [T2](T2-tests-and-helpers.md) | the test files and `test/helpers/` files of sites.md (comments) | sites B1-B11, B13, B14, C3-C17 journaled; the touched suites pass with unchanged counts |
| [T3](T3-recorder-comment.md) | `tools/vectors/LayeredOrderVectors.java:26-27` | site A5 journaled; cold rerun `cmp`-equal to the committed ref |
