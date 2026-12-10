// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 3 of the recorder tools/vectors/RectPackingVectors.java (issue #143):
// the RectRow object graph, option coverage and the factors.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.eclipse.elk.alg.rectpacking.options.OptimizationGoal;
import org.eclipse.elk.alg.rectpacking.options.RectPackingOptions;
import org.eclipse.elk.alg.rectpacking.p1widthapproximation.WidthApproximationStrategy;
import org.eclipse.elk.alg.rectpacking.p2packing.PackingStrategy;
import org.eclipse.elk.alg.rectpacking.p3whitespaceelimination.WhiteSpaceEliminationStrategy;
import org.eclipse.elk.alg.rectpacking.util.Block;
import org.eclipse.elk.alg.rectpacking.util.BlockRow;
import org.eclipse.elk.alg.rectpacking.util.BlockStack;
import org.eclipse.elk.alg.rectpacking.util.RectRow;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.ContentAlignment;
import org.eclipse.elk.core.options.NodeLabelPlacement;
import org.eclipse.elk.core.options.PortLabelPlacement;
import org.eclipse.elk.core.options.SizeConstraint;
import org.eclipse.elk.core.options.SizeOptions;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.IProperty;

abstract class RectPackingVectorsOptions extends RectPackingVectorsRows {

    // ---- the RectRow object graph

    @SuppressWarnings("unchecked")
    static <T> T field(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (ReflectiveOperationException e) {
            throw new RectPackingVectors.Bug("reflection " + target.getClass().getSimpleName() + "." + name + ": " + e);
        }
    }

    static <T> int register(T o, IdentityHashMap<T, Integer> idx, List<T> list) {
        Integer i = idx.get(o);
        if (i == null) {
            i = list.size();
            idx.put(o, i);
            list.add(o);
        }
        return i;
    }

    static String rowsJson(List<RectRow> rows, Map<String, Integer> flags) {
        List<RectRow> allRows = new ArrayList<>();
        IdentityHashMap<RectRow, Integer> ri = new IdentityHashMap<>();
        List<Block> blocks = new ArrayList<>();
        IdentityHashMap<Block, Integer> bi = new IdentityHashMap<>();
        List<BlockStack> stacks = new ArrayList<>();
        IdentityHashMap<BlockStack, Integer> si = new IdentityHashMap<>();
        for (RectRow r : rows) {
            register(r, ri, allRows);
        }
        int rp = 0, bp = 0, sp = 0;
        while (rp < allRows.size() || bp < blocks.size() || sp < stacks.size()) {
            while (rp < allRows.size()) {
                RectRow r = allRows.get(rp++);
                r.getChildren().forEach(b -> register(b, bi, blocks));
                r.getStacks().forEach(s -> register(s, si, stacks));
            }
            while (bp < blocks.size()) {
                Block b = blocks.get(bp++);
                register(b.getParentRow(), ri, allRows);
                if (b.getStack() != null) {
                    register(b.getStack(), si, stacks);
                }
            }
            while (sp < stacks.size()) {
                BlockStack s = stacks.get(sp++);
                s.getBlocks().forEach(b -> register(b, bi, blocks));
            }
        }
        List<String> rj = new ArrayList<>(), sj = new ArrayList<>(), bj = new ArrayList<>();
        for (RectRow r : allRows) {
            List<String> bl = new ArrayList<>(), st = new ArrayList<>();
            r.getChildren().forEach(b -> bl.add(String.valueOf(bi.get(b))));
            r.getStacks().forEach(s -> st.add(String.valueOf(si.get(s))));
            rj.add("{\"y\": " + RectPackingVectorsScenarios.hex(r.getY()) + ", \"width\": " + RectPackingVectorsScenarios.hex(r.getWidth()) + ", \"height\": " + RectPackingVectorsScenarios.hex(r.getHeight())
                    + ", \"spacing\": " + RectPackingVectorsScenarios.hex(field(r, "nodeNodeSpacing")) + ", \"potentialAdditionalWidth\": "
                    + RectPackingVectorsScenarios.hex(r.getPotentialAdditionalWidthToGetLastBlock()) + ", \"blocks\": " + list(bl) + ", \"stacks\": " + list(st)
                    + "}");
        }
        for (BlockStack s : stacks) {
            List<String> bl = new ArrayList<>();
            s.getBlocks().forEach(b -> bl.add(String.valueOf(bi.get(b))));
            if (s.getBlocks().size() > 1) {
                flags.merge("blocksInStack>1", 1, Integer::sum);
            }
            sj.add("{\"x\": " + RectPackingVectorsScenarios.hex(s.getX()) + ", \"y\": " + RectPackingVectorsScenarios.hex(s.getY()) + ", \"width\": " + RectPackingVectorsScenarios.hex(s.getWidth()) + ", \"height\": "
                    + RectPackingVectorsScenarios.hex(s.getHeight()) + ", \"spacing\": " + RectPackingVectorsScenarios.hex(field(s, "nodeNodeSpacing")) + ", \"blocks\": " + list(bl) + "}");
        }
        for (Block b : blocks) {
            bj.add(blockJson(b, ri, si));
            if (b.getRows().size() > 1) {
                flags.merge("blockRows>1", 1, Integer::sum);
            }
        }
        if (rows.size() > 1) {
            flags.merge("rows>1", 1, Integer::sum);
        }
        if (stacks.size() > 1) {
            flags.merge("stacks>1", 1, Integer::sum);
        }
        if (allRows.size() > rows.size()) {
            flags.merge("detachedRows", 1, Integer::sum);
        }
        return "{\"listSize\": " + rows.size() + ", \"rows\": " + list(rj) + ", \"blocks\": " + list(bj) + ", \"stacks\": " + list(sj)
                + "}";
    }

