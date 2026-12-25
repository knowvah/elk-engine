<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "src (comments only)" {
  [java/util/Random, PriorityQueue] as JU
  [java/lang/JavaMath, StackDepth] as JL
  [InternalNodeModelUtils] as X
  [ChangeAwareArrayList] as N
  [grandom generators] as G
  [layout entry points] as E
}
package "docs" {
  [conformance.md: port RangeErrors] as C <<new section>>
  [translation-rules.md: 6.7] as T <<one sentence>>
}
[range-error-sites.fitness.test.ts] as F <<new>>

G --> JU
E --> JU
E --> JL
F --> C : table keys
F --> JU : throw sites and @throws
F --> JL
F --> X
F --> N
T --> C : links
@enduml
```
