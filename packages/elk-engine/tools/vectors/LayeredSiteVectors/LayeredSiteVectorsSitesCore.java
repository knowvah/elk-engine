// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// S4-S9.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.Field;
import java.util.*;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.layered.options.Spacings;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.properties.IProperty;

abstract class LayeredSiteVectorsSitesCore extends LayeredSiteVectorsRows {

    // ------------------------------------------------------------------------------------------------------------
    // S4-S5: computeGraphProperties, createPort, provideCollectorPort, initializePort

    static B graphPropertiesBase(String direction) {
        B b = new B();
        b.prop("g0", DIRECTION, E(DIR, direction));
        b.node("cmt", "g0", 10, 10).prop("cmt", COMMENT_BOX, Z(true));
        b.node("hyp", "g0", 10, 10).prop("hyp", HYPERNODE, Z(true));
        b.node("cmtHyp", "g0", 10, 10).prop("cmtHyp", COMMENT_BOX, Z(true)).prop("cmtHyp", HYPERNODE, Z(true));
        b.node("ext", "g0", 10, 10).c("setType", "ext", "EXTERNAL_PORT");
        b.node("undef", "g0", 10, 10);
        b.node("free", "g0", 10, 10).prop("free", PORT_CONSTRAINTS, E(PC, "FREE"));
        b.node("fixed", "g0", 10, 10).prop("fixed", PORT_CONSTRAINTS, E(PC, "FIXED_SIDE"));
        b.node("hub", "g0", 30, 30).node("t1", "g0", 10, 10).node("t2", "g0", 10, 10);
        b.port("hub.out", "hub", "EAST", 30, 10, 4, 4).port("t1.in", "t1", "WEST", -4, 3, 4, 4)
                .port("t2.in", "t2", "WEST", -4, 3, 4, 4);
        b.edge("h1", "hub.out", "t1.in").edge("h2", "hub.out", "t2.in");
        b.node("sides", "g0", 30, 30);
        b.port("s.n", "sides", "NORTH", 10, -4, 4, 4).port("s.e", "sides", "EAST", 30, 10, 4, 4)
                .port("s.s", "sides", "SOUTH", 10, 30, 4, 4).port("s.w", "sides", "WEST", -4, 10, 4, 4);
        b.node("loop", "g0", 30, 30);
        b.port("loop.out", "loop", "EAST", 30, 10, 4, 4).port("loop.in", "loop", "WEST", -4, 10, 4, 4);
        b.edge("selfLoop", "loop.out", "loop.in");
        String[] placements = {"CENTER", "HEAD", "TAIL"};
        for (int i = 0; i < placements.length; i++) {
            String l = "lab" + placements[i];
            b.label(l, "h1", placements[i], 0, 0, 5, 5).prop(l, EDGE_LABELS_PLACEMENT, E("EdgeLabelPlacement", placements[i]));
        }
        return b;
    }

    static void recordGraphProperties(B b, String suffix) {
        b.q("graphProperties." + suffix, "getProperty", "g0", GRAPH_PROPERTIES);
        for (String n : List.of("cmt", "hyp", "cmtHyp", "ext", "undef", "free", "fixed", "hub", "sides", "loop")) {
            b.q(n + ".portConstraints." + suffix, "getProperty", n, PORT_CONSTRAINTS);
        }
    }

    static void s4() {
        for (String direction : List.of("RIGHT", "DOWN", "UP", "LEFT")) {
            B b = graphPropertiesBase(direction);
            b.c("LGraphUtil.computeGraphProperties", null, "g0");
            recordGraphProperties(b, "first");
            b.c("LGraphUtil.computeGraphProperties", null, "g0");
            recordGraphProperties(b, "second");
            b.prop("g0", GRAPH_PROPERTIES, SETOF("GraphProperties", "HYPERNODES", "PARTITIONS", "NORTH_SOUTH_PORTS"));
            b.c("LGraphUtil.computeGraphProperties", null, "g0");
            recordGraphProperties(b, "prefilled");
            add("site/lgraphutil/graphProperties/" + lower(direction), "LGraphUtil", b);
        }
        B b = new B();
        b.node("a", "g0", 10, 10).prop("a", PORT_CONSTRAINTS, E(PC, "FREE"));
        b.c("LGraphUtil.computeGraphProperties", null, "g0");
        b.q("graphProperties", "getProperty", "g0", GRAPH_PROPERTIES);
        add("site/lgraphutil/graphProperties/all-free", "LGraphUtil", b);
        b = new B();
        b.c("LGraphUtil.computeGraphProperties", null, "g0");
        b.q("graphProperties", "getProperty", "g0", GRAPH_PROPERTIES);
        add("site/lgraphutil/graphProperties/empty", "LGraphUtil", b);
    }

