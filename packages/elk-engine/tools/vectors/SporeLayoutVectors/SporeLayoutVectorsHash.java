// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 4 of the recorder tools/vectors/SporeLayoutVectors.java (issue #143):
// hash bins, jitter rows, the ELK dump, coverage and requirements.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.common.TEdge;
import org.eclipse.elk.alg.spore.options.SporeCompactionOptions;
import org.eclipse.elk.alg.spore.options.SporeOverlapRemovalOptions;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkRectangle;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkBendPoint;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.properties.IProperty;

abstract class SporeLayoutVectorsHash extends SporeLayoutVectorsSteps {

    // ------------------------------------------------------------------------------------------------------------
    // Hash bins (PK5; observed JDK rules as documented in src/java/util/JavaHashMap.ts, no JDK source)

    static int spread(int h) {
        return h ^ (h >>> 16);
    }

    record HashInfo(int capacity, int maxBin, int maxEqualHash, boolean treeified) {
        String json() {
            return "{\"capacity\": " + capacity + ", \"maxBin\": " + maxBin + ", \"maxEqualHash\": " + maxEqualHash + ", \"treeified\": "
                    + treeified + "}";
        }

        /** A set whose insertion history is unknown: the smallest capacity consistent with its iteration order bounds every bin. */
        static HashInfo classify(Set<TEdge> set) {
            List<Integer> hs = new ArrayList<>();
            for (TEdge e : set) {
                hs.add(spread(e.hashCode()));
            }
            int cap = DEFAULT_CAPACITY;
            while (cap * LOAD_FACTOR < hs.size()) {
                cap *= 2;
            }
            while (!monotone(hs, cap)) {
                cap *= 2;
                if (cap > (1 << 30)) {
                    throw new SporeLayoutVectors.Bug("no capacity orders the set's iteration by bin index");
                }
            }
            int maxBin = maxBin(hs, cap);
            return new HashInfo(cap, maxBin, maxEqual(set), maxBin > TREEIFY_THRESHOLD && cap >= MIN_TREEIFY_CAPACITY);
        }

        static boolean monotone(List<Integer> hs, int cap) {
            for (int i = 1; i < hs.size(); i++) {
                if ((hs.get(i) & (cap - 1)) < (hs.get(i - 1) & (cap - 1))) {
                    return false;
                }
            }
            return true;
        }

        static int maxBin(List<Integer> hs, int cap) {
            Map<Integer, Integer> bins = new HashMap<>();
            int max = 0;
            for (int h : hs) {
                max = Math.max(max, bins.merge(h & (cap - 1), 1, Integer::sum));
            }
            return max;
        }

        static int maxEqual(Collection<TEdge> set) {
            Map<Integer, Integer> counts = new HashMap<>();
            int max = 0;
            for (TEdge e : set) {
                max = Math.max(max, counts.merge(e.hashCode(), 1, Integer::sum));
            }
            return max;
        }
    }

    /** A list-bin replay of one HashSet<TEdge> (Sets.newHashSet()): adds, clear (keeps capacity), iteration order. */
    static final class HashModel {
        final List<TEdge> entries = new ArrayList<>();
        int cap = DEFAULT_CAPACITY, threshold = (int) (DEFAULT_CAPACITY * (float) LOAD_FACTOR), maxBin;
        boolean treeified;

        void clear() {
            entries.clear();
            treeified = false;
            maxBin = 0;
        }

        void add(TEdge e) {
            for (TEdge x : entries) {
                if (x.equals(e)) {
                    return;
                }
            }
            entries.add(e);
            int h = spread(e.hashCode());
            int count = 0;
            for (TEdge x : entries) {
                if ((spread(x.hashCode()) & (cap - 1)) == (h & (cap - 1))) {
                    count++;
                }
            }
            maxBin = Math.max(maxBin, count);
            if (count > TREEIFY_THRESHOLD) {
                if (cap < MIN_TREEIFY_CAPACITY) {
                    resize();
                } else {
                    treeified = true;
                }
            }
            if (entries.size() > threshold) {
                resize();
            }
        }

        void resize() {
            cap *= 2;
            threshold *= 2;
        }

