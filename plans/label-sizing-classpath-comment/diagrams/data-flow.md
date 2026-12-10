<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the proof

```plantuml
@startuml
actor Executor
participant "label-sizing-vectors.sh" as S
participant "JDK 21.0.1\n(LabelSizingVectors.java)" as J
database "$TMPDIR/<fresh>" as T
database "refs/java +\noracle sweep file" as R

== T1: unedited tree ==
Executor -> S : default, --remeasure-awt, --corpus
S -> J : java -cp <oracle + 2 test bundles + THIRD_PARTY + junit>
J -> T : three .json files
Executor -> T : cmp each file
T --> R : identical, or stop 2

== T2: edited tree (comment only), twice ==
Executor -> S : the same three modes, new fresh T
S -> J : the same command line
J -> T : three .json files
Executor -> T : cmp each file
T --> R : identical, or D4 (diagnose, needs-ruling)
note over R : never rewritten (AD-13)
@enduml
```
