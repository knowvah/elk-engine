<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: int32-wrap-audit (issue #122, 2026-11-26)

## Observation: a typed enumeration of every Java `int` operation takes three seconds

- **Context**: Sizing #122 against the Java, with #47's javac Tree route (`plans/linkedlist-int32-cleanup/audit.md`
  § 5, `.agent-notes/value-equals-audit-planning.md`) and a new visitor.
- **Finding**: `IntOps.java` below prints every binary `+ - *`, every `+= -= *=`, every `++`/`--` and every unary `-`
  whose result (or, for compound and unary forms, whose variable) is `int`, `long`, `short`, `byte`, `char` or a boxed
  form, with operand types and a context tag. Over the 39 `src`/`src-gen`/`xtend-gen` directories of the 18 in-scope
  bundles in the oracle worktree (classpath: oracle jars plus third-party bundles, as for `EqCalls2`): **2,438 rows in
  2.8 s**, no error output.
  - By kind: `++` 707, binary `-` 593, binary `+` 499, `--` 355, `+=` 139, binary `*` 65, unary `-` 50, `-=` 21,
    `*=` 9.
  - By result type: `int` 2,431, `long` 6, boxed `Integer` 1. No compound or `++` on `char`/`short`/`byte` (no
    narrowing class to audit).
  - Context tags: for-update 343, index argument of `get`/`set`/`add`/`remove`/`subList`/`charAt`/`substring` 188, array
    index 120, for-condition 32, array dimension 29, none 1,726.
  - #47's three directories (`alg/layered/intermediate/greedyswitch/`, `alg/layered/p3order/` with `counting/`): 240
    rows, already tabulated in `plans/linkedlist-int32-cleanup/int32-sites.md`.
  - Generated (`src-gen`): 363 rows, 332 of them in the four ANTLR parsers and lexers
    (`InternalElkGraphJsonParser` 105, `InternalElkGraphParser` 74, `InternalGRandomParser` 49,
    `InternalGraphvizDotParser` 44, lexers 8), the rest in EMF `*Impl`/`DotPackage` feature-id code. `xtend-gen` (the
    compiled hand-written Xtend of `graph.json`, `graph.text`, `graph.json.text`): 20 rows; these are ported code.
  - Hand-written in scope (excluding #47's directories and `src-gen`): **1,815 rows in 218 Java files**: `alg.layered`
    845 (`intermediate` 373, `p5edges` 143, `p4nodes` 87, root package 86, `p1cycles` 58, `p2layers` 42, `graph` 26,
    `compound` 18, `compaction` 8, `components` 7), `core` 234, `alg.common` 222, `core.debug.grandom` 146 (+ 96
    generated), `alg.mrtree` 103, `alg.vertiflex` 57, `graph` 53, `alg.rectpacking` 48, `alg.disco` 26, `alg.radial` 20,
    `alg.topdownpacking` 20, `alg.force` 17, `alg.graphviz.dot` 12, `alg.graphviz.layouter` 8, `alg.spore` 1, plus the
    20 `xtend-gen` rows.
  - A rough mechanical split of those 1,815: 402 are `++`/`--` outside a for header, 345 are `x ± <digit>`, 40 are
    `size()`/`length ±`; **579** binary or compound rows remain that need a judgement (329 in `alg.layered`, 122
    `alg.common`, 41 `core`, 36 `core.debug.grandom`, 25 `alg.mrtree`).
- **Impact**: The Java side of #122 is complete and typed in one run. The issue's "645 compound statements" (grep,
  all operand types) and "sixteen bundles" are inventories (ruling R1 applies by analogy); the audit states its own
  counts with this program.
- **Confidence**: High (counts); Medium (the mechanical split is a sizing sketch, not a verdict).

## Observation: the `long` rows are already `Int64`, the one `int *= double` row is DotExporter's font size

- **Context**: #122 asks for a separate look at `long`.
- **Finding**: The six `long` rows are `BasicProgressMonitor.java:222,292,295` (timestamps, `currentTimeMillis() *
1000`, below 2^53 until year 2255) and `ElkMath.java:107,109,708` (`binomiall`, `averagel`), which the port already
  computes in `bigint` through `Int64` (`src/core/math/ElkMathCombinatorics.ts:79-93`,
  `ElkMathAggregates.ts:99-105`). The only `intVar op= doubleExpr` row is `DotExporter.java:510`
  (`fontSize *= FONT_SIZE_MULT`), which needs `d2i` (`src/java/lang/JavaMath.ts:196`).