    static B portBase(String constraints, boolean sized) {
        B b = new B();
        b.node("n", "g0", sized ? 40 : 0, sized ? 30 : 0).c("setPosition", "n", 10.0, 20.0);
        if (constraints != null) {
            b.prop("n", PORT_CONSTRAINTS, E(PC, constraints));
        }
        return b;
    }

    static void createPorts(B b, String tag, double[] endpoint, String graph, boolean collectorUndefined) {
        for (String type : List.of("INPUT", "OUTPUT", "UNDEFINED")) {
            String name = "port." + tag + "." + type;
            Object[] args = {"n", endpoint == null ? null : List.of(endpoint[0], endpoint[1]), type, graph};
            b.q(name, "LGraphUtil.createPort", null, args);
            if (!(collectorUndefined && type.equals("UNDEFINED"))) {
                stateAll(b, name + ".state", name);
            }
        }
        b.q("graphProperties." + tag, "getProperty", graph, GRAPH_PROPERTIES);
    }

    static void s5CreatePort() {
        Map<String, B> bases = new LinkedHashMap<>();
        bases.put("free", portBase("FREE", true));
        B merge = portBase("FREE", true).prop("g0", MERGE_EDGES, Z(true));
        merge.node("n2", "g0", 40, 30).prop("n2", PORT_CONSTRAINTS, E(PC, "FIXED_SIDE"));
        bases.put("merge-edges", merge);
        B hyper = portBase("FREE", true).prop("n", HYPERNODE, Z(true));
        hyper.node("n2", "g0", 40, 30).prop("n2", PORT_CONSTRAINTS, E(PC, "FIXED_ORDER")).prop("n2", HYPERNODE, Z(true));
        bases.put("hypernode", hyper);
        String[][] dirs = {{"LEFT", null}, {"RIGHT", null}, {"UP", null}, {"DOWN", null}, {"UNDEFINED", "1.6"},
            {"UNDEFINED", "0.5"}};
        for (Map.Entry<String, B> base : bases.entrySet()) {
            B b = base.getValue();
            for (String[] d : dirs) {
                String tag = d[0] + (d[1] == null ? "" : "-aspect-" + d[1]);
                b.prop("g0", DIRECTION, E(DIR, d[0]));
                if (d[1] != null) {
                    b.prop("g0", ASPECT_RATIO, D(parseDoubleArg("aspect ratio", d[1])));
                }
                boolean collects = base.getKey().equals("merge-edges") || base.getKey().equals("hypernode");
                createPorts(b, tag, null, "g0", collects);
                if (collects) {
                    b.q("port2." + tag, "LGraphUtil.createPort", null, "n2", null, "OUTPUT", "g0");
                    stateAll(b, "port2." + tag + ".state", "port2." + tag);
                }
            }
            add("site/lgraphutil/ports/createPort-" + base.getKey() + "-no-endpoint", "LGraphUtil", b);
        }
        double[][] endpoints = {{12, 35}, {48, 35}, {30, 22}, {30, 48}, {30, 35}, {0, 0}, {100, 100}, {2, -50}};
        for (boolean sized : new boolean[] {true, false}) {
            B b = portBase("FIXED_POS", sized);
            for (String d : List.of("LEFT", "RIGHT", "UP", "DOWN")) {
                b.prop("g0", DIRECTION, E(DIR, d));
                for (int i = 0; i < endpoints.length; i++) {
                    String name = "port." + d + ".e" + i;
                    b.q(name, "LGraphUtil.createPort", null, "n", List.of(endpoints[i][0], endpoints[i][1]),
                            i % 2 == 0 ? "INPUT" : "OUTPUT", "g0");
                    state(b, name + ".state", name, PORT_BORDER_OFFSET);
                }
                b.q("graphProperties." + d, "getProperty", "g0", GRAPH_PROPERTIES);
            }
            add("site/lgraphutil/ports/createPort-with-endpoint-" + (sized ? "sized" : "zero-size"), "LGraphUtil", b);
        }
    }

