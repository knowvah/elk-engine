// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// ops for construction, geometry, properties, state, graph, node, port and edge.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.graph.LEdge;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphElement;
import org.eclipse.elk.alg.layered.graph.LLabel;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.LPort;
import org.eclipse.elk.alg.layered.graph.LShape;
import org.eclipse.elk.alg.layered.graph.Layer;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.math.Spacing;
import org.eclipse.elk.core.util.adapters.GraphAdapters.EdgeAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.GraphAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.GraphElementAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.LabelAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.NodeAdapter;
import org.eclipse.elk.core.util.adapters.GraphAdapters.PortAdapter;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.properties.IPropertyHolder;
import org.eclipse.elk.graph.properties.MapPropertyHolder;

abstract class LayeredSiteVectorsOpsCore extends LayeredSiteVectorsContext {

    // ------------------------------------------------------------------------------------------------------------
    // Ops: construction, vectors and boxes, properties, state

    static void registerConstruction() {
        op("newLGraph", a -> new LGraph());
        op("newLNode", a -> new LNode(a.g(0)));
        op("newLPort", a -> new LPort());
        op("newLEdge", a -> new LEdge());
        op("newLLabel", a -> new LLabel(a.isNull(0) ? null : a.s(0)));
        op("newLLabelDefault", a -> new LLabel());
        op("newLayer", a -> new Layer(a.g(0)));
        op("newPropertyHolder", a -> new Handle(new MapPropertyHolder()));
    }

    static KVector sizeOf(Object o) {
        if (o instanceof LGraph g) {
            return g.getSize();
        } else if (o instanceof LShape s) {
            return s.getSize();
        } else if (o instanceof Layer l) {
            return l.getSize();
        } else if (o instanceof GraphElementAdapter<?> ad) {
            return ad.getSize();
        } else if (o instanceof GraphAdapter<?> ad) {
            return ad.getSize();
        }
        throw new LayeredSiteVectors.Bug("no size on " + o.getClass().getName());
    }

    static KVector positionOf(Object o) {
        if (o instanceof LShape s) {
            return s.getPosition();
        } else if (o instanceof GraphElementAdapter<?> ad) {
            return ad.getPosition();
        } else if (o instanceof GraphAdapter<?> ad) {
            return ad.getPosition();
        }
        throw new LayeredSiteVectors.Bug("no position on " + o.getClass().getName());
    }

    static Spacing marginOf(Object o) {
        if (o instanceof LNode n) {
            return n.getMargin();
        } else if (o instanceof LPort p) {
            return p.getMargin();
        }
        throw new LayeredSiteVectors.Bug("no margin on " + o.getClass().getName());
    }

    static Spacing paddingOf(Object o) {
        if (o instanceof LNode n) {
            return n.getPadding();
        } else if (o instanceof LGraph g) {
            return g.getPadding();
        }
        throw new LayeredSiteVectors.Bug("no padding on " + o.getClass().getName());
    }

    static void set(Spacing s, Args a) {
        s.top = a.d(0);
        s.right = a.d(1);
        s.bottom = a.d(2);
        s.left = a.d(3);
    }

    static void registerGeometry() {
        op("setSize", a -> {
            if (a.on() instanceof GraphElementAdapter<?> ad) {
                ad.setSize(new KVector(a.d(0), a.d(1)));
                return null;
            }
            KVector v = sizeOf(a.on());
            v.x = a.d(0);
            v.y = a.d(1);
            return null;
        });
        op("setPosition", a -> {
            if (a.on() instanceof GraphElementAdapter<?> ad) {
                ad.setPosition(new KVector(a.d(0), a.d(1)));
                return null;
            }
            KVector v = positionOf(a.on());
            v.x = a.d(0);
            v.y = a.d(1);
            return null;
        });
        op("setOffset", a -> {
            KVector v = a.onG().getOffset();
            v.x = a.d(0);
            v.y = a.d(1);
            return null;
        });
        op("setAnchor", a -> {
            KVector v = a.onP().getAnchor();
            v.x = a.d(0);
            v.y = a.d(1);
            return null;
        });
        op("setMargin", a -> {
            if (a.on() instanceof NodeAdapter<?> na) {
                na.setMargin(new ElkMargin(a.d(0), a.d(1), a.d(2), a.d(3)));
            } else if (a.on() instanceof PortAdapter<?> pa) {
                pa.setMargin(new ElkMargin(a.d(0), a.d(1), a.d(2), a.d(3)));
            } else {
                set(marginOf(a.on()), a);
            }
            return null;
        });
        op("setPadding", a -> {
            if (a.on() instanceof NodeAdapter<?> na) {
                na.setPadding(new ElkPadding(a.d(0), a.d(1), a.d(2), a.d(3)));
            } else {
                set(paddingOf(a.on()), a);
            }
            return null;
        });
        op("getSize", a -> sizeOf(a.on()));
        op("getPosition", a -> positionOf(a.on()));
        op("getOffset", a -> a.onG().getOffset());
        op("getAnchor", a -> a.onP().getAnchor());
        op("getMargin", a -> a.on() instanceof NodeAdapter<?> na ? na.getMargin()
                : a.on() instanceof PortAdapter<?> pa ? pa.getMargin() : marginOf(a.on()));
        op("getPadding", a -> a.on() instanceof NodeAdapter<?> na ? na.getPadding() : paddingOf(a.on()));
        op("getActualSize", a -> a.onG().getActualSize());
        op("bendPointsAdd", a -> {
            a.onE().getBendPoints().add(new KVector(a.d(0), a.d(1)));
            return null;
        });
        op("getBendPoints", a -> a.onE().getBendPoints());
    }

