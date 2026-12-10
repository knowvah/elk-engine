// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 7 of the recorder tools/vectors/LayeredPhaseVectors.java (issue #143):
// the row builder and the model rows.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonParser;
import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.CycleBreakingStrategy;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.layered.options.LayeringStrategy;
import org.eclipse.elk.alg.layered.options.NodePromotionStrategy;
import org.eclipse.elk.alg.layered.options.OrderingStrategy;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPhaseVectorsRows extends LayeredPhaseVectorsSteps {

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
            throw new LayeredPhaseVectors.Bug("row " + s.id + " does not finish within " + ROW_TIMEOUT_SECONDS + " s");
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
        Result first = execute(s, load.get(), parsed);
        Result second;
        if (s.path == null) {
            inputElk = export(load.get());
            second = execute(s, ElkGraphJson.forGraph(inputElk).toElk(), parsed);
        } else {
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
    // Group models (B1, B5)

    record ModelFile(String id, String rel, boolean flattened, String kind) { }

    static final String KIND_PTOLEMY = "ptolemy", KIND_LAYER = "layer", KIND_PARTITION = "partition";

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
                    KIND_LAYER));
        }
        files.add(new ModelFile("ticket-600", TICKETS + "600_outgoingEdgeInLastSeparateNode.elkt", false, KIND_LAYER));
        for (String n : List.of("nonConsecutivePartitions", "partitions01", "partitions02", "withEdgeLabels")) {
            files.add(new ModelFile("partitioning-" + n, LAYERED_TESTS + "partitioning/" + n + ".elkt", false,
                    KIND_PARTITION));
        }
        files.add(new ModelFile("ticket-656", TICKETS + "656_brokenLayoutPartitions.elkt", false, KIND_PARTITION));
        return files;
    }

    /** A hierarchy level: its target id (null = root) and the node and edge counts of its flat import. */
    record Level(String target, int nodes, int edges, boolean zeroHeight) { }

    /** Every level (an ElkNode with children, pre-order) of the file; levels without edges are skipped (stderr). */
    static List<Level> levels(ModelFile f) {
        ElkNode root = loadFile(f.rel);
        List<String> targets = new ArrayList<>();
        targets.add(null);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                if (n.getIdentifier() == null || targets.contains(n.getIdentifier())) {
                    throw new LayeredPhaseVectors.Bug(f.rel + ": node id " + n.getIdentifier() + " is missing or not unique");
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
                boolean zero = b.nodes.stream().anyMatch(n -> n.getType() == LNode.NodeType.NORMAL && n.getSize().y <= 0);
                levels.add(new Level(t, b.nodes.size(), b.edges.size(), zero));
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

    static Spec pipeline(ModelFile f, String target, String token, String strategy, String variant, String stop,
            TreeMap<String, Object> options) {
        String id = "models/" + f.id + "/" + (target == null ? "root" : target) + "/" + token + "/" + strategy
                + (variant == null ? "" : "/" + variant);
        return new Spec(id, "models", f.rel, null, target, options, stop, null);
    }

    static Spec interactivePipeline(ModelFile f, String target, boolean cycleBreaking) {
        String token = cycleBreaking ? "P1" : "P2";
        Spec s = pipeline(f, target, token, "INTERACTIVE", null, token,
                cycleBreaking ? opts("CYCLE_BREAKING_STRATEGY", E("CycleBreakingStrategy", "INTERACTIVE"))
                        : opts("LAYERING_STRATEGY", E("LayeringStrategy", "INTERACTIVE")));
        Supplier<ElkNode> prepare = () -> {
            ElkNode root = loadFile(f.rel);
            if (cycleBreaking) {
                interactiveConfigurator(root, LayeredOptions.CYCLE_BREAKING_STRATEGY, CycleBreakingStrategy.INTERACTIVE, 100);
            } else {
                interactiveConfigurator(root, LayeredOptions.LAYERING_STRATEGY, LayeringStrategy.INTERACTIVE, 10_000);
            }
            return root;
        };
        return new Spec(s.id, s.group, null, prepare, s.target, s.options, s.stop, null);
    }

    static void layererRows(List<Spec> out, ModelFile f, Level level, String token, String stop, String variant) {
        String target = level.target;
        for (LayeringStrategy ls : LayeringStrategy.values()) {
            if (ls == LayeringStrategy.STRETCH_WIDTH && level.zeroHeight) {
                // StretchWidthLayerer.computeNormalizedSize divides by the minimum NORMAL node height before it is
                // clamped to 1 (StretchWidthLayerer.java:149 vs :151): a zero-height node gives Infinity, conditionGoUp()
                // is always true and the reset branch (maxWidth++) never ends. The Java tests avoid it through
                // @DefaultConfiguration node sizes, which B5 does not reproduce: the row is not recorded.
                System.err.println("skipped row " + f.id + " " + (target == null ? "root" : target) + " " + token
                        + "/STRETCH_WIDTH (zero-height node, oracle does not terminate)");
                continue;
            }
            if (ls == LayeringStrategy.INTERACTIVE) {
                Spec s = interactivePipeline(f, target, false);
                out.add(new Spec(s.id.replace("/P2/INTERACTIVE", "/" + token + "/INTERACTIVE"), s.group, null, s.prepare,
                        s.target, s.options, stop, null));
            } else {
                out.add(pipeline(f, target, token, ls.name(), variant, stop, opts("LAYERING_STRATEGY", E("LayeringStrategy", ls))));
            }
        }
    }

    static void variantRows(List<Spec> out, ModelFile f, String target) {
        for (NodePromotionStrategy p : NodePromotionStrategy.values()) {
            if (p != NodePromotionStrategy.NONE) {
                out.add(pipeline(f, target, "NODE_PROMOTION", "LONGEST_PATH", p.name(), "NODE_PROMOTION",
                        opts("LAYERING_STRATEGY", E("LayeringStrategy", "LONGEST_PATH"), "LAYERING_NODE_PROMOTION_STRATEGY",
                                E("NodePromotionStrategy", p))));
            }
        }
        String hdn = "HIGH_DEGREE_NODE_LAYER_PROCESSOR";
        out.add(pipeline(f, target, hdn, "NETWORK_SIMPLEX", "treatment", hdn, opts("HIGH_DEGREE_NODES_TREATMENT", Z(true))));
        out.add(pipeline(f, target, hdn, "NETWORK_SIMPLEX", "treatment-threshold-3", hdn,
                opts("HIGH_DEGREE_NODES_TREATMENT", Z(true), "HIGH_DEGREE_NODES_THRESHOLD", I(3))));
        for (String ls : List.of("BF_MODEL_ORDER", "DF_MODEL_ORDER")) {
            out.add(pipeline(f, target, "P2", ls, "cb-model-order", "P2",
                    opts("CYCLE_BREAKING_STRATEGY", E("CycleBreakingStrategy", "MODEL_ORDER"), "LAYERING_STRATEGY",
                            E("LayeringStrategy", ls))));
        }
        for (OrderingStrategy o : List.of(OrderingStrategy.PREFER_EDGES, OrderingStrategy.NODES_AND_EDGES)) {
            out.add(pipeline(f, target, "P1", "MODEL_ORDER", o == OrderingStrategy.PREFER_EDGES ? "prefer-edges" : "nodes-and-edges",
                    "P1", opts("CYCLE_BREAKING_STRATEGY", E("CycleBreakingStrategy", "MODEL_ORDER"),
                            "CONSIDER_MODEL_ORDER_STRATEGY", E("OrderingStrategy", o))));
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
        for (ModelFile f : files) {
            for (Level lv : levels.get(f.id)) {
                String t = lv.target;
                boolean ptolemy = f.kind.equals(KIND_PTOLEMY);
                if (ptolemy) {
                    for (CycleBreakingStrategy cb : CycleBreakingStrategy.values()) {
                        out.add(cb == CycleBreakingStrategy.INTERACTIVE ? interactivePipeline(f, t, true)
                                : pipeline(f, t, "P1", cb.name(), null, "P1", opts("CYCLE_BREAKING_STRATEGY", E("CycleBreakingStrategy", cb))));
                    }
                    layererRows(out, f, lv, "P2", "P2", null);
                } else if (f.id.equals("ticket-600")) {
                    out.add(pipeline(f, t, "P1", "DEPTH_FIRST", null, "P1", opts()));
                }
                if (f.kind.equals(KIND_LAYER)) {
                    layererRows(out, f, lv, "LAYER_CONSTRAINT_POSTPROCESSOR", "LAYER_CONSTRAINT_POSTPROCESSOR", null);
                } else if (f.kind.equals(KIND_PARTITION)) {
                    layererRows(out, f, lv, "PARTITION_POSTPROCESSOR", "PARTITION_POSTPROCESSOR", null);
                }
                if (smallest.contains(f) || !ptolemy) {
                    variantRows(out, f, t);
                }
            }
        }
    }
}
