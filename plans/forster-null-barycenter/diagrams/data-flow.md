<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the first loop of `findViolatedConstraint` (proposed)

`processConstraints` → `processConstraintsStage` → `findViolatedConstraint` → `findSources`, per group in list order.

```plantuml
@startuml
start
:next group of `groups`;
:devAssert(barycenter != null
&& barycenter >= lastValue)  (:239);
if (assertions enabled and check fails?) then (yes)
  :throw AssertionError
  (as a JVM under -ea);
  stop
else (no)
  :lastValue = unboxDouble(getBarycenter(),
  CONSTRAINT_GROUP_BARYCENTER)  (:240);
  if (barycenter null?) then (yes)
    :throw TypeError with the JVM's NPE message
    (D10; nodes not yet cleared);
    stop
  else (no)
    :resetIncomingConstraints();
    collect the group if it is a source;
    :later loops (:260, :265, :323) see
    only groups unboxed here (D2);
    stop
  endif
endif
@enduml
```