    static void s5Collector() {
        B b = new B();
        for (String s : SIDES) {
            String n = "n" + s;
            b.node(n, "g0", 40, 30);
            b.q("in." + s, "LGraphUtil.provideCollectorPort", null, "g0", n, "INPUT", s);
            stateAll(b, "in." + s + ".state", "in." + s);
            b.q("in." + s + ".again", "LGraphUtil.provideCollectorPort", null, "g0", n, "INPUT", "SOUTH");
            b.q("out." + s, "LGraphUtil.provideCollectorPort", null, "g0", n, "OUTPUT", s);
            stateAll(b, "out." + s + ".state", "out." + s);
            b.q("out." + s + ".again", "LGraphUtil.provideCollectorPort", null, "g0", n, "OUTPUT", "NORTH");
        }
        b.node("nu", "g0", 40, 30);
        b.q("undefinedType", "LGraphUtil.provideCollectorPort", null, "g0", "nu", "UNDEFINED", "EAST");
        b.q("undefinedSide", "LGraphUtil.provideCollectorPort", null, "g0", "nu", "INPUT", "UNDEFINED");
        stateAll(b, "undefinedSide.state", "undefinedSide");
        add("site/lgraphutil/ports/provideCollectorPort", "LGraphUtil", b);
    }

    static final double[][] INIT_POSITIONS = {{-6, 10}, {44, 10}, {10, -8}, {10, 32}, {18, 13}, {30, 3}, {30, 20},
        {18, 22}, {0, 0}};

    static void s5Initialize() {
        for (String d : DIRECTIONS) {
            B b = portBase(null, true);
            int k = 0;
            for (String constraints : List.of("FREE", "FIXED_SIDE", "FIXED_RATIO")) {
                for (double[] pos : INIT_POSITIONS) {
                    String q = "q" + k++;
                    b.mk(q, "newLPort").c("setSize", q, 4.0, 4.0).c("setPosition", q, pos[0], pos[1]).c("setNode", q, "n");
                    b.c("LGraphUtil.initializePort", null, q, constraints, d, null);
                    state(b, q + ".after", q, PORT_BORDER_OFFSET, PORT_RATIO_OR_POSITION);
                }
            }
            add("site/lgraphutil/ports/initializePort-undefined-side-" + lower(d), "LGraphUtil", b);
        }
        B b = portBase(null, false);
        int k = 0;
        for (String constraints : List.of("FIXED_SIDE", "FIXED_RATIO")) {
            for (String side : ALL_SIDES) {
                String q = "q" + k++;
                b.mk(q, "newLPort").c("setSize", q, 4.0, 4.0).c("setPosition", q, 10.0, 10.0).c("setNode", q, "n");
                if (!side.equals("UNDEFINED")) {
                    b.c("setSide", q, side);
                }
                b.c("LGraphUtil.initializePort", null, q, constraints, "RIGHT", null);
                state(b, q + ".after", q, PORT_BORDER_OFFSET, PORT_RATIO_OR_POSITION);
            }
        }
        add("site/lgraphutil/ports/initializePort-zero-size", "LGraphUtil", b);

        b = portBase(null, true);
        k = 0;
        for (String constraints : List.of("FREE", "FIXED_SIDE", "FIXED_ORDER", "FIXED_RATIO", "FIXED_POS", "UNDEFINED")) {
            for (String side : SIDES) {
                for (boolean anchor : new boolean[] {false, true}) {
                    String q = "q" + k++;
                    b.mk(q, "newLPort").c("setSize", q, 4.0, 4.0).c("setPosition", q, 10.0, 12.0).c("setNode", q, "n")
                            .c("setSide", q, side);
                    b.c("LGraphUtil.initializePort", null, q, constraints, "RIGHT", anchor ? List.of(1.0, 2.0) : null);
                    state(b, q + ".after", q, PORT_RATIO_OR_POSITION);
                }
            }
        }
        add("site/lgraphutil/ports/initializePort-defined-side", "LGraphUtil", b);

        b = portBase(null, true);
        k = 0;
        for (String constraints : List.of("FREE", "FIXED_SIDE", "FIXED_RATIO")) {
            for (double[] pos : INIT_POSITIONS) {
                String q = "q" + k++;
                b.mk(q, "newLPort").c("setSize", q, 4.0, 4.0).c("setPosition", q, pos[0], pos[1]).c("setNode", q, "n");
                b.c("LGraphUtil.initializePort", null, q, constraints, "RIGHT", List.of(2.5, 1.5));
                state(b, q + ".after", q, PORT_BORDER_OFFSET, PORT_RATIO_OR_POSITION);
            }
        }
        add("site/lgraphutil/ports/initializePort-undefined-side-explicit-anchor", "LGraphUtil", b);

        b = portBase(null, true);
        for (boolean preset : new boolean[] {false, true}) {
            String q = "q" + preset;
            b.mk(q, "newLPort").c("setSize", q, 4.0, 4.0).c("setPosition", q, 44.0, 10.0).c("setNode", q, "n");
            if (preset) {
                b.prop(q, PORT_BORDER_OFFSET, D(7.0));
            }
            b.c("LGraphUtil.initializePort", null, q, "FIXED_SIDE", "RIGHT", null);
            state(b, q + ".after", q, PORT_BORDER_OFFSET);
        }
        add("site/lgraphutil/ports/initializePort-border-offset-preset", "LGraphUtil", b);
    }

