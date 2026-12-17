<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: oracle probe, the brand, and its tests

**Owner:** orchestrator. **Budget:** 30 min. Paths are relative to `packages/elk-engine/`.

## Context

Java tests `obj instanceof IProperty<?>` in `Property.equals` (`Property.java:103`) and in the second arm of
`LayoutOptionData.equals` (`LayoutOptionData.java:170`). The port tests `isIProperty` (`src/graph/properties/Property.ts:14-16`),
a `getId` duck type. A `LayoutAlgorithmData` or `LayoutCategoryData` with an equal id therefore compares equal, where Java
says not equal. The maintainer's ruling is a run-time brand ([D0](../decisions.md#d0-what-done-means)).

## Write-set

- `src/graph/properties/Property.ts`, `src/graph/properties/Property.test.ts`
- `src/core/data/LayoutOptionData.ts`, `src/core/data/LayoutOptionData.test.ts`
- this mission's `decision-journal.md`; `$TMPDIR/v191/` (the probe, not committed)

## Read-set

- [decisions.md](../decisions.md) D1-D4 and D6
- `src/graph/properties/Property.ts:1-16, 88-94`; `src/core/data/LayoutOptionData.ts:1-5, 148-156`
- `src/graph/properties/Property.test.ts:203-222, 279-292`; `src/core/data/LayoutOptionData.test.ts:1-60`
- `src/alg/layered/IHierarchyAwareLayoutProcessor.ts` and `src/alg/layered/p3order/LayerSweepCrossingMinimizer.ts:64`
  (the precedent)
- `.agent-notes/value-equals-audit.md:10-120` (the probe and its classpath recipe)
- `src/core/data/LayoutAlgorithmData.test.ts:1-5, 45` (`withAssertions`)

## Steps (TDD)

1. **Oracle (D4).** Check `~/git/knowvah/elk-oracle/oracle-build.json` against `tools/oracle/ELK_COMMIT` and
   `tools/oracle/patches/`. Check `uptime`, and wait while it is above 12. Write `$TMPDIR/v191/ProbeIProperty.java`: the
   O11.1/O14.1 block of the note, plus D4's three lines (an anonymous `new IProperty<Object>() {…}` with id `"x"`, and a
   `static class SubProperty extends Property<Object>`). Run it with `nice -n 10 java -cp "$CP"`, using the note's recipe
   from the package directory. Journal the output verbatim (`evidence`). If a value differs, stop 3.
2. **Red.** Add D6's tests and D3's flipped assertion. Run
   `npx vitest run packages/elk-engine/src/graph/properties packages/elk-engine/src/core/data` from the root (the tests do
   not compile against a missing export, so the failure may be an import error). Journal the failures.
3. **Green (D1, D2).** In `Property.ts`, add `IPROPERTY_BRAND` and `isIPropertyInstance` beside `isIProperty`, and the
   `@internal` field on `Property`. Switch `Property.equals` to `isIPropertyInstance`, and rewrite the `isIProperty` doc per
   D2. In `LayoutOptionData.ts`, import both names, add the field, and switch the second arm. Keep `@see` citations and
   Java order. Rerun step 2: all pass.
4. **Class check.** Run `grep -rn "isIProperty\b" packages/elk-engine/src`: only the two converters and the definition
   remain. Check `rg -n "IPROPERTY_BRAND\]" packages/elk-engine/src`: exactly two class fields. Journal both outputs.
5. **T1 gates:** `npm run typecheck`, `npx prettier --check <changed files>`, `npm run complexity`, and step 2's vitest
   run, plus `packages/elk-engine/test/architecture`. At planning, the two touched test files held 48 tests. Journal the
   new counts (`result`).
6. Commit with `git -c commit.gpgsign=false commit -F <file>`:
   `fix(graph): brand iproperty for the instanceof test in equals`. No attribution lines.

## Acceptance criteria

- Given `p = new Property('x')` and `LayoutAlgorithmData` `algo` / `LayoutCategoryData` `cat` with id `x`, when compared,
  then `p.equals(algo)` and `p.equals(cat)` are `false`, and `p.equals(option)` and `option.equals(p)` are `true`
  (oracle, D4).
- Given `option` with id `x`, when `option.equals(algo)` and `option.equals(cat)` run, then both are `false`.
- Given the plain four-method `foreign` object of `Property.test.ts:207-212`, when `p.equals(foreign)` runs, then it is
  `false` (D3, ruled), and `isIPropertyInstance(foreign)` is `false`.
- Given `class Sub extends Property<number>`, when `isIPropertyInstance(new Sub('x'))` runs, then it is `true`.
- Given `Property.test.ts:279-292` (`isIProperty`), when the suite runs, then those tests pass unchanged.

## Interface contracts

Produces `IPROPERTY_BRAND: unique symbol` and `isIPropertyInstance(o: unknown): o is IProperty<unknown>`, exported from
`src/graph/properties/Property.ts` (package-internal, not from `src/index.ts`). T2 names them in the docs.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: revert the commit.
