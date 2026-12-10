<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches (proposed)

```plantuml
@startuml
title vector-cache-key: components and their relations
package "tools/vectors" {
  [28 *-vectors.sh scripts] as S
  [vector-cache.sh] as VC
  [java-program.sh] as JP
  [42 whole-program entries\n(+ marker, T2)] as P
  [2 row programs\n(ElkjRoundTrip, ElkjWrite)] as R
  [scenario dirs / *-cases.txt] as D
}
package "test" {
  [test/golden/inputs/**\ntest/corpus/generated/*\ntest/corpus/elk?-curated/] as G
  [test/vectors/vector-cache.test.ts (T1)] as T1
  [test/architecture/\nvector-cache-inputs.fitness.test.ts (T2)] as T2
  [test/golden/refs/java (frozen)] as REF
}
database "$ELK_ORACLE_DIR" {
  [oracle-build.json] as OB
  [vector-cache/<ns>/<Program>/<salt>/<inputs>] as C
}
[tools/oracle/build.sh --record-only] as B

S --> VC : sources, calls vc_run
VC --> JP : jp_run starts each program
VC --> P : reads marker (D2)
VC --> D : digests declared paths
VC --> G : digests declared paths
VC --> OB : salts minus builtAt (D1)
VC --> C : reads / writes entries
B --> OB : rewrites builtAt only
P --> REF : cold run must reproduce
T1 --> VC : drives vc_run with a stub java
T2 --> P : checks marker covers literals
@enduml
```
