// SPDX-License-Identifier: EPL-2.0
import java.util.*; import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.graph.LNode.NodeType; import org.eclipse.elk.alg.layered.options.*;
import org.eclipse.elk.alg.layered.p4nodes.bk.*; import org.eclipse.elk.alg.layered.p4nodes.bk.BKAlignedLayout.*; import org.eclipse.elk.alg.layered.intermediate.*; import org.eclipse.elk.alg.layered.intermediate.greedyswitch.*;
import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.options.*; import org.eclipse.elk.core.util.*;
/** States of alg.layered that only public constructors, setters and methods build: an unboxed map miss or an unset array slot. */
public class Lookups {
  interface Act { Object run() throws Exception; }
  static void run(String name, Act act) {
    String end; try { end = "ok " + act.run(); } catch (Throwable t) { StackTraceElement[] s = t.getStackTrace(); end = t.getClass().getName() + ": " + t.getMessage() + " @ " + s[0].getFileName() + ":" + s[0].getLineNumber() + " " + s[1].getFileName() + ":" + s[1].getLineNumber(); }
    System.out.println(name + " | " + end); }
  static LGraph g; static List<LNode> all;
  static void graph() { g = new LGraph(); g.setProperty(InternalProperties.SPACINGS, new Spacings(g)); all = new ArrayList<>(); }
  static Layer layer() { Layer l = new Layer(g); g.getLayers().add(l); return l; }
  static LNode node(Layer l) { LNode n = new LNode(g); n.id = all.size(); n.getSize().y = 10; if (l != null) { n.setLayer(l); } all.add(n); return n; }
  static LPort port(LNode n, PortSide s) { LPort p = new LPort(); p.setSide(s); p.setNode(n); return p; }
  static LEdge edge(LNode a, LNode b) { LEdge e = new LEdge(); e.setSource(port(a, PortSide.EAST)); e.setTarget(port(b, PortSide.WEST)); return e; }
  static LNode[][] order() { return g.getLayers().stream().map(l -> l.getNodes().toArray(new LNode[0])).toArray(LNode[][]::new); }
  static void cache() { for (LNode n : all) n.cachePortSides(); }
  /** K1: an edge over two layers, from free layer 0 to layer 2, or from layer 0 to free layer 2. */
  static void between(boolean adjacent) {
    for (int free : new int[]{0, 2}) { graph(); Layer[] l = {layer(), layer(), layer()}; LNode a = node(l[0]), b = node(l[0]), m = node(l[1]), c = node(l[2]), d = node(l[2]);
      if (adjacent) { edge(a, m); edge(b, m); edge(m, c); edge(m, d); } else { edge(a, c); edge(b, d); } cache();
      int f = free; run("K1 free layer " + free + (adjacent ? " adjacent" : " over two layers"), () -> { var k = new BetweenLayerEdgeTwoNodeCrossingsCounter(order(), f);
        if (f == 0) { k.countEasternEdgeCrossings(a, b); } else { k.countWesternEdgeCrossings(c, d); } return k.getUpperLowerCrossings() + " " + k.getLowerUpperCrossings(); }); } }
  /** K2: two north-south dummies of one node, the origin ports on the sides s1 and s2. */
  static void northSouth(PortSide s1, PortSide s2) { graph(); Layer l = layer(); LNode n = node(l); LPort[] o = {port(n, s1), port(n, s2)}; LNode[] d = {node(l), node(l)};
    for (int i = 0; i < 2; i++) { d[i].setType(NodeType.NORTH_SOUTH_PORT); d[i].setProperty(InternalProperties.ORIGIN, n); port(d[i], PortSide.EAST).setProperty(InternalProperties.ORIGIN, o[i]); } cache();
    run("K2 " + s1 + " " + s2, () -> { var k = new NorthSouthEdgeNeighbouringNodeCrossingsCounter(l.getNodes().toArray(new LNode[0])); k.countCrossings(d[0], d[1]); return k.getUpperLowerCrossings() + " " + k.getLowerUpperCrossings(); }); }
  /** K3, K4: a -> b -> c, one node per layer, b -> c marked, so the blocks are {a, b} and {c}; x is in no layer. The stages run before the call. */
  static BKAlignedLayout aligned(int stages) { graph(); LNode a = node(layer()), b = node(layer()), c = node(layer()); node(null); edge(a, b); LEdge bc = edge(b, c); edge(c, all.get(3));
    NeighborhoodInformation ni = NeighborhoodInformation.buildFor(g); nis = ni; BKAlignedLayout bal = new BKAlignedLayout(g, 4, VDirection.DOWN, HDirection.RIGHT); BKAligner al = new BKAligner(g, ni);
    if ((stages & 1) != 0) { al.verticalAlignment(bal, new HashSet<>(List.of(bc))); } if ((stages & 2) != 0) { al.insideBlockShift(bal); } if ((stages & 4) != 0) { new BKCompactor(g, ni).horizontalCompaction(bal); } return bal; }
  static NeighborhoodInformation nis;
  static void bk() { String[] names = {"fresh", "aligned", "", "aligned+shifted", "", "aligned+compacted", "", "all stages"};
    for (int st : new int[]{0, 1, 3, 5, 7}) { String n = names[st];
      run("K3 layoutSize " + n, () -> aligned(st).layoutSize());
      run("K3 calculateDelta " + n, () -> { var bal = aligned(st); LEdge e = all.get(0).getOutgoingEdges().iterator().next(); return bal.calculateDelta(e.getSource(), e.getTarget()); });
      run("K3 calculateDelta to x " + n, () -> { var bal = aligned(st); LEdge e = all.get(2).getOutgoingEdges().iterator().next(); return bal.calculateDelta(e.getSource(), e.getTarget()); });
      run("K3 calculateDelta from x " + n, () -> { var bal = aligned(st); LEdge e = all.get(2).getOutgoingEdges().iterator().next(); return bal.calculateDelta(e.getTarget(), e.getSource()); });
      run("K3 shiftBlock " + n, () -> { var bal = aligned(st); bal.shiftBlock(all.get(0), 5); return bal.layoutSize(); });
      if (st > 0) { run("K3 getMinY " + n, () -> aligned(st).getMinY(all.get(0))); run("K3 getMaxY " + n, () -> aligned(st).getMaxY(all.get(0)));
        run("K3 checkSpaceAbove " + n, () -> aligned(st).checkSpaceAbove(all.get(0), 5, nis)); run("K3 checkSpaceBelow " + n, () -> aligned(st).checkSpaceBelow(all.get(0), 5, nis));
        run("K3 threshold root " + n, () -> { var bal = aligned(st); var t = new ThresholdStrategy.SimpleThresholdStrategy(); t.init(bal, nis); t.finishBlock(all.get(0)); return t.calculateThreshold(Double.NEGATIVE_INFINITY, all.get(2), all.get(2)); });
        run("K3 threshold last " + n, () -> { var bal = aligned(st); var t = new ThresholdStrategy.SimpleThresholdStrategy(); t.init(bal, nis); t.finishBlock(all.get(2)); return t.calculateThreshold(Double.NEGATIVE_INFINITY, all.get(0), all.get(1)); }); } } }
  /** K5: node a (order 1) next to a label dummy; the label's other end, or a's first edge, leads to a node that is in no layer. */
  static void promotion(boolean ltr, boolean viaLabel, boolean layered) { graph(); g.setProperty(LayeredOptions.LAYERING_NODE_PROMOTION_STRATEGY, ltr ? NodePromotionStrategy.MODEL_ORDER_LEFT_TO_RIGHT : NodePromotionStrategy.MODEL_ORDER_RIGHT_TO_LEFT);
    Layer[] l = {layer(), layer(), layer(), layer()}; LNode a = node(ltr ? l[0] : l[3]); a.setProperty(InternalProperties.MODEL_ORDER, 1); LNode lab = node(ltr ? l[1] : l[2]); lab.setType(NodeType.LABEL); LNode p = node(ltr ? l[2] : l[1]); LNode q = node(ltr ? l[3] : l[0]); LNode x = layered ? q : node(null);
    if (viaLabel) { if (ltr) { edge(a, lab); edge(lab, x); } else { edge(x, lab); edge(lab, a); } }
    else { if (ltr) { edge(a, x); edge(p, lab); edge(lab, q); } else { edge(x, a); edge(lab, p); edge(q, lab); } }
    run("K5 " + (ltr ? "left to right " : "right to left ") + (viaLabel ? "label " : "own edge ") + (layered ? "in a layer" : "in no layer"), () -> { new NodePromotion().process(g, new NullElkProgressMonitor()); StringBuilder s = new StringBuilder(); for (Layer y : g.getLayers()) { s.append('['); for (LNode n : y.getNodes()) { s.append(all.indexOf(n)); } s.append(']'); } return s; }); }
  public static void main(String[] args) {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    between(true); between(false);
    northSouth(PortSide.NORTH, PortSide.NORTH); northSouth(PortSide.EAST, PortSide.SOUTH); northSouth(PortSide.SOUTH, PortSide.EAST); northSouth(PortSide.NORTH, PortSide.EAST); bk();
    for (boolean ltr : new boolean[]{true, false}) for (boolean lab : new boolean[]{true, false}) for (boolean in : new boolean[]{true, false}) promotion(ltr, lab, in); } }
