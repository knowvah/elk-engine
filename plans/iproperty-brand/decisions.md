<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: iproperty-brand (issue #191)

Locked for this mission. A contradiction found during execution fires stop 3 ([stop-conditions.md](stop-conditions.md)).
Paths are relative to `packages/elk-engine/` unless rooted.

## Auto-confirmed (unattended)

The planner ran unattended (`/plan-mission --unattended next --branch chore/issue-queue`, 2026-12-16). D0-D7 are its
recommendations, taken without review. Each one names the options it rejected and the evidence.

## D0: what done means

The maintainer's comment on #191 (2026-12-10) rules: "Option 4-- runtime brand seems best." #191 states option 4 as: "A
run-time brand on `Property` and `LayoutOptionData`. Nominal like Java, but a consumer's own `IProperty` object no longer
equals a `Property`; flips `Property.test.ts:214`." and "If 2, 3 or 4, the fix is test first with the oracle values
above, at `Property.ts` and `LayoutOptionData.ts`."

Done when:

- `Property` and `LayoutOptionData` carry the brand. `Property.equals` and the second arm of `LayoutOptionData.equals` test
  it in place of `isIProperty`.
- New tests pin the seven oracle comparisons of #191 (re-measured in T1, D4), and they pass.
- `Property.test.ts:214` expects `false`, under the ruling (D3). No other existing expected value changes.
- Translation rule § 6.10 row 601 and `docs/conformance.md` say what landed (D5).
- Queue gates 1-7 are green, and the mission lands as one squashed commit with `Refs: #191`.

## D1: the brand is a module-local unique symbol, declared as an `@internal` field

**Context.** The repo's precedent is `src/alg/layered/IHierarchyAwareLayoutProcessor.ts`: an exported
`unique symbol` with a `isX(o)` guard, which implementers declare as `readonly [HIERARCHY_AWARE] = true as const`
(`src/alg/layered/p3order/LayerSweepCrossingMinimizer.ts:64`). The two Java implementers of `IProperty` at the pin are
`Property` and `LayoutOptionData` (planning scan; `ElkPropertyToValueMapEntryImpl` is a map entry, not a property).
**Decision.** In `src/graph/properties/Property.ts`:

- `export const IPROPERTY_BRAND: unique symbol = Symbol('IProperty');`
- `export function isIPropertyInstance(o: unknown): o is IProperty<unknown>`: true only when `o` is a non-null object
  whose `[IPROPERTY_BRAND]` is `true`. Its doc says Java `o instanceof IProperty<?>`.

`Property` and `LayoutOptionData` each declare `/** @internal */ readonly [IPROPERTY_BRAND] = true as const;`. A subclass
inherits the brand, as a Java subclass inherits `implements`. typedoc runs with `excludeInternal: true`
(`tools/typedoc/typedoc.json`), so the field stays out of the reference. `src/index.ts` is untouched: still 72 exports.
The names are push-forward if a fitness test or a lint rule objects. Journal any rename.
**Rejected.**

- `Symbol.for(...)`: any code could forge the brand from the global registry, so it is not nominal.
- `obj instanceof Property || obj instanceof LayoutOptionData` in `Property.ts`: `graph` would import `core`, against
  `test/architecture/bundle-deps.json`. It is also a closed list.
- A module-level `WeakSet` registry: more code, and mutable module state.
- The brand as a member of the `IProperty` interface: it would break every structurally typed `IProperty` at compile
  time, both a consumer's and the test's own `foreign` literal (`Property.test.ts:207-212`).
- Placing the brand in `IProperty.ts`: every importer imports that file as a type only (`src/index.ts:24` is
  `export type`). `LayoutOptionData.ts` already imports from `Property.ts` (`:4`).

**Consequences.** One new runtime export in `Property.ts`, internal to the package. The `.d.ts` of `Property` gains one
symbol-keyed readonly member.

## D2: the brand replaces the guard in the two `equals` bodies only

**Context.** `isIProperty` has four callers: `Property.ts:89`, `LayoutOptionData.ts:150`, and the `checkCast` at
`src/graph/text/conversion/PropertyKeyValueConverter.ts:34` and `src/graph/json/text/conversion/PropertyKeyValueConverter.ts:45`.
Translation rule § 6.10 row 601, which adopts the ruling, is scoped to "`obj instanceof <interface>` inside an `equals`
body". Option 4's stated consequence flips `Property.test.ts:214` only.
**Decision.** The two `equals` bodies call `isIPropertyInstance`. `isIProperty` keeps its `getId` duck type for the two
`checkCast` sites. Its doc comment changes to say it stands for the JVM bridge cast of the converters, and that `equals`
uses the brand. `Property.test.ts:279-292` is unchanged.
**Rejected.**

- Make `isIProperty` the brand check: this flips `Property.test.ts:281`, which the ruling does not name (AD-13). It would
  also make the converters throw `ClassCastException` for a consumer's structural `IProperty` key. Today such a key
  serializes, and so does a Java consumer's anonymous `IProperty`.
- A new brand guard at all four sites: `isIProperty` is left with no caller, and removing it deletes its test, a STOP.

**Consequences.** Two guards stand for one Java test (`instanceof IProperty`), each documented with its site. This is
the cost #191 named for option 2.

## D3: the one expected value the ruling changes

`Property.test.ts:203-215`, `it('equals any IProperty with the same id')`: line 214
`expect(p.equals(foreign)).toBe(true)` becomes `.toBe(false)`. The test title changes to say it compares equal to a
branded property, and not to a plain object. Lines 213 and 215 are unchanged. Journal it as a `decision` row:
"AD-13 assertion change authorized by the maintainer's ruling on #191 (option 4, 2026-12-10)", with the old and new
values. Any other existing expected value that would change fires stop 1.

## D4: the oracle values are re-measured before the tests

The seven values in #191 came from `ProbeC1.java` (`.agent-notes/value-equals-audit.md:10-120`) on oracle `8bca22f4` +
0001-0004. At planning, `oracle-build.json` names the same commit and patches. T1 reruns the O11.1/O14.1 block as
`$TMPDIR/v191/ProbeIProperty.java`, with no `-ea`, using the classpath recipe of that note, and adds three lines:

- `Property.equals(anonymous IProperty "x")`, expected `true`: the divergence D5 records;
- `LayoutOptionData.equals(anonymous IProperty "x")`, expected `true`;
- `Property.equals(subclass of Property "x")`, expected `true`.

Journal the output verbatim as an `evidence` row. Any of the seven values that differs from #191 fires stop 3. The probe
source and output go into `.agent-notes/iproperty-brand.md`.

## D5: the records

- `docs/translation-rules.md:601` (§ 6.10): replace "Until #191 lands, … `LayoutOptionData.equals`" with what landed: the
  brand `IPROPERTY_BRAND` and the guard `isIPropertyInstance` (`Property.ts`), set on `Property` and `LayoutOptionData`.
  `isIProperty` stays a duck type for the `checkCast` of the two `PropertyKeyValueConverter`s. Keep the table's column
  widths (prettier).
- `docs/conformance.md` § Temporary gaps, **Behavioural divergences** (`:2983`): one bullet, "open by design". A
  structurally typed `IProperty` object that is neither a `Property` nor a `LayoutOptionData` (nor a subclass) is not
  equal to one with the same id. Java's anonymous `IProperty` is equal (D4 probe). A caller that needs equality
  subclasses `Property`. Cite #191.

## D6: tests, test first

- `src/graph/properties/Property.test.ts`, in a new `describe('isIPropertyInstance')`:
  - true for `new Property('x')`, for `Property.withDefault(...)`'s result, and for an instance of a local
    `class Sub extends Property<number>`;
  - false for `{ getId: () => 'x' }`, for the four-method `foreign` shape, and for `null`, `undefined` and `'x'`;
  - `new Property('x').equals(new Sub('x'))` is true.
- `src/core/data/LayoutOptionData.test.ts`, in a new `describe('equals against non-properties (oracle, #191)')`:
  - the seven comparisons of D4, each `toBe` its oracle value;
  - `isIPropertyInstance(option)` is true;
  - `isIPropertyInstance` of a `LayoutAlgorithmData` and of a `LayoutCategoryData` is false;
  - `option.equals(plain four-method object with id x)` is false.

  Build the objects as the probe does: `new LayoutAlgorithmData.Builder().id('x').create()` wrapped in
  `withAssertions(false, …)` as `LayoutAlgorithmData.test.ts:45` does, and `new LayoutCategoryData.Builder().id('x').create()`.
  The cross-bundle cases live in `core`, which may import `graph`.

All new assertions are additive. Red first: with the brand absent, the `false` cases fail. Journal that.

## D7: what does not change

No ref, vector, golden, oracle patch, `ELK_COMMIT`, recorder or sweep. No `src/index.ts` export. No converter, no
`MapPropertyHolder` strategy, no `IProperty.ts`. No earlier `plans/` line. No JVM sweep: the probe is the only oracle run.
Gate 7 must be clean against the base.
