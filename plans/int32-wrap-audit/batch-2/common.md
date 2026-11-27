<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: rules every group agent follows

You are porting-audit staff on `@knowvah/elk-engine`, a faithful TypeScript port of Eclipse ELK. The Java at
`~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.<bundle>/` (pin `8bca22f4`) is the specification. Your working
directory is `~/git/knowvah/elk-engine-queue`.

## The hazard

Java `int` arithmetic wraps to 32 bits (JLS 15.17-15.18; `x op= e` is `x = (int)(x op e)`, JLS 15.26.2; `x++` is the
same addition, JLS 15.14.2; `-MIN_VALUE` is `MIN_VALUE`, JLS 15.15.4). The port's `number` does not wrap.
`src/java/lang/Int32.ts` has `add`, `sub`, `mul`, `neg` (vector-proven); `src/java/lang/JavaMath.ts:196` has `d2i`.

## Your job, per Java row of your TSV

1. Read the Java statement and the declared types of its operands (the TSV gives the types javac resolved; trust
   them over names). Find the matching TS statement in the TS files the TSV names (by `@see`).
2. Give it one verdict from `plans/int32-wrap-audit/decisions.md` § D2, applying D2's rule:
   - **convert** when operands are `int`/unboxed `Integer`, the result is not provably bounded by one Java collection
     or array size, and the TS does not already wrap;
   - **keep** loop indices, counters of one collection's elements, index arithmetic inside one array or list, and
     name the bound;
   - for `++`/`--` ask what the variable accumulates; for unary `-` ask whether the operand can be `MIN_VALUE`;
   - `already Int32` when the TS already wraps (`Int32.*`, `| 0`, `Math.imul`, `Int64`, `d2i`); cite it;
   - `no port site` when the Java has no TS counterpart; give the reason (the ANTLR parsers: "hand-written parser").
3. Convert with D3's form: `import * as Int32 from '<relative>/java/lang/Int32.js'` (or the file's existing import),
   left-to-right nesting, Java grouping kept exactly, `x += e` → `x = Int32.add(x, e)`.
4. For each converted function with a pure seam (D4), write the wrap case first in the colocated `<Name>.test.ts`,
   expected value as a literal with a JLS derivation comment, run it red against the bare form, record the red line,
   then convert and run it green.
5. Write the row in your table (columns and header in D2). Every TSV row lands in exactly one table row; grouped rows
   list their Java lines.

## Boundaries

- Edit only your write-set: your group's `src/` directories (sources and colocated `*.test.ts`) and your table files.
  A conversion that needs any other file (another group's directory, `src/java/**`, `test/helpers/**`) stays bare,
  verdict `deferred`, file named.
- Never change an existing expected value, tolerance or test case. If an existing test fails after a conversion,
  revert that conversion, mark the row `blocked` with what failed (test name, expected, received), and go on. Do not
  try to explain it away; the orchestrator diagnoses.
- Keep the Java's method boundaries; do not reorder logic; port nothing new.
- Never read or copy OpenJDK source (AD-9). No `git` writes, no `gh`, no oracle or JVM run.
- Before hand-back: `npm run typecheck` exit 0; `npx prettier --write` on your changed files, then `--check`;
  `npx vitest run <each directory you touched>` green. The complexity hook may block an edit that makes a function
  too long: split it the way the file already splits helpers, keep the Java method name in a comment, and report it.
- Every SPDX header stays as it is. Add a wrap case to the existing colocated test; create `<Name>.test.ts` (with the
  `// SPDX-License-Identifier: EPL-2.0` header) only when the seam's file has none.