    static void s5() {
        s5CreatePort();
        s5Collector();
        s5Initialize();
    }

    // ------------------------------------------------------------------------------------------------------------
    // S6-S9: external port dummies, other LGraphUtil members, Spacings, Tarjan

    static B externalBase() {
        B b = new B();
        b.c("setSize", "g0", 120.0, 90.0).c("setPadding", "g0", 5.0, 6.0, 7.0, 8.0).c("setOffset", "g0", 2.0, 3.0);
        b.mk("holder", "newLPort");
        return b;
    }

    /** Creates the dummy of a holder, then records it, its port and the position the graph reports for its side. */
    static void externalDummy(B b, String constraints, String side, int netFlow, String direction) {
        b.q("dummy", "LGraphUtil.createExternalPortDummy", null, "holder", constraints, side, netFlow,
                List.of(100.0, 80.0), List.of(7.0, 9.0), List.of(6.0, 4.0), direction, "g0");
        stateAll(b, "dummy.state", "dummy");
        b.q("dummyPort", "portAt", "dummy", 0);
        stateAll(b, "dummyPort.state", "dummyPort");
        b.c("setPosition", "dummy", 30.0, 40.0);
        b.q("position", "LGraphUtil.getExternalPortPosition", null, "g0", "dummy", 6.0, 4.0);
        state(b, "dummy.moved", "dummy", EXT_PORT_SIDE);
        stateAll(b, "holder.state", "holder");
    }

    static void s6() {
        for (String side : SIDES) {
            for (boolean explicit : new boolean[] {false, true}) {
                for (boolean negative : new boolean[] {true, false}) {
                    B b = externalBase();
                    b.prop("holder", PORT_BORDER_OFFSET, D(negative ? -4.0 : 3.0));
                    if (explicit) {
                        b.prop("holder", PORT_ANCHOR, tv("vector", List.of(1.5, 2.5)));
                    }
                    externalDummy(b, "FIXED_POS", side, 0, "RIGHT");
                    add("site/lgraphutil/externalPorts/" + lower(side) + "-" + (explicit ? "explicit" : "implicit")
                            + "-anchor-" + (negative ? "negative" : "positive") + "-offset", "LGraphUtil", b);
                }
            }
        }
        for (String side : SIDES) {
            B b = externalBase().prop("holder", PORT_INDEX, I(3));
            externalDummy(b, "FIXED_ORDER", side, 0, "RIGHT");
            add("site/lgraphutil/externalPorts/fixed-order-index-" + lower(side), "LGraphUtil", b);
            b = externalBase();
            externalDummy(b, "FIXED_ORDER", side, 0, "RIGHT");
            add("site/lgraphutil/externalPorts/fixed-order-no-index-" + lower(side), "LGraphUtil", b);
            b = externalBase();
            externalDummy(b, "FIXED_RATIO", side, 0, "RIGHT");
            add("site/lgraphutil/externalPorts/fixed-ratio-" + lower(side), "LGraphUtil", b);
            b = externalBase();
            externalDummy(b, "FIXED_SIDE", side, 0, "RIGHT");
            add("site/lgraphutil/externalPorts/fixed-side-" + lower(side), "LGraphUtil", b);
        }
        B b = externalBase();
        externalDummy(b, "FIXED_SIDE", "UNDEFINED", 0, "RIGHT");
        add("site/lgraphutil/externalPorts/fixed-side-undefined", "LGraphUtil", b);
        for (String direction : List.of("RIGHT", "LEFT", "UP", "DOWN", "UNDEFINED")) {
            for (int netFlow : new int[] {1, 0, -1}) {
                b = externalBase();
                externalDummy(b, netFlow == 0 ? "UNDEFINED" : "FREE", "UNDEFINED", netFlow, direction);
                add("site/lgraphutil/externalPorts/free-" + lower(direction) + "-netflow" + (netFlow < 0 ? "-negative" : netFlow == 0 ? "-zero" : "-positive"),
                        "LGraphUtil", b);
            }
        }
    }

