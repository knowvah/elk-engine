// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 6 of the recorder tools/vectors/LayeredPlacementVectors.java (issue #143):
// the ELK JSON builders, the scenarios and the sites.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.options.EdgeStraighteningStrategy;
import org.eclipse.elk.alg.layered.options.FixedAlignment;
import org.eclipse.elk.alg.layered.options.NodeFlexibility;
import org.eclipse.elk.alg.layered.options.NodePlacementStrategy;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredPlacementVectorsScenarios extends LayeredPlacementVectorsRows {

    // ------------------------------------------------------------------------------------------------------------
    // Group scenarios (N2): one inline graph per scenario

    static final String FS = "FIXED_SIDE";
    static final String E_ = "EAST", W_ = "WEST", N_ = "NORTH", S_ = "SOUTH";

    /** A node of the given size; xy and opts (pairs of Java constant, value) may be empty. */
    static String kn(String id, int w, int h, double[] xy, String extra, String... opts) {
        return sz(nodeJson(id, xy, opts.length == 0 ? null : ropts(opts), extra), w, h);
    }

    static String sz(String node, int w, int h) {
        return node.replace("\"width\":30,\"height\":30", "\"width\":" + w + ",\"height\":" + h);
    }

    /** A port with a label of the given width on a side. */
    static String pl(String id, String side, int labelWidth) {
        return prt(id, side).replace("}}", "}" + ",\"labels\":[{\"id\":\"" + id + "l\",\"text\":\"P\",\"width\":" + labelWidth
                + ",\"height\":10}]}");
    }

    static String lab(String id, int w, int h) {
        return "{\"id\":\"" + id + "\",\"text\":\"L\",\"width\":" + w + ",\"height\":" + h + "}";
    }

    static double[] xy(boolean pos, double x, double y) {
        return pos ? new double[] {x, y} : null;
    }

    /** Six nodes of different heights with long edges (dummies). */
    static String gLong(String ro, boolean pos) {
        String kids = join(kn("n0", 30, 30, xy(pos, 0, 40), null), kn("n1", 40, 60, xy(pos, 80, 10), null),
                kn("n2", 30, 20, xy(pos, 160, 70), null), kn("n3", 50, 30, xy(pos, 240, 5), null),
                kn("n4", 30, 80, xy(pos, 320, 50), null), kn("n5", 30, 30, xy(pos, 160, 20), null));
        return flat(ro, kids, eds("n0>n1", "n1>n2", "n2>n3", "n3>n4", "n0>n3", "n0>n4", "n1>n5", "n5>n4"));
    }

    /** A fan out and in with seven nodes of different heights and one long edge. */
    static String gFan(String ro, boolean pos) {
        String kids = join(kn("n0", 30, 20, xy(pos, 0, 60), null), kn("n1", 30, 50, xy(pos, 80, 0), null),
                kn("n2", 40, 30, xy(pos, 80, 90), null), kn("n3", 30, 40, xy(pos, 80, 170), null),
                kn("n4", 30, 60, xy(pos, 160, 70), null), kn("n5", 30, 25, xy(pos, 160, 160), null),
                kn("n6", 50, 35, xy(pos, 240, 80), null));
        return flat(ro, kids, eds("n0>n1", "n0>n2", "n0>n3", "n1>n4", "n2>n4", "n3>n4", "n2>n5", "n5>n6", "n4>n6", "n0>n6"));
    }

    /** Fixed-side nodes with port labels, node labels and size constraints (margins, label placement). */
    static String gPL(String ro, String nodeOpts, boolean labels) {
        String constraints = ropts("PORT_CONSTRAINTS", "FIXED_SIDE", "NODE_SIZE_CONSTRAINTS",
                "PORTS PORT_LABELS NODE_LABELS MINIMUM_SIZE", "NODE_SIZE_MINIMUM", "(70,40)", "NODE_LABELS_PLACEMENT",
                "H_CENTER V_TOP INSIDE", "PORT_LABELS_PLACEMENT", "OUTSIDE") + (nodeOpts.isEmpty() ? "" : "," + nodeOpts);
        int lw = labels ? 24 : 0;
        String[][] ports = {{"a", "EAST EAST EAST"}, {"b", "WEST EAST"}, {"c", "WEST WEST EAST"}, {"d", "WEST WEST"}};
        List<String> kids = new ArrayList<>();
        for (String[] p : ports) {
            List<String> ps = new ArrayList<>();
            String[] sides = p[1].split(" ");
            for (int i = 0; i < sides.length; i++) {
                ps.add(labels ? pl(p[0] + ".p" + i, sides[i], lw + 6 * i) : prt(p[0] + ".p" + i, sides[i]));
            }
            String extra = "\"ports\":[" + String.join(",", ps) + "]" + (labels ? ",\"labels\":[" + lab(p[0] + "n", 30, 12) + "]" : "");
            kids.add(kn(p[0], 60, 40, null, extra).replace("\"width\":60,\"height\":40", "\"width\":60,\"height\":40,\"layoutOptions\":{"
                    + constraints + "}"));
        }
        return flat(ro, String.join(",", kids), eds("a.p0>b.p0", "a.p1>c.p0", "b.p1>c.p1", "c.p2>d.p0", "a.p2>d.p1"));
    }

    /** One node fanning out over three ports into three nodes of different heights that join again (flexibility). */
    static String gFanPorts(String ro, String nodeOpts) {
        String opts = ropts("PORT_CONSTRAINTS", "FIXED_SIDE", "NODE_SIZE_CONSTRAINTS", "PORTS MINIMUM_SIZE", "NODE_SIZE_MINIMUM",
                "(50,50)") + (nodeOpts.isEmpty() ? "" : "," + nodeOpts);
        String kids = join(
                fixed(kn("s", 40, 50, null, "\"ports\":[" + join(prt("s.p0", "EAST"), prt("s.p1", "EAST"), prt("s.p2", "EAST")) + "]"), opts),
                fixed(kn("m0", 40, 30, null, "\"ports\":[" + join(prt("m0.p0", "WEST"), prt("m0.p1", "EAST")) + "]"), opts),
                fixed(kn("m1", 40, 70, null, "\"ports\":[" + join(prt("m1.p0", "WEST"), prt("m1.p1", "EAST")) + "]"), opts),
                fixed(kn("m2", 40, 20, null, "\"ports\":[" + join(prt("m2.p0", "WEST"), prt("m2.p1", "EAST")) + "]"), opts),
                fixed(kn("t", 40, 60, null, "\"ports\":[" + join(prt("t.p0", "WEST"), prt("t.p1", "WEST"), prt("t.p2", "WEST")) + "]"), opts));
        return flat(ro, kids, eds("s.p0>m0.p0", "s.p1>m1.p0", "s.p2>m2.p0", "m0.p1>t.p0", "m1.p1>t.p1", "m2.p1>t.p2"));
    }

    /** Adds the node options to a node JSON that has none. */
    static String fixed(String node, String opts) {
        return node.replaceFirst("\"height\":(\\d+)", "\"height\":$1,\"layoutOptions\":{" + opts + "}");
    }

    static String gNorthSouth(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, N_, N_, S_, S_, E_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "a>b.p1", "b.p2>c", "b.p3>d", "a>b.p4", "b.p5>e", "c>e", "d>e", "a>e"));
    }

    static String gSides(String ro) {
        return flat(ro, join(pnode("a", FS, null, E_, E_, S_, N_), pnode("b", FS, null, W_, W_, E_, N_, S_),
                pnode("c", FS, null, W_, E_, N_), plain("d")),
                eds("a.p0>b.p0", "a.p1>c.p0", "a.p2>b.p4", "a.p3>c.p2", "b.p3>d", "c.p1>d", "b.p1>d"));
    }

    /** The hierarchical node T with external ports on every side (the imported level is T). */
    static String gExternal(String ro, boolean chain) {
        String ports = join(pj("T", 0, W_, null), pj("T", 1, E_, null), pj("T", 2, N_, null), pj("T", 3, N_, null),
                pj("T", 4, S_, null), pj("T", 5, S_, null));
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        String edges = chain ? eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5")
                : eds("T.p0>c0", "T.p2>c1", "c0>c2", "c1>c2", "c1>c3", "c2>T.p1", "c3>T.p4", "c0>T.p5");
        return hier(ro, ports, kids, edges);
    }

    /** The chain of a scenario: normalise, P1 GREEDY, P2 NETWORK_SIMPLEX (with the 7b layer constraint processors a pipeline always runs around them), the processors up to the stop in plan order. */
    static List<Object> chain(String flags, String stop, String target) {
        List<Object> st = new ArrayList<>(List.of(imp(target), norm(), proc("EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER"),
                phase(P1, "GREEDY"), proc("LAYER_CONSTRAINT_PREPROCESSOR"), phase(P2, "NETWORK_SIMPLEX"),
                proc("LAYER_CONSTRAINT_POSTPROCESSOR")));
        List<String> pre = new ArrayList<>();
        if (flags.contains("e") && !flags.contains("x")) { // x: HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR and TWO_SIDED_GREEDY_SWITCH omitted (it replaces the N and S dummies, and their labels, by bare ones)
            pre.add("HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR");
        }
        pre.addAll(List.of("LONG_EDGE_SPLITTER", "PORT_SIDE_PROCESSOR"));
        if (flags.contains("i")) {
            pre.add("INVERTED_PORT_PROCESSOR");
        }
        if (!flags.contains("l")) { // l: free ports only (interactive rows): the interactive minimizer asks for the sorter only with NON_FREE_PORTS
            pre.add("PORT_LIST_SORTER");
        }
        if (flags.contains("n")) {
            pre.add("NORTH_SOUTH_PORT_PREPROCESSOR");
        }
        pre.forEach(m -> st.add(proc(m)));
        st.add(phase(P3, P3S));
        List<String> post = new ArrayList<>(List.of("TWO_SIDED_GREEDY_SWITCH", ILC, LANS, INMC));
        if (flags.contains("x") || P3S.equals("INTERACTIVE")) {
            post.remove(0); // no greedy switch after the interactive minimizer; x: the greedy switch throws (NullPointerException, BetweenLayerEdgeTwoNodeCrossingsCounter.java:283) on an un-replaced N/S dummy
        }
        if (flags.contains("e")) {
            post.add(HPDS);
        }
        for (String m : post) {
            st.add(proc(m));
            if (m.equals(stop)) {
                return st;
            }
        }
        if (!stop.startsWith(P4 + "/")) {
            throw new LayeredPlacementVectors.Bug("scenario stop " + stop + " is not in the chain");
        }
        st.add(phase(P4, stop.substring(P4.length() + 1)));
        return st;
    }

    static final Map<String, String[]> CROSS = new LinkedHashMap<>();
    static String grp = "scenarios", P3S = "LAYER_SWEEP"; // group of the rows scenario() registers; the P3 strategy of chain()

    /**
     * Registers scenarios/<id>. stop = "P4_NODE_PLACEMENT/<S>" (runPhase) or a processor member; "P4_NODE_PLACEMENT/<S>+NODE_PLACEMENT_REPEATER"
     * runs the placer and then the repeater. The graph holds the strategy as a root option (so the pipeline of the
     * cross check places the same way).
     */
    static void scenario(String id, String elk, String target, String flags, String stop) {
        String main = stop.contains("+") ? stop.substring(0, stop.indexOf('+')) : stop;
        List<Object> st = chain(flags, main, target);
        if (stop.contains("+")) {
            st.add(proc(NPR));
        }
        st.add(dump());
        SCENARIOS.add(new Spec(grp + "/" + id, grp, null, () -> ElkGraphJson.forGraph(elk).toElk(), target, new TreeMap<>(),
                null, st));
        CROSS.put(grp + "/" + id, new String[] {elk, target, stop.contains("+") ? NPR : main.startsWith(P4) ? P4S : main});
    }

    static String strat(NodePlacementStrategy s, String... more) {
        String[] all = new String[more.length + 2];
        all[0] = NODE_PLACEMENT_STRATEGY;
        all[1] = s.name();
        System.arraycopy(more, 0, all, 2, more.length);
        return ropts(all);
    }

    static String p4(NodePlacementStrategy s) {
        return P4 + "/" + s.name();
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        for (NodePlacementStrategy s : NodePlacementStrategy.values()) {
            String c = "p4-" + s.name().toLowerCase(Locale.ROOT), ro = strat(s);
            boolean pos = s == NodePlacementStrategy.INTERACTIVE;
            scenario(c + "/long-edges", gLong(ro, pos), null, "", p4(s));
            scenario(c + "/fan", gFan(ro, pos), null, "", p4(s));
            scenario(c + "/port-labels", gPL(ro, "", true), null, "", p4(s));
            scenario(c + "/north-south", gNorthSouth(ro), null, "n", p4(s));
            scenario(c + "/external-chain", gExternal(ro, true), "T", "e", p4(s));
        }
        NodePlacementStrategy bk = NodePlacementStrategy.BRANDES_KOEPF;
        for (EdgeStraighteningStrategy es : EdgeStraighteningStrategy.values()) {
            for (FixedAlignment fa : FixedAlignment.values()) {
                String ro = strat(bk, "NODE_PLACEMENT_BK_EDGE_STRAIGHTENING", es.name(), "NODE_PLACEMENT_BK_FIXED_ALIGNMENT", fa.name()),
                        n = es.name().toLowerCase(Locale.ROOT) + "-" + fa.name().toLowerCase(Locale.ROOT);
                scenario("bk-matrix/long-edges-" + n, gLong(ro, false), null, "", p4(bk));
                scenario("bk-matrix/fan-" + n, gFan(ro, false), null, "", p4(bk));
            }
        }
        scenario("bk-options/favor-straight-edges-false", gLong(strat(bk, "NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES", "false"), false), null, "", p4(bk));
        scenario("p4-linear_segments/deflection-dampening", gFan(strat(NodePlacementStrategy.LINEAR_SEGMENTS,
                "NODE_PLACEMENT_LINEAR_SEGMENTS_DEFLECTION_DAMPENING", "0.7"), false), null, "", p4(NodePlacementStrategy.LINEAR_SEGMENTS));
        NodePlacementStrategy ns = NodePlacementStrategy.NETWORK_SIMPLEX;
        for (NodeFlexibility nf : NodeFlexibility.values()) {
            if (nf == NodeFlexibility.NONE) {
                continue;
            }
            String v = nf.name(), c = nf.name().toLowerCase(Locale.ROOT), rec = "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_RECOMPUTE_NODE_PLACEMENT";
            String graphDefault = strat(ns, "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_DEFAULT", v),
                    recompute = strat(ns, "NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_DEFAULT", v, rec, "NETWORK_SIMPLEX"),
                    nodeLevel = ropts("NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY", v);
            scenario("flexibility/graph-default-ports-" + c, gPL(graphDefault, "", true), null, "", p4(ns));
            scenario("flexibility/graph-default-fan-" + c, gFanPorts(graphDefault, ""), null, "", p4(ns));
            scenario("flexibility/node-level-ports-" + c, gPL(strat(ns), nodeLevel, true), null, "", p4(ns));
            scenario("flexibility/node-level-fan-" + c, gFanPorts(strat(ns), nodeLevel), null, "", p4(ns));
            scenario("repeater/graph-default-ports-" + c, gPL(recompute, "", true), null, "", p4(ns) + "+" + NPR);
            scenario("repeater/graph-default-fan-" + c, gFanPorts(recompute, ""), null, "", p4(ns) + "+" + NPR);
            scenario("repeater/node-level-fan-" + c, gFanPorts(strat(ns, rec, "NETWORK_SIMPLEX"), nodeLevel), null, "", p4(ns) + "+" + NPR);
        }
        scenario("margin/port-labels", gPL(strat(ns), "", true), null, "", INMC);
        scenario("margin/ports-only", gPL(strat(ns), "", false), null, "", INMC);
        scenario("margin/fan-ports", gFanPorts(strat(ns), ""), null, "", INMC);
        scenario("margin/long-edges", gLong(strat(ns), false), null, "", INMC);
        scenario("label-size/port-labels", gPL(strat(ns), "", true), null, "", LANS);
        scenario("label-size/ports-only", gPL(strat(ns), "", false), null, "", LANS);
        scenario("label-size/fan-ports", gFanPorts(strat(ns), ""), null, "", LANS);
        scenario("in-layer/north-south", gNorthSouth(strat(ns)), null, "n", ILC);
        scenario("in-layer/sides", gSides(strat(ns)), null, "ni", ILC);
        scenario("in-layer/external-chain", gExternal(strat(ns), true), "T", "e", ILC);
        scenario("port-dummy-size/external-chain", gExternal(strat(ns), true), "T", "e", HPDS);
        scenario("port-dummy-size/external-fan", gExternal(strat(ns), false), "T", "e", HPDS);
        siteScenarios();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Group sites (N11, T11): one step row per S scenario of plans/layered-node-placement/unreached.md, recorded by the
    // same interpreter and chain as the scenarios. pn = a node with ports, g3 = source / middle / target, iscenario = a
    // scenario whose P3 phase is INTERACTIVE (the node and edge positions of the graph fix the order, so a crossing can
    // be forced where the layer sweep would avoid it; the chain then omits the greedy switch the pipeline omits too).
    // Chain flags beyond chain(): x = HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR and TWO_SIDED_GREEDY_SWITCH omitted (S1: the
    // processor replaces the N and S dummies, and their labels, by bare ones; the greedy switch then throws on a N/S dummy).

    static final String FIXED_ORDER = "FIXED_ORDER", NSC = "NODE_SIZE_CONSTRAINTS", NLP = "NODE_LABELS_PLACEMENT", PLP = "PORT_LABELS_PLACEMENT",
            WSP = "NODE_SIZE_WHERE_SPACE_PERMITS", LC = "LAYERING_LAYER_CONSTRAINT", CMS = "CROSSING_MINIMIZATION_STRATEGY", EXTRA = "ex";

    /** A w x h node with ports on the sides "E W N S ..." (ids <id>.p0..), port constraints pc, optional label JSON, options kv. */
    static String pn(String id, int w, int h, String pc, String lab, String sides, String... kv) {
        List<String> ps = new ArrayList<>();
        String[] sd = sides.split(" ");
        for (int i = 0; i < sd.length; i++) {
            ps.add(prt(id + ".p" + i, switch (sd[i]) { case "E" -> E_; case "W" -> W_; case "N" -> N_; default -> S_; }));
        }
        List<String> o = new ArrayList<>(List.of("PORT_CONSTRAINTS", pc));
        o.addAll(Arrays.asList(kv));
        return kn(id, w, h, null, "\"ports\":[" + String.join(",", ps) + "]" + (lab == null ? "" : ",\"labels\":[" + lab + "]"), o.toArray(new String[0]));
    }

    /** Source s (40x120), middle m (40x20) and target t (40x60) with the given port sides and edge spec. */
    static String g3(String ro, String sS, String mS, String tS, String lab, String edges, String... mkv) {
        return flat(ro, join(pn("s", 40, 120, FS, null, sS), pn("m", 40, 20, FS, lab, mS, mkv), pn("t", 40, 60, FS, null, tS)), eds(edges.split(" ")));
    }

    /** A node with a position and, optionally, a layer constraint. */
    static String pk(String id, double x, double y, String... lc) {
        return kn(id, 30, 30, xy(true, x, y), null, lc);
    }

    static void iscenario(String id, String elk, String stop, String flags) {
        P3S = "INTERACTIVE";
        scenario(id, elk, null, flags, stop);
        P3S = "LAYER_SWEEP";
    }

    /** A labelled port of T (at x, y: decorative under FIXED_SIDE); two labels when lw2 > 0. */
    static String lp(String id, String side, double x, double y, int lw, int lw2) {
        String port = pl(id, side, lw).replace("\"height\":4,", "\"height\":4,\"x\":" + x + ",\"y\":" + y + ",");
        return lw2 == 0 ? port : port.replace("}]}", "}," + lab(id + "m", lw2, 8) + "]}");
    }

    static String anch(String elk, String port, String anchor) {
        String h = "\"id\":\"" + port + "\",\"width\":4,\"height\":4,\"layoutOptions\":{";
        return elk.replace(h, h + ropts("PORT_ANCHOR", anchor) + ",");
    }

    /** sites/HierarchicalPortDummySizeProcessor/<name>: T (FIXED_SIDE, edgeEdgeBetweenLayers 7) with external ports on the sides "N S ...", children c0 and c1. */
    static void hpds(String name, String sides, String edges) {
        List<String> ports = new ArrayList<>();
        String[] sd = sides.split(" ");
        for (int i = 0; i < sd.length; i++) {
            ports.add(pj("T", i, sd[i].equals("N") ? N_ : S_, null));
        }
        scenario("HierarchicalPortDummySizeProcessor/" + name, hier(ropts("SPACING_EDGE_EDGE_BETWEEN_LAYERS", "7"), String.join(",", ports),
                join(at("c0", 40, 40), at("c1", 90, 40)), eds(edges.split(" "))), "T", "e", HPDS);
    }

    static void siteScenarios() {
        grp = "sites";
        NodePlacementStrategy ls = NodePlacementStrategy.LINEAR_SEGMENTS, bk = NodePlacementStrategy.BRANDES_KOEPF,
                ns = NodePlacementStrategy.NETWORK_SIMPLEX, in = NodePlacementStrategy.INTERACTIVE;
        String lsr = strat(ls), bkr = strat(bk), nsr = strat(ns), next = " NEXT_TO_PORT_IF_POSSIBLE", ungrouped = "PORT_LABELS_TREAT_AS_GROUP";
        // S1: T has labelled external ports W0 E1 N2 (two labels) S4 (connected) and W5 E6 (unconnected)
        String ports = join(lp("T.p0", W_, 0, 60, 24, 0), lp("T.p1", E_, 300, 60, 30, 0), lp("T.p2", N_, 150, 0, 20, 16), lp("T.p4", S_, 150, 200, 18, 0),
                lp("T.p5", W_, 0, 140, 22, 0), lp("T.p6", E_, 300, 140, 26, 0));
        String[][] ext = {{"outside", "OUTSIDE"}, {"fixed", ""}, {"outsideNext", "OUTSIDE" + next}, {"insideNext", "INSIDE" + next},
            {"outsideNextUngrouped", "OUTSIDE" + next}, {"insideNextUngrouped", "INSIDE" + next}};
        for (String[] e : ext) {
            String ro = e[0].endsWith("Ungrouped") ? ropts(PLP, e[1], ungrouped, "false") : ropts(PLP, e[1]);
            scenario("LabelAndNodeSize/externalPortLabels/" + e[0], hier(ro, ports, join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40)),
                    eds("T.p0>c0", "c0>c1", "c1>c2", "c2>T.p1", "T.p2>c1", "c0>T.p4")), "T", EXTRA, LANS);
        }
        // S2: the long edge n0>n2 gets a dummy whose position the interactive minimizer records
        iscenario("Interactive/originalDummyPosition", flat(strat(in, CMS, "INTERACTIVE"), join(pk("n0", 0, 40), pk("n1", 80, 10), pk("n2", 160, 40), pk("n3", 80, 100)),
                eds("n0>n1", "n1>n2", "n0>n2", "n0>n3", "n3>n2")), p4(in), "l");
        // S3: the dummies of a0>t0 and a1>t1 swap order between layers 1 and 2; the chain node m1 sits below (first in layer) or above (behind a normal node) them
        for (double my : new double[] {400, -300}) {
            iscenario("LinearSegments/dependencyCycle/" + (my > 0 ? "firstInLayer" : "behindNode"), flat(strat(ls, CMS, "INTERACTIVE"), join(pk("a0", 0, 0, LC, "FIRST"),
                    pk("a1", 0, 240, LC, "FIRST"), pk("m1", 100, my), pk("m2", 200, my), pk("t0", 300, 200), pk("t1", 300, -40)), eds("a0>t0", "a1>t1", "a0>m1", "m1>m2", "m2>t0", "m2>t1")), p4(ls), "l");
        }
        // S4/S8/S12: b has a normal WEST input and EAST output, an inverted EAST input (from d) and an inverted WEST output (to e)
        String inv = join(plain("a"), pn("b", 30, 60, FS, null, "W E E W"), plain("c"), plain("d"), plain("e")), invE = eds("a>b.p0", "b.p1>c", "d>b.p2", "b.p3>e");
        scenario("LinearSegments/invertedPorts", flat(lsr, inv, invE), null, "i", p4(ls));
        scenario("NetworkSimplex/inLayerEdges", flat(nsr, inv, invE), null, "i", p4(ns));
        scenario("BK/inLayerEdges", flat(bkr, inv, invE), null, "i", p4(bk));
        // S5/S13: c has two incoming and two outgoing edges, the first of each pair with the higher priority
        String g = join(plain("a"), plain("b"), plain("c"), plain("d"), plain("e")), q = ":PRIORITY_STRAIGHTNESS=", ed = eds("a>c" + q + 1, "b>c" + q + 0, "c>d" + q + 1, "c>e" + q + 0);
        scenario("LinearSegments/straightnessPriority", flat(lsr, g, ed), null, "", p4(ls));
        scenario("BK/straightnessPriority", flat(bkr, g, ed), null, "", p4(bk));
        // S6/S7/S9: flexible nodes
        scenario("NetworkSimplex/fractionalAnchor", anch(g3(nsr, "E E", "W W E", "W", null, "s.p0>m.p0 s.p1>m.p1 m.p2>t.p0", FLEX_NODE, "PORT_POSITION"), "m.p0", "(2.0,7.5)"), null, "", p4(ns));
        for (String[] l : new String[][] {{"bottom", "V_BOTTOM"}, {"center", "V_CENTER"}, {"top", "V_TOP"}}) {
            scenario("NetworkSimplex/flexibleLabels/" + l[0], g3(nsr, "E E", "W W E N S", "W", lab("m.l", 30, 10), "s.p0>m.p0 s.p1>m.p1 m.p2>t.p0",
                    FLEX_NODE, WSP, NSC, "PORTS NODE_LABELS MINIMUM_SIZE", NLP, "H_CENTER INSIDE " + l[1]), null, "", p4(ns));
        }
        scenario("NetworkSimplex/flexiblePorts/unconnected", g3(nsr, "E", "W E E N S", "W", null, "s.p0>m.p0 m.p1>t.p0", FLEX_NODE, "PORT_POSITION"), null, "", p4(ns));
        scenario("NetworkSimplex/flexiblePorts/overflow", g3(nsr, "E E E E", "W W W W E", "W", null, "s.p0>m.p0 s.p1>m.p1 s.p2>m.p2 s.p3>m.p3 m.p4>t.p0",
                FLEX_NODE, "PORT_POSITION"), null, "", p4(ns));
        scenario("NetworkSimplex/flexiblePorts/junctionPath", flat(nsr, join(plain("s"), kn("u", 30, 30, null, null, FLEX_NODE, WSP), plain("w"), plain("x"), plain("y"), plain("z")),
                eds("s>u", "u>w", "u>x", "x>y", "y>z")), null, "", p4(ns));
        // S8/S10 (interactive positions): a WEST output without the inverted-port dummies; the two-path u-c-v cut at its left end (the walk starts at the right junction); the 3-edge path through a long edge
        String ni = strat(ns, CMS, "INTERACTIVE");
        iscenario("NetworkSimplex/inLayerEdges/westOutput", flat(ni, join(pn("s", 30, 30, FS, null, "E"), pn("a", 30, 30, FS, null, "W W"), pn("b", 30, 30, FS, null, "W")),
                eds("s.p0>a.p0", "a.p1>b.p0")), p4(ns), "");
        iscenario("NetworkSimplex/twoPaths/crossingLeftEnd", flat(ni, join(pk("u", 0, 0), pk("u2", 0, 150), pk("x", 100, -100), pk("w", 100, 0), pk("c", 100, 200), pk("y", 100, 300),
                pk("v", 200, 50)), eds("u>c", "u>x", "u>y", "u2>w", "c>v")), p4(ns), "l");
        iscenario("NetworkSimplex/twoPaths/crossingLeftEnd/longEdge", flat(ni, join(pk("p", 0, 0, LC, "FIRST"), pk("r", 0, 100, LC, "FIRST"), pk("s", 100, -50), pk("c2", 200, -50),
                pk("c3", 300, -50), pk("q", 400, 40, LC, "LAST")), eds("p>q", "r>s", "s>c2", "c2>c3")), p4(ns), "l");
        // S11: the inner segment (long edge a>t) crosses the non-inner segment n1>n2
        iscenario("BK/type1Conflict", flat(strat(bk, CMS, "INTERACTIVE"), join(pk("a", 0, 0), pk("n1", 100, -100), pk("n2", 200, 100), pk("t", 300, 0)), eds("a>n1", "a>t", "n1>n2", "n2>t")), p4(bk), "l");
        // S14: found by a random search (seed 7, row 24): a block shifted down by the post-processing holds the last node of its layer (checkSpaceBelow)
        String[] o = {NSC, "PORTS PORT_LABELS NODE_LABELS MINIMUM_SIZE", NLP, "H_CENTER V_TOP INSIDE"};
        scenario("BK/infeasible/lastInLayer", flat(strat(bk, BK_ALIGNMENT, "BALANCED"), join(pn("n0", 30, 50, FS, null, "W", o), pn("n1", 30, 30, FS, lab("n1l", 40, 14), "N", o),
                pn("n2", 30, 80, FS, lab("n2l", 40, 14), "E", o), pn("n3", 30, 50, FS, lab("n3l", 40, 14), "E W E", o), pn("n4", 30, 10, FS, lab("n4l", 40, 14), "E", o),
                pn("n5", 30, 50, FS, lab("n5l", 40, 14), "N E S", o), pn("n6", 30, 200, FS, null, "W", o)),
                eds("n2.p0>n3.p0", "n5.p2>n0.p0", "n6.p0>n3.p2", "n5.p1>n1.p0")), null, "ni", p4(bk));
        // layered-evidence-gaps T2 (#49): two and three N or S external port dummies in ONE layer, so delta (2 x edgeEdgeBetweenLayers,
        // HierarchicalPortDummySizeProcessor.java:47-48) and the step of setWidths (:84-104) are recorded values. One inner node fed by (in) or
        // feeding (out) several N / S ports gets one dummy per port in the adjacent layer (HierarchicalPortConstraintProcessor.java:251-292).
        hpds("two-north", "N N", "T.p0>c0 T.p1>c0 c0>c1");
        hpds("two-south", "S S", "T.p0>c0 T.p1>c0 c0>c1");
        hpds("three-north", "N N N", "T.p0>c0 T.p1>c0 T.p2>c0 c0>c1");
        hpds("three-south", "S S S", "T.p0>c0 T.p1>c0 T.p2>c0 c0>c1");
        hpds("two-south-out", "S S", "c0>c1 c1>T.p0 c1>T.p1");
        hpds("mixed", "N S N S", "T.p0>c0 T.p1>c0 T.p2>c0 T.p3>c0 c0>c1");
        grp = "scenarios";
    }

    /** PLACEMENT_CROSSCHECK=1: every scenario run as a pipeline row must give the step row's layers, ports and geometry. */
    @SuppressWarnings("unchecked")
    static void crossCheck(List<Spec> specs) {
        for (Spec s : specs) {
            String[] c = CROSS.get(s.id());
            if (c == null || (LayeredPlacementVectorsSweep.FILTER != null && !s.id().contains(LayeredPlacementVectorsSweep.FILTER))) {
                continue;
            }
            String elk = export(ElkGraphJson.forGraph(c[0]).toElk());
            Spec pipe = new Spec(s.id(), "scenarios", null, null, c[1], opts(), c[2], null);
            Map<String, Object> step;
            Map<String, Object> pipeline;
            try {
                step = runSteps(ElkGraphJson.forGraph(elk).toElk(), s.steps());
                Result r = runPipeline(pipe, ElkGraphJson.forGraph(elk).toElk());
                pipeline = r.expected();
                if (LayeredPlacementVectorsSweep.FILTER != null) {
                    System.err.println("pipeline prefix of " + s.id() + ": " + r.prefix() + "\nsteps " + json(s.steps()));
                }
            } catch (RuntimeException e) {
                throw new LayeredPlacementVectors.Bug("cross check " + s.id() + ": " + e);
            }
            for (String key : List.of("layers", "layerless", "ports", "edges", "geometry")) {
                String a = json(step.get(key)), b = json(pipeline.get(key));
                if (!a.equals(b)) {
                    throw new LayeredPlacementVectors.Bug("cross check " + s.id() + ": " + key + " differs\n" + clip(a, b) + "\n" + clip(b, a));
                }
            }
        }
        System.err.println("cross check ok");
    }
}
