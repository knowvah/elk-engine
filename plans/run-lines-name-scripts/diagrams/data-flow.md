<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the proof

```plantuml
@startuml
actor Executor
participant "core-jdk-vectors.sh\nguava-vectors.sh" as S
participant "JDK 21.0.1\n(single-file launcher)" as J
database "$TMPDIR/<fresh>" as T
database "test/golden/refs/java" as R

== T1: unedited tree ==
Executor -> S : run into fresh T
S -> J : java [-cp guava] Recorder.java T
J -> T : six .json files
Executor -> T : cmp each file
T --> R : cmp (all identical, or stop 2)

== T2: edited tree (comments only) ==
Executor -> S : run into a new fresh T (twice)
S -> J : the same commands
J -> T : six .json files
Executor -> T : cmp each file
T --> R : cmp (all identical, or D4: revert, needs-ruling)
note over R : never rewritten (AD-13)
@enduml
```
