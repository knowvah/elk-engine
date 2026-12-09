<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "packages/elk-engine/tools" {
  [vectors/label-sizing-vectors.sh\n(:11 comment)] as LS #lightyellow
  [oracle/java-tests.sh] as JT
  [vectors/LabelSizingVectors.java] as LV
  [vectors/vector-cache.sh] as VC
}
package "docs/architecture" {
  [alg-layered.md:486] as AL #lightyellow
  [elk-upgrade.md § 7.2] as EU
}
database "test/golden/refs/java" {
  [label-sizing.json\nlayered-label-metrics.json] as R
}
database "elk-oracle/sweep/label-sizing" {
  [label-sizing-corpus.json] as SW
}
LS --> JT : shares classpath build\n(2 of its 13 test bundles)
LS --> LV : runs (java -cp)
LV --> R : writes (must stay cmp-identical)
LV --> SW : corpus mode (cmp only, never written)
AL --> JT : describes classpath
EU --> LS : names the modes
VC ..> LS : digest covers tree\n(cold once, D3)
note bottom of R : yellow = comment/prose edit\nno colour = read only
@enduml
```
