// SPDX-License-Identifier: EPL-2.0
import org.eclipse.elk.alg.vertiflex.options.*; import org.eclipse.elk.alg.vertiflex.p1yplacement.*; import org.eclipse.elk.alg.vertiflex.InternalProperties;
import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.options.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.graph.*; import org.eclipse.elk.graph.util.*;
import org.eclipse.elk.graph.text.*; import org.eclipse.xtext.resource.*; import org.eclipse.emf.common.util.URI;
public class YPlacer {
  public static void main(String[] a) throws Exception {
    var inj = new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration();
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new VertiFlexMetaDataProvider());
    String vc = " org.eclipse.elk.vertiflex.verticalConstraint: ";
    for (String[] c : new String[][]{{"control","",""},{"root",vc+"null",""},{"child","",vc+"null"},{"root 7","" + vc+"7",""}}) {
      String text = "algorithm: org.eclipse.elk.vertiflex\nnode r { layout [ size: 30, 30 ]\n"+c[1]+" }\nnode c { layout [ size: 30, 30 ]\n"+c[2]+" }\nedge r -> c";
      XtextResourceSet rs = inj.getInstance(XtextResourceSet.class); var r = rs.createResource(URI.createURI("g.elkt"));
      r.load(new java.io.ByteArrayInputStream(text.getBytes()), null); if (!r.getErrors().isEmpty()) throw new IllegalStateException(r.getErrors().toString());
      ElkNode g = (ElkNode) r.getContents().get(0); ElkNode root = g.getChildren().get(0), child = g.getChildren().get(1); root.setY(-1); child.setY(-1);
      g.setProperty(InternalProperties.ROOT_NODE, root); String end;
      try { new NodeYPlacer().process(g, new NullElkProgressMonitor()); end = "ok"; } catch (Throwable t) { end = t.getClass().getName()+": "+t.getMessage()+" "+t.getStackTrace()[0]+" "+t.getStackTrace()[1]+" "+t.getStackTrace()[2]; }
      System.out.println(c[0]+": y root "+root.getY()+" child "+child.getY()+" "+end); } } }
