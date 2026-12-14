// SPDX-License-Identifier: EPL-2.0
import java.util.*; import java.lang.reflect.*;
import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.options.*; import org.eclipse.elk.alg.layered.p1cycles.*;
import org.eclipse.elk.alg.layered.p4nodes.*; import org.eclipse.elk.alg.layered.p4nodes.bk.*; import org.eclipse.elk.alg.layered.intermediate.preserveorder.*;
import org.eclipse.elk.alg.layered.intermediate.wrapping.*; import org.eclipse.elk.core.options.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.core.data.*;
import org.eclipse.elk.graph.properties.*;
public class Direct {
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
  public static void main(String[] x) throws Throwable {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    var m=new NullElkProgressMonitor();
    for (Integer[] v : new Integer[][]{{null,null},{2,null},{null,1},{2,1}}) { String t="max="+v[0]+" cb="+v[1]+" ";
      run("B2/3 greedyMO "+t, ()->new GreedyModelOrderCycleBreaker().process(cyc(v[0],v[1],false),m));
      run("B4/5 sccNT "+t, ()->new SCCNodeTypeCycleBreaker().process(cyc(v[0],v[1],false),m));
      run("B6 bfs "+t, ()->new BFSNodeOrderCycleBreaker().process(cyc(v[0],v[1],true),m));
      run("B7 dfs "+t, ()->new DFSNodeOrderCycleBreaker().process(cyc(v[0],v[1],true),m));
    }
    for (Integer max : new Integer[]{null,2}) run("B10 port max="+max, ()->{ LGraph g=base(); if(max!=null) { g.setProperty(InternalProperties.MAX_MODEL_ORDER_NODES,max); } LNode n=node(g,0), t1=node(g,1), t2=node(g,2); LEdge e1=edge(n,t1), e2=edge(n,t2); e1.setProperty(InternalProperties.MODEL_ORDER,0); e2.setProperty(InternalProperties.MODEL_ORDER,1); LPort p1=e1.getSource(), p2=e2.getSource(); p1.setProperty(InternalProperties.LONG_EDGE_TARGET_NODE,t1); p2.setProperty(InternalProperties.LONG_EDGE_TARGET_NODE,t2);
      int r=new ModelOrderPortComparator(g,new LNode[0],OrderingStrategy.PREFER_NODES,null,false).compare(p1,p2); System.out.print(" r="+r+" "); });
    run("B28 bk", ()->new BKNodePlacer().process(layered(),m));
    run("B29 ns", ()->new NetworkSimplexPlacer().process(layered(),m));
    run("B28 bk set", ()->{LGraph g=layered(); g.setProperty(LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES,true); new BKNodePlacer().process(g,m);});
    run("B29 ns set", ()->{LGraph g=layered(); g.setProperty(LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES,true); new NetworkSimplexPlacer().process(g,m);});
    for (List<Integer> cuts : List.of(Arrays.asList((Integer)null), Arrays.asList(2,null))) for (ValidifyStrategy v : ValidifyStrategy.values()) {
      run("C7 single "+cuts+" "+v, ()->new SingleEdgeGraphWrapper().process(chain(8,cuts,CuttingStrategy.MANUAL,v,false),m));
      run("C7 bpi "+cuts+" "+v, ()->new BreakingPointInserter().process(chain(8,cuts,CuttingStrategy.MANUAL,v,false),m));
      run("C7 bpi improve "+cuts+" "+v, ()->new BreakingPointInserter().process(chain(8,cuts,CuttingStrategy.MANUAL,v,true),m)); }
    run("C1", ()->{ LGraph g=layered(); LNode a=g.getLayers().get(0).getNodes().get(0); IndividualSpacings is=new IndividualSpacings(); is.setProperty(LayeredOptions.SPACING_NODE_NODE,(Double)null); a.setProperty(LayeredOptions.SPACING_INDIVIDUAL,is); System.out.print(is.hasProperty(LayeredOptions.SPACING_NODE_NODE)+" "+g.getProperty(InternalProperties.SPACINGS).getVerticalSpacing(a,a)+" "); });
    { Spacings s=new Spacings(layered()); for (Field f: Spacings.class.getDeclaredFields()) if (f.getType()==IProperty[][].class) { f.setAccessible(true); int c=0,nul=0; for (Object r : (Object[]) f.get(s)) { for (Object p : (Object[]) r) { if (p!=null) { c++; if (((IProperty<?>)p).getDefault()==null) {nul++; System.out.println("null default "+((IProperty<?>)p).getId());} } } } System.out.println("C1 table "+f.getName()+" cells="+c+" nullDefaults="+nul); } }
  }
}
