// SPDX-License-Identifier: EPL-2.0
import java.nio.file.*; import java.util.*;
import org.eclipse.elk.alg.layered.*; import org.eclipse.elk.alg.layered.options.*; import org.eclipse.elk.core.data.*; import org.eclipse.elk.graph.*;
import org.eclipse.elk.graph.text.*; import org.eclipse.xtext.resource.*; import org.eclipse.emf.common.util.URI;
/** B38, B39: the place of the exception of a direct `visit`, and what it leaves on the nodes (T3). */
public class Visitor {
  static final String[] TEXTS = {
    "node a { crossingMinimization.positionChoiceConstraint: null crossingMinimization.inLayerPredOf: \"b\" } node b",
    "node a { crossingMinimization.positionChoiceConstraint: null } node b { crossingMinimization.positionChoiceConstraint: 1 }" };
  public static void main(String[] x) throws Exception {
    var inj = new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration();
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
    for (String text : TEXTS) {
      Path f = Files.createTempFile("visitor", ".elkt"); Files.writeString(f, text);
      var r = inj.getInstance(XtextResourceSet.class).getResource(URI.createFileURI(f.toString()), true); Files.delete(f);
      ElkNode root = (ElkNode) r.getContents().get(0);
      System.out.println(text + " parse errors=" + r.getErrors().size());
      try { new InteractiveLayeredGraphVisitor().visit(root); System.out.println("  no throw"); }
      catch (Throwable t) { System.out.println("  " + t); int i = 0; for (var e : t.getStackTrace()) if (e.getClassName().contains("elk") && i++ < 3) System.out.println("    at " + e); }
      for (ElkNode n : root.getChildren()) System.out.println("  " + n.getIdentifier() + " predOf=" + n.getProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF)
        + " hasPosition=" + n.hasProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT) + " position=" + n.getProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT)
        + " layerId=" + n.getProperty(LayeredOptions.LAYERING_LAYER_ID) + " positionId=" + n.getProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_ID));
    }
  }
}
