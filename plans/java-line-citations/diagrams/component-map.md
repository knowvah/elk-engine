<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: which citation is held by what (proposed)

```plantuml
@startuml
title java-line-citations: citations and their checks (proposed)
package "cited files" {
  [tools/**/*.java] as J
  [src/**/*.ts] as S
  [pinned ELK Java] as E
}
package "citing text" {
  [data tables with lines] as D
  [comments and prose\ninto tools Java] as P
  [comments and prose\ninto TypeScript] as Q
  [@see anchors] as A
}
[table tests (landed, #186)] as T1
[tool-java-citations test\n(new)] as T2
D --> S : line
P --> J : name
Q --> S : line, unchecked\n(audit issue)
A --> E : line (#196)
T1 --> D
T2 --> P : rejects a line
@enduml
```
