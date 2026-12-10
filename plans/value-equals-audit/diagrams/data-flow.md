<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: value-equals-audit (proposed)

From the two typed enumerations to the tables, the fixes and the filing.

```plantuml
@startuml
start
fork
  :EqCalls2 over 18 bundles (oracle worktree)\n-> java-typed.tsv;
  :filt.mjs (D1 value types)\n-> java-eq.tsv;
fork again
  :ast-grep sites in src/ (non-test);
  :tsc --lsp hover per operand\n-> ts-typed.tsv;
end fork
:audit/README.md: method, counts, programs (T1);
fork
  :T2 item 1 table\n(entry points);
fork again
  :T3 item 2 table\n(containers vs AD-10);
fork again
  :T4 item 3 table\n(20 equals overrides);
end fork
while (next differs row, at most six?) is (yes)
  :diagnosis artifact;
  :oracle probe (no -ea) -> expected value;
  :red case -> fix at call site -> green;
endwhile (no)
:summary; follow-up issue for the rest;
:gates 1-7; #121 comment with the draft rule;
:squash, Refs: #121;
stop
@enduml
```
