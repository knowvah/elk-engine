<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: who reads the oracle's identity

```plantuml
@startuml
component "tools/lib/oracle-identity.sh\noracle_pin, oracle_manifest" as R <<new>>
database "tools/oracle/ELK_COMMIT" as P
database "../elk-oracle/oracle-build.json" as M
component "tools/vectors/vector-cache.sh" as C
component "29 cached *-vectors.sh" as V
component "8 other *-vectors.sh" as U
component "12 *-sweep.sh" as S
component "build.sh, java-tests.sh,\nsync-sources.sh, instrument.sh" as O

R --> P
R --> M : without builtAt
C --> R : sources; hashes it in vc_run (D3)
V --> C : sources
U --> R : pin
S --> R : manifest; 3 also the pin
O --> R : pin
@enduml
```
