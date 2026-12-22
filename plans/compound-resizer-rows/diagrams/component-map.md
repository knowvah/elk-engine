<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map (proposed)

```plantuml
@startuml
[LayeredCompoundVectorsFamilies.java\nEVIDENCE_MODEL_ROWS: 2 new graphs] as F
file "layered-compound.json\n567 to 585 rows" as J
[LayeredCompoundVectors.test.ts\nunchanged] as V
[LayeredCompoundTwins.test.ts\nunchanged] as W
[CompoundGraphPreprocessorSections.test.ts\n11 to 14 stops] as S
[layered-compound-replay-ref.test.ts\nlevel and map checks] as R

F --> J : records, by script
J --> V : replays every row at AD-4
J --> W : reruns with one iteration reversed
J --> S : lists the preprocessor stops
J --> R : checks the recorded trees
@enduml
```
