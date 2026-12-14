// SPDX-License-Identifier: EPL-2.0
import java.util.*;
import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.options.*; import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.util.*;
import org.eclipse.elk.graph.*; import org.eclipse.elk.graph.properties.*; import org.eclipse.elk.graph.util.*;
/** C1: an individual spacing whose key is present with a null value (T3). */
public class Spacing {
  static LNode node(LGraph g, Layer l) { LNode n = new LNode(g); n.setType(LNode.NodeType.NORMAL); n.setLayer(l); return n; }
  static void show(String name, IndividualSpacings is, IProperty<Double> p) {
    LGraph g = new LGraph(); Layer l = new Layer(g); g.getLayers().add(l); LNode a = node(g, l), b = node(g, l);
    g.setProperty(p, 7.0); a.setProperty(LayeredOptions.SPACING_INDIVIDUAL, is);
    System.out.print(name + " has=" + is.hasProperty(p) + " get=" + is.getProperty(p));
    try { Spacings s = new Spacings(g); System.out.println(" vertical=" + s.getVerticalSpacing(a, b) + " self=" + s.getVerticalSpacing(a, a) + " horizontal=" + s.getHorizontalSpacing(a, a)); }
    catch (Throwable t) { System.out.println(" " + t); }
  }
  public static void main(String[] x) {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    IProperty<Double> p = LayeredOptions.SPACING_NODE_NODE;
    ElkNode holder = ElkGraphUtil.createGraph(); holder.getProperties().put(p, null); // as an .elkt `spacing.nodeNode: null` leaves it
    IndividualSpacings copied = new IndividualSpacings(); copied.copyProperties(holder); show("copied null", copied, p);
    IndividualSpacings set = new IndividualSpacings(); set.setProperty(p, 3.0); show("3.0", set, p);
    for (String text : List.of("org.eclipse.elk.spacing.nodeNode:null", "org.eclipse.elk.spacing.nodeNode: null", "org.eclipse.elk.spacing.nodeNode:3")) {
      try { IndividualSpacings parsed = new IndividualSpacings(); parsed.parse(text); show("parse '" + text + "'", parsed, p); } catch (Throwable t) { System.out.println("parse '" + text + "' " + t); }
    }
  }
}
