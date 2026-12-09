<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the switch

One task, one unit. The flag, the worker, the summary key, the report's refusal and the rule are tested together through
`executeSharded`.

| Task | Writes | Done when |
| ---- | ---- | ---- |
| [T1](T1-switch.md) | six `tools/corpus/*.ts` files, `test/helpers/ts-layout-worker-deps.ts`, new `it`s in three `test/corpus/` files | acceptance criteria met; typecheck, prettier and corpus complexity clean; affected-file run equal to the baseline plus the new tests |
