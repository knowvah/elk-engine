// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 8 of the recorder tools/vectors/LayeredPipelineVectors.java (issue #143):
// the group full rows and the model and full-row families.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.alg.ILayoutProcessor;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.HierarchyHandling;
import org.eclipse.elk.core.testing.TestController;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPipelineVectorsFull extends LayeredPipelineVectorsRows {

    // Group full (F4): the whole recursive layout and the plan of every level

    /** The level path of an ELK node: the ids from the root down joined by "/", a missing id as the empty string. */
    static String levelPath(ElkNode n) {
        LinkedList<String> ids = new LinkedList<>();
        for (ElkNode c = n; c != null; c = c.getParent()) {
            ids.addFirst(c.getIdentifier() == null ? "" : c.getIdentifier());
        }
        return String.join("/", ids);
    }

    /** Records the processors ElkLayered runs on every level (the first component graph of the level), in order. */
    static final class PlanRecorder implements TestController.ILayoutExecutionListener {
        final Map<ElkNode, List<Object>> processors = new LinkedHashMap<>();
        final Map<ElkNode, LGraph> first = new IdentityHashMap<>();

        @Override
        public void layoutProcessorReady(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            LGraph g = (LGraph) graph;
            if (!(g.getProperty(InternalProperties.ORIGIN) instanceof ElkNode level)) {
                throw new LayeredPipelineVectors.Bug("row " + currentRow + ": a laid-out graph without an ElkNode origin");
            }
            LGraph owner = first.computeIfAbsent(level, k -> g);
            if (owner == g) {
                processors.computeIfAbsent(level, k -> new ArrayList<>()).add(processor);
            }
        }

        @Override
        public void layoutProcessorFinished(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            // nothing to record
        }

        /** level path -> positional member names (F4), in layout order. */
        Map<String, Object> plans() {
            Map<String, Object> plans = new LinkedHashMap<>();
            for (Map.Entry<ElkNode, List<Object>> e : processors.entrySet()) {
                if (plans.put(levelPath(e.getKey()), new ArrayList<Object>(positionalNames(e.getValue()))) != null) {
                    throw new LayeredPipelineVectors.Bug("row " + currentRow + ": level path " + levelPath(e.getKey()) + " is not unique");
                }
            }
            return plans;
        }
    }

    /** F1 refusals by option: INCLUDE_CHILDREN, COMPACTION_CONNECTED_COMPONENTS=true; a random seed of 0 is stop 6. */
    static void refuseOptions(ElkNode root) {
        List<ElkNode> nodes = new ArrayList<>();
        nodes.add(root);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n) {
                nodes.add(n);
            }
        }
        for (ElkNode n : nodes) {
            if (n.getProperty(CoreOptions.HIERARCHY_HANDLING) == HierarchyHandling.INCLUDE_CHILDREN) {
                throw new LayeredPipelineVectors.Refusal("row " + currentRow + ": INCLUDE_CHILDREN at " + levelPath(n), "INCLUDE_CHILDREN");
            }
            if (Boolean.TRUE.equals(n.getProperty(LayeredOptions.COMPACTION_CONNECTED_COMPONENTS))) {
                throw new LayeredPipelineVectors.Refusal("row " + currentRow + ": COMPACTION_CONNECTED_COMPONENTS at " + levelPath(n),
                        "COMPACTION_CONNECTED_COMPONENTS");
            }
            if (!n.getChildren().isEmpty() && Integer.valueOf(0).equals(n.getProperty(LayeredOptions.RANDOM_SEED))) {
                throw new LayeredPipelineVectors.Bug("row " + currentRow + ": random seed 0 (stop condition) at " + levelPath(n));
            }
        }
    }

    /** A full row: options on the root, the recursive engine, the export and the plan of every level. */
    static Result runFull(Spec s, ElkNode root) {
        currentRow = s.id();
        s.options().forEach((id, c4) -> setProperty(root, id, c4));
        refuseOptions(root);
        PlanRecorder recorder = new PlanRecorder();
        TestController controller = new TestController(LayeredOptions.ALGORITHM_ID);
        controller.addLayoutExecutionListener(recorder);
        var pool = LayoutMetaDataService.getInstance().getAlgorithmData(LayeredOptions.ALGORITHM_ID).getInstancePool();
        AbstractLayoutProvider provider = pool.fetch();
        controller.install(provider);
        pool.release(provider);
        try {
            new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
        } finally {
            controller.uninstall();
        }
        Map<String, Object> plans = recorder.plans();
        for (Map.Entry<String, Object> e : plans.entrySet()) {
            for (Object name : (List<?>) e.getValue()) {
                if (!allowed((String) name)) {
                    throw new LayeredPipelineVectors.Refusal("row " + s.id() + ": level " + e.getKey() + " names " + name + ", outside the 7b-7f sets", (String) name);
                }
            }
        }
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("layout", new Raw(export(root)));
        expected.put("plans", plans);
        return new Result(expected, null);
    }

    /** Options of a full row: pairs of (Java constant name, C4 value); no default is added (components stay on). */
    static TreeMap<String, Object> fopts(Object... kv) {
        TreeMap<String, Object> m = new TreeMap<>();
        requirePairs(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(pid((String) kv[i]), kv[i + 1]);
        }
        return m;
    }

    static Spec full(String family, String model, String variant, String path, String elk, TreeMap<String, Object> options) {
        return new Spec("full/" + family + "/" + model + "/" + variant, "full", path,
                path == null ? () -> ElkGraphJson.forGraph(elk).toElk() : null, null, options, null, null);
    }

    // Models and full rows: plan names, stops of this brief, families

    /** The names of the processors the assembled algorithm of the level holds (one import, nothing run), GraphTransformer by position. */
    static List<String> planNames(ModelFile f, String target, TreeMap<String, Object> options) {
        ElkNode t = importTarget(loadFile(f.rel()), target);
        options.forEach((id, c4) -> setProperty(t, id, c4));
        LGraph g = new ElkGraphTransformer().importGraph(t);
        ElkLayered layered = new ElkLayered();
        return positionalNames(layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g)));
    }

    static final List<String> DIRECTIONS = List.of("LEFT", "DOWN", "UP");
    static final String HPOER = "HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER", ELS = "END_LABEL_SORTER", HNP = "HYPERNODE_PROCESSOR",
            CPP = "CONSTRAINTS_POSTPROCESSOR", DPRE = "DIRECTION_PREPROCESSOR", DPOST = "DIRECTION_POSTPROCESSOR";

    /** One candidate row of a level: stop, variant and the options of the variant. */
    record Cand(String stop, String variant, TreeMap<String, Object> options) { }

    static List<Cand> candidates(boolean broad) {
        List<Cand> c = new ArrayList<>();
        for (String d : DIRECTIONS) {
            if (broad || d.equals("DOWN")) {
                c.add(new Cand(DPRE, d, opts("DIRECTION", E("Direction", d))));
                c.add(new Cand(DPOST, d, opts("DIRECTION", E("Direction", d))));
            }
        }
        c.add(new Cand(HPOER, "default", opts()));
        c.add(new Cand(ELS, "default", opts()));
        c.add(new Cand(HNP, "default", opts()));
        if (broad) {
            c.add(new Cand(CPP, "interactive", opts("INTERACTIVE_LAYOUT", Z(true))));
        }
        c.add(new Cand(CPP, "position-ids", opts("GENERATE_POSITION_AND_LAYER_IDS", Z(true))));
        return c;
    }

    /** The rows of this brief's stops for one level (a stop outside the level's plan is skipped and counted). */
    static void stopRows(List<Spec> out, ModelFile f, Level lv, boolean broad) {
        Map<String, List<String>> plans = new HashMap<>();
        for (Cand c : candidates(broad)) {
            List<String> plan;
            try {
                plan = plans.computeIfAbsent(json(c.options), k -> planNames(f, lv.target(), c.options));
            } catch (org.eclipse.elk.core.UnsupportedConfigurationException e) {
                continue; // the oracle refuses this level, as in 7e
            }
            if (plan.contains(c.stop)) {
                out.add(pipeline(f, lv.target(), c.stop, c.variant, c.options));
            } else {
                NOT_IN_PLAN.merge(c.stop, 1, Integer::sum);
            }
        }
    }

    static final String[][] GOLDEN_FILES = {{"ptolemy-scrambler", "comm_scrambler_Scrambler"},
        {"ptolemy-clockdrift-hierarchy", "de_clockdrift_ClockDriftHierarchy"}, {"ptolemy-afdx-multicast", "de_afdx_AFDXMulticastSimple"},
        {"ptolemy-crossbar-switch", "de_switch_CrossbarSwitch"}};

    /** Inputs vendored for this brief (tickets of the issues family): repo-relative paths, see ISSUE_INPUTS. */
    static final List<String> ISSUE_INPUTS = List.of(
//ISSUE_INPUTS_BEGIN
            "test/golden/inputs/tickets/layered/143_smallVerticalEdgeSegmentSpacing.elkt",
            "test/golden/inputs/tickets/layered/318_overlappingHorizontalEdgeSegments.elkt",
            "test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEInside.elkt",
            "test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEOutsideNextToPort.elkt",
            "test/golden/inputs/tickets/layered/405_differentPortLabelPositionsTwoWestOutside.elkt",
            "test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEOutside.elkt",
            "test/golden/inputs/tickets/layered/405_differentPortLabelPositionsTwoWestOutsideNextToPort.elkt",
            "test/golden/inputs/tickets/layered/447_hierarchicalPortAnchors.elkt",
            "test/golden/inputs/tickets/layered/476_multiLabelInHorizontalLayout.elkt",
            "test/golden/inputs/tickets/layered/476_multiLabelInVerticalLayout.elkt",
            "test/golden/inputs/tickets/layered/502_collapsingCompoundNode.elkt",
            "test/golden/inputs/tickets/layered/515_polylineOverNodeIncOut.elkt",
            "test/golden/inputs/tickets/layered/515_polylineOverNodeIncoming.elkt",
            "test/golden/inputs/tickets/layered/515_polylineOverNodeOutgoing.elkt",
            "test/golden/inputs/tickets/layered/546_borderGaps.elkt",
            "test/golden/inputs/tickets/layered/548_NPEWithInsideSelfLoops.elkt",
            "test/golden/inputs/tickets/layered/587_polylineSplinesNPE.elkt",
            "test/golden/inputs/tickets/layered/603_labelOverlaps.elkt"
//ISSUE_INPUTS_END
            );

    static void modelSpecs(List<Spec> out, List<Spec> fulls) {
        List<ModelFile> files = modelFiles();
        Map<String, List<Level>> levels = new LinkedHashMap<>();
        for (ModelFile f : files) {
            levels.put(f.id(), levels(f));
        }
        List<ModelFile> smallest = files.stream().filter(f -> f.flattened()).sorted(Comparator
                .comparingInt((ModelFile f) -> levels.get(f.id()).stream().mapToInt(Level::nodes).sum())
                .thenComparingInt(f -> levels.get(f.id()).stream().mapToInt(Level::edges).sum())
                .thenComparing(ModelFile::rel)).limit(3).toList();
        System.err.println("smallest flattened models " + smallest.stream().map(ModelFile::id).toList());
        for (ModelFile f : files) {
            for (Level lv : levels.get(f.id())) {
                stopRows(out, f, lv, !f.kind().equals(KIND_PTOLEMY) || smallest.contains(f));
            }
        }
        fullSpecs(fulls, files, smallest);
    }

    static void fullSpecs(List<Spec> out, List<ModelFile> files, List<ModelFile> smallest) {
        for (String[] g : GOLDEN_FILES) {
            // Under pipeline/, not realworld/: LayeredFrameworkVectors walks realworld/ and requires an exact match with its table.
            out.add(full("golden", g[0], "default", "test/golden/inputs/pipeline/realworld/ptolemy/hierarchical/" + g[1] + ".json",
                    null, fopts()));
        }
        for (ModelFile f : files) {
            out.add(full("model", f.id(), "default", f.rel(), null, fopts()));
        }
        for (ModelFile f : smallest) {
            for (EdgeRouting r : ROUTINGS) {
                for (String d : List.of("RIGHT", "LEFT", "DOWN", "UP")) {
                    out.add(full("routing-direction", f.id(), r.name() + "-" + d, f.rel(), null,
                            fopts("EDGE_ROUTING", E("EdgeRouting", r), "DIRECTION", E("Direction", d))));
                }
            }
        }
        componentSpecs(out);
        optionSpecs(out);
        issueSpecs(out);
    }

    /** The issues family (T1 step 3): the tickets of the suites allocated to this brief, with the options of their Java configurators:
     * Issue587Test sets the edge router on the root (three variants), Issue603Test sets NODE_LABELS_PLACEMENT insideTopCenter on the root's
     * children and Issue447Test sets size 10 and anchor (5, 5) on every port; the last two are per-element, so the row's input is the
     * configured graph as inline ELK JSON. */
    static void issueSpecs(List<Spec> out) {
        for (String rel : ISSUE_INPUTS) {
            String name = rel.substring(rel.lastIndexOf('/') + 1).replace(".elkt", "");
            if (name.startsWith("587_")) {
                for (EdgeRouting r : ROUTINGS) {
                    out.add(full("issues", name, "routing-" + r.name(), rel, null, fopts("EDGE_ROUTING", E("EdgeRouting", r))));
                }
            } else if (name.startsWith("603_")) {
                ElkNode g = loadFile(rel);
                var option = LayoutMetaDataService.getInstance().getOptionData(pid("NODE_LABELS_PLACEMENT"));
                for (ElkNode c : g.getChildren()) {
                    c.setProperty(option, option.parseValue("[H_CENTER, V_TOP, INSIDE]"));
                }
                out.add(full("issues", name, "node-labels-inside-top-center", null, export(g), fopts()));
            } else if (name.startsWith("447_")) {
                ElkNode g = loadFile(rel);
                List<ElkNode> nodes = new ArrayList<>();
                for (TreeIterator<EObject> it = g.eAllContents(); it.hasNext();) {
                    if (it.next() instanceof ElkNode n) {
                        nodes.add(n);
                    }
                }
                for (ElkNode n : nodes) {
                    for (org.eclipse.elk.graph.ElkPort port : n.getPorts()) {
                        port.setWidth(PORT_SIZE_447);
                        port.setHeight(PORT_SIZE_447);
                        port.setProperty(LayeredOptions.PORT_ANCHOR, new KVector(PORT_ANCHOR_447, PORT_ANCHOR_447));
                    }
                }
                out.add(full("issues", name, "port-size-10-anchor-5", null, export(g), fopts()));
            } else {
                out.add(full("issues", name, "default", rel, null, fopts()));
            }
        }
    }

    static final double PORT_SIZE_447 = 10, PORT_ANCHOR_447 = 5; // Issue447Test.java:60-61

    // Full rows: components and options families (inline graphs)

    /** T with the given ports, children and edges; the options tOpts (constant, value, ...) are T's own layout options. */
    static String hierT(String tOpts, String ports, String kids, String edges) {
        return "{\"id\":\"root\",\"children\":[{\"id\":\"T\",\"width\":300,\"height\":200,\"layoutOptions\":{" + tOpts
                + "},\"ports\":[" + ports + "],\"children\":[" + kids + "],\"edges\":[" + edges + "]}]}";
    }

    static String small(String id, int w, int h) {
        return kn(id, w, h, null);
    }

    /** Three (a, b, c) or five (a, b, c, d, e) components without external ports. */
    static String gCompsFlat(String ro, boolean five) {
        String kids = join(small("a0", 40, 20), small("a1", 30, 30), small("a2", 50, 20), small("b0", 30, 40), small("b1", 40, 25),
                small("c0", 60, 40));
        String edges = eds("a0>a1", "a1>a2", "b0>b1");
        if (five) {
            kids += "," + join(small("d0", 20, 20), small("k0", 35, 35), small("k1", 30, 20));
            edges += "," + edsFrom(3, "k0>k1");
        }
        return flat(ro, kids, edges);
    }

    /** T with external ports W, W, E, E (and N, S when all): components X (p0 to p2), Z (p1), V (p3), Y (inner only), U (N), Q (S). */
    static String gCompsExt(String tOpts, boolean all) {
        String ports = join(pj("T", 0, W_, null), pj("T", 1, W_, null), pj("T", 2, E_, null), pj("T", 3, E_, null))
                + (all ? "," + join(pj("T", 4, N_, null), pj("T", 5, S_, null)) : "");
        String kids = join(small("x0", 40, 20), small("x1", 30, 30), small("z0", 30, 20), small("v0", 40, 30), small("y0", 30, 30),
                small("y1", 40, 20)) + (all ? "," + join(small("u0", 30, 30), small("q0", 35, 25)) : "");
        String edges = eds("T.p0>x0", "x0>x1", "x1>T.p2", "T.p1>z0", "v0>T.p3", "y0>y1")
                + (all ? "," + edsFrom(6, "T.p4>u0", "q0>T.p5") : "");
        return hierT(tOpts, ports, kids, edges);
    }

    static void componentSpecs(List<Spec> out) {
        for (boolean four : new boolean[] {false, true}) {
            String name = four ? "flat-five" : "flat-three";
            String elk = gCompsFlat("", four);
            for (ComponentOrderingStrategy o : ComponentOrderingStrategy.values()) {
                out.add(full("components", name, "ordering-" + o.name(), null, elk,
                        fopts("CONSIDER_MODEL_ORDER_COMPONENTS", E("ComponentOrderingStrategy", o))));
            }
            out.add(full("components", name, "separate-false", null, elk, fopts("SEPARATE_CONNECTED_COMPONENTS", Z(false))));
        }
        for (boolean all : new boolean[] {false, true}) {
            String name = all ? "ext-all-sides" : "ext-west-east";
            for (ComponentOrderingStrategy o : ComponentOrderingStrategy.values()) {
                out.add(full("components", name, "ordering-" + o.name(), null,
                        gCompsExt(ropts("PORT_CONSTRAINTS", FS, "CONSIDER_MODEL_ORDER_COMPONENTS", o.name()), all), fopts()));
            }
            out.add(full("components", name, "separate-false", null,
                    gCompsExt(ropts("PORT_CONSTRAINTS", FS, "SEPARATE_CONNECTED_COMPONENTS", "false"), all), fopts()));
            out.add(full("components", name, "port-constraints-free", null,
                    gCompsExt(ropts("PORT_CONSTRAINTS", "FREE"), all), fopts()));
            out.add(full("components", name, "port-constraints-fixed-order", null,
                    gCompsExt(ropts("PORT_CONSTRAINTS", "FIXED_ORDER"), all), fopts()));
        }
    }

    static void optionSpecs(List<Spec> out) {
        String longG = gLongG(""), fan = gFanG(""), chain = gj("", 4, null, new int[][] {{0, 1}, {1, 2}, {2, 3}, {0, 2}, {0, 3}}, null);
        String feedback = gj("", 3, null, new int[][] {{0, 1}, {1, 2}, {2, 0}}, null);
        out.add(full("options", "feedback-edges", "ring", null, feedback, fopts("FEEDBACK_EDGES", Z(true))));
        out.add(full("options", "feedback-edges", "long-edges", null, longG, fopts("FEEDBACK_EDGES", Z(true))));
        String positioned = gj("", 5, new double[][] {{0, 0}, {120, 80}, {120, 10}, {240, 60}, {360, 30}},
                new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}}, null);
        out.add(full("options", "interactive-layout", "positioned", null, positioned, fopts("INTERACTIVE_LAYOUT", Z(true))));
        out.add(full("options", "interactive-layout", "unpositioned", null, chain, fopts("INTERACTIVE_LAYOUT", Z(true))));
        out.add(full("options", "position-and-layer-ids", "long-edges", null, longG, fopts("GENERATE_POSITION_AND_LAYER_IDS", Z(true))));
        out.add(full("options", "position-and-layer-ids", "fan", null, fan, fopts("GENERATE_POSITION_AND_LAYER_IDS", Z(true))));
        out.add(full("options", "hypernode", "fan-in-out", null, gHypernode(true, ""), fopts()));
        out.add(full("options", "hypernode", "more-incoming", null, gHypernode(false, ""), fopts()));
        for (int seed : new int[] {7, 42}) {
            out.add(full("options", "random-seed", "long-edges-" + seed, null, longG, fopts("RANDOM_SEED", tv("int", seed))));
            out.add(full("options", "random-seed", "fan-" + seed, null, fan, fopts("RANDOM_SEED", tv("int", seed))));
        }
        String[] hAlign = {"H_LEFT", "H_CENTER", "H_RIGHT"}, vAlign = {"V_TOP", "V_CENTER", "V_BOTTOM"};
        for (String h : hAlign) {
            for (String v : vAlign) {
                String ro = sizeOpts(h, v);
                out.add(full("options", "content-alignment", "flat-" + h + "-" + v, null, gLongG(ro), fopts()));
            }
        }
        for (String hv : List.of("H_RIGHT,V_BOTTOM", "H_CENTER,V_CENTER", "H_LEFT,V_TOP")) {
            String[] a = hv.split(",");
            out.add(full("options", "content-alignment", "external-ports-" + a[0] + "-" + a[1], null, gExtG(sizeOpts(a[0], a[1]), 0), fopts()));
        }
        out.add(full("options", "node-size", "minimum-without-constraint", null,
                gLongG(ropts("NODE_SIZE_MINIMUM", "(400,300)")), fopts()));
        out.add(full("options", "node-size", "minimum-default-size", null,
                gLongG(ropts("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_OPTIONS", "[DEFAULT_MINIMUM_SIZE]")), fopts()));
        out.add(full("options", "node-size", "fixed-graph-size", null,
                gLongG(ropts("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(400,300)", "NODE_SIZE_FIXED_GRAPH_SIZE", "true")), fopts()));
        for (String pad : List.of("[top=0,left=0,bottom=0,right=0]", "[top=5,left=10,bottom=15,right=20]", "[top=40,left=1,bottom=2,right=3]")) {
            out.add(full("options", "padding", "flat-" + pad.replaceAll("[^0-9a-z]+", "-"), null, gLongG(ropts("PADDING", pad)), fopts()));
            out.add(full("options", "padding", "external-ports-" + pad.replaceAll("[^0-9a-z]+", "-"), null, gExtG(ropts("PADDING", pad), 0), fopts()));
        }
        for (int off : new int[] {0, 5, -5}) {
            out.add(full("options", "port-border-offset", "external-ports-" + off, null, gExtG("", off), fopts()));
        }
    }

    static String sizeOpts(String h, String v) {
        return ropts("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(500,400)", "CONTENT_ALIGNMENT", "[" + h + ", " + v + "]");
    }

    /** Six nodes of different sizes with long edges (dummies). */
    static String gLongG(String ro) {
        String kids = join(kn("n0", 30, 30, null), kn("n1", 40, 60, null), kn("n2", 30, 20, null), kn("n3", 50, 30, null),
                kn("n4", 30, 80, null), kn("n5", 30, 30, null));
        return flat(ro, kids, eds("n0>n1", "n1>n2", "n2>n3", "n3>n4", "n0>n3", "n0>n4", "n1>n5", "n5>n4"));
    }

    /** A fan out and in with seven nodes of different sizes and one long edge. */
    static String gFanG(String ro) {
        String kids = join(kn("n0", 30, 20, null), kn("n1", 30, 50, null), kn("n2", 40, 30, null), kn("n3", 30, 40, null),
                kn("n4", 30, 60, null), kn("n5", 30, 25, null), kn("n6", 50, 35, null));
        return flat(ro, kids, eds("n0>n1", "n0>n2", "n0>n3", "n1>n4", "n2>n4", "n3>n4", "n2>n5", "n5>n6", "n4>n6", "n0>n6"));
    }

    /** A port with a border offset (0 = unset). */
    static String pjo(String node, int index, String side, int borderOffset) {
        String p = pj(node, index, side, null);
        return borderOffset == 0 ? p : p.replace("\"layoutOptions\":{", "\"layoutOptions\":{\"" + pid("PORT_BORDER_OFFSET") + "\":\"" + borderOffset + "\",");
    }

    /** T (own options tOpts, FIXED_SIDE) with external ports on every side, the imported level being T's. */
    static String gExtG(String tOpts, int borderOffset) {
        String ports = join(pjo("T", 0, W_, borderOffset), pjo("T", 1, E_, borderOffset), pjo("T", 2, N_, borderOffset),
                pjo("T", 3, N_, borderOffset), pjo("T", 4, S_, borderOffset), pjo("T", 5, S_, borderOffset));
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        String edges = eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5");
        return hierT(ropts("PORT_CONSTRAINTS", FS) + (tOpts.isEmpty() ? "" : "," + tOpts), ports, kids, edges);
    }

    /** A hypernode h (size 6): two sources and three sinks when outMore (it moves right), else three sources and two sinks (left). */
    static String gHypernode(boolean outMore, String ro) {
        String hn = kn("h", 6, 6, null, "HYPERNODE", "true");
        String kids = outMore ? join(kn("a", 30, 30, null), kn("b", 30, 50, null), hn, kn("d", 30, 30, null), kn("e", 30, 60, null),
                kn("g", 40, 30, null))
                : join(kn("a", 30, 30, null), kn("b", 30, 50, null), kn("c", 30, 40, null), hn, kn("d", 30, 30, null),
                        kn("e", 30, 60, null));
        String edges = outMore ? eds("a>h", "b>h", "h>d", "h>e", "h>g") : eds("a>h", "b>h", "c>h", "h>d", "h>e");
        return flat(rr(EdgeRouting.ORTHOGONAL) + (ro.isEmpty() ? "" : "," + ro), kids, edges);
    }

    static String rrs(EdgeRouting r) {
        return rr(r);
    }
}
