<!-- SPDX-License-Identifier: EPL-2.0 -->

# forster-null-barycenter: planning observations (issue #117)

## Observation: a JVM probe for a p3order state needs no reflection

- **Context**: getting the HotSpot NPE message for a null barycenter at `ForsterConstraintResolver.java:240`.
- **Finding**: `ForsterConstraintResolver`, its constructor, `initAtLayerLevel`, `initAtNodeLevel(int, int, LNode[][])`,
  `getBarycenterStates()` and the public field `BarycenterState.barycenter` are all public. A single-file program run
  by the JDK source launcher reaches the state with no reflection. The classpath is the oracle jars of
  `oracle-build.json`, plus the newest `com.google.guava`, `com.google.guava.failureaccess`, `org.eclipse.emf.common`
  and `org.eclipse.emf.ecore` jars under `~/.m2/repository/p2/osgi/bundle/<bsn>/<version>/`.
- **Impact**: the message for an unreachable unboxing can come from the JVM in a minute, with no recorder change.
- **Confidence**: High (run at planning; output in the journal's `plan` rows).

Probe source (as run; T1 extends it to D3's four cases):

```java
import java.util.*;
import org.eclipse.elk.alg.layered.graph.*;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.p3order.ForsterConstraintResolver;
public class Probe117 {
  public static void main(String[] a) throws Exception {
    LGraph g = new LGraph();
    g.setProperty(InternalProperties.IN_LAYER_SUCCESSOR_CONSTRAINTS_BETWEEN_NON_DUMMIES, false);
    Layer layer = new Layer(g); g.getLayers().add(layer); layer.id = 0;
    LNode[] ns = new LNode[2];
    for (int i = 0; i < 2; i++) { LNode n = new LNode(g); n.setType(LNode.NodeType.NORMAL); n.setLayer(layer); n.id = i;
      n.setProperty(InternalProperties.IN_LAYER_SUCCESSOR_CONSTRAINTS, new ArrayList<>()); ns[i] = n; }
    LNode[][] order = { ns };
    ForsterConstraintResolver r = new ForsterConstraintResolver(order);
    r.initAtLayerLevel(0, order); r.initAtNodeLevel(0, 0, order); r.initAtNodeLevel(0, 1, order);
    r.getBarycenterStates()[0][0].barycenter = 1.0; // node 1 left null
    try { r.processConstraints(new ArrayList<>(Arrays.asList(ns))); System.out.println("no throw"); }
    catch (Throwable t) { System.out.println(t.getClass().getName() + ": " + t.getMessage());
      for (StackTraceElement e : t.getStackTrace()) { if (e.getClassName().contains("Forster")) System.out.println("  at " + e); } }
  }
}
```

Run: `java [-ea] -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -cp "<classpath>" Probe117.java`.

## Observation: docs/translation-rules.md has no row for null unboxing

- **Context**: queue policy "fix the class": find the rule for the construct.
- **Finding**: `src/java/lang/Unbox.ts` implements the rule (D10 `TypeError`, HotSpot message) at 41 call sites, and
  `docs/conformance.md` cites it, but `docs/translation-rules.md` never mentions unboxing.
- **Impact**: D4's audit issue carries a drafted row. Until it lands, a port may write `!` on a value that can be null
  with no rule against it.
- **Confidence**: High (`grep -in unbox docs/translation-rules.md`: no match).