    static void s7() {
        B b = new B();
        b.prop("g0", SPACING_NODE_NODE, D(20.0)).prop("g0", id(CoreOptions.SPACING_EDGE_NODE), D(21.0));
        b.node("plain", "g0", 10, 10);
        b.node("emptyIndividual", "g0", 10, 10).prop("emptyIndividual", SPACING_INDIVIDUAL, individual(new LinkedHashMap<>()));
        b.node("otherIndividual", "g0", 10, 10).prop("otherIndividual", SPACING_INDIVIDUAL,
                individual(Map.of(id(CoreOptions.SPACING_EDGE_NODE), D(7.0))));
        b.node("individual", "g0", 10, 10).prop("individual", SPACING_INDIVIDUAL,
                individual(Map.of(SPACING_NODE_NODE, D(5.0))));
        b.mk("loose", "newLNode", (Object) null);
        b.mk("looseIndividual", "newLNode", (Object) null).prop("looseIndividual", SPACING_INDIVIDUAL,
                individual(Map.of(SPACING_NODE_NODE, D(6.0))));
        b.mk("looseEmptyIndividual", "newLNode", (Object) null).prop("looseEmptyIndividual", SPACING_INDIVIDUAL,
                individual(new LinkedHashMap<>()));
        for (String n : List.of("plain", "emptyIndividual", "otherIndividual", "individual", "loose", "looseIndividual",
                "looseEmptyIndividual")) {
            b.q(n + ".nodeNode", "LGraphUtil.getIndividualOrInherited", null, n, SPACING_NODE_NODE);
        }
        add("site/lgraphutil/other/individualOrInherited", "LGraphUtil", b);

        b = new B();
        b.q("empty", "LGraphUtil.getMinimalModelOrder", null, "g0");
        b.node("a", "g0", 1, 1).node("b", "g0", 1, 1).node("c", "g0", 1, 1);
        b.q("noOrders", "LGraphUtil.getMinimalModelOrder", null, "g0");
        b.prop("a", MODEL_ORDER, I(5)).prop("c", MODEL_ORDER, I(2));
        b.q("withOrders", "LGraphUtil.getMinimalModelOrder", null, "g0");
        b.prop("b", MODEL_ORDER, I(9));
        b.q("withMore", "LGraphUtil.getMinimalModelOrder", null, "g0");
        add("site/lgraphutil/other/minimalModelOrder", "LGraphUtil", b);

        b = new B();
        b.q("rightByDefault", "LGraphUtil.getDirection", null, "g0");
        b.prop("g0", ASPECT_RATIO, D(0.5)).q("downByAspect", "LGraphUtil.getDirection", null, "g0");
        b.prop("g0", ASPECT_RATIO, D(1.0)).q("rightAtOne", "LGraphUtil.getDirection", null, "g0");
        b.prop("g0", DIRECTION, E(DIR, "UP")).q("up", "LGraphUtil.getDirection", null, "g0");
        add("site/lgraphutil/other/direction", "LGraphUtil", b);
    }

    // ---- S8: Spacings ----

