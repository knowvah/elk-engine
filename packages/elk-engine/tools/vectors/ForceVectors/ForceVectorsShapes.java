// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 4 of the recorder tools/vectors/ForceVectors.java (issue #143):
// the shapes, the throws and log rows, and the JSON helpers.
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
import java.util.function.Supplier;
import org.eclipse.elk.alg.force.options.StressOptions;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.graph.ElkConnectableShape;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class ForceVectorsShapes extends ForceVectorsDump {

    // ------------------------------------------------------------------------------------------------------------
    // Shapes

    /** A flat graph: sizes, initial positions, edges as {source, target, sourcePort, targetPort} (port -1 = the node). */
    static final class Spec {
        int n;
        double[] w, h, x, y;
        List<int[]> edges = new ArrayList<>();
        int[] edgeLabels = new int[0];
        boolean nodeLabels, interactive;
        int ports;
    }

    static Spec spec(Random rnd, int n, boolean uniform) {
        Spec s = new Spec();
        s.n = n;
        s.w = new double[n];
        s.h = new double[n];
        s.x = new double[n];
        s.y = new double[n];
        for (int i = 0; i < n; i++) {
            s.w[i] = uniform ? 30 : WIDTHS[rnd.nextInt(WIDTHS.length)];
        }
        for (int i = 0; i < n; i++) {
            s.h[i] = uniform ? 30 : HEIGHTS[rnd.nextInt(HEIGHTS.length)];
        }
        for (int i = 0; i < n; i++) {
            s.x[i] = 1 + rnd.nextInt(200);
        }
        for (int i = 0; i < n; i++) {
            s.y[i] = 1 + rnd.nextInt(200);
        }
        return s;
    }

    static void edge(Spec s, int a, int b) {
        s.edges.add(new int[] {a, b, -1, -1});
    }

    static void path(Spec s, int from, int count) {
        for (int i = from; i + 1 < from + count; i++) {
            edge(s, i, i + 1);
        }
    }

    /** A random connected graph on the nodes from..from+count-1: a random attachment tree plus extra distinct pairs. */
    static void connected(Random rnd, Spec s, int from, int count, int extra) {
        Set<Long> used = new HashSet<>();
        for (int i = 1; i < count; i++) {
            int j = rnd.nextInt(i);
            boolean forward = rnd.nextBoolean();
            edge(s, from + (forward ? j : i), from + (forward ? i : j));
            used.add(key(Math.min(i, j), Math.max(i, j)));
        }
        for (int t = 0; t < extra && count > 2; t++) {
            int a = rnd.nextInt(count), b = rnd.nextInt(count);
            if (a != b && used.add(key(Math.min(a, b), Math.max(a, b)))) {
                edge(s, from + a, from + b);
            }
        }
    }

    static long key(int a, int b) {
        return ((long) a << 32) | b;
    }

    static ElkNode newRoot() {
        ElkNode r = ElkGraphUtil.createGraph();
        r.setIdentifier("root");
        return r;
    }

    static ElkNode newNode(ElkNode parent, String id, double w, double h, double x, double y) {
        ElkNode n = ElkGraphUtil.createNode(parent);
        n.setIdentifier(id);
        n.setDimensions(w, h);
        n.setLocation(x, y);
        return n;
    }

    static ElkEdge newEdge(ElkConnectableShape a, ElkConnectableShape b, String id) {
        ElkEdge e = ElkGraphUtil.createSimpleEdge(a, b);
        e.setIdentifier(id);
        return e;
    }

    static ElkLabel newLabel(String text, ElkGraphElement owner, String id) {
        ElkLabel l = ElkGraphUtil.createLabel(text, owner);
        l.setIdentifier(id);
        return l;
    }

    static ElkNode build(Spec s) {
        ElkNode root = newRoot();
        ElkNode[] nodes = new ElkNode[s.n];
        ElkPort[][] ports = new ElkPort[s.n][s.ports];
        PortSide[] sides = {PortSide.EAST, PortSide.WEST, PortSide.NORTH, PortSide.SOUTH};
        for (int i = 0; i < s.n; i++) {
            nodes[i] = newNode(root, "n" + i, s.w[i], s.h[i], s.x[i], s.y[i]);
            if (s.nodeLabels) {
                newLabel("Node n" + i, nodes[i], "ln" + i);
            }
            for (int j = 0; j < s.ports; j++) {
                ElkPort p = ElkGraphUtil.createPort(nodes[i]);
                p.setIdentifier("p" + i + "_" + j);
                p.setDimensions(6, 6);
                p.setProperty(CoreOptions.PORT_SIDE, sides[(i + j) % sides.length]);
                newLabel("port " + i + "." + j, p, "lp" + i + "_" + j);
                ports[i][j] = p;
            }
        }
        for (int k = 0; k < s.edges.size(); k++) {
            int[] e = s.edges.get(k);
            ElkConnectableShape a = e[2] >= 0 ? ports[e[0]][e[2]] : nodes[e[0]];
            ElkConnectableShape b = e[3] >= 0 ? ports[e[1]][e[3]] : nodes[e[1]];
            ElkEdge edge = newEdge(a, b, "e" + k);
            for (int m = 0; k < s.edgeLabels.length && m < s.edgeLabels[k]; m++) {
                newLabel(m == 0 ? "edge " + k : "second label of edge " + k, edge, "le" + k + "_" + m);
            }
        }
        if (s.interactive) {
            root.setProperty(CoreOptions.INTERACTIVE, true);
        }
        return root;
    }

    static void add(List<Shape> out, String id, Spec s, int stopsLevel) {
        out.add(new Shape(id, () -> build(s), s.n, stopsLevel));
    }

    static List<Shape> shapes(Random rnd) throws Exception {
        verifyCorpus();
        List<Shape> out = new ArrayList<>();
        add(out, "single", spec(rnd, 1, false), 1);
        Spec path5 = spec(rnd, 5, true);
        path(path5, 0, 5);
        add(out, "path5", path5, 2);
        Spec star6 = spec(rnd, 6, false);
        for (int i = 1; i < 6; i++) {
            edge(star6, 0, i);
        }
        add(out, "star6", star6, 1);
        Spec cycle6 = spec(rnd, 6, false);
        path(cycle6, 0, 6);
        edge(cycle6, 5, 0);
        add(out, "cycle6", cycle6, 1);
        Spec k5 = spec(rnd, 5, false);
        for (int a = 0; a < 5; a++) {
            for (int b = a + 1; b < 5; b++) {
                edge(k5, a, b);
            }
        }
        add(out, "k5", k5, 1);
        Spec randA = spec(rnd, 10, false);
        connected(rnd, randA, 0, 10, 6);
        add(out, "randA", randA, 2);
        Spec randB = spec(rnd, 14, false);
        connected(rnd, randB, 0, 14, 8);
        add(out, "randB", randB, 0);
        Spec randC = spec(rnd, 24, false);
        connected(rnd, randC, 0, 24, 12);
        add(out, "randC", randC, 0);
        Spec forest = spec(rnd, 11, false);
        connected(rnd, forest, 0, 4, 0);
        connected(rnd, forest, 4, 3, 0);
        connected(rnd, forest, 7, 2, 0);
        add(out, "forest", forest, 2);
        Spec mixed = spec(rnd, 13, false);
        connected(rnd, mixed, 1, 2, 0);
        connected(rnd, mixed, 3, 3, 1);
        connected(rnd, mixed, 6, 7, 2);
        add(out, "mixed", mixed, 0);
        Spec multi = spec(rnd, 5, true);
        for (int[] e : new int[][] {{0, 1}, {0, 1}, {1, 2}, {2, 3}, {3, 4}, {2, 3}}) {
            edge(multi, e[0], e[1]);
        }
        add(out, "multi", multi, 2);
        Spec anti = spec(rnd, 4, true);
        for (int[] e : new int[][] {{0, 1}, {1, 0}, {1, 2}, {2, 3}}) {
            edge(anti, e[0], e[1]);
        }
        add(out, "antiparallel", anti, 1);
        Spec loops = spec(rnd, 5, true);
        path(loops, 0, 5);
        for (int[] e : new int[][] {{1, 1}, {3, 3}, {3, 3}}) {
            edge(loops, e[0], e[1]);
        }
        add(out, "loops", loops, 1);
        Spec ports = spec(rnd, 5, false);
        ports.ports = 2;
        ports.edges.add(new int[] {0, 1, 0, 1});
        ports.edges.add(new int[] {1, 2, -1, 0});
        ports.edges.add(new int[] {2, 3, 1, -1});
        ports.edges.add(new int[] {3, 4, 0, 1});
        ports.edges.add(new int[] {4, 0, -1, -1});
        add(out, "ports", ports, 1);
        Spec edgeLabels = spec(rnd, 5, false);
        path(edgeLabels, 0, 5);
        edge(edgeLabels, 0, 2);
        edgeLabels.edgeLabels = new int[] {2, 1, 0, 1, 0, 1};
        add(out, "edgeLabels", edgeLabels, 2);
        Spec nodeLabels = spec(rnd, 5, false);
        path(nodeLabels, 0, 5);
        nodeLabels.nodeLabels = true;
        add(out, "nodeLabels", nodeLabels, 1);
        Spec coincident = spec(rnd, 5, true);
        for (int i = 0; i < 5; i++) {
            coincident.x[i] = i < 3 ? 10 : 60;
            coincident.y[i] = 10;
        }
        path(coincident, 0, 5);
        coincident.interactive = true;
        add(out, "coincident", coincident, 2);
        out.add(new Shape("hier", ForceVectors::hierarchy, 5, 0));
        out.add(new Shape("rootPorts", ForceVectors::rootPorts, 3, 1));
        out.add(new Shape("corpus", ForceVectors::loadCorpus, 12, 1));
        return out;
    }

    /** root { A { g0, g1 } , B }: an edge A-B, an edge g0-g1 inside A and an edge B-g1 that crosses the hierarchy. */
    static ElkNode hierarchy() {
        ElkNode root = newRoot();
        ElkNode a = newNode(root, "n0", 0, 0, 5, 5);
        ElkNode g0 = newNode(a, "n1", 30, 30, 10, 10);
        ElkNode g1 = newNode(a, "n2", 40, 20, 80, 40);
        ElkNode b = newNode(root, "n3", 30, 30, 150, 20);
        newEdge(a, b, "e0");
        newEdge(g0, g1, "e1");
        newEdge(b, g1, "e2");
        newLabel("inner", g0, "ln1");
        return root;
    }

    /** root with a port; an edge from the root port to a child (never visited by the importer) and an edge between children. */
    static ElkNode rootPorts() {
        ElkNode root = newRoot();
        ElkPort rp = ElkGraphUtil.createPort(root);
        rp.setIdentifier("p0");
        rp.setDimensions(6, 6);
        ElkNode a = newNode(root, "n0", 30, 30, 10, 10);
        ElkNode b = newNode(root, "n1", 30, 30, 90, 40);
        newEdge(rp, a, "e0");
        newEdge(a, b, "e1");
        return root;
    }

    static ElkNode loadCorpus() {
        try {
            return ElkGraphJson.forGraph(Files.readString(REPO.resolve(CORPUS_FILE), StandardCharsets.UTF_8)).toElk();
        } catch (IOException e) {
            throw new ForceVectors.Bug("cannot read " + CORPUS_FILE + ": " + e);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Throw rows

    static List<Object[]> throwsScenarios(Kind kind) {
        List<Object[]> l = new ArrayList<>();
        l.add(new Object[] {"hyperedgeTargets", (Supplier<ElkNode>) () -> {
            ElkNode root = triple();
            root.getContainedEdges().get(0).getTargets().add(root.getChildren().get(2));
            return root;
        }});
        l.add(new Object[] {"hyperedgeSources", (Supplier<ElkNode>) () -> {
            ElkNode root = triple();
            root.getContainedEdges().get(0).getSources().add(root.getChildren().get(2));
            return root;
        }});
        if (kind == Kind.STRESS) {
            l.add(new Object[] {"hyperedgeTargetsInteractive", (Supplier<ElkNode>) () -> {
                ElkNode root = triple();
                root.getContainedEdges().get(0).getTargets().add(root.getChildren().get(2));
                root.setProperty(StressOptions.INTERACTIVE, true);
                return root;
            }});
        }
        return l;
    }

    /** Three nodes, one edge n0 -> n1. */
    static ElkNode triple() {
        ElkNode root = newRoot();
        ElkNode a = newNode(root, "n0", 30, 30, 10, 10);
        ElkNode b = newNode(root, "n1", 30, 30, 90, 40);
        newNode(root, "n2", 30, 30, 50, 90);
        newEdge(a, b, "e0");
        return root;
    }

    // ------------------------------------------------------------------------------------------------------------
    // The log group (FD3)

    static List<Row> logRows() {
        List<String> ids = new ArrayList<>();
        List<Double> xs = new ArrayList<>();
        Map<String, Double> edge = new LinkedHashMap<>();
        edge.put("zero", 0.0);
        edge.put("negZero", -0.0);
        edge.put("minusOne", -1.0);
        edge.put("nan", Double.NaN);
        edge.put("posInf", Double.POSITIVE_INFINITY);
        edge.put("negInf", Double.NEGATIVE_INFINITY);
        edge.put("minSubnormal", Double.MIN_VALUE);
        edge.put("midSubnormal", Double.longBitsToDouble(0x0000000100000001L));
        edge.put("maxSubnormal", Double.longBitsToDouble(0x000fffffffffffffL));
        edge.put("one", 1.0);
        edge.put("justAboveOne", Math.nextUp(1.0));
        edge.put("justBelowOne", Math.nextDown(1.0));
        edge.put("minNormal", Double.MIN_NORMAL);
        edge.put("maxValue", Double.MAX_VALUE);
        edge.forEach((name, v) -> {
            ids.add("log/edge/" + name);
            xs.add(v);
        });
        Random r = new Random(LOG_SEED);
        for (int i = 0; i < LOG_HALF; i++) {
            ids.add(String.format("log/s%05d", i));
            xs.add(0.01 + r.nextDouble() * 19.99);
        }
        for (int i = 0; i < LOG_HALF; i++) {
            ids.add(String.format("log/u%05d", i));
            xs.add(StrictMath.pow(10.0, -3.0 + 6.0 * r.nextDouble()));
        }
        double[] first = new double[xs.size()];
        for (int i = 0; i < first.length; i++) {
            first[i] = Math.log(xs.get(i));
        }
        double sink = 0;
        for (int pass = 0; pass < 2; pass++) { // JIT warm-up, then compare with the cold pass
            for (int i = 0; i < first.length; i++) {
                double y = Math.log(xs.get(i));
                sink += y;
                if (hex(y).equals(hex(first[i])) == false) {
                    throw new ForceVectors.Bug("Math.log(" + xs.get(i) + ") differs between passes: " + hex(first[i]) + " vs " + hex(y));
                }
            }
        }
        int strictDiffs = 0;
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < first.length; i++) {
            if (!hex(StrictMath.log(xs.get(i))).equals(hex(first[i]))) {
                strictDiffs++;
            }
            rows.add(new Row(ids.get(i), LOG, "{\"id\": \"" + ids.get(i) + "\", \"group\": \"log\", \"input\": " + hex(xs.get(i))
                    + ", \"expected\": " + hex(first[i]) + "}"));
        }
        NOTES.add("log rows " + rows.size() + ", Math.log differs from StrictMath.log in " + strictDiffs + " (sink " + (sink != 0) + ")");
        return rows;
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
            throw new ForceVectors.Bug("trailing content after the JSON document");
        }
    }

    static void verifyCorpus() throws Exception {
        for (String line : ForceVectors.CORPUS_TABLE.split("\n")) {
            String l = line.strip();
            if (l.isEmpty()) {
                continue;
            }
            String sha = l.substring(0, l.indexOf("  "));
            Path p = REPO.resolve(l.substring(l.indexOf("repo:") + 5));
            String actual = sha256(p);
            if (!actual.equals(sha)) {
                throw new ForceVectors.Bug("model " + p + " has sha256 " + actual + ", the table says " + sha);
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

    /** 16 raw hex digits in quotes; NaN is the canonical 7ff8000000000000. */
    static String hex(double d) {
        return "\"" + (Double.isNaN(d) ? NAN_HEX : String.format("%016x", Double.doubleToLongBits(d))) + "\"";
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
