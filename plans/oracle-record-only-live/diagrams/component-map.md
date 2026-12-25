<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "IDE / Java language server" as I
folder "elk-oracle worktree" {
  artifact "tracked .project files" as P
  artifact "oracle-build.json" as M <<new builtAt>>
  database "vector-cache/" as C <<one entry added>>
}
component "build.sh" as B
component "vector-cache.sh" as V
component "12 *-sweep.sh stamps" as S <<follow-up>>
artifact "tools/oracle/README.md" as R <<one paragraph>>
I --> P : rewrites
B --> P : refuses when dirty (exit 2)
B --> M : writes
V --> M : reads without builtAt
V --> C
S --> M : reads whole
R ..> I : warns about
@enduml
```
