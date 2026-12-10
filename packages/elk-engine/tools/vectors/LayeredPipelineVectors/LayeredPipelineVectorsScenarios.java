// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 8 of the recorder tools/vectors/LayeredPipelineVectors.java (issue #143):
// the group scenarios and the group sites.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredPipelineVectorsScenarios extends LayeredPipelineVectorsFull {

    // Group scenarios (F1, step 5): inline graphs, the step list is the assembled plan cut at the stop

    static List<Spec> SCENARIOS;
    static final Map<String, String[]> CROSS = new LinkedHashMap<>();
    static final Map<String, String[]> COMP_CROSS = new LinkedHashMap<>();
    /** Scenario rows per family; the coverage check wants at least two per processor, direction and placer. */
    static final Map<String, Integer> FAMILIES = new TreeMap<>();

    static List<String> planOfGraph(String elk, String target) {
        ElkNode t = importTarget(ElkGraphJson.forGraph(elk).toElk(), target);
        LGraph g = new ElkGraphTransformer().importGraph(t);
        ElkLayered layered = new ElkLayered();
        return positionalNames(layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g)));
    }

    /** importGraph, normalise, [componentsSplit], then the plan's members in order up to and including the stop (null = the whole plan). */
    static List<Object> chainOf(String elk, String target, String stop, boolean components) {
        List<String> plan = planOfGraph(elk, target);
        List<Object> st = new ArrayList<>(List.of(imp(target), norm()));
        if (components) {
            st.add(S("componentsSplit"));
        }
        boolean hit = stop == null;
        for (String name : plan) {
            if (!allowed(name)) {
                throw new LayeredPipelineVectors.Bug("scenario plan names " + name + " outside the 7b-7f sets: " + plan);
            }
            if (name.contains("/")) {
                String[] ph = name.split("/");
                st.add(phase(ph[0], ph[1]));
            } else {
                st.add(proc(name));
            }
            if (name.equals(stop)) {
                hit = true;
                break;
            }
        }
        if (!hit) {
            throw new LayeredPipelineVectors.Bug("scenario stop " + stop + " is not in the plan " + plan);
        }
        return st;
    }

    static void add(String id, String elk, String target, List<Object> steps) {
        SCENARIOS.add(new Spec(id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), target, new TreeMap<>(), null, steps));
    }

    /** scenarios/<cls>/<name>: stop = a plan member name, or null for the whole plan; family counts toward the coverage check. */
    static void sc(String cls, String name, String family, String elk, String target, String stop) {
        List<String> plan = planOfGraph(elk, target);
        String stopName = stop == null ? plan.get(plan.size() - 1) : stop;
        List<Object> st = chainOf(elk, target, stopName, false);
        st.add(dump());
        String id = "scenarios/" + cls + "/" + name;
        add(id, elk, target, st);
        CROSS.put(id, new String[] {elk, target, stopName});
        FAMILIES.merge(family, 1, Integer::sum);
    }

    /** Two rows for a graph with several components: .../split (the component list) and .../combine (the target after combine). */
    static void scComp(String name, String family, String elk, String target) {
        List<Object> split = new ArrayList<>(List.of(imp(target), norm(), S("componentsSplit")));
        add("scenarios/ComponentsProcessor/" + name + "/split", elk, target, split);
        List<Object> combine = chainOf(elk, target, null, true);
        combine.add(S("componentsCombine"));
        String id = "scenarios/ComponentsProcessor/" + name + "/combine";
        add(id, elk, target, combine);
        COMP_CROSS.put(id, new String[] {elk, target});
        FAMILIES.merge(family, 1, Integer::sum);
    }

    static String gNorthSouthG(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, N_, N_, S_, S_, E_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "a>b.p1", "b.p2>c", "b.p3>d", "a>b.p4", "b.p5>e", "c>e", "d>e", "a>e"));
    }

    /** b has a normal WEST input and EAST output, an inverted EAST input (from d) and an inverted WEST output (to e). */
    static String gInLayerG(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, E_, E_, W_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "b.p1>c", "d>b.p2", "b.p3>e"));
    }

    static String pjl(String node, int index, String side) {
        return pj(node, index, side, null).replace("\"height\":4", "\"height\":4,\"labels\":[{\"text\":\"p" + index + "\",\"width\":14,\"height\":8}]");
    }

    static String lnode(String id, int w, int h, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pjl(id, i, sides[i]));
        }
        String opts = ropts("PORT_CONSTRAINTS", FS, "NODE_LABELS_PLACEMENT", "[H_CENTER, V_TOP, INSIDE]", "PORT_LABELS_PLACEMENT", "[OUTSIDE]",
                "NODE_SIZE_CONSTRAINTS", "[PORTS, PORT_LABELS, NODE_LABELS]");
        return sz(nodeJson(id, null, opts, "\"labels\":[{\"text\":\"" + id + "\",\"width\":24,\"height\":10}],\"ports\":[" + String.join(",", ports) + "]"), w, h);
    }

    /** Labels on nodes and ports (no edge labels): the label geometry is what GraphTransformer mirrors and transposes. */
    static String gLabelsG(String ro) {
        return flat(ro, join(lnode("n0", 40, 30, E_, S_), lnode("n1", 50, 40, W_, E_, N_), lnode("n2", 40, 30, W_, E_), lnode("n3", 40, 30, W_, N_)),
                eds("n0.p0>n1.p0", "n1.p1>n2.p0", "n2.p1>n3.p0", "n0.p1>n3.p1", "n1.p2>n2.p0"));
    }

    static String gLayerCons(String ro) {
        String kids = join(kn("n0", 30, 30, null, "LAYERING_LAYER_CONSTRAINT", "FIRST"), kn("n1", 40, 40, null, "LAYERING_LAYER_CONSTRAINT", "FIRST_SEPARATE"),
                kn("n2", 30, 20, null), kn("n3", 50, 30, null), kn("n4", 30, 50, null), kn("n5", 30, 30, null, "LAYERING_LAYER_CONSTRAINT", "LAST"),
                kn("n6", 30, 20, null, "LAYERING_LAYER_CONSTRAINT", "LAST_SEPARATE"));
        return flat(ro, kids, eds("n0>n2", "n1>n2", "n2>n3", "n2>n4", "n3>n5", "n4>n5", "n4>n6"));
    }

    /** Port constraints pc on T's external ports W, E, N, N, S, S (ratio and position values for FIXED_RATIO / FIXED_POS). */
    static String gExtPc(String pc, boolean chain, String extra) {
        String[] sides = {W_, E_, N_, N_, S_, S_};
        double[][] xy = {{0, 50}, {300, 60}, {80, 0}, {200, 0}, {90, 200}, {210, 200}};
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            String p = pj("T", i, sides[i], pc.equals(FP) ? xy[i] : null);
            ports.add(pc.equals("FIXED_RATIO") ? p.replace("\"layoutOptions\":{", "\"layoutOptions\":{\"" + pid("PORT_RATIO_OR_POSITION") + "\":\"" + (0.2 + 0.1 * i) + "\",") : p);
        }
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        String edges = chain ? eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5")
                : eds("T.p0>c0", "T.p2>c1", "c0>c2", "c1>c2", "c1>c3", "c2>T.p1", "c3>T.p4", "c0>T.p5");
        return hierT(ropts("PORT_CONSTRAINTS", pc) + (extra.isEmpty() ? "" : "," + extra), String.join(",", ports), kids, edges);
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        Map<String, java.util.function.UnaryOperator<String>> graphs = new LinkedHashMap<>();
        graphs.put("long-edges", ro -> gLongG(ro));
        graphs.put("north-south-ports", ro -> gNorthSouthG(ro));
        graphs.put("labels", ro -> gLabelsG(ro));
        graphs.put("layer-constraints", ro -> gLayerCons(ro));
        graphs.put("in-layer-edges", ro -> gInLayerG(ro));
        for (String d : DIRECTIONS) {
            for (Map.Entry<String, java.util.function.UnaryOperator<String>> g : graphs.entrySet()) {
                String elk = g.getValue().apply(ropts("DIRECTION", d));
                sc("GraphTransformer", d + "/" + g.getKey() + "/pre", "GraphTransformer/" + d, elk, null, DPRE);
                sc("GraphTransformer", d + "/" + g.getKey() + "/post", "GraphTransformer/" + d, elk, null, DPOST);
            }
        }
        for (String pc : List.of("FREE", FS, "FIXED_ORDER", "FIXED_RATIO", FP)) {
            for (boolean chain : new boolean[] {true, false}) {
                String elk = gExtPc(pc, chain, "");
                String name = pc + "/" + (chain ? "chain" : "fan");
                sc("HierarchicalPortOrthogonalEdgeRouter", name + "/router", "HPOER/" + pc, elk, "T", HPOER);
                sc("HierarchicalPortOrthogonalEdgeRouter", name + "/end", "HPOER/" + pc, elk, "T", null);
            }
        }
        for (String d : DIRECTIONS) {
            for (boolean chain : new boolean[] {true, false}) {
                String elk = gExtPc(FS, chain, ropts("DIRECTION", d));
                String name = "direction-" + d + "/" + (chain ? "chain" : "fan");
                sc("HierarchicalPortOrthogonalEdgeRouter", name + "/router", "HPOER/" + d, elk, "T", HPOER);
                sc("HierarchicalPortOrthogonalEdgeRouter", name + "/end", "HPOER/" + d, elk, "T", null);
            }
        }
        sc("HypernodesProcessor", "sinks-more", "HYPERNODE_PROCESSOR", gHypernode(true, ""), null, HNP);
        sc("HypernodesProcessor", "sources-more", "HYPERNODE_PROCESSOR", gHypernode(false, ""), null, HNP);
        sc("HypernodesProcessor", "wide-spacing", "HYPERNODE_PROCESSOR",
                gHypernode(true, ropts("SPACING_EDGE_EDGE_BETWEEN_LAYERS", "30", "SPACING_NODE_NODE_BETWEEN_LAYERS", "50")), null, HNP);
        String positioned = gj("", 5, new double[][] {{0, 0}, {120, 80}, {120, 10}, {240, 60}, {360, 30}},
                new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}}, null);
        String chain = gj("", 4, null, new int[][] {{0, 1}, {1, 2}, {2, 3}, {0, 2}, {0, 3}}, null);
        String ids = ropts("GENERATE_POSITION_AND_LAYER_IDS", "true");
        Map<String, String> idGraphs = new LinkedHashMap<>();
        idGraphs.put("long-edges", gLongG(ids));
        idGraphs.put("fan", gFanG(ids));
        idGraphs.put("chain", chain.replace("\"layoutOptions\":{}", "\"layoutOptions\":{" + ids + "}"));
        for (Map.Entry<String, String> g : idGraphs.entrySet()) {
            sc("ConstraintsPostprocessor", "position-ids/" + g.getKey(), "CONSTRAINTS_POSTPROCESSOR", g.getValue(), null, CPP);
        }
        sc("ConstraintsPostprocessor", "interactive/positioned", "CONSTRAINTS_POSTPROCESSOR",
                positioned.replace("\"layoutOptions\":{}", "\"layoutOptions\":{" + ropts("INTERACTIVE_LAYOUT", "true") + "}"), null, CPP);
        sc("ConstraintsPostprocessor", "interactive/chain", "CONSTRAINTS_POSTPROCESSOR",
                chain.replace("\"layoutOptions\":{}", "\"layoutOptions\":{" + ropts("INTERACTIVE_LAYOUT", "true") + "}"), null, CPP);
        sc("EndLabelSorter", "long-edges", "END_LABEL_SORTER", gLongG(""), null, ELS);
        sc("EndLabelSorter", "fan", "END_LABEL_SORTER", gFanG(""), null, ELS);
        sc("EndLabelSorter", "north-south-ports", "END_LABEL_SORTER", gNorthSouthG(""), null, ELS);
        String rows3 = gCompsFlat("", false), rows5 = gCompsFlat("", true);
        scComp("simple-row/three", "components/SimpleRowGraphPlacer", rows3, null);
        scComp("simple-row/five", "components/SimpleRowGraphPlacer", rows5, null);
        String mo = ropts("CONSIDER_MODEL_ORDER_COMPONENTS", "MODEL_ORDER");
        scComp("simple-row/model-order-sorted", "components/SimpleRowGraphPlacer", gCompsFlat(mo, true), null);
        scComp("group/west-east", "components/ComponentGroupGraphPlacer", gCompsExt(ropts("PORT_CONSTRAINTS", FS), false), "T");
        scComp("group/all-sides", "components/ComponentGroupGraphPlacer", gCompsExt(ropts("PORT_CONSTRAINTS", FS), true), "T");
        scComp("group/free-ports", "components/ComponentGroupGraphPlacer", gCompsExt(ropts("PORT_CONSTRAINTS", "FREE"), true), "T");
        for (String o : List.of("GROUP_MODEL_ORDER", "MODEL_ORDER")) {
            String fam = o.equals("MODEL_ORDER") ? "components/ModelOrderRowGraphPlacer" : "components/ComponentGroupModelOrderGraphPlacer";
            scComp(o.toLowerCase().replace('_', '-') + "/west-east", fam, gCompsExt(ropts("PORT_CONSTRAINTS", FS, "CONSIDER_MODEL_ORDER_COMPONENTS", o), false), "T");
            scComp(o.toLowerCase().replace('_', '-') + "/all-sides", fam, gCompsExt(ropts("PORT_CONSTRAINTS", FS, "CONSIDER_MODEL_ORDER_COMPONENTS", o), true), "T");
        }
        portScenarios();
    }

    /**
     * a, b > m > c, d. m is 100 x 80 with no size constraints (its size stays), FIXED_SIDE, the options mo and the ports "W W E E N N S S"
     * (ids m.p0..; "N:5" = a port with port.borderOffset 5), so LabelAndNodeSizeProcessor places every port (NodeDimensionCalculation,
     * PortPlacementCalculator). Layered never calls NodeMicroLayout.
     */
    static String gAlign(String mo, String ports, String edges) {
        return gAlign(mo, ports, edges, 100, 80);
    }

    static String gAlign(String mo, String ports, String edges, int w, int h) {
        List<String> ps = new ArrayList<>();
        String[] spec = ports.split(" ");
        for (int i = 0; i < spec.length; i++) {
            String[] sp = spec[i].split(":");
            String side = switch (sp[0]) { case "W" -> W_; case "E" -> E_; case "N" -> N_; default -> S_; };
            ps.add(pjo("m", i, side, sp.length > 1 ? Math.toIntExact(parseLongArg("port border offset", sp[1])) : 0));
        }
        String m = sz(nodeJson("m", null, ropts("PORT_CONSTRAINTS", FS) + (mo.isEmpty() ? "" : "," + mo), "\"ports\":[" + String.join(",", ps) + "]"), w, h);
        return flat("", join(plain("a"), plain("b"), m, plain("c"), plain("d")), eds(edges.split(" ")));
    }

    /** Two rows per graph: <name>/ports stops at LABEL_AND_NODE_SIZE_PROCESSOR (the geometry then holds every port position), <name>/end runs the whole plan. */
    static void ports(String cls, String name, String elk) {
        sc(cls, name + "/ports", cls, elk, null, "LABEL_AND_NODE_SIZE_PROCESSOR");
        sc(cls, name + "/end", cls, elk, null, null);
    }

    /**
     * layered-evidence-gaps T4 (#49): org.eclipse.elk.portAlignment.* and port.borderOffset through whole layered plans (no earlier row of
     * this ref sets an alignment; three full/options/port-border-offset rows set an offset on external ports only).
     * scenarios/PortAlignment: default x five values; one side x {BEGIN, CENTER, END, JUSTIFIED} (an unset side is placed DISTRIBUTED:
     * NodeContext.java:205-235 reads the CoreOptions default, not the JUSTIFIED of LayeredOptions); a default with two side overrides; a
     * node with one port on its west and north sides (the single-port centring of JUSTIFIED and DISTRIBUTED against BEGIN); a 10 x 10
     * node whose ports overhang (PORTS_OVERHANG: the fallback to CENTER). scenarios/PortBorderOffset: +5 / -5 on the north and south
     * ports alone and under BEGIN and END, on every port, and +5 north with -5 south. Every graph is recorded twice (ports()): the whole
     * plan records no port position (only bend points and margins show them), the LABEL_AND_NODE_SIZE_PROCESSOR stop does.
     */
    static void portScenarios() {
        String two = "W W E E N N S S", twoE = "a>m.p0 b>m.p1 m.p2>c m.p3>d a>m.p4 m.p5>c b>m.p6 m.p7>d";
        String one = "W E E N S S", oneE = "a>m.p0 m.p1>c m.p2>d m.p3>c b>m.p4 m.p5>d";
        String pa = "PortAlignment", pbo = "PortBorderOffset", dflt = "PORT_ALIGNMENT_DEFAULT";
        for (String v : List.of("BEGIN", "CENTER", "END", "JUSTIFIED", "DISTRIBUTED")) {
            ports(pa, "default/" + v, gAlign(ropts(dflt, v), two, twoE));
        }
        for (String side : List.of("NORTH", "SOUTH", "EAST", "WEST")) {
            for (String v : List.of("BEGIN", "CENTER", "END", "JUSTIFIED")) {
                ports(pa, side.toLowerCase(Locale.ROOT) + "/" + v, gAlign(ropts("PORT_ALIGNMENT_" + side, v), two, twoE));
            }
        }
        ports(pa, "override/default-BEGIN-north-END-east-CENTER", gAlign(ropts(dflt, "BEGIN", "PORT_ALIGNMENT_NORTH", "END", "PORT_ALIGNMENT_EAST", "CENTER"), two, twoE));
        for (String v : List.of("JUSTIFIED", "DISTRIBUTED", "BEGIN")) {
            ports(pa, "single-port/" + v, gAlign(ropts(dflt, v), one, oneE));
        }
        for (String v : List.of("JUSTIFIED", "DISTRIBUTED")) { // m is 10 x 10: two ports and their spacing do not fit, PORTS_OVERHANG lets them overhang (the fallback to CENTER)
            ports(pa, "overhang/" + v, gAlign(ropts(dflt, v, "NODE_SIZE_OPTIONS", "[PORTS_OVERHANG]"), two, twoE, 10, 10));
        }
        for (int off : new int[] {5, -5}) {
            String ns = "W W E E N:" + off + " N:" + off + " S:" + off + " S:" + off, n = off > 0 ? "plus5" : "minus5";
            ports(pbo, "north-south/" + n, gAlign("", ns, twoE));
            ports(pbo, "north-south/" + n + "-BEGIN", gAlign(ropts(dflt, "BEGIN"), ns, twoE));
            ports(pbo, "north-south/" + n + "-END", gAlign(ropts(dflt, "END"), ns, twoE));
            ports(pbo, "all-sides/" + n, gAlign("", ("W: W: E: E: N: N: S: S:").replace(":", ":" + off), twoE));
        }
        ports(pbo, "north-south/north-plus5-south-minus5", gAlign("", "W W E E N:5 N:5 S:-5 S:-5", twoE));
    }

    // Group sites (T15, F12, plans/layered-pipeline/unreached.md): step rows recorded by the interpreter above, one per S scenario.

    /** A sites row. Unlike a scenarios row it checks the FULL plan of its graph against the ported sets: the driver builds the whole plan first. */
    static void site(List<Spec> out, String id, String elk, String target, List<Object> steps) {
        for (String name : planOfGraph(elk, target)) {
            if (!allowed(name)) {
                throw new LayeredPipelineVectors.Bug("sites row " + id + ": the full plan names " + name + ", outside the 7b-7f sets");
            }
        }
        out.add(new Spec(id, "sites", null, () -> ElkGraphJson.forGraph(elk).toElk(), target, new TreeMap<>(), null, steps));
    }

    /** importGraph, normalise, the plan up to and including the stop, dump. */
    static void siteStop(List<Spec> out, String id, String elk, String target, String stop) {
        List<Object> st = chainOf(elk, target, stop, false);
        st.add(dump());
        site(out, id, elk, target, st);
    }

    /** importGraph, normalise, componentsSplit, the whole plan on each component, componentsCombine. */
    static void siteCombine(List<Spec> out, String id, String elk, String target) {
        List<Object> st = chainOf(elk, target, null, true);
        st.add(S("componentsCombine"));
        site(out, id, elk, target, st);
    }

    /** importGraph, normalise, then the whole layout through LayeredLayoutProvider (monitor cancelled in advance when so). */
    static void siteLayout(List<Spec> out, String id, String elk, boolean cancelled) {
        site(out, id, elk, null, steps(imp(null), norm(), S(cancelled ? "layoutCancelled" : "layout")));
    }

    /** A hypernode of size 6x6 with FIXED_SIDE ports on the given sides (ids <id>.p0, <id>.p1). */
    static String hpn(String id, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pj(id, i, sides[i], null));
        }
        return sz(nodeJson(id, null, ropts("PORT_CONSTRAINTS", FS, "HYPERNODE", "true"), "\"ports\":[" + String.join(",", ports) + "]"), 6, 6);
    }

    /** The node JSON with its width replaced (kn takes an int). */
    static String wide(String node, String width) {
        return node.replaceFirst("\"width\":[0-9.]+", "\"width\":" + width);
    }

    static String nodeLabel(String text) {
        return "\"labels\":[{\"text\":\"" + text + "\",\"width\":24,\"height\":10}]";
    }

    /** T (FIXED_SIDE, PORT_LABELS size constraint, the given PORT_LABELS_PLACEMENT value) with labelled ports W, E, N, N, S, S. */
    static String gExtLabelled(String placement) {
        String[] sides = {W_, E_, N_, N_, S_, S_};
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pjl("T", i, sides[i]));
        }
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        String edges = eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5");
        return hierT(ropts("PORT_CONSTRAINTS", FS, "NODE_SIZE_CONSTRAINTS", "[PORTS, PORT_LABELS]", "PORT_LABELS_PLACEMENT", placement),
                String.join(",", ports), kids, edges);
    }

    /**
     * T (FIXED_SIDE, LEFT) with a N port and a W port, where the child c0 or c2 has the SEPARATE layer constraint: LayerConstraintPreprocessor
     * hides it and, the N dummy's only edge being to it, gives the N dummy FIRST (c0 FIRST_SEPARATE, c0 > N port) or LAST (c2 LAST_SEPARATE,
     * N port > c2), which GraphTransformer mirrors at DIRECTION_POSTPROCESSOR.
     */
    static String gSeparate(boolean first) {
        String kids = join(kn("c0", 30, 20, null, first ? new String[] {"LAYERING_LAYER_CONSTRAINT", "FIRST_SEPARATE"} : new String[0]),
                small("c1", 30, 20), kn("c2", 30, 20, null, first ? new String[0] : new String[] {"LAYERING_LAYER_CONSTRAINT", "LAST_SEPARATE"}));
        String edges = first ? eds("c0>T.p0", "c0>c1", "c1>c2", "T.p1>c1") : eds("T.p0>c2", "c0>c1", "c1>c2", "T.p1>c1");
        return hierT(ropts("PORT_CONSTRAINTS", FS, "DIRECTION", "LEFT"), join(pj("T", 0, N_, null), pj("T", 1, W_, null)), kids, edges);
    }

    static void siteSpecs(List<Spec> out) {
        // Sc1-Sc3: the whole layout
        String flat = flat("", join(pnode("a", FS, null, E_), plain("b"), plain("c")), eds("a.p0>b", "b>c"));
        siteLayout(out, "sites/LayeredLayoutProvider/flat", flat, false);
        String apart = flat("", join(pnode("a", FS, new double[] {10, 20}, E_), nodeJson("b", new double[] {200, 30}, null, null),
                nodeJson("c", new double[] {400, 50}, null, null)), eds("a.p0>b"));
        siteLayout(out, "sites/LayeredLayoutProvider/cancelled", apart, true);
        siteLayout(out, "sites/LayeredLayoutProvider/cancelledOneComponent",
                flat("", join(pnode("a", FS, new double[] {10, 20}, E_), nodeJson("b", new double[] {200, 30}, null, null),
                        nodeJson("c", new double[] {400, 50}, null, null)), eds("a.p0>b", "b>c")), true);
        String tiny = flat(ropts("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_OPTIONS", "", "NODE_SIZE_MINIMUM", "(0,0)",
                "PADDING", "[top=0,left=0,bottom=0,right=0]", "SPACING_NODE_NODE_BETWEEN_LAYERS", "1", "SPACING_EDGE_NODE_BETWEEN_LAYERS", "1",
                "SPACING_EDGE_EDGE_BETWEEN_LAYERS", "1", "SPACING_NODE_NODE", "1"), join(kn("a", 2, 2, null), kn("b", 2, 2, null)), eds("a>b"));
        siteLayout(out, "sites/ElkLayered/resize/noDefaultMinimum", tiny, false);
        siteLayout(out, "sites/ElkLayered/resize/defaultMinimum", tiny.replace("\"" + pid("NODE_SIZE_OPTIONS") + "\":\"\"",
                "\"" + pid("NODE_SIZE_OPTIONS") + "\":\"[DEFAULT_MINIMUM_SIZE]\""), false);

        // Sc4: GraphTransformer under ROTATION
        for (String d : List.of("LEFT", "DOWN", "UP")) {
            String elk = gNorthSouthG(ropts("DIRECTION", d, "DIRECTION_CONGRUENCY", "ROTATION"));
            siteStop(out, "sites/GraphTransformer/rotation/" + d + "/pre", elk, null, DPRE);
            siteStop(out, "sites/GraphTransformer/rotation/" + d + "/post", elk, null, DPOST);
        }
        // Sc5: node alignment under mirroring and transposing
        for (String d : List.of("LEFT", "UP", "DOWN")) {
            for (String al : List.of("LEFT", "RIGHT", "TOP", "BOTTOM")) {
                String kids = join(kn("n0", 30, 30, null), kn("n1", 40, 30, null, "ALIGNMENT", al), kn("n2", 30, 40, null));
                siteStop(out, "sites/GraphTransformer/alignment/" + d + "/" + al, flat(ropts("DIRECTION", d), kids, eds("n0>n1", "n1>n2")), null, DPRE);
            }
        }
        // Sc6: layer constraint FIRST / LAST that LayerConstraintPreprocessor gave an external port dummy
        siteStop(out, "sites/GraphTransformer/layerConstraint/FIRST", gSeparate(true), "T", DPOST);
        siteStop(out, "sites/GraphTransformer/layerConstraint/LAST", gSeparate(false), "T", DPOST);
        // Sc7: node label placement holding only V_* flags (n0) and only H_* flags (n1)
        siteStop(out, "sites/GraphTransformer/nodeLabelPlacement", flat(ropts("DIRECTION", "DOWN"),
                join(kn("n0", 40, 30, nodeLabel("v"), "NODE_LABELS_PLACEMENT", "[V_TOP, INSIDE]", "NODE_SIZE_CONSTRAINTS", "[NODE_LABELS]"),
                        kn("n1", 40, 30, nodeLabel("h"), "NODE_LABELS_PLACEMENT", "[H_LEFT, INSIDE]", "NODE_SIZE_CONSTRAINTS", "[NODE_LABELS]"),
                        kn("n2", 30, 30, null)), eds("n0>n1", "n1>n2")), null, DPRE);

        // Sc8-Sc12: component placers
        String fs = ropts("PORT_CONSTRAINTS", FS);
        String groupPorts = join(pj("T", 0, W_, null), pj("T", 1, E_, null), pj("T", 2, N_, null), pj("T", 3, S_, null));
        siteCombine(out, "sites/ComponentGroupGraphPlacer/newGroup", hierT(fs, groupPorts,
                join(small("a0", 40, 20), small("b0", 30, 30), small("c0", 30, 20)),
                eds("T.p2>a0", "a0>T.p3", "T.p0>b0", "b0>T.p1")), "T");
        siteCombine(out, "sites/ComponentGroupGraphPlacer/rowWrap", hierT(fs, join(pj("T", 0, W_, null), pj("T", 1, E_, null)),
                join(small("x0", 40, 20), small("u0", 40, 20), small("u1", 40, 20), small("u2", 40, 20), small("u3", 40, 20)),
                eds("T.p0>x0", "x0>T.p1")), "T");
        String gmo = ropts("PORT_CONSTRAINTS", FS, "CONSIDER_MODEL_ORDER_COMPONENTS", "GROUP_MODEL_ORDER");
        for (String d : List.of("DOWN", "UP")) {
            String dir = gmo + "," + ropts("DIRECTION", d);
            siteCombine(out, "sites/ComponentGroupModelOrderGraphPlacer/vertical/" + d + "/WEST", hierT(dir,
                    join(pj("T", 0, W_, null), pj("T", 1, W_, null)),
                    join(small("y0", 30, 30), small("y1", 40, 20), small("z0", 30, 20), small("z1", 40, 20)),
                    eds("y0>y1", "T.p0>z0", "T.p1>z1")), "T");
            siteCombine(out, "sites/ComponentGroupModelOrderGraphPlacer/vertical/" + d + "/EAST", hierT(dir,
                    join(pj("T", 0, E_, null), pj("T", 1, E_, null)),
                    join(small("y0", 30, 30), small("y1", 40, 20), small("v0", 30, 20), small("v1", 40, 20)),
                    eds("y0>y1", "v0>T.p0", "v1>T.p1")), "T");
        }
        siteCombine(out, "sites/ComponentGroupModelOrderGraphPlacer/newGroup", hierT(gmo, groupPorts,
                join(small("a0", 40, 20), small("b0", 30, 30), small("c0", 30, 20)),
                eds("T.p2>a0", "a0>T.p3", "T.p0>b0", "b0>T.p1")), "T");
        siteCombine(out, "sites/SimpleRowGraphPlacer/priority", flat("", join(kn("a0", 40, 20, null, "PRIORITY", "1"),
                kn("b0", 30, 30, null, "PRIORITY", "5"), kn("c0", 50, 20, null, "PRIORITY", "3")), ""), null);

        // Sc14, Sc16, Sc17: HypernodesProcessor. A hypernode's ports are always FREE (ElkGraphImporter.java:1020), so PortSideProcessor gives them
        // WEST / EAST sides only: Sc15 (a NORTH or SOUTH port) cannot be reached. The left branch starts from bendx = Integer.MAX_VALUE
        // (HypernodesProcessor.java:104), so it finds edges only for x beyond 2^31: the sources are 2.2e9 wide.
        String ortho = rr(EdgeRouting.ORTHOGONAL);
        String huge = "2200000000";
        String sink = kn("h", 6, 6, null, "HYPERNODE", "true");
        siteStop(out, "sites/HypernodesProcessor/moreLeftEdges/south", flat(ortho, join(wide(kn("a", 30, 30, null), huge),
                wide(kn("b", 30, 50, null), huge), sink), eds("a>h", "b>h")), null, HNP);
        siteStop(out, "sites/HypernodesProcessor/moreLeftEdges/aboveAndBelow", flat(ortho, join(wide(kn("a", 30, 20, null), huge),
                wide(kn("b", 30, 20, null), huge), wide(kn("c", 30, 20, null), huge), sink), eds("a>h", "b>h", "c>h")), null, HNP);
        // A moves right first and trims the first bend of A > B.p0; B (two WEST ports, so it moves left) then meets a one-bend edge
        String source = kn("A", 6, 6, null, "HYPERNODE", "true");
        siteStop(out, "sites/HypernodesProcessor/moreLeftEdges/trimmed", flat(ortho, join(source, wide(kn("z", 30, 30, null), huge),
                wide(kn("z2", 30, 80, null), huge), wide(kn("x", 30, 30, null), huge), wide(kn("y", 30, 50, null), huge),
                hpn("B", W_, W_)), eds("A>x", "A>y", "A>B.p0", "z>B.p1", "z2>B.p1")), null, HNP);
        siteStop(out, "sites/HypernodesProcessor/notShifted", flat(ortho, join(kn("a", 30, 30, null),
                wide(kn("h", 30, 30, null, "HYPERNODE", "true"), "200"), kn("d", 30, 30, null), kn("e", 30, 60, null)),
                eds("a>h", "h>d", "h>e")), null, HNP);
        // two EAST ports, whose hyperedges have different first bends; junction chains that hold another point first
        siteStop(out, "sites/HypernodesProcessor/bendChoice", flat(ortho, join(kn("a", 30, 30, null), hpn("h", E_, E_), kn("d", 30, 30, null),
                kn("e", 30, 60, null), kn("g", 30, 40, null), kn("k", 30, 20, null)),
                eds("a>h.p1", "h.p1>d", "h.p1>e", "h.p0>g", "h.p0>k")), null, HNP);

        // Sc13: HierarchicalPortOrthogonalEdgeRouter restoring labelled N/S external port dummies
        siteStop(out, "sites/HierarchicalPortOrthogonalEdgeRouter/portLabels/inside", gExtLabelled("[INSIDE]"), "T", HPOER);
        siteStop(out, "sites/HierarchicalPortOrthogonalEdgeRouter/portLabels/outside", gExtLabelled("[OUTSIDE]"), "T", HPOER);
        siteStop(out, "sites/HierarchicalPortOrthogonalEdgeRouter/portLabels/neither", gExtLabelled(""), "T", HPOER);
    }
}
