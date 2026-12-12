// SPDX-License-Identifier: EPL-2.0
import java.nio.file.*; import java.util.*;
import org.eclipse.elk.core.*; import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.graph.*;
import org.eclipse.elk.graph.text.*; import org.eclipse.xtext.resource.*; import org.eclipse.emf.common.util.URI;
public class Bundles { public static void main(String[] a) throws Exception {
  var inj = new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration();
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider(), new org.eclipse.elk.alg.vertiflex.options.VertiFlexMetaDataProvider(), new org.eclipse.elk.alg.force.options.ForceMetaDataProvider());
  for (String f : a) { String n = Path.of(f).getFileName().toString();
    XtextResourceSet rs = inj.getInstance(XtextResourceSet.class);
    var r = rs.getResource(URI.createFileURI(f), true);
    if (!r.getErrors().isEmpty()) { System.out.println(n+" PARSE "+r.getErrors()); continue; }
    ElkNode root = (ElkNode) r.getContents().get(0);
    if (n.startsWith("td")||n.startsWith("tl")) root.getChildren().get(0).setProperty(org.eclipse.elk.core.options.CoreOptions.TOPDOWN_SIZE_APPROXIMATOR, n.startsWith("td") ? org.eclipse.elk.core.options.TopdownSizeApproximator.COUNT_CHILDREN : org.eclipse.elk.core.options.TopdownSizeApproximator.LOOKAHEAD_LAYOUT);
    try { new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor()); System.out.println(n+" ok "+root.getWidth()+" "+root.getHeight()); }
    catch (Throwable t) { System.out.println(n+" "+t.getClass().getName()+": "+t.getMessage()); int i=0; for (var e: t.getStackTrace()) { if (i++<3) System.out.println("    at "+e); } } } } }
