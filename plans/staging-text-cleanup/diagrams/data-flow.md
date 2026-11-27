<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: staging-text-cleanup

How each site moves from the grep to a verdict, and how the proofs gate the squash.

```plantuml
@startuml
start
:planning grep (README step 6);
:site row in sites.md (A, B, C, or new C19+);
:read the code the text describes;
if (present-tense claim of an ended staged state?) then (yes)
  if (fixable by a comment or prose edit?) then (yes)
    :rewrite to what is true now (D1);
    :journal "rewritten";
  else (no: code or title)
    :journal "follow-up"; add to D3 list;
  endif
else (no: history or current)
  :journal "kept (reason)";
endif
:T3 only: cold rerun of layered-order-vectors.sh;
if (cmp equal to committed ref?) then (yes)
else (no)
  :stop 4: revert A5, needs-ruling;
endif
:T4: D4 checks 1 and 2, gates 1-7;
:file D3 follow-up issue;
:squash to one commit, Refs: #130;
stop
@enduml
```