    static String blockJson(Block b, IdentityHashMap<RectRow, Integer> ri, IdentityHashMap<BlockStack, Integer> si) {
        List<String> ch = new ArrayList<>(), brs = new ArrayList<>();
        b.getChildren().forEach(n -> ch.add(RectPackingVectorsScenarios.q(id(n))));
        for (BlockRow r : b.getRows()) {
            List<String> rects = new ArrayList<>();
            r.getNodes().forEach(n -> rects.add(RectPackingVectorsScenarios.q(id(n))));
            brs.add("{\"x\": " + RectPackingVectorsScenarios.hex(r.getX()) + ", \"y\": " + RectPackingVectorsScenarios.hex(r.getY()) + ", \"width\": " + RectPackingVectorsScenarios.hex(r.getWidth()) + ", \"height\": "
                    + RectPackingVectorsScenarios.hex(r.getHeight()) + ", \"spacing\": " + RectPackingVectorsScenarios.hex(field(r, "nodeNodeSpacing")) + ", \"rects\": " + list(rects) + "}");
        }
        return "{\"x\": " + RectPackingVectorsScenarios.hex(b.getX()) + ", \"y\": " + RectPackingVectorsScenarios.hex(b.getY()) + ", \"width\": " + RectPackingVectorsScenarios.hex(b.getWidth()) + ", \"height\": "
                + RectPackingVectorsScenarios.hex(b.getHeight()) + ", \"minWidth\": " + RectPackingVectorsScenarios.hex(b.getMinWidth()) + ", \"minHeight\": " + RectPackingVectorsScenarios.hex(b.getMinHeight())
                + ", \"smallestRectWidth\": " + RectPackingVectorsScenarios.hex(b.getSmallestRectWidth()) + ", \"smallestRectHeight\": "
                + RectPackingVectorsScenarios.hex(b.getSmallestRectHeight()) + ", \"averageHeight\": " + RectPackingVectorsScenarios.hex(b.getAverageHeight()) + ", \"maxHeight\": "
                + RectPackingVectorsScenarios.hex(b.getMaxHeight()) + ", \"spacing\": " + RectPackingVectorsScenarios.hex(field(b, "nodeNodeSpacing")) + ", \"fixed\": " + b.isFixed()
                + ", \"positionFixed\": " + b.isPositionFixed() + ", \"parentRow\": " + ri.get(b.getParentRow()) + ", \"stack\": "
                + (b.getStack() == null ? "null" : String.valueOf(si.get(b.getStack()))) + ", \"children\": " + list(ch)
                + ", \"rows\": " + list(brs) + "}";
    }

