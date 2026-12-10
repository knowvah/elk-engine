// SPDX-License-Identifier: EPL-2.0
// Helper 8 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// S14 and S16-S18.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;

abstract class LayeredSiteVectorsSitesTransform extends LayeredSiteVectorsSitesAdapters {

    // ---- S14: miscellaneous importer and transferrer branches ----

    static void s14() {
        transformCase("misc", "undefined-port-side-fixed", obj(jid("root"), dim(100, 80),
                lo(CoreOptions.PORT_CONSTRAINTS, "FIXED_SIDE"),
                arr("ports", port("r1", -3, 20, null), port("r2", 98, 20, null), port("r3", 0, 0, null),
                        port("r4", 40, -3, null), port("r5", 40, 78, null)),
                arr("children", obj(jid("n"), dim(30, 30), lo(CoreOptions.PORT_CONSTRAINTS, "FIXED_SIDE"),
                        arr("ports", port("p1", -3, 10, null), port("p2", 28, 10, null), port("p3", 0, 0, null),
                                port("p4", 10, -3, null), port("p5", 10, 28, null))))), null);
        transformCase("misc", "undefined-port-side-zero-size-graph", obj(jid("root"), lo(CoreOptions.PORT_CONSTRAINTS,
                "FIXED_SIDE"), arr("ports", port("r1", 10, 10, null)), arr("children", leaf("n", 20, 20))), null);
        transformCase("misc", "undefined-port-side-free", obj(jid("root"), dim(100, 80),
                arr("ports", port("r1", -3, 20, null), port("r2", 98, 20, null)),
                arr("children", leaf("n", 20, 20))), null);
        transformCase("misc", "node-size-minimum-fixed-graph-size", obj(jid("root"), arr("children",
                obj(jid("host"), dim(80, 60), lo(CoreOptions.NODE_SIZE_CONSTRAINTS, "[MINIMUM_SIZE]",
                        CoreOptions.NODE_SIZE_MINIMUM, "(120, 90)", CoreOptions.NODE_SIZE_FIXED_GRAPH_SIZE, "true"),
                        arr("children", leaf("c1", 20, 20), leaf("c2", 20, 20)),
                        arr("edges", edge("e1", "c1", "c2"))))), "host");
        transformCase("misc", "node-size-minimum-free-graph-size", obj(jid("root"), arr("children",
                obj(jid("host"), dim(80, 60), lo(CoreOptions.NODE_SIZE_CONSTRAINTS, "[PORT_LABELS, MINIMUM_SIZE]",
                        CoreOptions.NODE_SIZE_MINIMUM, "(120, 90)"),
                        arr("ports", port("hp", 80, 10, "EAST", arr("labels", label("host port", 8, 0)))),
                        arr("children", leaf("c1", 20, 20), leaf("c2", 20, 20)),
                        arr("edges", edge("e1", "c1", "c2"))))), "host");
        transformCase("misc", "bend-points-interactive", obj(jid("root"), lo(LayeredOptions.CROSSING_MINIMIZATION_STRATEGY,
                "INTERACTIVE"), arr("children", leaf("a", 20, 20, at(0, 0)), leaf("b", 20, 20, at(100, 40)),
                leaf("c", 20, 20, at(200, 0))),
                arr("edges", edge("e1", "a", "b", "'sections':[{'id':'s1','startPoint':{'x':20,'y':10},'endPoint':{'x':100,'y':50},"
                                + "'bendPoints':[{'x':50,'y':10},{'x':50,'y':50}]}]",
                        "'junctionPoints':[{'x':50,'y':10}]"),
                        edge("e2", "b", "c", "'sections':[{'id':'s2','startPoint':{'x':120,'y':50},'endPoint':{'x':200,'y':10}}]"),
                        edge("e3", "a", "c", "'sections':[{'id':'s3','startPoint':{'x':20,'y':10},'endPoint':{'x':200,'y':10},"
                                + "'bendPoints':[{'x':100,'y':-20}]}]"))), null);
        transformCase("misc", "bend-points-node-placement-interactive", obj(jid("root"),
                lo(LayeredOptions.NODE_PLACEMENT_STRATEGY, "INTERACTIVE"), arr("children", leaf("a", 20, 20),
                        leaf("b", 20, 20, at(60, 0))), arr("edges", edge("e1", "a", "b",
                        "'sections':[{'id':'s1','startPoint':{'x':20,'y':10},'endPoint':{'x':60,'y':10},"
                                + "'bendPoints':[{'x':40,'y':0}]}]"))), null);
        transformCase("misc", "edge-with-section-fixed-side", obj(jid("root"), arr("children",
                obj(jid("a"), dim(40, 40), lo(CoreOptions.PORT_CONSTRAINTS, "FIXED_SIDE")),
                obj(jid("b"), dim(40, 40), at(100, 0), lo(CoreOptions.PORT_CONSTRAINTS, "FIXED_POS"))),
                arr("edges", edge("e1", "a", "b", "'sections':[{'id':'s1','startPoint':{'x':40,'y':10},'endPoint':{'x':100,'y':30}}]"),
                        edge("e2", "b", "a", "'sections':[{'id':'s2','startPoint':{'x':100,'y':35},'endPoint':{'x':40,'y':5}}]"))), null);
        transformCase("misc", "edge-with-section-descendant", obj(jid("root"), lo(CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN"), arr("children", obj(jid("host"), dim(100, 80), lo(CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN", CoreOptions.PORT_CONSTRAINTS, "FIXED_SIDE"), at(0, 0), arr("children",
                leaf("inner", 20, 20, at(30, 30))), arr("edges", edge("down", "host", "inner",
                "'sections':[{'id':'sd','startPoint':{'x':100,'y':40},'endPoint':{'x':30,'y':40}}]"))))), null);
        transformCase("misc", "edge-labels", obj(jid("root"), arr("children", leaf("a", 20, 20), leaf("b", 20, 20)),
                arr("edges", edge("e1", "a", "b", arr("labels", label("center", 0, 0,
                        lo(CoreOptions.EDGE_LABELS_PLACEMENT, "CENTER")),
                        label("head", 0, 0, lo(CoreOptions.EDGE_LABELS_PLACEMENT, "HEAD")),
                        label("tail", 0, 0, lo(CoreOptions.EDGE_LABELS_PLACEMENT, "TAIL")),
                        label("", 0, 0), label("hidden", 0, 0, lo(CoreOptions.NO_LAYOUT, "true")))))), null);
        transformCase("misc", "port-labels", obj(jid("root"), arr("children", obj(jid("n"), dim(40, 40),
                lo(CoreOptions.PORT_LABELS_PLACEMENT, "OUTSIDE"),
                arr("ports", port("p1", 40, 10, "EAST", arr("labels", label("one", 8, 0), label("", 0, 0),
                        label("hidden", 0, 0, lo(CoreOptions.NO_LAYOUT, "true")))),
                        port("p2", 0, 10, "WEST", arr("labels", label("two", -24, 0))),
                        port("p3", 10, 40, "SOUTH", lo(CoreOptions.NO_LAYOUT, "true")))))), null);
        transformCase("misc", "node-labels-and-placement", obj(jid("root"), arr("children",
                obj(jid("n"), dim(60, 40), lo(CoreOptions.NODE_LABELS_PLACEMENT, "[H_CENTER, V_TOP, INSIDE]"),
                        arr("labels", label("title", 0, 0), label("", 0, 0))),
                obj(jid("m"), dim(60, 40), at(100, 0), arr("labels", label("untouched", 0, 0))),
                obj(jid("k"), dim(60, 40), at(200, 0), lo(CoreOptions.NO_LAYOUT, "true")))), null);
        transformCase("misc", "parent-node-layout-flags", obj(jid("root"), arr("children", obj(jid("host"), dim(80, 60),
                lo(CoreOptions.NODE_SIZE_CONSTRAINTS, "[PORT_LABELS]", CoreOptions.NODE_SIZE_OPTIONS, "[COMPUTE_PADDING]",
                        CoreOptions.PADDING, "[top=3.0,left=4.0,bottom=5.0,right=6.0]"),
                arr("children", leaf("c1", 20, 20), leaf("c2", 20, 20)), arr("edges", edge("e1", "c1", "c2"))))), "host");
        transformCase("misc", "parent-node-layout-flags-root", obj(jid("root"), lo(CoreOptions.NODE_SIZE_CONSTRAINTS,
                "[NODE_LABELS]", CoreOptions.NODE_SIZE_OPTIONS, "[COMPUTE_PADDING]"),
                arr("children", leaf("c1", 20, 20), leaf("c2", 20, 20)), arr("edges", edge("e1", "c1", "c2"))), null);
        transformCase("misc", "splines-routing-and-target-offset", obj(jid("root"), lo(CoreOptions.EDGE_ROUTING, "SPLINES"),
                arr("children", leaf("a", 20, 20), leaf("b", 20, 20)), arr("edges", edge("e1", "a", "b"))), null);
        transformCase("misc", "network-simplex-flexibility", obj(jid("root"), lo(LayeredOptions.NODE_PLACEMENT_STRATEGY,
                "NETWORK_SIMPLEX"), arr("children", leaf("a", 20, 20, lo(
                        LayeredOptions.NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY, "NODE_SIZE")),
                leaf("b", 20, 20), leaf("c", 20, 20, lo(LayeredOptions.NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY,
                        "NONE")))), null);
        transformCase("misc", "no-layout-edges", obj(jid("root"), arr("children", leaf("a", 20, 20), leaf("b", 20, 20),
                leaf("skip", 20, 20, lo(CoreOptions.NO_LAYOUT, "true"))),
                arr("edges", edge("e1", "a", "b"), edge("e2", "a", "b", lo(CoreOptions.NO_LAYOUT, "true")))), null);
        transformCase("misc", "no-layout-edge-to-skipped-node", obj(jid("root"), arr("children", leaf("a", 20, 20),
                leaf("skip", 20, 20, lo(CoreOptions.NO_LAYOUT, "true"))), arr("edges", edge("e3", "a", "skip"))), null);
        throwsAtImport("misc", "no-layout-edge-to-skipped-node");
        transformCase("misc", "no-layout-edges-hierarchical", obj(jid("root"), lo(CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN"), arr("children", leaf("a", 20, 20), leaf("b", 20, 20),
                leaf("skip", 20, 20, lo(CoreOptions.NO_LAYOUT, "true"))),
                arr("edges", edge("e1", "a", "b"), edge("e2", "a", "b", lo(CoreOptions.NO_LAYOUT, "true")),
                        edge("e3", "a", "skip"))), null);
        transformCase("misc", "lookup-miss-other-algorithm", obj(jid("root"), lo(CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN"), arr("children", leaf("a", 20, 20), obj(jid("box"), dim(60, 60),
                lo(CoreOptions.ALGORITHM, "org.eclipse.elk.box"), arr("children", leaf("inside", 20, 20)))),
                arr("edges", edge("e1", "a", "inside"))), null);
        transformCase("misc", "invalid-hyperedge-flat", obj(jid("root"), arr("children", leaf("a", 20, 20),
                leaf("b", 20, 20), leaf("c", 20, 20)), arr("edges", obj(jid("h"), "'sources':['a','b']", "'targets':['c']"))), null);
        transformCase("misc", "invalid-hyperedge-hierarchical", obj(jid("root"), lo(CoreOptions.HIERARCHY_HANDLING,
                "INCLUDE_CHILDREN"), arr("children", leaf("a", 20, 20), leaf("b", 20, 20), leaf("c", 20, 20)),
                arr("edges", obj(jid("h"), "'sources':['a','b']", "'targets':['c']"))), null);
    }

    static void importThrows() {
        for (String n : List.of("lookup-miss-other-algorithm", "invalid-hyperedge-flat", "invalid-hyperedge-hierarchical")) {
            throwsAtImport("misc", n);
        }
    }

    static void targetOffset() {
        Supplier<ElkNode> prepare = elkJson(obj(jid("root"), arr("children", leaf("a", 20, 20), leaf("b", 20, 20)),
                arr("edges", edge("e1", "a", "b"))));
        String edge = LayeredSiteVectorsSitesLate.importedNames(prepare, null).stream().filter(n -> n.contains("/e")).findFirst().orElseThrow();
        B b = new B();
        b.q("graph", "importGraph", "elk", (Object) null);
        b.prop(edge, id(InternalProperties.TARGET_OFFSET), tv("vector", List.of(3.0, -2.0)));
        b.q("lgraph", "dumpLGraph", "g0");
        b.c("applyLayout", "g0");
        b.q("elk", "exportElk", "elk");
        add("site/transform/misc/target-offset", "ElkGraphTransformer", prepare, b);
        b = new B();
        b.q("graph", "importGraph", "elk", (Object) null);
        b.prop(edge, id(InternalProperties.TARGET_OFFSET), tv("vector", List.of(3.0, -2.0)));
        b.q("nm", "applyLayoutNonMutating", "g0").q("elk", "exportElk", "nm");
        add("site/transform/nonMutating/target-offset", "ElkGraphLayoutTransferrer", prepare, b);
    }

    static void originless() {
        B b = new B();
        b.node("n", "g0", 10, 10);
        b.c("applyLayout", "g0");
        stateAll(b, "graph.after", "g0");
        stateAll(b, "node.after", "n");
        add("site/transform/misc/apply-layout-without-origin", "ElkGraphTransformer", b);
    }

    static void invalidEdges() {
        for (String missing : List.of("source", "target")) {
            for (boolean hierarchical : new boolean[] {false, true}) {
                B b = new B();
                b.mk("elk", "newElkGraph").c("elkSetIdentifier", "elk", "root");
                if (hierarchical) {
                    b.prop("elk", id(CoreOptions.HIERARCHY_HANDLING), E("HierarchyHandling", "INCLUDE_CHILDREN"));
                }
                b.q("ka", "newElkNode", "elk").c("elkSetIdentifier", "ka", "a").c("elkSetDimensions", "ka", 20.0, 20.0);
                b.q("ke", "newElkEdge", "elk").c("elkSetIdentifier", "ke", "e");
                if (missing.equals("source")) {
                    b.c("elkAddTarget", "ke", "ka");
                } else {
                    b.c("elkAddSource", "ke", "ka");
                }
                b.q("graph", "importGraph", "elk", (Object) null);
                add("site/transform/misc/invalid-edge-no-" + missing + (hierarchical ? "-hierarchical" : "-flat"),
                        "ElkGraphTransformer", b);
            }
        }
    }

    static void transformRows() {
        s11();
        s12();
        s13();
        s14();
        importThrows();
        for (TransformCase c : CASES.values()) {
            add(c.id(), "ElkGraphTransformer", c.prepare(), transformSteps(c.target(), IMPORT_THROWS.contains(c.id())));
        }
        invalidEdges();
        originless();
        targetOffset();
    }

    // ------------------------------------------------------------------------------------------------------------
    // S16-S18: LNode, LEdge, LPort bookkeeping

    static B layered2() {
        B b = new B();
        b.mk("L0", "newLayer", "g0").c("layersAdd", "g0", "L0").mk("L1", "newLayer", "g0").c("layersAdd", "g0", "L1");
        return b;
    }

    static void layerStates(B b, String tag) {
        b.q("L0." + tag, "state", "L0", List.of()).q("L1." + tag, "state", "L1", List.of());
    }

    static void s16SetLayer() {
        B b = layered2();
        b.mk("n", "newLNode", "g0").mk("m", "newLNode", "g0").mk("o", "newLNode", "g0");
        b.c("setLayer", "n", "L0");
        layerStates(b, "n.in.L0");
        b.q("n.index.L0", "getIndex", "n");
        b.c("setLayer", "n", "L1");
        layerStates(b, "n.in.L1");
        b.c("setLayer", "m", "L1").c("setLayer", "o", "L1");
        b.q("o.index", "getIndex", "o");
        b.c("setLayer", "n", "L1");
        layerStates(b, "n.again.L1");
        b.q("n.index.again", "getIndex", "n");
        b.c("setLayer", "n", (Object) null);
        layerStates(b, "n.null");
        b.q("n.layer", "getLayer", "n").q("n.index.null", "getIndex", "n");
        b.c("setLayerAt", "n", 0, "L1");
        layerStates(b, "n.at0");
        b.c("setLayerAt", "o", 0, "L0");
        layerStates(b, "o.moveAt0");
        b.c("setLayerAt", "m", 1, "L1");
        layerStates(b, "m.reinsertAt1");
        b.q("m.badIndexHigh", "setLayerAt", "m", 9, "L0");
        b.q("m.badIndexLow", "setLayerAt", "m", -1, "L0");
        layerStates(b, "after.bad");
        b.c("setLayerAt", "n", 7, null);
        layerStates(b, "n.toNull");
        b.q("n.layer.after", "getLayer", "n");
        add("site/lnode/setLayer", "LNode", b);
    }

    /** A node with, on every side, a port with an incoming edge, one with an outgoing edge, one with both, one with none. */
    static B portsMatrix() {
        B b = new B();
        b.node("n", "g0", 40, 40).node("far", "g0", 10, 10);
        b.mk("farOut", "newLPort").c("setNode", "farOut", "far").mk("farIn", "newLPort").c("setNode", "farIn", "far");
        for (String side : ALL_SIDES) {
            String s = side.toLowerCase(Locale.ROOT);
            for (String kind : List.of("in", "out", "both", "none")) {
                String p = "p." + s + "." + kind;
                b.mk(p, "newLPort").c("setNode", p, "n").c("setSide", p, side);
                if (kind.equals("in") || kind.equals("both")) {
                    b.edge("e." + s + "." + kind + ".in", "farOut", p);
                }
                if (kind.equals("out") || kind.equals("both")) {
                    b.edge("e." + s + "." + kind + ".out", p, "farIn");
                }
            }
        }
        return b;
    }

    static void s16Ports() {
        B b = portsMatrix();
        b.q("ports", "getPorts", "n");
        for (String type : PORT_TYPES) {
            b.q("type." + type, "getPortsOfType", "n", type);
        }
        for (String side : ALL_SIDES) {
            b.q("side." + side, "getPortsOfSide", "n", side);
        }
        for (String type : PORT_TYPES) {
            for (String side : ALL_SIDES) {
                b.q("typeSide." + type + "." + side, "getPortsOfTypeAndSide", "n", type, side);
            }
        }
        add("site/lnode/getPorts", "LNode", b);

        b = portsMatrix();
        b.q("incoming", "getIncomingEdges", "n").q("outgoing", "getOutgoingEdges", "n")
                .q("connected", "getConnectedEdges", "n");
        b.node("empty", "g0", 1, 1);
        b.q("empty.incoming", "getIncomingEdges", "empty").q("empty.outgoing", "getOutgoingEdges", "empty")
                .q("empty.connected", "getConnectedEdges", "empty");
        add("site/lnode/edgeIterables", "LNode", b);
    }

    static void s16View() {
        B b = new B();
        b.node("n", "g0", 40, 40);
        String[] sides = {"NORTH", "NORTH", "EAST", "SOUTH", "SOUTH", "SOUTH", "WEST"};
        for (int i = 0; i < sides.length; i++) {
            b.port("v" + i, "n", sides[i], 0, 0, 2, 2);
        }
        for (String side : ALL_SIDES) {
            b.q("before." + side, "getPortSideView", "n", side);
        }
        b.q("before.size.SOUTH", "portSideViewSize", "n", "SOUTH").q("before.get.SOUTH.1", "portSideViewGet", "n", "SOUTH", 1);
        b.c("cachePortSides", "n");
        for (String side : ALL_SIDES) {
            b.q("cached." + side, "getPortSideView", "n", side);
        }
        b.q("cached.get.NORTH.0", "portSideViewGet", "n", "NORTH", 0).q("cached.get.NORTH.2", "portSideViewGet", "n", "NORTH", 2)
                .q("cached.get.SOUTH.-1", "portSideViewGet", "n", "SOUTH", -1);
        b.q("set.SOUTH.0", "portSideViewSet", "n", "SOUTH", 0, "v6");
        b.q("ports.afterSet", "getPorts", "n");
        b.q("cached.SOUTH.afterSet", "getPortSideView", "n", "SOUTH");
        b.q("set.NORTH.1", "portSideViewSet", "n", "NORTH", 1, "v3");
        b.q("set.NORTH.5", "portSideViewSet", "n", "NORTH", 5, "v3");
        b.q("ports.afterSets", "getPorts", "n");
        b.node("one", "g0", 10, 10).port("one0", "one", "EAST", 0, 0, 1, 1).port("one1", "one", "EAST", 0, 0, 1, 1);
        b.q("one.EAST", "getPortSideView", "one", "EAST").q("one.NORTH", "getPortSideView", "one", "NORTH");
        b.c("cachePortSides", "one");
        b.q("one.cached.EAST", "getPortSideView", "one", "EAST").q("one.cached.WEST", "getPortSideView", "one", "WEST");
        b.node("none", "g0", 10, 10);
        for (String side : ALL_SIDES) {
            b.q("none." + side, "getPortSideView", "none", side);
        }
        b.c("cachePortSides", "none");
        for (String side : ALL_SIDES) {
            b.q("none.cached." + side, "getPortSideView", "none", side);
        }
        b.port("one2", "one", "WEST", 0, 0, 1, 1);
        b.q("one.stale.WEST", "getPortSideView", "one", "WEST").q("one.stale.EAST", "getPortSideView", "one", "EAST");
        add("site/lnode/portSideView", "LNode", b);
    }

    static void s16Misc() {
        B b = layered2();
        b.mk("n", "newLNode", "g0").mk("m", "newLNode", "g0");
        b.q("n.index.noLayer", "getIndex", "n");
        b.c("setLayer", "m", "L0").c("setLayer", "n", "L0");
        b.q("n.index", "getIndex", "n").q("m.index", "getIndex", "m");
        b.c("setLayer", "m", "L1");
        b.q("n.index.afterMove", "getIndex", "n").q("m.index.afterMove", "getIndex", "m");
        add("site/lnode/getIndex", "LNode", b);

        b = layered2();
        b.mk("loose", "newLNode", (Object) null);
        b.mk("withGraph", "newLNode", "g0");
        b.mk("g1", "newLGraph");
        b.mk("otherGraph", "newLNode", "g1");
        b.mk("layered", "newLNode", (Object) null).c("setLayer", "layered", "L0");
        b.mk("both", "newLNode", "g1").c("setLayer", "both", "L1");
        for (String n : List.of("loose", "withGraph", "otherGraph", "layered", "both")) {
            b.q(n + ".graph", "getGraph", n);
        }
        add("site/lnode/getGraph", "LNode", b);

        b = new B();
        b.node("normalWithLabels", "g0", 1, 1).node("labelAllInline", "g0", 1, 1).node("labelMixed", "g0", 1, 1)
                .node("labelNoneInline", "g0", 1, 1).node("labelEmpty", "g0", 1, 1);
        b.mk("inl1", "newLLabel", "a").prop("inl1", EDGE_LABELS_INLINE, Z(true));
        b.mk("inl2", "newLLabel", "b").prop("inl2", EDGE_LABELS_INLINE, Z(true));
        b.mk("out1", "newLLabel", "c");
        b.c("setType", "labelAllInline", "LABEL").prop("labelAllInline", REPRESENTED_LABELS, List.of(ref("inl1"), ref("inl2")));
        b.c("setType", "labelMixed", "LABEL").prop("labelMixed", REPRESENTED_LABELS, List.of(ref("inl1"), ref("out1")));
        b.c("setType", "labelNoneInline", "LABEL").prop("labelNoneInline", REPRESENTED_LABELS, List.of(ref("out1")));
        b.c("setType", "labelEmpty", "LABEL").prop("labelEmpty", REPRESENTED_LABELS, List.of());
        b.prop("normalWithLabels", REPRESENTED_LABELS, List.of(ref("inl1")));
        for (String n : List.of("normalWithLabels", "labelAllInline", "labelMixed", "labelNoneInline", "labelEmpty")) {
            b.q(n + ".inline", "isInlineEdgeLabel", n);
        }
        add("site/lnode/isInlineEdgeLabel", "LNode", b);

        b = layered2();
        for (String type : NODE_TYPES) {
            String n = "t." + type;
            b.mk(n, "newLNode", "g0").c("setType", n, type);
            b.q(n + ".type", "getType", n).q(n + ".toString.noLayer", "toString", n)
                    .q(n + ".designation.noLayer", "getDesignation", n);
            b.c("setLayer", n, "L0");
            b.q(n + ".toString", "toString", n).q(n + ".designation", "getDesignation", n);
        }
        b.mk("labelled", "newLNode", "g0").label("labelled.l", "labelled", "caption", 0, 0, 1, 1);
        b.q("labelled.toString", "toString", "labelled").q("labelled.designation", "getDesignation", "labelled");
        b.mk("emptyLabelled", "newLNode", "g0").label("emptyLabelled.l", "emptyLabelled", "", 0, 0, 1, 1);
        b.q("emptyLabelled.toString", "toString", "emptyLabelled");
        b.mk("nullLabelled", "newLNode", "g0").mk("nullLabel", "newLLabel", (Object) null).c("labelsAdd", "nullLabelled", "nullLabel");
        b.q("nullLabelled.toString", "toString", "nullLabelled");
        add("site/lnode/strings", "LNode", b);
    }

    static void s16() {
        s16SetLayer();
        s16Ports();
        s16View();
        s16Misc();
    }

    // ---- S17: LEdge ----

    static B edgeBase() {
        B b = layered2();
        b.node("a", "g0", 20, 20).node("b", "g0", 20, 20).node("c", "g0", 20, 20);
        b.c("setLayer", "a", "L0").c("setLayer", "b", "L1").c("setLayer", "c", "L1");
        b.port("a.out", "a", "EAST", 20, 5, 2, 2).port("a.in", "a", "WEST", 0, 5, 2, 2)
                .port("b.in", "b", "WEST", 0, 5, 2, 2).port("b.out", "b", "EAST", 20, 5, 2, 2)
                .port("c.in", "c", "WEST", 0, 5, 2, 2).port("c.out", "c", "EAST", 20, 5, 2, 2);
        return b;
    }

    static void portsOf(B b, String tag) {
        for (String p : List.of("a.out", "a.in", "b.in", "b.out", "c.in", "c.out")) {
            b.q(tag + "." + p + ".incoming", "getIncomingEdges", p).q(tag + "." + p + ".outgoing", "getOutgoingEdges", p);
        }
    }

    static void s17Endpoints() {
        B b = edgeBase();
        b.mk("e", "newLEdge");
        b.q("e.source0", "getSource", "e").q("e.target0", "getTarget", "e");
        b.c("setSource", "e", "a.out").c("setTarget", "e", "b.in");
        portsOf(b, "linked");
        b.c("setSource", "e", "c.out").c("setTarget", "e", "c.in");
        portsOf(b, "moved");
        b.c("setSource", "e", (Object) null).c("setTarget", "e", (Object) null);
        portsOf(b, "cleared");
        b.q("e.source1", "getSource", "e").q("e.target1", "getTarget", "e");
        b.c("setSource", "e", "a.out");
        b.mk("f", "newLEdge").c("setSource", "f", "a.out").c("setTarget", "f", "b.in");
        b.mk("g", "newLEdge").c("setSource", "g", "a.out").c("setTarget", "g", "b.in");
        b.c("setTargetAndInsertAtIndex", "e", "b.in", 0);
        portsOf(b, "insertedFirst");
        b.c("setTargetAndInsertAtIndex", "e", "b.in", 2);
        portsOf(b, "insertedLast");
        b.c("setTargetAndInsertAtIndex", "e", "c.in", 0);
        portsOf(b, "insertedElsewhere");
        b.q("insert.badIndex", "setTargetAndInsertAtIndex", "e", "b.in", 9);
        b.q("e.target.afterBad", "getTarget", "e");
        portsOf(b, "afterBad");
        b.c("setTargetAndInsertAtIndex", "e", null, 0);
        b.q("e.target.null", "getTarget", "e");
        portsOf(b, "insertNull");
        add("site/ledge/endpoints", "LEdge", b);
    }

    static void s17Reverse() {
        for (boolean adapt : new boolean[] {false, true}) {
            for (String collect : List.of("none", "input", "output", "both")) {
                B b = edgeBase();
                if (collect.equals("input") || collect.equals("both")) {
                    b.prop("b.in", INPUT_COLLECT, Z(true));
                }
                if (collect.equals("output") || collect.equals("both")) {
                    b.prop("a.out", OUTPUT_COLLECT, Z(true));
                }
                b.edge("e", "a.out", "b.in").c("bendPointsAdd", "e", 1.0, 2.0).c("bendPointsAdd", "e", 3.0, 4.0);
                b.label("lTail", "e", "tail", 0, 0, 1, 1).prop("lTail", EDGE_LABELS_PLACEMENT, E("EdgeLabelPlacement", "TAIL"));
                b.label("lHead", "e", "head", 0, 0, 1, 1).prop("lHead", EDGE_LABELS_PLACEMENT, E("EdgeLabelPlacement", "HEAD"));
                b.label("lCenter", "e", "center", 0, 0, 1, 1).prop("lCenter", EDGE_LABELS_PLACEMENT, E("EdgeLabelPlacement", "CENTER"));
                b.q("reverse1", "reverse", "e", "g0", adapt);
                state(b, "e.after1", "e", REVERSED);
                b.q("e.bendPoints1", "getBendPoints", "e");
                for (String l : List.of("lTail", "lHead", "lCenter")) {
                    state(b, l + ".after1", l, EDGE_LABELS_PLACEMENT);
                }
                stateAll(b, "a.after1", "a");
                stateAll(b, "b.after1", "b");
                b.q("reverse2", "reverse", "e", "g0", adapt);
                state(b, "e.after2", "e", REVERSED);
                b.q("e.bendPoints2", "getBendPoints", "e");
                stateAll(b, "a.after2", "a");
                stateAll(b, "b.after2", "b");
                add("site/ledge/reverse-" + (adapt ? "adaptPorts" : "plain") + "-collect-" + collect, "LEdge", b);
            }
        }
        B b = edgeBase();
        b.edge("e", "a.out", "b.in");
        b.mk("loose", "newLEdge");
        b.q("reverse.unlinked", "reverse", "loose", "g0", false);
        add("site/ledge/reverse-unlinked", "LEdge", b);
    }

    static void s17Queries() {
        B b = edgeBase();
        b.edge("e", "a.out", "b.in").edge("same", "b.out", "b.in").edge("sameLayer", "b.out", "c.in")
                .mk("noSource", "newLEdge").c("setTarget", "noSource", "b.in")
                .mk("noTarget", "newLEdge").c("setSource", "noTarget", "a.out")
                .mk("none", "newLEdge");
        b.node("layerless1", "g0", 1, 1).node("layerless2", "g0", 1, 1);
        b.mk("lp1", "newLPort").c("setNode", "lp1", "layerless1").mk("lp2", "newLPort").c("setNode", "lp2", "layerless2");
        b.edge("layerlessEdge", "lp1", "lp2");
        b.mk("orphanPort", "newLPort").edge("orphanLoop", "orphanPort", "orphanPort");
        for (String e : List.of("e", "same", "sameLayer", "noSource", "noTarget", "none", "layerlessEdge", "orphanLoop")) {
            b.q(e + ".isSelfLoop", "isSelfLoop", e);
        }
        for (String e : List.of("e", "same", "sameLayer", "layerlessEdge")) {
            b.q(e + ".isInLayerEdge", "isInLayerEdge", e);
        }
        b.q("e.other.source", "getOtherPort", "e", "a.out").q("e.other.target", "getOtherPort", "e", "b.in")
                .q("e.other.stranger", "getOtherPort", "e", "c.in").q("e.other.null", "getOtherPort", "e", (Object) null);
        b.q("e.otherNode.source", "getOtherNode", "e", "a").q("e.otherNode.target", "getOtherNode", "e", "b")
                .q("e.otherNode.stranger", "getOtherNode", "e", "c");
        add("site/ledge/queries", "LEdge", b);
    }

    static void s17Strings() {
        B b = edgeBase();
        b.edge("plain", "a.out", "b.in");
        b.edge("labelled", "a.out", "c.in").label("labelled.l", "labelled", "caption", 0, 0, 1, 1);
        b.edge("emptyLabel", "a.in", "c.in").label("emptyLabel.l", "emptyLabel", "", 0, 0, 1, 1);
        b.mk("loose", "newLEdge").mk("half", "newLEdge").c("setSource", "half", "a.out");
        b.label("a.out.l", "a.out", "port name", 0, 0, 1, 1);
        b.label("a.l", "a", "node name", 0, 0, 1, 1);
        for (String e : List.of("plain", "labelled", "emptyLabel", "loose", "half")) {
            b.q(e + ".toString", "toString", e).q(e + ".designation", "getDesignation", e);
        }
        add("site/ledge/strings", "LEdge", b);
    }

    static void s17() {
        s17Endpoints();
        s17Reverse();
        s17Queries();
        s17Strings();
    }

    // ---- S18: LPort ----

    static void s18() {
        B b = edgeBase();
        b.mk("p", "newLPort").c("setSize", "p", 4.0, 6.0);
        b.q("p.node0", "getNode", "p").q("p.index0", "getIndex", "p");
        b.c("setNode", "p", "a");
        b.q("p.node1", "getNode", "p").q("p.index1", "getIndex", "p");
        b.c("setNode", "p", "b");
        b.q("p.node2", "getNode", "p").q("p.index2", "getIndex", "p");
        stateAll(b, "a.ports", "a");
        b.c("setNode", "p", (Object) null);
        b.q("p.node3", "getNode", "p").q("p.index3", "getIndex", "p");
        add("site/lport/setNode", "LPort", b);

        b = edgeBase();
        b.mk("q", "newLPort").c("setSize", "q", 6.0, 10.0).c("setNode", "q", "a");
        for (String side : ALL_SIDES) {
            b.c("setSide", "q", side);
            b.q("q.side." + side, "getSide", "q").q("q.anchor." + side, "getAnchor", "q");
        }
        b.c("setExplicitlySuppliedPortAnchor", "q", true).c("setAnchor", "q", 1.0, 1.0);
        b.q("q.explicit", "isExplicitlySuppliedPortAnchor", "q");
        for (String side : SIDES) {
            b.c("setSide", "q", side);
            b.q("q.explicit.side." + side, "getSide", "q").q("q.explicit.anchor." + side, "getAnchor", "q");
        }
        b.q("q.nullSide", "setSide", "q", (Object) null);
        b.q("q.side.afterNull", "getSide", "q");
        add("site/lport/setSide", "LPort", b);

        b = edgeBase();
        b.edge("e1", "a.out", "b.in").edge("e2", "c.out", "a.out").edge("e3", "a.out", "c.in")
                .edge("e4", "b.out", "a.in");
        b.node("lonely", "g0", 1, 1).mk("lonelyPort", "newLPort").c("setNode", "lonelyPort", "lonely");
        b.mk("danglingIn", "newLEdge").c("setTarget", "danglingIn", "a.in");
        for (String p : List.of("a.out", "a.in", "b.in", "c.in", "lonelyPort")) {
            b.q(p + ".degree", "getDegree", p).q(p + ".netFlow", "getNetFlow", p);
            b.q(p + ".incoming", "getIncomingEdges", p).q(p + ".outgoing", "getOutgoingEdges", p)
                    .q(p + ".connectedEdges", "getConnectedEdges", p);
            b.q(p + ".predecessors", "getPredecessorPorts", p).q(p + ".successors", "getSuccessorPorts", p)
                    .q(p + ".connected", "getConnectedPorts", p);
            b.q(p + ".index", "getIndex", p);
        }
        b.q("a.in.connectedToExternal", "isConnectedToExternalNodes", "a.in").c("setConnectedToExternalNodes", "a.in", false)
                .q("a.in.connectedToExternal.after", "isConnectedToExternalNodes", "a.in");
        add("site/lport/edges", "LPort", b);

        b = edgeBase();
        b.edge("e1", "a.out", "b.in").edge("e2", "c.out", "b.in").edge("e3", "a.out", "c.in");
        b.mk("nameless", "newLPort").c("setNode", "nameless", "a");
        b.mk("named", "newLPort").c("setNode", "named", "a").label("named.l", "named", "label name", 0, 0, 1, 1);
        b.mk("emptyNamed", "newLPort").c("setNode", "emptyNamed", "a").label("emptyNamed.l", "emptyNamed", "", 0, 0, 1, 1);
        b.mk("free", "newLPort");
        b.mk("nullNamed", "newLPort").mk("nullLabel", "newLLabel", (Object) null).c("labelsAdd", "nullNamed", "nullLabel");
        for (String p : List.of("a.out", "a.in", "b.in", "c.in", "nameless", "named", "emptyNamed", "free", "nullNamed")) {
            b.q(p + ".name", "getName", p).q(p + ".designation", "getDesignation", p).q(p + ".toString", "toString", p);
        }
        b.label("a.l", "a", "node name", 0, 0, 1, 1);
        b.q("a.out.toString.named", "toString", "a.out");
        b.mk("loopPort", "newLPort").c("setNode", "loopPort", "a").edge("loop", "loopPort", "loopPort");
        b.q("loopPort.toString", "toString", "loopPort");
        add("site/lport/strings", "LPort", b);

        b = edgeBase();
        b.mk("p1", "newLPort").c("setSize", "p1", 4.0, 4.0).c("setPosition", "p1", 1.0, 2.0).c("setAnchor", "p1", 0.5, 0.25)
                .c("setNode", "p1", "a");
        b.c("setPosition", "a", 10.0, 20.0);
        b.q("p1.absoluteAnchor", "getAbsoluteAnchor", "p1");
        add("site/lport/absoluteAnchor", "LPort", b);
    }
}