    @SuppressWarnings("unchecked")
    static void registerProperties() {
        op("setProperty", a -> {
            ((IPropertyHolder) a.on()).setProperty((IProperty<Object>) a.prop(0), a.c.decode(a.raw(1)));
            return null;
        });
        op("hasProperty", a -> a.on() instanceof GraphElementAdapter<?> ad ? ad.hasProperty(a.prop(0))
                : a.on() instanceof GraphAdapter<?> ga ? ga.hasProperty(a.prop(0))
                : ((IPropertyHolder) a.on()).hasProperty(a.prop(0)));
        op("getProperty", a -> new Raw(json(a.c.enc.encode(
                a.on() instanceof GraphElementAdapter<?> ad ? ad.getProperty(a.prop(0))
                : a.on() instanceof GraphAdapter<?> ga ? ga.getProperty(a.prop(0))
                : ((IPropertyHolder) a.on()).getProperty(a.prop(0)), 0))));
        op("getVolatileId", a -> a.on() instanceof GraphAdapter<?> ga ? ga.getVolatileId()
                : ((GraphElementAdapter<?>) a.on()).getVolatileId());
        op("setVolatileId", a -> {
            if (a.on() instanceof GraphAdapter<?> ga) {
                ga.setVolatileId(a.i(0));
            } else {
                ((GraphElementAdapter<?>) a.on()).setVolatileId(a.i(0));
            }
            return null;
        });
    }

    // ---- state: the observable fields of one element, named by this context ----

    static Object propsOf(Ctx c, LGraphElement e, Args a, int argIndex) {
        Set<String> only = null;
        if (!a.isNull(argIndex)) {
            only = new HashSet<>();
            for (Object id : a.list(argIndex)) {
                only.add((String) id);
            }
        }
        Map<String, Object> m = new TreeMap<>();
        for (Map.Entry<IProperty<?>, Object> entry : e.getAllProperties().entrySet()) {
            if (only == null || only.contains(entry.getKey().getId())) {
                m.put(entry.getKey().getId(), c.enc.encode(entry.getValue(), 0));
            }
        }
        return m;
    }

    static List<Object> names(Ctx c, Iterable<?> items) {
        List<Object> l = new ArrayList<>();
        for (Object x : items) {
            l.add(c.value(x));
        }
        return l;
    }

    static Object state(Args a) {
        Object o = a.on();
        Ctx c = a.c;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("path", c.pathOf(o));
        if (o instanceof LGraph g) {
            m.put("size", pair(g.getSize()));
            m.put("padding", c.value(g.getPadding()));
            m.put("offset", pair(g.getOffset()));
            m.put("parentNode", c.value(g.getParentNode()));
            m.put("layerlessNodes", names(c, g.getLayerlessNodes()));
            m.put("layers", names(c, g.getLayers()));
        } else if (o instanceof LNode n) {
            m.put("type", n.getType().name());
            m.put("pos", pair(n.getPosition()));
            m.put("size", pair(n.getSize()));
            m.put("margin", c.value(n.getMargin()));
            m.put("padding", c.value(n.getPadding()));
            m.put("graph", c.value(n.getGraph()));
            m.put("layer", c.value(n.getLayer()));
            m.put("ports", names(c, n.getPorts()));
            m.put("labels", names(c, n.getLabels()));
            m.put("nested", c.value(n.getNestedGraph()));
        } else if (o instanceof LPort p) {
            m.put("node", c.value(p.getNode()));
            m.put("side", p.getSide().name());
            m.put("pos", pair(p.getPosition()));
            m.put("size", pair(p.getSize()));
            m.put("anchor", pair(p.getAnchor()));
            m.put("explicitAnchor", p.isExplicitlySuppliedPortAnchor());
            m.put("connectedToExternalNodes", p.isConnectedToExternalNodes());
            m.put("margin", c.value(p.getMargin()));
            m.put("labels", names(c, p.getLabels()));
            m.put("incoming", names(c, p.getIncomingEdges()));
            m.put("outgoing", names(c, p.getOutgoingEdges()));
        } else if (o instanceof LEdge e) {
            m.put("source", c.value(e.getSource()));
            m.put("target", c.value(e.getTarget()));
            m.put("bendPoints", c.value(e.getBendPoints()));
            m.put("labels", names(c, e.getLabels()));
        } else if (o instanceof LLabel l) {
            m.put("text", l.getText());
            m.put("pos", pair(l.getPosition()));
            m.put("size", pair(l.getSize()));
        } else if (o instanceof Layer y) {
            m.put("graph", c.value(y.getGraph()));
            m.put("size", pair(y.getSize()));
            m.put("nodes", names(c, y.getNodes()));
        } else {
            throw new LayeredSiteVectors.Bug("no state for " + o.getClass().getName());
        }
        m.put("properties", propsOf(c, (LGraphElement) o, a, 0));
        return m;
    }

