// SPDX-License-Identifier: EPL-2.0
import java.util.*;
import org.eclipse.elk.alg.layered.graph.*;
import org.eclipse.elk.alg.layered.intermediate.wrapping.*;
import org.eclipse.elk.alg.layered.options.*;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.PortSide;

/** `GraphStats.java:311`: a null element of `WRAPPING_VALIDIFY_FORBIDDEN_INDICES` on a chain of five 30 x 30 nodes. */
public class Forbidden {
  static LGraph chain() {
    LGraph g = new LGraph();
    LNode prev = null;
    for (int i = 0; i < 5; i++) {
      Layer l = new Layer(g);
      g.getLayers().add(l);
      LNode n = new LNode(g);
      n.setType(LNode.NodeType.NORMAL);
      n.getSize().x = 30;
      n.getSize().y = 30;
      n.setLayer(l);
      if (prev != null) {
        LPort p = new LPort();
        p.setNode(prev);
        p.setSide(PortSide.EAST);
        LPort q = new LPort();
        q.setNode(n);
        q.setSide(PortSide.WEST);
        LEdge e = new LEdge();
        e.setSource(p);
        e.setTarget(q);
      }
      prev = n;
    }
    return g;
  }

  public static void main(String[] args) {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    for (List<Integer> forbidden : List.of(Arrays.asList(2), Arrays.asList((Integer) null), Arrays.asList(2, null))) {
      LGraph g = chain();
      g.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, forbidden);
      GraphStats stats = new GraphStats(g);
      for (int call = 1; call <= 2; call++) {
        try {
          System.out.println(forbidden + " call " + call + " " + Arrays.toString(stats.getCutsAllowed()));
        } catch (Throwable t) {
          System.out.println(forbidden + " call " + call + " " + t + "\n    at " + t.getStackTrace()[0]);
        }
      }
    }
  }
}
