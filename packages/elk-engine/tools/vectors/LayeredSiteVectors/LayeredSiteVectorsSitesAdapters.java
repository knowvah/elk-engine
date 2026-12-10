// SPDX-License-Identifier: EPL-2.0
// Helper 7 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// S10 and the JSON text builders with S11-S13.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.IProperty;

abstract class LayeredSiteVectorsSitesAdapters extends LayeredSiteVectorsSitesCore {

    // ------------------------------------------------------------------------------------------------------------
    // S10: LGraphAdapters

    static final String[] A_PORTS = {"pn1", "pn2", "pe1", "pe2", "ps1", "ps2", "pw1", "pw2"};

    /** Two layers: L0 holds A (all sides, labels, comments), D (north/south port dummy); L1 holds B, X, Y. */
    static B adapterGraph() {
        B b = new B();
        b.mk("L0", "newLayer", "g0").c("layersAdd", "g0", "L0").mk("L1", "newLayer", "g0").c("layersAdd", "g0", "L1");
        b.mk("A", "newLNode", "g0").c("setLayer", "A", "L0").c("setSize", "A", 60.0, 40.0)
                .c("setMargin", "A", 1.0, 2.0, 3.0, 4.0).c("setPadding", "A", 5.0, 6.0, 7.0, 8.0);
        b.prop("A", COMPOUND_NODE, Z(true)).prop("A", PORT_CONSTRAINTS, E(PC, "FIXED_ORDER"));
        double[][] at = {{10, -8}, {30, -8}, {60, 10}, {60, 25}, {45, 40}, {15, 40}, {-8, 30}, {-8, 5}};
        String[] sides = {"NORTH", "NORTH", "EAST", "EAST", "SOUTH", "SOUTH", "WEST", "WEST"};
        String[] names = {"pn1", "pn2", "pe1", "pe2", "ps1", "ps2", "pw1", "pw2"};
        for (int i = 0; i < names.length; i++) {
            b.port(names[i], "A", sides[i], at[i][0], at[i][1], 8, 8);
            b.label(names[i] + ".l", names[i], "port " + names[i], 1.0 + i, 2.0, 20.0, 10.0);
        }
        b.prop("pw1", INSIDE_CONNECTIONS, Z(true));
        b.label("A.l", "A", "node A", 3.0, 4.0, 30.0, 12.0);
        b.prop("A.l", LABEL_SIDE, E("LabelSide", "ABOVE"));
        b.mk("D", "newLNode", "g0").c("setLayer", "D", "L0").c("setType", "D", "NORTH_SOUTH_PORT")
                .c("setSize", "D", 2.0, 2.0);
        b.port("D.in", "D", "WEST", 0, 0, 2, 2).port("D.out", "D", "EAST", 2, 0, 2, 2);
        b.prop("pn1", PORT_DUMMY, ref("D"));
        b.mk("B", "newLNode", "g0").c("setLayer", "B", "L1").c("setSize", "B", 30.0, 20.0);
        b.port("B.w", "B", "WEST", -4, 8, 4, 4).port("B.e", "B", "EAST", 30, 8, 4, 4);
        b.mk("X", "newLNode", "g0").c("setLayer", "X", "L1").c("setSize", "X", 10.0, 10.0);
        b.port("X.out", "X", "EAST", 10, 3, 4, 4).port("X.in", "X", "WEST", -4, 3, 4, 4);
        b.edge("eAB", "pe1", "B.w").label("eAB.l", "eAB", "edge", 2.0, 3.0, 25.0, 9.0)
                .prop("eAB.l", LABEL_SIDE, E("LabelSide", "BELOW"));
        b.edge("eXD", "X.out", "D.in").edge("eDX", "D.out", "X.in").edge("eBA", "B.e", "pw1");
        b.mk("C1", "newLNode", "g0").c("setSize", "C1", 20.0, 8.0).mk("C2", "newLNode", "g0").c("setSize", "C2", 21.0, 9.0)
                .mk("C3", "newLNode", "g0").c("setSize", "C3", 22.0, 10.0);
        b.prop("A", TOP_COMMENTS, List.of(ref("C1"), ref("C2"))).prop("A", BOTTOM_COMMENTS, List.of(ref("C3")));
        return b;
    }

