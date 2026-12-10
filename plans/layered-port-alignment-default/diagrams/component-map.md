<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what this mission touches

```plantuml
@startuml
package "knowvah/elk-engine (chore/issue-queue)" {
  [plans/layered-port-alignment-default\nfork-issue.md + journal] as Plan
  [docs/conformance.md\ndocs/architecture/alg-layered-pipeline.md] as Docs
  [layered-pipeline.json\nscenarios/PortAlignment rows] as Ref
}
package "local, read only" {
  [~/git/knowvah/elk @ 8bca22f4] as Java
  [~/git/knowvah/elk-oracle] as Oracle
}
cloud "GitHub" {
  [knowvah/elk issue\n(queue:ready)] as Fork
  [knowvah/elk-engine#142] as Issue
}

Java --> Plan : history, reader proof (T1)
Oracle --> Plan : repro runs (T1)
Plan --> Fork : gh issue create (T2)
Fork --> Docs : cited as knowvah/elk#N (T3)
Plan --> Issue : comments (T2, T4)
Ref ..> Docs : already pins the behaviour (unchanged)
@enduml
```