    static String id(ElkGraphElement e) {
        String id = e.getIdentifier();
        if (id == null || id.isEmpty()) {
            throw new RectPackingVectors.Bug("element without identifier: " + e);
        }
        return id;
    }

    static String box(String id, double x, double y, double w, double h) {
        return "{\"id\": " + RectPackingVectorsScenarios.q(id) + ", \"x\": " + RectPackingVectorsScenarios.hex(x) + ", \"y\": " + RectPackingVectorsScenarios.hex(y) + ", \"w\": " + RectPackingVectorsScenarios.hex(w) + ", \"h\": " + RectPackingVectorsScenarios.hex(h) + "}";
    }

    static String padding(ElkPadding p) {
        return "[" + RectPackingVectorsScenarios.hex(p.top) + ", " + RectPackingVectorsScenarios.hex(p.right) + ", " + RectPackingVectorsScenarios.hex(p.bottom) + ", " + RectPackingVectorsScenarios.hex(p.left) + "]";
    }

    static String list(Collection<String> items) {
        return "[" + String.join(", ", items) + "]";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Coverage

    static final Map<String, Map<String, int[]>> COVERAGE = new TreeMap<>();

    record Opt(String name, IProperty<?> p) { }

    static final List<Opt> GRAPH_OPTS = List.of(new Opt("aspectRatio", RectPackingOptions.ASPECT_RATIO),
            new Opt("padding", RectPackingOptions.PADDING), new Opt("spacing.nodeNode", RectPackingOptions.SPACING_NODE_NODE),
            new Opt("nodeSize.fixedGraphSize", RectPackingOptions.NODE_SIZE_FIXED_GRAPH_SIZE),
            new Opt("contentAlignment", RectPackingOptions.CONTENT_ALIGNMENT),
            new Opt("nodeSize.constraints", RectPackingOptions.NODE_SIZE_CONSTRAINTS),
            new Opt("nodeSize.minimum", RectPackingOptions.NODE_SIZE_MINIMUM),
            new Opt("nodeSize.options", RectPackingOptions.NODE_SIZE_OPTIONS),
            new Opt("nodeLabels.placement", RectPackingOptions.NODE_LABELS_PLACEMENT),
            new Opt("omitNodeMicroLayout", RectPackingOptions.OMIT_NODE_MICRO_LAYOUT),
            new Opt("portLabels.placement", RectPackingOptions.PORT_LABELS_PLACEMENT),
            new Opt("widthApproximation.optimizationGoal", RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL),
            new Opt("widthApproximation.lastPlaceShift", RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT),
            new Opt("widthApproximation.targetWidth", RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH),
            new Opt("widthApproximation.strategy", RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY),
            new Opt("packing.strategy", RectPackingOptions.PACKING_STRATEGY),
            new Opt("packing.compaction.rowHeightReevaluation", RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION),
            new Opt("packing.compaction.iterations", RectPackingOptions.PACKING_COMPACTION_ITERATIONS),
            new Opt("whiteSpaceElimination.strategy", RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY),
            new Opt("interactive", RectPackingOptions.INTERACTIVE), new Opt("interactiveLayout", RectPackingOptions.INTERACTIVE_LAYOUT),
            new Opt("trybox", RectPackingOptions.TRYBOX), new Opt("orderBySize", RectPackingOptions.ORDER_BY_SIZE));

    static final List<Opt> NODE_OPTS = List.of(new Opt("desiredPosition", RectPackingOptions.DESIRED_POSITION),
            new Opt("currentPosition", RectPackingOptions.CURRENT_POSITION), new Opt("inNewRow", RectPackingOptions.IN_NEW_ROW),
            new Opt("nodeSize.constraints", RectPackingOptions.NODE_SIZE_CONSTRAINTS),
            new Opt("nodeSize.minimum", RectPackingOptions.NODE_SIZE_MINIMUM),
            new Opt("nodeSize.options", RectPackingOptions.NODE_SIZE_OPTIONS),
            new Opt("nodeLabels.placement", RectPackingOptions.NODE_LABELS_PLACEMENT),
            new Opt("portLabels.placement", RectPackingOptions.PORT_LABELS_PLACEMENT));

    static void countCoverage(String group, ElkNode root) {
        for (ElkNode l : layouts(root)) {
            for (Opt o : GRAPH_OPTS) {
                cover(o.name, valueStr(l, o.p), group);
            }
            for (ElkNode c : l.getChildren()) {
                for (Opt o : NODE_OPTS) {
                    if (c.hasProperty(o.p)) {
                        cover(o.name + "@nodes", valueStr(c, o.p), group);
                    }
                }
            }
        }
    }

    static String valueStr(ElkNode n, IProperty<?> p) {
        return n.hasProperty(p) ? String.valueOf(n.getProperty(p)) : "unset";
    }

    static void cover(String option, String value, String group) {
        int[] c = COVERAGE.computeIfAbsent(option, k -> new TreeMap<>()).computeIfAbsent(value, k -> new int[GROUPS.size()]);
        c[GROUPS.indexOf(group)]++;
    }

    static int fullCount(String option, String value) {
        Map<String, int[]> m = COVERAGE.get(option);
        return m == null || m.get(value) == null ? 0 : m.get(value)[0];
    }

    /** Every enum or boolean value of RectPacking.melk (and every constant of the common enums) must be exercised by a full row. */
    static void requireCoverage() {
        List<String> missing = new ArrayList<>();
        Map<String, List<String>> need = new LinkedHashMap<>();
        need.put("widthApproximation.strategy", names(WidthApproximationStrategy.values()));
        need.put("widthApproximation.optimizationGoal", names(OptimizationGoal.values()));
        need.put("widthApproximation.lastPlaceShift", List.of("true", "false"));
        need.put("packing.strategy", names(PackingStrategy.values()));
        need.put("packing.compaction.rowHeightReevaluation", List.of("true", "false"));
        need.put("packing.compaction.iterations", List.of("1", "2", "3"));
        need.put("whiteSpaceElimination.strategy", names(WhiteSpaceEliminationStrategy.values()));
        need.put("trybox", List.of("true", "false"));
        need.put("orderBySize", List.of("true", "false"));
        need.put("interactive", List.of("true", "false"));
        need.put("interactiveLayout", List.of("true", "false"));
        need.put("nodeSize.fixedGraphSize", List.of("true", "false"));
        need.put("omitNodeMicroLayout", List.of("true", "false"));
        need.put("inNewRow@nodes", List.of("true", "false"));
        for (String suffix : List.of("", "@nodes")) {
            need.put("nodeSize.constraints" + suffix, singles(SizeConstraint.values()));
            need.put("nodeSize.options" + suffix, singles(SizeOptions.values()));
            need.put("nodeLabels.placement" + suffix, singles(NodeLabelPlacement.values()));
            need.put("portLabels.placement" + suffix, singles(PortLabelPlacement.values()));
        }
        need.put("contentAlignment", singles(ContentAlignment.values()));
        for (Map.Entry<String, List<String>> e : need.entrySet()) {
            for (String v : e.getValue()) {
                if (fullCount(e.getKey(), v) == 0) {
                    missing.add(e.getKey() + "=" + v);
                }
            }
        }
        for (String o : List.of("aspectRatio", "padding", "spacing.nodeNode", "widthApproximation.targetWidth", "nodeSize.minimum",
                "desiredPosition@nodes", "currentPosition@nodes", "nodeSize.minimum@nodes")) {
            Map<String, int[]> m = COVERAGE.get(o);
            long n = m == null ? 0 : m.entrySet().stream().filter(x -> !x.getKey().equals("unset") && x.getValue()[0] > 0).count();
            if (n == 0) {
                missing.add(o + " (a set value)");
            }
        }
        if (!missing.isEmpty()) {
            throw new RectPackingVectors.Bug("option values without a full row: " + missing);
        }
    }

    static List<String> names(Enum<?>[] values) {
        List<String> r = new ArrayList<>();
        for (Enum<?> e : values) {
            r.add(e.name());
        }
        return r;
    }

    static List<String> singles(Enum<?>[] values) {
        List<String> r = new ArrayList<>();
        for (Enum<?> e : values) {
            r.add("[" + e.name() + "]");
        }
        return r;
    }

    static String coverageJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Map<String, int[]>> e : COVERAGE.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append(RectPackingVectorsScenarios.q(e.getKey())).append(": {");
            int j = 0;
            for (Map.Entry<String, int[]> v : e.getValue().entrySet()) {
                int[] c = v.getValue();
                sb.append(j++ == 0 ? "" : ", ").append(RectPackingVectorsScenarios.q(v.getKey())).append(": {\"full\": ").append(c[0]).append(", \"stops\": ")
                        .append(c[1]).append(", \"throws\": ").append(c[2]).append('}');
            }
            sb.append('}');
        }
        return sb.append('}').toString();
    }

    static String flagsJson(Map<String, Integer> flags) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Integer> e : flags.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append(RectPackingVectorsScenarios.q(e.getKey())).append(": ").append(e.getValue());
        }
        return sb.append('}').toString();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Factors (one at a time) applied to every layout node

    interface Kid {
        void on(ElkNode child, int index, int count);
    }

    static Consumer<ElkNode> kids(Kid k) {
        return g -> {
            int i = 0;
            int n = g.getChildren().size();
            for (ElkNode c : g.getChildren()) {
                k.on(c, i++, n);
            }
        };
    }

    static String tag(double d) {
        return String.valueOf(d).replace('.', '_').replace('-', 'm');
    }

    static void add(List<Factor> l, String id, boolean stops, boolean micro, Consumer<ElkNode> a) {
        l.add(new Factor(id, a, micro, stops));
    }

    static List<Factor> factors() {
        List<Factor> f = new ArrayList<>();
        add(f, "default", true, false, g -> { });
        // aspect ratio, padding, spacing, graph size
        for (double a : new double[] {0.5, 1.0, 1.3, 2.0, 3.7}) {
            add(f, "aspect" + tag(a), a == 0.5 || a == 2.0, false, g -> g.setProperty(RectPackingOptions.ASPECT_RATIO, a));
        }
        add(f, "padding0", false, false, g -> g.setProperty(RectPackingOptions.PADDING, new ElkPadding(0)));
        add(f, "padding2_7_11_13", true, false, g -> g.setProperty(RectPackingOptions.PADDING, new ElkPadding(2, 7, 11, 13)));
        for (double s : new double[] {0, 5, 30}) {
            add(f, "spacing" + tag(s), s == 0 || s == 30, false, g -> g.setProperty(RectPackingOptions.SPACING_NODE_NODE, s));
        }
        add(f, "fixedGraphSizeTrue", true, false, g -> g.setProperty(RectPackingOptions.NODE_SIZE_FIXED_GRAPH_SIZE, true));
        add(f, "fixedGraphSizeFalse", false, false, g -> g.setProperty(RectPackingOptions.NODE_SIZE_FIXED_GRAPH_SIZE, false));
        // width approximation
        for (OptimizationGoal v : OptimizationGoal.values()) {
            add(f, "goal" + v.name(), true, false,
                    g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, v));
        }
        add(f, "lastPlaceShiftFalse", true, false,
                g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT, false));
        add(f, "lastPlaceShiftTrue", false, false,
                g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT, true));
        add(f, "strategyGreedy", false, false,
                g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.GREEDY));
        for (double w : new double[] {5, 60, 150, 400}) {
            add(f, "targetWidth" + tag(w), w == 150, false, g -> {
                g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
                g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, w);
            });
        }
        add(f, "targetWidthIgnored150", false, false, g -> g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, 150.0));
        // packing
        for (PackingStrategy v : PackingStrategy.values()) {
            add(f, "packing" + v.name(), true, false, g -> g.setProperty(RectPackingOptions.PACKING_STRATEGY, v));
        }
        add(f, "rowHeightReevaluationTrue", true, false,
                g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, true));
        add(f, "rowHeightReevaluationFalse", false, false,
                g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, false));
        for (int n : new int[] {0, 1, 2, 3, 6}) {
            add(f, "iterations" + n, n == 2 || n == 3, false, g -> g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, n));
        }
        // whitespace elimination
        for (WhiteSpaceEliminationStrategy v : WhiteSpaceEliminationStrategy.values()) {
            add(f, "whitespace" + v.name(), true, false, g -> g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, v));
        }
        // flags on the graph
        add(f, "trybox", true, false, g -> g.setProperty(RectPackingOptions.TRYBOX, true));
        add(f, "tryboxFalse", false, false, g -> g.setProperty(RectPackingOptions.TRYBOX, false));
        add(f, "orderBySize", true, false, g -> g.setProperty(RectPackingOptions.ORDER_BY_SIZE, true));
        add(f, "orderBySizeFalse", false, false, g -> g.setProperty(RectPackingOptions.ORDER_BY_SIZE, false));
        add(f, "interactive", true, false, g -> g.setProperty(RectPackingOptions.INTERACTIVE, true));
        add(f, "interactiveFalse", false, false, g -> g.setProperty(RectPackingOptions.INTERACTIVE, false));
        add(f, "interactiveLayout", true, false, g -> g.setProperty(RectPackingOptions.INTERACTIVE_LAYOUT, true));
        add(f, "interactiveLayoutFalse", false, false, g -> g.setProperty(RectPackingOptions.INTERACTIVE_LAYOUT, false));
        // node options
        add(f, "desiredTies", true, false, kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, i % 3)));
        add(f, "interactiveDesiredTies", true, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, i % 3)).accept(g);
        });
        add(f, "interactiveDesiredReverse", true, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, n - 1 - i)).accept(g);
        });
        add(f, "interactiveDesiredBeyond", true, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, 100 + i)).accept(g);
        });
        add(f, "interactiveDesiredSome", true, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> {
                if (i % 3 == 0) {
                    c.setProperty(RectPackingOptions.DESIRED_POSITION, (i / 3) % 2);
                }
            }).accept(g);
        });
        add(f, "interactiveDesiredZero", false, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, 0)).accept(g);
        });
        add(f, "interactiveNoDesired", false, false, g -> g.setProperty(RectPackingOptions.INTERACTIVE, true));
        add(f, "desiredReverseNoInteractive", false, false,
                kids((c, i, n) -> c.setProperty(RectPackingOptions.DESIRED_POSITION, n - 1 - i)));
        add(f, "inNewRowThird", true, false, kids((c, i, n) -> c.setProperty(RectPackingOptions.IN_NEW_ROW, i % 3 == 2)));
        add(f, "inNewRowAll", false, false, kids((c, i, n) -> c.setProperty(RectPackingOptions.IN_NEW_ROW, true)));
        add(f, "inNewRowNone", false, false, kids((c, i, n) -> c.setProperty(RectPackingOptions.IN_NEW_ROW, false)));
        add(f, "currentPosition99", false, false, kids((c, i, n) -> c.setProperty(RectPackingOptions.CURRENT_POSITION, 99)));
        add(f, "interactiveCurrentPosition99", false, false, g -> {
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.CURRENT_POSITION, 99)).accept(g);
        });
        // common options read by the micro layout and the size computation: at the graph and at the nodes
        add(f, "omitNodeMicroLayoutTrue", false, true, g -> g.setProperty(RectPackingOptions.OMIT_NODE_MICRO_LAYOUT, true));
        add(f, "omitNodeMicroLayoutFalse", false, true, g -> g.setProperty(RectPackingOptions.OMIT_NODE_MICRO_LAYOUT, false));
        micro(f);
        combined(f);
        return f;
    }

    static void micro(List<Factor> f) {
        for (ContentAlignment v : ContentAlignment.values()) {
            add(f, "contentAlignment" + v.name(), false, false, g -> g.setProperty(RectPackingOptions.CONTENT_ALIGNMENT, EnumSet.of(v)));
        }
        add(f, "contentAlignmentCenter", false, false, g -> g.setProperty(RectPackingOptions.CONTENT_ALIGNMENT,
                EnumSet.of(ContentAlignment.H_CENTER, ContentAlignment.V_CENTER)));
        add(f, "contentAlignmentRightBottom", false, false, g -> g.setProperty(RectPackingOptions.CONTENT_ALIGNMENT,
                EnumSet.of(ContentAlignment.H_RIGHT, ContentAlignment.V_BOTTOM)));
        for (SizeConstraint v : SizeConstraint.values()) {
            add(f, "constraints" + v.name() + "@graph", false, true,
                    g -> g.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(v)));
            add(f, "constraints" + v.name() + "@nodes", false, true,
                    kids((c, i, n) -> c.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(v))));
        }
        add(f, "constraintsAll@nodes", false, true,
                kids((c, i, n) -> c.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.allOf(SizeConstraint.class))));
        add(f, "minimum@graph", false, true, g -> g.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(400, 300)));
        add(f, "minimum@nodes", false, true,
                kids((c, i, n) -> c.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(80, 60))));
        add(f, "minimumWithConstraint@graph", false, true, g -> {
            g.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(SizeConstraint.MINIMUM_SIZE));
            g.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(400, 300));
        });
        add(f, "minimumWithConstraintSmall@graph", false, true, g -> {
            g.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(SizeConstraint.MINIMUM_SIZE));
            g.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(10, 10));
        });
        add(f, "minimumWithConstraint@nodes", false, true, kids((c, i, n) -> {
            c.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(SizeConstraint.MINIMUM_SIZE));
            c.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(80, 60));
        }));
        for (SizeOptions v : SizeOptions.values()) {
            add(f, "sizeOptions" + v.name() + "@graph", false, true,
                    g -> g.setProperty(RectPackingOptions.NODE_SIZE_OPTIONS, EnumSet.of(v)));
            add(f, "sizeOptions" + v.name() + "@nodes", false, true,
                    kids((c, i, n) -> c.setProperty(RectPackingOptions.NODE_SIZE_OPTIONS, EnumSet.of(v))));
        }
        for (NodeLabelPlacement v : NodeLabelPlacement.values()) {
            add(f, "nodeLabels" + v.name() + "@graph", false, true,
                    g -> g.setProperty(RectPackingOptions.NODE_LABELS_PLACEMENT, EnumSet.of(v)));
            add(f, "nodeLabels" + v.name() + "@nodes", false, true,
                    kids((c, i, n) -> c.setProperty(RectPackingOptions.NODE_LABELS_PLACEMENT, EnumSet.of(v))));
        }
        for (PortLabelPlacement v : PortLabelPlacement.values()) {
            add(f, "portLabels" + v.name() + "@graph", false, true,
                    g -> g.setProperty(RectPackingOptions.PORT_LABELS_PLACEMENT, EnumSet.of(v)));
            add(f, "portLabels" + v.name() + "@nodes", false, true,
                    kids((c, i, n) -> c.setProperty(RectPackingOptions.PORT_LABELS_PLACEMENT, EnumSet.of(v))));
        }
        add(f, "microAll@nodes", false, true, kids((c, i, n) -> {
            c.setProperty(RectPackingOptions.NODE_SIZE_CONSTRAINTS, EnumSet.of(SizeConstraint.PORTS, SizeConstraint.PORT_LABELS,
                    SizeConstraint.NODE_LABELS, SizeConstraint.MINIMUM_SIZE));
            c.setProperty(RectPackingOptions.NODE_LABELS_PLACEMENT,
                    EnumSet.of(NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP));
            c.setProperty(RectPackingOptions.PORT_LABELS_PLACEMENT, EnumSet.of(PortLabelPlacement.OUTSIDE));
            c.setProperty(RectPackingOptions.NODE_SIZE_MINIMUM, new KVector(50, 40));
        }));
    }

    static void combined(List<Factor> f) {
        add(f, "comboSimpleEqual", true, false, g -> {
            g.setProperty(RectPackingOptions.PACKING_STRATEGY, PackingStrategy.SIMPLE);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.EQUAL_BETWEEN_STRUCTURES);
        });
        add(f, "comboSimpleToAspect", false, false, g -> {
            g.setProperty(RectPackingOptions.PACKING_STRATEGY, PackingStrategy.SIMPLE);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.TO_ASPECT_RATIO);
            g.setProperty(RectPackingOptions.ASPECT_RATIO, 2.5);
        });
        add(f, "comboTargetIterationsToAspect", true, false, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_STRATEGY, WidthApproximationStrategy.TARGET_WIDTH);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_TARGET_WIDTH, 120.0);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 3);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.TO_ASPECT_RATIO);
        });
        add(f, "comboOrderInteractive", true, false, g -> {
            g.setProperty(RectPackingOptions.ORDER_BY_SIZE, true);
            g.setProperty(RectPackingOptions.INTERACTIVE, true);
            kids((c, i, n) -> {
                if (i % 2 == 0) {
                    c.setProperty(RectPackingOptions.DESIRED_POSITION, i % 4);
                }
            }).accept(g);
        });
        add(f, "comboAreaNoShiftEqual", true, false, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, OptimizationGoal.AREA_DRIVEN);
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT, false);
            g.setProperty(RectPackingOptions.ASPECT_RATIO, 2.0);
            g.setProperty(RectPackingOptions.WHITE_SPACE_ELIMINATION_STRATEGY, WhiteSpaceEliminationStrategy.EQUAL_BETWEEN_STRUCTURES);
        });
        add(f, "comboAspectDrivenReeval", true, false, g -> {
            g.setProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL, OptimizationGoal.ASPECT_RATIO_DRIVEN);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, true);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 2);
        });
        add(f, "comboNewRowReevalIterations", false, false, g -> {
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ROW_HEIGHT_REEVALUATION, true);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 3);
            kids((c, i, n) -> c.setProperty(RectPackingOptions.IN_NEW_ROW, i % 4 == 3)).accept(g);
        });
        add(f, "comboTryboxOrder", false, false, g -> {
            g.setProperty(RectPackingOptions.TRYBOX, true);
            g.setProperty(RectPackingOptions.ORDER_BY_SIZE, true);
        });
        add(f, "comboWideSpacingPadding", false, false, g -> {
            g.setProperty(RectPackingOptions.SPACING_NODE_NODE, 30.0);
            g.setProperty(RectPackingOptions.PADDING, new ElkPadding(2, 7, 11, 13));
            g.setProperty(RectPackingOptions.ASPECT_RATIO, 0.5);
            g.setProperty(RectPackingOptions.PACKING_COMPACTION_ITERATIONS, 2);
        });
    }

    static List<Factor> pick(String... ids) {
        List<String> want = List.of(ids);
        List<Factor> r = new ArrayList<>();
        for (Factor x : factors()) {
            if (want.contains(x.id())) {
                r.add(x);
            }
        }
        if (r.size() != ids.length) {
            throw new RectPackingVectors.Bug("pick: unknown factor in " + want);
        }
        return r;
    }
}