    static void geometryOf(B b, String adapter, String tag) {
        b.q(tag + ".size", "getSize", adapter).q(tag + ".position", "getPosition", adapter)
                .q(tag + ".volatileId", "getVolatileId", adapter);
    }

    static void s10Graph() {
        B b = adapterGraph();
        b.q("ga", "LGraphAdapters.adaptGraph", null, "g0");
        for (int i = 0; i < 4; i++) {
            b.q("na" + i, "adapterAt", "ga", "nodes", i);
        }
        b.q("nodes", "adapterItems", "ga", "nodes");
        b.q("size", "getSize", "ga").c("setSize", "ga", 70.0, 50.0).q("size.after", "getSize", "ga")
                .q("graphSize.after", "getSize", "g0");
        b.q("volatileId", "getVolatileId", "ga").c("setVolatileId", "ga", 7).q("volatileId.after", "getVolatileId", "ga")
                .q("graphId.after", "getVolatileId", "ga");
        b.q("hasDirection", "hasProperty", "ga", DIRECTION).q("direction", "getProperty", "ga", DIRECTION);
        b.q("position", "getPosition", "ga").q("setPosition", "setPosition", "ga", 1.0, 2.0);
        add("site/lgraphAdapters/graph-adapter", "LGraphAdapters", b);

        b = adapterGraph();
        b.q("ga", "LGraphAdapters.adaptGraphTransparent", null, "g0", true);
        b.q("nodes", "adapterItems", "ga", "nodes");
        add("site/lgraphAdapters/graph-adapter-transparent", "LGraphAdapters", b);

        for (String filter : List.of("all", "normal", "none")) {
            b = adapterGraph();
            for (boolean ns : new boolean[] {false, true}) {
                for (boolean comments : new boolean[] {false, true}) {
                    String ga = "ga." + ns + "." + comments;
                    b.q(ga, "LGraphAdapters.adaptGraphFiltered", null, "g0", ns, comments, filter);
                    b.q(ga + ".nodes", "adapterItems", ga, "nodes");
                }
            }
            add("site/lgraphAdapters/graph-adapter-filter-" + filter, "LGraphAdapters", b);
        }
    }

    static void s10Nodes() {
        B b = adapterGraph();
        b.q("ga", "LGraphAdapters.adaptGraphFiltered", null, "g0", true, true, "all");
        String[] names = {"A", "C1", "C2", "C3", "D", "B", "X"};
        for (int i = 0; i < names.length; i++) {
            String na = "na" + i;
            b.q(na, "adapterAt", "ga", "nodes", i);
            b.q(na + ".element", "adapterElement", na);
            geometryOf(b, na, na);
            b.q(na + ".margin", "getMargin", na).q(na + ".padding", "getPadding", na)
                    .q(na + ".compound", "isCompoundNode", na).q(na + ".graph", "getGraph", na);
            b.q(na + ".ports", "adapterItems", na, "ports").q(na + ".labels", "adapterItems", na, "labels");
            b.q(na + ".incoming", "getIncomingEdges", na).q(na + ".outgoing", "getOutgoingEdges", na);
        }
        b.c("setSize", "na0", 80.0, 45.0).c("setPosition", "na0", 11.0, 12.0)
                .c("setMargin", "na0", 9.0, 8.0, 7.0, 6.0).c("setPadding", "na0", 1.0, 2.0, 3.0, 4.0)
                .c("setVolatileId", "na0", 42);
        stateAll(b, "A.after", "A");
        b.q("na0.hasProperty", "hasProperty", "na0", COMPOUND_NODE).q("na0.property", "getProperty", "na0", COMPOUND_NODE);
        add("site/lgraphAdapters/node-adapters", "LGraphAdapters", b);

        b = adapterGraph();
        b.q("standalone", "LGraphAdapters.adaptNode", null, "A", true).q("standalone.graph", "getGraph", "standalone");
        b.q("standalone.ports", "adapterItems", "standalone", "ports");
        b.q("plain", "LGraphAdapters.adaptNode", null, "B", false).q("plain.graph", "getGraph", "plain");
        add("site/lgraphAdapters/node-adapter-standalone", "LGraphAdapters", b);
    }

