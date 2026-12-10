<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: who launches a recorder after the splits

```plantuml
@startuml
skinparam componentStyle rectangle
package "tools/vectors" {
  [<s>-vectors.sh] as script
  [vector-cache.sh\n(vc_run, vc_salt)] as cache
  [java-program.sh\n(jp_sources, jp_run)] as jp
  [<P>.java\nentry: header, main,\nelkCommit, SHA table,\nnested observable classes] as entry
  [<P>/<P><Section>.java\nhelper chain] as helpers
  [java-vectors.sh] as jv
}
package "tools/oracle" {
  [<x>-sweep.sh\n(run_program, compute_stamp)] as sweep
  [routing-sweep.sh\n+ LayeredRoutingSweep.java] as rsweep
}
package "tools/arm-search" {
  [instrument.sh run/probe] as arm
}
database "test/golden/refs/java" as refs
database "test/corpus/.<x>-sweep" as sweepdir

script --> cache : records refs via
script --> jp : --sweep/--dump/--plan-dump via
cache --> jp : launches via
sweep --> jp : launches and stamps via
rsweep --> jp : lists sources via
arm --> jp : launches split Order via
jv --> jp : launches JavaVectors via
jp --> entry : javac + java -cp
entry --|> helpers : extends (chain)
cache --> refs : writes (must stay byte-identical)
sweep --> sweepdir : writes results.jsonl (cmp before-side)
@enduml
```
