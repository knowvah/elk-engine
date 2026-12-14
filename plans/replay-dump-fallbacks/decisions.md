<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: replay-dump-fallbacks

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-12 with nobody present. Measurements come from a scratch clone of `3f11258d`, running
`src/alg/layered` and `test/helpers` (499 files; every importer of the patch module is in one of the two).

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | One exported fallback, used by `dumpLGraph` and `Ctx.encode` | change `dumpLGraph` only; a twin per comparator |
| [D2](#d2) | Encode `Random`, `Spacings`, `LayoutOptionProxy` and `Map` as the recorder does | leave `random`/`spacings` out of the dump |
| [D3](#d3) | Keep patch 3 for outside elements only, with one importer | delete it and edit the frozen test; `{ ref: 'x/…' }` or the full Java name in `dumpLGraph` |
| [D4](#d4) | `compareOrder` keeps mapping `changed`, from the shared table | drop the mapping |
| [D5](#d5) | `compareFullDump` keeps its ignored ids; correct its comment; one follow-up | compare `random` and `spacings` now |

## D1: one shared fallback {#d1}

**Context.** `encodeObject` (`layered-framework-replay.ts:291`) and `Ctx.encodeObject`
(`layered-site-replay-context.ts:353`) hold the same fallback. `layered-phase-replay-dump.ts` compares the two by JSON
text: for a graph that was never normalised, the `changed` baseline is the import dump and the current side is `Ctx.encode`.

**Decision.** Export from `layered-framework-replay.ts`:

- `JAVA_CLASS_TWINS: ReadonlyMap<string, string>`: `Map` → `java.util.HashMap`, `Random` → `java.util.Random`.
- `unencodable(value)`: `{ class: <twin, else the constructor name> }`, the twin of the recorder's
  `Encoder.unencodable`. It is also used past the depth bound (`:249`, `layered-site-replay-context.ts:316`) and at `:253`.
- `encodeOpaque(value, encodeField)`: the arms of D2, then `unencodable`. `encodeField` encodes a field one level deeper
  with the caller's own rule for element references.

**Consequences.** Both encoders name a value alike by construction. `layered-site-replay-context.ts` already imports this
module, so there is no new cycle.

## D2: what the fallback encodes (#144's open question) {#d2}

**Question.** Should `Random` and `Spacings` be encoded at all, given the recorders' `IGNORED_IDS`?

**Evidence.**

- `IGNORED_IDS` filters the `changed` map only (for example `LayeredPhaseVectorsSteps.java:93`). The full dump
  (`Dump.properties`) leaves out only the spline route start and the self-loop holder; the compound tree dump has its own
  `TREE_IGNORED_IDS`. So "leave those ids out as the recorder does" does not describe the recorder.
- All 1,236 recorded full dumps hold both: `java.util.Random` 1,236 times and a `Spacings` object 1,236 times (phases
  80, order 118, placement 108, routing-steps 121, pipeline 139, labels 207, loops 463).
- With the encodings below, and `compareFullDump` changed for the probe to compare both ids, every test still passed
  (500 files, 24,495 tests). The forms equal the recordings.

**Decision.** The recorder's forms, per class:

| Value | Form | Source |
| ----- | ---- | ------ |
| `Map` | `{ class: 'java.util.HashMap' }` | refs, `targetNode.modelOrder` (AD-10) |
| `Random` | `{ class: 'java.util.Random' }` | refs, `random` |
| `Spacings` | `{ t: 'obj', c: 'Spacings', fields: { graph: <ref>, nodeTypeSpacingOptionsHorizontal: T, nodeTypeSpacingOptionsVertical: T } }`, `T = { class: '[[Lorg.eclipse.elk.graph.properties.IProperty;' }` | refs, `spacings` |
| `LayoutOptionProxy` | `{ t: 'obj', c: 'LayoutOptionProxy', fields: { value: { t: 'string', v } } }` | `Encoder.object` on its one field (`LayoutOptionProxy.java:30`); no ref holds one |
| `LayeredLabelsVectors$ShrinkWidthManager` | unchanged: the twin class already carries the recorder's name | refs, `labelManager` |
| an `LGraphElement` outside the graph | unchanged: `{ class: '<simple name>' }` | D3 |

**Rejected.** Leaving both ids out: it departs from the recorder's full dump. Arms for `LayoutAlgorithmData`,
`SelfLoopHolder` and `LinkedHashMultimap`, which also reach the fallback: the comparators that see them drop those ids,
and no issue asks for them.

## D3: outside elements stay patched, for the compound tree only {#d3}

**Evidence.** The patch module was instrumented over 26,494 visited values. It returns the same JSON for every class
except an `LGraphElement` with no path: `LEdge`, `LNode` and `LPort` go from `{ class: 'LEdge' }` to
`{ ref: 'x/e0' }`. No recorder writes that form in a dump: each `Dump`, the site recorder's included, builds its
`Encoder` without the `namer`, so it records `{ class: 'org.eclipse.elk.alg.layered.graph.LEdge' }`. The comparators
already treat the simple and the full class name as equal.

With the module reduced to a plain `dumpLGraph`, 4 tests fail, all in the frozen
`layered-compound-replay-mutation.test.ts:171-199`. They pick their site with `outsideRefs(actual)[0]`, a
`{ ref: 'x/…' }` in the replayed tree. The same file requires a simple `{ class: 'LNode' }` inside a list.

**Decision.** `dumpLGraph` keeps `{ class: '<simple name>' }` for an outside element. `layered-site-replay-dump.ts`
stays, narrowed to a top-level property value that is an `LGraphElement` without a path. Its one importer is
`layered-compound-replay-dump.ts`, and its header names that test as the reason. Every other importer moves to `dumpLGraph`.

**Rejected.**

- Deleting the module and changing the test's site picker: a frozen test would be edited to get green (AD-13), and #184
  puts replay assertions out of scope. #144's second "done when" covers this outcome, so nothing is filed as `needs-ruling`.
- `{ ref: 'x/…' }` in `dumpLGraph`: moves away from the recorder, and `compareFullDump` would report it against `{ class }`.
- The full Java name in `dumpLGraph`: the frozen test's `outsideSimple` picker needs the simple name.

## D4: `compareOrder` keeps its mapping {#d4}

The frozen unit case `layered-order-replay-compare.test.ts:98` hands `compareOrder` a literal `{ class: 'Map' }` in
`changed`, so the mapping stays although both encoders now write the Java name. It reads `JAVA_CLASS_TWINS` from D1, which
leaves one table (#184: "that unit case still holds, and the two copies of the twin … become one").
`compareOrderFullDump` needs no mapping: the dump arrives with the Java name.

## D5: what the full-dump comparison ignores {#d5}

`compareFullDump` drops `processors`, `random` and `spacings` at graph level because their "recorded encodings cannot
match a TS dump" (`layered-phase-replay-compare.ts:144`). D2 makes that false for two of them. #184 excludes any change to
a replay assertion, so this mission corrects the comment and keeps the behaviour. Comparing the two ids is one
`follow-up` issue (`cause:evidence-gap`) that cites the probe. T3 repeats the probe as evidence and reverts it.

## Operational readiness (auto-confirmed)

Observability, scaling, on-call: N/A, test tooling with no runtime. Rollback: **Reversible** (revert the commit).
Compatibility: nothing published changes; `src/` gains no library change.
