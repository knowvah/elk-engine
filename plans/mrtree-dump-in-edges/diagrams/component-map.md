<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: who writes and reads the dump

```plantuml
@startuml
[MrTreeVectors.java] as R
file "mrtree.json\nmrtree-extra.json\nmrtree-extra2.json" as J
package "test/helpers" {
  [mrtree-replay-rows] as W
  [mrtree-replay-dump] as D
  [mrtree-replay-state] as S
  [mrtree-processor-replay] as P
  [mrtree-replay-run] as N
}
[isolated replays\n(EdgeRouter, ComponentsProcessor, ...)] as I
[MrTreeVectors.test.ts\n(whole pipeline)] as V

R --> J : in, direction (T1)
J --> W : typed and checked (T1)
W --> D : dump, compare (T1), rebuild (T2)
D --> S : restore deleted (T1)
S --> P
P --> I : 0 refused (T2)
D --> N
N --> V : both facts compared (T1)
@enduml
```
