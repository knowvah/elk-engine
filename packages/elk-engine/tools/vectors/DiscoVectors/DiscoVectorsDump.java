// SPDX-License-Identifier: EPL-2.0
// Helper 3 of 4 of the recorder tools/vectors/DiscoVectors.java (issue #143):
// the ELK dump, the coverage counters and the factors.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.eclipse.elk.alg.common.compaction.options.HighLevelSortingCriterion;
import org.eclipse.elk.alg.common.compaction.options.LowLevelSortingCriterion;
import org.eclipse.elk.alg.common.compaction.options.PolyominoOptions;
import org.eclipse.elk.alg.common.compaction.options.TraversalStrategy;
import org.eclipse.elk.alg.disco.graph.DCGraph;
import org.eclipse.elk.alg.disco.options.CompactionStrategy;
import org.eclipse.elk.alg.disco.options.DisCoMetaDataProvider;
import org.eclipse.elk.alg.disco.options.DisCoOptions;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkBendPoint;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.properties.IProperty;

abstract class DiscoVectorsDump extends DiscoVectorsStops {

    // ------------------------------------------------------------------------------------------------------------
    // The ELK dump

    static String dumpBody(ElkNode top) {
        Dump d = new Dump();
        d.run(top);
        return "\"graph\": " + d.graph + ", \"nodes\": " + list(d.nodes) + ", \"ports\": " + list(d.ports) + ", \"labels\": "
                + list(d.labels) + ", \"edges\": " + list(d.edges) + ", \"debug\": " + list(d.debug);
    }

    static final class Dump {
        String graph;
        final List<String> nodes = new ArrayList<>(), ports = new ArrayList<>(), labels = new ArrayList<>(),
                edges = new ArrayList<>(), debug = new ArrayList<>();
        final Set<String> seen = new HashSet<>();

        void run(ElkNode top) {
            graph = box(unique(id(top)), top.getX(), top.getY(), top.getWidth(), top.getHeight());
            debug(top);
            labels(top.getLabels());
            ports(top);
            visit(top);
        }

        String unique(String id) {
            if (!seen.add(id)) {
                throw new DiscoVectors.Bug("duplicate element id " + id);
            }
            return id;
        }

        void ports(ElkNode n) {
            for (ElkPort p : n.getPorts()) {
                String pid = unique(id(p));
                ports.add(box(pid, p.getX(), p.getY(), p.getWidth(), p.getHeight()));
                labels(p.getLabels());
            }
        }

        void visit(ElkNode parent) {
            for (ElkNode n : parent.getChildren()) {
                String nid = unique(id(n));
                nodes.add(box(nid, n.getX(), n.getY(), n.getWidth(), n.getHeight()));
                debug(n);
                labels(n.getLabels());
                ports(n);
                visit(n);
            }
            for (ElkEdge e : parent.getContainedEdges()) {
                String eid = unique(id(e));
                StringBuilder sb = new StringBuilder("{\"id\": " + DiscoVectorsScenarios.q(eid) + ", \"sections\": [");
                int i = 0;
                for (ElkEdgeSection sec : e.getSections()) {
                    sb.append(i++ == 0 ? "" : ", ").append("{\"start\": ").append(point(sec.getStartX(), sec.getStartY()))
                            .append(", \"end\": ").append(point(sec.getEndX(), sec.getEndY())).append(", \"bends\": [");
                    int j = 0;
                    for (ElkBendPoint b : sec.getBendPoints()) {
                        sb.append(j++ == 0 ? "" : ", ").append(point(b.getX(), b.getY()));
                    }
                    sb.append("]}");
                }
                sb.append("], \"junctions\": ");
                sb.append(e.hasProperty(CoreOptions.JUNCTION_POINTS) ? propValue(e.getProperty(CoreOptions.JUNCTION_POINTS)) : "null");
                edges.add(sb.append('}').toString());
                labels(e.getLabels());
            }
        }

        void labels(List<ElkLabel> ls) {
            for (ElkLabel l : ls) {
                String lid = unique(id(l));
                labels.add(box(lid, l.getX(), l.getY(), l.getWidth(), l.getHeight()));
                labels(l.getLabels());
            }
        }

        void debug(ElkNode n) {
            boolean polys = n.hasProperty(DisCoOptions.DEBUG_DISCO_POLYS), graphSet = n.hasProperty(DisCoOptions.DEBUG_DISCO_GRAPH);
            if (!polys && !graphSet) {
                return;
            }
            String p = "null", c = "null", d = "null";
            if (polys) {
                p = String.valueOf(((List<?>) n.getProperty(DisCoOptions.DEBUG_DISCO_POLYS)).size());
            }
            if (graphSet) {
                DCGraph g = (DCGraph) n.getProperty(DisCoOptions.DEBUG_DISCO_GRAPH);
                c = String.valueOf(g.getComponents().size());
                d = g.getDimensions() == null ? "null" : point(g.getDimensions());
            }
            debug.add("{\"id\": " + DiscoVectorsScenarios.q(id(n)) + ", \"polys\": " + p + ", \"comps\": " + c + ", \"dims\": " + d + "}");
        }
    }

