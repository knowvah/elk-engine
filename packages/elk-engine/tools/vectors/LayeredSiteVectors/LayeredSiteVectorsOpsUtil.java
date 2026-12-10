// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// ops for LGraphUtil, Spacings, Tarjan, adapters, transform, ELK and enums.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Predicate;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.IHierarchyAwareLayoutProcessor;
import org.eclipse.elk.alg.layered.LayeredLayoutProvider;
import org.eclipse.elk.alg.layered.graph.LEdge;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphAdapters;
import org.eclipse.elk.alg.layered.graph.LGraphElement;
import org.eclipse.elk.alg.layered.graph.LGraphUtil;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.Tarjan;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphLayoutTransferrer;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.LayeredSpacings;
import org.eclipse.elk.alg.layered.options.NodeFlexibility;
import org.eclipse.elk.alg.layered.options.Spacings;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.core.util.adapters.GraphAdapters.EdgeAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.GraphAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.LabelAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.NodeAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.PortAdapter;
import org.eclipse.elk.graph.ElkConnectableShape;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.IPropertyHolder;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.elk.core.util.IElkProgressMonitor;

abstract class LayeredSiteVectorsOpsUtil extends LayeredSiteVectorsOpsCore {

    // ------------------------------------------------------------------------------------------------------------
    // Ops: LGraphUtil, Spacings, Tarjan, NodeFlexibility, LayeredSpacings

    static void registerUtilOps() {
        op("LGraphUtil.resizeNode", a -> {
            LGraphUtil.resizeNode(a.n(0), a.vec(1), a.b(2), a.b(3));
            return null;
        });
        op("LGraphUtil.offsetGraph", a -> {
            LGraphUtil.offsetGraph(a.g(0), a.d(1), a.d(2));
            return null;
        });
        op("LGraphUtil.offsetGraphs", a -> {
            List<LGraph> graphs = new ArrayList<>();
            a.list(0).forEach(x -> graphs.add(a.c.as(LGraph.class, a.c.get((String) x), "graph list item")));
            LGraphUtil.offsetGraphs(graphs, a.d(1), a.d(2));
            return null;
        });
        op("LGraphUtil.placeNodesHorizontally", a -> {
            LGraphUtil.placeNodesHorizontally(a.y(0), a.d(1));
            return null;
        });
        op("LGraphUtil.findMaxNonDummyNodeWidth", a -> LGraphUtil.findMaxNonDummyNodeWidth(a.y(0), a.b(1)));
        op("LGraphUtil.computeGraphProperties", a -> {
            LGraphUtil.computeGraphProperties(a.g(0));
            return null;
        });
        op("LGraphUtil.createPort", a -> new Handle(LGraphUtil.createPort(a.n(0), a.vec(1), a.type(2), a.g(3))));
        op("LGraphUtil.provideCollectorPort", a -> new Handle(
                LGraphUtil.provideCollectorPort(a.g(0), a.n(1), a.type(2), a.side(3))));
        op("LGraphUtil.initializePort", a -> {
            LGraphUtil.initializePort(a.p(0), a.constraints(1), a.direction(2), a.vec(3));
            return null;
        });
        op("LGraphUtil.createExternalPortDummy", a -> new Handle(LGraphUtil.createExternalPortDummy(
                a.ref(0, IPropertyHolder.class), a.constraints(1), a.side(2), a.i(3), a.vec(4), a.vec(5), a.vec(6),
                a.direction(7), a.g(8))));
        op("LGraphUtil.getExternalPortPosition", a -> LGraphUtil.getExternalPortPosition(a.g(0), a.n(1), a.d(2),
                a.d(3)));
        op("LGraphUtil.isDescendant", a -> LGraphUtil.isDescendant(a.n(0), a.n(1)));
        op("LGraphUtil.changeCoordSystem", a -> {
            KVector point = a.vec(0);
            LGraphUtil.changeCoordSystem(point, a.g(1), a.g(2));
            return point;
        });
        op("LGraphUtil.getIndividualOrInherited", a -> new Raw(json(a.c.enc.encode(
                LGraphUtil.getIndividualOrInherited(a.n(0), a.prop(1)), 0))));
        op("LGraphUtil.getDirection", a -> LGraphUtil.getDirection(a.g(0)));
        op("LGraphUtil.getMinimalModelOrder", a -> LGraphUtil.getMinimalModelOrder(a.g(0)));
    }

