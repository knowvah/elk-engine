// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 5 of the recorder tools/vectors/LayeredRoutingVectors.java (issue #143):
// group calls, group sites, the cross check and the build.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredRoutingVectorsSites extends LayeredRoutingVectorsScenarios {

    // Group calls (R12): NubsSelfLoop, SplinesMath, Rectangle and NubSpline entry points the routers' rows leave untaken

    static final String[] SIDES = {N_, E_, S_, W_};
    static final double MARGIN = 20, PORT = 4;
    static final String CALL_NODE = "g0/n0", CALL_P0 = "g0/n0/p0", CALL_P1 = "g0/n0/p1";

    /** One node w x h with FIXED_POS ports p0 and p1 on the given sides (ports of one side sit at a quarter and three quarters). */
    static String callGraph(int w, int h, String side0, String side1) {
        String ports = join(callPort(0, w, h, side0, side0.equals(side1) ? 1 : 3), callPort(1, w, h, side1, side0.equals(side1) ? 3 : 1));
        String node = sz(nodeJson("n", null, ropts("PORT_CONSTRAINTS", FP), "\"ports\":[" + ports + "]"), w, h);
        return flat("", node, "");
    }

    /** Port i at the border position (quarter / 2 quarters / three quarters of the side) on the side. */
    static String callPort(int i, int w, int h, String side, int quarter) {
        double[] xy = switch (side) {
            case N_ -> new double[] {w * quarter / 4.0, -PORT};
            case S_ -> new double[] {w * quarter / 4.0, h};
            case W_ -> new double[] {-PORT, h * quarter / 4.0};
            default -> new double[] {w, h * quarter / 4.0};
        };
        return pj("n", i, side, xy);
    }

    /** The point MARGIN outside the centre of the port on its side. */
    static List<Object> outer(int w, int h, String side, int quarter) {
        double x = side.equals(W_) ? -MARGIN : side.equals(E_) ? w + MARGIN : w * quarter / 4.0 + PORT / 2;
        double y = side.equals(N_) ? -MARGIN : side.equals(S_) ? h + MARGIN : h * quarter / 4.0 + PORT / 2;
        return vec(x, y);
    }

    static List<Object> vec(double x, double y) {
        return S("vector", hex(x), hex(y));
    }

    static List<Object> dv(double d) {
        return S("double", hex(d));
    }

    static List<Object> port(String path) {
        return S("port", path);
    }

    static List<Object> en(String type, String name) {
        return S("enum", type + "." + name);
    }

    static List<Object> pts(double... xy) {
        List<Object> l = new ArrayList<>();
        requirePairs(xy.length);
        for (int i = 0; i + 1 < xy.length; i += 2) {
            l.add(S(hex(xy[i]), hex(xy[i + 1])));
        }
        return l;
    }

    static List<Object> rc(double top, double right, double bottom, double left) {
        return S("rectangle", hex(top), hex(right), hex(bottom), hex(left));
    }

    static List<Object> nubs(boolean clamped, int dim, double... xy) {
        return S("nubs", clamped, dim, pts(xy));
    }

    /** calls/<cls>/<method>-<name>: importGraph of the inline graph, the pre steps, then the call. */
    @SafeVarargs
    static void callRow(List<Spec> out, String cls, String method, String name, String elk, List<Object>... args) {
        callAfter(out, cls, method, name, elk, List.of(), args);
    }

    @SafeVarargs
    static void callAfter(List<Spec> out, String cls, String method, String name, String elk, List<List<Object>> pre, List<Object>... args) {
        List<Object> callStep = S("call", cls + "." + method);
        callStep.addAll(Arrays.asList(args));
        List<List<Object>> st = new ArrayList<>(List.of(imp(null)));
        st.addAll(pre);
        st.add(callStep);
        out.add(new Spec("calls/" + cls + "/" + method + "-" + name, "calls", null, () -> ElkGraphJson.forGraph(elk).toElk(), null,
                new TreeMap<>(), null, new ArrayList<Object>(st)));
    }

    /** One node 100 x 60 with a port on every side, each further outside than the last (margins 4, 8, 12, 16 after the margin calculator). */
    static String marginGraph() {
        String ports = join(pj("n", 0, N_, new double[] {48, -4}), pj("n", 1, E_, new double[] {104, 28}),
                pj("n", 2, S_, new double[] {48, 68}), pj("n", 3, W_, new double[] {-16, 28}));
        return flat("", sz(nodeJson("n", null, ropts("PORT_CONSTRAINTS", FP), "\"ports\":[" + ports + "]"), 100, 60), "");
    }

    static String lowerSide(String side) {
        return side.toLowerCase(Locale.ROOT);
    }

    static void callSpecs(List<Spec> out) {
        int[][] sizes = {{100, 60}, {240, 140}};
        for (int[] sz : sizes) {
            int w = sz[0], h = sz[1];
            String size = w + "x" + h;
            for (int a = 0; a < 4; a++) {
                String sa = SIDES[a], next = SIDES[(a + 1) % 4];
                String sideElk = callGraph(w, h, sa, sa);
                String suffix = lowerSide(sa) + "-" + size;
                callRow(out, "NubsSelfLoop", "createSideSelfLoop", "side-" + suffix, sideElk, port(CALL_P0), port(CALL_P1), dv(15));
                callRow(out, "NubsSelfLoop", "createCornerSelfLoop", "corner-" + suffix, callGraph(w, h, sa, next), port(CALL_P0),
                        port(CALL_P1), dv(12), dv(18));
                // across (two corners), three sides (three corners), four sides (a full ring back to the side)
                for (int corners = 2; corners <= 4; corners++) {
                    String target = SIDES[(a + corners) % 4];
                    List<Object> ring = new ArrayList<>();
                    double[][] c = {{w + MARGIN, -MARGIN}, {w + MARGIN, h + MARGIN}, {-MARGIN, h + MARGIN}, {-MARGIN, -MARGIN}};
                    for (int k = 0; k < corners; k++) {
                        ring.add(S(hex(c[(a + k) % 4][0]), hex(c[(a + k) % 4][1])));
                    }
                    int tq = target.equals(sa) ? 3 : 1, sq = target.equals(sa) ? 1 : 3;
                    String method = corners == 2 ? "createAcrossSelfLoop" : corners == 3 ? "createThreeSideSelfLoop" : "createFourSideSelfLoop";
                    String kind = corners == 2 ? "across" : corners == 3 ? "three-side" : "four-side";
                    callRow(out, "NubsSelfLoop", method, kind + "-" + suffix, callGraph(w, h, sa, target), port(CALL_P0), port(CALL_P1),
                            outer(w, h, sa, sq), S("vectors", ring), outer(w, h, target, tq));
                }
            }
        }
        String g = callGraph(100, 60, N_, S_);
        double[][] lines = {{0, 0, 10, 10, 0, 10, 10, 0}, {0, 0, 10, 0, 0, 5, 10, 5}, {1, 2, 4, 8, -3, 5, 9, -7}};
        for (int i = 0; i < lines.length; i++) {
            double[] l = lines[i];
            callRow(out, "SplinesMath", "intersect", "points-" + i, g, vec(l[0], l[1]), vec(l[2], l[3]), vec(l[4], l[5]), vec(l[6], l[7]));
        }
        double[][] dirs = {{0, 0, 20, 10, 0.5, 2.5}, {5, 5, 25, -15, 0.0, 1.5707963267948966}, {-4, 7, 12, 3, 3.0, 4.5}};
        for (int i = 0; i < dirs.length; i++) {
            double[] d = dirs[i];
            callRow(out, "SplinesMath", "intersect", "directions-" + i, g, vec(d[0], d[1]), vec(d[2], d[3]), dv(d[4]), dv(d[5]));
        }
        double[][] angles = {{1, 0, 0, 1}, {3, 4, -3, 4}, {2, 1, 2, 1}};
        for (int i = 0; i < angles.length; i++) {
            double[] v = angles[i];
            callRow(out, "SplinesMath", "innerAngle", "vectors-" + i, g, vec(v[0], v[1]), vec(v[2], v[3]));
        }
        double[][] dirPairs = {{0.5, 2.0}, {3.0, 0.25}, {1.0, 1.0}};
        for (int i = 0; i < dirPairs.length; i++) {
            callRow(out, "SplinesMath", "innerAngle", "directions-" + i, g, dv(dirPairs[i][0]), dv(dirPairs[i][1]));
        }
        double[][] orth = {{0.0, 5, 3}, {1.5707963267948966, 2, 6}, {0.0, -4, 1}, {3.141592653589793, 7, -2}};
        for (int i = 0; i < orth.length; i++) {
            callRow(out, "SplinesMath", "lengthToOrthogonal", "case-" + i, g, dv(orth[i][0]), vec(orth[i][1], orth[i][2]));
        }
        for (String side : List.of(N_, E_, S_, W_, "UNDEFINED")) {
            callRow(out, "SplinesMath", "portSideToDirection", lowerSide(side), g, en("PortSide", side));
        }
        for (String side : SIDES) {
            callRow(out, "SplinesMath", "distPortToNodeEdge", lowerSide(side) + "-p0", g, port(CALL_P0), en("PortSide", side));
            callRow(out, "SplinesMath", "distPortToNodeEdge", lowerSide(side) + "-p1", g, port(CALL_P1), en("PortSide", side));
            callAfter(out, "SplinesMath", "getMarginOnPortSide", lowerSide(side), marginGraph(),
                    List.of(norm(), layersOf(L(CALL_NODE)), proc(INMC)), S("node", CALL_NODE), en("PortSide", side));
        }
        callRow(out, "SplinesMath", "distPortToNodeEdge", "undefined", g, port(CALL_P0), en("PortSide", "UNDEFINED"));
        callAfter(out, "SplinesMath", "getMarginOnPortSide", "undefined", marginGraph(),
                List.of(norm(), layersOf(L(CALL_NODE)), proc(INMC)), S("node", CALL_NODE), en("PortSide", "UNDEFINED"));
        int[][] ints = {{5, 3, 8}, {5, 8, 3}, {2, 3, 8}, {3, 3, 8}, {9, 3, 8}};
        for (int i = 0; i < ints.length; i++) {
            callRow(out, "SplinesMath", "isBetween", "int-" + i, g, S("int", ints[i][0]), S("int", ints[i][1]), S("int", ints[i][2]));
        }
        double[][] doubles = {{5, 3, 8}, {5, 8, 3}, {2, 3, 8}, {3.0000001, 3, 8}, {8, 3, 8}, {9.5, 8, 3}};
        for (int i = 0; i < doubles.length; i++) {
            callRow(out, "SplinesMath", "isBetween", "double-" + i, g, dv(doubles[i][0]), dv(doubles[i][1]), dv(doubles[i][2]));
        }
        double[][] rects = {{0, 10, 20, 0}, {-5, 8, 12, -3}, {3, 3, 3, 3}};
        for (int i = 0; i < rects.length; i++) {
            double[] r = rects[i];
            callRow(out, "Rectangle", "union", "vector-" + i, g, rc(r[0], r[1], r[2], r[3]), vec(15 - 9 * i, -7 + 12 * i));
            callRow(out, "Rectangle", "union", "rectangles-" + i, g, rc(r[0], r[1], r[2], r[3]), rc(r[0] + 2, r[1] + 9, r[2] + 4, r[3] - 5));
            callRow(out, "Rectangle", "enlarge", "case-" + i, g, rc(r[0], r[1], r[2], r[3]), dv(2.5 * (i + 1)));
            callRow(out, "Rectangle", "toNodeMargins", "case-" + i, g, rc(r[0] - 6, r[1] + 7, r[2] + 8, r[3] - 9), S("node", CALL_NODE));
        }
        for (String side : List.of(N_, E_, S_, W_, "UNDEFINED")) {
            callRow(out, "Rectangle", "getFromPortSide", lowerSide(side), g, rc(-2, 14, 9, -6), en("PortSide", side));
        }
        double[][] chains = {{0, 0, 10, 0, 20, 10, 30, 10, 40, 0}, {0, 0, 5, 20, 15, 25, 30, 5, 45, -10, 60, 15, 80, 0},
            {0, 10, 12, 30, 24, 0, 36, 30, 48, 0, 60, 30}};
        for (int i = 0; i < chains.length; i++) {
            callRow(out, "NubSpline", "generateDerivedNUBS", "chain-" + i, g, nubs(true, 3, chains[i]));
            callRow(out, "NubSpline", "generateInvertedNUBS", "chain-" + i, g, nubs(true, 3, chains[i]));
            callRow(out, "NubSpline", "toBezier", "chain-" + i, g, nubs(true, 3, chains[i]));
            for (double t : new double[] {0.0, 0.5, 1.0}) {
                callRow(out, "NubSpline", "getPointOnCurve", "chain-" + i + "-t" + t, g, nubs(true, 3, chains[i]), dv(t));
            }
        }
        callRow(out, "NubSpline", "generateDerivedNUBS", "unclamped", g, nubs(false, 3, chains[0]));
        callRow(out, "NubSpline", "toBezier", "unclamped", g, nubs(false, 3, chains[1]));
    }

    // Group sites and the T13 calls (R12): one row per scenario of plans/layered-edge-routing/unreached.md. The carriers are
    // chain-forced like 7c S13 / 7d S12 (no SELF_LOOP_PREPROCESSOR, the interactive plan A, a processor outside its plan).

    /** Plan A: the plan of a router under the interactive minimizer and placer (explicit x / y fix the order and the coordinates). */
    @SuppressWarnings("unchecked")
    static List<Object> planA(EdgeRouting r, String stop) {
        List<Object> st = chain("", r, stop, null);
        st.removeIf(s -> ((List<Object>) s).contains("TWO_SIDED_GREEDY_SWITCH"));
        st.stream().map(s -> (List<Object>) s).filter(s -> s.get(0).equals("runPhase") && (s.get(1).equals(P3) || s.get(1).equals(P4)))
                .forEach(s -> s.set(2, "INTERACTIVE"));
        return st;
    }

    static void site(List<Spec> out, String id, String elk, String target, List<Object> st) {
        st.add(dump());
        out.add(new Spec("sites/" + id, "sites", null, () -> ElkGraphJson.forGraph(elk).toElk(), target, new TreeMap<>(), null, st));
    }

    /** The two-column carriers: nodes "id@y/h" (x 0 left, 100 right; a trailing p adds one FIXED_SIDE port), edges "a>b". */
    static String og(String ro, String left, String right, String edges) {
        List<String> kids = new ArrayList<>();
        for (int col = 0; col < 2; col++) {
            for (String t : (col == 0 ? left : right).split(" ")) {
                boolean p = t.endsWith("p");
                String[] a = t.substring(0, t.length() - (p ? 1 : 0)).split("[@/]");
                double[] xy = {100 * col, parseDoubleArg("y", a[1])};
                kids.add(sz(p ? pnode(a[0], FS, xy, col == 0 ? E_ : W_) : nodeJson(a[0], xy, null, null), 30, parseIntArg("height", a[2])));
            }
        }
        return flat(ro, String.join(",", kids), eds(edges.split(" ")));
    }

    /** S9: the external-chain graph with explicit port positions under the constraint (ports W E N N S S, or N and S only plus a normal node at each end). */
    static String gFixed(String pc, boolean ns) {
        double[][] xy = {{-4, 60}, {300, 140}, {100, -4}, {200, -4}, {100, 200}, {200, 200}};
        String[] sides = {W_, E_, N_, N_, S_, S_};
        List<String> ports = new ArrayList<>();
        for (int i = ns ? 2 : 0; i < 6; i += ns ? 3 : 1) {
            ports.add(pj("T", ports.size(), sides[i], xy[i]));
        }
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40)) + (ns ? "," + join(at("s0", 0, 40), at("t0", 240, 40)) : "");
        String edges = ns ? eds("T.p0>c0", "s0>c0", "c0>c1", "c1>c2", "c2>c3", "c3>T.p1", "c3>t0")
                : eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5");
        return hier(rr(EdgeRouting.ORTHOGONAL), String.join(",", ports), kids, edges).replace("\"FIXED_SIDE\"", "\"" + pc + "\"");
    }

    static void siteSpecs(List<Spec> out) {
        EdgeRouting ortho = EdgeRouting.ORTHOGONAL, spl = EdgeRouting.SPLINES;
        java.util.function.BiFunction<String, double[], String> b4 = (id, yh) -> sz(pnode(id, FS, new double[] {100, yh[0]}, W_, E_, E_, W_), 30, (int) yh[1]);
        String[][] a = {
            {"OrthogonalRoutingGenerator/crossedPair", "a@0/30 b@50/30", "c@0/30 d@50/30", "a>d b>c"},
            {"HyperEdgeSegmentSplitter/twoCycles", "L0@0/30 L1@50/30 L2@200/30 L3@250/30", "R0@0/30 R1@50/30 R2@200/30 R3@250/30", "L0>R1 L1>R0 L2>R3 L3>R2"},
            {"HyperEdgeCycleDetector/criticalOutNoCriticalIn", "a0@40/30 a1@160/30", "b0@40/30 b1@170/10", "a0>b1 a1>b1 a1>b0"},
            {"HyperEdgeSegmentSplitter/hyperedgeSplitsRegular", "a0@5/20 a1@80/30p", "b0@-5/50p b1@75/50p b2@165/30p", "a0>b1.p0 a1.p0>b0.p0 a1.p0>b2.p0"},
            {"HyperEdgeSegmentSplitter/areaRatingFewerDependencies", "a0@45/40 a1@260/10", "b0@40/50 b1@140/50p b2@210/10 b3@240/50p", "a0>b1.p0 a0>b3.p0 a1>b0 a0>b2"},
            {"HyperEdgeSegmentSplitter/areaRatingFewerCrossings", "a0@100/30p a1@150/30p a2@250/30", "b0@100/30p b1@155/20p b2@200/30p b3@255/20p",
                "a0.p0>b1.p0 a1.p0>b0.p0 a1.p0>b2.p0 a2>b1.p0 a2>b2.p0 a0.p0>b3.p0"},
            {"HyperEdgeSegmentSplitter/denseCycles", "a0@-5/40 a1@50/30p a2@100/30p a3@155/20p", "b0@0/40 b1@65/10p b2@115/10p b3@155/30 b4@255/30",
                "a0>b0 a0>b1.p0 a0>b2.p0 a0>b3 a1.p0>b2.p0 a1.p0>b3 a2.p0>b1.p0 a3.p0>b0 a3.p0>b1.p0 a2.p0>b4"},
            // S15: a positive-weight dependency cycle between four spline segments (uniform4), and a draw between two equal outflows (tie; seeds 1 and 4096 pick differently)
            {"SplineEdgeRouter/dependencyCycle/uniform4", "l0@0/20 l1@40/20 l2@80/20 l3@120/20", "r0@0/20 r1@40/20 r2@80/20 r3@120/20", "l0>r3 l1>r2 l2>r0 l3>r1"},
            {"SplineEdgeRouter/dependencyCycle/tie/seed1", "l0@0/20 l1@200/20 l2@240/20 l3@280/20", "r0@80/20 r1@200/20 r2@240/20 r3@320/20", "l0>r2 l1>r3 l2>r0 l3>r1"},
            {"SplineEdgeRouter/dependencyCycle/tie/seed4096", "l0@0/20 l1@200/20 l2@240/20 l3@280/20", "r0@80/20 r1@200/20 r2@240/20 r3@320/20", "l0>r2 l1>r3 l2>r0 l3>r1"}};
        for (String[] r : a) {
            boolean spline = r[0].startsWith("Spline");
            String seed = r[0].contains("/seed") ? r[0].substring(r[0].indexOf("/seed") + 5) : "";
            site(out, r[0], og(spline ? seed.isEmpty() ? rr(spl) : rr(spl, "RANDOM_SEED", seed) : rr(ortho), r[1], r[2], r[3]), null, planA(spline ? spl : ortho, "P5"));
        }
        // Sc3: one source port feeding two FIXED_POS WEST ports at the same offset
        String fp = ropts("PORT_CONSTRAINTS", FP), r0 = "\"ports\":[" + pj("R0", 1, W_, new double[] {-4, 8}) + "," + pj("R0", 2, W_, new double[] {-4, 8}) + "]";
        site(out, "HyperEdgeSegment/equalPortPositions", flat(rr(ortho), join(nodeJson("L0", new double[] {0, 0}, fp, "\"ports\":[" + pj("L0", 0, E_, new double[] {30, 13}) + "]"),
                nodeJson("R0", new double[] {100, 60}, fp, r0)), eds("L0.p0>R0.p1", "L0.p0>R0.p2")), null, planA(ortho, "P5"));
        // S16: two in-layer segments without a left port (the WEST outputs of b2 and b3); one has two outgoing dependencies
        site(out, "SplineEdgeRouter/rightwardNesting", flat(rr(spl), join(b4.apply("b2", new double[] {160, 60}), at("a2", 0, 0), at("e2", 0, 260), b4.apply("b3", new double[] {210, 40}), at("a3", 0, 40), at("e3", 0, 110)),
                eds("a2>b2.p0", "b2.p3>e2", "a3>b3.p0", "b3.p3>e3")), null, planA(spl, "P5"));
        // S9-S11: hierarchical port positions and empty layers
        for (String[] v : new String[][] {{"fixedPos", FP}, {"fixedRatio", "FIXED_RATIO"}, {"northSouth", FP}}) {
            site(out, "HierarchicalPortPosition/fixedCoordinates/" + v[0], gFixed(v[1], v[0].equals("northSouth")), "T", chain("e", ortho, HPPP, "T"));
        }
        site(out, "HierarchicalPortPosition/emptyGraph", hier("", "", "", ""), "T", steps(imp("T"), norm(), proc(HPPP)));
        for (String m : new String[] {LSGHC, HDM}) {
            site(out, "EmptyLayer/" + (m.equals(HDM) ? "merger" : "layerSize"), flat(rr(ortho), join(plain("a"), plain("b")), eds("a>b")), null,
                    steps(imp(null), norm(), layersOf(L("g0/n0"), L(), L("g0/n1")), proc(m)));
        }
        // S12: parallel long edges sharing both ports; the merger runs outside the SPLINES plan (after INNERMOST_NODE_MARGIN_CALCULATOR)
        String hm = flat(rr(spl, MERGE_EDGES, "true"), join(pnode("a", FS, null, E_), plain("m"), pnode("x", FS, null, W_)), eds("a.p0>m", "m>x.p0", "a.p0>x.p0", "a.p0>x.p0"));
        for (String stop : new String[] {INMC, FSBC}) {
            List<Object> st = chain("h", spl, stop, null);
            st.add(st.indexOf(proc(INMC)) + 1, proc(HDM));
            site(out, "HyperedgeMerger/parallelLongEdges/" + (stop.equals(INMC) ? "merger" : "splines"), hm, null, st);
        }
        // S13: SELF_LOOP_PREPROCESSOR is not in the plan: b keeps an east-east loop (its layer is wider than b), d a north-north loop
        for (EdgeRouting r : ROUTINGS) {
            site(out, "SelfLoop/" + r.name().toLowerCase(Locale.ROOT), flat(rr(r), join(plain("a"), pnode("b", FS, null, E_, E_), sz(plain("w"), 100, 30), plain("c"), pnode("d", FS, null, N_, N_)),
                    eds("a>b", "a>w", "b>c", "w>c", "c>d", "b.p0>b.p1", "d.p0>d.p1")), null, chain("n", r, r == spl ? "P5" : NSPP, null));
        }
        // S14: the compaction arms of FinalSplineBendpointsCalculator read the option only
        String ro = rr(spl, SPLINES_MODE, "SLOPPY", "COMPACTION_POST_COMPACTION_STRATEGY", "LEFT");
        site(out, "FinalSplineBendpoints/compaction/near", gLong(ro), null, chain("", spl, FSBC, null));
        site(out, "FinalSplineBendpoints/compaction/far", gFan(ro), null, chain("", spl, FSBC, null));
        splitterArms(out);
    }

    /** Two 30 x 400 FIXED_POS nodes L (x 0) and R (x 100) at y 0 with EAST / WEST ports p0.. at the given y (4 x 4: a segment coordinate is y + 2). */
    static String tall(double[] ly, double[] ry, String edges) {
        String[] kids = new String[2];
        for (int col = 0; col < 2; col++) {
            String id = col == 0 ? "L" : "R";
            double[] ys = col == 0 ? ly : ry;
            List<String> ports = new ArrayList<>();
            for (int i = 0; i < ys.length; i++) {
                ports.add(pj(id, i, col == 0 ? E_ : W_, new double[] {col == 0 ? 30 : -4, ys[i]}));
            }
            kids[col] = sz(nodeJson(id, new double[] {100 * col, 0}, ropts("PORT_CONSTRAINTS", FP), "\"ports\":[" + String.join(",", ports) + "]"), 30, 400);
        }
        return flat(rr(EdgeRouting.ORTHOGONAL), join(kids), eds(edges.split(" ")));
    }

    static double[] thrice(double... v) {
        double[] r = new double[3 * v.length];
        for (int i = 0; i < r.length; i++) {
            r[i] = v[i % v.length];
        }
        return r;
    }

    /** n edges L.p<i> > R.p<i> (straight), or the pairs L.p<2i> > R.p<2i+1>, L.p<2i+1> > R.p<2i> (crossed). */
    static String pairs(int n, boolean crossed) {
        List<String> e = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            e.add("L.p" + i + ">R.p" + (crossed ? i ^ 1 : i));
        }
        return String.join(" ", e);
    }

    /**
     * layered-evidence-gaps T3 (#49): the three HyperEdgeSegmentSplitter arms plans/layered-edge-routing/unreached.md left Medium, each reached
     * through plan A (HyperEdgeSegmentSplitter.java:228 no reachable free area; :398 / :404 a new area dropped by rounding).
     * noFreeArea: two segments with equal incoming and equal outgoing coordinates (unbounded: no other coordinate, so the threshold is
     * 0.2 x Double.MAX_VALUE; finite: a third pair 200 below; consumed: three identical critical 2-cycles use up the only area).
     * areaStartRounding / areaEndRounding: a critical 2-cycle whose coordinates (55.4, 218.64999999999998 against 186, 22.750000000000004;
     * negated for the end arm) make the used area [88.05, 153.35] exactly four thresholds (32.65) wide while fl(centre - T) is one ulp below
     * its start (resp. fl(centre + T) one ulp above its end); consumed: three such cycles, where the bend points depend on the dropped area.
     */
    static void splitterArms(List<Spec> out) {
        EdgeRouting ortho = EdgeRouting.ORTHOGONAL;
        String c = "HyperEdgeSegmentSplitter/";
        double[] sl = {53.4, 216.64999999999998}, sr = {20.750000000000004, 184}, el = {-57.4, -220.64999999999998}, er = {-24.750000000000004, -188};
        site(out, c + "noFreeArea/unbounded", tall(new double[] {13, 13}, new double[] {68, 68}, pairs(2, false)), null, planA(ortho, "P5"));
        site(out, c + "noFreeArea/finite", tall(new double[] {13, 13, 213}, new double[] {18, 18, 218}, pairs(3, false)), null, planA(ortho, "P5"));
        site(out, c + "noFreeArea/consumed", tall(thrice(10, 110), thrice(110, 10), pairs(6, false)), null, planA(ortho, "P5"));
        site(out, c + "areaStartRounding/single", tall(sl, sr, pairs(2, true)), null, planA(ortho, "P5"));
        site(out, c + "areaStartRounding/consumed", tall(thrice(sl), thrice(sr), pairs(6, true)), null, planA(ortho, "P5"));
        site(out, c + "areaEndRounding/single", tall(el, er, pairs(2, true)), null, planA(ortho, "P5"));
        site(out, c + "areaEndRounding/consumed", tall(thrice(el), thrice(er), pairs(6, true)), null, planA(ortho, "P5"));
    }

    /** calls/<id>: importGraph of the inline graph, then the call. */
    @SafeVarargs
    static void cx(List<Spec> out, String id, String call, String elk, List<Object>... args) {
        List<Object> c = S("call", call);
        c.addAll(Arrays.asList(args));
        out.add(new Spec("calls/" + id, "calls", null, () -> ElkGraphJson.forGraph(elk).toElk(), null, new TreeMap<>(), null, steps(imp(null), c)));
    }

    static void moreCalls(List<Spec> out) {
        String g = callGraph(100, 60, N_, S_);
        // S17: the four extreme-point statics on four control polygons (maxRecursion 10; 1 and 0 on a few)
        double[][] polys = {{0, 80, 30, 40, 60, 10, 40, 30, 80, 70, 120, 90}, {100, 0, 60, 30, 20, 60, 40, 40, 80, 20, 120, 10},
            {0, 0, 10, 10, 10, 10, 30, 5, 50, 30, 60, 40}, {0, 0, 10, 10, 20, 25, 30, 40, 50, 60, 60, 90}};
        String[] ext = {"getFirstVerticalPoint", "getLastVerticalPoint", "getFirstHorizontalPoint", "getLastHorizontalPoint"};
        List<int[]> runs = new ArrayList<>(List.of(new int[] {0, 0, 1}, new int[] {0, 0, 0}, new int[] {3, 1, 1}, new int[] {1, 2, 0}));
        for (int m = 0; m < 4; m++) {
            for (int p = 0; p < (m % 3 == 0 ? 4 : 3); p++) {
                runs.add(new int[] {m, p, 10});
            }
        }
        runs.forEach(r -> cx(out, "NubSpline/extremePoints/" + ext[r[0]] + "-p" + (r[1] + 1) + "-r" + r[2], "NubSpline." + ext[r[0]], g, nubs(true, 3, polys[r[1]]),
                dv(1e-3), S("int", r[2])));
        cx(out, "NubSpline/extremePoints/getPointOnCurve-p1-modify", "NubSpline.getPointOnCurve", g, nubs(true, 3, polys[0]), dv(0.5), S("boolean", true));
        // S18: paddings, an unclamped insertion and the nice curve
        double[][] pad = {{10, 5}, {0, 0, 10, 5}, {0, 0, 10, 5, 20, 0}};
        for (int k = 0; k < 3; k++) {
            cx(out, "NubSpline/construction/padded-" + (k + 1) + "pt", "NubSpline.toBezier", g, nubs(true, 3, pad[k]));
        }
        cx(out, "NubSpline/construction/getPointOnCurve-unclamped", "NubSpline.getPointOnCurve", g, nubs(false, 3, 0, 0, 5, 20, 15, 25, 30, 5, 45, -10, 60, 15, 80, 0), dv(0.45));
        cx(out, "NubSpline/construction/niceCurve", "NubSpline.generateNiceCurve", g);
        // S19: Rectangle extents (a node at 12, 7 of size 44 x 26 against a disjoint, a containing and an overlapping rectangle)
        String gn = flat("", sz(nodeJson("n", new double[] {12, 7}, null, null), 44, 26), "");
        double[][] with = {{100, 200, 140, 150}, {0, 100, 60, 0}, {-5, 30, 20, -8}}, rects = {{0, 10, 20, 0}, {-5, 8, 12, -3}, {3, 3, 3, 3}};
        for (int i = 0; i < 3; i++) {
            double[] u = with[i], r = rects[i];
            cx(out, "Rectangle/extents/union-node-" + i, "Rectangle.union", gn, rc(u[0], u[1], u[2], u[3]), S("node", CALL_NODE));
            cx(out, "Rectangle/extents/getHeight-" + i, "Rectangle.getHeight", g, rc(r[0], r[1], r[2], r[3]));
            cx(out, "Rectangle/extents/getWidth-" + i, "Rectangle.getWidth", g, rc(r[0], r[1], r[2], r[3]));
        }
        // S20: corner self loops on ports whose side is UNDEFINED (no port.side, free constraints); the second row gives the source a NORTH side
        for (String north : new String[] {"", "-northTarget"}) {
            String ports = join(pj("n", 0, north.isEmpty() ? null : N_, new double[] {100, 15}), pj("n", 1, null, new double[] {100, 45}));
            cx(out, "NubsSelfLoop/createCornerSelfLoop-undefined" + north, "NubsSelfLoop.createCornerSelfLoop",
                    flat("", sz(nodeJson("n", null, null, "\"ports\":[" + ports + "]"), 100, 60), ""), port(CALL_P0), port(CALL_P1), dv(12), dv(18));
        }
    }

    // Cross check: every scenario replayed as a pipeline row must reproduce the step row (ROUTING_CROSSCHECK=1)

    static void crossCheck(List<Spec> specs) {
        for (Spec s : specs) {
            String[] c = CROSS.get(s.id());
            if (c == null || (FILTER != null && !s.id().contains(FILTER))) {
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
                if ("v".equals(System.getenv("ROUTING_CROSSCHECK"))) {
                    System.err.println("pipeline prefix of " + s.id() + ": " + r.prefix() + "\nsteps " + json(s.steps()));
                }
            } catch (RuntimeException e) {
                if ("v".equals(System.getenv("ROUTING_CROSSCHECK"))) {
                    e.printStackTrace();
                }
                throw new LayeredRoutingVectors.Bug("cross check " + s.id() + ": " + e);
            }
            for (String key : List.of("layers", "layerless", "ports", "edges", "geometry")) {
                String a = json(step.get(key)), b = json(pipeline.get(key));
                if (!a.equals(b)) {
                    throw new LayeredRoutingVectors.Bug("cross check " + s.id() + ": " + key + " differs\n" + clip(a, b) + "\n" + clip(b, a));
                }
            }
        }
        System.err.println("cross check ok");
    }

    // Build and main

    static final String FILTER = System.getenv("ROUTING_FILTER");
    static final boolean MARKERS = System.getenv("ROUTING_MARKERS") != null;
    static final boolean DISCOVER = System.getenv("ROUTING_DISCOVER") != null;
    static final boolean CROSSCHECK = System.getenv("ROUTING_CROSSCHECK") != null;

    static String fileText(Map<String, Integer> counts, List<Row> rows) {
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredRoutingVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        return out.append("  ]\n}\n").toString();
    }

    /** Records every row; returns the two output files by name. */
    static Map<String, String> buildAll() {
        RAN.clear();
        CALLED.clear();
        REFUSED_ROWS.clear();
        NOT_IN_PLAN.clear();
        ORACLE_THROWN.clear();
        FAMILIES.clear();
        CROSS.clear();
        buildProcessorNames();
        List<Spec> specs = new ArrayList<>();
        modelSpecs(specs);
        scenarioSpecs(specs);
        siteSpecs(specs);
        callSpecs(specs);
        moreCalls(specs);
        if (CROSSCHECK) {
            crossCheck(specs);
        }
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String group : List.of("models", "scenarios", "sites", "calls")) {
            counts.put(group, 0);
        }
        List<Row> rows = new ArrayList<>();
        for (Spec s : specs) {
            if (!ids.add(s.id())) {
                throw new IllegalStateException("duplicate row id " + s.id());
            }
            if (FILTER != null && !s.id().contains(FILTER)) {
                continue;
            }
            if (TRACE) {
                System.err.println("row " + s.id());
            }
            if (MARKERS) {
                System.out.println("ROW " + s.id());
                System.out.flush();
            }
            try {
                rows.add(buildRow(s));
            } catch (LayeredRoutingVectors.Refusal r) {
                String[] parts = s.id().split("/");
                String key = parts[1] + "/" + parts[2] + "/" + r.member;
                if (DISCOVER) {
                    System.err.println("DISCOVER refusal " + key + (REFUSAL_CATEGORIES.contains(r.member) ? "" : "  OUTSIDE R1"));
                } else if (!s.group().equals("models") || !ACCEPTED_REFUSALS.contains(key)
                        || !REFUSAL_CATEGORIES.contains(r.member)) {
                    throw r;
                }
                REFUSED_ROWS.merge(key, 1, Integer::sum);
                continue;
            } catch (LayeredRoutingVectors.NotInPlan e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                NOT_IN_PLAN.merge(s.id().split("/")[3], 1, Integer::sum);
                continue;
            } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
                // The oracle itself throws (no result to port): only the levels listed in ORACLE_THROWS are skipped.
                String[] parts = s.id().split("/");
                String key = parts[1] + "/" + parts[2] + "/" + e.getClass().getSimpleName() + "@"
                        + e.getStackTrace()[0].getClassName().replaceAll(".*[.$]", "");
                if (DISCOVER) {
                    System.err.println("DISCOVER oracle throws " + key);
                } else if (!s.group().equals("models") || !ORACLE_THROWS.contains(key)) {
                    throw e;
                }
                ORACLE_THROWN.merge(key, 1, Integer::sum);
                continue;
            } catch (org.eclipse.elk.core.UnsupportedConfigurationException e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                System.err.println("skipped row " + s.id().substring("models/".length()) + " (oracle throws "
                        + "UnsupportedConfigurationException: " + e.getMessage() + ")");
                continue;
            }
            counts.merge(s.group(), 1, Integer::sum);
        }
        if (FILTER == null) {
            checkCoverage();
        }
        System.err.println("max BFS_NODE_ORDER sources " + maxBfsSources);
        REFUSED_ROWS.forEach((k, n) -> System.err.println("refused (accepted) " + n + " rows: " + k));
        NOT_IN_PLAN.forEach((k, n) -> System.err.println("stop not in the algorithm (skipped) " + n + " rows: " + k));
        ORACLE_THROWN.forEach((k, n) -> System.err.println("oracle throws (accepted, skipped) " + n + " rows: " + k));
        List<Row> models = rows.stream().filter(r -> r.group().equals("models")).toList();
        List<Row> steps = rows.stream().filter(r -> !r.group().equals("models")).toList();
        if (System.getenv("ROUTING_STATS") != null) {
            Map<String, Long> bytes = new TreeMap<>();
            for (Row r : rows) {
                String[] p = r.id().split("/");
                bytes.merge(p.length > 4 ? p[3] + "/" + p[4].replaceAll("-.*", "") : p[0] + "/" + p[1], (long) r.json().length(), Long::sum);
                bytes.merge(p.length > 4 ? "model " + p[1] : "x", (long) r.json().length(), Long::sum);
                bytes.merge(p.length > 4 ? "variant " + (p[4].contains("-") ? p[4].substring(p[4].indexOf('-') + 1) : "base") : "x", (long) r.json().length(), Long::sum);
            }
            bytes.forEach((kind, v) -> System.err.println("STATS " + v + " " + kind));
        }
        System.err.println("rows " + rows.size() + " " + counts);
        Map<String, Integer> modelCounts = new LinkedHashMap<>(), stepCounts = new LinkedHashMap<>();
        modelCounts.put("models", counts.get("models"));
        stepCounts.put("scenarios", counts.get("scenarios"));
        stepCounts.put("sites", counts.get("sites"));
        stepCounts.put("calls", counts.get("calls"));
        Map<String, String> files = new LinkedHashMap<>();
        files.put(OUTPUT_MODELS, fileText(modelCounts, models));
        files.put(OUTPUT_STEPS, fileText(stepCounts, steps));
        return files;
    }

    /** R2 coverage: every router, option family and 7e processor has a scenario row; every named method has a call row. */
    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (EdgeRouting r : ROUTINGS) {
            if (!RAN.contains(P5 + "/" + r.name())) {
                missing.add(P5 + "/" + r.name());
            }
            if (FAMILIES.getOrDefault("router-" + r.name(), 0) < 2) {
                missing.add("two scenarios of router-" + r.name());
            }
        }
        for (String m : SEVEN_E) {
            if (!RAN.contains(m) || FAMILIES.getOrDefault(m, 0) < 2) {
                missing.add(m);
            }
        }
        for (String family : List.of("unnecessaryBendpoints", "splines.mode.sloppy", "splines.sloppy.layerSpacingFactor",
                "polyline.slopedEdgeZoneWidth", "spacing.edgeEdgeBetweenLayers", "spacing.edgeNodeBetweenLayers",
                "spacing.nodeNodeBetweenLayers", "feedbackEdges")) {
            if (FAMILIES.getOrDefault(family, 0) < 2) {
                missing.add("two scenarios of " + family);
            }
        }
        for (String m : List.of("NubsSelfLoop.createSideSelfLoop", "NubsSelfLoop.createCornerSelfLoop",
                "NubsSelfLoop.createAcrossSelfLoop", "NubsSelfLoop.createThreeSideSelfLoop", "NubsSelfLoop.createFourSideSelfLoop",
                "SplinesMath.intersect", "SplinesMath.innerAngle", "SplinesMath.lengthToOrthogonal", "SplinesMath.portSideToDirection",
                "SplinesMath.distPortToNodeEdge", "SplinesMath.isBetween", "SplinesMath.getMarginOnPortSide", "Rectangle.union",
                "Rectangle.enlarge", "Rectangle.getFromPortSide", "Rectangle.toNodeMargins", "NubSpline.getPointOnCurve",
                "NubSpline.generateDerivedNUBS", "NubSpline.generateInvertedNUBS", "NubSpline.toBezier")) {
            if (!CALLED.contains(m)) {
                missing.add(m);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row covers " + missing);
        }
        System.err.println("skipped levels and stops are listed above; row timeouts: 0 (a timeout stops the recording)");
    }
}