    static void registerState() {
        op("state", LayeredSiteVectors::state);
        op("toString", a -> a.on().toString());
        op("getDesignation", a -> a.on(LGraphElement.class).getDesignation());
        op("getText", a -> a.on() instanceof LabelAdapter<?> la ? la.getText() : a.onL().getText());
    }

    // ------------------------------------------------------------------------------------------------------------
    // Ops: LGraph, Layer, LNode, LPort, LEdge

    static void registerGraphOps() {
        op("layerlessAdd", a -> {
            a.onG().getLayerlessNodes().add(a.n(0));
            return null;
        });
        op("layerlessRemove", a -> a.onG().getLayerlessNodes().remove(a.n(0)));
        op("layersAdd", a -> {
            a.onG().getLayers().add(a.y(0));
            return null;
        });
        op("getLayers", a -> a.onG().getLayers());
        op("getLayerlessNodes", a -> a.onG().getLayerlessNodes());
        op("setParentNode", a -> {
            a.onG().setParentNode(a.n(0));
            return null;
        });
        op("getParentNode", a -> a.onG().getParentNode());
        op("getNodes", a -> a.on() instanceof GraphAdapter<?> ga ? ga.getNodes() : a.onY().getNodes());
        op("getGraph", a -> a.on() instanceof Layer y ? (Object) y.getGraph()
                : a.on() instanceof NodeAdapter<?> na ? (Object) na.getGraph() : (Object) a.onN().getGraph());
        op("layerlessAt", a -> new Handle(a.onG().getLayerlessNodes().get(a.i(0))));
        op("portAt", a -> new Handle(a.onN().getPorts().get(a.i(0))));
    }

    static Object portList(Iterable<LPort> ports) {
        List<LPort> l = new ArrayList<>();
        ports.forEach(l::add);
        return l;
    }

    static void registerNodeOps() {
        op("setLayer", a -> {
            a.onN().setLayer(a.y(0));
            return null;
        });
        op("setLayerAt", a -> {
            a.onN().setLayer(a.i(0), a.y(1));
            return null;
        });
        op("getLayer", a -> a.onN().getLayer());
        op("setType", a -> {
            a.onN().setType(a.nodeType(0));
            return null;
        });
        op("getType", a -> a.onN().getType());
        op("getPortsOfType", a -> portList(a.onN().getPorts(a.type(0))));
        op("getPortsOfSide", a -> portList(a.onN().getPorts(a.side(0))));
        op("getPortsOfTypeAndSide", a -> portList(a.onN().getPorts(a.type(0), a.side(1))));
        op("cachePortSides", a -> {
            a.onN().cachePortSides();
            return null;
        });
        op("getPortSideView", a -> a.onN().getPortSideView(a.side(0)));
        op("portSideViewGet", a -> a.onN().getPortSideView(a.side(0)).get(a.i(1)));
        op("portSideViewSize", a -> a.onN().getPortSideView(a.side(0)).size());
        op("portSideViewSet", a -> a.onN().getPortSideView(a.side(0)).set(a.i(1), a.p(2)));
        op("getNestedGraph", a -> a.onN().getNestedGraph());
        op("setNestedGraph", a -> {
            a.onN().setNestedGraph(a.g(0));
            return null;
        });
        op("isInlineEdgeLabel", a -> a.onN().isInlineEdgeLabel());
        op("borderToContentAreaCoordinates", a -> {
            a.onN().borderToContentAreaCoordinates(a.b(0), a.b(1));
            return null;
        });
        op("getInteractiveReferencePoint", a -> a.onN().getInteractiveReferencePoint());
    }

