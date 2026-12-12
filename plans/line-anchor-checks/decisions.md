<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: line-anchor-checks

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-12 with nobody present. Measurements come from `ab0532e2`; every trial edit was reverted.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | Arm tables: a static AST check in the test suite | the coverage tool as a gate; a source-text anchor per entry; a symbol name instead of a line |
| [D2](#d2) | Math table: keep the line and check file, line and function | drop the line from the column |
| [D3](#d3) | Guard `tools/arm-search/arms.json` too, and correct arm 24 to `:340` | leave it (no test reads it); `:339` |
| [D4](#d4) | No check for the other places that cite lines, each with its reason | a repository-wide citation scan |
| [D5](#d5) | Note says "within 4.55e-13"; the report comes from a fresh TS sweep | a hand edit of the report; the full measured digits |
| [D6](#d6) | Correct the other copies of the same two facts | leave them to #207 and #130 |

**The maintainer's ruling behind D1 and D2.** #207, which extends this issue, asked for a convention and proposed to keep
lines and check them "for the two data tables tests read (#157, #174 item 1)". Its body says approval accepts that
proposal, and `needs-ruling` was replaced by `queue:ready` on 2026-12-10. #207 also says it supersedes #186. Both
are approved, so this mission does #186's part, and #207 keeps only its #201 part.

## D1: a static check for the arm tables {#d1}

**Context.** `LayeredCompoundSites.test.ts:61-68` checks that the line exists. `tools/vectors/compound-site-arms.mjs`
checks the arm by coverage, in no gate.

**Decision.** `test/helpers/source-arms.ts` parses a source file with `oxc-parser` (an explicit dev dependency, used the
same way by `tools/complexity/inventory.ts`; `typescript` 7.0.2 has no classic compiler API). It answers whether an arm
starts on a line, keyed as the v8 report keys it (`ast-v8-to-istanbul` 1.0.7, the converter behind the tool):

| Arm | Construct | Line | Arms |
| --- | --------- | ---- | ---- |
| `if[k]` | `IfStatement` | its start | 2, with or without `else` |
| `cond-expr[k]` | `ConditionalExpression` | its start | 2 |
| `binary-expr[k]` | outermost `LogicalExpression` (`&&`, `\|\|`, `??`) | its start | its operands, nested and parenthesised ones flattened |
| `fn` | a function with a body | a method's key, a declaration's name, otherwise the start of the node | — |

**Evidence.** A prototype flags exactly #157's six of the 78 entries, and exactly arm 24 of the 25 in `arms.json`. With
the six lines plus one, the tool reports 78 of 78 taken. Scanning both tables takes under 0.1 s; the tool takes about 100 s.

**What it cannot see.** An arm of the same kind that slides onto the line passes. Measured by shifting every entry of a
file by 1, 2, 3, 5, 10, 16 and 20 lines, up and down: for the compound table a shift of one or two lines is always
caught, and the larger ones miss at most 2 of 13 files. Several files of `arms.json` hold one entry, and there a shift of one line can pass. So the failure message must say: find
where the branch went with git (`git log -L`, or the line's text at the commit that wrote the entry), correct the
number, then run the tool. The nearest branch of the same kind is not evidence (D3).

**Rejected.** *The tool as a gate step*: 100 s on every gate for what the AST shows at once, and a coverage run inside a
test that may run under coverage resets v8's counters (`alg-layered-compound.md:440-442`). *A source-text anchor per
entry*: it would catch the sliding case, but #186 allows line numbers only ("or to a row: corrections are line numbers
only"). *A symbol name*: several entries name different branches of one function.

**Consequences.** The tool stays the only proof that an arm is *taken*. The static check only proves the entry names one.

## D2: keep the line in the Math table, and check it {#d2}

**Decision.** `math-call-sites.fitness.test.ts` reads the table under `{#math-call-sites}` in `docs/conformance.md` and
compares the multiset of `(file, line, fn)` with the calls it scans in `src/`, in both directions. The scan is the
existing one (comments and strings blanked), extended with the line of each match. `scanSource` keeps its result.
`math-call-sites.json` is unchanged: it has no TypeScript line.

**Correcting the cells.** In each file the calls kept their order, so the k-th row of a `(file, fn)` pair takes the line
of its k-th call. Planning checked that the table and the JSON agree on `(file, fn, javaSite)` for all 36 rows; that
must still hold afterwards. The 21 cells are in [T3](batch-2/T3-math-table.md).

**Rejected.** Dropping the line: it cannot drift, but a file with several calls of one function (`KVector.ts` has three
`asin`, `TopdownSizeApproximatorUtil.ts` three `pow`) would have rows that differ only in the Java line, and #207's
accepted proposal keeps the lines.

**Consequences.** An added import in one of the 14 files fails the test until the cells are corrected.

## D3: `arms.json` gets the same check, and arm 24 is `:340` {#d3}

**Context.** `arms.json` has the same entry format, and `arm-counts.mjs` prints `-1` and exits 1 for a moved line. Only
a person running the script sees it. It is already stale: `c4270bc5` moved arm 24.

**Decision.** A new fitness test applies D1's check to it. Arm 24 becomes `:340 if[0]`.

**Evidence for 340.** At `c4270bc5^`, line 323 was `if (groups.indexOf(predecessor) > groups.indexOf(group)) {`, the
port of `ForsterConstraintResolver.java:261`, which the arm's documents cite. That text is at `:340` now, and only
there. Planning first tried `:339`, the enclosing `if`: the static check passes it and the coverage script counts 2,145.
At `:340` the count is 0, which is right for this branch: the row that reaches the arm is not landed (#156).

**Consequences.** `coverage.sh` exits 0 again with 25 of 25 found. All 25 are untaken until #156 is answered.

## D4: other committed places that cite `<file>.ts:<line>` {#d4}

From `git grep -lE '\.ts:[0-9]+'` and a search for JSON with `"line":` (repeat both in T2, after the edits):

| Place | Check | Reason |
| ----- | ----- | ------ |
| `test/helpers/layered-compound-site-arms.json` | D1 | — |
| `docs/conformance.md` § Non-strict Math call sites | D2 | — |
| `tools/arm-search/arms.json` | D3 | — |
| `tools/codeql/accepted.json` | none | entries match by rule, file and fingerprint; the one line (`Int64.ts:71`, correct today) is prose in a reason |
| `test/golden/refs/java/*-{lexer,parse,validate}.json`, `graphviz-dot-*.json` | none | `line` is a position in the parsed input text, not in `src/` |
| `no-node-builtins`, `repo-root`, `complexity-check` and `codeql/check` tests | none | made-up fixtures (`src/a.ts:1`) |
| `test/helpers/layered-compound-replay-sites.test.ts` | none | made-up stack frames; `parseFrame` drops the line |
| `test/architecture/math-call-sites.json`, `test/golden/last-ulp-divergences.test.ts` | none | cite Java lines at the pin |
| Comments and Markdown prose (`docs/`, `tools/arm-search/**/README.md`, `NodespacingSiteVectors.java`) | none here | no test reads them; #207 and #201 own that convention |

## D5: the note and the report {#d5}

**Decision.** In `ts-findings.json`, "every coordinate agrees within 1e-13" becomes "every coordinate agrees within
4.55e-13" (128 characters; the limit is 160). 4.55e-13 is the form `docs/conformance.md` uses for the measured
4.547473508864641e-13, and it is an upper bound of it. Then run a fresh TS sweep and `parity-report.ts --write`.

**Evidence.** Planning ran both against the cached oracle sweep: `findings=1`, and the report differed from the committed
one only in the 14 `TS ms` cells. No old TS summary is kept, so those cells change again. The generator takes no other
input, and the report is never edited by hand.

## D6: other copies of the same facts {#d6}

**Decision.** Change, as one-token edits: arm 24's line in `tools/arm-search/barycenter/README.md:14`,
`tools/arm-search/barycenter/generate.ts:8` (a comment) and `docs/conformance.md:1888`; and "geometry agrees within
1e-13" in `docs/architecture/alg-trees.md:330`. They repeat the two facts this mission corrects.
`.agent-notes/alg-trees.md:66` gets an appended line that supersedes it.

**Boundary.** No other citation in prose is corrected. A stale one that turns up goes into a comment on #207.
`plans/` stays frozen.

## Operational readiness

Reversible: revert the commit. No runtime code, API, schema, log or metric. The failure mode is a red gate after an edit
that moves a listed line; the test's message names the entry and the steps.
