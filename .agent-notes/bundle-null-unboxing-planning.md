<!-- SPDX-License-Identifier: EPL-2.0 -->

# bundle-null-unboxing: planning observations (issue #220, 2026-12-18)

Measured at `f63121f9`. The evidence is in `plans/bundle-null-unboxing/decision-journal.md`.

## Observation: the type checker lists the nullable reads that a grep misses

- **Context**: sizing the search for boxes that come out of collections.
- **Finding**: `plans/bundle-null-unboxing/probes/nonnull.mjs` lists each `!` whose result is a plain number or boolean.
  A marker throw at all 122 of them outside `xtext/` and `java/` ran the whole suite with one null met. A property typed
  `IProperty<number>` with a null default needs no `!`, so such a read (E1-E7) is not listed.
- **Impact**: the list is complete for maps, arrays and pairs, not for properties; those need the default of each
  option.
- **Confidence**: High

## Observation: the root's TypeScript 7 has no compiler API for scripts

- **Context**: writing that script.
- **Finding**: `typescript` 7.0.2 at the root does not export `getParsedCommandLineOfConfigFile`.
  `packages/elk-engine/tools/typedoc` has 6.0.3 with the classic API.
- **Impact**: load TypeScript from `tools/typedoc` in a script that needs the checker.
- **Confidence**: High

## Observation: the port fills two boxed arrays of `BKAlignedLayout` with 0

- **Context**: `new Double[nodeCount]` of `blockSize` and `innerShift` (nulls in Java).
- **Superseded in part (2026-12-19)**: a direct call can read an unset `blockSize`, so it is filled with null now;
  `innerShift` still holds 0. See `bundle-null-unboxing.md`.
- **Finding**: `BKAligner` assigns every slot before a read, so a layout cannot tell. Three tests build an alignment by
  hand and never set `innerShift`. `BKCompactor.java:233` unboxes it, so the JVM would reject those fixtures (read, not
  run).
- **Impact**: do not take these fixtures as states the Java accepts.
- **Confidence**: High for the port (run with the arrays filled with `NaN`), Medium for the JVM
