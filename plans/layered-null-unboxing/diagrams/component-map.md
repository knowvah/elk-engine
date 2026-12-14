<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what uses the shim (proposed)

```plantuml
@startuml
title layered-null-unboxing: sites and shims (proposed)
[java/lang/Unbox.ts\n(unchanged)] as U
[java/lang/JavaInteger.ts\n(+ compareTo)] as I
[LayeredUnboxSources.ts\n(new)] as S
package "alg.layered" {
  [p3order, preserveorder\nB8 B9 B10 B22] as O
  [p1cycles\nB2-B7] as C
  [p4nodes\nB28 B29, BKCompactor] as N
  [graph, transform\nB43 B47] as G
  [partitioning\nB44 B45, the sort] as P
  [wrapping\nC7, 8 sites] as W
  [interactive visitor\nB38 B39] as V
}
S --> U : PROPERTY_RETURN_VALUE
O --> S : source text
C --> S : source text
N --> S : source text
G --> S : source text
P --> S : source text
P --> I : compareTo with null
W --> U : unboxInteger
V --> U : unboxInteger
@enduml
```
