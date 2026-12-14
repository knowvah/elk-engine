<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: from a candidate to evidence

```plantuml
@startuml
participant "withheld patch" as Patch
participant "recorder (JVM)" as Rec
participant "refs/java/*.json" as Ref
participant "vitest suites" as Tests
participant "compound-site-arms.mjs" as Arms
participant "coverage gate" as Gate

Patch -> Rec : T1, T3: ten inputs, copied
Rec -> Ref : oracle results, base rows unchanged
Ref -> Tests : replay at the AD-4 bar
Tests -> Tests : three id lists grow by ten ids
Ref -> Arms : T4: replay each row alone
Arms --> Tests : 17 arms taken, tables pinned to the sources
Tests -> Gate : T5: clean clone run
Gate --> Gate : four entries leave the baseline
@enduml
```
