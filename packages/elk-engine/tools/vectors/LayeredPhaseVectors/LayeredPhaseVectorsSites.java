// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 7 of the recorder tools/vectors/LayeredPhaseVectors.java (issue #143):
// group sites.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredPhaseVectorsSites extends LayeredPhaseVectorsScenarios {

    // ------------------------------------------------------------------------------------------------------------
    // Group sites (mission 7b, T11): one oracle step scenario per group of 7b branches the generic replay leaves untaken
    // (plans/layered-cycles-layers/unreached.md, S1-S16). Same interpreter and row shape as the scenarios group.

    @SafeVarargs
    static void site(String id, String elk, List<Object>... stepList) {
        List<Object> st = steps(stepList);
        SCENARIOS.add(new Spec("sites/" + id, "sites", null, () -> ElkGraphJson.forGraph(elk).toElk(), (String) ((List<?>) st.get(0)).get(1),
                new TreeMap<>(), null, st));
    }

    /** n nodes prefix0..; sizes[i] = {w, h} (default 30x30), pos[i] = {x, y} or null, o[i] = option members or null. */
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

    static final String CB_ID = "CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CYCLE_BREAKING_ID";
    static String moNodesAndEdges() {
        return ropts("CONSIDER_MODEL_ORDER_STRATEGY", "NODES_AND_EDGES");
    }

    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING";

    /** The graph element paths by id: node and edge paths of the imported target. */
    static String np(String elk, String target, String id) {
        return bp(elk, target, "node", id);
    }

    static void siteScenarios() {
        s1GroupModelOrder();
        s2to3Breakers();
        s4ExternalPortLayerers();
        s5to9Layerers();
        s10HighDegree();
        s11to13LayerConstraints();
        s14to16Intermediate();
    }

    /**
     * S1: ten children in cycles with enforced group model order (BFS/DFS_NODE_ORDER, GREEDY_MODEL_ORDER, SCC_*), the
     * component {pw dummy, c6, pe dummy} holding two external port dummies without MODEL_ORDER.
     */
    static void s1GroupModelOrder() {
        int[] groups = {1, 2, 2, 0, 2, 0, 0, 0, 0, 0};
        String[] o = new String[groups.length];
        for (int i = 0; i < o.length; i++) {
            o[i] = ropts(CB_ID, "" + groups[i]);
        }
        String tOpts = moNodesAndEdges() + "," + ropts("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_GROUP_ORDER_STRATEGY", "ENFORCED",
                "CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_PREFERRED_SOURCE_ID", "1",
                "CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_PREFERRED_TARGET_ID", "2");
        String prio = ":PRIORITY_DIRECTION=3";
        String elk = hier(tOpts, prt("pw", "WEST") + "," + prt("pe", "EAST"), nds("c", 10, null, null, o),
                eds("c9>c0", "c0>c1", "c1>c2", "c2>c0", "c3>c4", "c4>c3", "c5>c7", "c7>c5", "c4>c5", "c3>c5", "pw>c6" + prio, "c6>pw",
                        "pe>c6" + prio, "c6>pe", "c1>c3", "c2>c8", "c7>c8", "c6>c8"));
        for (String s : List.of("BFS_NODE_ORDER", "DFS_NODE_ORDER", "GREEDY_MODEL_ORDER", "SCC_NODE_TYPE", "SCC_CONNECTIVITY")) {
            site("GroupModelOrder/cycleBreakers/" + s, elk, imp("T"), norm(), phase(P1, s), dump());
        }
    }

    /** S2 (negative PRIORITY_DIRECTION) and S3 (an interactive cycle among nodes at the same x). */
    static void s2to3Breakers() {
        String cycle = flat("", nds("n", 3, null, null), eds("n0>n1:PRIORITY_DIRECTION=2", "n1>n2:PRIORITY_DIRECTION=-1", "n2>n0"));
        site("GreedyCycleBreaker/negativePriority", cycle, imp(null), norm(), phase(P1, "GREEDY"), dump());
        double[][] pos = {{10, 10}, {50, 10}, {50, 60}, {90, 10}};
        String inter = flat("", nds("n", 4, pos, null), eds("n0>n1", "n1>n2", "n2>n1", "n1>n3", "n3>n0"));
        site("InteractiveCycleBreaker/pathCycle", inter, imp(null), norm(), phase(P1, "INTERACTIVE"), dump());
    }

    /** S4: a hierarchical target (WEST and EAST ports, seven children in a DAG with a long edge) under the model order layerers. */
    static void s4ExternalPortLayerers() {
        String elk = hier(moNodesAndEdges(), prt("pw", "WEST") + "," + prt("pe", "EAST"), nds("c", 7, null, null),
                eds("c0>c1", "c0>c2", "c1>c3", "c2>c3", "c3>c4", "c0>c4", "c2>c5", "pw>c0", "c4>pe", "c6>c3"));
        for (String l : List.of("BF_MODEL_ORDER", "DF_MODEL_ORDER", "MIN_WIDTH", "STRETCH_WIDTH")) {
            site("ModelOrderLayerers/externalPorts/" + l, elk, imp("T"), norm(), phase(P2, l), dump());
        }
        String[][] promotion = {{"MODEL_ORDER_LEFT_TO_RIGHT", "LONGEST_PATH_SOURCE"}, {"MODEL_ORDER_RIGHT_TO_LEFT", "LONGEST_PATH"}};
        for (String[] p : promotion) {
            site("ModelOrderLayerers/externalPorts/NODE_PROMOTION_" + p[0], elk, imp("T"), norm(),
                    set("g0", "LAYERING_NODE_PROMOTION_STRATEGY", E("NodePromotionStrategy", p[0])), phase(P2, p[1]),
                    proc("NODE_PROMOTION"), dump());
        }
    }

    /** S5-S9: tie breaks, empty graph, interactive spans, self-loops, MinWidth ranges. */
    static void s5to9Layerers() {
        String topo = flat("", nds("n", 6, null, null), eds("n0>n2", "n1>n2", "n0>n3", "n1>n3", "n1>n4", "n2>n5"));
        site("CoffmanGrahamLayerer/topoTies", topo, imp(null), norm(), phase(P2, "COFFMAN_GRAHAM"), dump());
        String empty = "{\"id\":\"root\",\"children\":[{\"id\":\"T\",\"width\":100,\"height\":100}]}";
        for (String l : List.of("COFFMAN_GRAHAM", "STRETCH_WIDTH", "NETWORK_SIMPLEX")) {
            site("Layerers/emptyGraph/" + l, empty, imp("T"), norm(), phase(P2, l), dump());
        }
        site("Layerers/emptyGraph/LAYER_CONSTRAINT_POSTPROCESSOR", empty, imp("T"), norm(), proc("LAYER_CONSTRAINT_POSTPROCESSOR"), dump());
        double[][] pos = {{10, 10}, {60, 60}, {35, 110}, {200, 10}, {300, 10}};
        String spans = flat("", nds("n", 5, pos, null), eds("n0>n3", "n1>n3", "n2>n3", "n3>n4", "n4>n4"));
        site("InteractiveLayerer/spansAndSelfLoop", spans, imp(null), norm(), phase(P2, "INTERACTIVE"), dump());
        String loop = flat("", nds("n", 4, null, null), eds("n0>n1", "n1>n2", "n2>n3", "n1>n1"));
        for (String l : List.of("LONGEST_PATH", "LONGEST_PATH_SOURCE", "NETWORK_SIMPLEX", "MIN_WIDTH")) {
            site("Layerers/selfLoop/" + l, loop, imp(null), norm(), phase(P2, l), dump());
        }
        double[][] sizes = {{30, 30}, {30, 20}, {30, 40}, {30, 60}, {30, 25}, {30, 35}, {30, 50}, {30, 30}, {30, 45}};
        String ranges = flat("", nds("n", 9, null, sizes), eds("n0>n1", "n0>n2", "n0>n3", "n0>n4", "n1>n5", "n2>n5", "n3>n6", "n4>n6",
                "n5>n7", "n6>n7", "n0>n7", "n7>n8"));
        String ubw = "LAYERING_MIN_WIDTH_UPPER_BOUND_ON_WIDTH", comp = "LAYERING_MIN_WIDTH_UPPER_LAYER_ESTIMATION_SCALING_FACTOR";
        site("MinWidthLayerer/ranges/negative", ranges, imp(null), norm(), set("g0", ubw, I(-1)), set("g0", comp, I(-1)),
                phase(P2, "MIN_WIDTH"), dump());
        site("MinWidthLayerer/ranges/exact", ranges, imp(null), norm(), set("g0", ubw, I(1)), set("g0", comp, I(1)),
                phase(P2, "MIN_WIDTH"), dump());
    }

    /** S10: a hub with an incoming tree of height 3, an outgoing tree of height 2 and a self-loop. */
    static void s10HighDegree() {
        String elk = flat("", nds("n", 7, null, null),
                eds("n1>n0", "n2>n1", "n3>n2", "n0>n4", "n4>n5", "n0>n6", "n0>n0"));
        for (int h : new int[] {0, 1}) {
            site("HighDegreeNodeLayeringProcessor/treeHeight/h" + h, elk, imp(null), norm(),
                    set("g0", "HIGH_DEGREE_NODES_TREATMENT", Z(true)), set("g0", "HIGH_DEGREE_NODES_THRESHOLD", I(3)),
                    set("g0", "HIGH_DEGREE_NODES_TREE_HEIGHT", I(h)), phase(P2, "LONGEST_PATH"),
                    proc("HIGH_DEGREE_NODE_LAYER_PROCESSOR"), dump());
        }
    }

    /** S11-S13: external port positions on every side, separate-layer connection kinds, ports wired to each other. */
    static void s11to13LayerConstraints() {
        double[][] pos = {{50, 40}, {150, 90}, {100, 20}, {120, 150}};
        String sides = hier("", prt("pw", "WEST") + "," + prt("pe", "EAST") + "," + prt("pn", "NORTH") + "," + prt("ps", "SOUTH")
                + "," + prt("pw2", "WEST") + "," + prt("pe2", "EAST") + "," + prt("pn2", "NORTH"), nds("c", 4, pos, null), eds("pw>c0", "c1>pe", "pn>c2", "c3>ps", "c0>c1"));
        String positioner = "INTERACTIVE_EXTERNAL_PORT_POSITIONER";
        site("InteractiveExternalPortPositioner/sides", sides, imp("T"), norm(), proc(positioner), dump());
        // a dummy without FIRST_SEPARATE/LAST_SEPARATE and without an in-layer constraint is left where it is
        site("InteractiveExternalPortPositioner/noConstraint", sides, imp("T"), norm(),
                constraint(np(sides, "T", "pw2"), "NONE"), proc(positioner), dump());
        // n0 LS1, n1 FS1, n2 LS2, n3 FS2, n4 FIRST, n5 A, n6 B, n7 A2 (only FS1), n8 B2 (only LS1)
        String fs = ropts("LAYERING_LAYER_CONSTRAINT", "FIRST_SEPARATE"), ls = ropts("LAYERING_LAYER_CONSTRAINT", "LAST_SEPARATE");
        String sep = flat("", nds("n", 9, null, null, ls, fs, ls, fs, ropts("LAYERING_LAYER_CONSTRAINT", "FIRST")),
                eds("n1>n5", "n3>n5", "n5>n2", "n6>n0", "n1>n6", "n6>n2", "n1>n0", "n3>n4", "n1>n7", "n8>n0", "n8>n2"));
        String pre = "LAYER_CONSTRAINT_PREPROCESSOR", post = "LAYER_CONSTRAINT_POSTPROCESSOR";
        site("LayerConstraint/separateConnections/preprocess", sep, imp(null), norm(), proc(pre), dump());
        site("LayerConstraint/separateConnections/postprocess", sep, imp(null), norm(), proc(pre), phase(P2, "NETWORK_SIMPLEX"),
                proc(post), dump());
        site("LayerConstraint/separateConnections/noLastSeparate", sep, imp(null), norm(), constraint("g0/n0", "NONE"),
                constraint("g0/n2", "NONE"), proc(pre), phase(P2, "NETWORK_SIMPLEX"), proc(post), dump());
        // the dummies are hidden in port order: pw1 (FIRST_SEPARATE) first drops its incoming edge from pe2, then pe1
        // (LAST_SEPARATE) its outgoing edge to pw2, so each acceptable-edge check sees its edge
        String direct = hier(ropts("INSIDE_SELF_LOOPS_ACTIVATE", "true"), prt("pw1", "WEST") + "," + prt("pe1", "EAST") + ","
                + prt("pe2", "EAST") + "," + prt("pw2", "WEST") + "," + prt("pn", "NORTH"), nds("c", 1, null, null),
                eds("pe2>pw1:INSIDE_SELF_LOOPS_YO=true", "pe1>pw2:INSIDE_SELF_LOOPS_YO=true", "pn>c0"));
        site("LayerConstraintPreprocessor/externalPortEdges", direct, imp("T"), norm(), proc(pre), dump());
    }

    /** S14-S16: partitions without ids, transitive partition reversals, a feedback node under layer constraints. */
    static void s14to16Intermediate() {
        String none = flat(ropts("PARTITIONING_ACTIVATE", "true"), nds("n", 3, null, null), eds("n0>n1", "n1>n2"));
        site("Partition/none", none, imp(null), norm(), proc("PARTITION_PREPROCESSOR"), phase(P1, "GREEDY"),
                proc("PARTITION_MIDPROCESSOR"), dump());
        String[] part = {ropts("PARTITIONING_PARTITION", "2"), null, ropts("PARTITIONING_PARTITION", "1"), ropts("PARTITIONING_PARTITION", "1"), null};
        String trans = flat(ropts("PARTITIONING_ACTIVATE", "true"), nds("n", 5, null, null, part),
                eds("n0>n1", "n1>n2", "n0>n2:PRIORITY_DIRECTION=3", "n3>n4", "n3>n4", "n4>n1"));
        site("PartitionPreprocessor/transitive", trans, imp(null), norm(), proc("PARTITION_PREPROCESSOR"), dump());
        String fixed = ropts("PORT_CONSTRAINTS", "FIXED_SIDE");
        String ports = "\"ports\":[{\"id\":\"fe\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + pid("PORT_SIDE")
                + "\":\"EAST\"}},{\"id\":\"fw\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + pid("PORT_SIDE") + "\":\"WEST\"}}]";
        String kids = nodeJson("a", null, ropts("LAYERING_LAYER_CONSTRAINT", "FIRST"), null) + "," + nodeJson("f", null, fixed, ports) + ","
                + nodeJson("b", null, null, null) + "," + nodeJson("l", null, ropts("LAYERING_LAYER_CONSTRAINT", "LAST"), null) + ","
                + nodeJson("x", null, null, null);
        String feedback = flat("", kids, eds("a>fe", "fw>b", "b>l", "x>l"));
        String rev = "EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER";
        site("EdgeAndLayerConstraintEdgeReverser/feedbackNode/reversedEdge", feedback, imp(null), norm(),
                S("reverseEdge", bp(feedback, null, "edge", "e2")), proc(rev), dump());
        site("EdgeAndLayerConstraintEdgeReverser/feedbackNode/plain", feedback, imp(null), norm(), proc(rev), dump());
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        breakerScenarios();
        layererScenarios();
        reverserScenarios();
        layerConstraintScenarios();
        restorerScenarios();
        positionerScenarios();
        promotionScenarios();
        highDegreeScenarios();
        partitionScenarios();
        handBuilt();
        siteScenarios();
    }
}
