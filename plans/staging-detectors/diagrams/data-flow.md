<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one row of a class test (proposed)

```plantuml
@startuml
title A recorded row, before and after
participant "class test" as T
participant "row loader" as L
participant "factories" as F
participant "IntermediateProcessorStrategy" as E

== before ==
T -> L : loadLoopsRowsIfPresent()
L --> T : rows, or [] when the ref is absent
T -> T : drop a row whose plan names a "staged" arm
T -> F : createProcessor(name)
F --> T : an injected class, else the enum's

== after ==
T -> L : loadLoopsRows()
L --> T : rows, or an error naming the recorder script
T -> F : createProcessor(name)
F -> E : valueOf(name).create()
E --> T : the wired class
@enduml
```
