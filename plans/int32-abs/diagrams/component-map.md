<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches (proposed)

```plantuml
@startuml
package "src/java/lang" {
  [Int32.ts] as I <<modified: + abs>>
}
package "src/alg/common/polyomino" {
  [Successor* (3 files)] as S <<modified>>
  [SuccessorVectors.test.ts] as ST <<new>>
}
package "src/alg/layered" {
  [BreakingPointInserter.ts] as B <<modified: absDiff>>
  [NetworkSimplexPlacerStraightEdges.ts] as N <<modified: length>>
  [LayeredLoopsSites.test.ts] as LT <<unchanged, replays new row>>
}
package "tools/vectors" {
  [JavaVectors.java] as JV <<modified>>
  [AlgCommonVectors.java] as AV <<modified>>
  [LayeredLoopsVectorsSites.java] as LV <<modified>>
}
package "test/golden/refs/java" {
  [lang.json] as L <<+10 rows>>
  [alg-common.json] as A <<+successors>>
  [layered-loops.json] as LL <<+1 sites row>>
}
[CubicSplineInterpolator.ts] as C <<unchanged: bounded index>>

S --> I : Int32.abs
B --> I : Int32.abs
N --> I : Int32.abs
JV --> L : records abs rows
AV --> A : records apply()
LV --> LL : records stop site
ST --> A : replays
LT --> LL : replays
@enduml
```