    static void registerSpacingOps() {
        op("newSpacings", a -> new Handle(new Spacings(a.g(0))));
        op("getHorizontalSpacingNodes", a -> a.on(Spacings.class).getHorizontalSpacing(a.n(0), a.n(1)));
        op("getHorizontalSpacingTypes", a -> a.on(Spacings.class).getHorizontalSpacing(a.nodeType(0), a.nodeType(1)));
        op("getHorizontalSpacingElements", a -> {
            LGraphElement e1 = a.ref(0, LGraphElement.class), e2 = a.ref(1, LGraphElement.class);
            return a.on(Spacings.class).getHorizontalSpacing(e1, e2);
        });
        op("getVerticalSpacingNodes", a -> a.on(Spacings.class).getVerticalSpacing(a.n(0), a.n(1)));
        op("getVerticalSpacingTypes", a -> a.on(Spacings.class).getVerticalSpacing(a.nodeType(0), a.nodeType(1)));
        op("Spacings.getIndividualOrDefault", a -> new Raw(json(a.c.enc.encode(
                Spacings.getIndividualOrDefault(a.n(0), a.prop(1)), 0))));
        op("NodeFlexibility.getNodeFlexibility", a -> NodeFlexibility.getNodeFlexibility(a.n(0)));
        op("optionTargetFilter", a -> LayeredSpacings.OPTION_TARGET_FILTER.apply(
                a.on(IPropertyHolder.class), a.prop(0)));
    }

    /** A Tarjan with the lists it fills, as SCCModelOrderCycleBreaker constructs it. */
    record TarjanBox(Tarjan tarjan, List<Set<LNode>> components, HashMap<LNode, Integer> componentIds) { }

    static int byName(String x, String y) {
        int i = 0, j = 0;
        while (i < x.length() && j < y.length()) {
            if (Character.isDigit(x.charAt(i)) && Character.isDigit(y.charAt(j))) {
                int ei = i, ej = j;
                while (ei < x.length() && Character.isDigit(x.charAt(ei))) {
                    ei++;
                }
                while (ej < y.length() && Character.isDigit(y.charAt(ej))) {
                    ej++;
                }
                int cmp = Long.compare(LayeredSiteVectorsRows.parseLongArg("digit run", x.substring(i, ei)), LayeredSiteVectorsRows.parseLongArg("digit run", y.substring(j, ej)));
                if (cmp != 0) {
                    return cmp;
                }
                i = ei;
                j = ej;
            } else {
                if (x.charAt(i) != y.charAt(j)) {
                    return Character.compare(x.charAt(i), y.charAt(j));
                }
                i++;
                j++;
            }
        }
        return Integer.compare(x.length() - i, y.length() - j);
    }

    static void registerTarjanOps() {
        op("newTarjan", a -> {
            List<LEdge> toReverse = a.edges(0);
            List<Set<LNode>> components = new ArrayList<>();
            HashMap<LNode, Integer> ids = new HashMap<>();
            return new Handle(new TarjanBox(new Tarjan(toReverse, components, ids), components, ids));
        });
        op("resetTarjan", a -> {
            a.on(TarjanBox.class).tarjan().resetTarjan(a.g(0));
            return null;
        });
        op("tarjan", a -> {
            a.on(TarjanBox.class).tarjan().tarjan(a.g(0));
            return null;
        });
        op("stronglyConnected", a -> {
            a.on(TarjanBox.class).tarjan().stronglyConnected(a.n(0));
            return null;
        });
        // components in discovery order; the members of a component (a HashSet) sorted by name
        op("tarjanComponents", a -> {
            List<Object> out = new ArrayList<>();
            for (Set<LNode> scc : a.on(TarjanBox.class).components()) {
                List<String> members = new ArrayList<>();
                scc.forEach(n -> members.add(a.c.pathOf(n)));
                members.sort(LayeredSiteVectors::byName);
                out.add(members);
            }
            return out;
        });
        op("tarjanComponentIds", a -> {
            Map<String, Object> out = new TreeMap<>(LayeredSiteVectors::byName);
            a.on(TarjanBox.class).componentIds().forEach((n, id) -> out.put(a.c.pathOf(n), id));
            return out;
        });
    }

    // ------------------------------------------------------------------------------------------------------------
    // Ops: LGraphAdapters

    static Predicate<LNode> nodeFilter(String name) {
        return switch (name) {
            case "all" -> n -> true;
            case "normal" -> n -> n.getType() == LNode.NodeType.NORMAL;
            case "none" -> n -> false;
            default -> throw new LayeredSiteVectors.Bug("unknown node filter " + name);
        };
    }

    static Object listItem(Iterable<?> items, int index) {
        int i = 0;
        for (Object x : items) {
            if (i++ == index) {
                return x;
            }
        }
        throw new LayeredSiteVectors.Bug("no item " + index);
    }