    static final List<IProperty<Double>> SPACING_OPTIONS = List.of(LayeredOptions.SPACING_NODE_NODE,
            LayeredOptions.SPACING_NODE_NODE_BETWEEN_LAYERS, LayeredOptions.SPACING_EDGE_NODE,
            LayeredOptions.SPACING_EDGE_NODE_BETWEEN_LAYERS, LayeredOptions.SPACING_EDGE_EDGE,
            LayeredOptions.SPACING_EDGE_EDGE_BETWEEN_LAYERS, LayeredOptions.SPACING_LABEL_NODE,
            LayeredOptions.SPACING_PORT_PORT, LayeredOptions.SPACING_LABEL_PORT_VERTICAL,
            LayeredOptions.SPACING_LABEL_PORT_HORIZONTAL);

    /** The (type, type) cells the precomputed table of a Spacings fills, by reflection on its private arrays. */
    static List<String[]> spacingCells(boolean horizontal) {
        try {
            Field f = Spacings.class.getDeclaredField(horizontal ? "nodeTypeSpacingOptionsHorizontal"
                    : "nodeTypeSpacingOptionsVertical");
            f.setAccessible(true);
            Object[][] table = (Object[][]) f.get(new Spacings(new LGraph()));
            List<String[]> cells = new ArrayList<>();
            LNode.NodeType[] types = LNode.NodeType.values();
            for (int i = 0; i < table.length; i++) {
                for (int j = 0; j < table.length; j++) {
                    if (table[i][j] != null) {
                        cells.add(new String[] {types[i].name(), types[j].name()});
                    }
                }
            }
            return cells;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot read the spacing table", e);
        }
    }

    static B spacingsBase() {
        B b = new B();
        double v = 11;
        for (IProperty<Double> p : SPACING_OPTIONS) {
            b.prop("g0", id(p), D(v++));
        }
        for (String t : NODE_TYPES) {
            b.mk("t." + t, "newLNode", "g0").c("setType", "t." + t, t);
            b.mk("o." + t, "newLNode", "g0").c("setType", "o." + t, t);
            Map<String, Object> over = new LinkedHashMap<>();
            over.put(id(LayeredOptions.SPACING_NODE_NODE), D(101));
            over.put(id(LayeredOptions.SPACING_EDGE_EDGE), D(102));
            over.put(id(LayeredOptions.SPACING_EDGE_NODE_BETWEEN_LAYERS), D(103));
            b.prop("o." + t, SPACING_INDIVIDUAL, individual(over));
        }
        b.mk("sp", "newSpacings", "g0");
        return b;
    }

    static void s8() {
        for (boolean horizontal : new boolean[] {true, false}) {
            String dir = horizontal ? "horizontal" : "vertical";
            B nodes = spacingsBase(), types = spacingsBase();
            for (String[] cell : spacingCells(horizontal)) {
                String key = cell[0] + "." + cell[1];
                String op = horizontal ? "getHorizontalSpacing" : "getVerticalSpacing";
                nodes.q("plain.plain." + key, op + "Nodes", "sp", "t." + cell[0], "t." + cell[1]);
                nodes.q("over.plain." + key, op + "Nodes", "sp", "o." + cell[0], "t." + cell[1]);
                nodes.q("plain.over." + key, op + "Nodes", "sp", "t." + cell[0], "o." + cell[1]);
                nodes.q("over.over." + key, op + "Nodes", "sp", "o." + cell[0], "o." + cell[1]);
                types.q(key, op + "Types", "sp", cell[0], cell[1]);
            }
            add("site/spacings/" + dir + "-nodes", "Spacings", nodes);
            add("site/spacings/" + dir + "-node-types", "Spacings", types);
        }
        B b = spacingsBase();
        b.node("n1", "g0", 1, 1).node("n2", "g0", 1, 1);
        b.mk("lbl", "newLLabel", "x");
        b.mk("holderPort", "newLPort");
        b.q("nodes", "getHorizontalSpacingElements", "sp", "n1", "n2");
        b.q("nodeAndLabel", "getHorizontalSpacingElements", "sp", "n1", "lbl");
        b.q("labelAndNode", "getHorizontalSpacingElements", "sp", "lbl", "n1");
        b.q("portAndPort", "getHorizontalSpacingElements", "sp", "holderPort", "holderPort");
        b.q("graphAndNode", "getHorizontalSpacingElements", "sp", "g0", "n1");
        add("site/spacings/horizontal-elements", "Spacings", b);

        b = spacingsBase();
        b.node("plain", "g0", 1, 1).node("withIndividual", "g0", 1, 1).node("emptyIndividual", "g0", 1, 1);
        b.prop("withIndividual", SPACING_INDIVIDUAL, individual(Map.of(SPACING_NODE_NODE, D(77.0))));
        b.prop("emptyIndividual", SPACING_INDIVIDUAL, individual(new LinkedHashMap<>()));
        for (String n : List.of("plain", "withIndividual", "emptyIndividual")) {
            b.q(n + ".nodeNode", "Spacings.getIndividualOrDefault", null, n, SPACING_NODE_NODE);
            b.q(n + ".edgeEdge", "Spacings.getIndividualOrDefault", null, n, id(LayeredOptions.SPACING_EDGE_EDGE));
        }
        add("site/spacings/individualOrDefault", "Spacings", b);
    }

