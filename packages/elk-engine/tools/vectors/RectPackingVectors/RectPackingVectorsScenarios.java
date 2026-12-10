// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 3 of the recorder tools/vectors/RectPackingVectors.java (issue #143):
// the graph builders, the corpus, the scenarios, the sort rows and the JSON helpers.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.eclipse.elk.alg.rectpacking.options.OptimizationGoal;
import org.eclipse.elk.alg.rectpacking.options.RectPackingOptions;
import org.eclipse.elk.alg.rectpacking.p1widthapproximation.WidthApproximationStrategy;
import org.eclipse.elk.alg.rectpacking.p2packing.PackingStrategy;
import org.eclipse.elk.alg.rectpacking.p3whitespaceelimination.WhiteSpaceEliminationStrategy;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.core.options.SizeConstraint;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.util.ElkGraphUtil;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

abstract class RectPackingVectorsScenarios extends RectPackingVectorsOptions {

    // ------------------------------------------------------------------------------------------------------------
    // Graph building helpers

    static ElkNode newRoot() {
        ElkNode root = ElkGraphUtil.createGraph();
        root.setIdentifier(ROOT_ID);
        return root;
    }

    static ElkNode node(ElkNode parent, String id, double w, double h) {
        ElkNode n = ElkGraphUtil.createNode(parent);
        n.setIdentifier(id);
        n.setLocation(0, 0);
        n.setDimensions(w, h);
        return n;
    }

    static ElkLabel label(ElkGraphElement owner, String id, String text, double x, double y) {
        ElkLabel l = ElkGraphUtil.createLabel(text, owner);
        l.setIdentifier(id);
        l.setLocation(x, y);
        l.setDimensions(LABEL_CHAR_WIDTH * text.length(), LABEL_HEIGHT);
        return l;
    }

    static ElkPort port(ElkNode n, String id, double x, double y, PortSide side) {
        ElkPort p = ElkGraphUtil.createPort(n);
        p.setIdentifier(id);
        p.setLocation(x, y);
        p.setDimensions(4, 4);
        p.setProperty(CoreOptions.PORT_SIDE, side);
        return p;
    }

    static double pick(Random r, double[] from) {
        return from[r.nextInt(from.length)];
    }

    /** Labels (0-2) and ports (0-3, some with a label) on a node. */
    static void decorate(ElkNode n, Random r) {
        int labels = r.nextInt(3);
        for (int l = 0; l < labels; l++) {
            label(n, n.getIdentifier() + "_l" + l, "Lbl" + "x".repeat(r.nextInt(6)), 2, 2);
        }
        int ports = r.nextInt(4);
        for (int q = 0; q < ports; q++) {
            PortSide side = SIDES[r.nextInt(4)];
            double along = r.nextInt(Math.max(1, (int) n.getWidth()));
            double x = side == PortSide.WEST ? -4 : side == PortSide.EAST ? n.getWidth() : along;
            double y = side == PortSide.NORTH ? -4 : side == PortSide.SOUTH ? n.getHeight() : Math.min(along, n.getHeight());
            ElkPort p = port(n, n.getIdentifier() + "_p" + q, x, y, side);
            if (r.nextBoolean()) {
                label(p, p.getIdentifier() + "_l", "P" + q, 0, 0);
            }
        }
    }

    /** Sizes: style 0 mixed, 1 mostly small with some big, 2 equal heights, 3 equal heights with every fifth node taller. */
    static void leaf(ElkNode parent, Random r, String id, int style, int i, boolean deco) {
        double w = pick(r, WIDTHS), h = pick(r, HEIGHTS);
        if (style == 1) {
            boolean big = r.nextInt(5) == 0;
            w = big ? 140 + r.nextInt(120) : 20 + r.nextInt(30);
            h = big ? 120 + r.nextInt(100) : 20 + r.nextInt(30);
        } else if (style == 2) {
            h = 40;
        } else if (style == 3) {
            h = i % 5 == 4 ? 120 : 50;
        }
        ElkNode n = node(parent, id, w, h);
        if (deco) {
            decorate(n, r);
        }
    }

    static ElkNode flat(long seed, int n, int style, boolean deco) {
        Random r = new Random(seed);
        ElkNode root = newRoot();
        for (int i = 0; i < n; i++) {
            leaf(root, r, "n" + i, style, i, deco);
        }
        return root;
    }

