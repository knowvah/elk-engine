<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how `vc_run` keys a whole-program entry (proposed)

```plantuml
@startuml
title vc_run key for a whole program (after vector-cache-key)
start
:script calls vc_run <script> <cp> <Program.java> <out>;
if (ELK_VECTORS_CACHE=off?) then (yes)
  :jp_run java (no cache);
  stop
endif
:salt = sha256(entry source, calling script,\nvector-cache.sh, oracle-build.json minus builtAt (D1),\nclasspath, java -version, helper sources, java-program.sh);
if (row program?) then (yes)
  :rows dir = <ns>/<Program>/<salt>/rows\n(rows keyed inside the recorder);
  stop
endif
:read "// vector-cache inputs:" lines\nfrom the entry source (D2);
if (marker missing, empty,\nor a path invalid or absent?) then (yes)
  :stderr "error: vector-cache: <Program>: ...";\nreturn non-zero, no java;
  stop
endif
:inputs = sha256 over the files under\nthe declared paths (or none);
:entry = <ns>/<Program>/<salt>/<inputs>;
if (entry/.done exists?) then (yes)
  :copy outputs; "cache: <Program> hit";
else (no)
  :jp_run java into stage; move to entry;\n"cache: <Program> recorded";
endif
stop
@enduml
```
