<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: int32-wrap-audit (issue #122, 2026-11-26)

The planning note `.agent-notes/int32-wrap-audit-planning.md` holds `IntOps.java` (the operator listing), used
unchanged. The tables and their summary are in `plans/int32-wrap-audit/sites/`.

## Observation: the operator listing cannot show library calls that add ints

- **Context**: Reading the hyperedge cycle detector's converted subtractions (T6).
- **Finding**: `IntOps.java` visits `BinaryTree`, `CompoundAssignmentTree` and `UnaryTree`. Java code also adds `int`s
  through calls: `IntStream.sum()`, `Integer.sum`, `Collectors.summingInt`, `Math.*Exact` and `Math.abs(int)`.
  `IntCalls.java` (below; same classpath and directories as `IntOps.java`) lists them by resolved method: 4
  `IntStream.sum()` (all in `HyperEdgeCycleDetector.java:104-126`, ported as one `reduce`) and 12 `Math.abs(int)` in 6
  files; none of the others at `8bca22f4`.
- **Impact**: An audit of an arithmetic construct needs the method-call companion of the operator listing. The sum is
  converted (#122); `Math.abs(int)` is #192.
- **Confidence**: High

## Observation: a wrapped operand can expose a second Java exception the port does not raise

- **Context**: Converting `index + 1` (`AbstractRandomListAccessor.java:63`) and three array sizes.
- **Finding**: After the wrap, the Java's next statement throws: `list.get(Integer.MAX_VALUE)` is an
  `IndexOutOfBoundsException` ("Index 2147483647 out of bounds for length 0", JVM probe on JDK 21.0.1), and
  `new T[negative]` is a `NegativeArraySizeException` whose message is the size. The port read `undefined` in the first
  case and threw `RangeError` in the second. Before the conversion neither path was reachable (the bare forms pushed
  2^31 elements or asked for a multi-gigabyte array).
- **Impact**: When a conversion changes which statement runs next, read the Java's next statement for its exception.
  `docs/translation-rules.md` § 6.7 already has the array-size rule; three sites now apply it.
- **Confidence**: High

## Observation: a wrap case must not assert a shim's own message

- **Context**: Two wrap cases written by a group agent asserted `Random.nextInt`'s `RangeError` text.
- **Finding**: `src/java/util/Random.ts:64-66` throws `RangeError("bound must be a positive 32-bit integer: …")` where
  the JVM throws `IllegalArgumentException("bound must be positive")` (probe). A wrap case that asserts the port's
  text freezes it (AD-13). A `Random` subclass that records the bound lets the case assert the JLS-derived bound
  alone (`RandomGraphGenerator.test.ts` `BoundRecorder`, `RandomGraphGeneratorElements.test.ts` `DrawOne`).
- **Impact**: For a wrapped value that only reaches a shim's guard, observe the argument, not the guard's message.
  The shim's exception class is #193 (`needs-ruling`).
- **Confidence**: High

## Observation: an `Int32Array` element store is already a Java `int` assignment

- **Context**: Classifying `indeg[i] += priority + 1` in `GreedyCycleBreaker.ts`.
- **Finding**: A typed-array store applies ToInt32, and a bare double sum of int32 values is exact (below 2^53), so
  the stored value is congruent mod 2^32 with the Java's wrapped result. A read that is compared before any store
  (`outdeg[i] - indeg[i]`) still needs `Int32.sub`.
- **Impact**: Rows that only store into an `Int32Array` are `already Int32`; rows that compute and compare are not.
- **Confidence**: High

## Observation: prettier's wrapping of `Int32` calls can break the complexity gate

- **Context**: `npm run complexity` after the conversions.
- **Finding**: `Int32.add(a, f(b, c))` is longer than `a + f(b, c)`, and prettier's line breaks count as NLOC. Three
  limits broke (two functions at 31 and 33 NLOC, one file at 504 lines). A local for the call result, a destructured
  constant pair, or a three-line module helper for a repeated Java expression (`absDiff`) restored them without
  moving a method boundary.
- **Impact**: Run `npm run complexity` after any batch of `Int32` conversions, not only at the end.
- **Confidence**: High

## Observation: table line references drift when the same pass adds an import

- **Context**: Checking the group tables' TS `file:line` cells (T6).
- **Finding**: The group agents wrote some references before adding `import * as Int32` to the same file, so they
  were one line short. A script that requires a wrap form (`Int32`, `d2i`, `Int64`, an aliased `add(`) on each line a
  `converted` or `already Int32` row names found them (6 of 337); kept rows need the operator on the line (43 moved).
- **Impact**: Ask table writers to take line numbers after formatting, and check them by script. #186 asks for a
  permanent check of this kind for the committed tables a test reads; tables under `plans/` are outside its scope.
- **Confidence**: Medium (the kept rows of unchanged files were not rechecked)

## `IntCalls.java`

Run as `IntOps.java` (`.agent-notes/int32-wrap-audit-planning.md` § Program and run), with `IntCalls.java` in place of
`IntOps.java`. Columns: `file:line`, resolved method.

```java
// SPDX-License-Identifier: EPL-2.0
import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import javax.lang.model.element.*;
import javax.tools.*;

/** Library calls that do int arithmetic: IntStream.sum, Math.abs(int), Integer.sum, Collectors.summingInt, *Exact.
 *  Usage: java -cp <cp> IntCalls.java <classpath> <src dir>... */
public final class IntCalls {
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
      new TreePathScanner<Void, Void>() {
        @Override public Void visitMethodInvocation(final MethodInvocationTree n, final Void u) {
          Element e = t.getElement(getCurrentPath());
          if (e instanceof ExecutableElement ex) {
            String owner = ex.getEnclosingElement().toString();
            String name = ex.getSimpleName().toString();
            String sig = ex.getParameters().stream().map(p -> p.asType().toString()).collect(Collectors.joining(","));
            boolean hit = owner.equals("java.util.stream.IntStream") && (name.equals("sum"))
                || owner.equals("java.lang.Math") && (name.equals("abs") && sig.equals("int") || name.endsWith("Exact"))
                || owner.equals("java.lang.Integer") && (name.equals("sum"))
                || owner.equals("java.util.stream.Collectors") && name.equals("summingInt");
            if (hit) {
              long pos = t.getSourcePositions().getStartPosition(unit, n);
              System.out.println(unit.getSourceFile().getName() + ":" + unit.getLineMap().getLineNumber(pos) + "\t"
                  + owner + "." + name + "(" + sig + ")");
            }
          }
          return super.visitMethodInvocation(n, u);
        }
        @Override public Void visitMemberReference(final MemberReferenceTree n, final Void u) {
          Element e = t.getElement(getCurrentPath());
          if (e instanceof ExecutableElement ex && ex.getEnclosingElement().toString().equals("java.lang.Integer")
              && ex.getSimpleName().contentEquals("sum")) {
            long pos = t.getSourcePositions().getStartPosition(unit, n);
            System.out.println(unit.getSourceFile().getName() + ":" + unit.getLineMap().getLineNumber(pos) + "\tInteger::sum");
          }
          return super.visitMemberReference(n, u);
        }
      }.scan(unit, null);
    }
  }
}
```
