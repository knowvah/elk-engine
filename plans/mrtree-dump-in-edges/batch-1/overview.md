<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the two facts

T1 adds both facts everywhere they are written, read and compared, and uses `direction`. The in lists are still rebuilt from the edge order, so
the 27 graphs stay refused and no count moves. T2 uses `in`, and the counts move with it. Each task leaves its own tests green.

| ID                           | Description                                                        | Agent  | Writes                                                        | Depends On | Done |
| ---------------------------- | ------------------------------------------------------------------ | ------ | ------------------------------------------------------------- | ---------- | ---- |
| [T1](T1-dump-both-facts.md)  | `in` and `direction` in the recorder, the refs and the twin dump   | inline | recorder, three refs, rows/dump/state helpers and their tests | —          | [x]  |
| [T2](T2-rebuild-in-lists.md) | Rebuild the in lists from `in`; lift the refusals and their counts | inline | dump/state helpers and tests, four test files under `src/`    | T1         | [x]  |
