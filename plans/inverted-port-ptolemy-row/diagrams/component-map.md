<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "packages/elk-engine/test/golden" {
  [inputs/order/realworld/ptolemy] as In
  [inputs/manifest.json] as Man
  [refs/java/layered-order.json] as Ref
  [algorithm-refs.test.ts] as Alg
}
package "packages/elk-engine/tools/vectors" {
  [LayeredOrderVectors.java] as Rec
  [layered-order-vectors.sh] as Sh
}
package "packages/elk-engine/src/alg/layered" {
  [InvertedPortProcessorTest.test.ts] as T
  [InvertedPortProcessor.test.ts] as P
  [LayeredOrderVectors.test.ts] as V
}
Sh --> Rec : runs on oracle jars
Rec --> In : reads (sha pinned)
Rec --> Ref : writes (regen)
Alg --> Man : checks inventory + sha
T --> Ref : reads ptolemy IPP rows
P --> Ref : reads pinned ROW_NAMES
V --> Ref : replays every row
@enduml
```
