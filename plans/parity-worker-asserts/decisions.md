<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: parity-worker-asserts (issue #137)

Made at planning (unattended run, 2026-12-09, base `f49395a2`). Each one binds the executor; a contradiction is stop 3.
Rulings in force, checked: **R1** applies to the suite's test counts, which rise with the new tests (journal old and new
values). **R2** applies to a firing site that the oracle under `-ea` fires as well (D5). P3 and P4 are not in force and
are not used.

## Auto-confirmed (unattended)

### D1. The switch is a CLI flag, `--assertions on|off`, which the parent always hands to its workers {#d1}

**Decision.**

- `tools/corpus/ts-layout-compare.ts`: `parseArgs` accepts `--assertions <on|off>`. Any other value throws
  `--assertions requires on or off, got <value>`. `Options.assertions?: boolean` is present only when the flag is
  given, as `shards` and `timeoutMs` are, so the landed `parseArgs` test's `toEqual` stays as it is.
- `runOptions` always sets the workers' variable. Its `env` is `{ ...io.worker?.env, [WORKER_ASSERTIONS_ENV]: on ?
  ASSERTIONS_ON : ASSERTIONS_OFF }`, so the flag wins over both the shell and a test's `env`.
- `tools/corpus/ts-layout-protocol.ts` exports `WORKER_ASSERTIONS_ENV = 'TS_LAYOUT_WORKER_ASSERTIONS'`,
  `ASSERTIONS_ON = 'on'`, `ASSERTIONS_OFF = 'off'` and the pure `workerAssertionsEnabled(value: string | undefined):
  boolean`, which returns `value === ASSERTIONS_ON`.
- `tools/corpus/ts-layout-worker.ts` calls `setAssertionsEnabled(workerAssertionsEnabled(process.env[
  WORKER_ASSERTIONS_ENV]))` inside its `v8 ignore` block, before `loadWorkerDeps` and before `ready`. No case runs
  before the switch is set.

The default (no flag) is off, so the parity figures of a plain run cannot change. That is the issue's "off by default".

**Rejected.**

- (a) An environment variable alone, read by the worker. This is the issue's example. `spawnWorker` forks with the
  parent's environment (`ts-layout-shards.ts`, `env: { ...process.env, ...opts.env }`), so a variable exported in the
  shell would silently turn a dashboard run (`parity-dashboard.md` runbook step 3) into an assertions run. The summary
  could not record which mode ran.
- (b) Reusing `ELK_DEV_ASSERTIONS` (`test/setup/dev-assertions.ts`). Its default is on (the suite) and the workers'
  default is off. One name with two defaults is a trap.
- (c) A flag that takes no value. Every flag of `parseArgs` takes one (`FLAG_VALUES`), and `on|off` fits that parser.

**Evidence.** `tools/corpus/ts-layout-shards.ts` (`spawnWorker`, `ShardOptions.env`), `ts-layout-compare.ts`
(`parseArgs`, `runOptions`), `test/corpus/ts-layout-compare.test.ts` "parses flags and defaults" (exact `toEqual`).

### D2. No new category: an `AssertionError` is told apart by the outcome's detail {#d2}

**Decision.** `ts-layout-classify.ts` keeps its categories. The existing `errorName` already names the class. A firing
assert is `ts-only-throw` with detail `TS threw AssertionError` when the oracle laid out. It is `mismatch` with detail
`oracle threw <Class>, TS threw AssertionError` when the oracle threw. It never yields a layout difference. The docs say
so (T2). `classify` cannot pair a port `AssertionError` with an oracle throw as `both-throw`: the oracle runs without
`-ea`, and the names differ. #181's hazard does not exist here.

**Rejected.** A new category, as #137's "possible shape" suggests.

- `CATEGORIES` is pinned by the landed M5 test (AD-13). `test/corpus/ts-layout-shards.test.ts:170` asserts
  `CATEGORIES` equals `SWEEP_CATEGORIES` without `ts-aborted`, so a sweep-only category fails a frozen assertion
  (stop 4).
- It would also change the report's column contract: `SWEEP_COLUMNS` and `parseAlgorithm` in `parity-report-ts.ts`,
  and the generated tables in `docs/conformance.md` and `docs-site/parity.md`.

**Evidence.** The planning run (see `.agent-notes/parity-worker-asserts-planning.md`) changed 95 cases with assertions
on. Every one has one of those two details: 94 `ts-only-throw`, 1 `mismatch`.

### D3. The summary records an assertions run, and the parity report refuses it {#d3}

**Decision.**

- `TsSweepSummary` (`ts-layout-classify.ts`) gains `readonly assertions?: true`, with a doc comment. `SweepMeta`
  follows by its `Omit`.
- `executeSharded` adds `...(opts.assertions === true ? { assertions: true } : {})` to the meta. `buildSweepSummary`
  already spreads the meta.
- `parseTsSummary` (`parity-report-ts.ts`) fails when the key is present:
  `TS summary: assertions must be absent (a sweep run with --assertions on is not a parity run)`. It uses the file's
  `fail` helper and wording. A summary without the key parses exactly as before.

**Rejected.**

- (a) No record. A diagnostic summary could reach the dashboard, and its `AssertionError` findings would count against
  parity.
- (b) An always-present boolean. Summaries written before this change, and the report tests' fixtures, lack it, so the
  parser would need it optional anyway.
- (c) Letting the report show an assertions run. That is a feature nobody asked for (YAGNI); a later mission can lift
  the refusal.

### D4. The end-label rule of #127 is applied in `layoutToJson`, on every run {#d4}

**Decision.** `layoutToJson` (`ts-layout-pipeline.ts`) runs the engine as
`withEndLabelRule(graph, () => new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor()))`, after
`applyOverlay`. That is where the helper wants it: a row's options can set a label's placement. With assertions off,
`withAssertions(false, …)` leaves the switch off and restores it to off, so a plain run is unchanged. T2's off-run
equality proves that. The pipeline already imports `test/helpers/` modules (`graph-overlay`, `graph-json-oracle`).

**Rejected.**

- (a) An expected-list of models with unsized end labels. It would be a second copy of #127's rule, and it would drift.
- (b) Applying the rule only when assertions are on. That adds a branch, and the off path is equal either way.
- (c) Narrowing the rule. That is #138's question; this mission only reports the count the rule selects here (T2).

**Evidence.** In the planning run, 94 of the 95 firing cases throw at
`src/alg/layered/intermediate/EndLabelPreprocessorPlacement.ts:117`, which is `EndLabelPreprocessor.java:377`, #32.
`hasUnsizedEndLabel` is true for all 94.

### D5. First run and triage: compare an on-run with an off-run over the same oracle sweep {#d5}

**Decision.** T2 runs the sharded sweep three times, all to `$TMPDIR`: once off on the base tree (README "Mission
start" step 6), then off and on after T1. Two cases are equal when their `category`, `detail` and `optionsOnly` are
equal; `tsMs` is ignored.

- The post-T1 off-run must equal the base off-run, case by case (stop 3).
- Every case that differs between the off-run and the on-run is a firing assert. The expectation from planning is
  exactly one case: `native/layered/hierarchy-include/tests/core/label_placement/port_labels/variants`, at
  `LGraphUtilExternalPorts.ts:193`, which is `LGraphUtil.java:907` `assert false : finalExternalPortSide;`. The oracle
  without `-ea` throws `IllegalArgumentException` ("Label and node size calculator can only be used with ports that
  have port sides assigned.").
- Find the site of each differing case with the uncommitted probe in the planning note. Triage one representative case
  per distinct site, in diagnosis mode:
  - **The oracle under `-ea` throws `AssertionError` at the same Java line.** Run it with
    `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk... tools/oracle/run.sh --cases <file> <outDir>`, with the case's
    `variant`. This is Java-faithful, and **R2** applies:
    - keep the `devAssert` exactly as it is (the Java is the specification);
    - search `eclipse-elk/elk` and `knowvah/elk` for an existing report;
    - file one `knowvah/elk` issue with `--label queue:ready`, to the fork-issue standard: a shrunk `.elkt` repro run
      on the oracle under `-ea`, the history from `git log -L` on the assert, what was checked, a
      `**Branch:** \`fix/<slug>\`` line, and a link to the journal row;
    - label any unproven mechanism a hypothesis.

    No elk-engine issue and no `needs-ruling` follow from this.
  - **The oracle under `-ea` does not throw there.** This is a port defect. Instrument both sides and find where the
    state first differs. Fix it at the mechanism only if the fix stays inside that site's directory and changes no
    expected value; the fix comes with a new test written red first, whose expected value comes from the oracle or the
    Java source. Otherwise file a `follow-up` issue (`cause:translation-gap`) carrying the full diagnosis artifact.
    Either way, check that the off-run does not regress.

