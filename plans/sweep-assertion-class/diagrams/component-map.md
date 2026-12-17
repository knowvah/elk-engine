<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: sweep-assertion-class

```plantuml
@startuml
package "test/corpus" {
  [loops-sweep.test.ts] as L
  [compound-sweep.test.ts] as C
}
package "test/helpers" {
  [sweep-assertion-rule.ts] as H
  [sweep-assertion-rule.test.ts] as HT
}
package "src/java/lang" {
  [AssertionError.ts] as AE
  [DevAssert.ts] as DA
}
database ".loops-sweep / .compound-sweep (gitignored)" as Cache
L --> H : throwsVerdict calls
C --> H : throwsVerdict calls
HT --> H : unit-tests (runs in the gate)
H --> AE : instanceof
DA --> AE : throws
L --> Cache : reads results.jsonl
C --> Cache : reads results.jsonl
@enduml
```
