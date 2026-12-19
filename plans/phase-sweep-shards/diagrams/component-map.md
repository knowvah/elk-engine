<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "test/corpus/phase-sweep-1 … -4.test.ts" as F <<new>>
component "test/helpers/layered-phase-sweep-shard.ts" as H <<new>>
component "layered-phase-sweep-shard.test.ts" as U <<new>>
component "test/helpers/layered-phase-sweep.ts\nreadSweep, phaseHash, sweepRow" as P
component "layered-phase-replay-*.ts" as R
database ".phase-sweep/results.jsonl" as D
F --> H : describePhaseSweepShard(n)
U --> H : selectCases, shardCases
U ..> F : one file per shard
H --> P
H --> R
P --> D
@enduml
```
