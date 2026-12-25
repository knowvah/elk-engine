<!-- SPDX-License-Identifier: EPL-2.0 -->

# replay-dump-fallbacks: execution observations (issue #184, 2026-12-12)

The planning measurements in `replay-dump-fallbacks-planning.md` all reproduced. New here:

## Observation: what the narrowed site replay patch still rewrites

- **Context**: instrumenting `layered-site-replay-dump.ts` after the 59 other importers moved to `dumpLGraph`.
- **Finding**: 731 values, 559 `LEdge` and 172 `LNode`, under `originalLabelEdge` 367, `endLabel.origin` 192 and
  `portDummy` 172, in 11 test files that all use `dumpTree`. Those are the files where a value is rewritten: 18 test
  files reach `dumpTree`, so 18, not 11, is the module's blast radius.
- **Impact**: the module can go when the mutation test picks its sites another way; nothing else depends on it.
- **Confidence**: High

## Observation: an import dump holds no element outside its graph

- **Context**: the `changed` baseline compares the import dump with `Ctx.encode`, and the two still name an outside
  element differently (`{ class: 'LPort' }` against `{ ref: 'x/p0' }`).
- **Finding**: over every row of the layered suites, the only `{ class }` values in an import dump are the two label
  manager twins (103 values).
- **Impact**: no spurious `changed` entry today. A row whose import leaves a reference to an element outside the
  imported graph would show one, if it is not normalised first.
- **Confidence**: High for the recorded rows

## Observation: no recorded full dump holds `processors`

- **Context**: correcting the comment on `compareFullDump` (#219 covers `random` and `spacings`).
- **Finding**: no `properties` map in any `layered-*.json` ref has a `processors` key.
- **Impact**: superseded by #219 (2026-12-18, `plans/full-dump-runtime-props/`): `compareFullDump` ignores no property id,
  so an extra `processors` on the TypeScript side is now reported. The finding itself still holds. Before: ignoring that
  id hid an extra TypeScript property, not an encoding difference.
- **Confidence**: High
