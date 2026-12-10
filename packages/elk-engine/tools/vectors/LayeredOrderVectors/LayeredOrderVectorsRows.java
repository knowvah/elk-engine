// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 5 of the recorder tools/vectors/LayeredOrderVectors.java (issue #143):
// the pipeline rows, the row machinery and the model files and builders.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonParser;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.intermediate.IntermediateProcessorStrategy;
import org.eclipse.elk.alg.layered.options.CrossingMinimizationStrategy;
import org.eclipse.elk.alg.layered.options.CycleBreakingStrategy;
import org.eclipse.elk.alg.layered.options.GreedySwitchType;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.layered.options.LayeringStrategy;
import org.eclipse.elk.alg.layered.options.OrderingStrategy;
import org.eclipse.elk.alg.layered.p3order.LayerSweepCrossingMinimizer;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredOrderVectorsRows extends LayeredOrderVectorsInputs {

    // ------------------------------------------------------------------------------------------------------------
    // Pipeline rows (B1)

    static final Map<Class<?>, List<String>> PROCESSOR_NAMES = new HashMap<>();

    static void buildProcessorNames() {
        PROCESSOR_NAMES.clear();
        for (IntermediateProcessorStrategy s : IntermediateProcessorStrategy.values()) {
            if (s == IntermediateProcessorStrategy.ONE_SIDED_GREEDY_SWITCH
                    || s == IntermediateProcessorStrategy.TWO_SIDED_GREEDY_SWITCH) {
                continue; // LayerSweepCrossingMinimizer instances: named by nameOf through their CrossMinType
            }
            PROCESSOR_NAMES.computeIfAbsent(s.create().getClass(), k -> new ArrayList<>()).add(s.name());
        }
        for (CycleBreakingStrategy s : CycleBreakingStrategy.values()) {
            PROCESSOR_NAMES.computeIfAbsent(s.create().getClass(), k -> new ArrayList<>()).add(P1 + "/" + s.name());
        }
        for (LayeringStrategy s : LayeringStrategy.values()) {
            PROCESSOR_NAMES.computeIfAbsent(s.create().getClass(), k -> new ArrayList<>()).add(P2 + "/" + s.name());
        }
        for (CrossingMinimizationStrategy s : CrossingMinimizationStrategy.values()) {
            if (s == CrossingMinimizationStrategy.INTERACTIVE || s == CrossingMinimizationStrategy.NONE) {
                PROCESSOR_NAMES.computeIfAbsent(s.create().getClass(), k -> new ArrayList<>()).add(P3 + "/" + s.name());
            }
        }
    }

    /** The CrossMinType of a LayerSweepCrossingMinimizer (private field, read by reflection). */
    static LayerSweepCrossingMinimizer.CrossMinType crossMinType(LayerSweepCrossingMinimizer s) {
        try {
            Field f = LayerSweepCrossingMinimizer.class.getDeclaredField("crossMinType");
            f.setAccessible(true);
            return (LayerSweepCrossingMinimizer.CrossMinType) f.get(s);
        } catch (ReflectiveOperationException e) {
            throw new LayeredOrderVectors.Bug("cannot read LayerSweepCrossingMinimizer.crossMinType: " + e);
        }
    }

    /**
     * The recorded name of a processor of the assembled algorithm: an IntermediateProcessorStrategy member, or
     * "P<n>_<PHASE>/<STRATEGY>". The two greedy switch arms and the LAYER_SWEEP / MEDIAN_LAYER_SWEEP phases are all
     * LayerSweepCrossingMinimizer instances (IntermediateProcessorStrategy.java:316-317, :361-362,
     * CrossingMinimizationStrategy.java:67-71) told apart by their CrossMinType.
     */
    static String nameOf(Object processor) {
        if (processor instanceof LayerSweepCrossingMinimizer s) {
            return switch (crossMinType(s)) {
                case BARYCENTER -> P3 + "/LAYER_SWEEP";
                case MEDIAN -> P3 + "/MEDIAN_LAYER_SWEEP";
                case ONE_SIDED_GREEDY_SWITCH -> "ONE_SIDED_GREEDY_SWITCH";
                case TWO_SIDED_GREEDY_SWITCH -> "TWO_SIDED_GREEDY_SWITCH";
            };
        }
        List<String> names = PROCESSOR_NAMES.get(processor.getClass());
        if (names == null) {
            return "UNNAMED/" + processor.getClass().getName(); // a P4/P5 phase or a later processor: never allowed
        }
        if (names.size() != 1) {
            throw new LayeredOrderVectors.Bug("row " + currentRow + ": processor class " + processor.getClass().getName() + " has names "
                    + names);
        }
        return names.get(0);
    }

    static boolean allowed(String name) {
        return SEVEN_B.contains(name) || SEVEN_C.contains(name) || name.startsWith(P1 + "/") || name.startsWith(P2 + "/")
                || name.startsWith(P3 + "/");
    }

    /** The name of the processor a row stops after: "P1", "P2", "P3" (the configured phase) or a processor member. */
    static String stopName(String stop, LGraph g) {
        return switch (stop) {
            case "P1" -> P1 + "/" + g.getProperty(LayeredOptions.CYCLE_BREAKING_STRATEGY).name();
            case "P2" -> P2 + "/" + g.getProperty(LayeredOptions.LAYERING_STRATEGY).name();
            case "P3" -> P3 + "/" + g.getProperty(LayeredOptions.CROSSING_MINIMIZATION_STRATEGY).name();
            default -> IntermediateProcessorStrategy.valueOf(stop).name();
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Result runPipeline(Spec s, ElkNode root) {
        currentRow = s.id;
        ElkNode target = importTarget(root, s.target);
        s.options.forEach((id, c4) -> setProperty(target, id, c4));
        LGraph g = new ElkGraphTransformer().importGraph(target);
        Base base = new Base(g);
        if (g.getProperty(LayeredOptions.RANDOM_SEED) == 0) {
            throw new LayeredOrderVectors.Bug("row " + s.id + ": random seed 0 (stop condition)");
        }
        ElkLayered layered = new ElkLayered();
        ElkLayered.TestExecutionState state = layered.prepareLayoutTest(g);
        if (state.getGraphs().size() != 1 || state.getGraphs().get(0) != g) {
            throw new LayeredOrderVectors.Bug("row " + s.id + ": the graph was split into components");
        }
        base.snapshot();
        var plan = layered.getLayoutTestConfiguration(state);
        String stop = stopName(s.stop, g);
        List<String> names = new ArrayList<>();
        int stopAt = -1;
        for (int i = 0; i < plan.size() && stopAt < 0; i++) {
            names.add(nameOf(plan.get(i)));
            stopAt = names.get(i).equals(stop) ? i : -1;
        }
        if (stopAt < 0) {
            throw new LayeredOrderVectors.NotInPlan("row " + s.id + ": " + stop + " is not part of the algorithm " + names);
        }
        List<Object> prefix = new ArrayList<>(names.subList(0, stopAt + 1));
        for (Object name : prefix) {
            if (!allowed((String) name)) {
                throw new LayeredOrderVectors.Refusal("row " + s.id + ": prefix names " + name + ", outside the 7b and 7c sets", (String) name);
            }
        }
        for (int i = 0; i <= stopAt; i++) {
            if (names.get(i).equals(P1 + "/BFS_NODE_ORDER")) {
                guardBfsSources(g);
            }
            layered.runLayoutTestStep(state);
        }
        return new Result(phaseDump(base), prefix);
    }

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
            throw new LayeredOrderVectors.Bug("row " + s.id + " does not finish within " + ROW_TIMEOUT_SECONDS + " s");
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
        // Code review: ptolemy-cookies (13 nodes) is outside the "three smallest flattened" variant set only because the
        // five older flattened models have 11 nodes, so it gets no greedySwitch variant rows. Revisit if a flattened
        // ptolemy model smaller than 13 nodes is vendored or one is removed.
        for (String[] p : new String[][] {{"flattened/ptango_cookies_Cookies.json", "cookies"}}) {
            files.add(new ModelFile("ptolemy-" + p[1], ORDER_PTOLEMY + p[0], p[0].startsWith("flattened/"), KIND_PTOLEMY));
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
                    throw new LayeredOrderVectors.Bug(f.rel + ": node id " + n.getIdentifier() + " is missing or not unique");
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

    static int parseIntArg(String what, String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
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

    /** A row whose input is the model with seeded node positions (INTERACTIVE and semi-interactive crossing minimization). */
    static Spec seeded(ModelFile f, String target, String stop, String variant, TreeMap<String, Object> options,
            CrossingMinimizationStrategy strategy, boolean positionOption) {
        Supplier<ElkNode> prepare = () -> {
            ElkNode root = loadFile(f.rel);
            interactiveConfigurator(root, LayeredOptions.CROSSING_MINIMIZATION_STRATEGY, strategy, SEED_MAX_POS);
            if (positionOption) {
                positionOptionFromGeometry(root);
            }
            return root;
        };
        return new Spec("models/" + f.id + "/" + levelName(target) + "/" + stop + "/" + variant, "models", null, prepare,
                target, options, stop, null);
    }

    static Map<String, Object> strategyOf(CrossingMinimizationStrategy s) {
        return E("CrossingMinimizationStrategy", s);
    }

    static TreeMap<String, Object> sweep(Object... kv) {
        Object[] all = new Object[kv.length + 2];
        all[0] = "CROSSING_MINIMIZATION_STRATEGY";
        all[1] = strategyOf(CrossingMinimizationStrategy.LAYER_SWEEP);
        System.arraycopy(kv, 0, all, 2, kv.length);
        return opts(all);
    }

    static void variantRows(List<Spec> out, ModelFile f, Level level, boolean hierarchical) {
        String t = level.target;
        String ls = "LAYER_SWEEP";
        for (GreedySwitchType g : GreedySwitchType.values()) {
            for (int thoroughness : new int[] {1, 7}) {
                out.add(pipeline(f, t, "P3", ls + "/greedy-" + g.name() + "-thoroughness-" + thoroughness,
                        sweep("CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE", E("GreedySwitchType", g), "THOROUGHNESS",
                                I(thoroughness))));
            }
        }
        out.add(seeded(f, t, "P3", ls + "/semi-interactive", sweep("CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)),
                CrossingMinimizationStrategy.LAYER_SWEEP, true));
        for (OrderingStrategy o : List.of(OrderingStrategy.PREFER_EDGES, OrderingStrategy.NODES_AND_EDGES)) {
            out.add(pipeline(f, t, "P3", ls + "/model-order-" + o.name(),
                    sweep("CONSIDER_MODEL_ORDER_STRATEGY", E("OrderingStrategy", o))));
            out.add(pipeline(f, t, "P3", ls + "/model-order-" + o.name() + "-force-node-order",
                    sweep("CONSIDER_MODEL_ORDER_STRATEGY", E("OrderingStrategy", o),
                            "CROSSING_MINIMIZATION_FORCE_NODE_MODEL_ORDER", Z(true))));
        }
        if (hierarchical) {
            for (double sweepiness : new double[] {1, -1}) {
                out.add(pipeline(f, t, "P3", ls + "/hierarchical-sweepiness-" + (sweepiness > 0 ? "plus-1" : "minus-1"),
                        sweep("CROSSING_MINIMIZATION_HIERARCHICAL_SWEEPINESS", D(sweepiness))));
            }
        }
    }

    /** The processor stops of every level (ptolemy and .elkt alike): default options, or the option the processor needs. */
    static void processorStops(List<Spec> out, ModelFile f, Level level) {
        String t = level.target;
        // processor stops: the processors are in the algorithm only when the graph asks for them (NotInPlan rows are
        // skipped and counted): INVERTED_PORT_PROCESSOR needs NON_FREE_PORTS, NORTH_SOUTH_PORT_PREPROCESSOR
        // NORTH_SOUTH_PORTS, HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR EXTERNAL_PORTS (GraphConfigurator, the phases'
        // processor configurations).
        for (String p : List.of("PORT_SIDE_PROCESSOR", "PORT_LIST_SORTER", "LONG_EDGE_SPLITTER", "INVERTED_PORT_PROCESSOR",
                "NORTH_SOUTH_PORT_PREPROCESSOR", "HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR")) {
            out.add(pipeline(f, t, p, "default", sweep()));
        }
        out.add(seeded(f, t, "SEMI_INTERACTIVE_CROSSMIN_PROCESSOR", "semi-interactive",
                sweep("CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)), CrossingMinimizationStrategy.LAYER_SWEEP, true));
        out.add(pipeline(f, t, "SORT_BY_INPUT_ORDER_OF_MODEL", "PREFER_EDGES",
                sweep("CONSIDER_MODEL_ORDER_STRATEGY", E("OrderingStrategy", OrderingStrategy.PREFER_EDGES))));
        for (GreedySwitchType g : List.of(GreedySwitchType.ONE_SIDED, GreedySwitchType.TWO_SIDED)) {
            out.add(pipeline(f, t, g.name() + "_GREEDY_SWITCH", "default",
                    sweep("CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE", E("GreedySwitchType", g))));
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
                for (CrossingMinimizationStrategy cm : CrossingMinimizationStrategy.values()) {
                    TreeMap<String, Object> o = opts("CROSSING_MINIMIZATION_STRATEGY", strategyOf(cm));
                    out.add(cm == CrossingMinimizationStrategy.INTERACTIVE ? seeded(f, lv.target, "P3", cm.name(), o, cm, false)
                            : pipeline(f, lv.target, "P3", cm.name(), o));
                }
                processorStops(out, f, lv);
                if (smallest.contains(f) || f.kind.equals(KIND_ELKT)) {
                    variantRows(out, f, lv, levels.get(f.id).size() > 1 || lv.target != null);
                }
            }
        }
    }
}