    static ElkNode compound(ElkNode parent, Random r, String id, int kids, boolean nested) {
        ElkNode c = node(parent, id, 0, 0);
        label(c, id + "_l", "Compound " + id, 2, 2);
        for (int i = 0; i < kids; i++) {
            if (nested && i == kids - 1) {
                compound(c, r, id + "_c", 2, false);
            } else {
                leaf(c, r, id + "_" + i, 0, i, i % 2 == 0);
            }
        }
        return c;
    }

    static ElkNode hier(long seed) {
        Random r = new Random(seed);
        ElkNode root = newRoot();
        compound(root, r, "a", 4, false);
        leaf(root, r, "b", 0, 1, false);
        compound(root, r, "c", 3, true);
        leaf(root, r, "d", 0, 3, true);
        leaf(root, r, "e", 0, 4, false);
        return root;
    }

    static ElkNode explicit(double[] ws, double[] hs) {
        ElkNode root = newRoot();
        for (int i = 0; i < ws.length; i++) {
            node(root, "n" + i, ws[i], hs[i]);
        }
        return root;
    }

    // ---- random rows

    static Consumer<ElkNode> randomOptions(long seed) {
        return g -> {
            Random r = new Random(seed);
            double[] aspects = {0.5, 1.0, 1.3, 2.0, 3.0};
            if (r.nextInt(4) > 0) {
                g.setProperty(RectPackingOptions.ASPECT_RATIO, aspects[r.nextInt(aspects.length)]);
            }
            OptimizationGoal[] goals = OptimizationGoal.values();
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, goals[r.nextInt(goals.length)]);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT, r.nextBoolean());
            if (r.nextInt(4) == 0) {
                g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
                g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, 40.0 + r.nextInt(560));
            }
            int p = r.nextInt(8);
            PackingStrategy packing = p < 6 ? PackingStrategy.COMPACTION : p == 6 ? PackingStrategy.SIMPLE : PackingStrategy.NONE;
            g.setProperty(RectPackingOptions.PACKING_STRATEGY, packing);
            if (packing != PackingStrategy.NONE) {
                WhiteSpaceEliminationStrategy[] ws = WhiteSpaceEliminationStrategy.values();
                g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, ws[r.nextInt(ws.length)]);
            }
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, r.nextInt(3) == 0);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 1 + r.nextInt(4));
            g.setProperty(RectPackingOptions.SPACING_NODE_NODE, (double) new int[] {0, 5, 15, 25}[r.nextInt(4)]);
            if (r.nextInt(3) == 0) {
                g.setProperty(RectPackingOptions.PADDING, new ElkPadding(r.nextInt(10)));
            }
            g.setProperty(RectPackingOptions.ORDER_BY_SIZE, r.nextInt(4) == 0);
            g.setProperty(RectPackingOptions.TRYBOX, r.nextInt(5) == 0);
            boolean interactive = r.nextInt(4) == 0;
            g.setProperty(RectPackingOptions.INTERACTIVE, interactive);
            int n = g.getChildren().size();
            for (ElkNode c : g.getChildren()) {
                if (interactive && r.nextInt(3) == 0) {
                    c.setProperty(RectPackingOptions.DESIRED_POSITION, r.nextInt(n + 2));
                }
                if (r.nextInt(8) == 0) {
                    c.setProperty(RectPackingOptions.IN_NEW_ROW, true);
                }
            }
        };
    }

    static ElkNode zeroSized(int n) {
        ElkNode root = newRoot();
        for (int i = 0; i < n; i++) {
            node(root, "n" + i, 0, 0);
        }
        return root;
    }

    // ---- corpus

    static final Map<String, String> MODEL_SHA = new LinkedHashMap<>();

    static {
        for (String line : RectPackingVectors.MODELS_TABLE.split("\n")) {
            String l = line.strip();
            if (!l.isEmpty()) {
                MODEL_SHA.put(l.substring(l.indexOf("  ") + 2).strip(), l.substring(0, l.indexOf("  ")));
            }
        }
    }

    static Path modelPath(String key) {
        if (key.startsWith("repo:")) {
            return REPO.resolve(key.substring(5));
        }
        String dir = System.getenv(MODELS_ENV);
        if (dir == null) {
            throw new RectPackingVectors.Bug(MODELS_ENV + " is not set (tools/vectors/rectpacking-vectors.sh sets it)");
        }
        return Path.of(dir).resolve(key.substring("models:".length()));
    }

    static void verifyModels() throws Exception {
        for (Map.Entry<String, String> e : MODEL_SHA.entrySet()) {
            String actual = sha256(modelPath(e.getKey()));
            if (!actual.equals(e.getValue())) {
                throw new RectPackingVectors.Bug("model " + e.getKey() + " has sha256 " + actual + ", the table says " + e.getValue());
            }
        }
    }

    static ElkNode loadModel(String key) {
        Resource r = new ResourceSetImpl().getResource(URI.createFileURI(modelPath(key).toAbsolutePath().toString()), true);
        if (!r.getErrors().isEmpty() || r.getContents().isEmpty() || !(r.getContents().get(0) instanceof ElkNode)) {
            throw new RectPackingVectors.Bug("cannot load " + key + ": " + r.getErrors());
        }
        ElkNode g = (ElkNode) r.getContents().get(0);
        List<ElkGraphElement> elements = new ArrayList<>();
        elements.add(g);
        for (TreeIterator<EObject> it = g.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkGraphElement e) {
                elements.add(e);
            }
        }
        int counter = 0;
        for (ElkGraphElement e : elements) {
            List<IProperty<?>> unresolved = new ArrayList<>();
            for (Map.Entry<IProperty<?>, Object> entry : e.getProperties()) {
                if (entry.getValue() != null && entry.getValue().getClass().getSimpleName().equals("LayoutOptionProxy")) {
                    unresolved.add(entry.getKey());
                }
            }
            unresolved.forEach(k -> e.getProperties().removeKey(k));
            if (e.getIdentifier() == null || e.getIdentifier().isEmpty()) {
                e.setIdentifier(e.eClass().getName().toLowerCase() + counter++);
            }
        }
        return g;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Shapes

    static List<Spec> shapes(Random rnd) {
        List<Spec> l = new ArrayList<>();
        List<Factor> all = factors();
        List<Factor> alg = new ArrayList<>(all);
        alg.removeIf(x -> x.micro());
        long s1 = rnd.nextLong(), s2 = rnd.nextLong(), s3 = rnd.nextLong(), s4 = rnd.nextLong(), s5 = rnd.nextLong();
        l.add(new Spec("mix9", () -> flat(s1, 9, 0, true), false, true, false, false, true, all));
        l.add(new Spec("wide14", () -> flat(s2, 14, 1, false), false, true, false, false, false, alg));
        l.add(new Spec("tall12", () -> flat(s3, 12, 3, false), false, false, false, false, false, alg));
        l.add(new Spec("hier", () -> hier(s4), false, true, false, false, true, all));
        List<Factor> small = pick("default", "trybox", "orderBySize", "aspect2_0", "comboTargetIterationsToAspect", "interactiveDesiredTies");
        l.add(new Spec("eq5", () -> flat(s5, 5, 2, false), false, true, false, false, false, small));
        l.add(new Spec("stk4", () -> explicit(new double[] {30, 40, 30, 50}, new double[] {100, 20, 20, 30}), false, true, false, false,
                false, small));
        l.add(new Spec("single1", () -> explicit(new double[] {70}, new double[] {40}), false, true, false, false, false, small));
        l.add(new Spec("two2", () -> explicit(new double[] {70, 20}, new double[] {40, 90}), false, true, false, false, false, small));
        for (int k = 0; k < 80; k++) {
            long seed = rnd.nextLong();
            Random r = new Random(seed);
            int n = k < 24 ? 1 + r.nextInt(20) : 1 + r.nextInt(60);
            int style = r.nextInt(4);
            boolean deco = r.nextInt(3) == 0;
            long optSeed = r.nextLong();
            Factor fx = new Factor("random", randomOptions(optSeed), false, true);
            l.add(new Spec("rand" + k, () -> flat(seed, n, style, deco), false, k < 24, true, false, false, List.of(fx)));
        }
        edgeSpecs(l);
        for (String m : List.of("repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayout_mixedHierarchy.elkt",
                "repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveRectpacking_oneBigNode.elkt",
                "models:examples/user-hints/interactive-constraints/interactiveRectpacking_hierarchy.elkt")) {
            String name = m.substring(m.lastIndexOf('/') + 1, m.lastIndexOf('.'));
            l.add(new Spec("corpus/" + name, () -> loadModel(m), false, true, true, true, false, pick("default")));
        }
        armSpecs(l);
        return l;
    }

    /**
     * Arms of the p1/p2 code that no scenario above reaches (mission 8c, T14b; found by a seeded search of the port, issue #73 inputs
     * discarded). Appended after every other scenario: the random stream is not touched and the ids of the earlier rows do not change.
     * Each row's input is fixed (no Random).
     */
    static void armSpecs(List<Spec> l) {
        // AreaApproximation.java:157 and :98: findBestCandidate returns null when more than two options tie, the dereference throws (a throws row)
        arm(l, "noBestCandidate", new double[] {0, 0}, new double[] {0, 0}, g -> g.setProperty(RectPackingOptions.SPACING_NODE_NODE, 0.0));
        // AreaApproximation.java:235 (checkSpecialCases falls through to drawing1): the ties LPR/WDB and LPB/WDR
        Consumer<ElkNode> negative5 = g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, OptimizationGoal.ASPECT_RATIO_DRIVEN);
            g.setProperty(RectPackingOptions.SPACING_NODE_NODE, -5.0);
        };
        arm(l, "tieLprWdb", new double[] {40, 10, 20}, new double[] {0, 0, 10}, negative5);
        arm(l, "tieLpbWdr", new double[] {0, 0, 10}, new double[] {20, 10, 10}, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, OptimizationGoal.ASPECT_RATIO_DRIVEN);
            g.setProperty(RectPackingOptions.SPACING_NODE_NODE, -2.0);
        });
        // Compaction.java:70: the block loop skips a fixed block
        arm(l, "fixedBlockSkip", new double[] {40, 20, 20, 10}, new double[] {20, 20, 10, 90},
                g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, true));
        arm(l, "fixedBlockSkipSpaced", new double[] {20, 10, 10, 5}, new double[] {60, 40, 10, 150}, g -> {
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, true);
            g.setProperty(RectPackingOptions.SPACING_NODE_NODE, 5.0);
        });
        // Until e7eaea57 a block that placeBeside moved kept its old parent row (Compaction.java:412), so a later placeBelow took the
        // wasFromNextRow arm while rows.size() <= nextRowIndex (:322-325). eclipse-elk/elk#1239 sets the parent row (:413): the two
        // inputs stay, their rows no longer hold a stale parent row (no detachedRows flag), and no row reaches that arm
        arm(l, "staleParentRow", new double[] {10, 10, 10, 20, 10}, new double[] {10, 10, 40, 10, 60}, g -> { });
        arm(l, "staleParentRowNoSpacing", new double[] {20, 20, 10, 10, 10}, new double[] {10, 10, 30, 10, 40},
                g -> g.setProperty(RectPackingOptions.SPACING_NODE_NODE, 0.0));
    }

    static void arm(List<Spec> l, String id, double[] ws, double[] hs, Consumer<ElkNode> apply) {
        l.add(new Spec("arm/" + id, () -> explicit(ws, hs), false, true, true, false, false, List.of(new Factor("default", apply, false, true))));
    }

    static void edgeSpecs(List<Spec> l) {
        Supplier<ElkNode> five = () -> flat(77L, 5, 0, false);
        edge(l, "zero2", () -> zeroSized(2), g -> { });
        edge(l, "zero4", () -> zeroSized(4), g -> { });
        edge(l, "zeroMixed", () -> {
            ElkNode r = zeroSized(2);
            node(r, "m0", 30, 30);
            node(r, "m1", 0, 20);
            return r;
        }, g -> { });
        edge(l, "negativeSpacing", five, g -> g.setProperty(RectPackingOptions.SPACING_NODE_NODE, -5.0));
        edge(l, "aspect0", five, g -> g.setProperty(RectPackingOptions.ASPECT_RATIO, 0.0));
        edge(l, "aspectNegative", five, g -> g.setProperty(RectPackingOptions.ASPECT_RATIO, -1.0));
        edge(l, "aspectHuge", five, g -> g.setProperty(RectPackingOptions.ASPECT_RATIO, 1e6));
        edge(l, "targetWidth0", five, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, 0.0);
        });
        edge(l, "targetWidthNegative", five, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, -1.0);
        });
        edge(l, "targetWidthHuge", five, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, 1e9);
        });
        edge(l, "iterationsNegative", five, g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, -2));
        edge(l, "iterations10", five, g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 10));
        edge(l, "sameSizes", () -> explicit(new double[] {40, 40, 40, 40, 40, 40}, new double[] {40, 40, 40, 40, 40, 40}), g -> { });
        edge(l, "onlyNewRow", () -> explicit(new double[] {40, 40, 40}, new double[] {40, 40, 40}),
                kids((c, i, n) -> c.setProperty(RectPackingOptions.IN_NEW_ROW, true)));
        edge(l, "minHeightHuge", five, g -> {
            g.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(SizeConstraint.MINIMUM_SIZE));
            g.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(1000, 1000));
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.EQUAL_BETWEEN_STRUCTURES);
        });
    }

    static void edge(List<Spec> l, String id, Supplier<ElkNode> make, Consumer<ElkNode> apply) {
        l.add(new Spec("edge/" + id, make, false, true, true, false, false, List.of(new Factor("default", apply, false, true))));
    }

    static List<Spec> throwsSpecs() {
        List<Spec> l = new ArrayList<>();
        Supplier<ElkNode> five = () -> flat(77L, 5, 0, false);
        Consumer<ElkNode> none = g -> g.setProperty(RectPackingOptions.PACKING_STRATEGY, PackingStrategy.NONE);
        throwsSpec(l, "targetWidthMissing", five, false,
                g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH));
        throwsSpec(l, "equalWithoutRows", five, false, g -> {
            none.accept(g);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.EQUAL_BETWEEN_STRUCTURES);
        });
        throwsSpec(l, "toAspectWithoutRows", five, false, g -> {
            none.accept(g);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.TO_ASPECT_RATIO);
        });
        throwsSpec(l, "emptyGreedy", RectPackingVectors::newRoot, true, g -> { });
        throwsSpec(l, "desiredMinus1", five, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            g.getChildren().get(2).setProperty(RectPackingOptions.DESIRED_POSITION, -1);
        });
        throwsSpec(l, "desiredMinus5", five, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            g.getChildren().get(1).setProperty(RectPackingOptions.DESIRED_POSITION, -5);
        });
        return l;
    }

    static void throwsSpec(List<Spec> l, String id, Supplier<ElkNode> make, boolean direct, Consumer<ElkNode> apply) {
        l.add(new Spec(id, make, direct, false, false, false, false, List.of(new Factor("default", apply, false, false))));
    }

    // ------------------------------------------------------------------------------------------------------------
    // The sort group (PK7)

    static List<Row> sortRows() {
        Random rnd = new Random(SEED ^ 0x5017L);
        List<Row> rows = new ArrayList<>();
        for (int len = 1; len <= 64; len++) {
            for (int v = 0; v < 10; v++) {
                int[] pos = positions(len, v, rnd);
                String a = sortOutcome(pos);
                if (!a.equals(sortOutcome(pos))) {
                    throw new RectPackingVectors.Bug("sort row L" + len + "/v" + v + " is not stable");
                }
                String id = SORT + "/L" + len + "/v" + v;
                StringBuilder sb = new StringBuilder("{\"id\": ");
                str(sb, id);
                sb.append(", \"group\": \"sort\", \"input\": {\"positions\": ").append(Arrays.toString(pos)).append("}, \"expected\": ")
                        .append(a).append('}');
                rows.add(new Row(id, SORT, sb.toString()));
            }
        }
        return rows;
    }

    static int[] positions(int len, int v, Random r) {
        int[] p = new int[len];
        for (int i = 0; i < len; i++) {
            p[i] = switch (v) {
                case 0 -> 3;
                case 1 -> r.nextInt(2) * 2;
                case 2 -> r.nextInt(3);
                case 3 -> r.nextInt(Math.max(1, len / 2));
                case 4 -> r.nextInt(len);
                case 5 -> i / 2;
                case 6 -> (len - i) / 3;
                case 7 -> i % 4;
                case 8 -> r.nextInt(4);
                default -> r.nextInt(2);
            };
        }
        return p;
    }

    static String sortOutcome(int[] pos) {
        List<ElkNode> fixedNodes = new ArrayList<>();
        // as InteractiveNodeReorderer.java:50-56: the model order of a node is its index among the nodes with a desired position
        Map<ElkNode, Integer> modelOrder = new HashMap<>();
        for (int i = 0; i < pos.length; i++) {
            ElkNode n = ElkGraphUtil.createNode(null);
            n.setIdentifier(String.valueOf(i));
            n.setProperty(RectPackingOptions.DESIRED_POSITION, pos[i]);
            modelOrder.put(n, fixedNodes.size());
            fixedNodes.add(n);
        }
        try {
            // verbatim from InteractiveNodeReorderer.java:63-71
            Collections.sort(fixedNodes, (a, b) -> {
                int positionA = a.getProperty(RectPackingOptions.DESIRED_POSITION);
                int positionB = b.getProperty(RectPackingOptions.DESIRED_POSITION);
                if (positionA == positionB) {
                    return Integer.compare(modelOrder.get(b), modelOrder.get(a));
                } else {
                    return Integer.compare(positionA, positionB);
                }
            });
        } catch (RuntimeException e) {
            StringBuilder sb = new StringBuilder("{\"throws\": {\"class\": ");
            str(sb, e.getClass().getName());
            sb.append(", \"message\": ");
            str(sb, e.getMessage());
            return sb.append("}}").toString();
        }
        List<String> order = new ArrayList<>();
        fixedNodes.forEach(n -> order.add(n.getIdentifier()));
        return "{\"order\": " + list(order) + "}";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Export, JSON helpers

    static String export(ElkNode root) {
        return strictNumbers(ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false)
                .omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false).toJson());
    }

    /** Gson's lenient writer emits non-finite doubles as bare tokens, which is not JSON: Infinity, -Infinity and NaN in
     * number-token positions become the strings "Infinity", "-Infinity" and "NaN". */
    static String strictNumbers(String json) {
        StringBuilder out = new StringBuilder(json.length() + 16);
        boolean inString = false;
        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                out.append(ch);
                if (ch == '\\') {
                    out.append(json.charAt(++i));
                } else if (ch == '"') {
                    inString = false;
                }
            } else if (ch == '"') {
                inString = true;
                out.append(ch);
            } else if (ch == ':' || ch == ',' || ch == '[') {
                out.append(ch);
                int j = i + 1;
                while (j < json.length() && Character.isWhitespace(json.charAt(j))) {
                    out.append(json.charAt(j++));
                }
                i = j - 1;
                for (String t : NON_FINITE) {
                    if (json.startsWith(t, j) && !Character.isLetterOrDigit(json.charAt(j + t.length()))) {
                        out.append('"').append(t).append('"');
                        i = j + t.length() - 1;
                        break;
                    }
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    /** Strict parse: bare NaN/Infinity, trailing garbage and malformed tokens fail. */
    static void strictParse(String json) throws IOException {
        JsonReader r = new JsonReader(new StringReader(json));
        r.skipValue();
        if (r.peek() != JsonToken.END_DOCUMENT) {
            throw new RectPackingVectors.Bug("trailing content after the JSON document");
        }
    }

    static String sha256(Path p) throws Exception {
        byte[] d = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p));
        StringBuilder sb = new StringBuilder();
        for (byte b : d) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /** 16 hex digits of Double.doubleToLongBits (raw bits; a NaN would be the canonical 7ff8000000000000, #72); the guard rejects a NaN. */
    static String hex(double d) {
        if (Double.isNaN(d)) {
            throw new IllegalStateException("NaN in a recorded value");
        }
        return "\"" + String.format("%016x", Double.doubleToLongBits(d)) + "\"";
    }

    static String q(String s) {
        StringBuilder sb = new StringBuilder();
        str(sb, s);
        return sb.toString();
    }

    static void str(StringBuilder sb, String s) {
        if (s == null) {
            sb.append("null");
            return;
        }
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        sb.append('"');
    }

    /** {@link Integer#parseInt}, with a malformed value reported by name (GitHub Code Quality; f0481475 pattern). */
    static int parseIntArg(String what, String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
        }
    }
}
