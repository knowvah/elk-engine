// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 6 of the recorder tools/vectors/LayeredPlacementVectors.java (issue #143):
// the rows, the model files and the strategy rows.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonParser;
import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.layered.options.EdgeStraighteningStrategy;
import org.eclipse.elk.alg.layered.options.FixedAlignment;
import org.eclipse.elk.alg.layered.options.NodeFlexibility;
import org.eclipse.elk.alg.layered.options.NodePlacementStrategy;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPlacementVectorsRows extends LayeredPlacementVectorsSteps {

    // ------------------------------------------------------------------------------------------------------------
    // Rows

    /** One row to record: a vendored input (path) or a prepared one (prepare); pipeline (stop) or step row (steps). */
    record Spec(String id, String group, String path, Supplier<ElkNode> prepare, String target,
            TreeMap<String, Object> options, String stop, List<Object> steps) { }

    record Row(String id, String group, String json) { }

    static final long ROW_TIMEOUT_SECONDS = 60;

    /** Runs the row in a daemon thread: an oracle loop that never ends stops the recording naming the row. */
    static Result execute(Spec s, ElkNode root, List<Object> parsedSteps) {
        java.util.concurrent.FutureTask<Result> task = new java.util.concurrent.FutureTask<>(() ->
                s.steps == null ? runPipeline(s, root) : new Result(runSteps(root, parsedSteps), null));
        currentRow = s.id;
        Thread t = new Thread(task, "row");
        t.setDaemon(true);
        t.start();
        try {
            return task.get(ROW_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException e) {
            throw new LayeredPlacementVectors.Bug("row " + s.id + " does not finish within " + ROW_TIMEOUT_SECONDS + " s");
        } catch (java.util.concurrent.ExecutionException e) {
            if (e.getCause() instanceof RuntimeException r) {
                throw r;
            }
            throw new IllegalStateException("row " + s.id, e.getCause());
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    static Row buildRow(Spec s) {
        String stepsJson = s.steps == null ? null : json(s.steps);
        List<Object> parsed = stepsJson == null ? null : (List<Object>) fromJson(JsonParser.parseString(stepsJson));
        Supplier<ElkNode> load = s.path != null ? () -> loadFile(s.path) : s.prepare;
        String inputElk = null;
        Result first;
        Result second;
        if (s.path == null) {
            // Prepared inputs are recorded as the ELK JSON export they are replayed from: both runs start from a
            // fresh import of it (an .elkt edge has no id until the export gives it one, and ORIGIN would differ).
            inputElk = export(load.get());
            first = execute(s, ElkGraphJson.forGraph(inputElk).toElk(), parsed);
            second = execute(s, ElkGraphJson.forGraph(inputElk).toElk(), parsed);
        } else {
            first = execute(s, load.get(), parsed);
            second = execute(s, load.get(), parsed);
        }
        String a = json(first.expected()) + json(first.prefix()), b = json(second.expected()) + json(second.prefix());
        if (!a.equals(b)) {
            throw new IllegalStateException("row " + s.id + " differs on re-import\n" + clip(a, b) + "\n" + clip(b, a));
        }
        Map<String, Object> input = new LinkedHashMap<>();
        if (s.path != null) {
            input.put("path", s.path);
            input.put("sha256", pinnedSha(s.path));
        } else {
            input.put("elk", new Raw(inputElk));
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", s.id);
        row.put("group", s.group);
        row.put("input", input);
        row.put("target", s.target);
        row.put("options", s.options);
        row.put("steps", stepsJson == null ? null : new Raw(stepsJson));
        row.put("prefix", first.prefix());
        row.put("expected", first.expected());
        return new Row(s.id, s.group, json(row));
    }

    static String clip(String s, String other) {
        int d = 0;
        while (d < s.length() && d < other.length() && s.charAt(d) == other.charAt(d)) {
            d++;
        }
        return "(at " + d + ") " + s.substring(Math.max(0, d - 200), Math.min(s.length(), d + 300));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Group models (C3, B5)

    record ModelFile(String id, String rel, boolean flattened, String kind) { }

    static final String KIND_PTOLEMY = "ptolemy", KIND_ELKT = "elkt";

    /** The 22 vendored tests/layered/node_placement models (7d). */
    static final List<String> NODE_PLACEMENT_FILES = List.of(
            "KIPRA-1426/demo2-KIPRA-1426.elkt",
            "bk/classes/classes.elkt",
            "bk/classes/classes_leftdown.elkt",
            "bk/classes/classes_leftup.elkt",
            "bk/classes/classes_rightdown.elkt",
            "bk/classes/classes_rightup.elkt",
            "bk/classes/classes_two_leftdown.elkt",
            "bk/classes/classes_two_leftup.elkt",
            "bk/classes/classes_two_rightdown.elkt",
            "bk/classes/classes_two_rightdown_surrounded.elkt",
            "bk/classes/classes_two_rightup.elkt",
            "bk/classes/classes_two_samesize.elkt",
            "bk/edge_length/edge_length_space_above.elkt",
            "bk/edge_length/edge_length_space_below.elkt",
            "bk/straightness/severalEdges.elkt",
            "bk/straightness/straightEdgesLeft.elkt",
            "bk/straightness/straightEdgesRight.elkt",
            "compact/unbalanced.elkt",
            "flexible_ports/graph01.elkt",
            "flexible_ports/graph02.elkt",
            "flexible_ports/graph03.elkt",
            "flexible_ports/graph04.elkt");

    static List<ModelFile> modelFiles() {
        List<ModelFile> files = new ArrayList<>();
        String[][] ptolemy = {
            {"hierarchical/de_compositeqm_CheckExecutionTimeConstraints.json", "checkexecutiontimeconstraints"},
            {"hierarchical/gt_sinewaveoptimization_SinewaveOptimization.json", "sinewaveoptimization"},
            {"hierarchical/hoc_threadedcomposite_MulticoreExecution.json", "multicoreexecution"},
            {"hierarchical/sdf_htvq_HTVQ4.json", "htvq4"},
            {"flattened/continuous_levelcrossingdetector_LevelCrossingDetector.json", "levelcrossingdetector"},
            {"flattened/ddf_randomwalk_RandomWalk.json", "randomwalk"},
            {"flattened/de_router_Router.json", "router"},
            {"flattened/hlacerti_multidatatypes_producer.json", "producer"},
            {"flattened/pthales_dynamic_ThalesDynamicModalModelPN.json", "thalesdynamicmodalmodelpn"}};
        for (String[] p : ptolemy) {
            files.add(new ModelFile("ptolemy-" + p[1], PTOLEMY + p[0], p[0].startsWith("flattened/"), KIND_PTOLEMY));
        }
        for (String n : List.of("01", "02", "03", "emptyLayerFirst", "emptyLayerLast", "emptyLayerMid")) {
            files.add(new ModelFile("layer_constraints-" + n, LAYERED_TESTS + "layer_constraints/" + n + ".elkt", false,
                    KIND_ELKT));
        }
        files.add(new ModelFile("ticket-600", TICKETS + "600_outgoingEdgeInLastSeparateNode.elkt", false, KIND_ELKT));
        for (String n : List.of("nonConsecutivePartitions", "partitions01", "partitions02", "withEdgeLabels")) {
            files.add(new ModelFile("partitioning-" + n, LAYERED_TESTS + "partitioning/" + n + ".elkt", false, KIND_ELKT));
        }
        files.add(new ModelFile("ticket-656", TICKETS + "656_brokenLayoutPartitions.elkt", false, KIND_ELKT));
        files.add(new ModelFile("ticket-528-nodeEdgeOverlap", TICKETS + "528_nodeEdgeOverlap.elkt", false, KIND_ELKT));
        files.add(new ModelFile("ticket-528-violatedNodeOrder", TICKETS + "528_violatedNodeOrder.elkt", false, KIND_ELKT));
        for (String n : List.of("linear_segments_cycle", "north_multiple", "north_south_fixed_side", "nsp1", "nsp2", "nsp3",
                "south_multiple")) {
            files.add(new ModelFile("north_south_ports-" + n, LAYERED_TESTS + "north_south_ports/" + n + ".elkt", false,
                    KIND_ELKT));
        }
        for (String n : List.of("backwardsEdges", "dummyNodeNoConnectedNode", "dummyNodeNoConnectingNode2",
                "longConflictingExample", "noCrossings", "nodeBetweenDummies", "oneCrossing", "sameTargetTogether",
                "sameTargetTogether2", "simpleConflictingExample", "simpleLongEdges01", "simpleLongEdges02", "smallExample",
                "timedAutomaton", "timedAutomatonMoreEdges")) {
            files.add(new ModelFile("preserve_order-" + n, LAYERED_TESTS + "preserve_order/" + n + ".elkt", false, KIND_ELKT));
        }
        for (String n : NODE_PLACEMENT_FILES) {
            files.add(new ModelFile("node_placement-" + n.replace('/', '-').replace(".elkt", ""),
                    LAYERED_TESTS + "node_placement/" + n, false, KIND_ELKT));
        }
        return files;
    }

    /** A hierarchy level: its target id (null = root) and the node and edge counts of its flat import. */
    record Level(String target, int nodes, int edges) { }

    /** Every level (an ElkNode with children, pre-order) of the file; levels without edges are skipped (stderr). */
    static List<Level> levels(ModelFile f) {
        ElkNode root = loadFile(f.rel);
        List<String> targets = new ArrayList<>();
        targets.add(null);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                if (n.getIdentifier() == null || targets.contains(n.getIdentifier())) {
                    throw new LayeredPlacementVectors.Bug(f.rel + ": node id " + n.getIdentifier() + " is missing or not unique");
                }
                targets.add(n.getIdentifier());
            }
        }
        List<Level> levels = new ArrayList<>();
        for (String t : targets) {
            Base b = new Base(new ElkGraphTransformer().importGraph(importTarget(loadFile(f.rel), t)));
            if (b.edges.isEmpty()) {
                System.err.println("skipped level " + f.id + " " + (t == null ? "root" : t) + " (no edges)");
            } else {
                levels.add(new Level(t, b.nodes.size(), b.edges.size()));
            }
        }
        return levels;
    }

    static double parseDoubleArg(String what, String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not a number: " + s, e);
        }
    }

    static void requirePairs(int length) {
        if (length % 2 != 0) {
            throw new IllegalArgumentException("key/value arguments come in pairs, got " + length);
        }
    }

    static TreeMap<String, Object> opts(Object... kv) {
        TreeMap<String, Object> m = new TreeMap<>();
        m.put(pid("SEPARATE_CONNECTED_COMPONENTS"), Z(false));
        requirePairs(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(pid((String) kv[i]), kv[i + 1]);
        }
        return m;
    }

    static Map<String, Object> D(double d) {
        return tv("double", Double.toString(d));
    }

    /**
     * The seeded-position configurator of the Java layered tests (BasicLayerAssignmentTest / BasicCycleBreakerTest
     * style, copied from the 7b recorder's interactiveConfigurator): every node of the hierarchy gets the strategy and
     * a random coordinate (java.util.Random(0).nextInt(maxPos)) where x or y is 0. BasicCrossingMinimizationTest
     * has no such configurator; INTERACTIVE crossing minimization reads the same node positions
     * (InteractiveCrossingMinimizer.java:99-112), so the 7b rule applies (C4).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void interactiveConfigurator(ElkNode graph, IProperty strategy, Object value, int maxPos) {
        Deque<ElkNode> queue = new LinkedList<>();
        queue.add(graph);
        Random rand = new Random(0);
        while (!queue.isEmpty()) {
            ElkNode node = queue.poll();
            queue.addAll(node.getChildren());
            node.setProperty(strategy, value);
            if (node.getX() == 0) {
                node.setX(rand.nextInt(maxPos));
            }
            if (node.getY() == 0) {
                node.setY(rand.nextInt(maxPos));
            }
        }
    }

    static final int SEED_MAX_POS = 10_000;

    /**
     * SemiInteractiveCrossMinProcessor sorts the nodes of a layer by the position OPTION of the node
     * (SemiInteractiveCrossMinProcessor.java:62-71, LayeredOptions.POSITION), not by its geometry: after the seeding,
     * every node without the option gets POSITION = (x, y) of its geometry.
     */
    static void positionOptionFromGeometry(ElkNode graph) {
        Deque<ElkNode> queue = new LinkedList<>(graph.getChildren());
        while (!queue.isEmpty()) {
            ElkNode node = queue.poll();
            queue.addAll(node.getChildren());
            if (!node.hasProperty(CoreOptions.POSITION)) {
                node.setProperty(CoreOptions.POSITION, new KVector(node.getX(), node.getY()));
            }
        }
    }

    static String levelName(String target) {
        return target == null ? "root" : target;
    }

    static Spec pipeline(ModelFile f, String target, String stop, String variant, TreeMap<String, Object> options) {
        return new Spec("models/" + f.id + "/" + levelName(target) + "/" + stop + "/" + variant, "models", f.rel, null, target,
                options, stop, null);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Group models (N2): strategy rows, processor stops and the variant set

    static final String P4S = "P4";
    static final String ILC = "IN_LAYER_CONSTRAINT_PROCESSOR", LANS = "LABEL_AND_NODE_SIZE_PROCESSOR",
            INMC = "INNERMOST_NODE_MARGIN_CALCULATOR", HPDS = "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR",
            NPR = "NODE_PLACEMENT_REPEATER";
    static final String NODE_PLACEMENT_STRATEGY = "NODE_PLACEMENT_STRATEGY", BK_STRAIGHTENING = "NODE_PLACEMENT_BK_EDGE_STRAIGHTENING",
            BK_ALIGNMENT = "NODE_PLACEMENT_BK_FIXED_ALIGNMENT", FAVOR_STRAIGHT = "NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES",
            DEFLECTION = "NODE_PLACEMENT_LINEAR_SEGMENTS_DEFLECTION_DAMPENING",
            FLEX_DEFAULT = "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_DEFAULT",
            FLEX_NODE = "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY",
            FLEX_RECOMPUTE = "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_RECOMPUTE_NODE_PLACEMENT";
    static final double DEFLECTION_NON_DEFAULT = 0.7;

    /** Options of a P4 row: the strategy plus pairs of (Java constant name, C4 value). */
    static TreeMap<String, Object> placement(NodePlacementStrategy s, Object... kv) {
        Object[] all = new Object[kv.length + 2];
        all[0] = NODE_PLACEMENT_STRATEGY;
        all[1] = E("NodePlacementStrategy", s);
        System.arraycopy(kv, 0, all, 2, kv.length);
        return opts(all);
    }

    /** A row whose input is the model with the seeded node positions (INTERACTIVE node placement, N2). */
    static Spec seeded(ModelFile f, String target, String variant) {
        Supplier<ElkNode> prepare = () -> {
            ElkNode root = loadFile(f.rel);
            interactiveConfigurator(root, LayeredOptions.NODE_PLACEMENT_STRATEGY, NodePlacementStrategy.INTERACTIVE,
                    SEED_MAX_POS);
            return root;
        };
        return new Spec("models/" + f.id + "/" + levelName(target) + "/" + P4S + "/" + variant, "models", null, prepare, target,
                placement(NodePlacementStrategy.INTERACTIVE), P4S, null);
    }

    static void variantRows(List<Spec> out, ModelFile f, Level level) {
        String t = level.target;
        for (EdgeStraighteningStrategy es : BK_MATRIX_MODELS.contains(f.id) ? EdgeStraighteningStrategy.values() : new EdgeStraighteningStrategy[0]) {
            for (FixedAlignment fa : FixedAlignment.values()) {
                out.add(pipeline(f, t, P4S, "bk-" + es.name() + "-" + fa.name(), placement(NodePlacementStrategy.BRANDES_KOEPF,
                        BK_STRAIGHTENING, E("EdgeStraighteningStrategy", es), BK_ALIGNMENT, E("FixedAlignment", fa))));
            }
        }
        for (NodePlacementStrategy s : List.of(NodePlacementStrategy.BRANDES_KOEPF, NodePlacementStrategy.NETWORK_SIMPLEX)) {
            out.add(pipeline(f, t, P4S, "favor-straight-edges-false-" + s.name(), placement(s, FAVOR_STRAIGHT, Z(false))));
        }
        out.add(pipeline(f, t, P4S, "deflection-dampening-0.7", placement(NodePlacementStrategy.LINEAR_SEGMENTS, DEFLECTION,
                D(DEFLECTION_NON_DEFAULT))));
        for (NodeFlexibility nf : NodeFlexibility.values()) {
            if (nf == NodeFlexibility.NONE) {
                continue;
            }
            out.add(pipeline(f, t, P4S, "flex-" + nf.name(), placement(NodePlacementStrategy.NETWORK_SIMPLEX, FLEX_DEFAULT,
                    E("NodeFlexibility", nf))));
            TreeMap<String, Object> recompute = placement(NodePlacementStrategy.NETWORK_SIMPLEX, FLEX_DEFAULT,
                    E("NodeFlexibility", nf), FLEX_RECOMPUTE, E("NodePlacementStrategy", NodePlacementStrategy.NETWORK_SIMPLEX));
            out.add(pipeline(f, t, P4S, "flex-" + nf.name() + "-recompute", recompute));
            out.add(pipeline(f, t, NPR, "flex-" + nf.name() + "-recompute", recompute));
        }
    }

    static void modelSpecs(List<Spec> out) {
        List<ModelFile> files = modelFiles();
        Map<String, List<Level>> levels = new LinkedHashMap<>();
        for (ModelFile f : files) {
            levels.put(f.id, levels(f));
        }
        List<ModelFile> smallest = files.stream().filter(f -> f.flattened).sorted(Comparator
                .comparingInt((ModelFile f) -> levels.get(f.id).stream().mapToInt(Level::nodes).sum())
                .thenComparingInt(f -> levels.get(f.id).stream().mapToInt(Level::edges).sum())
                .thenComparing(ModelFile::rel)).limit(3).toList();
        System.err.println("smallest flattened models " + smallest.stream().map(ModelFile::id).toList());
        for (ModelFile f : files) {
            for (Level lv : levels.get(f.id)) {
                for (NodePlacementStrategy s : NodePlacementStrategy.values()) {
                    out.add(s == NodePlacementStrategy.INTERACTIVE ? seeded(f, lv.target, s.name())
                            : pipeline(f, lv.target, P4S, s.name(), placement(s)));
                }
                for (String p : List.of(INMC, LANS, ILC, HPDS)) {
                    out.add(pipeline(f, lv.target, p, "default", opts()));
                }
                if (smallest.contains(f) || VARIANT_EXTRA.contains(f.id)) {
                    variantRows(out, f, lv);
                }
            }
        }
    }

    /**
     * The variant set is the three smallest flattened ptolemy models plus these .elkt models. TRIMMING (N3, 5 MB): the
     * mandated rows (five strategies and the processor stops on every level of every model, plus the scenarios) take
     * about 4.7 MB; one variant level costs 20-95 KB, so the variant set was trimmed from "every vendored .elkt" to the
     * ptolemy models only, with the extras listed here (see the header: the BK matrix, favorStraightEdges, the
     * deflection dampening and the flexibility families each dropped for the other .elkt models).
     */
    /** TRIMMING (T11, 5 MB): the BK straightening x alignment matrix runs on these two variant models only (the site rows need the headroom). */
    static final Set<String> BK_MATRIX_MODELS = Set.of("ptolemy-producer", "node_placement-bk-classes-classes_leftdown");
    static final Set<String> VARIANT_EXTRA = Set.of("node_placement-flexible_ports-graph01", "node_placement-flexible_ports-graph03",
            "node_placement-bk-classes-classes_leftdown");

    // Group scenarios: ELK JSON builders

    static List<Object> S(Object... a) {
        return new ArrayList<>(Arrays.asList(a));
    }

    @SafeVarargs
    static List<Object> steps(List<Object>... s) {
        return new ArrayList<>(Arrays.asList(s));
    }

    static List<Object> imp(String target) {
        return S("importGraph", target);
    }

    static List<Object> norm() {
        return S("normalise");
    }

    static List<Object> dump() {
        return S("dump");
    }

    static List<Object> set(String path, String constant, Object c4) {
        return S("setProperty", path, pid(constant), c4);
    }

    static List<Object> phase(String phase, String strategy) {
        return S("runPhase", phase, strategy);
    }

    static List<Object> proc(String member) {
        return S("runProcessor", member);
    }

    @SafeVarargs
    static List<Object> layersOf(List<String>... layers) {
        List<Object> spec = new ArrayList<>();
        for (List<String> l : layers) {
            spec.add(new ArrayList<Object>(l));
        }
        return S("layers", spec);
    }

    static List<String> L(String... paths) {
        return Arrays.asList(paths);
    }

    /** Root layout options as JSON members: constant name, value string, ... */
    static String ropts(String... kv) {
        StringBuilder sb = new StringBuilder();
        requirePairs(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            sb.append(sb.length() == 0 ? "" : ",").append('"').append(pid(kv[i])).append("\":\"").append(kv[i + 1]).append('"');
        }
        return sb.toString();
    }

    static String nodeJson(String id, double[] pos, String optsJson, String extra) {
        return "{\"id\":\"" + id + "\",\"width\":30,\"height\":30"
                + (pos == null ? "" : ",\"x\":" + pos[0] + ",\"y\":" + pos[1])
                + (optsJson == null || optsJson.isEmpty() ? "" : ",\"layoutOptions\":{" + optsJson + "}")
                + (extra == null ? "" : "," + extra) + "}";
    }

    static String edgesJson(String idPrefix, int[][] edges) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < edges.length; i++) {
            sb.append(i == 0 ? "" : ",").append("{\"id\":\"").append(idPrefix).append(i).append("\",\"sources\":[\"n")
                    .append(edges[i][0]).append("\"],\"targets\":[\"n").append(edges[i][1]).append("\"]}");
        }
        return sb.toString();
    }

    /** A flat graph: root options, n nodes n0.., optional positions, edges e0.. between n<a> and n<b>. */
    static String gj(String rootOpts, int n, double[][] pos, int[][] edges, Map<Integer, String> nodeOpts) {
        StringBuilder sb = new StringBuilder("{\"id\":\"root\",\"layoutOptions\":{" + rootOpts + "},\"children\":[");
        for (int i = 0; i < n; i++) {
            sb.append(i == 0 ? "" : ",").append(nodeJson("n" + i, pos == null ? null : pos[i],
                    nodeOpts == null ? null : nodeOpts.get(i), null));
        }
        return sb.append("],\"edges\":[").append(edgesJson("e", edges)).append("]}").toString();
    }

    static List<Spec> SCENARIOS;

    static String nds(String prefix, int n, double[][] pos, double[][] sizes, String... o) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String node = nodeJson(prefix + i, pos == null ? null : pos[i], i < o.length ? o[i] : null, null);
            out.add(sizes == null ? node : node.replace("\"width\":30,\"height\":30", "\"width\":" + sizes[i][0] + ",\"height\":" + sizes[i][1]));
        }
        return String.join(",", out);
    }

    /** Edges e0..: "a>b" or "a>b:CONSTANT=value" (one option). */
    static String eds(String... spec) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < spec.length; i++) {
            String[] opt = spec[i].split(":"), end = opt[0].split(">");
            out.add("{\"id\":\"e" + i + "\",\"sources\":[\"" + end[0] + "\"],\"targets\":[\"" + end[1] + "\"]"
                    + (opt.length > 1 ? ",\"layoutOptions\":{" + ropts(opt[1].split("=")) + "}" : "") + "}");
        }
        return String.join(",", out);
    }

    static String prt(String id, String side) {
        return "{\"id\":\"" + id + "\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + pid("PORT_SIDE") + "\":\"" + side + "\"}}";
    }

    static String flat(String rootOpts, String kids, String edges) {
        return "{\"id\":\"root\",\"layoutOptions\":{" + rootOpts + "},\"children\":[" + kids + "],\"edges\":[" + edges + "]}";
    }

    /** Root with one hierarchical node T (FIXED_SIDE ports; tOpts hold the options of the imported target). */
    static String hier(String tOpts, String ports, String kids, String edges) {
        return "{\"id\":\"root\",\"children\":[{\"id\":\"T\",\"width\":300,\"height\":200,\"layoutOptions\":{"
                + ropts("PORT_CONSTRAINTS", "FIXED_SIDE") + (tOpts.isEmpty() ? "" : "," + tOpts) + "},\"ports\":[" + ports
                + "],\"children\":[" + kids + "],\"edges\":[" + edges + "]}]}";
    }

    static String pj(String node, int index, String side, double[] xy) {
        return "{\"id\":\"" + node + ".p" + index + "\",\"width\":4,\"height\":4"
                + (xy == null ? "" : ",\"x\":" + xy[0] + ",\"y\":" + xy[1]) + ",\"layoutOptions\":{"
                + (side == null ? "" : "\"" + pid("PORT_SIDE") + "\":\"" + side + "\",") + "\"" + pid("PORT_INDEX") + "\":\""
                + index + "\"}}";
    }

    /** A node with ports of the given sides (ids <id>.p0, <id>.p1, ...); pc and pos may be null. */
    static String pnode(String id, String pc, double[] pos, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pj(id, i, sides[i], null));
        }
        return nodeJson(id, pos, pc == null ? null : ropts("PORT_CONSTRAINTS", pc), "\"ports\":[" + String.join(",", ports) + "]");
    }

    static String plain(String id) {
        return nodeJson(id, null, null, null);
    }

    static String at(String id, double x, double y) {
        return nodeJson(id, new double[] {x, y}, null, null);
    }

    static String join(String... parts) {
        return String.join(",", parts);
    }

    static String opt(String... kv) {
        return ropts(kv);
    }
}
