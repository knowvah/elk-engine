<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
[MrTreeVectors.java\nextra2Plan] as R
file "mrtree-extra2.json\n3 -> 6 rows" as J
[MrTreeVectors.test.ts\n(whole pipeline, unchanged)] as V
[mrtree-replay-dump.test.ts\nREF_GRAPHS 54 -> 108] as D
[EdgeRouterSpecialEdges.ts\nEdgeRouterEndPoints.ts (unchanged)] as S
[alg-trees.md, conformance.md,\nunreached.md] as M

R --> J : three appended rows (T1)
J --> V : replayed stop by stop
J --> D : graph count (T1)
V --> S : both arms
J --> M : counts and claims (T2)
@enduml
```
