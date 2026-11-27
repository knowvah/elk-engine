<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission reads and writes

```plantuml
@startuml
package "Java at the pin (read only)" {
  [ForsterConstraintResolver.java\n:239 :240 :260 :265 :309 :323] as FJ
  [alg.layered boxed reads\n(D4 search)] as LJ
}
package "Oracle (read only)" {
  [oracle jars 8bca22f4\n+ throwaway probe] as P
}
package "Shim (unchanged)" {
  [src/java/lang/Unbox.ts] as U
}
package "Port (modified)" {
  [ForsterConstraintResolver.ts:301] as F
  [≤ 6 alg.layered sources\n(T2 fixes)] as L
}
package "Tests (additive)" {
  [ForsterConstraintResolver.test.ts] as FT
  [colocated tests of T2 fixes] as LT
}
package "Records" {
  [unboxing-audit.md (new)] as A
  [follow-up audit issue] as I
}
FJ --> F : :240 ported from
LJ --> A : sites classified
A --> L : diverges, ≤ 6 fixed
A --> I : unfixed rows, other bundles,\ndrafted rule
F --> U : unboxDouble
L --> U : unbox*
P --> FT : NPE message, AssertionError
P --> LT : NPE messages
FT --> F : withAssertions / assertionErrorOf
LT --> L : tests
@enduml
```
