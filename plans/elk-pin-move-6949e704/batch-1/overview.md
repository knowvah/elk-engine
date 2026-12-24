<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the "before" side, and the JUnit ports beside it

T1 waits hours on the `elkj` sweep; T2 is text work that needs no oracle. T2 must not touch `tools/` (D3).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-before-side.md) | Preconditions; save the old oracle's outputs and JUnit counts to `$B` | inline | `$B` | — | [x] |
| [T2](T2-junit-ports.md) | Port the 19 changed JUnit files | inline or typescript-pro | new and extended `*Test.test.ts` | — | [x] |
