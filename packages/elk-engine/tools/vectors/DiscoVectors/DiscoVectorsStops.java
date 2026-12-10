// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 4 of the recorder tools/vectors/DiscoVectors.java (issue #143):
// the stepwise run, the import stop and the compactor stops.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.concurrent.*;
import org.eclipse.elk.alg.common.compaction.options.PolyominoOptions;
import org.eclipse.elk.alg.common.polyomino.structures.PlanarGrid;
import org.eclipse.elk.alg.common.polyomino.structures.Polyomino;
import org.eclipse.elk.alg.common.utils.UniqueTriple;
import org.eclipse.elk.alg.disco.DisCoLayoutProvider;
import org.eclipse.elk.alg.disco.DisCoPolyominoCompactor;
import org.eclipse.elk.alg.disco.graph.DCComponent;
import org.eclipse.elk.alg.disco.graph.DCElement;
import org.eclipse.elk.alg.disco.graph.DCExtension;
import org.eclipse.elk.alg.disco.graph.DCGraph;
import org.eclipse.elk.alg.disco.options.CompactionStrategy;
import org.eclipse.elk.alg.disco.options.DisCoMetaDataProvider;
import org.eclipse.elk.alg.disco.options.DisCoOptions;
import org.eclipse.elk.alg.disco.structures.DCPolyomino;
import org.eclipse.elk.alg.disco.transform.ElkGraphComponentsProcessor;
import org.eclipse.elk.alg.disco.transform.ElkGraphTransformer;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutAlgorithmData;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.ElkRectangle;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.math.KVectorChain;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.core.util.Quadruple;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class DiscoVectorsStops extends DiscoVectorsCore {

    // ------------------------------------------------------------------------------------------------------------
    // The stepwise run

    static Outcome runStops(ElkNode root, String layoutId) {
        String inputJson = DiscoVectorsScenarios.export(root);
        ElkNode layout = layoutNode(root, layoutId);
        Map<String, Integer> flags = new TreeMap<>();
        List<String> stops = new ArrayList<>();
        double spacing = layout.getProperty(DisCoOptions.SPACING_COMPONENT_COMPONENT);

        // component layout algorithm (the provider's first block)
        String afterComponentLayout = "null";
        boolean applied = false;
        if (layout.hasProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM)) {
            String requested = layout.getProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM);
            LayoutAlgorithmData lad = LayoutMetaDataService.getInstance().getAlgorithmDataBySuffix(requested);
            if (lad != null) {
                AbstractLayoutProvider provider = lad.getInstancePool().fetch();
                BasicProgressMonitor monitor = new BasicProgressMonitor();
                monitor.begin("component layout", 1);
                provider.layout(layout, monitor.subTask(1));
                applied = true;
                afterComponentLayout = "{" + DiscoVectorsDump.dumpBody(layout) + "}";
            }
        }
        flag(flags, "componentLayoutApplied", applied);

        // split
        List<List<ElkNode>> split = ElkGraphComponentsProcessor.split(layout);
        stops.add(splitStop(layout, split, applied, afterComponentLayout));

        // importGraph
        ElkGraphTransformer transformer = new ElkGraphTransformer(spacing);
        DCGraph dc = transformer.importGraph(layout);
        stops.add(importStop(dc, transformer, split, spacing, flags));

        // compaction (POLYOMINO, the only CompactionStrategy)
        if (layout.getProperty(DisCoMetaDataProvider.COMPONENT_COMPACTION_STRATEGY) != CompactionStrategy.POLYOMINO) {
            throw new DiscoVectors.Bug("unexpected compaction strategy");
        }
        DisCoPolyominoCompactor compactor = new DisCoPolyominoCompactor();
        compact(compactor, dc, stops, flags);
        layout.setProperty(DisCoOptions.DEBUG_DISCO_POLYS, dc.getProperty(DisCoOptions.DEBUG_DISCO_POLYS));

        // applyLayout
        transformer.applyLayout();
        layout.setProperty(DisCoOptions.DEBUG_DISCO_GRAPH, dc);
        String applyBody = DiscoVectorsDump.dumpBody(layout);
        stops.add("{\"step\": \"" + S_APPLY + "\", " + applyBody + "}");
        flag(flags, "applyLayout:ports", !layout.getPorts().isEmpty());

        // the stepwise run must equal a plain provider run on a fresh import
        ElkNode copy = ElkGraphJson.forGraph(inputJson).toElk();
        ElkNode copyLayout = layoutNode(copy, layoutId);
        new DisCoLayoutProvider().layout(copyLayout, new BasicProgressMonitor());
        if (!applyBody.equals(DiscoVectorsDump.dumpBody(copyLayout))) {
            throw new DiscoVectors.Bug("the stepwise run differs from DisCoLayoutProvider.layout:\n" + applyBody + "\n" + DiscoVectorsDump.dumpBody(copyLayout));
        }
        if (layoutId.equals(ROOT_ID)) {
            ElkNode engine = ElkGraphJson.forGraph(inputJson).toElk();
            new RecursiveGraphLayoutEngine().layout(engine, new BasicProgressMonitor());
            if (!applyBody.equals(DiscoVectorsDump.dumpBody(engine))) {
                throw new DiscoVectors.Bug("the stepwise run differs from the engine run");
            }
        }
        for (String s : STEPS) {
            flags.put("stop:" + s, 1);
        }
        StringBuilder sb = new StringBuilder("{\"layoutNode\": " + DiscoVectorsScenarios.q(layoutId) + ", \"steps\": [");
        for (int i = 0; i < STEPS.size(); i++) {
            sb.append(i == 0 ? "" : ", ").append('"').append(STEPS.get(i)).append('"');
        }
        sb.append("], \"stops\": [\n");
        for (int i = 0; i < stops.size(); i++) {
            sb.append(stops.get(i)).append(i + 1 < stops.size() ? ",\n" : "\n");
        }
        sb.append("]}");
        return new Outcome(false, sb.toString().replace("\n", ""), flags);
    }

    static void flag(Map<String, Integer> flags, String name, boolean on) {
        if (on) {
            flags.put(name, 1);
        }
    }

    static String splitStop(ElkNode layout, List<List<ElkNode>> split, boolean applied, String after) {
        Map<ElkNode, Set<ElkNode>> incidence = getField(null, ElkGraphComponentsProcessor.class, "incidenceMap");
        List<ElkNode> children = layout.getChildren();
        List<String> comps = new ArrayList<>();
        for (List<ElkNode> comp : split) {
            List<String> dfs = new ArrayList<>();
            for (ElkNode n : comp) {
                dfs.add(DiscoVectorsScenarios.q(DiscoVectorsDump.id(n)));
            }
            comps.add("{\"first\": " + DiscoVectorsScenarios.q(DiscoVectorsDump.id(comp.get(0))) + ", \"nodes\": " + DiscoVectorsDump.list(idsInOrder(comp, children)) + ", \"dfsOrder\": "
                    + DiscoVectorsDump.list(dfs) + "}");
        }
        List<String> inc = new ArrayList<>();
        for (ElkNode n : children) {
            inc.add("{\"id\": " + DiscoVectorsScenarios.q(DiscoVectorsDump.id(n)) + ", \"adjacent\": " + DiscoVectorsDump.list(idsInOrder(incidence.get(n), children)) + "}");
        }
        return "{\"step\": \"" + S_SPLIT + "\", \"componentLayoutApplied\": " + applied + ", \"afterComponentLayout\": " + after
                + ", \"components\": " + DiscoVectorsDump.list(comps) + ", \"incidence\": " + DiscoVectorsDump.list(inc) + "}";
    }

    /** The quoted ids of the given nodes in the order of the node list (a stable order for a hash set). */
    static List<String> idsInOrder(Collection<ElkNode> subset, List<ElkNode> order) {
        List<String> r = new ArrayList<>();
        for (ElkNode n : order) {
            if (subset.contains(n)) {
                r.add(DiscoVectorsScenarios.q(DiscoVectorsDump.id(n)));
            }
        }
        return r;
    }

    // ---- import stop

    record Entry(String json, int rank, double[] b, String ref) { }

    record Cand(String kind, ElkGraphElement el, double x0, double y0, double w, double h) { }

    static int prio(ElkGraphElement e) {
        return e instanceof ElkNode ? 3 : e instanceof ElkEdge ? 2 : 1;
    }

    static String importStop(DCGraph dc, ElkGraphTransformer tr, List<List<ElkNode>> split, double cs,
            Map<String, Integer> flags) {
        Map<ElkGraphElement, DCElement> mapping = getField(tr, ElkGraphTransformer.class, "elementMapping");
        Map<ElkEdge, DCExtension> in = getField(tr, ElkGraphTransformer.class, "incomingExtensionsMapping");
        Map<ElkEdge, DCExtension> out = getField(tr, ElkGraphTransformer.class, "outgoingExtensionsMapping");
        if (in.size() + out.size() > MAX_EXTENSION_ENTRIES) {
            throw new DiscoVectors.Bug("more than " + MAX_EXTENSION_ENTRIES + " extension entries: " + (in.size() + out.size()));
        }
        if (!in.isEmpty() || !out.isEmpty()) {
            String note = "extension-map order " + CURRENT_ROW + " " + describeOrder(in, out);
            if (!NOTES.contains(note)) {
                NOTES.add(note);
            }
        }
        IdentityHashMap<DCElement, ElkGraphElement> ref = new IdentityHashMap<>();
        for (Map.Entry<ElkGraphElement, DCElement> e : mapping.entrySet()) {
            ElkGraphElement cur = ref.get(e.getValue());
            if (cur == null || prio(e.getKey()) > prio(cur)) {
                ref.put(e.getValue(), e.getKey());
            }
        }
        List<DCComponent> comps = new ArrayList<>(dc.getComponents());
        if (comps.size() != split.size()) {
            throw new DiscoVectors.Bug("component count differs from the split");
        }
        List<String> compJson = new ArrayList<>();
        Set<String> sharedPorts = new HashSet<>();
        Set<String> seenPorts = new HashSet<>();
        for (Map.Entry<ElkEdge, DCExtension> e : concat(in, out)) {
            ElkPort p = in.containsKey(e.getKey()) ? ElkGraphUtil.getSourcePort(e.getKey()) : ElkGraphUtil.getTargetPort(e.getKey());
            if (p != null && !seenPorts.add(DiscoVectorsDump.id(p))) {
                sharedPorts.add(DiscoVectorsDump.id(p));
            }
        }
        flag(flags, "sharedPort", !sharedPorts.isEmpty());
        for (int i = 0; i < comps.size(); i++) {
            DCComponent c = comps.get(i);
            List<Cand> cands = candidates(split.get(i), cs);
            boolean[] used = new boolean[cands.size()];
            List<Entry> entries = new ArrayList<>();
            for (DCElement el : c.getElements()) {
                entries.add(element(el, ref, in, out, cands, used, flags));
            }
            entries.sort((a, b) -> {
                int r = Integer.compare(a.rank, b.rank);
                for (int k = 0; r == 0 && k < a.b.length; k++) {
                    r = Double.compare(a.b[k], b.b[k]);
                }
                return r != 0 ? r : a.ref.compareTo(b.ref);
            });
            List<String> js = new ArrayList<>();
            for (Entry e : entries) {
                js.add(e.json);
            }
            KVector dims = c.getDimensionsOfBoundingRectangle();
            compJson.add("{\"index\": " + i + ", \"first\": " + DiscoVectorsScenarios.q(DiscoVectorsDump.id(split.get(i).get(0))) + ", \"id\": " + c.getId()
                    + ", \"offset\": " + DiscoVectorsDump.point(c.getOffset()) + ", \"minCorner\": " + DiscoVectorsDump.point(c.getMinCorner()) + ", \"bounds\": "
                    + DiscoVectorsDump.point(dims) + ", \"elements\": " + DiscoVectorsDump.list(js) + "}");
        }
        flag(flags, "components>1", comps.size() > 1);
        flag(flags, "components==1", comps.size() == 1);
        KVector dim = dc.getDimensions();
        return "{\"step\": \"" + S_IMPORT + "\", \"componentSpacing\": " + DiscoVectorsScenarios.hex(cs) + ", \"inset\": " + DiscoVectorsScenarios.hex(dc.getInset())
                + ", \"dimensions\": " + (dim == null ? "null" : DiscoVectorsDump.point(dim)) + ", \"props\": " + propsJson(dc)
                + ", \"components\": " + DiscoVectorsDump.list(compJson) + "}";
    }

    static List<Map.Entry<ElkEdge, DCExtension>> concat(Map<ElkEdge, DCExtension> a, Map<ElkEdge, DCExtension> b) {
        List<Map.Entry<ElkEdge, DCExtension>> r = new ArrayList<>(a.entrySet());
        r.addAll(b.entrySet());
        return r;
    }

    static String describeOrder(Map<ElkEdge, DCExtension> in, Map<ElkEdge, DCExtension> out) {
        List<String> a = new ArrayList<>(), b = new ArrayList<>();
        for (ElkEdge e : in.keySet()) {
            a.add(DiscoVectorsDump.id(e));
        }
        for (ElkEdge e : out.keySet()) {
            b.add(DiscoVectorsDump.id(e));
        }
        return "in=" + a + " out=" + b;
    }

    /** The shapes the transformer makes for node labels, ports and port labels (not kept in elementMapping), with the same arithmetic. */
    static List<Cand> candidates(List<ElkNode> nodes, double cs) {
        List<Cand> r = new ArrayList<>();
        for (ElkNode n : nodes) {
            double nx = n.getX(), ny = n.getY();
            for (ElkLabel l : n.getLabels()) {
                r.add(cand("nodeLabel", l, nx, ny, cs));
            }
            for (ElkPort p : n.getPorts()) {
                r.add(cand("port", p, nx, ny, cs));
                double px = p.getX() + nx, py = p.getY() + ny;
                for (ElkLabel l : p.getLabels()) {
                    r.add(cand("portLabel", l, px, py, cs));
                }
            }
        }
        return r;
    }

    static Cand cand(String kind, org.eclipse.elk.graph.ElkShape s, double ox, double oy, double cs) {
        double half = cs / 2;
        double x0 = s.getX() + ox - half;
        double y0 = s.getY() + oy - half;
        double x1 = x0 + s.getWidth() + cs;
        double y1 = y0 + s.getHeight() + cs;
        return new Cand(kind, (ElkGraphElement) s, x0, y0, x1 - x0, y1 - y0);
    }

    static Entry element(DCElement el, IdentityHashMap<DCElement, ElkGraphElement> ref, Map<ElkEdge, DCExtension> in,
            Map<ElkEdge, DCExtension> out, List<Cand> cands, boolean[] used, Map<String, Integer> flags) {
        ElkGraphElement src = ref.get(el);
        String kind, refId;
        if (src != null) {
            kind = src instanceof ElkNode ? "node" : src instanceof ElkEdge
                    ? (in.containsKey(src) || out.containsKey(src) ? "extEdge" : "edge") : "edgeLabel";
            refId = DiscoVectorsDump.id(src);
        } else {
            kind = null;
            refId = null;
            ElkRectangle b = el.getBounds();
            for (int k = 0; k < cands.size() && kind == null; k++) {
                Cand c = cands.get(k);
                if (!used[k] && c.x0 == b.x && c.y0 == b.y && c.w == b.width && c.h == b.height) {
                    used[k] = true;
                    kind = c.kind;
                    refId = DiscoVectorsDump.id(c.el);
                }
            }
            if (kind == null) {
                throw new DiscoVectors.Bug("cannot identify a DCElement with bounds " + b);
            }
        }
        flag(flags, "element:" + kind, true);
        ElkRectangle b = el.getBounds();
        List<String> shape = new ArrayList<>();
        // the polygon is private to DCElement; getCoords() flattens it to x0, y0, x1, y1, ...
        double[] coords = el.getCoords();
        for (int k = 0; k + 1 < coords.length; k += 2) {
            shape.add(DiscoVectorsDump.point(coords[k], coords[k + 1]));
        }
        List<DCExtension> exts = new ArrayList<>(el.getExtensions());
        exts.sort((a, c) -> {
            int r = Integer.compare(a.getDirection().ordinal(), c.getDirection().ordinal());
            r = r != 0 ? r : Double.compare(a.getOffset().x, c.getOffset().x);
            r = r != 0 ? r : Double.compare(a.getOffset().y, c.getOffset().y);
            return r != 0 ? r : Double.compare(a.getWidth(), c.getWidth());
        });
        List<String> ej = new ArrayList<>();
        for (DCExtension e : exts) {
            ej.add("{\"dir\": \"" + e.getDirection().name() + "\", \"offset\": " + DiscoVectorsDump.point(e.getOffset()) + ", \"width\": "
                    + DiscoVectorsScenarios.hex(e.getWidth()) + "}");
            flag(flags, "ext:" + e.getDirection().name(), true);
        }
        flag(flags, "ext:onShapeOfEdge", kind.equals("extEdge") && !exts.isEmpty());
        flag(flags, "ext:onNode", kind.equals("node") && !exts.isEmpty());
        KVector pc = el.getParentcoords();
        String json = "{\"kind\": \"" + kind + "\", \"ref\": " + DiscoVectorsScenarios.q(refId) + ", \"shape\": " + DiscoVectorsDump.list(shape) + ", \"bounds\": "
                + DiscoVectorsDump.box4(b.x, b.y, b.width, b.height) + ", \"parentCoords\": " + (pc == null ? "null" : DiscoVectorsDump.point(pc))
                + ", \"extensions\": " + DiscoVectorsDump.list(ej) + "}";
        return new Entry(json, KINDS.indexOf(kind), new double[] {b.x, b.y, b.width, b.height}, refId);
    }

    static String propsJson(DCGraph dc) {
        TreeMap<String, String> m = new TreeMap<>();
        for (Map.Entry<IProperty<?>, Object> e : dc.getAllProperties().entrySet()) {
            m.put(e.getKey().getId(), propValue(e.getValue()));
        }
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, String> e : m.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append(DiscoVectorsScenarios.q(e.getKey())).append(": ").append(e.getValue());
        }
        return sb.append('}').toString();
    }

    static String propValue(Object v) {
        if (v == null) {
            return "null";
        } else if (v instanceof Double || v instanceof Float) {
            return DiscoVectorsScenarios.hex(((Number) v).doubleValue());
        } else if (v instanceof Number || v instanceof Boolean) {
            return v.toString();
        } else if (v instanceof Enum<?> e) {
            return DiscoVectorsScenarios.q(e.name());
        } else if (v instanceof String s) {
            return DiscoVectorsScenarios.q(s);
        } else if (v instanceof ElkPadding p) {
            return DiscoVectorsDump.padding(p);
        } else if (v instanceof ElkMargin m) {
            return DiscoVectorsDump.margin(m);
        } else if (v instanceof KVectorChain c) {
            List<String> ps = new ArrayList<>();
            for (KVector k : c) {
                ps.add(DiscoVectorsDump.point(k));
            }
            return DiscoVectorsDump.list(ps);
        } else if (v instanceof KVector k) {
            return DiscoVectorsDump.point(k);
        } else if (v instanceof Set<?> s) {
            List<String> names = new ArrayList<>();
            for (Object o : s) {
                names.add(o instanceof Enum<?> e ? e.name() : String.valueOf(o));
            }
            Collections.sort(names);
            List<String> qs = new ArrayList<>();
            for (String n : names) {
                qs.add(DiscoVectorsScenarios.q(n));
            }
            return DiscoVectorsDump.list(qs);
        }
        throw new DiscoVectors.Bug("unsupported property value " + v.getClass().getName());
    }

    // ---- compactor stops

    static void compact(DisCoPolyominoCompactor c, DCGraph dc, List<String> stops, Map<String, Integer> flags) {
        Class<?> k = DisCoPolyominoCompactor.class;
        // compact(): initialisation
        setField(c, k, "cmpGraph", dc);
        setField(c, k, "polys", new ArrayList<DCPolyomino>());
        double recommendation = call(c, "computeCellSize", dc);
        double cellX = recommendation, cellY = recommendation;
        boolean fill = dc.getProperty(PolyominoOptions.POLYOMINO_FILL);
        Double aspect = dc.getProperty(CoreOptions.ASPECT_RATIO);
        if (aspect == null) {
            aspect = 1.0;
        }
        if (aspect > 1.0) {
            cellX *= aspect;
        } else {
            cellY /= aspect;
        }
        setField(c, k, "gridCellSizeX", cellX);
        setField(c, k, "gridCellSizeY", cellY);
        setField(c, k, "fill", fill);
        setField(c, k, "aspectRatio", aspect);
        List<DCComponent> comps = new ArrayList<>(dc.getComponents());
        List<String> bounds = new ArrayList<>();
        for (DCComponent comp : comps) {
            bounds.add(DiscoVectorsDump.point(comp.getDimensionsOfBoundingRectangle()));
        }
        double upper = getField(c, k, "upperBound");
        stops.add("{\"step\": \"" + S_CELL + "\", \"componentCount\": " + comps.size() + ", \"componentBounds\": " + DiscoVectorsDump.list(bounds)
                + ", \"recommendation\": " + DiscoVectorsScenarios.hex(recommendation) + ", \"cellSizeX\": " + DiscoVectorsScenarios.hex(cellX) + ", \"cellSizeY\": " + DiscoVectorsScenarios.hex(cellY)
                + ", \"aspectRatio\": " + DiscoVectorsScenarios.hex(aspect) + ", \"fill\": " + fill + ", \"upperBound\": " + DiscoVectorsScenarios.hex(upper) + "}");

        // 1.) createPolyominoes
        call(c, "createPolyominoes");
        List<DCPolyomino> polys = getField(c, k, "polys");
        for (DCPolyomino p : polys) {
            if (p.getCellSizeX() != cellX || p.getCellSizeY() != cellY) {
                throw new DiscoVectors.Bug("cell sizes of the polyomino differ from the recorder's replay of compact()");
            }
        }
        List<String> before = new ArrayList<>();
        List<String> beforeCells = new ArrayList<>();
        for (DCPolyomino p : polys) {
            String cells = rle(p).toString();
            beforeCells.add(cells);
            before.add(polyJson(p, comps.indexOf(p.getRepresentee()), flags));
        }
        stops.add("{\"step\": \"" + S_POLYS + "\", \"polys\": " + DiscoVectorsDump.list(before) + "}");

        // 2.) packPolyominoes
        call(c, "packPolyominoes");
        polys = getField(c, k, "polys");
        PlanarGrid grid = getField(c, k, "grid");
        List<String> packed = new ArrayList<>();
        List<String> order = new ArrayList<>();
        boolean fillChanged = false;
        for (DCPolyomino p : polys) {
            int index = comps.indexOf(p.getRepresentee());
            order.add(String.valueOf(index));
            packed.add(polyJson(p, index, flags));
            fillChanged |= !rle(p).toString().equals(beforeCells.get(index));
        }
        flag(flags, "fillChangedCells", fillChanged);
        Quadruple<Integer, Integer, Integer, Integer> crop = grid.getFilledBounds();
        stops.add("{\"step\": \"" + S_PACK + "\", \"order\": " + DiscoVectorsDump.list(order) + ", \"polys\": " + DiscoVectorsDump.list(packed) + ", \"grid\": {\"w\": "
                + grid.getWidth() + ", \"h\": " + grid.getHeight() + ", \"centerX\": " + grid.getCenterX() + ", \"centerY\": "
                + grid.getCenterY() + ", \"cells\": " + rle(grid) + "}, \"filledBounds\": [" + crop.getFirst() + ", " + crop.getSecond()
                + ", " + crop.getThird() + ", " + crop.getFourth() + "]}");

        // 3.) applyToDCGraph, then the debug property compact() sets
        call(c, "applyToDCGraph");
        dc.setProperty(DisCoOptions.DEBUG_DISCO_POLYS, polys);
        List<String> offsets = new ArrayList<>();
        for (int i = 0; i < comps.size(); i++) {
            offsets.add("{\"index\": " + i + ", \"offset\": " + DiscoVectorsDump.point(comps.get(i).getOffset()) + "}");
        }
        List<String> pos = new ArrayList<>();
        for (DCPolyomino p : polys) {
            pos.add("{\"component\": " + comps.indexOf(p.getRepresentee()) + ", \"id\": " + p.getId() + ", \"x\": " + p.getX()
                    + ", \"y\": " + p.getY() + "}");
        }
        stops.add("{\"step\": \"" + S_APPLY_DC + "\", \"dimensions\": " + DiscoVectorsDump.point(dc.getDimensions()) + ", \"components\": "
                + DiscoVectorsDump.list(offsets) + ", \"polys\": " + DiscoVectorsDump.list(pos) + ", \"debugPolys\": " + polys.size() + "}");
    }

    static String polyJson(DCPolyomino p, int component, Map<String, Integer> flags) {
        List<UniqueTriple<org.eclipse.elk.alg.common.polyomino.structures.Direction, Integer, Integer>> exts =
                new ArrayList<>(((Polyomino) p).getPolyominoExtensions());
        exts.sort((a, b) -> {
            int r = Integer.compare(a.getFirst().ordinal(), b.getFirst().ordinal());
            r = r != 0 ? r : Integer.compare(a.getSecond(), b.getSecond());
            return r != 0 ? r : Integer.compare(a.getThird(), b.getThird());
        });
        List<String> ej = new ArrayList<>();
        for (var e : exts) {
            ej.add("{\"dir\": \"" + e.getFirst().name() + "\", \"offset\": " + e.getSecond() + ", \"width\": " + e.getThird() + "}");
        }
        flag(flags, "polyExtensions>0", !exts.isEmpty());
        return "{\"component\": " + component + ", \"id\": " + p.getId() + ", \"x\": " + p.getX() + ", \"y\": " + p.getY()
                + ", \"w\": " + p.getWidth() + ", \"h\": " + p.getHeight() + ", \"centerX\": " + p.getCenterX() + ", \"centerY\": "
                + p.getCenterY() + ", \"cellSizeX\": " + DiscoVectorsScenarios.hex(p.getCellSizeX()) + ", \"cellSizeY\": " + DiscoVectorsScenarios.hex(p.getCellSizeY())
                + ", \"offset\": " + DiscoVectorsDump.point(p.getOffset()) + ", \"cells\": " + rle(p) + ", \"extensions\": " + DiscoVectorsDump.list(ej) + "}";
    }

    /** One run-length coded string per grid row: "<count><char>" pairs, "_" empty, "X" blocked, "w" weakly blocked. */
    static RleRows rle(PlanarGrid g) {
        List<String> rows = new ArrayList<>();
        for (int y = 0; y < g.getHeight(); y++) {
            StringBuilder sb = new StringBuilder();
            char prev = 0;
            int run = 0;
            for (int x = 0; x < g.getWidth(); x++) {
                char ch = g.isEmpty(x, y) ? '_' : g.isBlocked(x, y) ? 'X' : g.isWeaklyBlocked(x, y) ? 'w' : '?';
                if (ch == '?') {
                    throw new DiscoVectors.Bug("grid cell in the fourth state");
                }
                if (ch == prev) {
                    run++;
                } else {
                    if (run > 0) {
                        sb.append(run).append(prev);
                    }
                    prev = ch;
                    run = 1;
                }
            }
            if (run > 0) {
                sb.append(run).append(prev);
            }
            rows.add(DiscoVectorsScenarios.q(sb.toString()));
        }
        return new RleRows(rows);
    }

    record RleRows(List<String> rows) {
        @Override
        public String toString() {
            return DiscoVectorsDump.list(rows);
        }
    }
}
