<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: value-equals-audit (issue #121, 2026-11-26)

The planning note `.agent-notes/value-equals-audit-planning.md` holds the enumeration programs as planned; the final
versions are in `plans/value-equals-audit/audit/README.md` § Programs.

## Oracle probe for rows C1, O11.1 and O14.1

`$TMPDIR/v121/ProbeC1.java`, run without `-ea` on the oracle classpath (`8bca22f4`, patches 0001-0004, JDK 21.0.1):

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c \
  'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')
nice -n 10 java -cp "$CP" ProbeC1.java
```

```java
// SPDX-License-Identifier: EPL-2.0
import java.util.ArrayList;
import java.util.List;
import org.eclipse.elk.core.data.LayoutAlgorithmData;
import org.eclipse.elk.core.data.LayoutCategoryData;
import org.eclipse.elk.core.data.LayoutOptionData;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.ElkUtil;
import org.eclipse.elk.core.validation.GraphIssue;
import org.eclipse.elk.core.validation.GraphValidator;
import org.eclipse.elk.core.validation.IValidatingGraphElementVisitor;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.Property;
import org.eclipse.elk.graph.util.ElkGraphUtil;

/** Oracle values for audit rows C1 (GraphValidator's validator cache) and O11.1/O14.1 (equals of a non-IProperty). */
public class ProbeC1 {
  static int constructed = 0;

  /** Reports every element that has an identifier, with the tag of the subclass. */
  public abstract static class Tagging implements IValidatingGraphElementVisitor {
    private final List<GraphIssue> issues = new ArrayList<>();
    private final String tag;
    Tagging(final String tag) { this.tag = tag; constructed++; }
    @Override public void visit(final ElkGraphElement element) {
      if (element.getIdentifier() != null) {
        issues.add(new GraphIssue(element, tag, GraphIssue.Severity.ERROR));
      }
    }
    @Override public List<GraphIssue> getIssues() { return issues; }
  }
  public static class First extends Tagging { public First() { super("FIRST"); } }
  public static class Second extends Tagging { public Second() { super("SECOND"); } }

  static LayoutAlgorithmData algorithm(final String id, final Class<? extends IValidatingGraphElementVisitor> v) {
    LayoutAlgorithmData.Builder b = new LayoutAlgorithmData.Builder().id(id);
    return (v == null ? b : b.validatorClass(v)).create();
  }

  /** root (rootData) > node "s" (subData) > node "l". */
  static String run(final LayoutAlgorithmData rootData, final LayoutAlgorithmData subData) {
    constructed = 0;
    ElkNode root = ElkGraphUtil.createGraph();
    ElkNode sub = ElkGraphUtil.createNode(root);
    sub.setIdentifier("s");
    ElkGraphUtil.createNode(sub).setIdentifier("l");
    root.setProperty(CoreOptions.RESOLVED_ALGORITHM, rootData);
    sub.setProperty(CoreOptions.RESOLVED_ALGORITHM, subData);
    GraphValidator validator = new GraphValidator();
    ElkUtil.applyVisitors(root, validator);
    return "constructed=" + constructed + " issues=" + validator.getIssues();
  }