    static void s10Ports() {
        for (boolean ns : new boolean[] {false, true}) {
            B b = adapterGraph();
            b.q("ga", "LGraphAdapters.adaptGraphFiltered", null, "g0", ns, false, "all");
            for (int i = 0; i < 4; i++) {
                b.q("na" + i, "adapterAt", "ga", "nodes", i);
            }
            for (int i = 0; i < A_PORTS.length; i++) {
                String pa = "pa" + i;
                b.q(pa, "adapterAt", "na0", "ports", i);
                geometryOf(b, pa, pa);
                b.q(pa + ".side", "getSide", pa).q(pa + ".margin", "getMargin", pa)
                        .q(pa + ".compound", "hasCompoundConnections", pa);
                b.q(pa + ".labels", "adapterItems", pa, "labels");
                b.q(pa + ".incoming", "getIncomingEdges", pa).q(pa + ".outgoing", "getOutgoingEdges", pa);
            }
            b.c("setMargin", "pa0", 1.0, 2.0, 3.0, 4.0).c("setPosition", "pa0", 5.0, 6.0).c("setSize", "pa0", 7.0, 8.0);
            stateAll(b, "pn1.after", "pn1");
            b.q("dummyPort", "adapterAt", "na1", "ports", 0).q("dummyPort.incoming", "getIncomingEdges", "dummyPort")
                    .q("dummyPort.outgoing", "getOutgoingEdges", "dummyPort");
            b.q("pa0.labels.again", "adapterItems", "pa0", "labels").q("pa0.incoming.again", "getIncomingEdges", "pa0");
            add("site/lgraphAdapters/port-adapters-" + (ns ? "transparent" : "plain"), "LGraphAdapters", b);
        }
    }

    static void s10Labels() {
        B b = adapterGraph();
        b.q("ga", "LGraphAdapters.adaptGraphFiltered", null, "g0", false, false, "all");
        b.q("na0", "adapterAt", "ga", "nodes", 0).q("pa0", "adapterAt", "na0", "ports", 0)
                .q("pa2", "adapterAt", "na0", "ports", 2);
        b.q("nodeLabel", "adapterAt", "na0", "labels", 0).q("portLabel", "adapterAt", "pa0", "labels", 0);
        for (String l : List.of("nodeLabel", "portLabel")) {
            b.q(l + ".text", "getText", l).q(l + ".side", "getSide", l);
            geometryOf(b, l, l);
            b.q(l + ".element", "adapterElement", l);
        }
        b.c("setSize", "nodeLabel", 31.0, 13.0).c("setPosition", "nodeLabel", 4.0, 5.0);
        stateAll(b, "A.l.after", "A.l");
        b.q("loose", "LGraphAdapters.adaptLabel", null, "pn2.l").q("loose.text", "getText", "loose")
                .q("loose.side", "getSide", "loose").q("loose.hasSide", "hasProperty", "loose", LABEL_SIDE);
        b.q("edge", "adapterAt", "pa2", "outgoing", 0).q("edge.element", "adapterElement", "edge")
                .q("edge.labels", "adapterItems", "edge", "edgeLabels");
        b.q("edgeLabel", "adapterAt", "edge", "edgeLabels", 0).q("edgeLabel.text", "getText", "edgeLabel")
                .q("edgeLabel.side", "getSide", "edgeLabel");
        add("site/lgraphAdapters/label-and-edge-adapters", "LGraphAdapters", b);
    }

