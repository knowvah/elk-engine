// SPDX-License-Identifier: EPL-2.0
import java.util.*; import java.lang.reflect.*;
import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.options.*; import org.eclipse.elk.alg.layered.p1cycles.*;
import org.eclipse.elk.alg.layered.p4nodes.*; import org.eclipse.elk.alg.layered.p4nodes.bk.*; import org.eclipse.elk.alg.layered.intermediate.preserveorder.*;
import org.eclipse.elk.alg.layered.intermediate.wrapping.*; import org.eclipse.elk.core.options.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.core.data.*;
import org.eclipse.elk.graph.properties.*;
/** The results of Direct.java's controls: the states with the unboxed properties set (T2). */
public class Controls {
  interface S { void run() throws Throwable; }
  static void run(String n, S s) { try { s.run(); System.out.println(n+": no throw"); } catch (Throwable t) { if (t instanceof InvocationTargetException) { t=t.getCause(); } System.out.println(n+": "+t.getClass().getName()+": "+t.getMessage()); int i=0; for (var e: t.getStackTrace()) if (e.getClassName().contains("elk") && i++<3) System.out.println("    at "+e);} }
  static LGraph base() { LGraph g=new LGraph(); g.setProperty(InternalProperties.GRAPH_PROPERTIES, EnumSet.noneOf(GraphProperties.class)); g.setProperty(InternalProperties.RANDOM,new Random(1)); g.setProperty(InternalProperties.SPACINGS,new Spacings(g)); return g; }
  static LNode node(LGraph g, Integer mo){ LNode n=new LNode(g); n.setType(LNode.NodeType.NORMAL); if(mo!=null) { n.setProperty(InternalProperties.MODEL_ORDER,mo); } g.getLayerlessNodes().add(n); return n; }
  static LEdge edge(LNode a, LNode b){ LPort p=new LPort(); p.setNode(a); p.setSide(PortSide.EAST); LPort q=new LPort(); q.setNode(b); q.setSide(PortSide.WEST); LEdge e=new LEdge(); e.setSource(p); e.setTarget(q); return e; }
  static LGraph cyc(Integer max, Integer cb, boolean group){ LGraph g=base(); LNode a=node(g,0), b=node(g,1); edge(a,b); edge(b,a); if(max!=null) { g.setProperty(InternalProperties.MAX_MODEL_ORDER_NODES,max); } if(cb!=null) { g.setProperty(InternalProperties.CB_NUM_MODEL_ORDER_GROUPS,cb); }
    if(group) { g.setProperty(LayeredOptions.CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_GROUP_ORDER_STRATEGY, GroupOrderStrategy.ENFORCED); } return g; }
  static LGraph chain(int n, List<Integer> cuts, CuttingStrategy cs, ValidifyStrategy v, boolean improve){ LGraph g=base(); LNode prev=null; for(int i=0;i<n;i++){ Layer l=new Layer(g); g.getLayers().add(l); LNode x=new LNode(g); x.setType(LNode.NodeType.NORMAL); x.getSize().x=30; x.getSize().y=30; x.setLayer(l); if(prev!=null) { edge(prev,x); } prev=x; }
    g.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY,cs); g.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS,cuts); g.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY,v); g.setProperty(LayeredOptions.WRAPPING_MULTI_EDGE_IMPROVE_CUTS,improve); return g; }
  static LGraph layered(){ LGraph g=base(); Layer l0=new Layer(g), l1=new Layer(g); g.getLayers().add(l0); g.getLayers().add(l1); LNode a=new LNode(g), b=new LNode(g); for (LNode n: List.of(a,b)) { n.setType(LNode.NodeType.NORMAL); n.getSize().x=30;n.getSize().y=30; } a.setLayer(l0); b.setLayer(l1); edge(a,b); return g; }
  static String edges(LGraph g){ StringBuilder b=new StringBuilder(); for (LNode n: g.getLayerlessNodes()) { for (LEdge e: n.getOutgoingEdges()) { b.append(" ").append(n.getProperty(InternalProperties.MODEL_ORDER)).append("->").append(e.getTarget().getNode().getProperty(InternalProperties.MODEL_ORDER)).append(e.getProperty(InternalProperties.REVERSED)?"r":""); } } return b+" cyclic="+g.getProperty(InternalProperties.CYCLIC); }
  static String ys(LGraph g){ StringBuilder b=new StringBuilder(); for (Layer l: g.getLayers()) { for (LNode n: l.getNodes()) { b.append(" ").append(n.getPosition().y); } } return b.toString(); }
  public static void main(String[] x) throws Throwable {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    var m=new NullElkProgressMonitor();
    for (Integer cb : new Integer[]{1,null}) for (boolean group : new boolean[]{false,true}) {
      var ps=new LinkedHashMap<String, java.util.function.Consumer<LGraph>>();
      ps.put("greedyMO", g->new GreedyModelOrderCycleBreaker().process(g,m)); ps.put("sccNT", g->new SCCNodeTypeCycleBreaker().process(g,m));
      ps.put("bfs", g->new BFSNodeOrderCycleBreaker().process(g,m)); ps.put("dfs", g->new DFSNodeOrderCycleBreaker().process(g,m));
      ps.forEach((n,p)->run(n+" max=2 cb="+cb+" group="+group, ()->{ LGraph g=cyc(2,cb,group); p.accept(g); System.out.print(edges(g)+" "); }));
    }
    run("sccNT max=2 cb=null acyclic", ()->{ LGraph g=base(); LNode a=node(g,0), b=node(g,1); edge(a,b); g.setProperty(InternalProperties.MAX_MODEL_ORDER_NODES,2); new SCCNodeTypeCycleBreaker().process(g,m); System.out.print(edges(g)+" "); });
    run("sccNT max=null cb=null acyclic", ()->{ LGraph g=base(); LNode a=node(g,0), b=node(g,1); edge(a,b); new SCCNodeTypeCycleBreaker().process(g,m); });
    for (boolean f : new boolean[]{true,false}) { run("bk "+f, ()->{LGraph g=layered(); g.setProperty(LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES,f); new BKNodePlacer().process(g,m); System.out.print(ys(g)+" ");});
      run("ns "+f, ()->{LGraph g=layered(); g.setProperty(LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES,f); new NetworkSimplexPlacer().process(g,m); System.out.print(ys(g)+" ");}); }
  }
}
