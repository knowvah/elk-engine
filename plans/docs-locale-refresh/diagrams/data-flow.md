<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one refresh (proposed)

```plantuml
@startuml
title docs-locale-refresh: order of the edits (proposed)
participant "executor" as X
participant "English sources" as EN
participant "23 architecture pages" as A
participant "23 java-foundations pages" as J
participant "i18n-hash.mjs" as H
participant "docs:i18n-status\nand locale check" as C
X -> EN : T1: #169, #200
note over EN : frozen from here on
X -> A : T2: #210, #169
X -> J : T3: #200
X -> C : spans and issue numbers equal?
C --> X : equal (et: 2 known extras)
X -> X : T4: read every hunk back
X -> H : hash of each English source set
H --> X : two values
X -> A : sourceHash
X -> J : sourceHash
X -> C : stale pages?
C --> X : 0 in every locale
@enduml
```
