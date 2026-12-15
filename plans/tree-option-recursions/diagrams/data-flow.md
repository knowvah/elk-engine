<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one configuration from probe to evidence

```plantuml
@startuml
actor Orchestrator as O
participant "gen.mts" as G
participant "Oracle\n(run.sh, warm ladder)" as J
participant "Base port\n(caa9e037, --stack-size=7000)" as B
participant "Track subagent" as T
participant "Converted port\n(default stack)" as C

O -> G : config, shape, depth
G --> O : in/<config>-<depth>.json
O -> J : ladder 2k..10k (two JVMs)
J --> O : D_oracle, oracle output
O -> B : probe at D_oracle (default stack)
B --> O : ok | overflow frame
O -> B : D5 reference (raised stack)
B --> O : ref/<config>.json + shasum
O -> T : task file, D_oracle, frames
loop until every config of the track is ok
  T -> T : twin test first (red deep case)
  T -> C : convert site, probe
  C --> T : ok | next frame
end
T --> O : site table, probes, jitless
O -> C : final run at D_oracle
C --> O : output
O -> O : compare.mts vs oracle (1e-6)\ncmp vs D5 reference
@enduml
```

```plantuml
@startuml
title BasicProgressMonitor.internalWorked: why NodeOrderer reaches it (D8)
participant "level d monitor" as Md
participant "level d-1 monitor" as Mp
participant "root monitor" as Mr
Md -> Md : done(): completedWork < totalWork
Md -> Md : internalWorked(1): doWorked
Md -> Mp : internalWorked(1/1 * currentChildWork=1)
Mp -> Mp : doWorked
Mp -> Mr : ... d frames up (recursive before T5; loop after)
@enduml
```
