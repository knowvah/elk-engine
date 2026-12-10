// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 3 of the recorder tools/vectors/LayeredFrameworkVectors.java (issue #143):
// the sweep builder, the transform and adapters shapes and factors, the pairwise cover.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.math.KVectorChain;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.Direction;
import org.eclipse.elk.core.options.EdgeLabelPlacement;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.core.options.HierarchyHandling;
import org.eclipse.elk.core.options.NodeLabelPlacement;
import org.eclipse.elk.core.options.PortAlignment;
import org.eclipse.elk.core.options.PortConstraints;
import org.eclipse.elk.core.options.PortLabelPlacement;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.core.options.SizeConstraint;
import org.eclipse.elk.core.options.SizeOptions;
import org.eclipse.elk.graph.ElkConnectableShape;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class LayeredFrameworkVectorsSweep extends LayeredFrameworkVectorsDump {

    // ------------------------------------------------------------------------------------------------------------
    // Sweep: a graph shape plus option factors, covered pairwise

    /** The graph under construction: the ELK elements by kind, so a factor level can address them. */
    static final class Build {
        final ElkNode root = ElkGraphUtil.createGraph();
        final List<ElkNode> nodes = new ArrayList<>();
        final List<ElkPort> ports = new ArrayList<>();
        final List<ElkEdge> edges = new ArrayList<>();
        final List<ElkLabel> nodeLabels = new ArrayList<>(), portLabels = new ArrayList<>(), edgeLabels = new ArrayList<>();
        ElkNode graph;
        String target;

        Build() {
            root.setIdentifier("root");
        }

        /** The graph the importer receives: the root, or the host of a shape that needs a parent (external ports). */
        ElkNode graph() {
            return graph == null ? root : graph;
        }

        ElkNode node(ElkNode parent, String id, double w, double h) {
            ElkNode n = ElkGraphUtil.createNode(parent);
            n.setIdentifier(id);
            n.setDimensions(w, h);
            nodes.add(n);
            return n;
        }

        ElkPort port(ElkNode owner, String id, PortSide side, double x, double y) {
            ElkPort p = ElkGraphUtil.createPort(owner);
            p.setIdentifier(id);
            p.setDimensions(PORT_SIZE, PORT_SIZE);
            p.setLocation(x, y);
            if (side != null) {
                p.setProperty(CoreOptions.PORT_SIDE, side);
            }
            ports.add(p);
            return p;
        }

        ElkEdge edge(ElkConnectableShape source, ElkConnectableShape target) {
            ElkEdge e = ElkGraphUtil.createSimpleEdge(source, target);
            e.setIdentifier("e" + edges.size());
            edges.add(e);
            return e;
        }

        ElkLabel label(ElkGraphElement owner, String text) {
            ElkLabel l = ElkGraphUtil.createLabel(text, owner);
            l.setIdentifier(owner.getIdentifier() + "_l" + owner.getLabels().size());
            (owner instanceof ElkPort ? portLabels : owner instanceof ElkEdge ? edgeLabels : nodeLabels).add(l);
            return l;
        }

        ElkPort east(ElkNode n, String id) {
            return port(n, id, PortSide.EAST, n.getWidth(), 10);
        }

        ElkPort west(ElkNode n, String id) {
            return port(n, id, PortSide.WEST, -PORT_SIZE, 10);
        }
    }

    interface Targets {
        List<? extends ElkGraphElement> of(Build b);
    }

    static final Targets ROOT = b -> List.of(b.graph()), NODES = b -> b.nodes, PORTS = b -> b.ports, EDGES = b -> b.edges,
            NODE_LABELS = b -> b.nodeLabels, PORT_LABELS = b -> b.portLabels, EDGE_LABELS = b -> b.edgeLabels,
            ALL = b -> {
                List<ElkGraphElement> l = new ArrayList<>();
                l.add(b.graph());
                b.nodes.stream().filter(n -> n != b.graph()).forEach(l::add);
                return l;
            };

    record Level(String name, Consumer<Build> apply) { }

    record Factor(String name, List<Level> levels) { }

    static <T> Supplier<T> k(T constant) {
        return () -> constant;
    }

    static <T> Supplier<T> s(Supplier<T> fresh) {
        return fresh;
    }

    static <T> void put(Build b, Targets t, IProperty<T> p, Supplier<T> v) {
        for (ElkGraphElement e : t.of(b)) {
            e.setProperty(p, v.get());
        }
    }

    static void requirePairs(int length) {
        if (length % 2 != 0) {
            throw new IllegalArgumentException("key/value arguments come in pairs, got " + length);
        }
    }

    /** One option on one kind of element; pairs are level name, Supplier of the value; level 0 leaves it unset. */
    @SuppressWarnings("unchecked")
    static <T> Factor prop(String name, Targets t, IProperty<T> p, Object... pairs) {
        List<Level> levels = new ArrayList<>();
        levels.add(new Level(UNSET, b -> { }));
        requirePairs(pairs.length);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            Supplier<T> v = (Supplier<T>) pairs[i + 1];
            levels.add(new Level((String) pairs[i], b -> put(b, t, p, v)));
        }
        return new Factor(name, levels);
    }

    /** A factor whose levels set several options at once; the first level is "unset". */
    static Factor combo(String name, Object... pairs) {
        List<Level> levels = new ArrayList<>();
        levels.add(new Level(UNSET, b -> { }));
        requirePairs(pairs.length);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            Consumer<Build> c = (Consumer<Build>) pairs[i + 1];
            levels.add(new Level((String) pairs[i], c));
        }
        return new Factor(name, levels);
    }

    static int sweepRows(List<Row> rows, String group, List<Factor> factors, Scenario scenario) throws Exception {
        int[] levels = factors.stream().mapToInt(f -> f.levels.size()).toArray();
        int n = 0;
        for (int[] pick : pairwise(levels, SWEEP_SEED)) {
            Map<String, Object> options = new LinkedHashMap<>();
            for (int i = 0; i < pick.length; i++) {
                Level level = factors.get(i).levels.get(pick[i]);
                if (!UNSET.equals(level.name)) {
                    options.put(factors.get(i).name, level.name);
                }
            }
            rows.add(stableRow(String.format("%s/sweep-%03d", group, n++), group, options, () -> {
                Build b = new Build();
                for (int i = 0; i < pick.length; i++) {
                    factors.get(i).levels.get(pick[i]).apply.accept(b);
                }
                sizeLabels(b.root);
                return new Prepared(b.root, b.target);
            }, scenario));
        }
        return n;
    }

    static Factor shapes(List<Consumer<Build>> shapes) {
        List<Level> levels = new ArrayList<>();
        for (int i = 0; i < shapes.size(); i++) {
            levels.add(new Level("shape" + i, shapes.get(i)));
        }
        return new Factor("shape", levels);
    }

    // ---- transform shapes: 2-6 nodes, ports, labels, one hierarchy level, external ports, self loops ----

    static List<Consumer<Build>> transformShapes() {
        return List.of(LayeredFrameworkVectors::shapePlain, LayeredFrameworkVectors::shapePorts,
                LayeredFrameworkVectors::shapeSelfLoops, LayeredFrameworkVectors::shapeCompound,
                LayeredFrameworkVectors::shapeComments, LayeredFrameworkVectors::shapeExternalPorts,
                LayeredFrameworkVectors::shapeChain, LayeredFrameworkVectors::shapeCrossing,
                LayeredFrameworkVectors::shapeHyperedge);
    }

    static void shapePlain(Build b) {
        ElkNode a = b.node(b.root, "a", NODE_W, NODE_H), c = b.node(b.root, "b", NODE_W, NODE_H);
        b.label(a, "A");
        b.edge(a, c);
    }

    static void shapePorts(Build b) {
        ElkNode n0 = b.node(b.root, "n0", NODE_W, NODE_H), n1 = b.node(b.root, "n1", NODE_W, NODE_H),
                n2 = b.node(b.root, "n2", NODE_W, NODE_H);
        ElkPort e0 = b.east(n0, "n0e"), w1 = b.west(n1, "n1w"), e1 = b.east(n1, "n1e"), w2 = b.west(n2, "n2w");
        ElkPort s1 = b.port(n1, "n1s", PortSide.SOUTH, 20, NODE_H);
        b.label(e0, "out");
        b.label(s1, "south");
        b.label(n1, "Node one");
        b.label(b.edge(e0, w1), "edge label");
        b.edge(e1, w2);
        b.edge(s1, n2);
    }

    static void shapeSelfLoops(Build b) {
        ElkNode n0 = b.node(b.root, "n0", NODE_W, NODE_H), n1 = b.node(b.root, "n1", NODE_W, NODE_H);
        ElkPort e0 = b.east(n0, "n0e"), w0 = b.west(n0, "n0w");
        b.label(b.edge(e0, w0), "loop");
        b.edge(n1, n1);
        b.edge(n0, n1);
        b.edge(n0, n1);
        b.label(n0, "Node zero");
    }

    static void shapeCompound(Build b) {
        ElkNode outer = b.node(b.root, "outer", SMALL, SMALL);
        ElkNode parent = b.node(b.root, "parent", 200, 150);
        ElkNode c1 = b.node(parent, "c1", SMALL, SMALL), c2 = b.node(parent, "c2", SMALL, SMALL);
        ElkPort pw = b.port(parent, "pw", PortSide.WEST, -PORT_SIZE, 20);
        b.label(parent, "Parent");
        b.label(pw, "in");
        b.edge(outer, parent);
        b.label(b.edge(c1, c2), "inner");
        b.edge(pw, c1);
    }

    /** Edges across hierarchy levels: imported only with INCLUDE_CHILDREN, otherwise Java throws (a row). */
    static void shapeCrossing(Build b) {
        ElkNode outer = b.node(b.root, "outer", SMALL, SMALL);
        ElkNode parent = b.node(b.root, "parent", 200, 150);
        ElkNode c1 = b.node(parent, "c1", SMALL, SMALL);
        ElkPort pw = b.port(parent, "pw", PortSide.WEST, -PORT_SIZE, 20);
        b.edge(outer, c1);
        b.edge(outer, pw);
        b.edge(pw, c1);
    }

    static void shapeComments(Build b) {
        ElkNode[] n = new ElkNode[5];
        for (int i = 0; i < n.length; i++) {
            n[i] = b.node(b.root, "n" + i, NODE_W, NODE_H);
        }
        ElkPort north = b.port(n[0], "n0n", PortSide.NORTH, 20, -PORT_SIZE);
        ElkPort south = b.port(n[1], "n1s", PortSide.SOUTH, 20, NODE_H);
        b.edge(north, n[2]);
        b.edge(n[3], south);
        b.edge(n[3], n[0]);
        b.edge(n[4], n[3]);
    }

    /** A hyperedge, which the importer rejects (a row); the options decide where it fails first. */
    static void shapeHyperedge(Build b) {
        ElkNode[] n = new ElkNode[3];
        for (int i = 0; i < n.length; i++) {
            n[i] = b.node(b.root, "n" + i, NODE_W, NODE_H);
        }
        ElkEdge hyper = ElkGraphUtil.createHyperedge(List.<ElkConnectableShape>of(n[0]),
                List.<ElkConnectableShape>of(n[1], n[2]));
        hyper.setIdentifier("e" + b.edges.size());
        b.edges.add(hyper);
    }

    /** The import target is the host node: only a graph with a parent can have external ports (the importer reads it). */
    static void shapeExternalPorts(Build b) {
        ElkNode before = b.node(b.root, "before", SMALL, SMALL), after = b.node(b.root, "after", SMALL, SMALL);
        ElkNode host = b.node(b.root, "host", 300, 200);
        b.graph = host;
        b.target = "host";
        ElkPort in = b.port(host, "hw", PortSide.WEST, -PORT_SIZE, 40), out = b.port(host, "he", PortSide.EAST, 300, 40);
        ElkNode c0 = b.node(host, "c0", NODE_W, NODE_H), c1 = b.node(host, "c1", 120, 90),
                c2 = b.node(host, "c2", NODE_W, NODE_H);
        ElkNode d = b.node(c1, "d", SMALL, SMALL);
        b.edge(before, in);
        b.edge(out, after);
        b.edge(in, c0);
        b.edge(c0, c1);
        b.edge(c1, c2);
        b.edge(c2, out);
        b.edge(c2, c2);
        b.label(b.edge(d, d), "dloop");
    }

    static void shapeChain(Build b) {
        ElkNode[] n = new ElkNode[6];
        ElkPort[] west = new ElkPort[6], east = new ElkPort[6];
        for (int i = 0; i < n.length; i++) {
            n[i] = b.node(b.root, "n" + i, NODE_W, NODE_H);
            west[i] = b.west(n[i], "n" + i + "w");
            east[i] = b.east(n[i], "n" + i + "e");
        }
        String[] kinds = {"head", "center", "tail"};
        for (int i = 0; i + 1 < n.length; i++) {
            ElkEdge e = b.edge(east[i], west[i + 1]);
            if (i < kinds.length) {
                b.label(e, kinds[i]);
            }
        }
        b.edge(east[0], west[5]);
        b.label(n[2], "middle");
    }

    // ---- transform factors: the options ElkGraphImporter and ElkGraphLayoutTransferrer read ----

    static List<Factor> transformFactors() {
        List<Factor> f = new ArrayList<>();
        f.add(shapes(transformShapes()));
        f.add(prop("DIRECTION", ROOT, LayeredOptions.DIRECTION, "RIGHT", k(Direction.RIGHT), "LEFT", k(Direction.LEFT),
                "DOWN", k(Direction.DOWN), "UP", k(Direction.UP)));
        f.add(prop("PORT_CONSTRAINTS", ALL, LayeredOptions.PORT_CONSTRAINTS, "FREE", k(PortConstraints.FREE),
                "FIXED_SIDE", k(PortConstraints.FIXED_SIDE), "FIXED_ORDER", k(PortConstraints.FIXED_ORDER),
                "FIXED_RATIO", k(PortConstraints.FIXED_RATIO), "FIXED_POS", k(PortConstraints.FIXED_POS)));
        f.add(prop("PORT_SIDE", PORTS, LayeredOptions.PORT_SIDE, "NORTH", k(PortSide.NORTH), "SOUTH", k(PortSide.SOUTH),
                "EAST", k(PortSide.EAST), "UNDEFINED", k(PortSide.UNDEFINED)));
        f.add(prop("PORT_ANCHOR", PORTS, LayeredOptions.PORT_ANCHOR, "origin", s(() -> new KVector(0, 0)), "inside",
                s(() -> new KVector(4, 3))));
        f.add(prop("PORT_BORDER_OFFSET", PORTS, LayeredOptions.PORT_BORDER_OFFSET, "0", k(0.0), "6", k(6.0), "-4",
                k(-4.0)));
        f.add(prop("HIERARCHY_HANDLING", ROOT, LayeredOptions.HIERARCHY_HANDLING, "INHERIT", k(HierarchyHandling.INHERIT),
                "INCLUDE_CHILDREN", k(HierarchyHandling.INCLUDE_CHILDREN), "SEPARATE_CHILDREN",
                k(HierarchyHandling.SEPARATE_CHILDREN)));
        f.add(combo("NO_LAYOUT", "isolated-node", (Consumer<Build>) b -> b.node(b.root, "iso", SMALL, SMALL)
                .setProperty(LayeredOptions.NO_LAYOUT, true), "edge", (Consumer<Build>) b -> put(b,
                b2 -> b2.edges.subList(0, 1), LayeredOptions.NO_LAYOUT, k(true)), "first-node", (Consumer<Build>) b -> put(
                b, b2 -> b2.nodes.subList(0, 1), LayeredOptions.NO_LAYOUT, k(true)), "all-nodes-false",
                (Consumer<Build>) b -> put(b, NODES, LayeredOptions.NO_LAYOUT, k(false))));
        f.add(combo("INSIDE_SELF_LOOPS", "activate", (Consumer<Build>) b -> put(b, NODES,
                LayeredOptions.INSIDE_SELF_LOOPS_ACTIVATE, k(true)), "activate+yo", (Consumer<Build>) b -> {
                    put(b, NODES, LayeredOptions.INSIDE_SELF_LOOPS_ACTIVATE, k(true));
                    put(b, EDGES, LayeredOptions.INSIDE_SELF_LOOPS_YO, k(true));
                }, "yo-only", (Consumer<Build>) b -> put(b, EDGES, LayeredOptions.INSIDE_SELF_LOOPS_YO, k(true))));
        f.add(combo("COMMENT_HYPERNODE", "comment-box", (Consumer<Build>) b -> put(b, b2 -> last(b2.nodes),
                LayeredOptions.COMMENT_BOX, k(true)), "hypernode", (Consumer<Build>) b -> put(b, b2 -> b2.nodes.subList(0,
                1), LayeredOptions.HYPERNODE, k(true)), "both", (Consumer<Build>) b -> {
                    put(b, b2 -> last(b2.nodes), LayeredOptions.COMMENT_BOX, k(true));
                    put(b, b2 -> b2.nodes.subList(0, 1), LayeredOptions.HYPERNODE, k(true));
                }));
        f.add(combo("PARTITIONING", "activate", (Consumer<Build>) b -> {
            put(b, ALL, LayeredOptions.PARTITIONING_ACTIVATE, k(true));
            for (int i = 0; i < b.nodes.size(); i++) {
                b.nodes.get(i).setProperty(LayeredOptions.PARTITIONING_PARTITION, i % 2);
            }
        }, "deactivate", (Consumer<Build>) b -> put(b, ALL, LayeredOptions.PARTITIONING_ACTIVATE, k(false))));
        f.add(prop("CONSIDER_MODEL_ORDER_STRATEGY", ROOT, LayeredOptions.CONSIDER_MODEL_ORDER_STRATEGY, "NONE",
                k(org.eclipse.elk.alg.layered.options.OrderingStrategy.NONE), "NODES_AND_EDGES",
                k(org.eclipse.elk.alg.layered.options.OrderingStrategy.NODES_AND_EDGES), "PREFER_EDGES",
                k(org.eclipse.elk.alg.layered.options.OrderingStrategy.PREFER_EDGES), "PREFER_NODES",
                k(org.eclipse.elk.alg.layered.options.OrderingStrategy.PREFER_NODES)));
        f.add(prop("CONSIDER_MODEL_ORDER_COMPONENTS", ROOT, LayeredOptions.CONSIDER_MODEL_ORDER_COMPONENTS, "NONE",
                k(org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy.NONE), "INSIDE_PORT_SIDE_GROUPS",
                k(org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy.INSIDE_PORT_SIDE_GROUPS),
                "GROUP_MODEL_ORDER", k(org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy.GROUP_MODEL_ORDER),
                "MODEL_ORDER", k(org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy.MODEL_ORDER)));
        f.add(prop("CONSIDER_MODEL_ORDER_NO_MODEL_ORDER", ALL, LayeredOptions.CONSIDER_MODEL_ORDER_NO_MODEL_ORDER, "true",
                k(true), "false", k(false)));
        f.add(prop("EDGE_LABELS_PLACEMENT", EDGE_LABELS, LayeredOptions.EDGE_LABELS_PLACEMENT, "HEAD",
                k(EdgeLabelPlacement.HEAD), "TAIL", k(EdgeLabelPlacement.TAIL), "CENTER", k(EdgeLabelPlacement.CENTER)));
        f.add(prop("PORT_LABELS_PLACEMENT", ALL, LayeredOptions.PORT_LABELS_PLACEMENT, "empty",
                s(() -> EnumSet.noneOf(PortLabelPlacement.class)), "OUTSIDE", s(() -> EnumSet.of(PortLabelPlacement.OUTSIDE)),
                "INSIDE+NEXT_TO_PORT", s(() -> EnumSet.of(PortLabelPlacement.INSIDE,
                        PortLabelPlacement.NEXT_TO_PORT_IF_POSSIBLE))));
        f.add(prop("NODE_LABELS_PLACEMENT", ALL, LayeredOptions.NODE_LABELS_PLACEMENT, "empty",
                s(() -> EnumSet.noneOf(NodeLabelPlacement.class)), "inside-top-center", s(() -> EnumSet.of(
                        NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP)),
                "outside-bottom-left", s(() -> EnumSet.of(NodeLabelPlacement.OUTSIDE, NodeLabelPlacement.H_LEFT,
                        NodeLabelPlacement.V_BOTTOM))));
        f.add(prop("NODE_SIZE_CONSTRAINTS", ALL, LayeredOptions.NODE_SIZE_CONSTRAINTS, "empty",
                s(() -> EnumSet.noneOf(SizeConstraint.class)), "PORTS+NODE_LABELS", s(() -> EnumSet.of(
                        SizeConstraint.PORTS, SizeConstraint.NODE_LABELS)), "all", s(() -> EnumSet.allOf(
                        SizeConstraint.class))));
        f.add(combo("NODE_SIZE_EXTRAS", "options+minimum", (Consumer<Build>) b -> {
            put(b, ALL, LayeredOptions.NODE_SIZE_OPTIONS, s(() -> EnumSet.of(SizeOptions.DEFAULT_MINIMUM_SIZE)));
            put(b, ALL, LayeredOptions.NODE_SIZE_MINIMUM, s(() -> new KVector(60, 40)));
        }, "fixed-graph-size", (Consumer<Build>) b -> {
            put(b, ALL, LayeredOptions.NODE_SIZE_FIXED_GRAPH_SIZE, k(true));
            put(b, ALL, LayeredOptions.NODE_SIZE_MINIMUM, s(() -> new KVector(200, 150)));
        }, "all-options", (Consumer<Build>) b -> put(b, ALL, LayeredOptions.NODE_SIZE_OPTIONS, s(() -> EnumSet.allOf(
                SizeOptions.class)))));
        f.add(prop("PADDING", ALL, LayeredOptions.PADDING, "2,3,4,5", s(() -> new ElkPadding(2, 3, 4, 5)), "20,5,0,10",
                s(() -> new ElkPadding(20, 5, 0, 10))));
        f.add(prop("JUNCTION_POINTS", EDGES, LayeredOptions.JUNCTION_POINTS, "two", s(() -> {
            KVectorChain chain = new KVectorChain();
            chain.add(new KVector(1, 2));
            chain.add(new KVector(3, 4));
            return chain;
        })));
        f.add(prop("EDGE_ROUTING", ROOT, LayeredOptions.EDGE_ROUTING, "ORTHOGONAL", k(EdgeRouting.ORTHOGONAL), "POLYLINE",
                k(EdgeRouting.POLYLINE), "SPLINES", k(EdgeRouting.SPLINES)));
        f.add(combo("SPACINGS", "base-value", (Consumer<Build>) b -> put(b, ROOT, LayeredOptions.SPACING_BASE_VALUE,
                k(30.0)), "node-node+label-label", (Consumer<Build>) b -> {
                    put(b, ALL, LayeredOptions.SPACING_NODE_NODE, k(25.0));
                    put(b, ALL, LayeredOptions.SPACING_LABEL_LABEL, k(3.0));
                }, "label-port", (Consumer<Build>) b -> {
                    put(b, ALL, LayeredOptions.SPACING_LABEL_PORT_HORIZONTAL, k(4.0));
                    put(b, ALL, LayeredOptions.SPACING_LABEL_PORT_VERTICAL, k(5.0));
                }, "base+explicit", (Consumer<Build>) b -> {
                    put(b, ROOT, LayeredOptions.SPACING_BASE_VALUE, k(20.0));
                    put(b, ROOT, LayeredOptions.SPACING_NODE_NODE, k(40.0));
                }));
        f.add(combo("INTERACTIVE_IDS", "layer+position", (Consumer<Build>) b -> {
            for (int i = 0; i < b.nodes.size(); i++) {
                b.nodes.get(i).setProperty(LayeredOptions.LAYERING_LAYER_ID, i % 3);
                b.nodes.get(i).setProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_ID, i);
            }
        }));
        f.add(combo("STRATEGIES", "interactive", (Consumer<Build>) b -> {
            put(b, ROOT, LayeredOptions.CYCLE_BREAKING_STRATEGY,
                    k(org.eclipse.elk.alg.layered.options.CycleBreakingStrategy.INTERACTIVE));
            put(b, ROOT, LayeredOptions.LAYERING_STRATEGY, k(org.eclipse.elk.alg.layered.options.LayeringStrategy.INTERACTIVE));
            put(b, ROOT, LayeredOptions.CROSSING_MINIMIZATION_STRATEGY,
                    k(org.eclipse.elk.alg.layered.options.CrossingMinimizationStrategy.INTERACTIVE));
            put(b, ROOT, LayeredOptions.NODE_PLACEMENT_STRATEGY,
                    k(org.eclipse.elk.alg.layered.options.NodePlacementStrategy.INTERACTIVE));
        }, "model-order", (Consumer<Build>) b -> {
            put(b, ROOT, LayeredOptions.CYCLE_BREAKING_STRATEGY,
                    k(org.eclipse.elk.alg.layered.options.CycleBreakingStrategy.MODEL_ORDER));
            put(b, ROOT, LayeredOptions.CROSSING_MINIMIZATION_FORCE_NODE_MODEL_ORDER, k(true));
            put(b, ROOT, LayeredOptions.CONSIDER_MODEL_ORDER_CROSSING_COUNTER_NODE_INFLUENCE, k(0.5));
            put(b, ROOT, LayeredOptions.CONSIDER_MODEL_ORDER_CROSSING_COUNTER_PORT_INFLUENCE, k(0.25));
        }, "promotion+algorithm", (Consumer<Build>) b -> {
            put(b, ROOT, LayeredOptions.LAYERING_NODE_PROMOTION_STRATEGY,
                    k(org.eclipse.elk.alg.layered.options.NodePromotionStrategy.NIKOLOV));
            put(b, ROOT, CoreOptions.ALGORITHM, k("org.eclipse.elk.layered"));
            put(b, NODES, LayeredOptions.CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CYCLE_BREAKING_ID, k(1));
        }));
        return f;
    }

    static List<ElkGraphElement> last(List<ElkNode> nodes) {
        return nodes.isEmpty() ? List.of() : List.of(nodes.get(nodes.size() - 1));
    }

    // ---- adapters shapes and factors: one node with ports per side, labels, optional second node and edge ----

    static final int[][] PORT_COUNTS = {{0, 0, 0, 0}, {1, 1, 1, 1}, {3, 3, 3, 3}, {0, 3, 0, 3}, {3, 0, 3, 0},
        {1, 0, 0, 0}, {0, 1, 3, 0}, {2, 1, 0, 2}};
    static final PortSide[] SIDES = {PortSide.NORTH, PortSide.EAST, PortSide.SOUTH, PortSide.WEST};

    static List<Consumer<Build>> adapterShapes() {
        List<Consumer<Build>> shapes = new ArrayList<>();
        for (int[] counts : PORT_COUNTS) {
            shapes.add(b -> adapterShape(b, counts));
        }
        return shapes;
    }

    static void adapterShape(Build b, int[] counts) {
        ElkNode n = b.node(b.root, "n", NODE_W, NODE_H);
        for (int s = 0; s < SIDES.length; s++) {
            for (int i = 0; i < counts[s]; i++) {
                String name = SIDES[s].name().substring(0, 1) + i;
                double along = 10 + i * 20;
                ElkPort p = switch (SIDES[s]) {
                    case NORTH -> b.port(n, "n_p" + name, SIDES[s], along, -PORT_SIZE);
                    case SOUTH -> b.port(n, "n_p" + name, SIDES[s], along, NODE_H);
                    case EAST -> b.port(n, "n_p" + name, SIDES[s], NODE_W, along / 2);
                    default -> b.port(n, "n_p" + name, SIDES[s], -PORT_SIZE, along / 2);
                };
                b.label(p, "Port " + name);
            }
        }
    }

    static Consumer<Build> alignments(PortAlignment north, PortAlignment east, PortAlignment south, PortAlignment west) {
        return b -> {
            put(b, NODES, LayeredOptions.PORT_ALIGNMENT_NORTH, k(north));
            put(b, NODES, LayeredOptions.PORT_ALIGNMENT_EAST, k(east));
            put(b, NODES, LayeredOptions.PORT_ALIGNMENT_SOUTH, k(south));
            put(b, NODES, LayeredOptions.PORT_ALIGNMENT_WEST, k(west));
        };
    }

    static Consumer<Build> borderOffset(double northSouth, double eastWest) {
        return b -> {
            for (ElkPort p : b.ports) {
                PortSide side = p.getProperty(CoreOptions.PORT_SIDE);
                boolean ns = side == PortSide.NORTH || side == PortSide.SOUTH;
                p.setProperty(LayeredOptions.PORT_BORDER_OFFSET, ns ? northSouth : eastWest);
            }
        };
    }

    static Consumer<Build> edgeLabels(boolean headAndTail) {
        return b -> {
            ElkNode other = b.node(b.root, "m", SMALL, SMALL);
            ElkEdge e = b.edge(b.nodes.get(0), other);
            b.label(e, "center");
            if (headAndTail) {
                b.label(e, "head").setProperty(LayeredOptions.EDGE_LABELS_PLACEMENT, EdgeLabelPlacement.HEAD);
                b.label(e, "tail").setProperty(LayeredOptions.EDGE_LABELS_PLACEMENT, EdgeLabelPlacement.TAIL);
            }
        };
    }

    static Consumer<Build> nodeLabels(int level) {
        return b -> {
            ElkNode n = b.nodes.get(0);
            switch (level) {
                case 0 -> b.label(n, "Node");
                case 1 -> b.label(n, "In").setProperty(LayeredOptions.NODE_LABELS_PLACEMENT, EnumSet.of(
                        NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_LEFT, NodeLabelPlacement.V_TOP));
                case 2 -> b.label(n, "Outside node").setProperty(LayeredOptions.NODE_LABELS_PLACEMENT, EnumSet.of(
                        NodeLabelPlacement.OUTSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP));
                default -> {
                    b.label(n, "Mid label").setProperty(LayeredOptions.NODE_LABELS_PLACEMENT, EnumSet.of(
                            NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_CENTER));
                    b.label(n, "Out label").setProperty(LayeredOptions.NODE_LABELS_PLACEMENT, EnumSet.of(
                            NodeLabelPlacement.OUTSIDE, NodeLabelPlacement.H_RIGHT, NodeLabelPlacement.V_BOTTOM));
                }
            }
        };
    }

    static List<Factor> adaptersFactors() {
        PortAlignment bg = PortAlignment.BEGIN, ce = PortAlignment.CENTER, en = PortAlignment.END,
                ju = PortAlignment.JUSTIFIED, di = PortAlignment.DISTRIBUTED;
        List<Factor> f = new ArrayList<>();
        f.add(shapes(adapterShapes()));
        f.add(combo("EDGE_LABELS", "center", edgeLabels(false), "head+tail+center", edgeLabels(true)));
        f.add(prop("PORT_ALIGNMENT_DEFAULT", NODES, LayeredOptions.PORT_ALIGNMENT_DEFAULT, "DISTRIBUTED", k(di),
                "JUSTIFIED", k(ju), "BEGIN", k(bg), "CENTER", k(ce), "END", k(en)));
        f.add(combo("PORT_ALIGNMENT_SIDES", "N=BEGIN,E=CENTER,S=END,W=JUSTIFIED", alignments(bg, ce, en, ju),
                "N=END,E=BEGIN,S=DISTRIBUTED,W=CENTER", alignments(en, bg, di, ce), "N=JUSTIFIED,E=END,S=BEGIN,W=BEGIN",
                alignments(ju, en, bg, bg), "N=CENTER,E=DISTRIBUTED,S=JUSTIFIED,W=END", alignments(ce, di, ju, en),
                "N=DISTRIBUTED,E=JUSTIFIED,S=CENTER,W=DISTRIBUTED", alignments(di, ju, ce, di),
                "N=BEGIN,E=BEGIN,S=BEGIN,W=BEGIN", alignments(bg, bg, bg, bg), "N=END,E=END,S=END,W=END",
                alignments(en, en, en, en)));
        f.add(combo("PORT_BORDER_OFFSET", "ns=0,ew=0", borderOffset(0, 0), "ns=5,ew=0", borderOffset(5, 0), "ns=0,ew=4",
                borderOffset(0, 4), "ns=-3,ew=-2", borderOffset(-3, -2), "ns=8,ew=6", borderOffset(8, 6)));
        f.add(prop("PORT_CONSTRAINTS", NODES, LayeredOptions.PORT_CONSTRAINTS, "FREE", k(PortConstraints.FREE),
                "FIXED_SIDE", k(PortConstraints.FIXED_SIDE), "FIXED_ORDER", k(PortConstraints.FIXED_ORDER), "FIXED_RATIO",
                k(PortConstraints.FIXED_RATIO), "FIXED_POS", k(PortConstraints.FIXED_POS)));
        f.add(prop("NODE_SIZE_CONSTRAINTS", NODES, LayeredOptions.NODE_SIZE_CONSTRAINTS, "empty",
                s(() -> EnumSet.noneOf(SizeConstraint.class)), "PORTS", s(() -> EnumSet.of(SizeConstraint.PORTS)),
                "PORTS+PORT_LABELS", s(() -> EnumSet.of(SizeConstraint.PORTS, SizeConstraint.PORT_LABELS)), "NODE_LABELS",
                s(() -> EnumSet.of(SizeConstraint.NODE_LABELS)), "MINIMUM_SIZE", s(() -> EnumSet.of(
                        SizeConstraint.MINIMUM_SIZE)), "PORTS+PORT_LABELS+NODE_LABELS", s(() -> EnumSet.of(
                        SizeConstraint.PORTS, SizeConstraint.PORT_LABELS, SizeConstraint.NODE_LABELS)), "all",
                s(() -> EnumSet.allOf(SizeConstraint.class))));
        f.add(prop("NODE_SIZE_OPTIONS", NODES, LayeredOptions.NODE_SIZE_OPTIONS, "DEFAULT_MINIMUM_SIZE+ACCOUNTS_FOR_PADDING",
                s(() -> EnumSet.of(SizeOptions.DEFAULT_MINIMUM_SIZE, SizeOptions.MINIMUM_SIZE_ACCOUNTS_FOR_PADDING)),
                "COMPUTE_PADDING", s(() -> EnumSet.of(SizeOptions.COMPUTE_PADDING)), "PORTS_OVERHANG", s(() -> EnumSet.of(
                        SizeOptions.PORTS_OVERHANG)), "OUTSIDE_NODE_LABELS_OVERHANG", s(() -> EnumSet.of(
                        SizeOptions.OUTSIDE_NODE_LABELS_OVERHANG)), "all", s(() -> EnumSet.allOf(SizeOptions.class))));
        f.add(prop("PORT_LABELS_PLACEMENT", NODES, LayeredOptions.PORT_LABELS_PLACEMENT, "OUTSIDE", s(() -> EnumSet.of(
                PortLabelPlacement.OUTSIDE)), "INSIDE", s(() -> EnumSet.of(PortLabelPlacement.INSIDE)),
                "OUTSIDE+NEXT_TO_PORT", s(() -> EnumSet.of(PortLabelPlacement.OUTSIDE,
                        PortLabelPlacement.NEXT_TO_PORT_IF_POSSIBLE)), "INSIDE+NEXT_TO_PORT", s(() -> EnumSet.of(
                        PortLabelPlacement.INSIDE, PortLabelPlacement.NEXT_TO_PORT_IF_POSSIBLE)), "OUTSIDE+SAME_SIDE",
                s(() -> EnumSet.of(PortLabelPlacement.OUTSIDE, PortLabelPlacement.ALWAYS_SAME_SIDE)),
                "INSIDE+SPACE_EFFICIENT", s(() -> EnumSet.of(PortLabelPlacement.INSIDE,
                        PortLabelPlacement.SPACE_EFFICIENT))));
        f.add(combo("NODE_LABELS", "plain", nodeLabels(0), "inside-top-left", nodeLabels(1), "outside-top-center",
                nodeLabels(2), "inside-centre+outside-bottom-right", nodeLabels(3)));
        f.add(prop("NODE_SIZE_MINIMUM", NODES, LayeredOptions.NODE_SIZE_MINIMUM, "60x40", s(() -> new KVector(60, 40)),
                "200x150", s(() -> new KVector(200, 150))));
        f.add(prop("PADDING", NODES, LayeredOptions.PADDING, "2,3,4,5", s(() -> new ElkPadding(2, 3, 4, 5))));
        f.add(combo("PORT_LABEL_FLAGS", "next-to-port=true,group=false", (Consumer<Build>) b -> {
            put(b, NODES, LayeredOptions.PORT_LABELS_NEXT_TO_PORT_IF_POSSIBLE, k(true));
            put(b, NODES, LayeredOptions.PORT_LABELS_TREAT_AS_GROUP, k(false));
        }, "next-to-port=false,group=true", (Consumer<Build>) b -> {
            put(b, NODES, LayeredOptions.PORT_LABELS_NEXT_TO_PORT_IF_POSSIBLE, k(false));
            put(b, NODES, LayeredOptions.PORT_LABELS_TREAT_AS_GROUP, k(true));
        }));
        return f;
    }

    // ---- AETG-style greedy pairwise cover, deterministic for a seed; rows are level indices per factor ----

    static List<int[]> pairwise(int[] levels, long seed) {
        Random rnd = new Random(seed);
        int f = levels.length;
        boolean[][][][] unc = new boolean[f][f][][];
        int remaining = 0;
        for (int i = 0; i < f; i++) {
            for (int j = i + 1; j < f; j++) {
                unc[i][j] = new boolean[levels[i]][levels[j]];
                for (boolean[] row : unc[i][j]) {
                    Arrays.fill(row, true);
                }
                remaining += levels[i] * levels[j];
            }
        }
        List<int[]> design = new ArrayList<>();
        while (remaining > 0) {
            List<int[]> open = new ArrayList<>();
            for (int i = 0; i < f; i++) {
                for (int j = i + 1; j < f; j++) {
                    for (int a = 0; a < levels[i]; a++) {
                        for (int b = 0; b < levels[j]; b++) {
                            if (unc[i][j][a][b]) {
                                open.add(new int[] {i, j, a, b});
                            }
                        }
                    }
                }
            }
            int[] best = null;
            int bestGain = -1;
            for (int cand = 0; cand < CANDIDATES; cand++) {
                int[] seedPair = open.get(rnd.nextInt(open.size()));
                int[] row = new int[f];
                Arrays.fill(row, -1);
                row[seedPair[0]] = seedPair[2];
                row[seedPair[1]] = seedPair[3];
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < f; i++) {
                    if (row[i] < 0) {
                        order.add(i);
                    }
                }
                Collections.shuffle(order, rnd);
                for (int factor : order) {
                    row[factor] = bestLevel(unc, levels, row, factor, rnd);
                }
                int gain = gain(unc, row);
                if (gain > bestGain) {
                    bestGain = gain;
                    best = row;
                }
            }
            if (best == null) {
                throw new IllegalStateException("pairwise: no candidate row was evaluated");
            }
            for (int i = 0; i < f; i++) {
                for (int j = i + 1; j < f; j++) {
                    if (unc[i][j][best[i]][best[j]]) {
                        unc[i][j][best[i]][best[j]] = false;
                        remaining--;
                    }
                }
            }
            design.add(best);
        }
        return design;
    }

    static int bestLevel(boolean[][][][] unc, int[] levels, int[] row, int factor, Random rnd) {
        List<Integer> ties = new ArrayList<>();
        int bestGain = -1;
        for (int l = 0; l < levels[factor]; l++) {
            int gain = 0;
            for (int other = 0; other < row.length; other++) {
                if (other == factor || row[other] < 0) {
                    continue;
                }
                boolean open = other < factor ? unc[other][factor][row[other]][l] : unc[factor][other][l][row[other]];
                gain += open ? 1 : 0;
            }
            if (gain > bestGain) {
                bestGain = gain;
                ties.clear();
            }
            if (gain == bestGain) {
                ties.add(l);
            }
        }
        return ties.get(rnd.nextInt(ties.size()));
    }

    static int gain(boolean[][][][] unc, int[] row) {
        int g = 0;
        for (int i = 0; i < row.length; i++) {
            for (int j = i + 1; j < row.length; j++) {
                g += unc[i][j][row[i]][row[j]] ? 1 : 0;
            }
        }
        return g;
    }
}
