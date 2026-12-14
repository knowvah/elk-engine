<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: staging-detectors (issue #206)

Paths are relative to `packages/elk-engine/`. Line numbers cite `ab727f15`. "Prototype" is a scratch clone of that commit
in which planning emptied the filters, dropped the detectors and injections, and made the loaders strict. It is not kept.

## Auto-confirmed (unattended)

| ID | Decision | Short form |
| -- | -------- | ---------- |
| [D1](#d1) | Extent | The members' lists plus every other site of the same form in `src/alg/layered` and `test/helpers/` |
| [D2](#d2) | Absent refs | Loaders throw; no skip, no empty list. The message names the recorder script |
| [D3](#d3) | Skipped rows | Move the 78 replays from `SelfLoopRouter.test.ts` to the files that own the rows |
| [D4](#d4) | Injection | Drop it only in a file that loses a detector or a filter |
| [D5](#d5) | Comparator | Static import; `comparatorFor: null` stays |
| [D6](#d6) | What may change in a test | Only the assertions listed in [assertions.md](assertions.md) |

### D1. Extent {#d1}

**Context.** The queue rule is "fix the class, not the site". #197 lists nine detectors and two filters. Planning searched
`src/alg/layered` and `test/helpers/` by form (a catch of `UnsupportedOperationException`, a skip, a filter by arm name, an
empty pin list) and found six more sites:

| Site | What it does now |
| ---- | ---------------- |
| `intermediate/GraphTransformer.test.ts:39,82-83,97-109` | **A live filter.** It leaves 39 of 606 `models` rows out. Its count asserts an expression against itself (`waitingForT6`), so nothing shows it |
| `intermediate/SelfLoopRouter.test.ts:76-105,207-231` | copies both filter lists to replay the rows the other two files leave out (D3) |
| `components/ComponentsCompactor.test.ts:29-63,106` (`STAGED_ARMS`) | a filter that leaves out 0 of 110 rows |
| `test/helpers/layered-pipeline-replay-names.test.ts:41-68` (`graphTransformerPorted`) | a `skipIf` that never skips |
| `test/helpers/layered-site-replay.ts:297-310`, `…-ops-transform.ts:103-112` (`isPorted`, `stagedHierarchyAware`) | drops recorded classes the port lacks; it lacks none |
| `test/helpers/layered-pipeline-pinned-rows.ts` and its three test files | two empty maps; the `toThrow(new UnsupportedOperationException(pinned))` arms cannot run |

**Options.** (a) Only the listed sites, and an issue for the rest. (b) All of them here.
**Decision: (b).** They are the same cleanup in the same files or their neighbours, and (a) would open a third ticket for it.
**Consequence.** More files than the issue names. Left alone: `IntermediateProcessorStrategy.test.ts` (an inventory of the
enum, not a detector), `staged-classes.json` with its fitness test (a live mechanism), and everything outside the two
directories, which the issue puts out of scope (journal the grep, then one `follow-up` issue).

### D2. Absent refs fail {#d2}

**Context.** `loadLoopsRowsIfPresent`, `loadCompoundRowsIfPresent`, `describeLoops`, `describeCompound`, the `…RefExists`
pair and `describe.skipIf(!hasRef)` skip suites when a ref is absent. Both refs are committed, so the only event that can
fire them is a lost ref, and then a skip hides it.
**Options.** (a) Reword the message, keep the skip. (b) Keep the helpers but fail. (c) Remove them, so `load…Rows` throws.
**Decision: (c)**, which is #197's "a missing ref would then fail, not skip". `…SkipMessage` becomes `…AbsentMessage`:
`layered-loops.json is absent: record it with tools/vectors/layered-loops-vectors.sh`. The radial loader gets the same text
with `radial-vectors.sh`.
**Evidence.** Prototype: all files that use the loaders pass. With `layered-loops.json` moved away, a suite fails at
collection with the loader's message.

### D3. The rows the filters left out {#d3}

**Context.** `SelfLoopRouter.test.ts` replays the 35 compactor rows (forward, and with the transformer maps reversed) and the
8 wrapping rows, because the two owning files filter them out. Once the filters go, each of these 78 tests runs twice.
**Options.** (a) Keep both copies and reword the describe. (b) Remove the copy.
**Decision: (b).** This is a move, not a deletion to get green: planning compared the titles, and the 78 tests that appear in
`HorizontalGraphCompactor.test.ts` (70) and `WrappingRows.test.ts` (8) name the same rows as the 78 that go. The assertion
(`replayLoopsRow(…)` equals `[]`), the twin hook and the classes built are the same. `LayeredLoopsVectors.test.ts` also
replays every one of these rows through the real enum.
**Consequence.** The move is proven again in T3, by row id, before the copy is removed.

### D4. Injection {#d4}

**Context.** The issue proposes to drop injection "only where a file is already edited for the items above", and the
maintainer approved it. The loader rename of D2 edits about 30 files mechanically.
**Options.** (a) Every file this mission edits. (b) Only a file that loses a detector or a filter.
**Decision: (b).** (a) would also convert the `SelfLoop*` and `BreakingPointInserter` tests and leave `factoriesWith` with no
caller but its own frozen test. In scope: `LabelDummyInserterReplay`, `LabelDummySwitcher`, `EndLabelPreprocessor`,
`GraphTransformer`, `HorizontalGraphCompactor`, `WrappingRows` (the `factoriesWith` map and the patched `create()`) and
`SelfLoopRouter`. They use `STRICT_ROUTING_PHASE_FACTORIES` / `strategyFactories`. Stay: reversal twins, idle processors
and the instrumented wrappers (`underEa`).
**Evidence.** `IntermediateProcessorStrategy.test.ts:304` pins the class each arm creates. Prototype: all seven pass.

### D5. The comparator of the tree dump {#d5}

**Context.** `layered-compound-replay-dump.ts` finds `CrossHierarchyEdgeComparator.ts` with `existsSync` and a dynamic import.
#197 says "the `null` arm and its test go".
**Decision.** Import the class statically. `PORTED_COMPARATOR` is never null, and `HAS_PORTED_COMPARATOR` and its test go.
The option `comparatorFor: null` ("no sort") **stays**: frozen tests pass it (`layered-compound-replay-dump.test.ts:275`,
and `crossHierarchyDump(…, null)` in several), and it has a use apart from staging.
**Evidence.** Prototype: the static import causes no module cycle in any file that uses the helper.

### D6. Frozen assertions {#d6}

**Context.** AD-13 freezes what the port computes. R1 frees counts that follow the evidence. #206 approves removing the
detectors, and #198 the helper-message assertion.
**Decision.** [assertions.md](assertions.md) lists every `expect` that may change or go, with its ground. Any other change to
an assertion is stop 3.

## Operational readiness

Test code only: no observability, scaling, on-call or API effect. Rollback class: **Reversible** (revert the commit).
