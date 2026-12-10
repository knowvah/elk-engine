// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 7 of the recorder tools/vectors/LayeredPhaseVectors.java (issue #143):
// the ELK JSON builders, the scenario families and the hand-built graphs.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphElement;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.CycleBreakingStrategy;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeringStrategy;
import org.eclipse.elk.alg.layered.options.NodePromotionStrategy;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredPhaseVectorsScenarios extends LayeredPhaseVectorsRows {

    // ------------------------------------------------------------------------------------------------------------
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

    static String gj(String rootOpts, int n, int[][] edges) {
        return gj(rootOpts, n, null, edges, null);
    }

    static int[][] chain(int n, int... extra) {
        int extraEdges = extra.length / 2;
        int[][] e = new int[n - 1 + extraEdges][];
        for (int i = 0; i < n - 1; i++) {
            e[i] = new int[] {i, i + 1};
        }
        for (int i = 0; i < extraEdges; i++) {
            e[n - 1 + i] = new int[] {extra[2 * i], extra[2 * i + 1]};
        }
        return e;
    }

    static double[][] line(int n, double dx, double dy) {
        double[][] p = new double[n][];
        for (int i = 0; i < n; i++) {
            p[i] = new double[] {10 + i * dx, 10 + (i % 3) * dy};
        }
        return p;
    }

    /** Baseline path of the ELK element of the given kind ("node", "edge") and id after importing the target. */
    static String bp(String elk, String target, String kind, String id) {
        LGraph g = new ElkGraphTransformer().importGraph(importTarget(ElkGraphJson.forGraph(elk).toElk(), target));
        Base b = new Base(g);
        List<String> found = new ArrayList<>();
        List<? extends LGraphElement> pool = kind.equals("node") ? b.nodes : b.edges;
        for (LGraphElement e : pool) {
            if (e.getProperty(InternalProperties.ORIGIN) instanceof ElkGraphElement o && id.equals(o.getIdentifier())) {
                found.add(b.paths.get(e));
            }
        }
        if (found.size() != 1) {
            throw new LayeredPhaseVectors.Bug("element " + kind + " " + id + " resolves to " + found);
        }
        return found.get(0);
    }

    static List<Spec> SCENARIOS;

    @SafeVarargs
    static void scn(String id, String elk, List<Object>... stepList) {
        List<Object> st = steps(stepList);
        String target = (String) ((List<?>) st.get(0)).get(1);
        SCENARIOS.add(new Spec("scenarios/" + id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), target,
                new TreeMap<>(), null, st));
    }

    static void pipelineScn(String id, String elk, String stop) {
        SCENARIOS.add(new Spec("scenarios/" + id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), null,
                opts(), stop, null));
    }

    static final int[][] CYC = {{0, 1}, {0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}, {4, 1}, {5, 5}, {3, 5}};
    static final int[][] TIE = {{0, 1}, {1, 0}, {2, 3}, {3, 2}};
    static final int[][] DAG7 = {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}, {0, 4}, {4, 5}, {2, 6}};
    static final double[][] POS6 = {{10, 10}, {110, 40}, {210, 10}, {110, 120}, {10, 90}, {260, 70}};
    static final double[][] POS7 = {{10, 10}, {110, 10}, {110, 80}, {210, 40}, {310, 40}, {410, 40}, {210, 120}};
    static final double[][] POS4 = {{10, 10}, {80, 10}, {10, 90}, {80, 90}};

    static void breakerScenarios() {
        for (CycleBreakingStrategy cb : CycleBreakingStrategy.values()) {
            String cls = cb.create().getClass().getSimpleName();
            boolean inter = cb == CycleBreakingStrategy.INTERACTIVE;
            String o = ropts("CYCLE_BREAKING_STRATEGY", cb.name());
            List<Object> run = phase("P1_CYCLE_BREAKING", cb.name());
            scn(cls + "/cycle", gj(o, 6, inter ? POS6 : null, CYC, null), imp(null), norm(), run, dump());
            scn(cls + "/chain", gj(o, 13, inter ? line(13, 40, 25) : null, chain(13, 12, 0), null), imp(null), norm(), run, dump());
            if (cb == CycleBreakingStrategy.GREEDY) {
                scn(cls + "/tie", gj(o, 4, TIE), imp(null), norm(), run, dump());
            }
            if (cb == CycleBreakingStrategy.MODEL_ORDER || cb == CycleBreakingStrategy.GREEDY_MODEL_ORDER
                    || cb == CycleBreakingStrategy.SCC_CONNECTIVITY || cb == CycleBreakingStrategy.SCC_NODE_TYPE) {
                Map<Integer, String> groups = new HashMap<>();
                for (int i = 0; i < 6; i++) {
                    groups.put(i, "\"" + pid("CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CYCLE_BREAKING_ID") + "\":\"" + (i < 3 ? 1 : 2) + "\"");
                }
                scn(cls + "/enforced-groups", gj(o, 6, null, CYC, groups), imp(null), norm(),
                        set("g0", "CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_GROUP_ORDER_STRATEGY", E("GroupOrderStrategy", "ENFORCED")),
                        set("g0/n0", "LAYERING_LAYER_CONSTRAINT", E("LayerConstraint", "FIRST_SEPARATE")),
                        set("g0/n2", "LAYERING_LAYER_CONSTRAINT", E("LayerConstraint", "FIRST")),
                        set("g0/n4", "LAYERING_LAYER_CONSTRAINT", E("LayerConstraint", "LAST")),
                        set("g0/n5", "LAYERING_LAYER_CONSTRAINT", E("LayerConstraint", "LAST_SEPARATE")), run, dump());
            }
        }
    }

    static void layererScenarios() {
        for (LayeringStrategy ls : LayeringStrategy.values()) {
            String cls = ls.create().getClass().getSimpleName();
            boolean inter = ls == LayeringStrategy.INTERACTIVE;
            String o = ropts("LAYERING_STRATEGY", ls.name());
            List<Object> run = phase("P2_LAYERING", ls.name());
            scn(cls + "/dag", gj(o, 7, inter ? POS7 : null, DAG7, null), imp(null), norm(), run, dump());
            scn(cls + "/chain", gj(o, 14, inter ? line(14, 50, 30) : null, chain(14), null), imp(null), norm(), run, dump());
        }
    }

    static List<Object> constraint(String path, String value) {
        return set(path, "LAYERING_LAYER_CONSTRAINT", E("LayerConstraint", value));
    }

    static void reverserScenarios() {
        String m = "EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER";
        String a = gj("", 6, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {0, 5}, {5, 3}, {4, 1}});
        scn("EdgeAndLayerConstraintEdgeReverser/first-last", a, imp(null), norm(), constraint("g0/n1", "FIRST"),
                constraint("g0/n4", "LAST"), constraint("g0/n5", "FIRST_SEPARATE"), proc(m), dump());
        scn("EdgeAndLayerConstraintEdgeReverser/last-separate", a, imp(null), norm(), constraint("g0/n3", "LAST_SEPARATE"),
                constraint("g0/n2", "FIRST"), proc(m), dump());
        String f = feedbackNodeJson();
        scn("EdgeAndLayerConstraintEdgeReverser/feedback-node", f, imp(null), norm(), proc(m), dump());
        String f2 = feedbackNodeJson();
        scn("EdgeAndLayerConstraintEdgeReverser/feedback-node-blocked", f2, imp(null), norm(),
                constraint(bp(f2, null, "node", "b"), "LAST"), proc(m), dump());
    }

    /** a -> f(EAST in) ... f(WEST out) -> b with FIXED_SIDE ports: f is a feedback node. */
    static String feedbackNodeJson() {
        return "{\"id\":\"root\",\"children\":["
                + nodeJson("a", null, null, null)
                + "," + nodeJson("f", null, ropts("PORT_CONSTRAINTS", "FIXED_SIDE"),
                        "\"ports\":[{\"id\":\"fe\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + pid("PORT_SIDE")
                                + "\":\"EAST\"}},{\"id\":\"fw\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + pid("PORT_SIDE")
                                + "\":\"WEST\"}}]")
                + "," + nodeJson("b", null, null, null) + "],\"edges\":["
                + "{\"id\":\"e0\",\"sources\":[\"a\"],\"targets\":[\"fe\"]},{\"id\":\"e1\",\"sources\":[\"fw\"],\"targets\":[\"b\"]}]}";
    }

    static void layerConstraintScenarios() {
        String pre = "LAYER_CONSTRAINT_PREPROCESSOR", post = "LAYER_CONSTRAINT_POSTPROCESSOR";
        String a = gj("", 7, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {0, 6}});
        scn("LayerConstraintPreprocessor/separate", a, imp(null), norm(), constraint("g0/n0", "FIRST_SEPARATE"),
                constraint("g0/n5", "LAST_SEPARATE"), proc(pre), dump());
        scn("LayerConstraintPreprocessor/none", a, imp(null), norm(), proc(pre), dump());
        String b = gj("", 6, new int[][] {{0, 2}, {2, 3}, {4, 3}, {0, 5}});
        scn("LayerConstraintPostprocessor/first-last", b, imp(null), norm(), constraint("g0/n4", "FIRST"),
                constraint("g0/n5", "LAST"), layersOf(L("g0/n0"), L("g0/n2", "g0/n4", "g0/n5"), L("g0/n3")), proc(post), dump());
        String c = gj("", 6, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 5}, {4, 3}});
        scn("LayerConstraintPostprocessor/separate", c, imp(null), norm(), constraint("g0/n0", "FIRST_SEPARATE"),
                constraint("g0/n5", "LAST_SEPARATE"), constraint("g0/n4", "FIRST"), proc(pre),
                layersOf(L("g0/n1"), L("g0/n2", "g0/n4"), L("g0/n3")), proc(post), dump());
        scn("LayerConstraintPostprocessor/empty-layer", c, imp(null), norm(), constraint("g0/n4", "FIRST"),
                layersOf(L("g0/n0"), L("g0/n4"), L("g0/n1"), L("g0/n2"), L("g0/n3", "g0/n5")), proc(post), dump());
    }

    static void restorerScenarios() {
        String m = "REVERSED_EDGE_RESTORER";
        String a = gj("", 5, chain(5, 4, 0, 3, 1));
        scn("ReversedEdgeRestorer/back-edges", a, imp(null), norm(),
                layersOf(L("g0/n0"), L("g0/n1"), L("g0/n2"), L("g0/n3"), L("g0/n4")),
                S("reverseEdge", bp(a, null, "edge", "e4")), S("reverseEdge", bp(a, null, "edge", "e5")), proc(m), dump());
        scn("ReversedEdgeRestorer/none-reversed", a, imp(null), norm(),
                layersOf(L("g0/n0"), L("g0/n1"), L("g0/n2"), L("g0/n3"), L("g0/n4")), proc(m), dump());
    }

    static String externalPortsJson() {
        String side = pid("PORT_SIDE");
        String port = "{\"id\":\"%s\",\"width\":4,\"height\":4,\"layoutOptions\":{\"" + side + "\":\"%s\"}}";
        return "{\"id\":\"root\",\"children\":[{\"id\":\"N\",\"width\":300,\"height\":200,\"layoutOptions\":{\""
                + pid("PORT_CONSTRAINTS") + "\":\"FIXED_SIDE\"},\"ports\":["
                + String.format(port, "pw", "WEST") + "," + String.format(port, "pe", "EAST") + ","
                + String.format(port, "pn", "NORTH") + "," + String.format(port, "ps", "SOUTH") + "],\"children\":["
                + nodeJson("c0", new double[] {50, 40}, null, null) + "," + nodeJson("c1", new double[] {150, 90}, null, null)
                + "," + nodeJson("c2", new double[] {100, 20}, null, null) + "," + nodeJson("c3", new double[] {120, 150}, null, null)
                + "],\"edges\":[{\"id\":\"i0\",\"sources\":[\"pw\"],\"targets\":[\"c0\"]},{\"id\":\"i1\",\"sources\":[\"c1\"],"
                + "\"targets\":[\"pe\"]},{\"id\":\"i2\",\"sources\":[\"pn\"],\"targets\":[\"c2\"]},{\"id\":\"i3\",\"sources\":"
                + "[\"c3\"],\"targets\":[\"ps\"]},{\"id\":\"i4\",\"sources\":[\"c0\"],\"targets\":[\"c1\"]}]}]}";
    }

    static void positionerScenarios() {
        String m = "INTERACTIVE_EXTERNAL_PORT_POSITIONER";
        String x = externalPortsJson();
        scn("InteractiveExternalPortPositioner/four-sides", x, imp("N"), norm(), proc(m), dump());
        scn("InteractiveExternalPortPositioner/no-external-ports", gj("", 3, new int[][] {{0, 1}, {1, 2}}), imp(null), norm(),
                proc(m), dump());
    }

    /**
     * NodePromotion moves a node that has incoming edges towards its predecessors when that removes dummy nodes: n5
     * (child of n0) and n6 (child of n1) sit late in the hand-built layering and are promotable.
     */
    static void promotionScenarios() {
        String m = "NODE_PROMOTION";
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {0, 5}, {1, 6}};
        String strategy = "LAYERING_NODE_PROMOTION_STRATEGY";
        for (NodePromotionStrategy p : NodePromotionStrategy.values()) {
            if (p == NodePromotionStrategy.NONE) {
                continue;
            }
            String elk = gj(ropts("LAYERING_NODE_PROMOTION_STRATEGY", p.name()), 7, edges);
            scn("NodePromotion/" + p.name(), elk, imp(null), norm(), set("g0", strategy, E("NodePromotionStrategy", p)),
                    layersOf(L("g0/n0"), L("g0/n1"), L("g0/n2"), L("g0/n3", "g0/n5"), L("g0/n4", "g0/n6")), proc(m), dump());
        }
        String elk = gj("", 13, chain(12, 0, 12));
        scn("NodePromotion/chain", elk, imp(null), norm(),
                set("g0", strategy, E("NodePromotionStrategy", NodePromotionStrategy.NIKOLOV)),
                layersOf(L("g0/n0"), L("g0/n1"), L("g0/n2"), L("g0/n3"), L("g0/n4"), L("g0/n5"), L("g0/n6"), L("g0/n7"),
                        L("g0/n8"), L("g0/n9"), L("g0/n10"), L("g0/n11", "g0/n12")), proc(m), dump());
    }

    static void highDegreeScenarios() {
        String m = "HIGH_DEGREE_NODE_LAYER_PROCESSOR";
        String elk = gj("", 8, new int[][] {{0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5}, {1, 6}, {2, 6}, {6, 7}});
        for (int[] cfg : new int[][] {{3, 1}, {3, 3}, {8, 2}}) {
            scn("HighDegreeNodeLayeringProcessor/threshold" + cfg[0] + "-height" + cfg[1], elk, imp(null), norm(),
                    set("g0", "HIGH_DEGREE_NODES_TREATMENT", Z(true)), set("g0", "HIGH_DEGREE_NODES_THRESHOLD", I(cfg[0])),
                    set("g0", "HIGH_DEGREE_NODES_TREE_HEIGHT", I(cfg[1])),
                    layersOf(L("g0/n0"), L("g0/n1", "g0/n2", "g0/n3", "g0/n4", "g0/n5"), L("g0/n6"), L("g0/n7")), proc(m), dump());
        }
    }

    static void partitionScenarios() {
        String elk = gj("", 5, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {0, 3}});
        int[] part = {2, 0, 1, 0, 2};
        List<List<Object>> sets = new ArrayList<>();
        for (int i = 0; i < part.length; i++) {
            sets.add(set("g0/n" + i, "PARTITIONING_PARTITION", I(part[i])));
        }
        @SuppressWarnings("unchecked")
        List<Object>[] setArr = sets.toArray(new List[0]);
        scn("PartitionPreprocessor/three-partitions", elk, concat(steps(imp(null), norm()), setArr, steps(proc("PARTITION_PREPROCESSOR"), dump())));
        scn("PartitionMidprocessor/three-partitions", elk, concat(steps(imp(null), norm()), setArr, steps(proc("PARTITION_MIDPROCESSOR"), dump())));
        scn("PartitionPostprocessor/three-partitions", elk, concat(steps(imp(null), norm()), setArr, steps(proc("PARTITION_MIDPROCESSOR"),
                layersOf(L("g0/n1", "g0/n3"), L("g0/n2"), L("g0/n0", "g0/n4")), proc("PARTITION_POSTPROCESSOR"), dump())));
    }

    static void scn(String id, String elk, List<Object> stepList) {
        List<Object> st = stepList;
        String target = (String) ((List<?>) st.get(0)).get(1);
        SCENARIOS.add(new Spec("scenarios/" + id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), target,
                new TreeMap<>(), null, st));
    }

    static List<Object> concat(List<Object> a, List<Object>[] b, List<Object> c) {
        List<Object> r = new ArrayList<>(a);
        r.addAll(Arrays.asList(b));
        r.addAll(c);
        return r;
    }

    // ModelOrderLayerAssignmentTest (JT/p2layers/ModelOrderLayerAssignmentTest.java:47-450) and Issue871Test
    // (JT/issues/Issue871Test.java:49-178): the hand-built graphs as pipeline rows.

    static String labelled(String optsJson, int n, int[][] edges, String[] edgeLabels) {
        StringBuilder sb = new StringBuilder("{\"id\":\"root\",\"layoutOptions\":{" + optsJson + "},\"children\":[");
        for (int i = 0; i < n; i++) {
            sb.append(i == 0 ? "" : ",").append(nodeJson("n" + (i + 1), null, null, "\"labels\":[{\"text\":\"n" + (i + 1) + "\"}]"));
        }
        sb.append("],\"edges\":[");
        for (int i = 0; i < edges.length; i++) {
            sb.append(i == 0 ? "" : ",").append("{\"id\":\"e").append(i).append("\",\"sources\":[\"n").append(edges[i][0] + 1)
                    .append("\"],\"targets\":[\"n").append(edges[i][1] + 1).append("\"]");
            if (edgeLabels != null && edgeLabels[i] != null) {
                sb.append(",\"labels\":[{\"text\":\"").append(edgeLabels[i]).append("\"}]");
            }
            sb.append('}');
        }
        return sb.append("]}").toString();
    }

    static void handBuilt() {
        String base = "\"" + pid("ALGORITHM") + "\":\"org.eclipse.elk.layered\",\"" + pid("DIRECTION") + "\":\"RIGHT\",\""
                + pid("CONSIDER_MODEL_ORDER_STRATEGY") + "\":\"PREFER_EDGES\",\"" + pid("PADDING") + "\":\"[top=0,left=0,bottom=0,right=0]\",\""
                + pid("SPACING_NODE_NODE") + "\":\"10\",\"" + pid("SPACING_NODE_NODE_BETWEEN_LAYERS") + "\":\"20\"";
        String fwd = base + "," + ropts("LAYERING_STRATEGY", "LONGEST_PATH_SOURCE", "LAYERING_NODE_PROMOTION_STRATEGY", "MODEL_ORDER_LEFT_TO_RIGHT");
        String bwd = base + "," + ropts("LAYERING_STRATEGY", "LONGEST_PATH", "LAYERING_NODE_PROMOTION_STRATEGY", "MODEL_ORDER_RIGHT_TO_LEFT");
        String t = "ModelOrderLayerAssignmentTest/";
        pipelineScn(t + "testForwardPromotionDisregardsEdgeLength",
                labelled(fwd, 5, new int[][] {{0, 1}, {0, 3}, {0, 3}, {1, 2}, {2, 4}, {3, 4}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testBackwardPromotionDisregardsEdgeLength",
                labelled(bwd, 5, new int[][] {{0, 1}, {0, 2}, {1, 4}, {1, 4}, {2, 3}, {3, 4}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testForwardPromotionMoreNodes",
                labelled(fwd, 6, new int[][] {{0, 1}, {0, 3}, {0, 3}, {0, 4}, {1, 2}, {2, 5}, {3, 5}, {4, 5}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testBackwardPromotionMoreNodes",
                labelled(bwd, 6, new int[][] {{0, 1}, {0, 2}, {0, 3}, {1, 5}, {1, 5}, {2, 5}, {3, 4}, {4, 5}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testForwardPromotionNoEndNode",
                labelled(fwd, 4, new int[][] {{0, 1}, {0, 3}, {0, 3}, {1, 2}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testBackwardPromotionNoEndNode",
                labelled(bwd, 4, new int[][] {{0, 3}, {0, 3}, {1, 2}, {2, 3}}, null), "NODE_PROMOTION");
        pipelineScn(t + "testBackwardPromotionNoEndNode2",
                labelled(bwd, 4, new int[][] {{0, 1}, {0, 2}, {2, 3}}, null), "NODE_PROMOTION");
        // Issue871Test sets FEEDBACK_EDGES=true, which adds PORT_SIDE_PROCESSOR before P1 (7f, outside the 7b set, B4
        // refusal): the three rows are recorded with the default (false); the cycle breaking and layering are unaffected.
        // The two edge labels of testNoFeedbackEdgesStillWorking are left out for the same reason (they add
        // LABEL_DUMMY_INSERTER to the prefix).
        String i871 = base + "," + ropts("CYCLE_BREAKING_STRATEGY", "MODEL_ORDER", "CROSSING_MINIMIZATION_STRATEGY", "NONE",
                "CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE", "OFF");
        String u = "Issue871Test/";
        pipelineScn(u + "testFeedbackEdgeBelow", labelled(i871, 4, new int[][] {{0, 1}, {0, 2}, {1, 3}, {3, 2}}, null), "P2");
        pipelineScn(u + "testFeedbackEdgeBasic", labelled(i871, 3, new int[][] {{0, 1}, {1, 2}, {2, 1}}, null), "P2");
        pipelineScn(u + "testNoFeedbackEdgesStillWorking", labelled(i871, 4, new int[][] {{0, 1}, {0, 3}, {1, 3}, {2, 1}, {2, 3}},
                null), "P2");
    }
}
