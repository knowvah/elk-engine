<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: baseline, docs and close

| ID                                | Description                                  | Agent  | Writes                                                | Depends On | Done |
| --------------------------------- | -------------------------------------------- | ------ | ----------------------------------------------------- | ---------- | ---- |
| [T5](T5-coverage-baseline.md)     | Take the four reached files off the baseline | inline | `tools/coverage-gate/baseline.json`                 | T1, T3     | [x]  |
| [T6](T6-docs.md)                  | Describe the rows as landed                  | inline | `docs/`, `tools/arm-search/` prose, `unreached.md` | T4, T5   | [x]  |
| [T7](T7-close-out.md)             | Gates, roadmap, notes, comment, squash       | inline | `plans/`, `.agent-notes/`, GitHub                 | T6         | [x]  |
