<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the proof

```plantuml
@startuml
actor Executor
participant "alg-common-vectors.sh" as S
participant "JDK 21.0.1\n(source launcher: javac in the JVM)" as J
database "$TMPDIR/<fresh>" as T
database "test/golden/refs/java/alg-common.json" as R

== T1: unedited tree ==
Executor -> S : cache off, no flag
S -> J : java -cp <oracle + p2> AlgCommonVectors.java
J -> T : alg-common.json
T --> R : cmp (identical, or stop 2)
Executor -> S : cache off, JAVA_TOOL_OPTIONS hashCode=2
S -> J : the same command
J --> Executor : javac error at :363, exit 1 (or stop 2)

== T2: edited tree (explicit witness) ==
Executor -> S : (a) cache off, no flag
Executor -> S : (b) cache off, hashCode=2
Executor -> S : (c) cache on: recorded, then hit
S -> J : the same command each time
J -> T : alg-common.json, one per run
T --> R : cmp (all identical, or stop 4)
note over R : never rewritten (AD-13)
@enduml
```