        List<TEdge> order() {
            List<TEdge> l = new ArrayList<>(entries);
            l.sort(Comparator.comparingInt(e -> spread(e.hashCode()) & (cap - 1)));
            return l;
        }

        HashInfo info(Set<TEdge> set, boolean delaunayTreeified) {
            return new HashInfo(cap, maxBin, HashInfo.maxEqual(set), treeified || delaunayTreeified);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Jitter rows (PK4)

    static Row jitterRow(String id, String alg, String input, Supplier<ElkNode> prep, int jitterNodes) throws Exception {
        List<String> dumps = new ArrayList<>();
        Boolean overlapFree = null;
        double maxDisp = 0;
        int nodeCount = -1;
        for (int k = 0; k < JITTER_RUNS; k++) {
            ElkNode root = k % 2 == 0 ? load(input) : prep.get();
            List<double[]> before = new ArrayList<>();
            for (ElkNode c : root.getChildren()) {
                before.add(new double[] {c.getX(), c.getY()});
            }
            Outcome o = timed(id, ROW_TIMEOUT_SECONDS, () -> engine(root));
            if (o.threw()) {
                throw new SporeLayoutVectors.Bug("jitter row " + id + " threw: " + o.body());
            }
            dumps.add(o.body());
            nodeCount = root.getChildren().size();
            for (int i = 0; i < nodeCount; i++) {
                ElkNode c = root.getChildren().get(i);
                maxDisp = Math.max(maxDisp, Math.hypot(c.getX() - before.get(i)[0], c.getY() - before.get(i)[1]));
            }
            if (alg.equals(OVERLAP)) {
                boolean free = overlapFree(root);
                if (overlapFree != null && overlapFree != free) {
                    throw new SporeLayoutVectors.Bug("jitter row " + id + ": overlapFree differs between runs");
                }
                overlapFree = free;
            }
        }
        double bound = displacementBound(prep.get());
        if (maxDisp > bound) {
            throw new SporeLayoutVectors.Bug("jitter row " + id + ": a child moved " + maxDisp + ", beyond the bound " + bound);
        }
        boolean agree = dumps.stream().distinct().count() == 1;
        String expected = "{\"algorithm\": " + SporeLayoutVectorsScenarios.q(alg) + ", \"invariants\": {\"nodeCount\": " + nodeCount + ", \"jitterNodes\": "
                + jitterNodes + ", \"overlapFree\": " + overlapFree + ", \"maxDisplacementBound\": " + SporeLayoutVectorsScenarios.hex(bound) + ", \"runs\": "
                + JITTER_RUNS + ", \"runsAgree\": " + agree + "}}";
        return new Row(id, JITTER, rowJson(id, JITTER, input, expected), alg, false, false);
    }

    /** DISPLACEMENT_FACTOR * the sum over children (child order) of width + height, plus the children's bounding box width + height. */
    static double displacementBound(ElkNode root) {
        double sum = 0, minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (ElkNode c : root.getChildren()) {
            sum += c.getWidth() + c.getHeight();
            minX = Math.min(minX, c.getX());
            minY = Math.min(minY, c.getY());
            maxX = Math.max(maxX, c.getX() + c.getWidth());
            maxY = Math.max(maxY, c.getY() + c.getHeight());
        }
        return DISPLACEMENT_FACTOR * sum + (maxX - minX) + (maxY - minY);
    }

    static boolean overlapFree(ElkNode root) {
        List<ElkNode> cs = root.getChildren();
        for (int i = 0; i < cs.size(); i++) {
            for (int j = i + 1; j < cs.size(); j++) {
                ElkNode a = cs.get(i), b = cs.get(j);
                double ox = Math.min(a.getX() + a.getWidth(), b.getX() + b.getWidth()) - Math.max(a.getX(), b.getX());
                double oy = Math.min(a.getY() + a.getHeight(), b.getY() + b.getHeight()) - Math.max(a.getY(), b.getY());
                if (ox > OVERLAP_EPS && oy > OVERLAP_EPS) {
                    return false;
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------
    // ELK dump

    static String dumpBody(ElkNode top) {
        Dump d = new Dump();
        d.run(top);
        return "\"graph\": " + d.graph + ", \"nodes\": " + list(d.nodes) + ", \"ports\": " + list(d.ports) + ", \"labels\": "
                + list(d.labels) + ", \"edges\": " + list(d.edges);
    }

    static final class Dump {
        String graph;
        final List<String> nodes = new ArrayList<>(), ports = new ArrayList<>(), labels = new ArrayList<>(), edges = new ArrayList<>();
        final Set<String> seen = new HashSet<>();

        void run(ElkNode top) {
            graph = box(unique(id(top)), top.getX(), top.getY(), top.getWidth(), top.getHeight());
            labels(top.getLabels());
            ports(top);
            visit(top);
        }

        String unique(String id) {
            if (!seen.add(id)) {
                throw new SporeLayoutVectors.Bug("duplicate element id " + id);
            }
            return id;
        }

        void ports(ElkNode n) {
            for (ElkPort p : n.getPorts()) {
                String pid = unique(id(p));
                ports.add(box(pid, p.getX(), p.getY(), p.getWidth(), p.getHeight()));
                labels(p.getLabels());
            }
        }

        void visit(ElkNode parent) {
            for (ElkNode n : parent.getChildren()) {
                String nid = unique(id(n));
                nodes.add(box(nid, n.getX(), n.getY(), n.getWidth(), n.getHeight()));
                labels(n.getLabels());
                ports(n);
                visit(n);
            }
            for (ElkEdge e : parent.getContainedEdges()) {
                String eid = unique(id(e));
                StringBuilder sb = new StringBuilder("{\"id\": " + SporeLayoutVectorsScenarios.q(eid) + ", \"sections\": [");
                int i = 0;
                for (ElkEdgeSection sec : e.getSections()) {
                    sb.append(i++ == 0 ? "" : ", ").append("{\"start\": ").append(point(sec.getStartX(), sec.getStartY()))
                            .append(", \"end\": ").append(point(sec.getEndX(), sec.getEndY())).append(", \"bends\": [");
                    int j = 0;
                    for (ElkBendPoint b : sec.getBendPoints()) {
                        sb.append(j++ == 0 ? "" : ", ").append(point(b.getX(), b.getY()));
                    }
                    sb.append("]}");
                }
                edges.add(sb.append("]}").toString());
                labels(e.getLabels());
            }
        }

        void labels(List<ElkLabel> ls) {
            for (ElkLabel l : ls) {
                String lid = unique(id(l));
                labels.add(box(lid, l.getX(), l.getY(), l.getWidth(), l.getHeight()));
                labels(l.getLabels());
            }
        }
    }

    static String id(ElkGraphElement e) {
        String id = e.getIdentifier();
        if (id == null || id.isEmpty()) {
            throw new SporeLayoutVectors.Bug("element without identifier: " + e);
        }
        return id;
    }

    static String box(String id, double x, double y, double w, double h) {
        return "{\"id\": " + SporeLayoutVectorsScenarios.q(id) + ", \"x\": " + SporeLayoutVectorsScenarios.hex(x) + ", \"y\": " + SporeLayoutVectorsScenarios.hex(y) + ", \"w\": " + SporeLayoutVectorsScenarios.hex(w) + ", \"h\": " + SporeLayoutVectorsScenarios.hex(h) + "}";
    }

    static String box4(ElkRectangle r) {
        return "[" + SporeLayoutVectorsScenarios.hex(r.x) + ", " + SporeLayoutVectorsScenarios.hex(r.y) + ", " + SporeLayoutVectorsScenarios.hex(r.width) + ", " + SporeLayoutVectorsScenarios.hex(r.height) + "]";
    }

    static String point(double x, double y) {
        return "[" + SporeLayoutVectorsScenarios.hex(x) + ", " + SporeLayoutVectorsScenarios.hex(y) + "]";
    }

    static String point(KVector v) {
        return point(v.x, v.y);
    }

    static String margin(ElkMargin m) {
        return "[" + SporeLayoutVectorsScenarios.hex(m.top) + ", " + SporeLayoutVectorsScenarios.hex(m.right) + ", " + SporeLayoutVectorsScenarios.hex(m.bottom) + ", " + SporeLayoutVectorsScenarios.hex(m.left) + "]";
    }

    static String list(Collection<String> items) {
        return "[" + String.join(", ", items) + "]";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Coverage and requirements

    static final Map<String, Map<String, int[]>> COVERAGE = new TreeMap<>();

    static void countCoverage(String group, String alg, ElkNode g) {
        String a = algShort(alg) + ":";
        cover(a + "underlyingLayoutAlgorithm", g.hasProperty(SporeCompactionOptions.UNDERLYING_LAYOUT_ALGORITHM)
                ? g.getProperty(SporeCompactionOptions.UNDERLYING_LAYOUT_ALGORITHM) : "default", group);
        cover(a + "padding", g.hasProperty(CoreOptions.PADDING) ? "explicit" : "default", group);
        cover(a + "spacing.nodeNode", valueOf(g, SporeCompactionOptions.SPACING_NODE_NODE), group);
        cover(a + "structure.structureExtractionStrategy", valueOf(g, SporeCompactionOptions.STRUCTURE_STRUCTURE_EXTRACTION_STRATEGY),
                group);
        cover(a + "debugMode", valueOf(g, CoreOptions.DEBUG_MODE), group);
        boolean margins = false, decorated = false;
        for (ElkNode c : g.getChildren()) {
            margins |= c.hasProperty(CoreOptions.MARGINS);
            decorated |= !c.getLabels().isEmpty() || !c.getPorts().isEmpty();
        }
        cover(a + "margins", margins ? "explicit" : "default", group);
        cover(a + "nodeDecorations", decorated ? "labels/ports" : "none", group);
        if (alg.equals(OVERLAP)) {
            cover(a + "overlapRemoval.maxIterations", valueOf(g, SporeOverlapRemovalOptions.OVERLAP_REMOVAL_MAX_ITERATIONS), group);
            cover(a + "overlapRemoval.runScanline", valueOf(g, SporeOverlapRemovalOptions.OVERLAP_REMOVAL_RUN_SCANLINE), group);
            return;
        }
        cover(a + "processingOrder.treeConstruction", valueOf(g, SporeCompactionOptions.PROCESSING_ORDER_TREE_CONSTRUCTION), group);
        cover(a + "processingOrder.spanningTreeCostFunction",
                valueOf(g, SporeCompactionOptions.PROCESSING_ORDER_SPANNING_TREE_COST_FUNCTION), group);
        cover(a + "processingOrder.preferredRoot", g.hasProperty(SporeCompactionOptions.PROCESSING_ORDER_PREFERRED_ROOT)
                ? "set" : "default", group);
        cover(a + "processingOrder.rootSelection", valueOf(g, SporeCompactionOptions.PROCESSING_ORDER_ROOT_SELECTION), group);
        cover(a + "compaction.compactionStrategy", valueOf(g, SporeCompactionOptions.COMPACTION_COMPACTION_STRATEGY), group);
        cover(a + "compaction.orthogonal", valueOf(g, SporeCompactionOptions.COMPACTION_ORTHOGONAL), group);
    }

    static String valueOf(ElkNode g, IProperty<?> p) {
        return g.hasProperty(p) ? String.valueOf(g.getProperty(p)) : "default";
    }

    static void cover(String option, String value, String group) {
        int[] c = COVERAGE.computeIfAbsent(option, k -> new TreeMap<>()).computeIfAbsent(value, k -> new int[GROUPS.size()]);
        c[GROUPS.indexOf(group)]++;
    }

    static String coverageJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Map<String, int[]>> e : COVERAGE.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append(SporeLayoutVectorsScenarios.q(e.getKey())).append(": {");
            int j = 0;
            for (Map.Entry<String, int[]> v : e.getValue().entrySet()) {
                sb.append(j++ == 0 ? "" : ", ").append(SporeLayoutVectorsScenarios.q(v.getKey())).append(": {");
                for (int g = 0; g < GROUPS.size(); g++) {
                    sb.append(g == 0 ? "" : ", ").append(SporeLayoutVectorsScenarios.q(GROUPS.get(g))).append(": ").append(v.getValue()[g]);
                }
                sb.append('}');
            }
            sb.append('}');
        }
        return sb.append('}').toString();
    }

    /** PK2 values every algorithm must exercise in a full row ("<alg>:<option>=<value>"). */
    static final List<String> REQUIRED_FULL = List.of(
            "overlap:underlyingLayoutAlgorithm=default", "overlap:underlyingLayoutAlgorithm=force",
            "overlap:underlyingLayoutAlgorithm=layered", "overlap:padding=explicit", "overlap:spacing.nodeNode=20.0",
            "overlap:structure.structureExtractionStrategy=DELAUNAY_TRIANGULATION", "overlap:debugMode=true",
            "overlap:overlapRemoval.maxIterations=1", "overlap:overlapRemoval.runScanline=false",
            "overlap:overlapRemoval.runScanline=true", "overlap:margins=explicit", "overlap:nodeDecorations=labels/ports",
            "compaction:underlyingLayoutAlgorithm=default", "compaction:underlyingLayoutAlgorithm=force",
            "compaction:underlyingLayoutAlgorithm=layered", "compaction:padding=explicit", "compaction:spacing.nodeNode=20.0",
            "compaction:structure.structureExtractionStrategy=DELAUNAY_TRIANGULATION", "compaction:debugMode=true",
            "compaction:margins=explicit", "compaction:nodeDecorations=labels/ports",
            "compaction:processingOrder.treeConstruction=MINIMUM_SPANNING_TREE",
            "compaction:processingOrder.treeConstruction=MAXIMUM_SPANNING_TREE",
            "compaction:processingOrder.spanningTreeCostFunction=CENTER_DISTANCE",
            "compaction:processingOrder.spanningTreeCostFunction=CIRCLE_UNDERLAP",
            "compaction:processingOrder.spanningTreeCostFunction=RECTANGLE_UNDERLAP",
            "compaction:processingOrder.spanningTreeCostFunction=INVERTED_OVERLAP",
            "compaction:processingOrder.spanningTreeCostFunction=MINIMUM_ROOT_DISTANCE",
            "compaction:processingOrder.preferredRoot=set", "compaction:processingOrder.rootSelection=FIXED",
            "compaction:processingOrder.rootSelection=CENTER_NODE", "compaction:compaction.compactionStrategy=DEPTH_FIRST",
            "compaction:compaction.orthogonal=true", "compaction:compaction.orthogonal=false");

    static void checkRequirements(List<Row> rows) {
        for (String req : REQUIRED_FULL) {
            String option = req.substring(0, req.indexOf('=')), value = req.substring(req.indexOf('=') + 1);
            int[] c = COVERAGE.getOrDefault(option, Map.of()).get(value);
            if (c == null || c[GROUPS.indexOf(FULL)] == 0) {
                throw new SporeLayoutVectors.Bug("no full row exercises " + req);
            }
        }
        long os = rows.stream().filter(r -> r.group().equals(MINST) && r.orderSensitive()).count();
        long osOverlapScan = rows.stream().filter(r -> r.group().equals(MINST) && r.orderSensitive() && r.alg().equals(OVERLAP)
                && r.json().contains("\"scanline\": true") && !r.id().endsWith("/i0")).count();
        long osCompaction = rows.stream().filter(r -> r.group().equals(MINST) && r.orderSensitive() && r.alg().equals(COMPACTION)).count();
        if (os < 10 || osOverlapScan == 0 || osCompaction == 0) {
            throw new SporeLayoutVectors.Bug("minst: " + os + " orderSensitive rows (" + osOverlapScan + " overlap scanline at iteration >= 1, "
                    + osCompaction + " compaction); need >= 10 covering both algorithms and the scanline path");
        }
    }

    static String tieSummary(List<Row> rows) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (String g : GROUPS) {
            for (String alg : List.of(OVERLAP, COMPACTION)) {
                List<Row> rs = rows.stream().filter(r -> r.group().equals(g) && r.alg().equals(alg)).toList();
                sb.append(i++ == 0 ? "" : ", ").append(SporeLayoutVectorsScenarios.q(g + "/" + algShort(alg))).append(": {\"rows\": ").append(rs.size())
                        .append(", \"orderSensitive\": ").append(rs.stream().filter(Row::orderSensitive).count())
                        .append(", \"treeified\": ").append(rs.stream().filter(Row::treeified).count()).append('}');
            }
        }
        return sb.append('}').toString();
    }
}
