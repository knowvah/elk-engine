<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one gate run

```plantuml
@startuml
actor "developer or CI" as U
participant "run.sh" as R
participant "vitest --coverage" as V
database "coverage-summary.json" as S
participant "check.ts" as C
database "baseline.json" as B

U -> R : npm run coverage
R -> V : full suite
V -> S : json-summary
V --> R : exit code (tests, global 90%)
alt exit code not 0
  R -> R : classify(log)
  R --> U : that exit code
else exit code 0
  R -> C : summary, baseline
  C -> S : read
  C -> B : read and validate
  C --> R : failures: exit 1\nbad input: exit 2\nonly reports, or nothing: exit 0
  R --> U : check.ts exit code, log path
end
@enduml
```
