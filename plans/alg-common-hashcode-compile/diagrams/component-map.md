<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "tools/vectors" {
  [AlgCommonVectors.java\n:363 for header + comment] as AC #lightyellow
  [alg-common-vectors.sh\n(untouched, flag not pinned)] as S
  [vector-cache.sh\nvc_run / vc_inputs_digest] as VC
}
package "~/git/knowvah/elk-oracle" {
  [oracle jars @ 8bca22f4\n+ patches 0001-0004] as O
  [vector-cache/alg-common] as CACHE
}
package "test/golden/refs/java" {
  [alg-common.json] as R
}
package "src/alg/common" {
  [Triangulation/Polyomino/\nOverlaps/Spore Vectors tests] as TS
}
S --> VC : calls vc_run
VC --> AC : runs via the source launcher
AC --> O : loads (classpath)
VC --> CACHE : new digest: cold once (D3)
AC --> R : writes (must stay cmp-identical)
TS --> R : replays (unchanged)
note bottom of R : yellow = edited\nno colour = read only
@enduml
```