    static void registerSharedOps() {
        op("getPorts", a -> a.on() instanceof NodeAdapter<?> na ? na.getPorts() : a.onN().getPorts());
        op("getLabels", a -> {
            Object o = a.on();
            if (o instanceof LNode n) {
                return n.getLabels();
            } else if (o instanceof LPort p) {
                return p.getLabels();
            } else if (o instanceof LEdge e) {
                return e.getLabels();
            } else if (o instanceof NodeAdapter<?> na) {
                return na.getLabels();
            } else if (o instanceof PortAdapter<?> pa) {
                return pa.getLabels();
            }
            return ((EdgeAdapter<?>) o).getLabels();
        });
        op("labelsAdd", a -> {
            Object o = a.on();
            if (o instanceof LNode n) {
                n.getLabels().add(a.l(0));
            } else if (o instanceof LPort p) {
                p.getLabels().add(a.l(0));
            } else {
                ((LEdge) o).getLabels().add(a.l(0));
            }
            return null;
        });
        op("getIncomingEdges", a -> {
            Object o = a.on();
            if (o instanceof LNode n) {
                return n.getIncomingEdges();
            } else if (o instanceof LPort p) {
                return p.getIncomingEdges();
            }
            return o instanceof PortAdapter<?> pa ? pa.getIncomingEdges() : ((NodeAdapter<?>) o).getIncomingEdges();
        });
        op("getOutgoingEdges", a -> {
            Object o = a.on();
            if (o instanceof LNode n) {
                return n.getOutgoingEdges();
            } else if (o instanceof LPort p) {
                return p.getOutgoingEdges();
            }
            return o instanceof PortAdapter<?> pa ? pa.getOutgoingEdges() : ((NodeAdapter<?>) o).getOutgoingEdges();
        });
        op("getConnectedEdges", a -> a.on() instanceof LNode n ? n.getConnectedEdges() : a.onP().getConnectedEdges());
        op("getIndex", a -> {
            Object o = a.on();
            return o instanceof LNode n ? n.getIndex() : o instanceof LPort p ? p.getIndex() : ((Layer) o).getIndex();
        });
        op("getSide", a -> a.on() instanceof LPort p ? p.getSide()
                : a.on() instanceof PortAdapter<?> pa ? pa.getSide() : ((LabelAdapter<?>) a.on()).getSide());
    }

    static void registerPortOps() {
        op("setNode", a -> {
            a.onP().setNode(a.n(0));
            return null;
        });
        op("getNode", a -> a.onP().getNode());
        op("setSide", a -> {
            a.onP().setSide(a.side(0));
            return null;
        });
        op("setExplicitlySuppliedPortAnchor", a -> {
            a.onP().setExplicitlySuppliedPortAnchor(a.b(0));
            return null;
        });
        op("isExplicitlySuppliedPortAnchor", a -> a.onP().isExplicitlySuppliedPortAnchor());
        op("setConnectedToExternalNodes", a -> {
            a.onP().setConnectedToExternalNodes(a.b(0));
            return null;
        });
        op("isConnectedToExternalNodes", a -> a.onP().isConnectedToExternalNodes());
        op("getAbsoluteAnchor", a -> a.onP().getAbsoluteAnchor());
        op("getName", a -> a.onP().getName());
        op("getDegree", a -> a.onP().getDegree());
        op("getNetFlow", a -> a.onP().getNetFlow());
        op("getPredecessorPorts", a -> a.onP().getPredecessorPorts());
        op("getSuccessorPorts", a -> a.onP().getSuccessorPorts());
        op("getConnectedPorts", a -> a.onP().getConnectedPorts());
    }

    static void registerEdgeOps() {
        op("setSource", a -> {
            a.onE().setSource(a.p(0));
            return null;
        });
        op("setTarget", a -> {
            a.onE().setTarget(a.p(0));
            return null;
        });
        op("setTargetAndInsertAtIndex", a -> {
            a.onE().setTargetAndInsertAtIndex(a.p(0), a.i(1));
            return null;
        });
        op("getSource", a -> a.onE().getSource());
        op("getTarget", a -> a.onE().getTarget());
        op("reverse", a -> {
            a.onE().reverse(a.g(0), a.b(1));
            return null;
        });
        op("isSelfLoop", a -> a.onE().isSelfLoop());
        op("isInLayerEdge", a -> a.onE().isInLayerEdge());
        op("getOtherPort", a -> a.onE().getOther(a.p(0)));
        op("getOtherNode", a -> a.onE().getOther(a.n(0)));
    }
}
