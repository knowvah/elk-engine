<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: `Int32.abs` with JVM vectors

One task: the vectors first (AD-9, AD-13), then the shim. After this batch every later task can call `Int32.abs`.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T1](T1-int32-abs-shim.md) | `abs` rows in `JavaVectors.java` → `lang.json`; `Int32.abs`; replay | inline | `tools/vectors/JavaVectors.java`, `test/golden/refs/java/lang.json`, `src/java/lang/Int32{,.test}.ts` | — | [x] |
