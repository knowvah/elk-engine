<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what this mission touches

```plantuml
@startuml
package "packages/elk-engine" {
  package "tools/coverage-gate" {
    [run.sh] as Run
    [check.ts] as Check
    [baseline.json] as Base
  }
  package "test/coverage-gate" {
    [check.test.ts, baseline.test.ts] as T1
    [run.test.ts] as T2
  }
  [src/ and tools/melk] as Src
}
[vitest.config.ts] as Conf
[ci.yml] as CI
cloud "GitHub follow-up issues" as Issues
CI --> Run : unchanged command
Run --> Conf
Run --> Check
Check --> Base
Base --> Issues : needs-evidence entries
T1 ..> Check
T1 ..> Base
T2 ..> Run
Conf ..> Src : measured, not edited
@enduml
```
