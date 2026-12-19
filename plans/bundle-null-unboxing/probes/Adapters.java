// SPDX-License-Identifier: EPL-2.0
import java.nio.file.*; import java.util.*;
import org.eclipse.elk.alg.layered.graph.*; import org.eclipse.elk.alg.layered.graph.transform.*;
import org.eclipse.elk.alg.common.nodespacing.internal.*; import org.eclipse.elk.alg.common.nodespacing.internal.algorithm.*;
import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.options.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.core.util.adapters.GraphAdapters.*; import org.eclipse.elk.graph.*;
import org.eclipse.elk.graph.text.*; import org.eclipse.xtext.resource.*; import org.eclipse.emf.common.util.URI;
public class Adapters {
  interface S { void run() throws Throwable; }
  static void run(String n, S s) { try { s.run(); System.out.println(n+": no throw"); } catch (Throwable t) { System.out.println(n+": "+t.getClass().getName()+": "+t.getMessage()); int i=0; for (var e: t.getStackTrace()) if (e.getClassName().contains("elk") && i++<3) System.out.println("    at "+e);} }
  static com.google.inject.Injector inj;
  static NodeContext context(String side, String constraints, String offset) throws Exception {
    String text = "algorithm: layered\nnode a { layout [ size: 30, 30 ]\n portConstraints: "+constraints+"\n nodeSize.constraints: \"[PORTS, PORT_LABELS]\"\n portLabels.placement: \"[INSIDE]\"\n port p { layout [ size: 4, 4 ] ^port.side: "+side+(offset==null?"":" ^port.borderOffset: "+offset)+"\n label \"x\" { layout [ size: 5, 5 ] } } }";
    XtextResourceSet rs = inj.getInstance(XtextResourceSet.class); var r = rs.createResource(URI.createURI("g.elkt"));
    r.load(new java.io.ByteArrayInputStream(text.getBytes()), null); if (!r.getErrors().isEmpty()) throw new IllegalStateException(r.getErrors().toString());
    LGraph g = new ElkGraphTransformer().importGraph((ElkNode) r.getContents().get(0));
    Layer l = new Layer(g); g.getLayers().add(l); LNode n0 = g.getLayerlessNodes().get(0); n0.setLayer(l); g.getLayerlessNodes().clear();
    var ga = LGraphAdapters.adapt(g, true, true, n -> true);
    return new NodeContext(ga, ga.getNodes().iterator().next()); }
  public static void main(String[] a) throws Exception {
    inj = new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration();
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider());
    for (String offset : new String[]{"null","3"}) for (String side : List.of("NORTH","SOUTH","WEST","EAST")) for (String pc : List.of("FIXED_SIDE","FIXED_RATIO","FIXED_POS")) {
      String t = side+" "+pc+" offset="+offset;
      for (String what : List.of("padding","ports","labels")) run(what+" "+t, () -> { NodeContext c = context(side, pc, offset);
        PortContextCreator.createPortContexts(c, false); NodeLabelCellCreator.createNodeLabelCells(c, false, true); InsidePortLabelCellCreator.createInsidePortLabelCells(c); NodeLabelAndSizeUtilities.setupMinimumClientAreaSize(c);
        if (what.equals("padding")) { NodeLabelAndSizeUtilities.setupNodePaddingForPortsWithOffset(c); return; }
        HorizontalPortPlacementSizeCalculator.calculateHorizontalPortPlacementSize(c); VerticalPortPlacementSizeCalculator.calculateVerticalPortPlacementSize(c); CellSystemConfigurator.configureCellSystemSizeContributions(c); NodeSizeCalculator.setNodeWidth(c);
        if (what.equals("ports")) { PortPlacementCalculator.placeHorizontalPorts(c); }
        else PortLabelPlacementCalculator.placeHorizontalPortLabels(c);
        CellSystemConfigurator.updateVerticalInsidePortLabelCellPadding(c); NodeSizeCalculator.setNodeHeight(c);
        if (what.equals("ports")) PortPlacementCalculator.placeVerticalPorts(c); else PortLabelPlacementCalculator.placeVerticalPortLabels(c);
        PortContext p = c.portContexts.values().iterator().next(); System.out.print(what.equals("ports") ? p.portPosition+" " : p.portLabelCell.getCellRectangle()+" "); }); } } }