  public static void main(final String[] args) {
    // (b) iteration order of two distinct algorithms: the root's validator is created first
    System.out.println("order b,a: " + run(algorithm("b", First.class), algorithm("a", Second.class)));
    System.out.println("order a,b: " + run(algorithm("a", First.class), algorithm("b", Second.class)));
    System.out.println("order layered,force: " + run(algorithm("org.eclipse.elk.layered", First.class),
        algorithm("org.eclipse.elk.force", Second.class)));
    System.out.println("order force,layered: " + run(algorithm("org.eclipse.elk.force", First.class),
        algorithm("org.eclipse.elk.layered", Second.class)));
    // (a) two instances with one id
    System.out.println("equal ids, both First: " + run(algorithm("x", First.class), algorithm("x", First.class)));
    System.out.println("equal ids, second has no validator: " + run(algorithm("x", First.class), algorithm("x", null)));
    System.out.println("equal ids, second has Second: " + run(algorithm("x", First.class), algorithm("x", Second.class)));

    // O11.1 / O14.1: equals of an object that has getId() but is not an IProperty
    LayoutAlgorithmData algo = algorithm("x", null);
    LayoutCategoryData category = new LayoutCategoryData.Builder().id("x").create();
    Property<Object> property = new Property<>("x");
    LayoutOptionData option = new LayoutOptionData.Builder().id("x").create();
    System.out.println("Property.equals(Property)=" + property.equals(new Property<Object>("x"))
        + " Property.equals(LayoutOptionData)=" + property.equals(option)
        + " Property.equals(LayoutAlgorithmData)=" + property.equals(algo)
        + " Property.equals(LayoutCategoryData)=" + property.equals(category));
    System.out.println("LayoutOptionData.equals(Property)=" + option.equals(property)
        + " LayoutOptionData.equals(LayoutAlgorithmData)=" + option.equals(algo)
        + " LayoutOptionData.equals(LayoutCategoryData)=" + option.equals(category));
  }
}
```

Output:

```text
order b,a: constructed=2 issues=[ERROR: SECOND (Root Node > Node s), ERROR: SECOND (Root Node > Node s > Node l), ERROR: FIRST (Root Node > Node s)]
order a,b: constructed=2 issues=[ERROR: FIRST (Root Node > Node s), ERROR: SECOND (Root Node > Node s), ERROR: SECOND (Root Node > Node s > Node l)]
order layered,force: constructed=2 issues=[ERROR: SECOND (Root Node > Node s), ERROR: SECOND (Root Node > Node s > Node l), ERROR: FIRST (Root Node > Node s)]
order force,layered: constructed=2 issues=[ERROR: FIRST (Root Node > Node s), ERROR: SECOND (Root Node > Node s), ERROR: SECOND (Root Node > Node s > Node l)]
equal ids, both First: constructed=1 issues=[ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s > Node l)]
equal ids, second has no validator: constructed=1 issues=[ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s > Node l)]
equal ids, second has Second: constructed=1 issues=[ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s), ERROR: FIRST (Root Node > Node s > Node l)]
Property.equals(Property)=true Property.equals(LayoutOptionData)=true Property.equals(LayoutAlgorithmData)=false Property.equals(LayoutCategoryData)=false
LayoutOptionData.equals(Property)=true LayoutOptionData.equals(LayoutAlgorithmData)=false LayoutOptionData.equals(LayoutCategoryData)=false
```

## Observation: the `tsc` language server's default hover glues the doc comment to the signature

- **Context**: Typing 7,536 equality sites with `textDocument/hover` (`lsp-types.mjs`, audit README § Programs).
- **Finding**: With `capabilities: {}` the server answers `{ kind: 'plaintext' }`, and the value is the signature
  followed by the JSDoc text with no separator (`…: Direction` + `leftward horizontal layout.`). With
  `capabilities.textDocument.hover.contentFormat: ['markdown']` the signature comes fenced in a `typescript` block and
  the doc follows it. A hover on the constructor name of `new Map(...)`/`new Set(...)` shows the instantiated
  signature (`var Set: new <LNode>(iterable?: …) => Set<LNode>`), which gives the key type of an untyped `new`.
- **Impact**: Ask for markdown and parse the fenced block. Arithmetic operands (`length - 1`) and parenthesised
  conditions have no hover (82 of 14,736 operands).
- **Confidence**: High

## Observation: two blind spots of a hover-typed site list

- **Context**: The item 3 table agent checked `ts-typed.tsv` against the unfiltered operand list.
- **Finding**: A hover prints a type alias under its alias name (`NodeMap` for `JavaHashMap<KVector, Node>` in
  `src/alg/spore/ElkGraphImporter.ts`), so a filter on class names misses the site. A class whose TS file name differs
  from the Java class name (`LinearSegmentsNodePlacerLinearSegment.ts`) is found by type name only, not by path.
- **Impact**: A class-name filter over hover types needs a second pass: search the declarations of container types and
  type aliases by name.
- **Confidence**: High

## Observation: `GraphValidator` has no caller in the port outside its test

- **Context**: Deciding whether audit row C1 (inventory V5) is reachable.
- **Finding**: `grep -rn "GraphValidator\b" src` finds the class and `GraphValidator.test.ts` only; `src/index.ts` does
  not export it. Its one Java caller is `core.service/…/DiagramLayoutEngine.java:306`, a bundle outside the 18. No
  in-tree algorithm declares a validator class (no `.melk` file has `validator`).
- **Impact**: A behaviour difference in `GraphValidator` shows only in its own test today. It will show in a layout
  path once something wires validation in (the wrapper layer of AD-14, for example).
- **Confidence**: High

## Observation: `grep 'boolean equals('` gives 20 files and 21 declarations

- **Context**: #121 says "20 classes"; `docs/translation-rules.md` § 6.1 says 21 overrides.
- **Finding**: Both are right. `core/…/util/ExclusiveBounds.java` holds two nested classes, each with `equals` and
  `hashCode`, so `grep -rl` lists 20 files and `grep -rn` lists 21 lines.
- **Impact**: Count declarations, not files, when comparing with § 6.1.
- **Confidence**: High

## Observation: `isIProperty` is a `getId` duck type, and two tests pin it

- **Context**: Audit rows O11.1 and O14.1, filed as #191.
- **Finding**: `Property.equals` and `LayoutOptionData.equals` use `isIProperty` (`src/graph/properties/Property.ts:14`)
  for Java's `instanceof IProperty<?>`. It accepts any object with a `getId` function, so a `LayoutAlgorithmData` or
  `LayoutCategoryData` with an equal id compares equal (Java: not equal; oracle values in the probe output above).
  `Property.test.ts:281` pins the duck type and `:207-214` pins equality with a plain four-method object.
- **Impact**: A change to the guard is a ruling (#191), not a drive-by fix.
- **Confidence**: High
