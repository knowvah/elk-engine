// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 4 of the recorder tools/vectors/SporeLayoutVectors.java (issue #143):
// the factors, the scenarios, the graph builders and the export helpers.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.spore.options.CompactionStrategy;
import org.eclipse.elk.alg.spore.options.RootSelection;
import org.eclipse.elk.alg.spore.options.SpanningTreeCostFunction;
import org.eclipse.elk.alg.spore.options.SporeCompactionOptions;
import org.eclipse.elk.alg.spore.options.SporeOverlapRemovalOptions;
import org.eclipse.elk.alg.spore.options.StructureExtractionStrategy;
import org.eclipse.elk.alg.spore.options.TreeConstructionStrategy;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeLabelPlacement;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.graph.ElkConnectableShape;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class SporeLayoutVectorsScenarios extends SporeLayoutVectorsHash {

    // ------------------------------------------------------------------------------------------------------------
    // Factors (one at a time, PK2) applied to the root

    static Factor set(String id, IProperty<?> p, Object v) {
        @SuppressWarnings("unchecked")
        IProperty<Object> po = (IProperty<Object>) p;
        return new Factor(id, g -> g.setProperty(po, v));
    }

    static Factor both(String id, Factor a, Factor b) {
        return new Factor(id, g -> {
            a.apply().accept(g);
            b.apply().accept(g);
        });
    }

    static final Factor DEFAULT = new Factor("default", g -> { });
    static final List<Factor> DEFAULT_ONLY = List.of(DEFAULT);

    static List<Factor> sharedFactors(IProperty<String> underlying, IProperty<ElkPadding> padding, IProperty<Double> spacing,
            IProperty<StructureExtractionStrategy> structure, IProperty<Boolean> debug) {
        List<Factor> f = new ArrayList<>();
        f.add(DEFAULT);
        f.add(set("underlyingForce", underlying, "force"));
        f.add(set("underlyingLayered", underlying, "layered"));
        f.add(set("underlyingFullId", underlying, LayeredOptions.ALGORITHM_ID));
        f.add(set("underlyingUnknown", underlying, "org.example.none"));
        f.add(new Factor("padding", g -> g.setProperty(padding, new ElkPadding(3, 7, 11, 19))));
        f.add(set("spacing0", spacing, 0.0));
        f.add(set("spacing20", spacing, 20.0));
        f.add(set("structureDelaunay", structure, StructureExtractionStrategy.DELAUNAY_TRIANGULATION));
        f.add(set("debug", debug, true));
        f.add(new Factor("margins", g -> g.getChildren().forEach(c -> c.setProperty(CoreOptions.MARGINS, new ElkMargin(5, 6, 7, 8)))));
        return f;
    }

    static List<Factor> overlapFactors() {
        List<Factor> f = sharedFactors(SporeOverlapRemovalOptions.UNDERLYING_LAYOUT_ALGORITHM, SporeOverlapRemovalOptions.PADDING,
                SporeOverlapRemovalOptions.SPACING_NODE_NODE, SporeOverlapRemovalOptions.STRUCTURE_STRUCTURE_EXTRACTION_STRATEGY,
                SporeOverlapRemovalOptions.DEBUG_MODE);
        f.add(set("maxIter0", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS, 0));
        f.add(set("maxIter1", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS, 1));
        f.add(set("maxIter3", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS, 3));
        f.add(set("scanlineOff", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, false));
        f.add(set("scanlineOn", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, true));
        // options sporeOverlap does not support: the provider overwrites three of them, the importer reads the other two
        f.add(new Factor("compactionOptionsIgnored", g -> {
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION, SpanningTreeCostFunction.CENTER_DISTANCE);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION, RootSelection.FIXED);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT, "n1");
            g.setProperty(SporeCompactionOptions.COMPACTION_ORTHOGONAL, true);
        }));
        f.add(both("scanlineOffMaxIter3", set("", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, false),
                set("", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS, 3)));
        return f;
    }

    static List<Factor> compactionFactors() {
        List<Factor> f = sharedFactors(SporeCompactionOptions.UNDERLYING_LAYOUT_ALGORITHM, SporeCompactionOptions.PADDING,
                SporeCompactionOptions.SPACING_NODE_NODE, SporeCompactionOptions.STRUCTURE_STRUCTURE_EXTRACTION_STRATEGY,
                SporeCompactionOptions.DEBUG_MODE);
        IProperty<TreeConstructionStrategy> tree = SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION;
        IProperty<SpanningTreeCostFunction> cost = SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION;
        IProperty<RootSelection> rootSel = SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION;
        IProperty<String> preferred = SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT;
        f.add(set("treeMin", tree, TreeConstructionStrategy.MINIMUM_SPANNING_TREE));
        f.add(set("treeMax", tree, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE));
        for (SpanningTreeCostFunction c : SpanningTreeCostFunction.values()) {
            f.add(set("cost" + c.name(), cost, c));
        }
        f.add(set("rootFixed", rootSel, RootSelection.FIXED));
        f.add(both("rootFixedPreferred", set("", rootSel, RootSelection.FIXED), set("", preferred, "n3")));
        f.add(both("rootFixedUnknown", set("", rootSel, RootSelection.FIXED), set("", preferred, "nope")));
        f.add(set("rootCenter", rootSel, RootSelection.CENTER_NODE));
        f.add(set("preferredIgnored", preferred, "n3"));
        f.add(set("compactionDepthFirst", SporeCompactionOptions.COMPACTION_COMPACTION_STRATEGY, CompactionStrategy.DEPTH_FIRST));
        f.add(set("orthogonal", SporeCompactionOptions.COMPACTION_ORTHOGONAL, true));
        f.add(set("orthogonalFalse", SporeCompactionOptions.COMPACTION_ORTHOGONAL, false));
        f.add(both("treeMaxCenterDistance", set("", tree, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE),
                set("", cost, SpanningTreeCostFunction.CENTER_DISTANCE)));
        f.add(both("treeMaxMinRootDistance", set("", tree, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE),
                set("", cost, SpanningTreeCostFunction.MINIMUM_ROOT_DISTANCE)));
        f.add(both("treeMaxOrthogonal", set("", tree, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE),
                set("", SporeCompactionOptions.COMPACTION_ORTHOGONAL, true)));
        f.add(both("orthogonalRectangleUnderlap", set("", SporeCompactionOptions.COMPACTION_ORTHOGONAL, true),
                set("", cost, SpanningTreeCostFunction.RECTANGLE_UNDERLAP)));
        f.add(new Factor("rootFixedPreferredMinRootDistance", g -> {
            g.setProperty(rootSel, RootSelection.FIXED);
            g.setProperty(preferred, "n3");
            g.setProperty(cost, SpanningTreeCostFunction.MINIMUM_ROOT_DISTANCE);
        }));
        return f;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Scenarios

    static List<Spec> fullSpecs() {
        List<Spec> l = new ArrayList<>();
        List<Factor> ov = overlapFactors(), co = compactionFactors();
        l.add(new Spec("deco10", OVERLAP, () -> rand(101, 10, 90, true, 8), true, ov));
        l.add(new Spec("plain14", OVERLAP, () -> rand(102, 14, 120, false, 10), false, ov));
        l.add(new Spec("grid4", OVERLAP, () -> centred(grid(4, 4, 20, 30, 30, 10, 10)), true, DEFAULT_ONLY));
        l.add(new Spec("sparse8", OVERLAP, () -> rand(103, 8, 600, false, 6), true,
                List.of(DEFAULT, set("scanlineOff", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, false))));
        l.add(new Spec("deco10", COMPACTION, () -> rand(101, 10, 90, true, 8), true, co));
        l.add(new Spec("sparse12", COMPACTION, () -> rand(104, 12, 700, false, 10), false, co));
        l.add(new Spec("grid4", COMPACTION, () -> centred(grid(4, 4, 60, 30, 30, 10, 10)), true, DEFAULT_ONLY));
        l.add(new Spec("overlapping14", COMPACTION, () -> rand(102, 14, 120, false, 10), true, DEFAULT_ONLY));
        for (String alg : List.of(OVERLAP, COMPACTION)) {
            l.add(new Spec("empty0", alg, SporeLayoutVectors::newRoot, false, DEFAULT_ONLY));
            l.add(new Spec("single1", alg, () -> single(), true, alg.equals(OVERLAP) ? List.of(DEFAULT,
                    set("scanlineOff", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, false)) : DEFAULT_ONLY));
            l.add(new Spec("pair2", alg, () -> pair(), true, DEFAULT_ONLY));
            l.add(new Spec("chain" + CHAIN_NODES, alg, () -> chain(CHAIN_NODES, alg), false, DEFAULT_ONLY, alg.equals(COMPACTION)));
        }
        // MaxSTPhase.java:44-46 (mission 8c, T14b): the MAXIMUM_SPANNING_TREE root is vertices.get(0) when the FIXED preferred root names no
        // child (Graph.preferredRoot stays null); appended last so that the earlier rows, the seeds and their order do not change
        l.add(new Spec("maxRootUnknown", COMPACTION, () -> rand(105, 6, 300, false, 4), true, List.of(new Factor("treeMaxRootFixedUnknown", g -> {
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION, TreeConstructionStrategy.MAXIMUM_SPANNING_TREE);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION, RootSelection.FIXED);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT, "nope");
        }))));
        // ElkGraphImporter.java:242-249 (eclipse-elk/elk#1244): overlap removal moves two nodes onto one rect centre, and updateGraph shifts
        // the second with shiftUntilUnique. Until e7eaea57 the scanline TreeSet rejected the second node of the pair in the next iteration
        // ("Invalid hitboxes for scanline overlap calculation."), and this scenario was the row throws/overlap/scanlineHitboxes (found by a
        // random search over small overlapping graphs). Re-planned as a full row with its stops; appended last so that the earlier rows, the
        // seeds and their order do not change
        l.add(new Spec("scanlineHitboxes", OVERLAP, SporeLayoutVectors::hitboxes, true, DEFAULT_ONLY));
        return l;
    }

    static List<Spec> throwsSpecs() {
        List<Spec> l = new ArrayList<>();
        for (String alg : List.of(OVERLAP, COMPACTION)) {
            l.add(new Spec("hyperedge", alg, SporeLayoutVectors::hyperedge, false, DEFAULT_ONLY));
        }
        // FIXED root with an id no child has: Graph.preferredRoot stays null and the MINIMUM_ROOT_DISTANCE cost dereferences it
        l.add(new Spec("minRootDistanceNoRoot", COMPACTION, () -> rand(105, 6, 300, false, 4), false, List.of(new Factor("", g -> {
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION, RootSelection.FIXED);
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT, "nope");
            g.setProperty(SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION,
                    SpanningTreeCostFunction.MINIMUM_ROOT_DISTANCE);
        }))));
        return l;
    }

    static List<Spec> minstSpecs() {
        List<Spec> l = new ArrayList<>();
        List<Factor> co = new ArrayList<>();
        for (TreeConstructionStrategy t : TreeConstructionStrategy.values()) {
            for (SpanningTreeCostFunction c : SpanningTreeCostFunction.values()) {
                co.add(both(c.name() + "-" + t.name().substring(0, 3),
                        set("", SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION, t),
                        set("", SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION, c)));
            }
        }
        l.add(new Spec("gridC3", COMPACTION, () -> centred(grid(3, 3, 60, 30, 30, 10, 10)), false, co));
        l.add(new Spec("gridC4", COMPACTION, () -> centred(grid(4, 4, 50, 20, 20, 0, 0)), false, co));
        l.add(new Spec("polyC6", COMPACTION, () -> centred(polygon(6, 100, 20, true)), false, co));
        l.add(new Spec("polyC8", COMPACTION, () -> centred(polygon(8, 100, 20, true)), false, co));
        l.add(new Spec("polyC12", COMPACTION, () -> centred(polygon(12, 120, 16, true)), false, co));
        l.add(new Spec("randC9", COMPACTION, () -> rand(106, 9, 500, false, 0), false, co));
        List<Factor> ov = List.of(DEFAULT, set("scanlineOff", SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE, false));
        l.add(new Spec("gridO3", OVERLAP, () -> centred(grid(3, 3, 20, 30, 30, 10, 10)), false, ov));
        l.add(new Spec("gridO4", OVERLAP, () -> centred(grid(4, 4, 20, 30, 30, 10, 10)), false, ov));
        l.add(new Spec("gridO5", OVERLAP, () -> centred(grid(5, 5, 24, 30, 30, 0, 0)), false, ov));
        l.add(new Spec("polyO6", OVERLAP, () -> centred(polygon(6, 25, 30, true)), false, ov));
        l.add(new Spec("polyO8", OVERLAP, () -> centred(polygon(8, 30, 30, true)), false, ov));
        l.add(new Spec("randO12", OVERLAP, () -> rand(107, 12, 80, false, 0), false, ov));
        // shapes whose scanline path runs many iterations (the full rows' deco10 and plain14 shapes)
        l.add(new Spec("deco10", OVERLAP, () -> rand(101, 10, 90, true, 8), false, DEFAULT_ONLY));
        l.add(new Spec("plain14", OVERLAP, () -> rand(102, 14, 120, false, 10), false, DEFAULT_ONLY));
        l.add(new Spec("randO20", OVERLAP, () -> rand(108, 20, 100, false, 0), false, DEFAULT_ONLY));
        return l;
    }

    static List<Spec> jitterSpecs() {
        List<Spec> l = new ArrayList<>();
        l.add(new Spec("corpus", OVERLAP, () -> loadCorpus(CORPUS_OVERLAP), false, DEFAULT_ONLY));
        l.add(new Spec("corpus", COMPACTION, () -> loadCorpus(CORPUS_COMPACTION), false, DEFAULT_ONLY));
        l.add(new Spec("dup5", OVERLAP, SporeLayoutVectors::dup, false, DEFAULT_ONLY));
        l.add(new Spec("dup5", COMPACTION, SporeLayoutVectors::dup, false, DEFAULT_ONLY));
        return l;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Graph building helpers

    static ElkNode newRoot() {
        ElkNode root = ElkGraphUtil.createGraph();
        root.setIdentifier(ROOT_ID);
        return root;
    }

    static ElkNode node(ElkNode parent, String id, double x, double y, double w, double h) {
        ElkNode n = ElkGraphUtil.createNode(parent);
        n.setIdentifier(id);
        n.setLocation(x, y);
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
        p.setDimensions(8, 8);
        p.setProperty(CoreOptions.PORT_SIDE, side);
        return p;
    }

    /** A simple edge with one section from the source's centre to the target's centre (relative to the root). */
    static ElkEdge edge(String id, ElkConnectableShape s, ElkConnectableShape t) {
        ElkEdge e = ElkGraphUtil.createSimpleEdge(s, t);
        e.setIdentifier(id);
        ElkEdgeSection sec = ElkGraphUtil.createEdgeSection(e);
        sec.setStartLocation(centreX(s), centreY(s));
        sec.setEndLocation(centreX(t), centreY(t));
        return e;
    }

    static double centreX(ElkConnectableShape s) {
        double off = s instanceof ElkPort p ? p.getParent().getX() : 0;
        return off + s.getX() + s.getWidth() / 2;
    }

    static double centreY(ElkConnectableShape s) {
        double off = s instanceof ElkPort p ? p.getParent().getY() : 0;
        return off + s.getY() + s.getHeight() / 2;
    }

    static final double[] WIDTHS = {20, 30, 40, 60};
    static final double[] HEIGHTS = {20, 30, 40};

    /**
     * n nodes at random integer positions in [0, box), sizes from WIDTHS x HEIGHTS, distinct centres; `edges` random node-to-node
     * edges. deco adds an outside label on every third node, an outside east port (with a port label) on nodes 1, 5, 9, ..., an edge
     * from port p1 to n2, a self loop on n0 and a HEAD label on the first edge (all of which give NodeMarginCalculator margins).
     */
    static ElkNode rand(long seed, int n, int box, boolean deco, int edges) {
        Random r = new Random(seed);
        ElkNode root = newRoot();
        Set<String> centres = new HashSet<>();
        List<ElkNode> nodes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double w, h, x, y;
            do {
                w = WIDTHS[r.nextInt(WIDTHS.length)];
                h = HEIGHTS[r.nextInt(HEIGHTS.length)];
                x = r.nextInt(box);
                y = r.nextInt(box);
            } while (!centres.add((x + w / 2) + ":" + (y + h / 2)));
            ElkNode c = node(root, "n" + i, x, y, w, h);
            nodes.add(c);
            if (deco && i % 3 == 0) {
                label(c, "l" + i, "L" + i, 0, -15);
            }
            if (deco && i % 4 == 1) {
                ElkPort p = port(c, "p" + i, w, h / 2 - 4, PortSide.EAST);
                label(p, "q" + i, "q", 9, 0);
            }
        }
        for (int k = 0; k < edges; k++) {
            int a = r.nextInt(n), b = r.nextInt(n - 1);
            edge("e" + k, nodes.get(a), nodes.get(b >= a ? b + 1 : b));
        }
        if (deco) {
            ElkEdge headed = root.getContainedEdges().get(0);
            ElkLabel hl = label(headed, "h0", "head", 0, 0);
            hl.setProperty(CoreOptions.EDGE_LABELS_PLACEMENT, EdgeLabelPlacement.HEAD);
            edge("ep", nodes.get(1).getPorts().get(0), nodes.get(2));
            edge("es", nodes.get(0), nodes.get(0));
        }
        return root;
    }

    /** cols x rows nodes of w x h at (ox + c * step, oy + r * step), row by row; integer coordinates keep cost ties exact. */
    static ElkNode grid(int cols, int rows, double step, double w, double h, double ox, double oy) {
        ElkNode root = newRoot();
        int i = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                node(root, "n" + i++, ox + c * step, oy + r * step, w, h);
            }
        }
        return root;
    }

    /** k nodes of size x size with centres on a circle of the given radius around (300, 300), plus a centre node when asked. */
    static ElkNode polygon(int k, double radius, double size, boolean centre) {
        ElkNode root = newRoot();
        int i = 0;
        if (centre) {
            node(root, "n" + i++, 300 - size / 2, 300 - size / 2, size, size);
        }
        for (int j = 0; j < k; j++) {
            double a = 2 * Math.PI * j / k;
            node(root, "n" + i++, 300 + radius * Math.cos(a) - size / 2, 300 + radius * Math.sin(a) - size / 2, size, size);
        }
        return root;
    }

    /** Sizes the root so its centre (CENTER_NODE root selection) is the centre of the children's bounding box. */
    static ElkNode centred(ElkNode root) {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (ElkNode c : root.getChildren()) {
            minX = Math.min(minX, c.getX());
            minY = Math.min(minY, c.getY());
            maxX = Math.max(maxX, c.getX() + c.getWidth());
            maxY = Math.max(maxY, c.getY() + c.getHeight());
        }
        root.setDimensions(minX + maxX, minY + maxY);
        return root;
    }

    static ElkNode single() {
        ElkNode root = newRoot();
        ElkNode a = node(root, "n0", 40, 30, 30, 20);
        label(a, "l0", "only", 0, -15);
        return root;
    }

    static ElkNode pair() {
        ElkNode root = newRoot();
        ElkNode a = node(root, "n0", 10, 10, 40, 30), b = node(root, "n1", 30, 20, 30, 30);
        edge("e0", a, b);
        return root;
    }

    /**
     * PK6: n nodes whose centres lie on the line y = c (Delaunay gives a path; the root nearest the origin is one end). sporeOverlap:
     * 10 x 10 nodes 8 apart (each overlaps its neighbours); sporeCompaction: 200 x 20 nodes 0.0625 apart (all rectangles touch, which
     * keeps DepthFirstCompaction's cubic walk in its cheap branch).
     */
    static ElkNode chain(int n, String alg) {
        ElkNode root = newRoot();
        boolean ov = alg.equals(OVERLAP);
        for (int i = 0; i < n; i++) {
            node(root, "n" + i, ov ? i * 8.0 : i * 0.0625, 0, ov ? 10 : 200, ov ? 10 : 20);
        }
        return root;
    }

    /** Five nodes; n1 and n3 share a centre (different sizes), so the importer's shiftUntilUnique loop shifts n3. */
    static ElkNode dup() {
        ElkNode root = newRoot();
        node(root, "n0", 0, 0, 30, 30);
        node(root, "n1", 50, 40, 40, 20);
        node(root, "n2", 120, 10, 20, 40);
        node(root, "n3", 60, 30, 20, 40);
        node(root, "n4", 20, 90, 30, 30);
        return root;
    }

    /** Three overlapping nodes whose overlap removal moves two rects onto one centre (updateGraph then shifts the second). */
    static ElkNode hitboxes() {
        ElkNode root = newRoot();
        node(root, "n0", 10, 10, 40, 30);
        node(root, "n1", 10, 0, 10, 20);
        node(root, "n2", 20, 5, 10, 30);
        return root;
    }

    /** Two sources: ElkGraphUtil.getSourceNode rejects a non-simple edge in ElkGraphImporter.applyPositions. */
    static ElkNode hyperedge() {
        ElkNode root = newRoot();
        ElkNode a = node(root, "n0", 20, 20, 40, 30), b = node(root, "n1", 120, 20, 40, 30), c = node(root, "n2", 70, 120, 40, 30);
        ElkEdge e = ElkGraphUtil.createHyperedge(List.of(a, b), List.of(c));
        e.setIdentifier("e0");
        ElkEdgeSection sec = ElkGraphUtil.createEdgeSection(e);
        sec.setStartLocation(40, 35);
        sec.setEndLocation(85, 135);
        return root;
    }

    static ElkNode loadCorpus(String file) {
        try {
            return ElkGraphJson.forGraph(Files.readString(REPO.resolve(file), StandardCharsets.UTF_8)).toElk();
        } catch (IOException e) {
            throw new SporeLayoutVectors.Bug("cannot read " + file + ": " + e);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Export and JSON helpers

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
            throw new SporeLayoutVectors.Bug("trailing content after the JSON document");
        }
    }

    static void verifyCorpus() throws Exception {
        for (String line : SporeLayoutVectors.CORPUS_TABLE.split("\n")) {
            String l = line.strip();
            if (l.isEmpty()) {
                continue;
            }
            String sha = l.substring(0, l.indexOf("  "));
            Path p = REPO.resolve(l.substring(l.indexOf("repo:") + 5));
            String actual = sha256(p);
            if (!actual.equals(sha)) {
                throw new SporeLayoutVectors.Bug("model " + p + " has sha256 " + actual + ", the table says " + sha);
            }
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
}
