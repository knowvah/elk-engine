<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches (proposed)

```plantuml
@startuml
title replay-dump-fallbacks: helpers and their relations (proposed)
package "test/helpers" {
  [layered-framework-replay.ts\ndumpLGraph, encodeOpaque, JAVA_CLASS_TWINS] as FR
  [layered-site-replay-context.ts\nCtx.encode] as CTX
  [layered-order-replay-compare.ts] as ORD
  [layered-site-replay-dump.ts\n(outside elements only)] as PATCH
  [layered-compound-replay-dump.ts\ndumpTree, compareTree] as CMP
  [layered-compound-replay-mutation.test.ts\n(frozen)] as MUT
}
[59 former importers of the patch\n(56 tests, 3 helpers)] as IMP
[layered-*.json refs\n(frozen)] as REF

CTX --> FR : encodeOpaque
ORD --> FR : JAVA_CLASS_TWINS
PATCH --> FR : dumpLGraph
CMP --> PATCH : only importer left
MUT --> CMP : picks sites by { ref: 'x/…' }
IMP --> FR : dumpLGraph
REF --> FR : forms taken from
@enduml
```
