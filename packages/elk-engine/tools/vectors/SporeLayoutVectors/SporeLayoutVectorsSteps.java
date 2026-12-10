// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 4 of the recorder tools/vectors/SporeLayoutVectors.java (issue #143):
// engine runs, reflection and the stepwise run.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.common.collect.Sets;
import java.util.*;
import java.util.concurrent.*;
import org.eclipse.elk.alg.common.BowyerWatsonTriangulation;
import org.eclipse.elk.alg.common.ICostFunction;
import org.eclipse.elk.alg.common.NaiveMinST;
import org.eclipse.elk.alg.common.TEdge;
import org.eclipse.elk.alg.common.Tree;
import org.eclipse.elk.alg.common.spore.IOverlapHandler;
import org.eclipse.elk.alg.common.spore.InternalProperties;
import org.eclipse.elk.alg.common.spore.Node;
import org.eclipse.elk.alg.common.spore.ScanlineOverlapCheck;
import org.eclipse.elk.alg.common.utils.SVGImage;
import org.eclipse.elk.alg.spore.ElkGraphImporter;
import org.eclipse.elk.alg.spore.SPOrEPhases;
import org.eclipse.elk.alg.spore.graph.Graph;
import org.eclipse.elk.alg.spore.options.OverlapRemovalStrategy;
import org.eclipse.elk.alg.spore.options.RootSelection;
import org.eclipse.elk.alg.spore.options.SpanningTreeCostFunction;
import org.eclipse.elk.alg.spore.options.SporeCompactionOptions;
import org.eclipse.elk.alg.spore.options.SporeOverlapRemovalOptions;
import org.eclipse.elk.alg.spore.options.StructureExtractionStrategy;
import org.eclipse.elk.alg.spore.options.TreeConstructionStrategy;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.alg.ILayoutPhase;
import org.eclipse.elk.core.data.LayoutAlgorithmData;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.core.util.ElkUtil;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.IProperty;

abstract class SporeLayoutVectorsSteps extends SporeLayoutVectorsBase {

    // ------------------------------------------------------------------------------------------------------------
    // Engine runs and throws

    static Outcome engine(ElkNode root) {
        try {
            new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
            return new Outcome(false, SporeLayoutVectorsHash.dumpBody(root));
        } catch (RuntimeException | StackOverflowError e) {
            return new Outcome(true, throwsBody(e));
        }
    }

    static String throwsBody(Throwable e) {
        Throwable cause = rootCause(e);
        StackTraceElement frame = elkFrame(cause);
        if (e instanceof SporeLayoutVectors.Bug || frame == null) {
            throw e instanceof RuntimeException re ? re : new RuntimeException(e);
        }
        StringBuilder sb = new StringBuilder("\"throws\": {\"class\": ");
        SporeLayoutVectorsScenarios.str(sb, cause.getClass().getName());
        sb.append(", \"message\": ");
        SporeLayoutVectorsScenarios.str(sb, cause.getMessage());
        sb.append(", \"frame\": ");
        SporeLayoutVectorsScenarios.str(sb, frame.getFileName() + ":" + frame.getLineNumber());
        return sb.append('}').toString();
    }