- **Impact**: The `long` part of #122 is a confirmation row per site, not new work.
- **Confidence**: High

## Observation: `Int32.neg` exists and is vector-proven

- **Context**: The 50 unary-minus rows are the same construct (JLS 15.15.4: `-Integer.MIN_VALUE` is `MIN_VALUE`).
- **Finding**: `src/java/lang/Int32.ts:50` exports `neg`; `test/golden/refs/java/lang.json` has nine `neg` vectors
  and `Int32.test.ts:70-72` asserts `neg(MIN_VALUE) === MIN_VALUE`. `docs/translation-rules.md` § 1.1 names `+ - *`
  only; it says nothing of `++`/`--` (JLS 15.14.2) or unary `-`.
- **Impact**: Unary minus can be audited with an existing, proven helper. The rule text gap is a draft for the issue,
  not a docs edit.
- **Confidence**: High

## Observation: `Int32.add` truncates a non-integer operand

- **Context**: Deciding what can go wrong when a bare `+` becomes `Int32.add`.
- **Finding**: `Int32.add(a, b)` is `(a + b) | 0` (`src/java/lang/Int32.ts:12-14`). If the port holds a non-integer
  or `Infinity` where the Java has an `int` (a missing `d2i`, or a sentinel ported as `Infinity` against § 1.1's
  "port it as `2147483647`"), the conversion changes the value, and some existing test would change.
- **Impact**: An existing test that changes after a conversion is evidence of a second port defect at that site. It is
  diagnosed, not worked around (stop 3).
- **Confidence**: High

## Program and run

Classpath and run, from the repo root (the `sed` range follows `tools/oracle/elkt-sweep.sh:19-69`; check it before
reuse):

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c 'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')
O=$HOME/git/knowvah/elk-oracle/plugins/org.eclipse.elk; DIRS=()
for b in core core.debug.grandom graph graph.json graph.text graph.json.text alg.common alg.layered alg.mrtree \
  alg.radial alg.force alg.disco alg.rectpacking alg.spore alg.topdownpacking alg.vertiflex alg.graphviz.dot \
  alg.graphviz.layouter; do for d in src src-gen xtend-gen; do [ -d $O.$b/$d ] && DIRS+=($O.$b/$d); done; done
nice -n 10 java -Xss16m -cp "$CP" IntOps.java "$CP" "${DIRS[@]}" > intops.tsv
```

Columns: `file:line`, kind (`BIN_PLUS`, `BIN_MINUS`, `BIN_MULTIPLY`, `PLUS_ASSIGNMENT`, `MINUS_ASSIGNMENT`,
`MULTIPLY_ASSIGNMENT`, `INC`, `DEC`, `NEG`), result type, left or variable type, right type, context tag, source text
(first 120 characters). A binary row whose result is not integral (string concatenation, `double`) is not printed.

Known limits: the context tag looks only up to the enclosing statement, so `i++` in a `while` loop is tagged `-`; and
`index-arg` is a method-name heuristic. Tags are hints, not verdicts.

```java
// SPDX-License-Identifier: EPL-2.0
import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import javax.lang.model.type.*;
import javax.tools.*;

/** Every + - * (binary), += -= *= and ++/-- whose operand or result type is int, long, short, byte or char
 *  (or a boxed Integer/Long), with operand types and a context tag.
 *  Columns: file:line, kind, result type, left type, right type, context, source text (first 120 chars).
 *  Usage: java -cp <cp> IntOps.java <classpath> <src dir>... */
public final class IntOps {
  static final Set<String> INTISH = Set.of("int", "long", "short", "byte", "char", "java.lang.Integer",
      "java.lang.Long", "java.lang.Short", "java.lang.Byte", "java.lang.Character");