**Rejected.**

- (a) Turning a Java-faithful site back into a comment. That was the pre-R2 practice of #45 and #113 (the five
  `Not a devAssert yet` sites). R2 (2026-11-26) keeps the port verbatim, and a comment would diverge from the JVM under
  `-ea`.
- (b) Refreshing the oracle sweep first. #139 owns the stale cache. The local cache reports 611 findings, 609 of them
  `sporeOverlap` mismatches from before patch 0004. The on/off delta does not depend on how fresh the oracle data is,
  because both runs read the same data.
- (c) Wrapping the firing case in `withAssertions(false, …)` in the pipeline. AD-13 approved a wrap only for #127's
  named rows.

### D6. The in-process path ignores `--assertions`, as it ignores `--shards` and `--timeout-ms` {#d6}

**Decision.** `execute` and `runComparison` run under the caller's switch: off for a CLI process, and on under vitest's
setup file. `main` calls only `executeSharded`. The flag's documentation says "sharded path only". **Rejected:**
setting and restoring the switch around `runComparison`. Nothing calls it with the flag, and under vitest it would turn
off assertions that the landed in-process tests now run with.

### D7. Landing {#d7}

One squashed commit on the base, `Refs: #137`, with per-task history under the tag `parity-worker-asserts/pre-squash`.
Subject: `feat(corpus): add an opt-in assertions run to the parity sweep`, or `fix(<scope>): …` if T2 fixes a port
site. The issue stays open; it closes when the branch merges.

## Not Irreversible; no contract broken

Every change is reversible by reverting the commit. `src/index.ts`, the public API (72 exports) and the npm `files` list
are untouched. The summary gains an optional key (additive). The report refuses only summaries that carry it, and no
existing producer writes it.
