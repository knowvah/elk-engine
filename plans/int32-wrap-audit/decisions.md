<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: int32-wrap-audit (issue #122)

These decisions are locked for this mission. If execution finds a contradiction, stop 4 fires
([stop-conditions.md](stop-conditions.md)).

## D0: what done means {#d0}

#122's "Done when" is the exit:

1. each in-scope bundle has a table like `plans/linkedlist-int32-cleanup/int32-sites.md`;
2. every unbounded `int` operation goes through `Int32`;
3. a wrap test exists where a pure seam does (JLS-derived expected values, AD-13);
4. no existing test, vector or golden changes.

**In-scope bundles:** the 18 of CLAUDE.md's source map (the issue's "sixteen" predates `alg.graphviz.dot` and
`alg.graphviz.layouter`; it is an inventory, and the audit states its own count). #47's three directories
(`alg/layered/intermediate/greedyswitch/`, `alg/layered/p3order/`, `alg/layered/p3order/counting/`) are not
re-audited: the `alg.layered` tables cite `int32-sites.md` for them in one row. The port's third-party shims
(`src/java`, `src/guava`, `src/gson`, `src/xtext`, `src/emf`, `src/equinox`) are not ELK Java and are out of scope.

## D1: enumerate the Java by type, match the TS per `@see` {#d1}

**Java.** `IntOps.java` (`.agent-notes/int32-wrap-audit-planning.md`, with the corrected kind tags) is #47's javac
Tree program with a visitor for `BinaryTree` (`+ - *`), `CompoundAssignmentTree` (`+= -= *=`) and `UnaryTree` (`++`,
`--`, unary `-`), filtered to integral result or variable types. Input: the 39 `src`/`src-gen`/`xtend-gen` directories
of the 18 bundles in the oracle worktree. Planning run: 2,438 rows in 2.8 s. T1 splits its output into one TSV per
batch-2 group under `$TMPDIR/i122/`.

**TS.** All port numbers are `number`, so a type query on the TS side adds nothing. Each Java file is matched to its
port files by the `@see <bundle>/src/<path>.java` tag (`rg -l`), and each Java row to its TS statement by reading
both. T1 writes the map (`java-to-ts.tsv`). A Java file with no `@see` match is a row `no port site` with the reason
(not ported, generated parser, folded into another file: cite where).

**Rejected.**

