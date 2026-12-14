<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: where the throws surface

Order of the processors involved. Solid notes are traced (#128 or planning's stacks), "?" marks a hypothesis to test.

```plantuml
@startuml
participant "layering\n(phase 2)" as P2
participant "wrapping\n(BreakingPointInserter,\nSingleEdgeGraphWrapper)" as Wrap
participant "crossing min.\n(phase 3)" as P3
participant "BK placement\n(phase 4)" as P4
participant "routing\n(phase 5)" as P5
participant "joiners, removers,\nspline calculator" as Post
participant "post-compaction" as Comp
participant "components\ncompaction" as CC

P2 -> Wrap : cut positions
note right : M6, M7 ? hidden FIRST/LAST_SEPARATE nodes\nM5 cut beside a label dummy
Wrap -> P3 : M7 ? empty breaking point layer
Wrap -> P4 : M8 ? no spacing for BREAKING_POINT and another type
P4 -> P5
P5 -> Post : M6 dummy without an edge; M9 ? segment keeps a removed node
P5 -> Comp : M1 infinite spacing (knowvah/elk#29)
note right : M3 two boxes with one x-centre\nM4 ? edge to a node without a CNode
Comp -> CC : M2 ? equal centres or cyclic constraints
@enduml
```
