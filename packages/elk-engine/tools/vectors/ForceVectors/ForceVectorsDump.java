// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 4 of the recorder tools/vectors/ForceVectors.java (issue #143):
// the FGraph and ELK dumps, the coverage counters, the graph walkers and the factors.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.eclipse.elk.alg.force.graph.FBendpoint;
import org.eclipse.elk.alg.force.graph.FEdge;
import org.eclipse.elk.alg.force.graph.FGraph;
import org.eclipse.elk.alg.force.graph.FLabel;
import org.eclipse.elk.alg.force.graph.FNode;
import org.eclipse.elk.alg.force.model.AbstractForceModel;
import org.eclipse.elk.alg.force.options.ForceModelStrategy;
import org.eclipse.elk.alg.force.options.ForceOptions;
import org.eclipse.elk.alg.force.options.InternalProperties;
import org.eclipse.elk.alg.force.options.StressOptions;
import org.eclipse.elk.alg.force.stress.StressMajorization;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkBendPoint;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.properties.MapPropertyHolder;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class ForceVectorsDump extends ForceVectorsRun {

    // ------------------------------------------------------------------------------------------------------------
    // FGraph dumps

    static String nameOf(MapPropertyHolder p) {
        Object o = p.getProperty(InternalProperties.ORIGIN);
        return o instanceof ElkGraphElement e ? id(e) : "";
    }

    static String vec(KVector v) {
        return "[" + ForceVectorsShapes.hex(v.x) + ", " + ForceVectorsShapes.hex(v.y) + "]";
    }

    static String peek(Random r) throws RuntimeException {
        if (r == null) {
            return "null";
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(r);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                return "\"" + String.format("%016x", ((Random) in.readObject()).nextLong()) + "\"";
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new ForceVectors.Bug("cannot copy the random generator: " + e);
        }
    }

    static String fdump(FGraph g, boolean stress) {
        StringBuilder sb = new StringBuilder("{\"props\": ").append(propsDump(g, stress)).append(", \"nodes\": [");
        int i = 0;
        for (FNode n : g.getNodes()) {
            sb.append(i++ == 0 ? "" : ", ").append("{\"id\": ").append(n.id).append(", \"name\": ").append(ForceVectorsShapes.q(nameOf(n)))
                    .append(", \"label\": ").append(ForceVectorsShapes.q(n.getLabel())).append(", \"pos\": ").append(vec(n.getPosition()))
                    .append(", \"disp\": ").append(vec(n.getDisplacement())).append(", \"size\": ").append(vec(n.getSize()))
                    .append(", \"prio\": ").append(n.getProperty(ForceOptions.PRIORITY));
            if (stress) {
                sb.append(", \"fixed\": ").append(n.getProperty(StressOptions.FIXED));
            }
            sb.append('}');
        }
        sb.append("], \"edges\": [");
        i = 0;
        for (FEdge e : g.getEdges()) {
            sb.append(i++ == 0 ? "" : ", ").append(edgeDump(e, stress));
        }
        sb.append("], \"labels\": [");
        i = 0;
        for (FLabel l : g.getLabels()) {
            sb.append(i++ == 0 ? "" : ", ").append("{\"name\": ").append(ForceVectorsShapes.q(nameOf(l))).append(", \"text\": ").append(ForceVectorsShapes.q(l.getText()))
                    .append(", \"edge\": ").append(ForceVectorsShapes.q(nameOf(l.getEdge()))).append(", \"pos\": ").append(vec(l.getPosition()))
                    .append(", \"disp\": ").append(vec(l.getDisplacement())).append(", \"size\": ").append(vec(l.getSize()))
                    .append(", \"inline\": ").append(l.getProperty(ForceOptions.EDGE_LABELS_INLINE)).append(", \"prio\": ")
                    .append(l.getProperty(ForceOptions.PRIORITY)).append('}');
        }
        sb.append("], \"bends\": [");
        i = 0;
        for (FBendpoint b : g.getBendpoints()) {
            sb.append(i++ == 0 ? "" : ", ").append("{\"edge\": ").append(ForceVectorsShapes.q(nameOf(b.getEdge()))).append(", \"index\": ")
                    .append(b.getEdge().getBendpoints().indexOf(b)).append(", \"pos\": ").append(vec(b.getPosition()))
                    .append(", \"disp\": ").append(vec(b.getDisplacement())).append(", \"size\": ").append(vec(b.getSize()))
                    .append(", \"prio\": ").append(b.getProperty(ForceOptions.PRIORITY)).append('}');
        }
        sb.append("], \"adjacency\": ").append(adjacencyDump((int[][]) field(g, "adjacency"))).append('}');
        return sb.toString();
    }

    static String edgeDump(FEdge e, boolean stress) {
        StringBuilder sb = new StringBuilder("{\"name\": ").append(ForceVectorsShapes.q(nameOf(e))).append(", \"src\": ")
                .append(ForceVectorsShapes.q(nameOf(e.getSource()))).append(", \"tgt\": ").append(ForceVectorsShapes.q(nameOf(e.getTarget()))).append(", \"srcId\": ")
                .append(e.getSource().id).append(", \"tgtId\": ").append(e.getTarget().id).append(", \"prio\": ")
                .append(e.getProperty(ForceOptions.PRIORITY)).append(", \"power\": ")
                .append(e.getProperty(ForceOptions.REPULSIVE_POWER)).append(", \"labelSpacing\": ")
                .append(ForceVectorsShapes.hex(e.getProperty(ForceOptions.SPACING_EDGE_LABEL))).append(", \"sp\": ").append(vec(e.getSourcePoint()))
                .append(", \"tp\": ").append(vec(e.getTargetPoint())).append(", \"bends\": [");
        int i = 0;
        for (FBendpoint b : e.getBendpoints()) {
            sb.append(i++ == 0 ? "" : ", ").append(vec(b.getPosition()));
        }
        sb.append(']');
        if (stress) {
            sb.append(", \"del\": ").append(e.hasProperty(StressOptions.DESIRED_EDGE_LENGTH)
                    ? ForceVectorsShapes.hex(e.getProperty(StressOptions.DESIRED_EDGE_LENGTH)) : "null");
        }
        return sb.append('}').toString();
    }

    static String adjacencyDump(int[][] a) {
        if (a == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            sb.append(i == 0 ? "" : ", ").append(Arrays.toString(a[i]).replace(" ", ""));
        }
        return sb.append(']').toString();
    }

    static String propsDump(FGraph g, boolean stress) {
        KVector ul = g.getProperty(InternalProperties.BB_UPLEFT), lr = g.getProperty(InternalProperties.BB_LOWRIGHT);
        ElkPadding p = g.getAllProperties().get(ForceOptions.PADDING) != null
                ? (ElkPadding) g.getAllProperties().get(ForceOptions.PADDING) : ForceOptions.PADDING.getDefault();
        Integer seed = g.getProperty(ForceOptions.RANDOM_SEED);
        StringBuilder sb = new StringBuilder("{\"model\": ").append(ForceVectorsShapes.q(g.getProperty(ForceOptions.MODEL).name()))
                .append(", \"iterations\": ").append(g.getProperty(ForceOptions.ITERATIONS)).append(", \"temperature\": ")
                .append(ForceVectorsShapes.hex(g.getProperty(ForceOptions.TEMPERATURE))).append(", \"repulsion\": ")
                .append(ForceVectorsShapes.hex(g.getProperty(ForceOptions.REPULSION))).append(", \"spacing\": ")
                .append(ForceVectorsShapes.hex(g.getProperty(ForceOptions.SPACING_NODE_NODE))).append(", \"aspectRatio\": ")
                .append(ForceVectorsShapes.hex(g.getProperty(ForceOptions.ASPECT_RATIO))).append(", \"randomSeed\": ").append(seed)
                .append(", \"separate\": ").append(g.getProperty(ForceOptions.SEPARATE_CONNECTED_COMPONENTS))
                .append(", \"interactive\": ").append(g.getProperty(ForceOptions.INTERACTIVE)).append(", \"prio\": ")
                .append(g.getProperty(ForceOptions.PRIORITY)).append(", \"padding\": ").append(padding(p))
                .append(", \"bbUpLeft\": ").append(ul == null ? "null" : vec(ul)).append(", \"bbLowRight\": ")
                .append(lr == null ? "null" : vec(lr)).append(", \"randomPeek\": ")
                .append(peek(g.getProperty(InternalProperties.RANDOM)));
        if (stress) {
            sb.append(", \"dimension\": ").append(ForceVectorsShapes.q(g.getProperty(StressOptions.DIMENSION).name())).append(", \"iterationLimit\": ")
                    .append(g.getProperty(StressOptions.ITERATION_LIMIT)).append(", \"epsilon\": ")
                    .append(ForceVectorsShapes.hex(g.getProperty(StressOptions.EPSILON))).append(", \"desiredEdgeLength\": ")
                    .append(ForceVectorsShapes.hex(g.getProperty(StressOptions.DESIRED_EDGE_LENGTH)));
        }
        return sb.append('}').toString();
    }

    /** Every instance field of the concrete model plus dispBound of AbstractForceModel. */
    static String modelDump(AbstractForceModel model) {
        TreeMap<String, String> values = new TreeMap<>();
        values.put("dispBound", ForceVectorsShapes.hex((Double) field(model, "dispBound")));
        for (Field f : model.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            Object v = field(model, f.getName());
            values.put(f.getName(), v instanceof Double d ? ForceVectorsShapes.hex(d) : String.valueOf(v));
        }
        StringBuilder sb = new StringBuilder("{\"class\": ").append(ForceVectorsShapes.q(model.getClass().getSimpleName()));
        values.forEach((k, v) -> sb.append(", \"").append(k).append("\": ").append(v));
        return sb.append('}').toString();
    }

    static String stressDump(StressMajorization m, boolean matrices) {
        StringBuilder sb = new StringBuilder("{\"dim\": ").append(ForceVectorsShapes.q(((Enum<?>) field(m, "dim")).name()))
                .append(", \"iterationLimit\": ").append(field(m, "iterationLimit")).append(", \"epsilon\": ")
                .append(ForceVectorsShapes.hex((Double) field(m, "epsilon"))).append(", \"desiredEdgeLength\": ")
                .append(ForceVectorsShapes.hex((Double) field(m, "desiredEdgeLength")));
        if (matrices) {
            sb.append(", \"apsp\": ").append(matrix((double[][]) field(m, "apsp"))).append(", \"w\": ")
                    .append(matrix((double[][]) field(m, "w")));
        }
        return sb.append('}').toString();
    }

    static String matrix(double[][] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            sb.append(i == 0 ? "" : ", ").append('[');
            for (int j = 0; j < a[i].length; j++) {
                sb.append(j == 0 ? "" : ", ").append(ForceVectorsShapes.hex(a[i][j]));
            }
            sb.append(']');
        }
        return sb.append(']').toString();
    }

    // ------------------------------------------------------------------------------------------------------------
    // ELK graph dump

    static String elkDump(ElkNode root) {
        List<String> nodes = new ArrayList<>(), ports = new ArrayList<>(), labels = new ArrayList<>(), edges = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String g = "{\"id\": " + ForceVectorsShapes.q(unique(seen, id(root))) + ", \"x\": " + ForceVectorsShapes.hex(root.getX()) + ", \"y\": " + ForceVectorsShapes.hex(root.getY())
                + ", \"w\": " + ForceVectorsShapes.hex(root.getWidth()) + ", \"h\": " + ForceVectorsShapes.hex(root.getHeight()) + ", \"padding\": "
                + padding(effective(root, CoreOptions.PADDING)) + ", \"childArea\": " + childArea(root) + "}";
        visit(root, seen, nodes, ports, labels, edges);
        return "{\"graph\": " + g + ", \"nodes\": [" + String.join(", ", nodes) + "], \"ports\": [" + String.join(", ", ports)
                + "], \"labels\": [" + String.join(", ", labels) + "], \"edges\": [" + String.join(", ", edges) + "]}";
    }

        /** The value of a property with a mutable default WITHOUT storing the default in the element. ElkGraphElement.getProperty
     * stores a copy of a cloneable default (ElkPadding, ElkMargin) the first time it is read, so a dump that read the root's
     * padding in the middle of a run changed what the importer read later (padding 12 instead of ForceOptions' 50). The dump is
     * therefore an observer that must not write: explicit value if set, else the property's default. */
    @SuppressWarnings("unchecked")
    static <T> T effective(ElkNode n, org.eclipse.elk.graph.properties.IProperty<T> p) {
        Object v = n.getAllProperties().get(p);
        return v != null ? (T) v : p.getDefault();
    }

    static String childArea(ElkNode n) {
        Double w = n.getProperty(CoreOptions.CHILD_AREA_WIDTH), h = n.getProperty(CoreOptions.CHILD_AREA_HEIGHT);
        return w == null || h == null ? "null" : "[" + ForceVectorsShapes.hex(w) + ", " + ForceVectorsShapes.hex(h) + "]";
    }

    static String unique(Set<String> seen, String id) {
        if (!seen.add(id)) {
            throw new ForceVectors.Bug("duplicate element id " + id);
        }
        return id;
    }

    static void visit(ElkNode parent, Set<String> seen, List<String> nodes, List<String> ports, List<String> labels,
            List<String> edges) {
        for (ElkNode n : parent.getChildren()) {
            String id = unique(seen, id(n));
            nodes.add("{\"id\": " + ForceVectorsShapes.q(id) + ", \"x\": " + ForceVectorsShapes.hex(n.getX()) + ", \"y\": " + ForceVectorsShapes.hex(n.getY()) + ", \"w\": "
                    + ForceVectorsShapes.hex(n.getWidth()) + ", \"h\": " + ForceVectorsShapes.hex(n.getHeight()) + ", \"margins\": "
                    + margin(effective(n, CoreOptions.MARGINS)) + ", \"padding\": " + padding(effective(n, CoreOptions.PADDING))
                    + (n.getChildren().isEmpty() ? "" : ", \"childArea\": " + childArea(n)) + "}");
            labels(n.getLabels(), seen, labels);
            for (ElkPort p : n.getPorts()) {
                String pid = unique(seen, id(p));
                ports.add(box(pid, p.getX(), p.getY(), p.getWidth(), p.getHeight()));
                labels(p.getLabels(), seen, labels);
            }
            visit(n, seen, nodes, ports, labels, edges);
        }
        for (ElkEdge e : parent.getContainedEdges()) {
            String id = unique(seen, id(e));
            StringBuilder sb = new StringBuilder("{\"id\": " + ForceVectorsShapes.q(id) + ", \"sections\": [");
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
            labels(e.getLabels(), seen, labels);
        }
    }

    static void labels(List<ElkLabel> ls, Set<String> seen, List<String> out) {
        for (ElkLabel l : ls) {
            String id = unique(seen, id(l));
            out.add(box(id, l.getX(), l.getY(), l.getWidth(), l.getHeight()));
            labels(l.getLabels(), seen, out);
        }
    }

    static String id(ElkGraphElement e) {
        String id = e.getIdentifier();
        if (id == null || id.isEmpty()) {
            throw new ForceVectors.Bug("element without identifier: " + e);
        }
        return id;
    }

    static String box(String id, double x, double y, double w, double h) {
        return "{\"id\": " + ForceVectorsShapes.q(id) + ", \"x\": " + ForceVectorsShapes.hex(x) + ", \"y\": " + ForceVectorsShapes.hex(y) + ", \"w\": " + ForceVectorsShapes.hex(w) + ", \"h\": " + ForceVectorsShapes.hex(h) + "}";
    }

    static String point(double x, double y) {
        return "[" + ForceVectorsShapes.hex(x) + ", " + ForceVectorsShapes.hex(y) + "]";
    }

    static String margin(ElkMargin m) {
        return "[" + ForceVectorsShapes.hex(m.top) + ", " + ForceVectorsShapes.hex(m.right) + ", " + ForceVectorsShapes.hex(m.bottom) + ", " + ForceVectorsShapes.hex(m.left) + "]";
    }

    static String padding(ElkPadding p) {
        return "[" + ForceVectorsShapes.hex(p.top) + ", " + ForceVectorsShapes.hex(p.right) + ", " + ForceVectorsShapes.hex(p.bottom) + ", " + ForceVectorsShapes.hex(p.left) + "]";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Coverage

    static void countCoverage(Kind kind, String group, ElkNode g) {
        List<ElkNode> parents = parents(g);
        if (kind == Kind.FORCE) {
            cover("model", g.getProperty(ForceOptions.MODEL).name(), group);
            cover("iterations", String.valueOf(g.getProperty(ForceOptions.ITERATIONS)), group);
            cover("temperature", String.valueOf(g.getProperty(ForceOptions.TEMPERATURE)), group);
            cover("repulsion", String.valueOf(g.getProperty(ForceOptions.REPULSION)), group);
            cover("spacingNodeNode", String.valueOf(g.getProperty(ForceOptions.SPACING_NODE_NODE)), group);
            cover("aspectRatio", String.valueOf(g.getProperty(ForceOptions.ASPECT_RATIO)), group);
            cover("randomSeed", String.valueOf(g.getProperty(ForceOptions.RANDOM_SEED)), group);
            cover("separateConnectedComponents", String.valueOf(g.getProperty(ForceOptions.SEPARATE_CONNECTED_COMPONENTS)), group);
            cover("padding", g.hasProperty(ForceOptions.PADDING) ? "explicit" : "default", group);
            cover("interactive", String.valueOf(g.getProperty(ForceOptions.INTERACTIVE)), group);
            cover("fixedGraphSize", String.valueOf(g.getProperty(ForceOptions.NODE_SIZE_FIXED_GRAPH_SIZE)), group);
            cover("omitNodeMicroLayout", String.valueOf(g.getProperty(ForceOptions.OMIT_NODE_MICRO_LAYOUT)), group);
            int power = 0;
            for (ElkEdge e : allEdges(g)) {
                power = Math.max(power, e.getProperty(ForceOptions.REPULSIVE_POWER));
            }
            cover("repulsivePowerMax", String.valueOf(power), group);
            cover("priorityNodes", allNodes(g).stream().anyMatch(n -> n.hasProperty(ForceOptions.PRIORITY)) ? "set" : "unset", group);
            cover("priorityEdges", allEdges(g).stream().anyMatch(e -> e.hasProperty(ForceOptions.PRIORITY)) ? "set" : "unset", group);
            cover("priorityLabels", allLabels(g).stream().anyMatch(l -> l.hasProperty(ForceOptions.PRIORITY)) ? "set" : "unset",
                    group);
            cover("spacingEdgeLabel", allEdges(g).stream().anyMatch(e -> e.hasProperty(ForceOptions.SPACING_EDGE_LABEL)) ? "set"
                    : "unset", group);
            cover("edgeLabelsInline", labelInline(g), group);
            cover("hierarchyParents", String.valueOf(parents.size()), group);
        } else {
            cover("interactive", String.valueOf(g.getProperty(StressOptions.INTERACTIVE)), group);
            cover("omitNodeMicroLayout", String.valueOf(g.getProperty(StressOptions.OMIT_NODE_MICRO_LAYOUT)), group);
            cover("fixed", allNodes(g).stream().anyMatch(n -> n.getProperty(StressOptions.FIXED)) ? "some" : "none", group);
            cover("desiredEdgeLengthRoot", g.hasProperty(StressOptions.DESIRED_EDGE_LENGTH)
                    ? String.valueOf(g.getProperty(StressOptions.DESIRED_EDGE_LENGTH)) : "default", group);
            cover("desiredEdgeLengthEdges", allEdges(g).stream().anyMatch(e -> e.hasProperty(StressOptions.DESIRED_EDGE_LENGTH))
                    ? "set" : "unset", group);
            cover("dimension", g.getProperty(StressOptions.DIMENSION).name(), group);
            cover("epsilon", String.valueOf(g.getProperty(StressOptions.EPSILON)), group);
            cover("iterationLimit", String.valueOf(g.getProperty(StressOptions.ITERATION_LIMIT)), group);
            cover("edgeLabelsInline", labelInline(g), group);
            cover("forceModel", g.getProperty(ForceOptions.MODEL).name(), group);
        }
    }

    static String labelInline(ElkNode g) {
        List<ElkLabel> ls = allLabels(g);
        if (ls.isEmpty()) {
            return "no labels";
        }
        boolean any = ls.stream().anyMatch(l -> l.hasProperty(ForceOptions.EDGE_LABELS_INLINE));
        return any ? String.valueOf(ls.get(0).getProperty(ForceOptions.EDGE_LABELS_INLINE)) : "unset";
    }

    static void cover(String option, String value, String group) {
        int[] c = COVERAGE.computeIfAbsent(option, k -> new TreeMap<>()).computeIfAbsent(value, k -> new int[4]);
        c[List.of(FULL, STOPS, THROWS, LOG).indexOf(group)]++;
    }

    /** Counts the stop names of one stops row (the names inside "steps": [...]). */
    static void countStops(String json) {
        int a = json.indexOf("\"steps\": [") + "\"steps\": [".length();
        for (String s : json.substring(a, json.indexOf(']', a)).split(", ")) {
            STOP_COVERAGE.computeIfAbsent(s.replace("\"", ""), k -> new int[1])[0]++;
        }
    }

    static String coverageJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Map<String, int[]>> e : COVERAGE.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": {");
            int j = 0;
            for (Map.Entry<String, int[]> v : e.getValue().entrySet()) {
                int[] c = v.getValue();
                sb.append(j++ == 0 ? "" : ", ").append('"').append(v.getKey()).append("\": {\"full\": ").append(c[0])
                        .append(", \"stops\": ").append(c[1]).append(", \"throws\": ").append(c[2]).append('}');
            }
            sb.append('}');
        }
        return sb.append('}').toString();
    }

    static String stopCoverageJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, int[]> e : STOP_COVERAGE.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue()[0]);
        }
        return sb.append('}').toString();
    }

    static String branchJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Integer> e : BRANCHES.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        return sb.append('}').toString();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Graph traversal helpers

    static List<ElkNode> parents(ElkNode root) {
        List<ElkNode> out = new ArrayList<>(List.of(root));
        for (ElkNode n : allNodes(root)) {
            if (!n.getChildren().isEmpty()) {
                out.add(n);
            }
        }
        return out;
    }

    static List<ElkNode> allNodes(ElkNode root) {
        List<ElkNode> out = new ArrayList<>();
        for (ElkNode c : root.getChildren()) {
            out.add(c);
            out.addAll(allNodes(c));
        }
        return out;
    }

    static List<ElkEdge> allEdges(ElkNode root) {
        List<ElkEdge> out = new ArrayList<>(root.getContainedEdges());
        for (ElkNode c : root.getChildren()) {
            out.addAll(allEdges(c));
        }
        return out;
    }

    static List<ElkLabel> allLabels(ElkNode root) {
        List<ElkLabel> out = new ArrayList<>();
        collectLabels(root, out);
        return out;
    }

    static void collectLabels(ElkNode node, List<ElkLabel> out) {
        out.addAll(node.getLabels());
        for (ElkPort p : node.getPorts()) {
            out.addAll(p.getLabels());
        }
        for (ElkEdge e : node.getContainedEdges()) {
            out.addAll(e.getLabels());
        }
        for (ElkNode c : node.getChildren()) {
            collectLabels(c, out);
        }
    }

    static void sizeLabels(ElkNode root) {
        for (ElkLabel l : allLabels(root)) {
            String text = l.getText();
            if (text != null && !text.isEmpty() && l.getWidth() == 0.0 && l.getHeight() == 0.0) {
                l.setWidth(LABEL_CHAR_WIDTH * text.length());
                l.setHeight(LABEL_HEIGHT);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Factors (one at a time)

    static final Predicate<ElkNode> ALWAYS = g -> true;
    static final Predicate<ElkNode> HAS_EDGES = g -> !allEdges(g).isEmpty();
    static final Predicate<ElkNode> HAS_LABELS = g -> !allLabels(g).isEmpty() && allLabels(g).stream().anyMatch(l -> l.eContainer()
            instanceof ElkEdge);

    /** repulsivePower needs edges and no pair of antiparallel edges: their single bend points coincide at the midpoint with
     * opposite directions, avoidSamePosition (AbstractForceModel.java:187) then moves by orthU + orthV = 0 forever (the
     * triedForBendPoints flag is local to the loop pass): the oracle never returns. Observed with a jstack at that line. */
    static final Predicate<ElkNode> BENDABLE = g -> {
        Set<String> seen = new HashSet<>();
        List<ElkEdge> edges = allEdges(g);
        for (ElkEdge e : edges) {
            ElkNode a = ElkGraphUtil.connectableShapeToNode(e.getSources().get(0));
            ElkNode b = ElkGraphUtil.connectableShapeToNode(e.getTargets().get(0));
            if (a != b && seen.contains(id(b) + "\0" + id(a))) {
                return false;
            }
            seen.add(id(a) + "\0" + id(b));
        }
        return !edges.isEmpty();
    };

    static Factor f(String id, Predicate<ElkNode> applies, Consumer<ElkNode> apply) {
        return new Factor(id, applies, apply);
    }

    static void onParents(ElkNode g, Consumer<ElkNode> c) {
        parents(g).forEach(c);
    }

    static void eades(ElkNode g) {
        onParents(g, p -> p.setProperty(ForceOptions.MODEL, ForceModelStrategy.EADES));
    }

    static List<Factor> forceFactors() {
        List<Factor> l = new ArrayList<>();
        l.add(f("default", ALWAYS, g -> { }));
        l.add(f("modelEades", ALWAYS, ForceVectors::eades));
        l.add(f("modelFR", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.MODEL, ForceModelStrategy.FRUCHTERMAN_REINGOLD))));
        l.add(f("iterations10", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 10))));
        l.add(f("iterations1000", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 1000))));
        l.add(f("iterations0", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 0))));
        l.add(f("eadesIterations10", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 10));
        }));
        l.add(f("eadesIterations1000", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 1000));
        }));
        l.add(f("eadesIterations0", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.ITERATIONS, 0));
        }));
        l.add(f("temperature0_01", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.TEMPERATURE, 0.01))));
        l.add(f("temperature0", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.TEMPERATURE, 0.0))));
        l.add(f("eadesRepulsion20", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.REPULSION, 20.0));
        }));
        l.add(f("repulsivePower1", BENDABLE, g -> allEdges(g).forEach(e -> e.setProperty(ForceOptions.REPULSIVE_POWER, 1))));
        l.add(f("repulsivePower3", BENDABLE, g -> allEdges(g).forEach(e -> e.setProperty(ForceOptions.REPULSIVE_POWER, 3))));
        l.add(f("eadesRepulsivePower2", BENDABLE, g -> {
            eades(g);
            allEdges(g).forEach(e -> e.setProperty(ForceOptions.REPULSIVE_POWER, 2));
        }));
        l.add(f("spacing0", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.SPACING_NODE_NODE, 0.0))));
        l.add(f("spacing30", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.SPACING_NODE_NODE, 30.0))));
        l.add(f("eadesSpacing0", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.SPACING_NODE_NODE, 0.0));
        }));
        l.add(f("eadesSpacing30", ALWAYS, g -> {
            eades(g);
            onParents(g, p -> p.setProperty(ForceOptions.SPACING_NODE_NODE, 30.0));
        }));
        l.add(f("aspectRatio0_5", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.ASPECT_RATIO, 0.5))));
        l.add(f("aspectRatio3", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.ASPECT_RATIO, 3.0))));
        l.add(f("randomSeed42", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.RANDOM_SEED, 42))));
        l.add(f("randomSeedNeg17", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.RANDOM_SEED, -17))));
        l.add(f("separateFalse", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.SEPARATE_CONNECTED_COMPONENTS, false))));
        l.add(f("padding", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.PADDING, new ElkPadding(2, 7, 11, 13)))));
        l.add(f("interactive", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.INTERACTIVE, true))));
        l.add(f("fixedGraphSize", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.NODE_SIZE_FIXED_GRAPH_SIZE, true))));
        l.add(f("omitMicro", ALWAYS, g -> onParents(g, p -> p.setProperty(ForceOptions.OMIT_NODE_MICRO_LAYOUT, true))));
        l.add(f("edgeLabelsInline", HAS_LABELS, g -> allLabels(g).forEach(x -> x.setProperty(ForceOptions.EDGE_LABELS_INLINE, true))));
        l.add(f("eadesEdgeLabelsInline", HAS_LABELS, g -> {
            eades(g);
            allLabels(g).forEach(x -> x.setProperty(ForceOptions.EDGE_LABELS_INLINE, true));
        }));
        l.add(f("spacingEdgeLabel12", HAS_LABELS, g -> allEdges(g).forEach(e -> e.setProperty(ForceOptions.SPACING_EDGE_LABEL, 12.0))));
        l.add(f("priorityNodes", ALWAYS, g -> {
            int i = 0;
            for (ElkNode n : allNodes(g)) {
                n.setProperty(ForceOptions.PRIORITY, 1 + (i++ % 3));
            }
        }));
        l.add(f("priorityEdges", HAS_EDGES, g -> {
            int i = 0;
            for (ElkEdge e : allEdges(g)) {
                e.setProperty(ForceOptions.PRIORITY, 1 + 2 * (i++ % 2));
            }
        }));
        l.add(f("priorityLabels", HAS_LABELS, g -> {
            int i = 0;
            for (ElkLabel x : allLabels(g)) {
                x.setProperty(ForceOptions.PRIORITY, 1 + (i++ % 3));
            }
        }));
        return l;
    }

    static List<Factor> stressFactors() {
        List<Factor> l = new ArrayList<>();
        l.add(f("default", ALWAYS, g -> { }));
        l.add(f("interactive", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.INTERACTIVE, true))));
        l.add(f("fixedSome", ALWAYS, g -> fixedSome(g)));
        l.add(f("interactiveFixedSome", ALWAYS, g -> {
            onParents(g, p -> p.setProperty(StressOptions.INTERACTIVE, true));
            fixedSome(g);
        }));
        l.add(f("desiredEdgeLengthRoot", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.DESIRED_EDGE_LENGTH, 40.0))));
        l.add(f("desiredEdgeLengthEdges", HAS_EDGES, g -> {
            int i = 0;
            for (ElkEdge e : allEdges(g)) {
                e.setProperty(StressOptions.DESIRED_EDGE_LENGTH, 30.0 + (i++ * 7) % 50);
            }
        }));
        l.add(f("desiredEdgeLengthMixed", HAS_EDGES, g -> {
            onParents(g, p -> p.setProperty(StressOptions.DESIRED_EDGE_LENGTH, 40.0));
            int i = 0;
            for (ElkEdge e : allEdges(g)) {
                if (i++ % 2 == 0) {
                    e.setProperty(StressOptions.DESIRED_EDGE_LENGTH, 150.0);
                }
            }
        }));
        l.add(f("dimensionX", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.DIMENSION, StressMajorization.Dimension.X))));
        l.add(f("dimensionY", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.DIMENSION, StressMajorization.Dimension.Y))));
        l.add(f("dimensionXY", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.DIMENSION, StressMajorization.Dimension.XY))));
        l.add(f("interactiveDimensionX", ALWAYS, g -> {
            onParents(g, p -> p.setProperty(StressOptions.INTERACTIVE, true));
            onParents(g, p -> p.setProperty(StressOptions.DIMENSION, StressMajorization.Dimension.X));
        }));
        l.add(f("epsilon0_05", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.EPSILON, 0.05))));
        l.add(f("epsilon1e-5", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.EPSILON, 1e-5))));
        l.add(f("iterationLimit3", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.ITERATION_LIMIT, 3))));
        l.add(f("iterationLimit0", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.ITERATION_LIMIT, 0))));
        l.add(f("edgeLabelsInlineTrue", HAS_LABELS, g -> allLabels(g).forEach(x -> x.setProperty(StressOptions.EDGE_LABELS_INLINE, true))));
        l.add(f("edgeLabelsInlineFalse", HAS_LABELS, g -> allLabels(g).forEach(x -> x.setProperty(StressOptions.EDGE_LABELS_INLINE, false))));
        l.add(f("omitMicro", ALWAYS, g -> onParents(g, p -> p.setProperty(StressOptions.OMIT_NODE_MICRO_LAYOUT, true))));
        return l;
    }

    static void fixedSome(ElkNode g) {
        int i = 0;
        for (ElkNode n : allNodes(g)) {
            if (i++ % 2 == 0) {
                n.setProperty(StressOptions.FIXED, true);
            }
        }
    }
}