    static void s10Sort() {
        B b = new B();
        Object[][] ports = {{"s2", "SOUTH", 40.0, 0.0, null}, {"w2", "WEST", 0.0, 30.0, null},
            {"n1", "NORTH", 30.0, 0.0, null}, {"e1", "EAST", 0.0, 5.0, null}, {"s1", "SOUTH", 10.0, 0.0, null},
            {"e2", "EAST", 0.0, 20.0, null}, {"w1", "WEST", 0.0, 5.0, null}, {"n2", "NORTH", 5.0, 0.0, null},
            {"i1", "EAST", 0.0, 50.0, 1}, {"i0", "EAST", 0.0, 60.0, 0}, {"i1b", "EAST", 0.0, 10.0, 1}};
        for (String constraints : List.of("FIXED_ORDER", "FIXED_POS", "FREE", "FIXED_SIDE")) {
            String n = "S." + constraints;
            b.node(n, "g0", 50, 50).prop(n, PORT_CONSTRAINTS, E(PC, constraints));
            for (Object[] p : ports) {
                String name = n + "." + p[0];
                b.port(name, n, (String) p[1], (Double) p[2], (Double) p[3], 2, 2);
                if (p[4] != null) {
                    b.prop(name, PORT_INDEX, I((Integer) p[4]));
                }
            }
            b.q(n + ".adapter", "LGraphAdapters.adaptNode", null, n, false).c("sortPortList", n + ".adapter");
            b.q(n + ".order", "getPorts", n);
        }
        b.node("U", "g0", 50, 50).prop("U", PORT_CONSTRAINTS, E(PC, "FIXED_ORDER"));
        b.mk("u1", "newLPort").c("setNode", "u1", "U").mk("u2", "newLPort").c("setNode", "u2", "U");
        b.q("U.adapter", "LGraphAdapters.adaptNode", null, "U", false).q("U.sort", "sortPortList", "U.adapter");
        add("site/lgraphAdapters/sortPortList", "LGraphAdapters", b);
    }

    static void s10Compare() {
        B b = new B();
        b.node("n", "g0", 50, 50);
        Object[][] ports = {{"n1", "NORTH", 10.0, 0.0, null}, {"n2", "NORTH", 30.0, 0.0, null},
            {"e1", "EAST", 0.0, 10.0, null}, {"e2", "EAST", 0.0, 30.0, null}, {"s1", "SOUTH", 10.0, 0.0, null},
            {"s2", "SOUTH", 30.0, 0.0, null}, {"w1", "WEST", 0.0, 10.0, null}, {"w2", "WEST", 0.0, 30.0, null},
            {"i1", "EAST", 0.0, 50.0, 1}, {"i2", "EAST", 0.0, 5.0, 2}, {"i3", "EAST", 0.0, 7.0, 2}};
        for (Object[] p : ports) {
            b.port("c." + p[0], "n", (String) p[1], (Double) p[2], (Double) p[3], 2, 2);
            if (p[4] != null) {
                b.prop("c." + p[0], PORT_INDEX, I((Integer) p[4]));
            }
        }
        b.mk("c.u1", "newLPort").c("setNode", "c.u1", "n").mk("c.u2", "newLPort").c("setNode", "c.u2", "n");
        String[][] pairs = {{"n1", "n2"}, {"n2", "n1"}, {"n1", "n1"}, {"e1", "e2"}, {"e2", "e1"}, {"s1", "s2"},
            {"s2", "s1"}, {"w1", "w2"}, {"w2", "w1"}, {"n1", "e1"}, {"e1", "n1"}, {"w1", "s1"}, {"i1", "i2"},
            {"i2", "i1"}, {"i2", "i3"}, {"i1", "e1"}, {"e1", "i1"}, {"u1", "u2"}, {"u1", "n1"}, {"n1", "u1"}};
        for (String[] pr : pairs) {
            b.q("compare." + pr[0] + "." + pr[1], "LGraphAdapters.compare", null, "c." + pr[0], "c." + pr[1]);
        }
        add("site/lgraphAdapters/portComparator", "LGraphAdapters", b);
    }

    static void s10() {
        s10Graph();
        s10Nodes();
        s10Ports();
        s10Labels();
        s10Sort();
        s10Compare();
    }

    // ------------------------------------------------------------------------------------------------------------
    // S11-S15: ElkGraphImporter / ElkGraphLayoutTransferrer rows over ELK JSON

    // ---- ELK JSON text builders (single quotes become double quotes in elkJson) ----

    static String js(String s) {
        return "'" + s + "'";
    }

