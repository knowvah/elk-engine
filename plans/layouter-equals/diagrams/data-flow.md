<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a second registration of one provider (proposed)

`registerLayoutMetaDataProviders` → `applyDependencies` → `assignAlgorithmsToCategories`
(`src/core/data/LayoutMetaDataService.ts:131-143`), after this mission.

```plantuml
@startuml
start
:provider.apply(registry)
(a new LayoutAlgorithmData, same id);
:algorithm map: id -> new instance
(replaces the first);
:applyDependencies;
:for each algorithm in the map;
:category = categories[categoryId]
(the category object registered first);
if (some listed equals(algorithm)? (ids)) then (yes: Java and port after T1)
  :skip; the category keeps
  the first instance;
else (no)
  :push algorithm;
endif
stop
@enduml
```

Before T1 the condition was identity (`includes`), so the new instance was pushed and the category listed the id twice.
