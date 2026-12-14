<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the order of the work (proposed)

```plantuml
@startuml
title getting-started-locales: pages first, then the flip (proposed)
participant "executor" as X
participant "23 new pages" as P
participant "lint and page check" as C
participant "i18n.ts, modules,\nstatus script" as I
participant "46 pages that link" as L
participant "docs:build" as B
X -> P : T1-T3: write with sourceHash
X -> C : structure equal to English?
C --> X : 23 x equal
X -> P : T4: read back, correct
note over P, I : page still excluded, site green
X -> I : T5: labels, nav, drop the exclude
X -> L : T5: prefix 69 links
X -> C : links prefixed, keys complete?
C --> X : green
X -> B : T6: build
B -> I : assertLocaleComplete
B --> X : 23 complete locales
@enduml
```
