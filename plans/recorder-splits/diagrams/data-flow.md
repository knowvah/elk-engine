<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one split and its proof

```plantuml
@startuml
participant "Orchestrator" as O
participant "Subagent\n(optional)" as S
participant "Cutter / checker\n$TMPDIR/pm143/tool" as T
participant "javac" as J
participant "<s>-vectors.sh\n(cache off)" as R
participant "<x>-sweep.sh" as W
database "refs + before-sides" as B

O -> R : T1 control: empty dir, javac build
R -> B : cmp refs (equal → may split)
O -> W : T1 before-side at base (--force)
O -> S : task file + procedure
S -> T : cut plan
T -> J : compile loop (insert D2 strings at carets)
J --> T : clean
S -> T : move check vs base entry
T --> S : insert-only verdict + counts
S -> R : ref check
R -> B : cmp (equal)
S --> O : journal rows + changed files
O -> T : re-run move check (audit)
O -> O : commit task
O -> W : after-side (stamp moved)
W -> B : cmp results.jsonl, --dump files
@enduml
```
