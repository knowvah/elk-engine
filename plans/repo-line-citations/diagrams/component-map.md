<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: line references and their checks (proposed)

```plantuml
@startuml
title repo-line-citations: references into repository files and what checks them (proposed)
package "cited files" {
  [repo .ts / .mjs] as S
  [tools/**/*.java] as J
  [docs/architecture/overview.md\ncomponent-map.md] as O
}
package "citing text" {
  [comments and prose] as P
  [Math call-site table] as M
  [stack-frame fixtures] as F
  [docs-site wrapper page] as W
}
[repo-ts-citations test (new)] as T1
[tool-java-citations test] as T0
[math-call-sites test] as T3
[include-ranges test (new)] as T2
[test/helpers/repo-text-files.ts\n(collect, moved)] as H
P --> S : name, no line
P --> J : name, no line
M --> S : checked line
F --> S : made-up frames
W --> O : line range
T1 --> P : rejects a line
T1 ..> M : exempt
T1 ..> F : exempt
T0 --> P : rejects a line
T3 --> M : checks the line
T2 --> W : range outside fences
T1 --> H : walks with
T0 --> H : walks with
@enduml
```
