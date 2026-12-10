<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the oracle identity through the sweep cache (proposed)

```plantuml
@startuml
participant "sweep.ts\n(executeSweep)" as W
database "oracle-build.json" as B
database "sweep/<elk>-<models>/\nsummary.json, results.jsonl" as C
participant "ts-layout-compare.ts\n(main)" as T
participant "parity-report.ts\n(buildReport)" as R
participant "sweep-oracle.ts" as S

W -> B : read
W -> S : oracleIdentityOf(text)
S --> W : {commit, patches}
alt commit != ELK_COMMIT pin
  W --> W : throw "run tools/oracle/build.sh" (exit 2)
else
  W -> C : write summary.json + oracle {commit, patches}
end

T -> B : read live identity
T -> S : assertSweepOracle(summary.json, live)
alt no oracle field or mismatch
  S --> T : throw "rerun tools/oracle/sweep.sh" (exit 2)
else match
  T -> C : read results.jsonl, run-a/*.json (unchanged)
end

R -> B : read live identity + patches
R -> S : assertSweepOracle(summary.json, live)
alt no oracle field or mismatch
  S --> R : throw "rerun tools/oracle/sweep.sh" (exit 2)
else match
  R -> C : read results.jsonl, summary.json (unchanged)
end
@enduml
```
