<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the property reads E1-E7

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-port-border-offset.md) | E1-E3, `alg.common` | inline | nodespacing (3 files), `CommonUnboxSources.ts`, 4 tests, the helper | — | [x] |
| [T2](T2-vertiflex-and-approximator.md) | E4-E7, `alg.vertiflex` and `core` | inline | 3 sources, 2 tests, the helper | T1 (helper) | [x] |
