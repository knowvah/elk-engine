<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2a: the compaction throws and the cuts at labels

Each task writes one mechanism file. The tasks do not depend on each other; run them in sequence (one machine, one harness).

| ID                              | Description                          | Agent  | Writes                              | Depends On | Done |
| ------------------------------- | ------------------------------------ | ------ | ----------------------------------- | ---------- | ---- |
| [T3](T3-self-loop-hitboxes.md)  | M3: "Invalid hitboxes", self loops   | inline | `mechanisms/M3-….md`                | T1         | [x]  |
| [T4](T4-comment-boxes.md)       | M4: NPE on comment boxes             | inline | `mechanisms/M4-….md`                | T1         | [x]  |
| [T5](T5-label-cuts.md)          | M5: cuts at label dummies            | inline | `mechanisms/M5-….md`                | T1         | [x]  |