  public static void main(final String[] args) throws IOException {
    List<Path> files = new ArrayList<>();
    for (int i = 1; i < args.length; i++) {
      try (Stream<Path> walk = Files.walk(Path.of(args[i]))) {
        walk.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
      }
    }
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    StandardJavaFileManager fm = compiler.getStandardFileManager(d -> { }, null, null);
    JavacTask task = (JavacTask) compiler.getTask(null, fm, d -> { }, List.of("-proc:none", "-cp", args[0],
        "-XDshould-stop.at=FLOW", "-Xmaxerrs", "100000"), null, fm.getJavaFileObjectsFromPaths(files));
    Iterable<? extends CompilationUnitTree> trees = task.parse();
    task.analyze();
    Trees t = Trees.instance(task);
    for (CompilationUnitTree unit : trees) {
      String src;
      try { src = unit.getSourceFile().getCharContent(true).toString(); } catch (IOException e) { continue; }
      new TreePathScanner<Void, Void>() {
        String ty(Tree n) {
          TypeMirror m = t.getTypeMirror(new TreePath(getCurrentPath(), n));
          return m == null ? "?" : m.toString();
        }
        String context() {
          TreePath p = getCurrentPath();
          Tree prev = p.getLeaf();
          for (TreePath q = p.getParentPath(); q != null; q = q.getParentPath()) {
            Tree l = q.getLeaf();
            if (l instanceof ForLoopTree f) {
              final Tree pv = prev; if (f.getUpdate().stream().anyMatch(x -> x == pv || x.getExpression() == pv)) return "for-update";
              if (f.getCondition() == prev) return "for-cond";
              if (f.getInitializer().contains(prev)) return "for-init";
              return "in-loop";
            }
            if (l instanceof ArrayAccessTree a && a.getIndex() == prev) return "array-index";
            if (l instanceof NewArrayTree na && na.getDimensions().contains(prev)) return "array-dim";
            if (l instanceof MethodInvocationTree mi && mi.getArguments().contains(prev)) {
              String sel = mi.getMethodSelect().toString();
              if (sel.endsWith(".get") || sel.endsWith(".set") || sel.endsWith(".add") || sel.endsWith(".remove")
                  || sel.endsWith(".subList") || sel.endsWith(".listIterator") || sel.endsWith(".charAt")
                  || sel.endsWith(".substring")) return "index-arg";
            }
            if (l instanceof ExpressionStatementTree && q.getParentPath() != null && q.getParentPath().getLeaf() instanceof ForLoopTree) { prev = l; continue; }
            if (l instanceof StatementTree || l instanceof MethodTree || l instanceof ClassTree) break;
            prev = l;
          }
          return "-";
        }
        void emit(Tree node, String kind, String res, String l, String r) {
          if (!(INTISH.contains(res) || INTISH.contains(l) && !kind.startsWith("BIN_"))) return;
          long pos = t.getSourcePositions().getStartPosition(unit, node);
          long end = t.getSourcePositions().getEndPosition(unit, node);
          long line = unit.getLineMap().getLineNumber(pos);
          String text = pos >= 0 && end > pos ? src.substring((int) pos, (int) Math.min(end, pos + 120)) : "";
          System.out.println(unit.getSourceFile().getName() + ":" + line + "\t" + kind + "\t" + res + "\t" + l + "\t"
              + r + "\t" + context() + "\t" + text.replaceAll("\\s+", " "));
        }
        @Override public Void visitBinary(final BinaryTree n, final Void u) {
          switch (n.getKind()) {
            case PLUS, MINUS, MULTIPLY -> emit(n, "BIN_" + n.getKind().name(), ty(n), ty(n.getLeftOperand()),
                ty(n.getRightOperand()));
            default -> { }
          }
          return super.visitBinary(n, u);
        }
        @Override public Void visitCompoundAssignment(final CompoundAssignmentTree n, final Void u) {
          switch (n.getKind()) {
            case PLUS_ASSIGNMENT, MINUS_ASSIGNMENT, MULTIPLY_ASSIGNMENT -> emit(n, n.getKind().name(), ty(n.getVariable()), ty(n.getVariable()),
                ty(n.getExpression()));
            default -> { }
          }
          return super.visitCompoundAssignment(n, u);
        }
        @Override public Void visitUnary(final UnaryTree n, final Void u) {
          switch (n.getKind()) {
            case PREFIX_INCREMENT, POSTFIX_INCREMENT, PREFIX_DECREMENT, POSTFIX_DECREMENT -> {
              String k = n.getKind().name();
              emit(n, k.contains("INCREMENT") ? "INC" : "DEC", ty(n.getExpression()), ty(n.getExpression()), "-");
            }
            case UNARY_MINUS -> emit(n, "NEG", ty(n), ty(n.getExpression()), "-");
            default -> { }
          }
          return super.visitUnary(n, u);
        }
      }.scan(unit, null);
    }
  }
}
```