    static String obj(String... fields) {
        List<String> kept = new ArrayList<>();
        for (String f : fields) {
            if (f != null && !f.isEmpty()) {
                kept.add(f);
            }
        }
        return "{" + String.join(",", kept) + "}";
    }

    static String jid(String id) {
        return "'id':" + js(id);
    }

    static String dim(double w, double h) {
        return "'width':" + w + ",'height':" + h;
    }

    static String at(double x, double y) {
        return "'x':" + x + ",'y':" + y;
    }

    /** 'layoutOptions':{...} from (property or id, value) pairs; the values are strings. */
    static String lo(Object... kv) {
        List<String> parts = new ArrayList<>();
        requirePairs(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            String key = kv[i] instanceof IProperty<?> p ? p.getId() : (String) kv[i];
            parts.add(js(key) + ":" + js((String) kv[i + 1]));
        }
        return "'layoutOptions':{" + String.join(",", parts) + "}";
    }

    static String arr(String name, String... items) {
        List<String> kept = new ArrayList<>();
        for (String i : items) {
            if (!i.isEmpty()) {
                kept.add(i);
            }
        }
        return kept.isEmpty() ? "" : "'" + name + "':[" + String.join(",", kept) + "]";
    }

    static String port(String id, double x, double y, String side, String... more) {
        List<String> f = new ArrayList<>(List.of(jid(id), at(x, y), dim(6, 6)));
        if (side != null) {
            f.add(lo(CoreOptions.PORT_SIDE, side));
        }
        f.addAll(Arrays.asList(more));
        return obj(f.toArray(new String[0]));
    }

    static String label(String text, double x, double y, String... more) {
        List<String> f = new ArrayList<>(List.of("'text':" + js(text), at(x, y), dim(20, 8)));
        f.addAll(Arrays.asList(more));
        return obj(f.toArray(new String[0]));
    }

    static String edge(String id, String source, String target, String... more) {
        List<String> f = new ArrayList<>(List.of(jid(id), "'sources':[" + js(source) + "]", "'targets':[" + js(target) + "]"));
        f.addAll(Arrays.asList(more));
        return obj(f.toArray(new String[0]));
    }

    static String leaf(String id, double w, double h, String... more) {
        List<String> f = new ArrayList<>(List.of(jid(id), dim(w, h)));
        f.addAll(Arrays.asList(more));
        return obj(f.toArray(new String[0]));
    }

    record TransformCase(String id, String group, Supplier<ElkNode> prepare, String target) { }

    static final Map<String, TransformCase> CASES = new LinkedHashMap<>();

    /** Cases whose import throws (the row records the exception and stops there). */
    static final Set<String> IMPORT_THROWS = new HashSet<>();

    static void throwsAtImport(String group, String name) {
        IMPORT_THROWS.add("site/transform/" + group + "/" + name);
    }

    static void transformCase(String group, String name, String json, String target) {
        String id = "site/transform/" + group + "/" + name;
        CASES.put(id, new TransformCase(id, group, elkJson(json), target));
    }

    static void transformCase(String group, String name, Supplier<ElkNode> prepare, String target) {
        String id = "site/transform/" + group + "/" + name;
        CASES.put(id, new TransformCase(id, group, prepare, target));
    }

    /** import (optionally a nested target), dump the LGraph, transfer back, export the ELK graph. */
    static B transformSteps(String target, boolean importOnly) {
        B b = new B();
        b.q("graph", "importGraph", "elk", target);
        if (importOnly) {
            return b;
        }
        b.q("lgraph", "dumpLGraph", "g0");
        b.c("applyLayout", "g0");
        b.q("elk", "exportElk", "elk");
        return b;
    }

    // ---- S11: external ports ----

