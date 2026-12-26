// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 3 of the recorder tools/vectors/LayeredFrameworkVectors.java (issue #143):
// the constants, the models, the row machinery and the scenarios.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.elk.alg.common.nodespacing.NodeDimensionCalculation;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphAdapters;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.Layer;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.HierarchyHandling;
import org.eclipse.elk.graph.ElkBendPoint;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

abstract class LayeredFrameworkVectorsModel extends LayeredGraphRecorder {

    static final String OUTPUT = "layered-framework.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String TRANSFORM = "transform", ADAPTERS = "adapters", METADATA = "metadata";
    static final String REPO_PREFIX = "repo:";
    static final String ELKT = ".elkt", JSON = ".json";
    static final String CURATED_DIR = "test/corpus/elkt-curated";
    static final String TICKETS_DIR = "test/golden/inputs/tickets/core";
    static final String INPUTS_DIR = "test/golden/inputs";
    static final String REALWORLD_DIR = "test/golden/inputs/realworld";
    static final String INCLUDE_CHILDREN_SUFFIX = "#include-children";
    static final double LABEL_CHAR_WIDTH = 6.5, LABEL_HEIGHT = 13.0;
    static final long SWEEP_SEED = 7101L;
    static final int CANDIDATES = 40;
    static final String UNSET = "unset";
    static final double NODE_W = 60.0, NODE_H = 40.0, SMALL = 30.0, PORT_SIZE = 8.0;
    static final int MAX_DEPTH = 8;
    static final String PROXY_CLASS = "LayoutOptionProxy";

    // ------------------------------------------------------------------------------------------------------------
    // Models

    record Model(String id, String key, Path path, boolean json) { }

    record Row(String id, String json, boolean threw) { }

    static List<Model> discover(Path repo) throws IOException {
        List<Model> models = new ArrayList<>();
        for (Path p : files(repo.resolve(CURATED_DIR), ELKT)) {
            String rel = repo.relativize(p).toString().replace('\\', '/');
            models.add(new Model(rel.substring(CURATED_DIR.length() + 1, rel.length() - ELKT.length()), REPO_PREFIX + rel,
                    p, false));
        }
        for (Path p : files(repo.resolve(TICKETS_DIR), ELKT)) {
            String rel = repo.relativize(p).toString().replace('\\', '/');
            models.add(new Model("golden-tickets/core/" + p.getFileName().toString().replace(ELKT, ""),
                    REPO_PREFIX + rel, p, false));
        }
        for (Path p : files(repo.resolve(REALWORLD_DIR), JSON)) {
            String rel = repo.relativize(p).toString().replace('\\', '/');
            models.add(new Model("golden-inputs/" + rel.substring(INPUTS_DIR.length() + 1, rel.length() - JSON.length()),
                    REPO_PREFIX + rel, p, true));
        }
        return models;
    }

