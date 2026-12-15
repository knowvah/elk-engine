<!-- SPDX-License-Identifier: EPL-2.0 -->

# repo-line-citations (issue #241, 2026-12-15)

## Observation: v8 `binary-expr[i]` counters are not operands

- **Context**: Naming the arms of `docs/conformance.md` that were cited as `:172 if[0] and binary-expr[1]`.
- **Finding**: In the v8 branch report `binary-expr[0]` counts the evaluations of the whole condition and
  `binary-expr[1]` those of its right operand (`tools/arm-search/model-order/README.md`), not "first operand" and
  "second operand". `if[0]` is the taken arm, `if[1]` the false arm.
- **Impact**: Prose that turns an arm id into words must say "the condition" and "its right operand evaluated".
- **Confidence**: High

## Observation: a line citation's meaning comes from the blame sha

- **Context**: Rewriting stale `<file>.ts:<n>` citations to names.
- **Finding**: `git blame -L <n>,<n> <citing file>` gives the commit that wrote the citation; at that commit the file
  may sit at its pre-AD-18 path (`src/…`, not `packages/elk-engine/src/…`): `git show <sha>:src/<path>` then. A
  table row that a later commit only re-padded (prettier widens a column: `alg-layered-compound.md`'s coverage row,
  blamed to `03cc0774`) blames to the re-pad, not to the author; there, the `unreached.md` rows the sentence cites
  named the arms.
- **Impact**: For a re-padded or rewrapped line, read the evidence document the sentence cites before trusting the blame sha.
- **Confidence**: High

## Observation: no live citations of other repository file types

- **Context**: T7 step 5, looking for a class beyond `.ts`/`.mjs`.
- **Finding**: `git grep` for `<name>.(md|sh|json|py):<n>` over `docs/`, `src/`, `test/`, `tools/` finds only made-up
  fixture names (`a.md`, `x.sh`) and one quoted command output (`tools/melk/sources/manifest.json:1` in
  `elk-upgrade.md`, a `grep` result). No follow-up filed.
- **Impact**: A test for those forms would have nothing to reject today; § Conventions keeps "No test checks this" for
  them.
- **Confidence**: High