    static String id(ElkGraphElement e) {
        String id = e.getIdentifier();
        if (id == null || id.isEmpty()) {
            throw new DiscoVectors.Bug("element without identifier: " + e);
        }
        return id;
    }

    static String box(String id, double x, double y, double w, double h) {
        return "{\"id\": " + DiscoVectorsScenarios.q(id) + ", \"x\": " + DiscoVectorsScenarios.hex(x) + ", \"y\": " + DiscoVectorsScenarios.hex(y) + ", \"w\": " + DiscoVectorsScenarios.hex(w) + ", \"h\": " + DiscoVectorsScenarios.hex(h) + "}";
    }

    static String box4(double x, double y, double w, double h) {
        return "[" + DiscoVectorsScenarios.hex(x) + ", " + DiscoVectorsScenarios.hex(y) + ", " + DiscoVectorsScenarios.hex(w) + ", " + DiscoVectorsScenarios.hex(h) + "]";
    }

    static String point(double x, double y) {
        return "[" + DiscoVectorsScenarios.hex(x) + ", " + DiscoVectorsScenarios.hex(y) + "]";
    }

    static String point(KVector v) {
        return point(v.x, v.y);
    }

    static String margin(ElkMargin m) {
        return "[" + DiscoVectorsScenarios.hex(m.top) + ", " + DiscoVectorsScenarios.hex(m.right) + ", " + DiscoVectorsScenarios.hex(m.bottom) + ", " + DiscoVectorsScenarios.hex(m.left) + "]";
    }

    static String padding(ElkPadding p) {
        return "[" + DiscoVectorsScenarios.hex(p.top) + ", " + DiscoVectorsScenarios.hex(p.right) + ", " + DiscoVectorsScenarios.hex(p.bottom) + ", " + DiscoVectorsScenarios.hex(p.left) + "]";
    }

