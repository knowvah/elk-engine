<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "tools/vectors" {
  [CoreJdkVectors.java\n(// Run: line)] as CJ #lightyellow
  [GuavaVectors.java\n(// Run: line)] as GJ #lightyellow
  [core-jdk-vectors.sh\n(header)] as CS #lightyellow
  [guava-vectors.sh\n(header)] as GS #lightyellow
  [vector-cache.sh] as VC
}
package "docs" {
  [translation-rules.md:72] as TR #lightyellow
  [architecture/elk-upgrade.md:358] as EU #lightyellow
  [architecture/core-engine.md § 7.6] as CE
}
package "test/golden/refs/java" {
  [awt, regex, character,\nregex-boundary, stream-sum] as R1
  [guava.json] as R2
}
CS --> CJ : runs with java (no flag)
GS --> GJ : runs with java -cp (no flag)
CJ --> R1 : writes (must stay cmp-identical)
GJ --> R2 : writes (must stay cmp-identical)
TR --> GS : names (new)
EU --> CS : describes
EU --> GS : describes
CE --> CS : already names
VC ..> CJ : digest covers the whole tree\n(goes cold once, D3)
note bottom of R1 : yellow = comment/prose edit\nno colour = read only
@enduml
```
