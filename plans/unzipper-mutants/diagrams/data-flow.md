<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: unzipper-mutants

How a mutant gets its verdict (D2-D6). The worktree is never mutated; refs change only by the recorder.

```plantuml
@startuml
start
:T1: throw at process / shiftNode entry
in scratch copy, full suite once;
:kill suite = files failing with ALU-REACH;
:apply one mutant (exact-string, matches once);
:run kill suite (--reporter=json);
:restore and cmp;
if (a case fails?) then (yes)
  :killed;
  stop
else (no)
  if (D6 proof for every input?) then (yes)
    :equivalent (proof in mutants.md);
    stop
  else (no)
    :T2: design graph, check in scratch
    (TS pipeline, mutant vs original);
    :record site row on the oracle
    (labels recorder, cold + warm);
    :append-only proof vs base ref;
    :T3: anchored case + rerun;
    if (killed now?) then (yes)
      :killed;
    else (no)
      :open: needs-ruling (stop 6);
    endif
    stop
  endif
endif
@enduml
```