    static String list(Collection<String> items) {
        return "[" + String.join(", ", items) + "]";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Coverage

    static final Map<String, Map<String, int[]>> COVERAGE = new TreeMap<>();

    static void countCoverage(String group, ElkNode g) {
        cover("aspectRatio", valueOf(g, CoreOptions.ASPECT_RATIO), group);
        cover("polyomino.fill", valueOf(g, PolyominoOptions.POLYOMINO_FILL), group);
        cover("polyomino.lowLevelSort", valueOf(g, PolyominoOptions.POLYOMINO_LOW_LEVEL_SORT), group);
        cover("polyomino.highLevelSort", valueOf(g, PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT), group);
        cover("polyomino.traversalStrategy", valueOf(g, PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY), group);
        cover("componentCompaction.strategy", valueOf(g, DisCoMetaDataProvider.COMPONENT_COMPACTION_STRATEGY), group);
        cover("componentCompaction.componentLayoutAlgorithm",
                g.hasProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM)
                        ? g.getProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM) : "unset", group);
        cover("spacing.componentComponent", valueOf(g, CoreOptions.SPACING_COMPONENT_COMPONENT), group);
        cover("padding", g.hasProperty(CoreOptions.PADDING) ? "explicit" : "default", group);
        Set<String> thick = new TreeSet<>();
        for (ElkEdge e : g.getContainedEdges()) {
            thick.add(e.hasProperty(CoreOptions.EDGE_THICKNESS) ? String.valueOf(e.getProperty(CoreOptions.EDGE_THICKNESS)) : "default");
        }
        cover("edge.thickness", thick.isEmpty() ? "no edges" : thick.size() == 1 ? thick.iterator().next() : "mixed " + thick, group);
    }

    static String valueOf(ElkNode g, IProperty<?> p) {
        return (g.hasProperty(p) ? "" : "default:") + g.getProperty(p);
    }

    static void cover(String option, String value, String group) {
        int[] c = COVERAGE.computeIfAbsent(option, k -> new TreeMap<>()).computeIfAbsent(value, k -> new int[3]);
        c[List.of(FULL, STOPS, THROWS).indexOf(group)]++;
    }

    static String coverageJson() {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Map<String, int[]>> e : COVERAGE.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": {");
            int j = 0;
            for (Map.Entry<String, int[]> v : e.getValue().entrySet()) {
                int[] c = v.getValue();
                sb.append(j++ == 0 ? "" : ", ").append(DiscoVectorsScenarios.q(v.getKey())).append(": {\"full\": ").append(c[0]).append(", \"stops\": ")
                        .append(c[1]).append(", \"throws\": ").append(c[2]).append('}');
            }
            sb.append('}');
        }
        return sb.append('}').toString();
    }

    static String flagsJson(Map<String, Integer> flags) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Integer> e : flags.entrySet()) {
            sb.append(i++ == 0 ? "" : ", ").append(DiscoVectorsScenarios.q(e.getKey())).append(": ").append(e.getValue());
        }
        return sb.append('}').toString();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Factors (one at a time, FD2) applied to the layout node

    static void allEdges(ElkNode layout, Consumer<ElkEdge> c) {
        for (ElkEdge e : layout.getContainedEdges()) {
            c.accept(e);
        }
    }

    static List<Factor> factors() {
        List<Factor> f = new ArrayList<>();
        f.add(new Factor("default", g -> { }));
        f.add(new Factor("spacing5", g -> g.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, 5.0)));
        f.add(new Factor("spacing60", g -> g.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, 60.0)));
        f.add(new Factor("thickness3", g -> allEdges(g, e -> e.setProperty(CoreOptions.EDGE_THICKNESS, 3.0))));
        f.add(new Factor("padding", g -> g.setProperty(CoreOptions.PADDING, new ElkPadding(2, 7, 11, 13))));
        f.add(new Factor("aspect2_5", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 2.5)));
        f.add(new Factor("aspect0_4", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 0.4)));
        f.add(new Factor("aspect1", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 1.0)));
        f.add(new Factor("fillFalse", g -> g.setProperty(PolyominoOptions.POLYOMINO_FILL, false)));
        f.add(new Factor("fillTrue", g -> g.setProperty(PolyominoOptions.POLYOMINO_FILL, true)));
        for (LowLevelSortingCriterion v : LowLevelSortingCriterion.values()) {
            f.add(new Factor("low" + v.name(), g -> g.setProperty(PolyominoOptions.POLYOMINO_LOW_LEVEL_SORT, v)));
        }
        for (HighLevelSortingCriterion v : HighLevelSortingCriterion.values()) {
            f.add(new Factor("high" + v.name(), g -> g.setProperty(PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT, v)));
        }
        for (TraversalStrategy v : TraversalStrategy.values()) {
            f.add(new Factor("trav" + v.name(), g -> g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, v)));
        }
        f.add(new Factor("strategyPolyomino",
                g -> g.setProperty(DisCoMetaDataProvider.COMPONENT_COMPACTION_STRATEGY, CompactionStrategy.POLYOMINO)));
        f.add(new Factor("algForce", g -> g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, "force")));
        f.add(new Factor("algLayered", g -> g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, "layered")));
        f.add(new Factor("algLayeredFullId",
                g -> g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, LayeredOptions.ALGORITHM_ID)));
        f.add(new Factor("algUnknown", g -> g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, "nosuchalgo")));
        return f;
    }

    static final List<Factor> DEFAULT_ONLY = List.of(new Factor("default", g -> { }));

    /** Combined rows (a few factors at once); each is also crossed with the bases. */
    static List<Factor> combined() {
        return List.of(
                new Factor("combo1", g -> {
                    g.setProperty(CoreOptions.ASPECT_RATIO, 2.5);
                    g.setProperty(PolyominoOptions.POLYOMINO_FILL, false);
                    g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, TraversalStrategy.SPIRAL);
                    g.setProperty(PolyominoOptions.POLYOMINO_LOW_LEVEL_SORT, LowLevelSortingCriterion.BY_SIZE);
                    g.setProperty(PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT,
                            HighLevelSortingCriterion.CORNER_CASES_THAN_SINGLE_SIDE_LAST);
                    g.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, 5.0);
                }),
                new Factor("combo2", g -> {
                    g.setProperty(CoreOptions.ASPECT_RATIO, 0.4);
                    g.setProperty(CoreOptions.PADDING, new ElkPadding(2, 7, 11, 13));
                    g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, TraversalStrategy.MANHATTAN);
                    g.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, 60.0);
                    allEdges(g, e -> e.setProperty(CoreOptions.EDGE_THICKNESS, 3.0));
                }),
                new Factor("combo3", g -> {
                    g.setProperty(CoreOptions.ASPECT_RATIO, 1.0);
                    g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, TraversalStrategy.QUADRANTS_JITTER);
                    g.setProperty(PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT,
                            HighLevelSortingCriterion.CORNER_CASES_THAN_SINGLE_SIDE_LAST);
                    g.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, 0.0);
                    int[] k = {0};
                    allEdges(g, e -> e.setProperty(CoreOptions.EDGE_THICKNESS, 1.0 + (k[0]++ % 3) * 2.0));
                }),
                new Factor("comboForce", g -> {
                    g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, "force");
                    g.setProperty(CoreOptions.ASPECT_RATIO, 2.5);
                    g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, TraversalStrategy.LINE_BY_LINE);
                }),
                new Factor("comboLayered", g -> {
                    g.setProperty(DisCoOptions.COMPONENT_COMPACTION_COMPONENT_LAYOUT_ALGORITHM, "layered");
                    g.setProperty(CoreOptions.ASPECT_RATIO, 0.4);
                    g.setProperty(PolyominoOptions.POLYOMINO_FILL, false);
                }));
    }

    static List<Factor> crossed() {
        List<Factor> all = new ArrayList<>(factors());
        all.addAll(combined());
        return all;
    }
}
