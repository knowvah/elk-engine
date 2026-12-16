<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how the two checks read the tree (proposed)

```plantuml
@startuml
title repo-ts-citations fitness test (proposed)
participant "test" as T
participant "collect\n(repo-text-files.ts)" as C
participant "file system" as FS
T -> C : .ts/.mjs under src, test, tools,\ndocs-site, scripts
C -> FS : walk (skip dot dirs, node_modules,\ndist, coverage, refs)
FS --> C : paths
C --> T : basename set
T -> C : files under docs, src, test, tools
C --> T : paths
T -> T : skip FIXTURE_FILES; blank the\n{#math-call-sites} section
T -> T : match name:digits / name#Ldigits,\nkeep names in the set
T --> T : hits must be []
@enduml
```

```plantuml
@startuml
title include-ranges site test (proposed)
participant "test" as T
participant "docs-site pages" as P
participant "included file" as I
participant "fence scan\n(docs.ts)" as F
T -> P : every .md (no dot dirs,\nnode_modules, test/)
P --> T : <!--@include: path{a,b}-->
T -> I : resolve against the page (@/ = docs-site)
I --> T : lines, or missing
T -> F : classify each line
F --> T : outside / delimiter / inside
T --> T : fail if missing, or a or b\nis a delimiter or inside
@enduml
```
