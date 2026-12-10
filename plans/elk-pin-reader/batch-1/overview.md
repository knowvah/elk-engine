<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the module and the tools

One task. It must land as one unit: moving `readPinnedCommit` out of `tools/bundle-deps.ts` breaks its three importers
until they switch.

| Task | Writes | Done when |
| ---- | ---- | ---- |
| [T1](T1-module-and-tools.md) | `tools/elk-pin.ts` (new), the six tools, the three `readPinnedCommit` importers, maybe one ADR line | rows A1-A7 and C1 journaled; typecheck and prettier green; the affected-file run equal to baseline |
