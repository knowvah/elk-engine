<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: the baseline, the wiring and the close-out

Sequential, inline, after batch 1.

| ID                         | Description                                        | Agent  | Writes                                                                                | Depends On | Done |
| -------------------------- | -------------------------------------------------- | ------ | ------------------------------------------------------------------------------------- | ---------- | ---- |
| [T5](T5-wire-gate.md)      | `baseline.json`, `run.sh`, the text reporter, tests | inline | `tools/coverage-gate/`, `vitest.config.ts`, `test/coverage-gate/`                     | T1, T4     | [x]  |
| [T6](T6-docs.md)           | The three documents and the CI comment             | inline | `CONTRIBUTING.md`, `docs/conformance.md`, `docs/architecture/overview.md`, `ci.yml`   | T5         | [x]  |
| [T7](T7-close-out.md)      | Gates, roadmap, notes, squash                      | inline | `plans/`, `.agent-notes/`                                                             | T6         | [x]  |
