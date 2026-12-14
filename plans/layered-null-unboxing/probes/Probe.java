// SPDX-License-Identifier: EPL-2.0
import java.nio.file.*; import java.util.*;
import org.eclipse.elk.core.*; import org.eclipse.elk.core.data.*; import org.eclipse.elk.core.util.*; import org.eclipse.elk.graph.*;
import org.eclipse.elk.graph.text.*; import org.eclipse.xtext.resource.*; import org.eclipse.emf.common.util.URI;
public class Probe { public static void main(String[] a) throws Exception {
  var inj = new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration();
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider());
  for (String f : a) { String n = Path.of(f).getFileName().toString();
    XtextResourceSet rs = inj.getInstance(XtextResourceSet.class);
    var r = rs.getResource(URI.createFileURI(f), true);
    if (!r.getErrors().isEmpty()) { System.out.println(n+" PARSE "+r.getErrors()); continue; }
    ElkNode root = (ElkNode) r.getContents().get(0);
    try { new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor()); System.out.println(n+" ok "+root.getWidth()+" "+root.getHeight()); }
    catch (Throwable t) { System.out.println(n+" "+t.getClass().getName()+": "+t.getMessage()); int i=0; for (var e: t.getStackTrace()) { if (i++<6) System.out.println("    at "+e); } } } } }