    static Iterable<?> adapterItems(Object adapter, String what) {
        return switch (what) {
            case "nodes" -> ((GraphAdapter<?>) adapter).getNodes();
            case "ports" -> ((NodeAdapter<?>) adapter).getPorts();
            case "labels" -> adapter instanceof NodeAdapter<?> na ? na.getLabels() : ((PortAdapter<?>) adapter).getLabels();
            case "incoming" -> ((PortAdapter<?>) adapter).getIncomingEdges();
            case "outgoing" -> ((PortAdapter<?>) adapter).getOutgoingEdges();
            case "edgeLabels" -> ((EdgeAdapter<?>) adapter).getLabels();
            default -> throw new LayeredSiteVectors.Bug("unknown adapter list " + what);
        };
    }

    static void registerAdapterOps() {
        op("LGraphAdapters.adaptGraph", a -> new Handle(LGraphAdapters.adapt(a.g(0))));
        op("LGraphAdapters.adaptGraphTransparent", a -> new Handle(LGraphAdapters.adapt(a.g(0), a.b(1))));
        op("LGraphAdapters.adaptGraphFiltered", a -> new Handle(
                LGraphAdapters.adapt(a.g(0), a.b(1), a.b(2), nodeFilter(a.s(3)))));
        op("LGraphAdapters.adaptNode", a -> {
            NodeAdapter<?> adapter = LGraphAdapters.adapt(a.n(0), a.b(1));
            return new Handle(adapter);
        });
        op("LGraphAdapters.adaptLabel", a -> {
            LabelAdapter<?> adapter = LGraphAdapters.adapt(a.l(0));
            return new Handle(adapter);
        });
        op("adapterAt", a -> new Handle(listItem(adapterItems(a.on(), a.s(0)), a.i(1))));
        op("adapterItems", a -> adapterItems(a.on(), a.s(0)));
        op("adapterElement", a -> adapted(a.on()));
        op("sortPortList", a -> {
            a.on(NodeAdapter.class).sortPortList();
            return null;
        });
        op("isCompoundNode", a -> a.on(NodeAdapter.class).isCompoundNode());
        op("hasCompoundConnections", a -> a.on(PortAdapter.class).hasCompoundConnections());
        op("LGraphAdapters.compare", a -> LGraphAdapters.DEFAULT_PORTLIST_SORTER.compare(a.p(0), a.p(1)));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Ops: ElkGraphTransformer, LayeredLayoutProvider, enums

    static ElkNode importTarget(ElkNode root, String target) {
        if (target == null) {
            return root;
        }
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && target.equals(n.getIdentifier())) {
                return n;
            }
        }
        throw new LayeredSiteVectors.Bug("import target " + target + " not found");
    }

    /** A monitor that reports itself cancelled. */
    static final class CancelledMonitor extends BasicProgressMonitor {
        @Override
        public boolean isCanceled() {
            return true;
        }
    }

    static void registerTransformOps() {
        op("importGraph", a -> {
            ElkNode root = a.on(ElkNode.class);
            LGraph graph = new ElkGraphTransformer().importGraph(importTarget(root, a.isNull(0) ? null : a.s(0)));
            a.c.bindAll(new Dump(graph, true).paths);
            return graph;
        });
        op("dumpLGraph", a -> new Raw(json(new Dump(a.onG(), true).dump())));
        op("applyLayout", a -> {
            new ElkGraphTransformer().applyLayout(a.onG());
            return null;
        });
        op("applyLayoutNonMutating", a -> new Handle(ElkGraphLayoutTransferrer.applyLayoutNonMutating(a.onG())));
        op("exportElk", a -> new Raw(LayeredSiteVectorsRows.export(a.on(ElkNode.class))));
        op("getOriginIdentifier", a -> ElkGraphTransformer.getOriginIdentifier(a.on(LGraphElement.class)));
        op("layout", a -> {
            IElkProgressMonitor monitor = a.s(0).equals("cancelled") ? new CancelledMonitor() : new BasicProgressMonitor();
            new LayeredLayoutProvider().layout(a.on(ElkNode.class), monitor);
            return null;
        });
        op("hierarchyAwareClasses", a -> {
            List<String> found = new ArrayList<>();
            for (String n : classNames(LayeredLayoutProvider.class, "org/eclipse/elk/alg/layered/")) {
                Class<?> k = load(n);
                if (k != IHierarchyAwareLayoutProcessor.class && IHierarchyAwareLayoutProcessor.class.isAssignableFrom(k)) {
                    found.add(n);
                }
            }
            return found;
        });
        op("isHierarchyAware", a -> switch (a.s(0)) {
            case "LayeredLayoutProvider" -> ((Object) new LayeredLayoutProvider()) instanceof IHierarchyAwareLayoutProcessor;
            case "ElkLayered" -> ((Object) new ElkLayered()) instanceof IHierarchyAwareLayoutProcessor;
            default -> throw new LayeredSiteVectors.Bug("unknown class " + a.s(0));
        });
    }

    static Map<String, Object> exceptionValue(Throwable t) {
        @SuppressWarnings("unchecked")
        Map<String, Object> m = (Map<String, Object>) exceptionOf(t).get("exception");
        return m;
    }

    /** Constants, valueOf miss, compareTo and every public instance method of an enum class, by reflection. */
    static Object enumInfo(Args a) throws Exception {
        Class<?> k = load(a.s(0));
        Object[] constants = k.getEnumConstants();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", typeName(k));
        List<Object> list = new ArrayList<>();
        for (Object o : constants) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("name", ((Enum<?>) o).name());
            c.put("ordinal", ((Enum<?>) o).ordinal());
            c.put("toString", o.toString());
            list.add(c);
        }
        m.put("constants", list);
        m.put("valueOfMiss", valueOfMiss(k));
        m.put("compareTo", compareTo(constants));
        m.put("methods", enumMethods(a.c, k, constants));
        return m;
    }

    static Object valueOfMiss(Class<?> k) throws Exception {
        try {
            k.getMethod("valueOf", String.class).invoke(null, NO_SUCH_CONSTANT);
        } catch (InvocationTargetException e) {
            return exceptionValue(e.getCause());
        }
        throw new LayeredSiteVectors.Bug(k.getName() + ".valueOf accepted " + NO_SUCH_CONSTANT);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object compareTo(Object[] constants) {
        Comparable first = (Comparable) constants[0], last = (Comparable) constants[constants.length - 1];
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("firstToLast", first.compareTo(last));
        m.put("lastToFirst", last.compareTo(first));
        m.put("firstToFirst", first.compareTo(first));
        return m;
    }

    static Object callOn(Ctx c, Method m, Object target, Object... args) throws Exception {
        try {
            return c.value(m.invoke(target, args));
        } catch (InvocationTargetException e) {
            return exceptionValue(e.getCause());
        }
    }

    /** public, non-static methods the enum class declares itself: no parameter (a value per constant), or one parameter of the enum type (a constant x constant matrix); the create() factories are excluded. */
    static Object enumMethods(Ctx c, Class<?> k, Object[] constants) throws Exception {
        Map<String, Object> out = new TreeMap<>();
        for (Method m : k.getDeclaredMethods()) {
            if (!Modifier.isPublic(m.getModifiers()) || Modifier.isStatic(m.getModifiers()) || m.isSynthetic()
                    || m.getName().equals("create") || m.getReturnType() == void.class) {
                continue;
            }
            Map<String, Object> perConstant = new LinkedHashMap<>();
            for (Object o : constants) {
                if (m.getParameterCount() == 0) {
                    perConstant.put(((Enum<?>) o).name(), callOn(c, m, o));
                } else if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == k) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (Object arg : constants) {
                        row.put(((Enum<?>) arg).name(), callOn(c, m, o, arg));
                    }
                    perConstant.put(((Enum<?>) o).name(), row);
                } else {
                    throw new LayeredSiteVectors.Bug("unhandled enum method " + m);
                }
            }
            out.put(m.getName(), perConstant);
        }
        return out;
    }

    /** The ELK graph elements a step builds or looks up (group S14 invalid edges, S19 origins). */
    static void registerElkOps() {
        op("newElkGraph", a -> new Handle(org.eclipse.elk.graph.util.ElkGraphUtil.createGraph()));
        op("newElkNode", a -> new Handle(org.eclipse.elk.graph.util.ElkGraphUtil.createNode(a.on(ElkNode.class))));
        op("newElkEdge", a -> new Handle(org.eclipse.elk.graph.util.ElkGraphUtil.createEdge(a.on(ElkNode.class))));
        op("elkSetIdentifier", a -> {
            a.on(ElkGraphElement.class).setIdentifier(a.s(0));
            return null;
        });
        op("elkSetDimensions", a -> {
            a.on(ElkNode.class).setDimensions(a.d(0), a.d(1));
            return null;
        });
        op("elkAddSource", a -> {
            a.on(ElkEdge.class).getSources().add(a.ref(0, ElkConnectableShape.class));
            return null;
        });
        op("elkAddTarget", a -> {
            a.on(ElkEdge.class).getTargets().add(a.ref(0, ElkConnectableShape.class));
            return null;
        });
        op("elkFind", a -> {
            ElkNode root = a.on(ElkNode.class);
            if (a.s(0).equals(root.getIdentifier())) {
                return new Handle(root);
            }
            for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
                if (it.next() instanceof ElkGraphElement e && a.s(0).equals(e.getIdentifier())) {
                    return new Handle(e);
                }
            }
            throw new LayeredSiteVectors.Bug("no ELK element with identifier " + a.s(0));
        });
    }

    static void registerEnumOps() {
        op("enumInfo", LayeredSiteVectors::enumInfo);
    }
}