    static Throwable rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) {
            c = c.getCause();
        }
        return c;
    }

    /** The innermost org.eclipse.elk frame of the throwable (before any frame of this program), or null. */
    static StackTraceElement elkFrame(Throwable e) {
        for (StackTraceElement f : e.getStackTrace()) {
            if (f.getClassName().startsWith("SporeLayoutVectors")) {
                return null;
            }
            if (f.getClassName().startsWith("org.eclipse.elk.")) {
                return f;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Reflection (the recorder is test code; the importer keeps nodeMap private)

    @SuppressWarnings("unchecked")
    static <T> T getField(Object target, Class<?> owner, String name) {
        try {
            var f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (ReflectiveOperationException e) {
            throw new SporeLayoutVectors.Bug("reflection " + owner.getSimpleName() + "." + name + ": " + e);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // The stepwise run

    static final class Step {
        final List<String> stops = new ArrayList<>();
        final List<Minst> minst = new ArrayList<>();
        final String alg;
        int jitterNodes;
        String endBody;
        String throwsBody;

        String json() {
            return throwsBody != null ? throwsBody : SporeLayoutVectorsHash.list(stops) + SporeLayoutVectorsHash.list(minst.stream().map(Minst::json).toList());
        }

        Step(String alg) {
            this.alg = alg;
        }

        String tieOrder() {
            boolean os = minst.stream().anyMatch(Minst::orderSensitive), tf = minst.stream().anyMatch(Minst::treeified);
            return "{\"calls\": " + minst.size() + ", \"orderSensitive\": " + os + ", \"treeified\": " + tf + "}";
        }
    }

    /** Node and vertex indices of the current Graph.vertices (identity). */
    static final class Idx {
        final IdentityHashMap<KVector, Integer> vertex = new IdentityHashMap<>();
        final IdentityHashMap<Node, Integer> node = new IdentityHashMap<>();
        final Graph graph;

        Idx(Graph g) {
            graph = g;
            for (int i = 0; i < g.vertices.size(); i++) {
                vertex.put(g.vertices.get(i).originalVertex, i);
                node.put(g.vertices.get(i), i);
            }
        }

        int v(KVector k) {
            Integer i = vertex.get(k);
            if (i == null) {
                throw new SporeLayoutVectors.Bug("KVector " + k + " is no current Node.originalVertex");
            }
            return i;
        }

        int n(Node k) {
            Integer i = node.get(k);
            if (i == null) {
                throw new SporeLayoutVectors.Bug("Node is not in Graph.vertices");
            }
            return i;
        }

        String pairs(Collection<TEdge> edges) {
            List<String> l = new ArrayList<>();
            for (TEdge e : edges) {
                l.add("[" + v(e.u) + ", " + v(e.v) + "]");
            }
            return SporeLayoutVectorsHash.list(l);
        }

        String vTree(Tree<KVector> t, int rootIdx) {
            StringBuilder sb = new StringBuilder("[").append(rootIdx);
            for (Tree<KVector> c : t.children) {
                sb.append(", ").append(vTree(c, v(c.node)));
            }
            return sb.append(']').toString();
        }

        String nTree(Tree<Node> t) {
            StringBuilder sb = new StringBuilder("[").append(n(t.node));
            for (Tree<Node> c : t.children) {
                sb.append(", ").append(nTree(c));
            }
            return sb.append(']').toString();
        }

        String nodes() {
            List<String> l = new ArrayList<>();
            for (Node n : graph.vertices) {
                l.add("[" + SporeLayoutVectorsScenarios.hex(n.vertex.x) + ", " + SporeLayoutVectorsScenarios.hex(n.vertex.y) + ", " + SporeLayoutVectorsScenarios.hex(n.rect.x) + ", " + SporeLayoutVectorsScenarios.hex(n.rect.y) + "]");
            }
            return SporeLayoutVectorsHash.list(l);
        }
    }

    static Step stepRun(ElkNode layout, String alg, boolean complete) {
        Step st = new Step(alg);
        try {
            if (alg.equals(OVERLAP)) {
                overlap(layout, st);
            } else {
                compaction(layout, st, complete);
            }
        } catch (RuntimeException | StackOverflowError e) {
            st.throwsBody = throwsBody(e);
        }
        return st;
    }

    /** OverlapRemovalLayoutProvider.layout, step by step. */
    static void overlap(ElkNode layout, Step st) {
        underlying(layout, st, SporeOverlapRemovalOptions.UNDERLYING_LAYOUT_ALGORITHM);
        layout.setProperty(SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION, RootSelection.CENTER_NODE);
        layout.setProperty(SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION, SpanningTreeCostFunction.INVERTED_OVERLAP);
        layout.setProperty(SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION, TreeConstructionStrategy.MINIMUM_SPANNING_TREE);
        int maxIterations = layout.getProperty(SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS);
        String debugOutputFile = null;
        if (layout.getProperty(SporeOverlapRemovalOptions.DEBUG_MODE)) {
            debugOutputFile = ElkUtil.debugFolderPath("spore") + "45scanlineOverlaps";
        }
        SVGImage svg = new SVGImage(debugOutputFile);
        Set<TEdge> overlapEdges = Sets.newHashSet();
        List<TEdge> added = new ArrayList<>();
        List<Node[]> calls = new ArrayList<>();
        IOverlapHandler overlapHandler = (n1, n2) -> {
            TEdge e = new TEdge(n1.originalVertex, n2.originalVertex);
            calls.add(new Node[] {n1, n2});
            added.add(e);
            overlapEdges.add(e);
        };
        ElkGraphImporter graphImporter = new ElkGraphImporter();
        Graph graph = graphImporter.importGraph(layout);
        st.jitterNodes = jitterCount(layout, graph);
        st.stops.add(importStop(layout, graph, true));
        SporeLayoutVectorsHash.HashModel model = new SporeLayoutVectorsHash.HashModel();
        boolean overlapsExisted = true;
        int iteration = 0;
        while (iteration < maxIterations && overlapsExisted) {
            boolean scanline = layout.getProperty(SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE);
            if (scanline) {
                overlapEdges.clear();
                model.clear();
                calls.clear();
                added.clear();
                new ScanlineOverlapCheck(overlapHandler, svg).sweep(graph.vertices);
                for (TEdge e : added) {
                    model.add(e);
                }
                st.stops.add(scanlineStop(graph, iteration, calls, overlapEdges, model));
                if (overlapEdges.isEmpty()) {
                    break; // don't bother if nothing overlaps
                }
                graph.tEdges = overlapEdges;
            }
            phases(graph, st, iteration, scanline ? model : null, OverlapRemovalStrategy.GROW_TREE.create());
            graphImporter.updateGraph(graph);
            st.stops.add(updateStop(graph, graphImporter, iteration));
            overlapsExisted = graph.getProperty(InternalProperties.OVERLAPS_EXISTED);
            iteration++;
        }
        graphImporter.applyPositions(graph);
        st.endBody = SporeLayoutVectorsHash.dumpBody(layout);
        st.stops.add("{\"step\": \"" + S_END + "\", \"iterations\": " + iteration + ", " + st.endBody + "}");
    }

    /** ShrinkTreeLayoutProvider.layout with ShrinkTree.shrink, step by step. */
    static void compaction(ElkNode layout, Step st, boolean complete) {
        underlying(layout, st, SporeCompactionOptions.UNDERLYING_LAYOUT_ALGORITHM);
        ElkGraphImporter graphImporter = new ElkGraphImporter();
        Graph graph = graphImporter.importGraph(layout);
        st.jitterNodes = jitterCount(layout, graph);
        st.stops.add(importStop(layout, graph, false));
        ILayoutPhase<SPOrEPhases, Graph> p3 = graph.compactionStrategy.create();
        boolean ran = graph.vertices.size() > 1;
        if (ran) {
            phases(graph, st, 0, null, complete ? p3 : null);
        }
        if (!complete) {
            return;
        }
        st.stops.add("{\"step\": \"" + S_COMPACTION + "\", \"ran\": " + ran + ", \"nodes\": " + new Idx(graph).nodes() + "}");
        graphImporter.applyPositions(graph);
        st.endBody = SporeLayoutVectorsHash.dumpBody(layout);
        st.stops.add("{\"step\": \"" + S_END + "\", \"iterations\": null, " + st.endBody + "}");
    }

    /** The provider's first block: an underlying layout algorithm, when set and known. */
    static void underlying(ElkNode layout, Step st, IProperty<String> option) {
        if (!layout.hasProperty(SporeCompactionOptions.UNDERLYING_LAYOUT_ALGORITHM)) {
            return;
        }
        String requested = layout.getProperty(option);
        LayoutAlgorithmData lad = LayoutMetaDataService.getInstance().getAlgorithmDataBySuffix(requested);
        boolean applied = lad != null;
        if (applied) {
            AbstractLayoutProvider layoutProvider = lad.getInstancePool().fetch();
            BasicProgressMonitor monitor = new BasicProgressMonitor();
            monitor.begin("underlying", 1);
            layoutProvider.layout(layout, monitor.subTask(1));
        }
        st.stops.add("{\"step\": \"" + S_UNDERLYING + "\", \"requested\": " + SporeLayoutVectorsScenarios.q(requested) + ", \"applied\": " + applied
                + (applied ? ", " + SporeLayoutVectorsHash.dumpBody(layout) : "") + "}");
    }

    /** Vertices whose originalVertex is not the child's centre: the shiftUntilUnique loop of the import shifted them. Compared by
     * Double.doubleToLongBits, so a NaN equals a NaN whichever its sign bit (issue #72). */
    static int jitterCount(ElkNode layout, Graph graph) {
        int count = 0;
        for (int i = 0; i < graph.vertices.size(); i++) {
            ElkNode c = layout.getChildren().get(i);
            double cx = c.getX() + c.getWidth() / 2, cy = c.getY() + c.getHeight() / 2;
            KVector v = graph.vertices.get(i).originalVertex;
            if (Double.doubleToLongBits(cx) != Double.doubleToLongBits(v.x)
                    || Double.doubleToLongBits(cy) != Double.doubleToLongBits(v.y)) {
                count++;
            }
        }
        return count;
    }

    static String importStop(ElkNode layout, Graph graph, boolean overlap) {
        Idx idx = new Idx(graph);
        StringBuilder sb = new StringBuilder("{\"step\": \"" + S_IMPORT + "\"");
        sb.append(", \"rootSelection\": ").append(SporeLayoutVectorsScenarios.q(layout.getProperty(SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION).name()));
        sb.append(", \"preferredRoot\": ").append(SporeLayoutVectorsScenarios.q(layout.getProperty(SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT)));
        sb.append(", \"costFunction\": ")
                .append(SporeLayoutVectorsScenarios.q(layout.getProperty(SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION).name()));
        sb.append(", \"treeConstruction\": ").append(SporeLayoutVectorsScenarios.q(graph.treeConstructionStrategy.name()));
        sb.append(", \"compactionStrategy\": ").append(SporeLayoutVectorsScenarios.q(graph.compactionStrategy.name()));
        sb.append(", \"orthogonal\": ").append(graph.orthogonalCompaction);
        sb.append(", \"spacingNodeNode\": ").append(SporeLayoutVectorsScenarios.hex(layout.getProperty(SporeCompactionOptions.SPACING_NODE_NODE)));
        sb.append(", \"maxIterations\": ").append(overlap ? layout.getProperty(SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS)
                : "null");
        sb.append(", \"runScanline\": ").append(overlap ? layout.getProperty(SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE)
                : "null");
        sb.append(", \"jitterNodes\": ").append(jitterCount(layout, graph));
        sb.append(", \"root\": ").append(graph.preferredRoot == null ? "null" : String.valueOf(idx.n(graph.preferredRoot)));
        List<String> nodes = new ArrayList<>();
        for (int i = 0; i < graph.vertices.size(); i++) {
            Node n = graph.vertices.get(i);
            ElkNode c = layout.getChildren().get(i);
            nodes.add("{\"id\": " + SporeLayoutVectorsScenarios.q(SporeLayoutVectorsHash.id(c)) + ", \"v\": " + SporeLayoutVectorsHash.point(n.originalVertex) + ", \"r\": " + SporeLayoutVectorsHash.box4(n.rect) + ", \"m\": "
                    + SporeLayoutVectorsHash.margin(c.getProperty(CoreOptions.MARGINS)) + "}");
        }
        return sb.append(", \"nodes\": ").append(SporeLayoutVectorsHash.list(nodes)).append('}').toString();
    }

    static String scanlineStop(Graph graph, int iteration, List<Node[]> calls, Set<TEdge> overlapEdges, SporeLayoutVectorsHash.HashModel model) {
        Idx idx = new Idx(graph);
        List<String> pairs = new ArrayList<>();
        for (Node[] c : calls) {
            pairs.add("[" + idx.n(c[0]) + ", " + idx.n(c[1]) + "]");
        }
        String actual = idx.pairs(overlapEdges);
        if (!model.treeified && !idx.pairs(model.order()).equals(actual)) {
            throw new SporeLayoutVectors.Bug("the list-bin model does not reproduce the overlapEdges order after the sweep");
        }
        return "{\"step\": \"" + S_SCANLINE + "\", \"iteration\": " + iteration + ", \"pairs\": " + SporeLayoutVectorsHash.list(pairs) + ", \"edges\": "
                + actual + ", \"capacity\": " + model.cap + "}";
    }

    static String updateStop(Graph graph, ElkGraphImporter importer, int iteration) {
        List<String> v = new ArrayList<>();
        for (Node n : graph.vertices) {
            v.add(SporeLayoutVectorsHash.point(n.originalVertex));
        }
        Map<?, ?> nodeMap = getField(importer, ElkGraphImporter.class, "nodeMap");
        return "{\"step\": \"" + S_UPDATE + "\", \"iteration\": " + iteration + ", \"vertices\": " + SporeLayoutVectorsHash.list(v) + ", \"mapSize\": "
                + nodeMap.size() + "}";
    }

    /** P1 (Delaunay), P2 (graph.treeConstructionStrategy) and the given P3, with the minst capture in between. */
    static void phases(Graph graph, Step st, int iteration, SporeLayoutVectorsHash.HashModel model, ILayoutPhase<SPOrEPhases, Graph> p3) {
        Idx idx = new Idx(graph);
        List<KVector> vertices = new ArrayList<>();
        graph.vertices.forEach(v -> vertices.add(v.originalVertex));
        Set<TEdge> delaunay = BowyerWatsonTriangulation.triangulate(vertices, null);
        boolean scanline = model != null;
        StructureExtractionStrategy.DELAUNAY_TRIANGULATION.create().process(graph, new BasicProgressMonitor());
        String edges = idx.pairs(graph.tEdges);
        SporeLayoutVectorsHash.HashInfo delaunayInfo = SporeLayoutVectorsHash.HashInfo.classify(delaunay);
        SporeLayoutVectorsHash.HashInfo info;
        if (scanline) {
            for (TEdge e : delaunay) {
                model.add(e);
            }
            if (!model.treeified && !idx.pairs(model.order()).equals(edges)) {
                throw new SporeLayoutVectors.Bug("the list-bin model does not reproduce the overlapEdges order after addAll");
            }
            info = model.info(graph.tEdges, delaunayInfo.treeified());
        } else {
            if (!idx.pairs(delaunay).equals(edges)) {
                throw new SporeLayoutVectors.Bug("two triangulations of the same vertices iterate differently");
            }
            info = delaunayInfo;
        }
        st.stops.add("{\"step\": \"" + S_TRIANGULATION + "\", \"iteration\": " + iteration + ", \"scanline\": " + scanline
                + ", \"delaunay\": " + idx.pairs(delaunay) + ", \"edges\": " + edges + ", \"hash\": " + info.json() + "}");

        // the root and cost function the P2 phase hands to NaiveMinST (MinSTPhase.process / MaxSTPhase.process)
        boolean min = graph.treeConstructionStrategy == TreeConstructionStrategy.MINIMUM_SPANNING_TREE;
        Node rootNode = graph.preferredRoot != null ? graph.preferredRoot : graph.vertices.get(0);
        KVector root = min ? rootNode.originalVertex : rootNode.vertex;
        ICostFunction cost = min ? graph.costFunction : e -> -graph.costFunction.cost(e);
        int rootIdx = idx.n(rootNode);
        List<TEdge> order = new ArrayList<>(graph.tEdges);
        List<String> weights = new ArrayList<>();
        for (TEdge e : order) {
            weights.add(SporeLayoutVectorsScenarios.hex(cost.cost(e)));
        }
        String fwd = idx.vTree(NaiveMinST.createSpanningTree(graph.tEdges, root, cost), rootIdx);
        List<TEdge> reversed = new ArrayList<>(order);
        Collections.reverse(reversed);
        String rev = idx.vTree(NaiveMinST.createSpanningTree(new LinkedHashSet<>(reversed), root, cost), rootIdx);

        graph.treeConstructionStrategy.create().process(graph, new BasicProgressMonitor());
        String tree = idx.nTree(graph.tree);
        if (!tree.equals(fwd)) {
            throw new SporeLayoutVectors.Bug("the P2 tree differs from NaiveMinST on the same edges: " + tree + " vs " + fwd);
        }
        st.stops.add("{\"step\": \"" + S_TREE + "\", \"iteration\": " + iteration + ", \"strategy\": "
                + SporeLayoutVectorsScenarios.q(graph.treeConstructionStrategy.name()) + ", \"root\": " + rootIdx + ", \"weights\": " + SporeLayoutVectorsHash.list(weights) + ", \"tree\": "
                + tree + "}");
        st.minst.add(minst(graph, idx, iteration, scanline, rootIdx, root, order, weights, tree, rev, info));

        if (p3 == null) {
            return;
        }
        p3.process(graph, new BasicProgressMonitor());
        if (p3 instanceof org.eclipse.elk.alg.spore.p3execution.GrowTreePhase) {
            st.stops.add("{\"step\": \"" + S_GROW + "\", \"iteration\": " + iteration + ", \"overlapsExisted\": "
                    + graph.getProperty(InternalProperties.OVERLAPS_EXISTED) + ", \"nodes\": " + idx.nodes() + "}");
        }
    }

    static Minst minst(Graph graph, Idx idx, int iteration, boolean scanline, int rootIdx, KVector root, List<TEdge> order,
            List<String> weights, String tree, String rev, SporeLayoutVectorsHash.HashInfo info) {
        List<String> vertices = new ArrayList<>();
        for (Node n : graph.vertices) {
            vertices.add(SporeLayoutVectorsHash.point(n.originalVertex));
        }
        List<String> edges = new ArrayList<>();
        for (TEdge e : order) {
            edges.add("[" + SporeLayoutVectorsHash.point(e.u) + ", " + SporeLayoutVectorsHash.point(e.v) + "]");
        }
        boolean orderSensitive = !tree.equals(rev);
        String json = "\"iteration\": " + iteration + ", \"scanline\": " + scanline + ", \"strategy\": "
                + SporeLayoutVectorsScenarios.q(graph.treeConstructionStrategy.name()) + ", \"rootIndex\": " + rootIdx + ", \"root\": " + SporeLayoutVectorsHash.point(root)
                + ", \"vertices\": " + SporeLayoutVectorsHash.list(vertices) + ", \"pairs\": " + idx.pairs(order) + ", \"edges\": " + SporeLayoutVectorsHash.list(edges)
                + ", \"weights\": " + SporeLayoutVectorsHash.list(weights) + ", \"tree\": " + tree + ", \"reversedTree\": " + rev + ", \"orderSensitive\": "
                + orderSensitive + ", \"treeified\": " + info.treeified() + ", \"hash\": " + info.json();
        return new Minst(iteration, scanline, json, orderSensitive, info.treeified());
    }
}
