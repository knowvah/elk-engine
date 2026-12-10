<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: elk-pin-reader

How the pin reaches a caller after the mission. Before it, each caller ran the same `readFileSync(…).trim()` on its
own copy of the path; the bytes read are identical, so every comparison and stamp keeps its value (D3).

```plantuml
@startuml
participant "caller\n(tool or test)" as C
participant "tools/elk-pin.ts" as M
participant "node:fs" as FS
database "<root>/tools/oracle/ELK_COMMIT" as F
C -> M : readPinnedCommit(root)
M -> FS : readFileSync(join(root, PINNED_COMMIT_RELATIVE), 'utf8')
FS -> F : read
F --> FS : "8bca22f4…\\n"
FS --> M : text
M --> C : text.trim()
C -> C : compare with a stamp (tests)\nor stamp output (tools)
@enduml
```
