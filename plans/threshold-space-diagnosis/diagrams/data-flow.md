<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: threshold-space-diagnosis

How the mission gets from the failing case to a routed outcome (D1-D6). Nothing under `src/` changes behaviour, and
no ref changes.

```plantuml
@startuml
start
:T1: reproduce #112's stack on the oracle
(-ea for ThresholdStrategy only);
if (fires?) then (no)
  :stop 3 (halt);
  stop
endif
:build shadow classes in $TMPDIR
(ThresholdStrategy, BKAlignedLayout + trace);
:trace D2 groups: failing call, overlaps at
postProcess entry, every shiftBlock, magnitudes;
if (mechanism + origin file:line?) then (no, after 2 more rounds)
  :T2 still runs;
  :stop 4 (halt with partial artifact);
  stop
endif
:diagnosis.md (artifact);
:T2: scratch live :395 → 9 sweeps, stride 1;
:T2: scratch live :403 → 9 sweeps, stride 1;
:JVM-confirm hits; restore src/;
if (outcome) then (ELK defect or assert wrong)
  :T3: search eclipse-elk + knowvah/elk;
  :shrink .elkt until each element is needed;
  :file knowvah/elk issue (R2, queue:ready);
else (port-only hit)
  :follow-up issue (cause:translation-gap);
endif
:T4: comments + 2 docs name the fork issue;
:gates 1-7, roadmap, notes, squash (Refs: #128);
stop
@enduml
```