    /** The inner node's ports: edge votes, a port without edges, outside edges, self loops. */
    static String externalPortsJson(String constraints, String placement, boolean labels, boolean edges, boolean sides,
            boolean borderOffsets, String direction, boolean selfLoops) {
        String[][] ps = {{"pA", "200", "20", "EAST"}, {"pB", "0", "30", "WEST"}, {"pC", "200", "50", "EAST"},
            {"pD", "0", "0", "NORTH"}, {"pE", "0", "70", "WEST"}, {"pF", "60", "100", "SOUTH"},
            {"pS1", "30", "0", "NORTH"}, {"pS2", "30", "100", "SOUTH"}, {"pS3", "200", "80", "EAST"},
            {"pS4", "200", "90", "EAST"}};
        List<String> ports = new ArrayList<>();
        for (String[] p : ps) {
            List<String> more = new ArrayList<>();
            if (labels) {
                boolean extra = p[0].equals("pB") || p[0].equals("pE");
                more.add(arr("labels", label("lbl " + p[0], p[3].equals("WEST") ? -24 : 8, -1),
                        extra ? label("", 0, 0) : "", extra ? label("hidden " + p[0], 0, 0, lo(CoreOptions.NO_LAYOUT, "true")) : ""));
            }
            if (borderOffsets && p[0].equals("pA")) {
                more.add(lo(CoreOptions.PORT_BORDER_OFFSET, "-3.0"));
            }
            ports.add(port(p[0], parseDoubleArg("port x", p[1]), parseDoubleArg("port y", p[2]), sides ? p[3] : null,
                    more.toArray(new String[0])));
        }
        List<String> inside = new ArrayList<>(), outside = new ArrayList<>();
        if (edges) {
            inside.addAll(List.of(edge("eA", "c1", "pA"), edge("eB", "pB", "c2"), edge("eC1", "c1", "pC"),
                    edge("eC2", "pC", "c2")));
            outside.addAll(List.of(edge("eE", "ext1", "pE"), edge("eF", "pF", "ext2")));
            outside.addAll(List.of(
                    edge("loopIn", "pS1", "pS2", lo("org.eclipse.elk.insideSelfLoops.yo", "true")),
                    edge("loopOut", "pS3", "pS4")));
        }
        String innerOptions = direction == null
                ? lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.PORT_CONSTRAINTS, constraints,
                        CoreOptions.PORT_LABELS_PLACEMENT, placement, "org.eclipse.elk.insideSelfLoops.activate", String.valueOf(selfLoops))
                : lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.PORT_CONSTRAINTS, constraints,
                        CoreOptions.PORT_LABELS_PLACEMENT, placement, "org.eclipse.elk.insideSelfLoops.activate",
                        String.valueOf(selfLoops), CoreOptions.DIRECTION, direction);
        String inner = obj(jid("inner"), dim(200, 100), innerOptions, arr("ports", ports.toArray(new String[0])),
                arr("children", leaf("c1", 20, 20), leaf("c2", 20, 20)), arr("edges", inside.toArray(new String[0])));
        List<String> rootEdges = outside;
        return obj(jid("root"), lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN"),
                arr("children", inner, leaf("ext1", 20, 20), leaf("ext2", 20, 20)),
                arr("edges", rootEdges.toArray(new String[0])));
    }

    static void s11() {
        String[][] variants = {
            {"free-votes-inside-labels", "FREE", "INSIDE", "true", "true", "false", "false"},
            {"free-votes-outside-labels", "FREE", "OUTSIDE", "true", "true", "false", "false"},
            {"free-votes-fixed-labels", "FREE", "FIXED", "true", "true", "false", "false"},
            {"free-votes-no-labels", "FREE", "OUTSIDE", "false", "true", "false", "false"},
            {"fixed-side-outside-labels", "FIXED_SIDE", "OUTSIDE", "true", "true", "true", "false"},
            {"fixed-side-inside-labels-border-offset", "FIXED_SIDE", "INSIDE", "true", "true", "true", "true"},
            {"fixed-pos-labels", "FIXED_POS", "OUTSIDE", "true", "true", "true", "false"},
            {"undefined-constraints", "UNDEFINED", "OUTSIDE", "true", "true", "false", "false"},
            {"no-edges-inside-labels", "FREE", "INSIDE", "true", "false", "false", "false"},
            {"no-edges-outside-labels", "FREE", "OUTSIDE", "true", "false", "false", "false"},
            {"no-edges-no-labels", "FREE", "INSIDE", "false", "false", "false", "false"}};
        for (String[] v : variants) {
            transformCase("externalPorts", v[0], externalPortsJson(v[1], v[2], v[3].equals("true"),
                    v[4].equals("true"), v[5].equals("true"), v[6].equals("true"), null, true), "inner");
        }
        for (String direction : List.of("DOWN", "LEFT", "UP")) {
            transformCase("externalPorts", "free-votes-direction-" + lower(direction),
                    externalPortsJson("FREE", "OUTSIDE", true, true, false, false, direction, true), "inner");
        }
        transformCase("externalPorts", "self-loops-not-activated", externalPortsJson("FREE", "INSIDE", true, true, false,
                false, null, false), "inner");
        for (String[] fixed : new String[][] {{"fixed-placement-empty-outside-labels", "[]"},
            {"fixed-placement-next-to-port-outside-labels", "[NEXT_TO_PORT_IF_POSSIBLE]"}}) {
            transformCase("externalPorts", fixed[0], externalPortsJson("FIXED_SIDE", fixed[1], true, true, true, false,
                    null, true), "inner");
        }
    }

    // ---- S12: inside self loops ----

    static String insideSelfLoopsJson(String hostOptions, String rootOptions) {
        return insideSelfLoopsJson(hostOptions, rootOptions, false);
    }

    static String insideSelfLoopsJson(String hostOptions, String rootOptions, boolean nodeSelfLoop) {
        String host = obj(jid("host"), dim(80, 60), hostOptions,
                arr("ports", port("ha", 80, 10, "EAST"), port("hb", 0, 10, "WEST"), port("hc", 80, 40, "EAST")));
        String hostNoYo = obj(jid("plainHost"), dim(80, 60), lo("org.eclipse.elk.insideSelfLoops.activate", "true"),
                arr("ports", port("pa", 80, 10, "EAST"), port("pb", 0, 10, "WEST")));
        String dormant = leaf("dormant", 30, 30, lo("org.eclipse.elk.insideSelfLoops.activate", "false"));
        return obj(jid("root"), rootOptions, arr("children", host, hostNoYo, dormant, leaf("other", 30, 30)),
                arr("edges", edge("loopIn", "ha", "hb", lo("org.eclipse.elk.insideSelfLoops.yo", "true")),
                        edge("loopOut", "hc", "hb"), edge("plain", "other", "ha"), edge("toOther", "hc", "other"),
                        edge("nodeLoop", "pa", "pb"),
                        nodeSelfLoop ? edge("hostSelf", "host", "host", lo("org.eclipse.elk.insideSelfLoops.yo", "true")) : ""));
    }

    static void s12() {
        String active = lo("org.eclipse.elk.insideSelfLoops.activate", "true");
        transformCase("insideSelfLoops", "flat-target", insideSelfLoopsJson(active, ""), "host");
        transformCase("insideSelfLoops", "flat-root", insideSelfLoopsJson(active, ""), null);
        transformCase("insideSelfLoops", "flat-target-node-self-loop", insideSelfLoopsJson(active, "", true), "host");
        throwsAtImport("insideSelfLoops", "flat-target-node-self-loop");
        String include = lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN");
        transformCase("insideSelfLoops", "hierarchical-host-without-include-children", insideSelfLoopsJson(active, include), null);
        throwsAtImport("insideSelfLoops", "hierarchical-host-without-include-children");
        String hostInclude = lo("org.eclipse.elk.insideSelfLoops.activate", "true", CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN");
        transformCase("insideSelfLoops", "hierarchical-host-include-children", insideSelfLoopsJson(hostInclude, include),
                null);
        transformCase("insideSelfLoops", "model-order-nodes-and-edges", insideSelfLoopsJson(hostInclude,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", LayeredOptions.CONSIDER_MODEL_ORDER_STRATEGY,
                        "NODES_AND_EDGES")), null);
        transformCase("insideSelfLoops", "model-order-cycle-breaking", insideSelfLoopsJson(hostInclude,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", LayeredOptions.CYCLE_BREAKING_STRATEGY,
                        "MODEL_ORDER")), null);
        transformCase("insideSelfLoops", "model-order-flat-target", insideSelfLoopsJson(active,
                lo(LayeredOptions.CONSIDER_MODEL_ORDER_STRATEGY, "PREFER_EDGES")), "host");
        transformCase("insideSelfLoops", "model-order-layering", insideSelfLoopsJson(hostInclude,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", LayeredOptions.LAYERING_STRATEGY,
                        "BF_MODEL_ORDER")), null);
    }

    // ---- S13: hierarchy ----

    static String hierarchyJson(String rootOptions, String aOptions, boolean cross) {
        return hierarchyJson(rootOptions, aOptions, cross, true);
    }

    static String hierarchyJson(String rootOptions, String aOptions, boolean cross, boolean descendantEdge) {
        String a1 = obj(jid("A1"), dim(40, 30), arr("ports", port("a1p", 40, 10, "EAST"), port("a1q", 0, 10, "WEST")));
        String a2x = leaf("A2x", 20, 20, arr("ports", port("a2xp", 20, 5, "EAST")));
        String a2 = obj(jid("A2"), dim(100, 60), arr("children", a2x, leaf("A2y", 20, 20)),
                arr("edges", edge("eIn", "A2x", "A2y")),
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN"));
        String a = obj(jid("A"), dim(300, 200), aOptions,
                arr("ports", port("aOut", 300, 20, "EAST"), port("aIn", 0, 20, "WEST")),
                arr("children", a1, a2),
                arr("edges", edge("eSib", "A1", "A2"), edge("eUp", "a1p", "aOut"), edge("eDown", "aIn", "a1q"),
                        edge("deepInA", "A1", "A2x"), descendantEdge ? edge("eSelfDesc", "A", "A1") : "",
                        descendantEdge ? edge("eAscend", "A1", "A") : ""));
        String b = obj(jid("B"), dim(40, 30), arr("ports", port("bIn", 0, 10, "WEST")));
        return obj(jid("root"), rootOptions, arr("children", a, b, leaf("C", 30, 30)),
                cross ? arr("edges", edge("x1", "A1", "B"), edge("x2", "a1p", "bIn"), edge("x3", "A2x", "C"),
                        edge("x4", "C", "A2y"), edge("x5", "a2xp", "B"), edge("far", "A1", "A2"))
                : arr("edges", edge("x6", "B", "C")));
    }

    static void s13() {
        String include = lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN");
        transformCase("hierarchy", "three-levels", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN"), true), null);
        transformCase("hierarchy", "three-levels-base-spacing", hierarchyJson(
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", LayeredOptions.SPACING_BASE_VALUE, "7.5"),
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", LayeredOptions.SPACING_BASE_VALUE, "9.0",
                        CoreOptions.DIRECTION, "DOWN"), true), null);
        transformCase("hierarchy", "three-levels-min-size", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.NODE_SIZE_CONSTRAINTS,
                        "[PORTS, NODE_LABELS, MINIMUM_SIZE]", CoreOptions.NODE_SIZE_MINIMUM, "(150, 90)"), true), null);
        transformCase("hierarchy", "mixed-handling-cross-edges", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "SEPARATE_CHILDREN"), true), null);
        throwsAtImport("hierarchy", "mixed-handling-cross-edges");
        transformCase("hierarchy", "mixed-handling", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "SEPARATE_CHILDREN"), false), null);
        transformCase("hierarchy", "layered-algorithm-child", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.ALGORITHM, "org.eclipse.elk.layered"),
                true), null);
        transformCase("hierarchy", "other-algorithm-child", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.ALGORITHM, "org.eclipse.elk.box"),
                false), null);
        transformCase("hierarchy", "no-layout-child", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN", CoreOptions.NO_LAYOUT, "true"), false), null);
        throwsAtImport("hierarchy", "no-layout-child");
        transformCase("hierarchy", "nested-target", hierarchyJson(include,
                lo(CoreOptions.HIERARCHY_HANDLING, "INCLUDE_CHILDREN"), true, false), "A");
        transformCase("hierarchy", "flat-root", hierarchyJson("", "", false), null);
    }
}