    static List<Path> files(Path dir, String extension) throws IOException {
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(p -> p.getFileName().toString().endsWith(extension)).sorted(Comparator.comparing(
                    p -> p.toString().replace('\\', '/'))).toList();
        }
    }

    static void verifyTable(Path repo, List<Model> models) throws Exception {
        Map<String, String> table = new TreeMap<>();
        for (String line : LayeredFrameworkVectors.MODEL_TABLE.split("\n")) {
            String l = line.strip();
            if (!l.isEmpty()) {
                table.put(l.substring(l.indexOf("  ") + 2), l.substring(0, l.indexOf("  ")));
            }
        }
        List<String> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Model m : models) {
            seen.add(m.key);
            String expected = table.get(m.key);
            if (expected == null) {
                problems.add("unlisted model " + m.key);
            } else if (!expected.equals(sha256(m.path))) {
                problems.add("changed model " + m.key);
            }
        }
        for (String key : table.keySet()) {
            if (!seen.contains(key)) {
                problems.add("missing model " + key + " (" + repo + ")");
            }
        }
        if (!problems.isEmpty()) {
            throw new IllegalStateException("model files do not match the pinned table: " + problems);
        }
    }

    static String sha256(Path p) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    static ElkNode load(Model m) throws IOException {
        if (m.json) {
            return ElkGraphJson.forGraph(Files.readString(m.path, StandardCharsets.UTF_8)).toElk();
        }
        Resource r = new ResourceSetImpl().getResource(URI.createFileURI(m.path.toAbsolutePath().toString()), true);
        if (!r.getErrors().isEmpty() || r.getContents().isEmpty() || !(r.getContents().get(0) instanceof ElkNode)) {
            throw new IllegalStateException("cannot load " + m.path + ": " + r.getErrors());
        }
        return (ElkNode) r.getContents().get(0);
    }

    /**
     * A model option whose id no registered provider knows is kept by the .elkt loader as a LayoutOptionProxy value; the
     * JSON export omits it (omitUnknownLayoutOptions), so input cannot carry it. It is removed from the prepared graph
     * so that the round-trip check compares what input does carry.
     */
    static void dropUnresolvedOptions(ElkNode root) {
        List<ElkGraphElement> elements = new ArrayList<>();
        elements.add(root);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkGraphElement e) {
                elements.add(e);
            }
        }
        for (ElkGraphElement e : elements) {
            List<IProperty<?>> unresolved = new ArrayList<>();
            for (Map.Entry<IProperty<?>, Object> entry : e.getProperties()) {
                if (entry.getValue() != null && entry.getValue().getClass().getSimpleName().equals(PROXY_CLASS)) {
                    unresolved.add(entry.getKey());
                }
            }
            unresolved.forEach(key -> e.getProperties().removeKey(key));
        }
    }

    static boolean hasNestedNodes(ElkNode root) {
        return root.getChildren().stream().anyMatch(c -> !c.getChildren().isEmpty());
    }

    static void sizeLabels(ElkNode root) {
        List<ElkLabel> labels = new ArrayList<>();
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkLabel l) {
                labels.add(l);
            }
        }
        for (ElkLabel l : labels) {
            String text = l.getText();
            if (text != null && !text.isEmpty() && l.getWidth() == 0.0 && l.getHeight() == 0.0) {
                l.setDimensions(LABEL_CHAR_WIDTH * text.length(), LABEL_HEIGHT);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Rows

    /** The graph to export and the identifier of the node to import (null: the root; see the header). */
    record Prepared(ElkNode root, String target) { }

    interface Prepare {
        Prepared get() throws Exception;
    }

    /** One scenario's outcome: expected (or exception) plus the id-free signature used by the round-trip check. */
    record Outcome(Object expected, Object exception, String signature) { }

    interface Scenario {
        Outcome run(ElkNode root, String target);
    }

    /** The node the scenario imports: the root, or the node with the row's target identifier. */
    static ElkNode importTarget(ElkNode root, String target) {
        if (target == null) {
            return root;
        }
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && target.equals(n.getIdentifier())) {
                return n;
            }
        }
        throw new IllegalStateException("import target " + target + " not found");
    }

    static Row stableRow(String id, String group, Map<String, Object> options, Prepare prepare, Scenario scenario)
            throws Exception {
        Row first = buildRow(id, group, options, prepare, scenario);
        Row second = buildRow(id, group, options, prepare, scenario);
        if (!first.json.equals(second.json)) {
            throw new IllegalStateException("row " + id + " is not stable across two recordings");
        }
        return first;
    }

    static Row buildRow(String id, String group, Map<String, Object> options, Prepare prepare, Scenario scenario)
            throws Exception {
        Prepared prepared = prepare.get();
        String input = export(prepared.root);
        Outcome expected = scenario.run(ElkGraphJson.forGraph(input).toElk(), prepared.target);
        Prepared again = prepare.get();
        Outcome original = scenario.run(again.root, again.target);
        if (!expected.signature.equals(original.signature)) {
            throw new IllegalStateException("row " + id + ": outcome on the re-imported input differs from the outcome on "
                    + "the prepared original (round-trip self-check)\n re-imported: " + clip(expected.signature, original.signature)
                    + "\n original:    " + clip(original.signature, expected.signature));
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("group", group);
        row.put("input", new LayeredFrameworkVectorsDump.Raw(input));
        row.put("options", options);
        if (prepared.target != null) {
            row.put("target", prepared.target);
        }
        if (expected.exception != null) {
            row.put("exception", expected.exception);
        } else {
            row.put("expected", expected.expected);
        }
        StringBuilder sb = new StringBuilder();
        LayeredFrameworkVectorsDump.write(sb, row);
        return new Row(id, sb.toString(), expected.exception != null);
    }

    /** The part of s around its first difference from other, so a failing self-check names what differs. */
    static String clip(String s, String other) {
        int d = 0;
        while (d < s.length() && d < other.length() && s.charAt(d) == other.charAt(d)) {
            d++;
        }
        int from = Math.max(0, d - 200);
        return "(at " + d + ") " + s.substring(from, Math.min(s.length(), d + 300));
    }

    static String export(ElkNode root) {
        return ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false).omitZeroPositions(false)
                .omitUnknownLayoutOptions(true).prettyPrint(false).toJson();
    }

    static Map<String, Object> exceptionOf(RuntimeException e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", e.getClass().getSimpleName());
        m.put("message", e.getMessage());
        return m;
    }

    static int modelRows(List<Row> rows, String group, List<Model> models, Scenario scenario, boolean size)
            throws Exception {
        int n = 0;
        for (Model m : models) {
            String id = group + "/" + m.id;
            rows.add(stableRow(id, group, new LinkedHashMap<>(), () -> prepareModel(m, size, false), scenario));
            n++;
            if (hasNestedNodes(load(m)) && load(m).getProperty(CoreOptions.HIERARCHY_HANDLING)
                    != HierarchyHandling.INCLUDE_CHILDREN) {
                Map<String, Object> options = new LinkedHashMap<>();
                options.put(CoreOptions.HIERARCHY_HANDLING.getId(), HierarchyHandling.INCLUDE_CHILDREN.name());
                rows.add(stableRow(id + INCLUDE_CHILDREN_SUFFIX, group, options, () -> prepareModel(m, size, true),
                        scenario));
                n++;
            }
        }
        return n;
    }

    static Prepared prepareModel(Model m, boolean size, boolean includeChildren) throws IOException {
        ElkNode g = load(m);
        dropUnresolvedOptions(g);
        if (includeChildren) {
            g.setProperty(CoreOptions.HIERARCHY_HANDLING, HierarchyHandling.INCLUDE_CHILDREN);
        }
        if (size) {
            sizeLabels(g);
        }
        return new Prepared(g, null);
    }

    static int transformRows(List<Row> rows, List<Model> models) throws Exception {
        int n = modelRows(rows, TRANSFORM, models, LayeredFrameworkVectors::transformScenario, false);
        return n + LayeredFrameworkVectorsSweep.sweepRows(rows, TRANSFORM, LayeredFrameworkVectorsSweep.transformFactors(), LayeredFrameworkVectors::transformScenario);
    }

    static int adaptersRows(List<Row> rows, List<Model> models) throws Exception {
        int n = modelRows(rows, ADAPTERS, models, LayeredFrameworkVectors::adaptersScenario, true);
        return n + LayeredFrameworkVectorsSweep.sweepRows(rows, ADAPTERS, LayeredFrameworkVectorsSweep.adaptersFactors(), LayeredFrameworkVectors::adaptersScenario);
    }

    static int metadataRow(List<Row> rows, LayoutMetaDataService svc) {
        Map<String, Object> options = new LinkedHashMap<>();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", "metadata/service");
        row.put("group", METADATA);
        row.put("input", null);
        row.put("options", options);
        row.put("expected", new LayeredFrameworkVectorsDump.MetaData(svc).service());
        StringBuilder sb = new StringBuilder();
        LayeredFrameworkVectorsDump.write(sb, row);
        StringBuilder again = new StringBuilder();
        row.put("expected", new LayeredFrameworkVectorsDump.MetaData(svc).service());
        LayeredFrameworkVectorsDump.write(again, row);
        if (!sb.toString().equals(again.toString())) {
            throw new IllegalStateException("metadata row is not stable across two recordings");
        }
        rows.add(new Row("metadata/service", sb.toString(), false));
        return 1;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Scenarios

    static Outcome transformScenario(ElkNode root, String target) {
        try {
            ElkGraphTransformer transformer = new ElkGraphTransformer();
            LGraph lgraph = transformer.importGraph(importTarget(root, target));
            Object dump = new LayeredFrameworkVectorsDump.Dump(lgraph, true).dump();
            String idFree = LayeredFrameworkVectorsDump.json(new LayeredFrameworkVectorsDump.Dump(lgraph, false).dump());
            transformer.applyLayout(lgraph);
            Map<String, Object> expected = new LinkedHashMap<>();
            expected.put("lgraph", dump);
            expected.put("elk", new LayeredFrameworkVectorsDump.Raw(export(root)));
            return new Outcome(expected, null, idFree + "|" + geometry(root));
        } catch (RuntimeException e) {
            return thrown(e);
        }
    }

    static Outcome thrown(RuntimeException e) {
        Map<String, Object> x = exceptionOf(e);
        return new Outcome(null, x, "throws " + x.get("class") + " " + x.get("message"));
    }

    static Outcome adaptersScenario(ElkNode root, String target) {
        try {
            LGraph lgraph = new ElkGraphTransformer().importGraph(importTarget(root, target));
            LayeredFrameworkVectorsDump.Dump dump = new LayeredFrameworkVectorsDump.Dump(lgraph, false);
            // X4: LGraphAdapter.getNodes() walks layers only (LGraphAdapters.java:280-282) and every imported node is
            // layerless, so each graph's nodes go into one layer first (paths and node order were fixed above).
            for (LGraph g : dump.graphs) {
                layerAll(g);
            }
            for (LGraph g : dump.graphs) {
                NodeDimensionCalculation.calculateLabelAndNodeSizes(LGraphAdapters.adapt(g, true, true,
                        n -> n.getType() == LNode.NodeType.NORMAL));
                NodeDimensionCalculation.getNodeMarginCalculator(LGraphAdapters.adapt(g, false))
                        .excludeEdgeHeadTailLabels().process();
            }
            List<Object> nodes = new ArrayList<>();
            for (LGraph g : dump.graphs) {
                for (LNode n : dump.nodeLists.get(g)) {
                    nodes.add(dump.adapterNode(n));
                }
            }
            Map<String, Object> expected = new LinkedHashMap<>();
            expected.put("nodes", nodes);
            return new Outcome(expected, null, LayeredFrameworkVectorsDump.json(expected));
        } catch (RuntimeException e) {
            return thrown(e);
        }
    }

    /**
     * X4: a new layer appended to the graph holding its layerless nodes in list order (Layer and LNode public API;
     * the layerless list itself is left as it is, which the adapters never read).
     */
    static void layerAll(LGraph g) {
        Layer layer = new Layer(g);
        g.getLayers().add(layer);
        for (LNode n : new ArrayList<>(g.getLayerlessNodes())) {
            n.setLayer(layer);
        }
    }

    /** Id-free listing of an ELK graph's geometry in tree order (nodes, ports, labels, edges, sections). */
    static String geometry(ElkNode root) {
        StringBuilder sb = new StringBuilder();
        geometry(sb, root);
        return sb.toString();
    }

    static void geometry(StringBuilder sb, ElkNode n) {
        sb.append(n.getX()).append(',').append(n.getY()).append(',').append(n.getWidth()).append(',')
                .append(n.getHeight()).append(';');
        for (ElkLabel l : n.getLabels()) {
            sb.append('l').append(l.getX()).append(',').append(l.getY()).append(',').append(l.getWidth()).append(',')
                    .append(l.getHeight()).append(';');
        }
        for (ElkPort p : n.getPorts()) {
            sb.append('p').append(p.getX()).append(',').append(p.getY()).append(';');
            for (ElkLabel l : p.getLabels()) {
                sb.append('l').append(l.getX()).append(',').append(l.getY()).append(';');
            }
        }
        for (ElkEdge e : n.getContainedEdges()) {
            for (ElkLabel l : e.getLabels()) {
                sb.append('l').append(l.getX()).append(',').append(l.getY()).append(';');
            }
            for (ElkEdgeSection s : e.getSections()) {
                sb.append('s').append(s.getStartX()).append(',').append(s.getStartY()).append(',').append(s.getEndX())
                        .append(',').append(s.getEndY());
                for (ElkBendPoint b : s.getBendPoints()) {
                    sb.append('b').append(b.getX()).append(',').append(b.getY());
                }
                sb.append(';');
            }
        }
        for (ElkNode c : n.getChildren()) {
            geometry(sb, c);
        }
    }
}