    // ---- S9: Tarjan ----

    /** Nodes n0..n8 with the edges below; every edge gets an out port on its source and an in port on its target. */
    static B tarjanBase(int[][] edges) {
        B b = new B();
        for (int i = 0; i < 9; i++) {
            b.node("n" + i, "g0", 10, 10);
        }
        for (int i = 0; i < edges.length; i++) {
            b.mk("po" + i, "newLPort").c("setNode", "po" + i, "n" + edges[i][0]);
            b.mk("pi" + i, "newLPort").c("setNode", "pi" + i, "n" + edges[i][1]);
            b.edge("e" + i, "po" + i, "pi" + i);
        }
        return b;
    }

    static final int[][] TARJAN_EDGES = {{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}, {4, 3}, {4, 5}, {5, 6}, {6, 6}, {7, 7},
        {1, 0}};

    static void recordTarjan(B b, String tag, int edgeCount) {
        for (int i = 0; i < 9; i++) {
            b.q("n" + i + ".id." + tag, "getProperty", "n" + i, TARJAN_ID);
            b.q("n" + i + ".lowlink." + tag, "getProperty", "n" + i, TARJAN_LOWLINK);
            b.q("n" + i + ".onStack." + tag, "getProperty", "n" + i, TARJAN_ON_STACK);
        }
        for (int i = 0; i < edgeCount; i++) {
            b.q("e" + i + ".cycle." + tag, "getProperty", "e" + i, IS_PART_OF_CYCLE);
        }
        b.q("components." + tag, "tarjanComponents", "t");
        b.q("componentIds." + tag, "tarjanComponentIds", "t");
    }

    static void s9() {
        List<List<Integer>> reversals = List.of(List.of(), List.of(2), List.of(2, 4, 8), List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
        for (List<Integer> reversed : reversals) {
            B b = tarjanBase(TARJAN_EDGES);
            List<Object> names = new ArrayList<>();
            reversed.forEach(i -> names.add("e" + i));
            b.mk("t", "newTarjan", names);
            for (int i : reversed) {
                b.c("setProperty", "e" + i, IS_PART_OF_CYCLE, Z(true));
            }
            b.c("resetTarjan", "t", "g0");
            recordTarjan(b, "reset", TARJAN_EDGES.length);
            b.c("tarjan", "t", "g0");
            recordTarjan(b, "run", TARJAN_EDGES.length);
            b.c("tarjan", "t", "g0");
            recordTarjan(b, "again", TARJAN_EDGES.length);
            b.c("resetTarjan", "t", "g0");
            b.c("tarjan", "t", "g0");
            recordTarjan(b, "afterReset", TARJAN_EDGES.length);
            add("site/tarjan/reversed-" + (reversed.isEmpty() ? "none" : String.join("-", reversed.stream().map(String::valueOf).toList())),
                    "Tarjan", b);
        }
        B b = tarjanBase(TARJAN_EDGES);
        b.mk("t", "newTarjan", List.of());
        b.c("resetTarjan", "t", "g0");
        b.c("stronglyConnected", "t", "n0");
        recordTarjan(b, "fromN0", TARJAN_EDGES.length);
        b.c("stronglyConnected", "t", "n7");
        recordTarjan(b, "andN7", TARJAN_EDGES.length);
        add("site/tarjan/direct-visit", "Tarjan", b);
    }
}