- grep alone (the issue's 645 compound statements): no operand types, and #47 set the bar at typed enumeration. The
  issue's own example (`LayerSweepCrossingMinimizer.java:393` `int` against `:416` `double`) is what grep cannot tell.
- A TS-side enumeration first (ast-grep for `+`): 10,000+ hits with no Java type; the Java decides `int` or not.
- CodeQL: the local JS database carries no TS types (`.agent-notes/value-equals-audit-planning.md`).

## D2: the classification rule and verdicts {#d2}

#47's D4 rule, unchanged, plus two clarifications from #47's execution note:

- **Convert** when the Java operands are `int` (or unboxed `Integer`), the operation is `+ - *`, `+= -= *=`,
  `++`/`--` or unary `-`, and the result is not provably bounded by one Java collection or array size.
- **Keep bare:** loop indices; counters of the elements of one collection; index arithmetic inside one array or list;
  anything whose Java type is `double`, `float` or `long`.
- **Classify by the Java declared types**, never by name.
- **`++`/`--`:** ask what the variable accumulates, not which operator the line uses (JLS 15.14.2). A pair count or a
  sum over several collections is unbounded.
- **Unary `-`** (JLS 15.15.4) wraps only for `MIN_VALUE`. Convert with `Int32.neg` when the operand can be
  `Integer.MIN_VALUE` (a sentinel, an unbounded accumulator, a value read from input or options); keep bare when it is
  a bounded count, index or ordinal.
- **`intVar op= doubleExpr`** is `d2i(intVar op doubleExpr)` (`src/java/lang/JavaMath.ts:196`); one Java row
  (`DotExporter.java:510`). **`long`**: six rows, checked against `number`'s 2^53 limit or the port's `Int64`.

**Verdicts** (one per row): `converted` (with its wrap test's title), `converted (no seam)` (with the reason no pure
seam exists), `kept` (with the bound: which collection, array or loop), `not int` (the Java type is `double`, `float`
or `long`; cite the declaration), `already Int32` (or `Int64`/`d2i`), `no port site` (with the reason).

**Rows.** One row per converted statement or tight group of statements in one function (as #47's rows 1-17). Kept,
not-int and already-Int32 rows may group by file and reason (as #47's rows 25-26), but each group lists its Java
lines, so every Java row of the TSV lands in exactly one table row. The ANTLR parsers and lexers are one row per file:
`no port site`, the port's parsers are hand-written (CLAUDE.md). EMF `*Impl`/`*Package` rows are matched to the port's
plain classes like any other file.

**Tables:** `plans/int32-wrap-audit/sites/<bundle>.md`, one per bundle; `alg.layered` is split in two files
(`alg.layered-intermediate.md`, `alg.layered-other.md`) to keep each under 500 lines. Each has #47's columns:
`# | TS file:line | Java file:line | operation (Java) | verdict | reason or test name`, and a header with the bundle's
row count from the TSV and the count per verdict.

## D3: the conversion form {#d3}

- `import * as Int32 from '<relative>/java/lang/Int32.js'` (the form of 85 existing imports). Reuse a file's existing
  import style if it has one.
- Nest left to right, as Java evaluates: `a + b + c` is `Int32.add(Int32.add(a, b), c)`. A mixed expression keeps its
  Java grouping exactly; a `double` subexpression stays bare and an `int` subresult widened to `double` is converted
  before the widening (#47 row 11).
- `x += e` is `x = Int32.add(x, e)`; a statement `x++` is `x = Int32.add(x, 1)`. A `++`/`--` used as an expression
  value keeps its pre/post value semantics (introduce a local only if the expression demands it; journal it).
- Each converted site gets no new comment unless the statement's grouping is not obvious from the Java; the table is
  the record.
- No new export in `src/java/lang/Int32.ts`; no edit there at all.

## D4: wrap tests where a pure seam exists {#d4}

A pure seam is an exported function, method or constructor whose `int` inputs a test can set directly (no layout run,
no private state) so that the converted operation passes `Integer.MAX_VALUE` or `MIN_VALUE`. For each converted
function with such a seam:

1. Write the case first in the colocated `<Name>.test.ts`, titled like #47's
   ("wraps … to the low 32 bits when … passes Integer.MAX_VALUE").
2. The expected value is derived from the JLS (two's-complement wrap), written as a literal with a one-line
   derivation comment, e.g. `// 2147483647 + 1 wraps to -2147483648 (JLS 15.18.2)`. No oracle run is needed.
3. Run it red against the bare form and record the red line (`expected 2147483648 to be -2147483648`) in the table's
   "reason or test name" cell and the journal.

No seam: `converted (no seam)` with the reason (private local, needs a graph of more than 2^31 elements, …). A seam that
exists only through a layout run is not a seam.

**Rejected.** Oracle probes per row (value-equals-audit's D3): the expected value of a two's-complement wrap is fixed
by the JLS and `Int32` is already vector-proven (`lang.json` `i32`), so a probe adds cost, not evidence.

## D5: four parallel subagents, each owning a bundle group {#d5}

Batch 2 runs four subagents in one message, each owning disjoint `src/` directories, its own table files and the
colocated tests of the files it converts (write-sets in [batch-2/overview.md](batch-2/overview.md)). They classify,
write the table, convert and write wrap tests; they do not commit, run the oracle or call `gh`. The orchestrator (T6)
reads every converted hunk against its Java row, runs the scoped suites, and commits one commit per group.

**Rejected.**

- One agent for 1,815 rows: past one context's comfortable size, and serial (about 4 h for batch 2 alone).
- Classify-only agents and orchestrator conversions: the orchestrator would re-read every converted site anyway, so
  splitting classify from convert doubles the reads.
- One agent per bundle (18): many bundles have under 30 rows; the per-agent overhead dominates.

## D6: the rule text is drafted, not adopted {#d6}

`docs/translation-rules.md` § 1.1 names `+ - *` and `x op= e`, not `++`/`--` (JLS 15.14.2) or unary `-` (JLS
15.15.4), and gives no "keep bare" criteria. `sites/README.md` ends with a draft of the amended row, and T7 posts it on
#122 (queue rule: "draft the rule there"). Editing `docs/translation-rules*.md` is the maintainer's call (P4 is not
in force).

## D7: no ref, no recorder, no oracle patch {#d7}

The audit is prose under `plans/`; conversions do not change any value below 2^31, so no recorder input or ref
changes. Gate 7 expects `test/golden/refs/` byte-identical to the base. A conversion that changes an existing result
is stop 3, never a ref regeneration.

## Auto-confirmed (unattended)

Planned by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-11-26. `next` resolved to #122: no open
`queue:planned` issue, and #122 is the lowest-numbered open `queue:ready` issue, with no "Blocked by" line and no
`needs-ruling` label. No open umbrella lists it in `Subsumes:` (#185 names #120 and #121 only and puts #122 out of
scope).

- **D0** (18 bundles, #47's directories cited not redone, shims out): CLAUDE.md's source map is the in-scope list;
  #47's table already covers its directories with verdicts the maintainer accepted. Rejected: re-auditing #47's rows
  (no new evidence), or the issue's "sixteen" (stale inventory).
- **D1** (typed Java enumeration, TS by `@see`): planning run of `IntOps.java`, 2,438 typed rows in 2.8 s. Rejected
  options and evidence are in D1.
- **D2** (#47's rule plus `++`/unary `-`): #47's rule changed no test result; its execution note shows four `++`
  accumulators the operator list missed; `Int32.neg` is vector-proven (`lang.json`, nine vectors). Rejected: leaving
  unary `-` out (the same construct; queue rule "fix the class") or converting every integral operation (#47's
  "kept" rows show bounded counters need none, and conversion everywhere obscures the unbounded ones).
- **D3** (left-to-right nesting, existing import form): the form of the 379 existing `Int32` calls.
- **D4** (JLS-derived wrap tests, no oracle probe): #122 says "JLS-derived expected values"; #47's row 6 is the
  precedent.
- **D5** (four agents): planning sizes 453 / 534 / 373 / 475 hand-written rows per group, plus 383 generated rows
  (mostly one row per parser file) in group A. Rejected options in D5.
- **D6, D7** follow the queue rule on drafting rules, P4's status and AD-13. They choose nothing new.
