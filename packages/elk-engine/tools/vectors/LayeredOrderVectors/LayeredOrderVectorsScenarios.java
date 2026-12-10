// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 5 of the recorder tools/vectors/LayeredOrderVectors.java (issue #143):
// the ELK JSON builders, the scenarios and the group sites.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.options.GreedySwitchType;
import org.eclipse.elk.alg.layered.options.OrderingStrategy;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredOrderVectorsScenarios extends LayeredOrderVectorsRows {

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

    // ------------------------------------------------------------------------------------------------------------
    // Group scenarios (C3): one inline graph per scenario, steps importGraph, normalise, P1 GREEDY, P2 NETWORK_SIMPLEX
    // (or a hand-placed layering), the processors a default pipeline runs before the stop in the order of
    // IntermediateProcessorStrategy (the observed prefix of a pipeline row: LONG_EDGE_SPLITTER, PORT_SIDE_PROCESSOR,
    // INVERTED_PORT_PROCESSOR, PORT_LIST_SORTER, NORTH_SOUTH_PORT_PREPROCESSOR), then the stop and a dump.

    /** A scenario under construction; done() registers it. */
    static final class Sc {
        final String id, elk;
        String target;
        final List<Object> st = new ArrayList<>();

        Sc(String id, String elk, String target) {
            this.id = id;
            this.elk = elk;
            this.target = target;
            st.add(imp(target));
        }

        /** Imports the direct children of the node with this id instead of the root. */
        Sc target(String t) {
            target = t;
            st.set(0, imp(t));
            return this;
        }

        Sc set(String path, String constant, Object c4) {
            st.add(LayeredOrderVectors.set(path, constant, c4));
            return this;
        }

        Sc seed(int seed) {
            return set("g0", "RANDOM_SEED", I(seed));
        }

        Sc norm() {
            st.add(LayeredOrderVectors.norm());
            return this;
        }

        /** normalise, then cycle breaking GREEDY and layering NETWORK_SIMPLEX. */
        Sc base() {
            st.add(LayeredOrderVectors.norm());
            st.add(phase(P1, "GREEDY"));
            st.add(phase(P2, "NETWORK_SIMPLEX"));
            return this;
        }

        /** Feedback edges: PORT_SIDE_PROCESSOR runs before P1 (GraphConfigurator.java:116-118), cycle breaking MODEL_ORDER. */
        Sc baseFeedback() {
            st.add(LayeredOrderVectors.norm());
            st.add(proc(PSP));
            st.add(phase(P1, "MODEL_ORDER"));
            st.add(phase(P2, "NETWORK_SIMPLEX"));
            return this;
        }

        Sc procs(String... members) {
            for (String m : members) {
                st.add(proc(m));
            }
            return this;
        }

        @SafeVarargs
        final Sc layers(List<String>... layers) {
            st.add(layersOf(layers));
            return this;
        }

        Sc p3(String strategy) {
            st.add(phase(P3, strategy));
            return this;
        }

        void done() {
            st.add(LayeredOrderVectors.dump());
            SCENARIOS.add(new Spec(id.startsWith("sites/") ? id : "scenarios/" + id, id.startsWith("sites/") ? "sites" : "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), target,
                    new TreeMap<>(), null, st));
        }
    }

    static Sc sc(String id, String elk) {
        return new Sc(id, elk, null);
    }

    static final String LES = "LONG_EDGE_SPLITTER", PSP = "PORT_SIDE_PROCESSOR", IPP = "INVERTED_PORT_PROCESSOR",
            PLS = "PORT_LIST_SORTER", NSP = "NORTH_SOUTH_PORT_PREPROCESSOR", HPC = "HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR",
            SIC = "SEMI_INTERACTIVE_CROSSMIN_PROCESSOR", SBI = "SORT_BY_INPUT_ORDER_OF_MODEL",
            OSG = "ONE_SIDED_GREEDY_SWITCH", TSG = "TWO_SIDED_GREEDY_SWITCH";
    static final String FS = "FIXED_SIDE", FO = "FIXED_ORDER", FP = "FIXED_POS", FR = "FIXED_RATIO";
    static final String E_ = "EAST", W_ = "WEST", N_ = "NORTH", S_ = "SOUTH";

    /** A port of node id: the id is <node>.p<index>; side may be null (no side given). */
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

    static final String CHAIN5_EXTRA = join(plain("a"), plain("b"), plain("c"), plain("d"), plain("e"));

    // ---- graphs ----

    /** Five chained nodes with three edges that span several layers. */
    static String longEdges() {
        return flat("", CHAIN5_EXTRA, eds("a>b", "b>c", "c>d", "d>e", "a>d", "a>e", "b>e"));
    }

    /** Two sources and two targets whose straight edges cross, plus a shared target. */
    static String crossing() {
        return flat("", join(plain("a"), plain("b"), plain("c"), plain("d"), plain("x")), eds("a>d", "b>c", "a>c", "b>d", "c>x", "d>x"));
    }

    /** A bigger layered graph with several crossings and long edges (ten nodes). */
    static String layered10() {
        return layered10("");
    }

    static String layered10(String rootOpts) {
        String kids = join(plain("a"), plain("b"), plain("c"), plain("d"), plain("e"), plain("f"), plain("g"), plain("h"),
                plain("i"), plain("j"));
        return flat(rootOpts, kids, eds("a>d", "a>e", "b>d", "b>f", "c>e", "c>f", "d>g", "d>h", "e>g", "e>i", "f>h", "f>i", "g>j",
                "h>j", "i>j", "a>g", "b>i", "c>h"));
    }

    /** Source a with a hyperedge-like port (p0 has three edges) and a second port; b, c, d, e targets. */
    static String hyper() {
        return flat("", join(pnode("a", FS, null, E_, E_), pnode("b", FS, null, W_), pnode("c", FS, null, W_, E_), plain("d"),
                plain("e")), eds("a.p0>b.p0", "a.p0>c.p0", "a.p0>e", "a.p1>d", "c.p1>e", "d>e"));
    }

    /** Fixed-side nodes with ports on every side and edges between them. */
    static String sides() {
        return flat("", join(pnode("a", FS, null, E_, E_, S_, N_), pnode("b", FS, null, W_, W_, E_, N_, S_),
                pnode("c", FS, null, W_, E_, N_), plain("d")),
                eds("a.p0>b.p0", "a.p1>c.p0", "a.p2>b.p4", "a.p3>c.p2", "b.p2>c.p0", "b.p3>d", "c.p1>d", "b.p1>d"));
    }

    /** North and south ports with edges to nodes in several layers (and the north port of b feeding c). */
    static String northSouth(String pc) {
        return flat("", join(plain("a"), pnode("b", pc, null, W_, N_, N_, S_, S_, E_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "a>b.p1", "b.p2>c", "b.p3>d", "a>b.p4", "b.p5>e", "c>e", "d>e", "a>e"));
    }

    /** a(p0 E) -> b(p0 E: inverted input), b(p1 W: inverted output) -> c, c -> b via the same inverted pair. */
    static String inverted() {
        return flat("", join(pnode("a", FS, null, E_, W_), pnode("b", FS, null, E_, W_, E_), plain("c"), plain("d")),
                eds("a.p0>b.p0", "b.p1>c", "c>d", "a.p0>b.p2", "b.p1>d", "d>a.p1"));
    }

    /** Many inverted ports (an input on an EAST port, an output on a WEST port): IPP leaves in-layer edges and dummies. */
    static String invertedMany() {
        return flat("", join(pnode("a", FS, null, E_, W_, E_), pnode("b", FS, null, E_, W_, E_, W_), pnode("c", FS, null, W_, E_, W_),
                pnode("d", FS, null, W_, E_, E_), pnode("e", FS, null, W_, W_), plain("f"), plain("g")),
                eds("a.p0>b.p0", "b.p1>c.p0", "c.p1>d.p2", "d.p0>e.p0", "a.p1>f", "f>b.p2", "b.p3>g", "g>e.p1", "a.p2>c.p2",
                        "c.p1>e.p0", "d.p1>g", "a.p0>d.p0"));
    }

    static String external(String pc, int portsPerSide) {
        List<String> ports = new ArrayList<>();
        String[] sideNames = {W_, E_, N_, S_};
        for (int i = 0; i < 4 * portsPerSide; i++) {
            String side = sideNames[i % 4];
            double x = side.equals(W_) ? 0 : side.equals(E_) ? 300 : 40 + 30 * i;
            double y = side.equals(N_) ? 0 : side.equals(S_) ? 200 : 20 + 25 * i;
            ports.add(pj("T", i, side, pc.equals(FP) || pc.equals(FR) ? new double[] {x, y} : null));
        }
        List<String> edges = new ArrayList<>();
        StringBuilder kids = new StringBuilder();
        int cs = 6;
        for (int i = 0; i < cs; i++) {
            kids.append(i == 0 ? "" : ",").append(at("c" + i, 50 + 40 * (i % 3), 40 + 35 * (i / 3)));
        }
        for (int i = 0; i < 4 * portsPerSide; i++) {
            String port = "T.p" + i;
            String c = "c" + (i % cs);
            edges.add(i % 4 == 0 || i % 4 == 2 ? port + ">" + c : c + ">" + port);
        }
        edges.add("c0>c3");
        edges.add("c1>c4");
        edges.add("c3>c5");
        edges.add("c2>c5");
        return hier(opt(), String.join(",", ports), kids.toString(), eds(edges.toArray(new String[0])))
                .replace("\"" + pid("PORT_CONSTRAINTS") + "\":\"FIXED_SIDE\"", "\"" + pid("PORT_CONSTRAINTS") + "\":\"" + pc + "\"");
    }

    /** Nodes with a geometry and the position option SemiInteractiveCrossMinProcessor sorts by. */
    /** A chain c0 -> c1 -> c2 -> c3 whose nodes are all connected to a north or south port of T (and to W/E ports). */
    static String externalChain(String pc) {
        String ports = join(pj("T", 0, W_, null), pj("T", 1, E_, null), pj("T", 2, N_, null), pj("T", 3, N_, null),
                pj("T", 4, S_, null), pj("T", 5, S_, null));
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        return hier(opt(), ports, kids, eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5"))
                .replace("\"" + pid("PORT_CONSTRAINTS") + "\":\"FIXED_SIDE\"", "\"" + pid("PORT_CONSTRAINTS") + "\":\"" + pc + "\"");
    }

    static String positioned(int n, int[][] edges, double[][] pos) {
        Map<Integer, String> o = new HashMap<>();
        for (int i = 0; i < n; i++) {
            o.put(i, "\"" + pid("POSITION") + "\":\"(" + pos[i][0] + "," + pos[i][1] + ")\"");
        }
        return gj("", n, pos, edges, o);
    }

    // ---- scenarios ----

    static void orderScenarios() {
        longEdgeSplitterScenarios();
        portScenarios();
        externalAndSemiScenarios();
        modelOrderScenarios();
        sweepScenarios();
        medianScenarios();
        interactiveAndNoneScenarios();
        greedyScenarios();
    }

    static void longEdgeSplitterScenarios() {
        sc("LongEdgeSplitter/long-edges", longEdges()).base().procs(LES).done();
        sc("LongEdgeSplitter/fixed-side-ports", hyper()).base().procs(LES).done();
    }

    static void portScenarios() {
        sc("PortSideProcessor/fixed-side", sides()).base().procs(LES, PSP).done();
        // FREE ports without a side: PortSideProcessor assigns EAST to outgoing and WEST to incoming edges.
        String free = flat("", join(nodeJson("a", null, null, "\"ports\":[" + pj("a", 0, null, null) + "," + pj("a", 1, null, null)
                + "]"), nodeJson("b", null, null, "\"ports\":[" + pj("b", 0, null, null) + "]"), plain("c")),
                eds("a.p0>b.p0", "a.p1>c", "b.p0>c"));
        sc("PortSideProcessor/free-ports", free).base().procs(LES, PSP).done();
        sc("PortSideProcessor/fixed-order-north-south", northSouth(FO)).base().procs(LES, PSP).done();
        sc("PortListSorter/fixed-order", flat("", join(pnode("a", FO, null, E_, W_, E_, N_, S_), pnode("b", FO, null, W_, E_, W_, S_),
                plain("c")), eds("a.p0>b.p0", "a.p2>c", "b.p1>c", "a.p1>c", "b.p2>a.p1", "a.p3>c"))).base().procs(LES, PSP, IPP, PLS).done();
        sc("PortListSorter/fixed-side", sides()).base().procs(LES, PSP, IPP, PLS).done();
        sc("InvertedPortProcessor/inverted-ports", inverted()).base().procs(LES, PSP, IPP).done();
        sc("InvertedPortProcessor/long-edges", flat("", join(pnode("a", FS, null, E_, W_), pnode("b", FS, null, E_, W_), plain("c"),
                plain("d"), plain("e")), eds("a.p0>b.p0", "b.p1>c", "c>d", "d>e", "a.p1>e", "a.p0>d", "e>b.p1")))
                        .base().procs(LES, PSP, IPP).done();
        sc("NorthSouthPortPreprocessor/north-south", northSouth(FS)).base().procs(LES, PSP, IPP, PLS, NSP).done();
        sc("NorthSouthPortPreprocessor/fixed-order", northSouth(FO)).base().procs(LES, PSP, IPP, PLS, NSP).done();
        sc("NorthSouthPortPreprocessor/long-edges", flat("", join(plain("a"), pnode("b", FS, null, W_, N_, S_, E_), plain("c"),
                plain("d"), pnode("e", FS, null, N_, W_, S_)), eds("a>b.p0", "b.p1>c", "b.p2>d", "c>e.p1", "d>e.p0", "a>d", "a>e.p2",
                        "b.p3>e.p1"))).base().procs(LES, PSP, IPP, PLS, NSP).done();
    }

    static void externalAndSemiScenarios() {
        for (String pc : List.of(FS, FO, FP)) {
            sc("HierarchicalPortConstraintProcessor/" + pc, external(pc, 1)).target("T").base().procs(HPC).done();
        }
        sc("HierarchicalPortConstraintProcessor/FIXED_RATIO", external(FR, 1)).target("T").base().procs(HPC).done();
        // north and south external ports whose nodes sit in several layers: dummies in each layer between
        sc("HierarchicalPortConstraintProcessor/north-south-chain", externalChain(FS)).target("T").base().procs(HPC).done();
        sc("HierarchicalPortConstraintProcessor/north-south-chain-order", externalChain(FO)).target("T").base().procs(HPC).done();
        sc("HierarchicalPortConstraintProcessor/fixed-order-two-per-side", external(FO, 2)).target("T").base().procs(HPC).done();
        double[][] pos = {{10, 40}, {10, 100}, {10, 10}, {120, 90}, {120, 20}, {240, 60}};
        int[][] edges = {{0, 3}, {1, 4}, {2, 3}, {0, 4}, {3, 5}, {4, 5}, {1, 5}};
        sc("SemiInteractiveCrossMinProcessor/positions", positioned(6, edges, pos))
                .set("g0", "CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)).base().procs(SIC).done();
        sc("SemiInteractiveCrossMinProcessor/long-edges", positioned(7, new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {0, 3}, {3, 4},
                {0, 4}, {5, 4}, {6, 4}}, new double[][] {{10, 10}, {110, 80}, {110, 10}, {210, 40}, {310, 40}, {10, 200}, {10, 150}}))
                        .set("g0", "CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)).base().procs(LES, SIC).done();
    }

    /** Root options as JSON members for the model order: the importer reads CONSIDER_MODEL_ORDER_STRATEGY (MODEL_ORDER). */
    static String moRoot(OrderingStrategy o, String... more) {
        String[] kv = new String[2 + more.length];
        kv[0] = "CONSIDER_MODEL_ORDER_STRATEGY";
        kv[1] = o.name();
        System.arraycopy(more, 0, kv, 2, more.length);
        return ropts(kv);
    }

    static void modelOrderScenarios() {
        for (OrderingStrategy o : List.of(OrderingStrategy.PREFER_EDGES, OrderingStrategy.NODES_AND_EDGES, OrderingStrategy.PREFER_NODES)) {
            sc("SortByInputModelProcessor/" + o.name(), flat(moRoot(o), join(pnode("a", FS, null, E_, E_), plain("b"), plain("c"),
                    plain("d"), plain("e"), plain("f")), eds("a.p0>c", "a.p1>b", "a.p0>d", "b>e", "c>e", "d>f", "a.p1>f", "c>f", "b>d")))
                            .base().procs(LES, PSP, IPP, PLS, SBI).done();
        }
        OrderingStrategy ne = OrderingStrategy.NODES_AND_EDGES;
        sc("SortByInputModelProcessor/port-model-order", flat(moRoot(ne, "CONSIDER_MODEL_ORDER_PORT_MODEL_ORDER", "true"),
                join(pnode("a", FO, null, E_, E_, E_), pnode("b", FO, null, W_, W_), plain("c"), plain("d")),
                eds("a.p2>b.p0", "a.p0>c", "a.p1>d", "c>b.p1", "d>c", "a.p0>b.p1"))).base().procs(LES, PSP, IPP, PLS, SBI).done();
        // preserve_order/smallExample and a long-edge variant without their (7f) centre labels.
        sc("SortByInputModelProcessor/preserve-order-small", flat(moRoot(ne), join(plain("l0p0"), plain("l2p0"), plain("l2p1")),
                eds("l0p0>l2p0", "l0p0>l2p1"))).base().procs(LES, PSP, PLS, SBI).done();
        sc("SortByInputModelProcessor/preserve-order-long", flat(moRoot(ne), join(plain("a"), plain("b"), plain("c"), plain("d"),
                plain("e")), eds("a>b", "b>c", "c>d", "a>c", "a>d", "e>d", "e>b"))).base().procs(LES, PSP, PLS, SBI).done();
    }

    /** LAYER_SWEEP rows: the heuristics, distributors, counters and constraint resolver (P3 options reach them). */
    static void sweepScenarios() {
        String ls = "LAYER_SWEEP";
        sc("LayerSweep/crossing", crossing()).base().procs(LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/layered10", layered10()).base().procs(LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/layered10-seed-2", layered10()).seed(2).base().procs(LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/layered10-seed-3", layered10()).seed(3).base().procs(LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/hyperedge-ports", hyper()).base().procs(LES, PSP, IPP, PLS).p3(ls).done();
        sc("LayerSweep/hyperedge-ports-seed-2", hyper()).seed(2).base().procs(LES, PSP, IPP, PLS).p3(ls).done();
        sc("LayerSweep/ports-all-sides", sides()).base().procs(LES, PSP, IPP, PLS, NSP).p3(ls).done();
        sc("LayerSweep/north-south", northSouth(FS)).base().procs(LES, PSP, IPP, PLS, NSP).p3(ls).done();
        sc("LayerSweep/north-south-seed-2", northSouth(FS)).seed(2).base().procs(LES, PSP, IPP, PLS, NSP).p3(ls).done();
        sc("LayerSweep/inverted-ports", inverted()).base().procs(LES, PSP, IPP, PLS).p3(ls).done();
        sc("LayerSweep/long-edges", longEdges()).base().procs(LES, PSP, PLS).p3(ls).done();
        // in-layer edges: InvertedPortProcessor leaves in-layer connections (InvertedPortProcessor.java:63-72)
        sc("LayerSweep/in-layer-edges", invertedMany()).base().procs(LES, PSP, IPP, PLS).p3(ls).done();
        sc("LayerSweep/in-layer-edges-seed-2", invertedMany()).seed(2).base().procs(LES, PSP, IPP, PLS).p3(ls).done();
        // a hand-placed layering (the nodes stay in the layerless list as LNode.setLayer leaves them)
        sc("LayerSweep/hand-placed-layers", crossing()).norm().layers(L("g0/n0", "g0/n1"), L("g0/n2", "g0/n3"), L("g0/n4"))
                .procs(LES, PSP, PLS).p3(ls).done();
        // in-layer constraints from the semi-interactive processor, layout units from north/south ports
        double[][] pos = {{10, 40}, {10, 100}, {10, 10}, {120, 90}, {120, 20}, {240, 60}};
        sc("LayerSweep/semi-interactive", positioned(6, new int[][] {{0, 3}, {1, 4}, {2, 3}, {0, 4}, {3, 5}, {4, 5}, {1, 5}}, pos))
                .set("g0", "CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)).base().procs(SIC, LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/semi-interactive-ns", positioned(6, new int[][] {{0, 3}, {1, 4}, {2, 3}, {0, 4}, {3, 5}, {4, 5}, {1, 5}}, pos))
                .set("g0", "CROSSING_MINIMIZATION_SEMI_INTERACTIVE", Z(true)).seed(2).base().procs(SIC, LES, PSP, PLS).p3(ls).done();
        // model order: ModelOrderBarycenterHeuristic (force node model order), CMGroupModelOrderCalculator, comparators
        String force = "CROSSING_MINIMIZATION_FORCE_NODE_MODEL_ORDER";
        for (OrderingStrategy o : List.of(OrderingStrategy.PREFER_EDGES, OrderingStrategy.NODES_AND_EDGES)) {
            sc("LayerSweep/model-order-" + o.name(), layered10(moRoot(o))).base().procs(LES, PSP, PLS, SBI).p3(ls).done();
            sc("LayerSweep/model-order-force-" + o.name(), layered10(moRoot(o))).set("g0", force, Z(true)).base()
                    .procs(LES, PSP, PLS, SBI).p3(ls).done();
        }
        OrderingStrategy ne = OrderingStrategy.NODES_AND_EDGES;
        sc("LayerSweep/model-order-port-model-order", flat(moRoot(ne, "CONSIDER_MODEL_ORDER_PORT_MODEL_ORDER", "true"),
                join(pnode("a", FO, null, E_, E_, E_), pnode("b", FO, null, W_, W_, E_), pnode("c", FO, null, W_, E_), plain("d"),
                        plain("e")), eds("a.p2>b.p0", "a.p0>c.p0", "a.p1>d", "d>b.p1", "b.p2>e", "c.p1>e", "a.p0>e")))
                                .base().procs(LES, PSP, IPP, PLS, SBI).p3(ls).done();
        sc("LayerSweep/model-order-influence", layered10(moRoot(OrderingStrategy.PREFER_EDGES)))
                .set("g0", "CONSIDER_MODEL_ORDER_CROSSING_COUNTER_NODE_INFLUENCE", D(0.001))
                .set("g0", "CONSIDER_MODEL_ORDER_CROSSING_COUNTER_PORT_INFLUENCE", D(0.001)).base().procs(LES, PSP, PLS, SBI).p3(ls).done();
        // long edge ordering strategies and enforced group model order (CMGroupModelOrderCalculator.java:30-50)
        for (String lo : List.of("DUMMY_NODE_OVER", "DUMMY_NODE_UNDER", "EQUAL")) {
            sc("LayerSweep/model-order-long-edge-" + lo, flat(moRoot(ne, "CONSIDER_MODEL_ORDER_LONG_EDGE_STRATEGY", lo), CHAIN5_EXTRA,
                    eds("a>b", "b>c", "c>d", "d>e", "a>d", "a>e", "b>e", "a>c"))).base().procs(LES, PSP, PLS, SBI).p3(ls).done();
        }
        String groups = moRoot(ne, "CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CM_GROUP_ORDER_STRATEGY", "ENFORCED");
        String grouped = flat(groups, nds("n", 8, null, null, opt("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CROSSING_MINIMIZATION_ID", "1"),
                opt("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CROSSING_MINIMIZATION_ID", "2"),
                opt("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CROSSING_MINIMIZATION_ID", "1"),
                opt("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CROSSING_MINIMIZATION_ID", "2")),
                eds("n0>n4", "n0>n5", "n1>n4", "n1>n6", "n2>n5", "n2>n7", "n3>n6", "n3>n7", "n0>n7", "n1>n7"));
        sc("LayerSweep/model-order-group-enforced", grouped).base().procs(LES, PSP, PLS, SBI).p3(ls).done();
        sc("LayerSweep/model-order-group-enforced-force", grouped).set("g0", force, Z(true)).base().procs(LES, PSP, PLS, SBI).p3(ls)
                .done();
        sc("SortByInputModelProcessor/group-enforced", grouped).base().procs(LES, PSP, PLS, SBI).done();
        // feedback edges with the model order cycle breaker (ModelOrderNodeComparator.java:441 feedback target nodes)
        String fb = flat(moRoot(ne, "FEEDBACK_EDGES", "true"), join(plain("a"), plain("b"), plain("c"), plain("d"), plain("e")),
                eds("a>b", "b>c", "c>d", "d>b", "c>e", "e>a", "d>e"));
        sc("LayerSweep/model-order-feedback-edges", fb).baseFeedback().procs(LES, PLS, SBI).p3(ls).done();
        sc("SortByInputModelProcessor/feedback-edges", fb).baseFeedback().procs(LES, PLS, SBI).done();
        // external ports on the imported level (hierarchical node T): the dummies stay in the sweep
        sc("LayerSweep/external-ports", external(FS, 1)).target("T").base().procs(HPC, LES, PSP, IPP, PLS, NSP).p3(ls).done();
        sc("LayerSweep/external-ports-chain", externalChain(FO)).target("T").base().procs(HPC, LES, PSP, IPP, PLS, NSP).p3(ls).done();
        // greedy switch types and thoroughness through the phase (GreedySwitchHeuristic as the crossing minimizer)
        for (GreedySwitchType g : List.of(GreedySwitchType.ONE_SIDED, GreedySwitchType.TWO_SIDED, GreedySwitchType.OFF)) {
            sc("LayerSweep/greedy-" + g.name(), layered10()).set("g0", "CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE",
                    E("GreedySwitchType", g)).set("g0", "THOROUGHNESS", I(1)).base().procs(LES, PSP, PLS).p3(ls).done();
        }
        sc("LayerSweep/thoroughness-1", layered10()).set("g0", "THOROUGHNESS", I(1)).base().procs(LES, PSP, PLS).p3(ls).done();
        sc("LayerSweep/fixed-order-ports", flat("", join(pnode("a", FO, null, E_, E_), pnode("b", FO, null, W_, W_, E_), pnode("c", FO,
                null, W_, W_), plain("d")), eds("a.p0>b.p1", "a.p1>b.p0", "a.p0>c.p0", "b.p2>c.p1", "a.p1>d", "d>c.p0")))
                        .base().procs(LES, PSP, IPP, PLS).p3(ls).done();
    }

    static void medianScenarios() {
        String m = "MEDIAN_LAYER_SWEEP";
        sc("MedianLayerSweep/crossing", crossing()).base().procs(LES, PSP, PLS).p3(m).done();
        sc("MedianLayerSweep/layered10", layered10()).base().procs(LES, PSP, PLS).p3(m).done();
        sc("MedianLayerSweep/hyperedge-ports", hyper()).base().procs(LES, PSP, IPP, PLS).p3(m).done();
        sc("MedianLayerSweep/north-south", northSouth(FS)).base().procs(LES, PSP, IPP, PLS, NSP).p3(m).done();
        sc("MedianLayerSweep/in-layer-edges", invertedMany()).base().procs(LES, PSP, IPP, PLS).p3(m).done();
        sc("MedianLayerSweep/external-ports", external(FS, 1)).target("T").base().procs(HPC, LES, PSP, IPP, PLS, NSP).p3(m).done();
        sc("MedianLayerSweep/seed-2", layered10()).seed(2).base().procs(LES, PSP, PLS).p3(m).done();
    }

    static void interactiveAndNoneScenarios() {
        double[][] pos = {{10, 40}, {10, 100}, {10, 10}, {120, 90}, {120, 20}, {240, 60}};
        int[][] edges = {{0, 3}, {1, 4}, {2, 3}, {0, 4}, {3, 5}, {4, 5}, {1, 5}};
        sc("Interactive/positions", positioned(6, edges, pos)).base().procs(LES).p3("INTERACTIVE").done();
        sc("Interactive/long-edges", positioned(7, new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {0, 3}, {3, 4}, {0, 4}, {5, 4}, {6, 4}},
                new double[][] {{10, 10}, {110, 80}, {110, 10}, {210, 40}, {310, 40}, {10, 200}, {10, 150}}))
                        .base().procs(LES).p3("INTERACTIVE").done();
        sc("Interactive/fixed-side-ports", hyper()).base().procs(LES, PSP, IPP, PLS).p3("INTERACTIVE").done();
        sc("None/crossing", crossing()).base().procs(LES, PSP, PLS).p3("NONE").done();
        sc("None/long-edges", longEdges()).base().procs(LES, PSP, PLS).p3("NONE").done();
        sc("None/external-ports", external(FS, 1)).target("T").base().procs(HPC, LES, PSP, IPP, PLS, NSP).p3("NONE").done();
        sc("Interactive/external-ports", externalChain(FS)).target("T").base().procs(HPC, LES, PSP, IPP, PLS, NSP).p3("INTERACTIVE").done();
        sc("None/north-south", northSouth(FS)).base().procs(LES, PSP, IPP, PLS, NSP).p3("NONE").done();
    }

    static void greedyScenarios() {
        for (String g : List.of(OSG, TSG)) {
            String c = g.equals(OSG) ? "OneSidedGreedySwitch/" : "TwoSidedGreedySwitch/";
            sc(c + "crossing", crossing()).base().procs(LES, PSP, PLS).p3("NONE").procs(g).done();
            sc(c + "layered10", layered10()).base().procs(LES, PSP, PLS).p3("NONE").procs(g).done();
            sc(c + "ports-all-sides", sides()).base().procs(LES, PSP, IPP, PLS, NSP).p3("NONE").procs(g).done();
            sc(c + "north-south", northSouth(FS)).base().procs(LES, PSP, IPP, PLS, NSP).p3("NONE").procs(g).done();
            sc(c + "in-layer-edges", invertedMany()).base().procs(LES, PSP, IPP, PLS).p3("NONE").procs(g).done();
        }
    }

    // ---- group sites (T11, C11): the branches the other rows leave untaken (plans/layered-crossing-min/unreached.md). Compact graph notation: nodes
    // "id[PC;SIDE[@x,y];..]@x,y{KEY=v;..}" (PC FS FO FP FR FREE; SIDE E W N S -; 30x30, T 300x200; "T[..]/c0 c1" nests children), edges "a.pI>b.pJ[:KEY=v]", options
    // "KEY=v;KEY=v" by constant name, macros @M.. below. Steps: base norm seed:N target:T pc:N:PC layers:0,1/2 ics:3>4,5 p3:NAME or a processor. A row is "id|root|nodes|edges|steps".
    static final String[][] MACROS = {{"@M", "CONSIDER_MODEL_ORDER_STRATEGY=NODES_AND_EDGES"}, {"@F", "CROSSING_MINIMIZATION_FORCE_NODE_MODEL_ORDER=true"}, {"@P", "CONSIDER_MODEL_ORDER_PORT_MODEL_ORDER=true"},
        {"@S", "base LES PSP IPP PLS SBI p3:LAYER_SWEEP"}, {"@G", "base LES PSP IPP PLS NSP p3:NONE"}, {"@L", "base LES PSP IPP PLS p3:LAYER_SWEEP"}, {"@N", "base LES PSP IPP PLS NSP p3:LAYER_SWEEP"},
        {"@I", "CONSIDER_MODEL_ORDER_CROSSING_COUNTER_NODE_INFLUENCE=0.001;CONSIDER_MODEL_ORDER_CROSSING_COUNTER_PORT_INFLUENCE=0.001"}};
    static final java.util.regex.Pattern NODE = java.util.regex.Pattern.compile("(\\w+)(?:\\[([^\\]]*)\\])?(?:@([\\d.]+),([\\d.]+))?(?:\\{([^}]*)\\})?");
    static final Map<String, String> ABBR = Map.of("E", E_, "W", W_, "N", N_, "S", S_, "FS", FS, "FO", FO, "FP", FP, "FR", FR);
    static final Map<String, String> PROCS = Map.of("LES", LES, "PSP", PSP, "IPP", IPP, "PLS", PLS, "NSP", NSP, "HPC", HPC, "SIC", SIC, "SBI", SBI, "OSG", OSG, "TSG", TSG);
    static String[] kv(String o) { return o.isEmpty() ? new String[0] : o.split("[=;]"); }
    static double[] xy(String x, String y) { return x == null ? null : new double[] {parseDoubleArg("x", x), parseDoubleArg("y", y)}; }
    static String node(String t) {
        java.util.regex.Matcher m = NODE.matcher(t);
        if (!m.matches()) { throw new LayeredOrderVectors.Bug("node " + t); }
        String id = m.group(1), o = m.group(5) == null ? "" : ropts(kv(m.group(5))), ports = null;
        if (m.group(2) != null) {
            String[] b = m.group(2).split(";", -1);
            List<String> ps = new ArrayList<>();
            o += b[0].isEmpty() ? "" : (o.isEmpty() ? "" : ",") + ropts("PORT_CONSTRAINTS", ABBR.getOrDefault(b[0], b[0]));
            for (int i = 1; i < b.length; i++) { String[] p = b[i].split("@"), q = p.length > 1 ? p[1].split(",") : new String[2]; ps.add(pj(id, i - 1, p[0].equals("-") ? null : ABBR.get(p[0]), xy(q[0], q[1]))); }
            ports = "\"ports\":[" + String.join(",", ps) + "]";
        }
        String n = nodeJson(id, xy(m.group(3), m.group(4)), o, ports);
        return id.equals("T") ? n.replace("\"width\":30,\"height\":30", "\"width\":300,\"height\":200") : n;
    }
    static String nodes(String s) { return String.join(",", Arrays.stream(s.split(" ")).filter(t -> !t.isEmpty()).map(LayeredOrderVectors::node).toList()); }
    /** A flat graph (raw: edge JSON) or, with "T[..]/kids" as nodes, the root holding the hierarchical node T. */
    static String gr(String root, String nodes, String edges, String... raw) {
        List<String> e = new ArrayList<>(edges.isEmpty() ? List.of() : List.of(eds(edges.split(" "))));
        e.addAll(Arrays.asList(raw));
        if (!nodes.contains("/")) { return flat(ropts(kv(root)), nodes(nodes), String.join(",", e)); }
        String n = node(nodes.split("/")[0]);
        return "{\"id\":\"root\",\"children\":[" + n.substring(0, n.length() - 1) + ",\"children\":[" + nodes(nodes.split("/")[1]) + "],\"edges\":[" + String.join(",", e) + "]}]}";
    }
    static String po(String elk, String port, String kv) { String h = "\"id\":\"" + port + "\",\"width\":4,\"height\":4,\"layoutOptions\":{"; return elk.replace(h, h + ropts(kv(kv)) + ","); } // adds options to a port
    /** An edge with a section (start, bend points, end as x, y, ...) or, without coordinates, with a HEAD and a TAIL label. */
    static String raw(String id, String s, String t, int... xy) {
        String b = "", l = "\"text\":\"L\",\"width\":10,\"height\":10,\"layoutOptions\":{\"" + pid("EDGE_LABELS_PLACEMENT") + "\":\"", h = "{\"id\":\"" + id + "\",\"sources\":[\"" + s + "\"],\"targets\":[\"" + t + "\"],";
        for (int i = 2; i < xy.length - 2; i += 2) { b += (i > 2 ? "," : "") + "{\"x\":" + xy[i] + ",\"y\":" + xy[i + 1] + "}"; }
        return h + (xy.length == 0 ? "\"labels\":[{\"id\":\"" + id + "h\"," + l + "HEAD\"}},{\"id\":\"" + id + "t\"," + l + "TAIL\"}}]}" : "\"sections\":[{\"id\":\"" + id + "s\",\"startPoint\":{\"x\":" + xy[0]
                + ",\"y\":" + xy[1] + "},\"bendPoints\":[" + b + "],\"endPoint\":{\"x\":" + xy[xy.length - 2] + ",\"y\":" + xy[xy.length - 1] + "}}]}");
    }
    static void row(String id, String elk, String steps) {
        Sc s = sc("sites/" + id, elk);
        for (String t : steps.split(" ")) {
            String[] a = t.split(":");
            switch (a[0]) {
                case "base" -> s.base(); case "norm" -> s.norm(); case "seed" -> s.seed(parseIntArg("seed", a[1])); case "target" -> s.target(a[1]); case "p3" -> s.p3(a[1]);
                case "pc" -> s.set("g0/n" + a[1], "PORT_CONSTRAINTS", E("PortConstraints", a[2]));
                case "layers" -> s.layers(Arrays.stream(a[1].split("/")).map(g -> Arrays.stream(g.split(",")).map(k -> "g0/n" + k).toList()).toArray(List[]::new));
                case "ics" -> s.set("g0/n" + a[1].split(">")[0], "IN_LAYER_SUCCESSOR_CONSTRAINTS", Arrays.stream(a[1].split(">")[1].split(",")).map(k -> (Object) single("ref", "g0/n" + k)).toList());
                default -> s.procs(PROCS.get(a[0]));
            }
        }
        s.done();
    }
    static void rows(String... table) {
        for (String r : table) { for (String[] m : MACROS) { r = r.replace(m[0], m[1]); } String[] f = r.split("\\|", -1); row(f[0], gr(f[1], f[2], f[3]), f[4]); }
    }
    static void siteScenarios() {
        String ic = " LES PSP PLS p3:LAYER_SWEEP", conn = "a b c d e f|a>e b>f c>d|seed:1 base ", ir = "CROSSING_MINIMIZATION_STRATEGY=INTERACTIVE", ik = "a@0,0 b@100,40 c@200,0 p q r s t u v"; // 10 nodes: no full dump
        String nsn = "a b[FS;W;N;N;S;S;E] c d e", nse = "a>b.p0 a>b.p1 b.p2>c b.p3>d a>b.p4 b.p5>e c>e d>e a>e", anc = "PORT_ANCHOR=(2.0,2.0)", pd = "ALLOW_NON_FLOW_PORTS_TO_SWITCH_SIDES=true;" + anc;
        String g1 = "{CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CROSSING_MINIMIZATION_ID=1}", g2 = g1.replace("=1", "=2"), sep = "{LAYERING_LAYER_CONSTRAINT=", lb = "base LES PSP IPP", xs = "base HPC LES PSP IPP PLS NSP p3:LAYER_SWEEP target:T";
        rows("LayerSweep/singleNode||a||norm layers:0 p3:LAYER_SWEEP", "LayerSweep/empty||||norm p3:LAYER_SWEEP", "InLayerConstraints/connected||" + conn + "ics:3>4 ics:4>5" + ic, "InLayerConstraints/cycle||" + conn + "ics:3>4 ics:4>3" + ic, "InLayerConstraints/selfReference||" + conn + "ics:3>3" + ic,
            "InLayerConstraints/equalBarycenters||a[FS;E] u v d e p q|a.p0>d a.p0>e u>p u>q v>p v>q|seed:1 base ics:4>3" + ic, "InLayerConstraints/interactive||a@0,0 d@100,50 e@100,50|a>d a>e|base ics:2>1 LES PSP PLS p3:INTERACTIVE", "ModelOrder/zeroCrossings/initial|@M;@I|a b c d|a>c b>d|@S",
            "ModelOrder/zeroCrossings/afterSweep|@M;@I;@F|a[FS;E;E;W] b[FS;W;E] c[FS;W;W] d[FS;W;W]|c.p0>d.p0 c.p1>a.p0 a.p1>c.p0 a.p1>c.p0 a.p0>b.p1|@S", "ModelOrder/separate|@M;@F|a" + sep + "FIRST_SEPARATE} b x y" + sep + "LAST_SEPARATE}|a>y b>x|@S",
            "ModelOrder/transitive/force|@M;@I;@F;THOROUGHNESS=7|s t a b c d e f g h|s>a s>c s>e s>g t>b t>d t>f t>h s>b t>a|@S", "ModelOrder/transitive/counting|@M;@I|s t a b c d e f g h|s>a s>c s>e s>g t>b t>d t>f t>h s>b t>a|@S", "ModelOrder/transitive/equalBarycenters|@M;@F|s t a b c|s>a s>b t>c|@S",
            "ModelOrder/transitive/groupOrder|@M;@F;CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CM_GROUP_ORDER_STRATEGY=ONLY_WITHIN_GROUP|n0" + g1 + " n1" + g1 + " n2" + g2 + " n3" + g2 + " n4 n5 n6 n7|n0>n4 n0>n5 n1>n5 n1>n6 n2>n6 n2>n7 n3>n4 n3>n7|@S",
            "ModelOrder/externalPorts||T[FS;W;W;E;E]{@M;@F}/c0@40,40 c1@40,100 c2@100,40 c3@100,100 c4@160,70|T.p0>c0 T.p1>c1 c0>c2 c1>c3 c2>c4 c3>c4 c4>T.p2 c3>T.p3|target:T base HPC LES PSP IPP PLS SBI NSP p3:LAYER_SWEEP",
            "ModelOrder/feedback/sameNode|@M;@F;@P|a[FS;E;W;E] b[FS;E;W;E;W] c[FS;W;E;W] d[FS;W;E;E] e[FS;W;W] f g|a.p0>b.p0 b.p1>c.p0 c.p1>d.p2 d.p0>e.p0 a.p1>f f>b.p2 b.p3>g g>e.p1 a.p2>c.p2 c.p1>e.p0 d.p1>g a.p0>d.p0|@S",
            "ModelOrder/feedback/mixed|@M;@I|a[FS;E;W] b[FS;W;W;W] c[FS;W;W;W] d[FS;E;W;E;W] e[FS;E;E]|b.p2>c.p2 a.p1>c.p1 d.p0>c.p0 d.p3>a.p1 a.p0>c.p1 b.p1>c.p2|@S", "ModelOrder/feedback/noEdgeOrder|@M;@F|a[FS;E;W] b[FS;E;W;E] c d|a.p0>b.p0 b.p1>c c>d a.p0>b.p2 b.p1>d d>a.p1|@S",
            "ModelOrder/ports/sameSource|@M|a[FS;E;E;E;E] b[FS;W;W;W;W]|a.p0>b.p3 a.p1>b.p1 a.p2>b.p0 a.p3>b.p2|@S", "ModelOrder/ports/sameTarget|@M|a[FO;E;E] b|a.p0>b a.p1>b|@S", "ModelOrder/ports/unconnected|@M;@P|a[FS;E;E;E;W;W;W;S;S;N;N] b[FS;W;W;W;S;S;N;N;E;E]|a.p0>b.p0 a.p1>b.p0 b.p8>a.p3|@S",
            "ModelOrder/ports/notPreviousLayer|@M;@P|a1 a2 b c[FS;W;W;W]|a1>b a2>b b>c.p0 a1>c.p1 a2>c.p2|base PSP IPP PLS SBI p3:LAYER_SWEEP", "ModelOrder/ports/notPreviousLayer/noPortModelOrder|@M|a1 a2 b c[FS;W;W;W]|a1>b a2>b b>c.p0 a1>c.p1 a2>c.p2|base PSP IPP PLS SBI p3:LAYER_SWEEP", "NorthSouth/selfLoops/greedyInLayer||a b[FS;W;E;E;W] c d|a>b.p0 a>c b.p1>d c>d b.p3>b.p2|@G OSG TSG", "NorthSouth/selfLoops/greedyPorts||a b[FS;W;E;E] c|a>b.p0 b.p1>b.p1 b.p2>c|@G TSG", "ModelOrder/portModelOrder|@M;@P|a[FS;E;E] b[FS;W;W]|a.p1>b.p0 a.p0>b.p1|@S", "ModelOrder/northSouth|@M|" + nsn + "|" + nse + "|base LES PSP IPP PLS SBI NSP p3:LAYER_SWEEP",
            "NorthSouth/inputRanks/seed1||a[FS;E;E] b[FS;N;N;S] c[FS;N] d|a.p0>b.p0 a.p1>b.p0 a.p1>b.p1 b.p2>c.p0 a.p0>d|seed:1 norm layers:0/1,2,3 PSP PLS p3:LAYER_SWEEP", "NorthSouth/inputRanks/seed2||a[FS;E;E] b[FS;N;N;S] c[FS;N] d|a.p0>b.p0 a.p1>b.p0 a.p1>b.p1 b.p2>c.p0 a.p0>d|seed:2 norm layers:0/1,2,3 PSP PLS p3:LAYER_SWEEP",
            "NorthSouth/selfLoops/sameSide||a b[FS;W;N;N;E] c d|a>b.p0 b.p3>c b.p1>b.p2 c>d|@N", "NorthSouth/selfLoops/northSouth||a b[FS;W;N;S;E] c d|a>b.p0 b.p3>c b.p1>b.p2 c>d|@N", "NorthSouth/selfLoops/inverted||a b[FS;E;W] c d|a>b.p0 b.p1>c b.p1>b.p0 c>d|@N",
            "NorthSouth/selfLoops/northEast||a b[FS;W;N;E] c d|a>b.p0 b.p2>c b.p1>b.p2 c>d|@N OSG", "Hyperedges/merge||a[FS;E;E;E] b[FS;E;E] c[FS;W;W;E;E] d[FS;W;W;E] e[FS;W;W;E] f[FS;W;W]|a.p0>c.p0 a.p0>c.p1 b.p0>c.p1 b.p0>d.p0 c.p2>e.p0 d.p1>e.p1|@L",
            "Hyperedges/mergeAcross||a[FS;E;E;E] c[FS;W;W] d[FS;W] e[FS;W]|a.p0>c.p0 a.p1>d.p0 a.p2>e.p0 a.p2>c.p0|@L", "Hyperedges/sameHyperedge||a[FS;E;E;E] b[FS;E;E] c[FS;W;W;E;E] d[FS;W;W;E] e[FS;W;W;E] f[FS;W;W]|a.p0>c.p0 a.p0>c.p0 a.p0>c.p1 b.p0>d.p0 b.p0>d.p1 c.p2>e.p0 c.p2>f.p0 c.p3>f.p1|@L",
            "Hyperedges/corners||a[FS;E;E;E] b[FS;E;E] c[FS;W;W;E;E] d[FS;W;W;E] e[FS;W;W;E] f[FS;W;W]|a.p0>c.p0 a.p0>c.p1 a.p1>c.p1 b.p0>c.p0 b.p0>d.p0 c.p2>e.p0 c.p2>e.p1 d.p1>e.p1 d.p1>f.p0|@L",
            "Hyperedges/westFirstLayer||a[FS;E;E;W] b[FS;E;E] c[FS;W;W;E;E] d[FS;W;W;E] e[FS;W;W;E] f[FS;W;W]|a.p0>c.p0 a.p0>d.p1 c.p2>e.p0 c.p2>f.p1 d.p2>e.p1 d.p2>f.p0 e.p0>a.p2|@L", "Hyperedges/neitherLayer||a[FS;E] b c|a.p0>b a.p0>c b>c|norm layers:0/1/2 PSP PLS p3:LAYER_SWEEP",
            "GreedySwitch/parallelEdges||a[FS;E;E] b[FS;E;E] c[FS;W;W] d[FS;W]|a.p0>d.p0 a.p0>c.p0 a.p0>c.p0 b.p0>c.p1 b.p1>c.p0 a.p1>c.p1 a.p1>c.p0|@G OSG TSG", "GreedySwitch/northSouthLongEdges||a b[FS;W;S;E] c d|a>b.p0 b.p2>c a>d c>d|@G OSG TSG", "LongEdgeSplitter/negativeThickness||a b c|a>b b>c a>c:EDGE_THICKNESS=-1|base LES",
            "PortListSorter/freePorts||a[FREE;E;W;E] b|a.p0>b a.p1>b|base LES PLS", "PortListSorter/portDegree|PORT_SORTING_STRATEGY=PORT_DEGREE|a[FS;E;E;W] b[FS;W;W;W;E]|a.p0>b.p0 a.p0>b.p1 a.p0>b.p2 b.p3>a.p1|base LES PSP PLS",
            "PortListSorter/fixedPosAllSides||a[FP;E@30,10;E@30,20;W@0,10;W@0,20;N@10,0;N@20,0;S@10,30;S@20,30] b|a.p0>b a.p1>b a.p2>b a.p3>b a.p4>b a.p5>b a.p6>b a.p7>b|base LES PSP PLS", "PortSideProcessor/undefinedSide||a[FREE;-] b|a.p0>b|base pc:0:FIXED_SIDE PSP",
            "InvertedPortProcessor/freePorts||a[FS;E;W] b[FS;E;W;E] c d|a.p0>b.p0 b.p1>c c>d a.p0>b.p2 b.p1>d d>a.p1|base LES IPP", "SemiInteractive/noConstraints|CROSSING_MINIMIZATION_SEMI_INTERACTIVE=true|a b c|a>b b>c|base SIC",
            "ExternalPorts/equalPositions||T[FP;W@0,50;W@0,50;E@300,80]/c0@40,40 c1@40,100 c2@120,70|T.p0>c0 T.p1>c1 c0>c2 c1>c2 c2>T.p2|" + xs, "ExternalPorts/northSouth||T[FS;W;E;N;S]/c0[FS;W;N;S;E]@40,40 c1@120,40|T.p0>c0.p0 c0.p3>c1 T.p2>c1 c1>T.p1 c0.p1>c1 c1>T.p3|" + xs,
            "ExternalPorts/normalNodeInLayer||T[FP;W@0,50;E@300,50]/c0 c1|T.p0>c1 c0>c1 c1>T.p1|target:T norm layers:2,0/3/1 HPC LES PSP IPP PLS NSP p3:LAYER_SWEEP", "ExternalPorts/newFirstLastLayer||T[FS;N;S]/c0 c1|T.p0>c0 c0>c1 c1>T.p1|target:T norm layers:2,1/0,3 HPC LES PSP IPP PLS NSP p3:LAYER_SWEEP",
            "Median/forwardFirst||a b c d x|a>d b>c a>c b>d c>x d>x|seed:4 base LES PSP PLS p3:MEDIAN_LAYER_SWEEP");
        row("Interactive/bendpoints/long", gr(ir, ik, "a>b b>c", raw("e2", "a", "c", 30, 15, 90, 10, 150, 60, 200, 15)), "base LES p3:INTERACTIVE");
        row("Interactive/bendpoints/reversed", gr(ir, ik, "", raw("e0", "a", "b", 30, 15, 60, 5, 90, 5, 100, 55), raw("e1", "b", "c", 130, 55, 160, 5, 190, 5, 200, 15), raw("e2", "c", "a", 200, 15, 150, 60, 90, 10, 30, 15)), "base LES p3:INTERACTIVE");
        row("Interactive/bendpoints/beyond", gr(ir, ik, "a>b b>c", raw("e2", "a", "c", 30, 15, 40, 50, 60, 50, 200, 15)), "base LES p3:INTERACTIVE");
        row("NorthSouth/portOptions/portAnchors", po(po(po(po(gr("", nsn, nse), "b.p1", anc), "b.p2", anc), "b.p3", anc), "b.p4", anc), "seed:1 base LES PSP IPP PLS NSP p3:LAYER_SWEEP");
        row("NorthSouth/portOptions/allowNonFlow", po(po(po(po(gr("", nsn, nse), "b.p1", pd), "b.p2", pd), "b.p3", pd), "b.p4", pd), "seed:2 base LES PSP IPP PLS NSP p3:LAYER_SWEEP");
        row("HeadLabels/longEdge", gr("", "a b c", "a>b b>c", raw("e2", "a", "c")), lb);
        row("HeadLabels/invertedPort/short", gr("", "a[FS;E;W] b", "", raw("e0", "b", "a.p0")), lb);
        row("HeadLabels/invertedPort/both", gr("", "a[FS;E;W] b c d", "b>c c>d d>a.p1", raw("e3", "b", "a.p0")), lb);
        row("HeadLabels/westOutput", gr("", "a[FS;E;W] b", "", raw("e0", "a.p1", "b")), lb);
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        orderScenarios();
        siteScenarios();
    }
}
