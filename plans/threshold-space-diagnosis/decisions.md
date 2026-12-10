<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: threshold-space-diagnosis (issue #128)

Facts read at planning (pin `8bca22f4`, bundle `alg.layered`, package `p4nodes.bk`):

- `ThresholdStrategy.java:372-409`: `SimpleThresholdStrategy.process`. With `0 < delta < THRESHOLD` it takes
  `availableSpace = bal.checkSpaceAbove(block.getNode(), delta, ni)` (`:394`), asserts at `:395`, and shifts the block
  by `-availableSpace`. The `delta < 0` arm is the same with `checkSpaceBelow` (`:402-405`). `EPSILON = 0.0001d`
  (`:39`).
- `BKAlignedLayout.java:184-207`: `checkSpaceAbove` starts at `delta` and takes the minimum over the block's nodes of
  `getMinY(current) - (getMaxY(upperNeighbour) + spacings.getVerticalSpacing(current, neighbour))`. A result below
  `-EPSILON` therefore means that some node of the block already sits closer to its upper neighbour than that
  spacing. The space can only go negative through that term.
- `BKCompactor.java:66-74`: `SimpleThresholdStrategy` runs when `nodePlacement.bk.edgeStraightening` is
  `IMPROVE_STRAIGHTNESS`, so the sites are reachable from any BK placement with that value.
- Loops sweep cache (`test/corpus/.loops-sweep/results.jsonl`, 3,073 lines): the model has eight cases (flattened and
  hierarchical, four option values each). #112 reports that only the hierarchical `LEFT_RIGHT_CONNECTION_LOCKING`
  case fires. `postCompaction` runs after BK in the graph it is set on, so the BK run that fails is probably in an
  ancestor graph whose input depends on a child graph's compacted size. That is a planning **lead, not a finding**. T1
  confirms or rules it out.

## D1

**Instrument the oracle with shadow classes on the classpath.** Copy `ThresholdStrategy.java` and
`BKAlignedLayout.java` (and `BKCompactor.java` / `BKNodePlacer.java` if D2 needs them) from the pinned source into
`$TMPDIR/p128/shadow/src/` in their package directories. Add `System.err` trace lines, compile with `javac` against
the oracle classpath into `$TMPDIR/p128/shadow/classes`, and run the case with that directory **first** on the
classpath. The classpath is the one `tools/oracle/loops-sweep.sh` builds for `LayeredLoopsVectors.java --dump`
(source its helper functions as `.agent-notes/layouter-equals-planning.md` shows for `elkt-sweep.sh`; check the line
range first). Assertions: `-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy`. Nested classes take the
assertion status of their top-level class, so this switch turns on both sites and nothing else. Also run once without
`-ea` and keep tracing past the site, to see what the shift does next.

Rejected: an oracle patch (a write to `elk-oracle` outside `build.sh`, and a patch is the maintainer's decision);
`jdb` breakpoints (possible as a fallback, but they record nothing reproducible); TypeScript instrumentation as the
primary evidence (the stance is "instrument the oracle"; the port equals the oracle on this case with the sites off,
so a TS trace is allowed as a cross-check, journaled as such). Copying ELK's EPL Java into `$TMPDIR` is allowed;
AD-9 forbids OpenJDK source only.

## D2

**What the probe records.** It has to tell apart the hypotheses #128 names. At least:

1. At every `process` call that gets `availableSpace < -EPSILON` (and at every call that gets `< 0`): the layout's
   `vdir`/`hdir`, the graph (its parent node's id), `pp.free`, `pp.isRoot`, the edge, `fix` and `block` ports,
   `delta`, and, for each node of the block, `y`, `innerShift`, `getMinY`, the upper neighbour, its `getMaxY`, the
   vertical spacing used, and the term that set the minimum.
2. At the entry of `postProcess`: every adjacent pair (current, upper neighbour by `ni`) in every layer whose gap
   `getMinY(current) - getMaxY(neighbour) - spacing` is below `-EPSILON`. A pair here means the overlap comes from
   `horizontalCompaction`'s placement, not from post-processing.
3. During `postProcess`: every `shiftBlock` call (block root, amount, from which arm and site), so that an overlap
   created by an earlier shift can be traced to that shift.
4. The magnitude of the worst gap, so a floating-point residue (of the order of `1e-10` and below) can be told apart
   from a real overlap (≥ `1e-4`).
5. If item 2 shows the overlap before post-processing: the same check at the end of `BKCompactor`'s placement, and the
   inputs that differ between this case and the `EDGE_LENGTH` case of the same model (node sizes of the graph whose BK
   run fails). That finds where the post-compaction option enters.

The executor may add trace points. Each one is journaled with what it showed.

## D3

**The artifact** goes into `plans/threshold-space-diagnosis/diagnosis.md` in the form of `~/.claude/rules/diagnosis.md`:
mechanism (1-2 sentences), origin `file:line` in the pinned Java, causal chain from that origin to the assert, and
ruled out (each hypothesis of #128 with the probe numbers that removed it). Probe excerpts go in as evidence, trimmed
to the lines that carry numbers. The probe sources stay in `$TMPDIR`. Their trace edits are described in
`diagnosis.md` (file, method, what is printed), so the probe can be rebuilt.

## D4

**Reach check on the port, one site live at a time, over every layered sweep at stride 1.** The scratch edit is
in place in `ThresholdStrategySimpleThresholdStrategy.ts`. Pass A turns the `:395` comment into
`devAssert(DoubleMath.fuzzyEquals(availableSpace, 0, EPSILON) || availableSpace >= 0)` with the port's own helpers
(find them with LSP; restore `EPSILON` as a local constant). Pass B does the same for `:403` only. Each pass runs the
nine layered sweep tests (`test/corpus/{phase,order,placement,routing,pipeline,labels,loops,compound,label-sizing}-sweep.test.ts`)
at stride 1 (`<NAME>_SWEEP_STRIDE=1`) with each test's `<NAME>_SWEEP_REPORT` set, and lists the cases whose verdict
is an `AssertionError` at that line. #128 names loops, phase and pipeline. The other six cost minutes and reach BK
too, so they are included.

Why the port: with the sites off, every replayed case matches the oracle's hash, which is taken over raw IEEE-754
bits. So the port's `availableSpace` at a site is the oracle's on those cases, and a port hit is a JVM hit. Confirm
each hit on the JVM with D1's probe (or the sweep's own `--dump` mode, with
`JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy`). Confirm all hits if there are 10 or
fewer, otherwise 10 spread across sweeps, and journal which. Before T2 starts, check that each sweep test collects a
throw as a per-case verdict rather than aborting. One that aborts is run with its report and rerun after the hit case
is noted (push-forward).

The edit is restored with `git checkout -- <file>`, and `git diff --exit-code 0569fc8f -- src/` confirms it. It is
never staged.

Rejected: the JVM sweeps under `-ea` (hours of JVM, a separate sweep directory per family because the stamp does not
cover `JAVA_TOOL_OPTIONS`, and the same answer through the hash bridge); both sites live in one pass (a `:395` throw
ends the case before a later `:403` call could show).

## D5

**Routing the outcome.**

| Mechanism found | Route |
| ---- | ---- |
| A real overlap in the Java's placement or post-processing (an ELK layout defect) | R2: minimal `.elkt` + one `knowvah/elk` issue (D6). No elk-engine issue, no `needs-ruling`. |
| The assert is wrong on valid input (the negative space is harmless, or a residue just past `EPSILON`) | R2 as well: an assert that fails on a layout ELK runs is a defect of the pinned Java, as #4/#5 were (knowvah/elk#27). The issue says "assert wrong" and gives the evidence. |
| A port hit the JVM does not reproduce (T2) | Diagnosis mode on that case; a `cause:translation-gap` `follow-up` issue with the artifact, or a halt if it cannot be stated (stop 5). |
| No mechanism after D2's trace points and two more rounds | Stop 4. |

**R2 and #128's "Don't file it; the maintainer decides".** Ruling R2 (2026-11-26) is later than #128 and answers
exactly this question: an ELK defect the port reproduces is filed on `knowvah/elk` with `queue:ready`. The queue
policy says a ruling wins over a brief. So T3 files the issue and journals `ruling R2` with the case. This is
auto-confirmed below.

## D6

**The fork issue** follows R2 and the fork-issue standard:

- **Repro:** a minimal `.elkt` that throws `AssertionError` at `ThresholdStrategy.java:395` (or `:403`) under
  `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy tools/oracle/run.sh <out> <file>`
  and lays out without `-ea`. Shrink it until removing any node, edge, port, label or option makes it pass, and
  record each step's result in `$TMPDIR/p128/shrink/`. Start from the nodes and edge the D2 trace names. Hierarchy
  stays only if removing it makes the repro pass. If a flat graph with the parent's measured child sizes reproduces,
  use that. Convert the model with `run.sh`'s `convert` mode, or write it by hand from the trace.
- **History:** `git -C ~/git/knowvah/elk log -L` over `ThresholdStrategy.java:390-406` and
  `BKAlignedLayout.java:184-244`, and `-S` on the origin line D3 names, with shas.
- **What was checked and what was not** (the reach-check result, the four option values of the model, the flattened
  model, the JVM build).
- A `**Branch:** \`fix/<slug>\`` line, and a link to this mission's journal row on `chore/issue-queue`.
- A mechanism that is only partly traced is labelled a hypothesis.

First search `eclipse-elk/elk` and `knowvah/elk` (`gh issue list --repo … --state all --search "ThresholdStrategy"`,
plus the origin's class and method). Both were empty for `ThresholdStrategy` at planning. If a report exists, comment
the evidence there instead.

## D7

**Comments and docs after the diagnosis.** The two sites stay comments. Their text and the header note at
`ThresholdStrategySimpleThresholdStrategy.ts:20` change from "issue #112" to the mechanism in one clause and the fork
issue (`knowvah/elk#N`), in the style of the `BoxLayoutProviderGroup.ts:66-67` comments. `docs/translation-rules.md:517-518`
("wait for a diagnosis (#128)") and `docs/architecture/alg-layered-placement.md:108-110` are updated the same way.
`plans/dev-assert/inventory.md` is an earlier mission's plan and is not edited. No code token changes, so coverage and
the sweeps are unaffected.

## D8

**No new test, row or ref.** R2 step 1 ("pin the behaviour as usual") is met by the loops sweep row that already pins
this case: the port's hash equals the oracle's with the sites off. A test that reproduces the negative space would
need an expected value recorded by script from the oracle (AD-13), and #128 scopes the mission as diagnosis only. The
fork issue carries the JUnit repro.

## Auto-confirmed (unattended)

Planned without a person present (`/plan-mission --unattended next`, 2026-11-26). Each decision took the
recommendation; the maintainer can audit and override here.

| # | Taken | Rejected, with the evidence |
| ---- | ---- | ---- |
| D1 | shadow classes first on the oracle classpath, `-ea` for `ThresholdStrategy` only | oracle patch (queue rule: patches are the maintainer's decision; writes `elk-oracle`); `jdb` (no reproducible record); TS-first tracing (CLAUDE.md: "instrument the oracle") |
| D2 | five trace groups that separate the hypotheses of #128 | a trace at the failing call only: it cannot tell a pre-existing overlap from one made by an earlier shift |
| D4 | port reach check, one site live per pass, nine sweeps at stride 1, JVM confirmation per hit | JVM sweeps under `-ea` (hours; stamp blind to `JAVA_TOOL_OPTIONS`, per the `loops-sweep.sh` header); both sites in one pass (masking) |
| D5 | every ELK-side outcome, including "assert wrong", goes to the fork under R2 | #128's "draft, don't file": superseded by R2 (2026-11-26), which the queue policy ranks above a brief; an elk-engine `needs-ruling`: R2 says no |
| D7 | sites stay comments; text and two docs name the fork issue | restoring them as `devAssert`: the #112 ruling (2026-11-20) and its option-1 precedent keep them comments until an upstream fix is carried |
| D8 | no new test or ref | a pinned unit case: needs an oracle-recorded value and goes past #128's scope |

No decision is Irreversible. No API or data contract changes.
