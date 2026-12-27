// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 8 of the recorder tools/vectors/LayeredCompoundVectors.java (issue #143):
// group full, the model files, the stop recorder and the out-of-scope models.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.elk.alg.layered.IHierarchyAwareLayoutProcessor;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.intermediate.HierarchicalNodeResizingProcessor;
import org.eclipse.elk.alg.layered.intermediate.IntermediateProcessorStrategy;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.alg.ILayoutProcessor;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.testing.TestController;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.elk.core.util.IElkProgressMonitor;

abstract class LayeredCompoundVectorsModels extends LayeredCompoundVectorsSteps {

    // Group full (F4): the whole recursive layout and the plan of every level

    /** The level path of an ELK node: the ids from the root down joined by "/", a missing id as the empty string. */
    static String levelPath(ElkNode n) {
        LinkedList<String> ids = new LinkedList<>();
        for (ElkNode c = n; c != null; c = c.getParent()) {
            ids.addFirst(c.getIdentifier() == null ? "" : c.getIdentifier());
        }
        return String.join("/", ids);
    }

    /** Records the processors ElkLayered runs on every level (the first component graph of the level), in order. */
    static final class PlanRecorder implements TestController.ILayoutExecutionListener {
        final Map<ElkNode, List<Object>> processors = new LinkedHashMap<>();
        final Map<ElkNode, LGraph> first = new IdentityHashMap<>();

        @Override
        public void layoutProcessorReady(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            LGraph g = (LGraph) graph;
            if (!(g.getProperty(InternalProperties.ORIGIN) instanceof ElkNode level)) {
                throw new LayeredCompoundVectors.Bug("row " + currentRow + ": a laid-out graph without an ElkNode origin");
            }
            LGraph owner = first.computeIfAbsent(level, k -> g);
            if (owner == g) {
                processors.computeIfAbsent(level, k -> new ArrayList<>()).add(processor);
            }
        }

        @Override
        public void layoutProcessorFinished(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            // nothing to record
        }

        /** level path -> positional member names (F4), in layout order. */
        Map<String, Object> plans() {
            Map<String, Object> plans = new LinkedHashMap<>();
            for (Map.Entry<ElkNode, List<Object>> e : processors.entrySet()) {
                if (plans.put(levelPath(e.getKey()), new ArrayList<Object>(positionalNames(e.getValue()))) != null) {
                    throw new LayeredCompoundVectors.Bug("row " + currentRow + ": level path " + levelPath(e.getKey()) + " is not unique");
                }
            }
            return plans;
        }
    }

    /** Options of a full row: pairs of (Java constant name, C4 value); no default is added (components stay on). */
    static TreeMap<String, Object> fopts(Object... kv) {
        TreeMap<String, Object> m = new TreeMap<>();
        requirePairs(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(pid((String) kv[i]), kv[i + 1]);
        }
        return m;
    }

    // Model files: the table is the list (every entry is a label- or comment-bearing model of the labels family)

    /** rel = repo-relative path of the vendored file; model = its path in the models repository (after inputs/ and labels/). */
    record ModelFile(String id, String rel, String model) { }

    /** The id of a model: tests/layered/<dir>/<name>.elkt -> "<dir>-<name>", tickets -> "ticket-<name>", examples -> "examples-<dir>-<name>". */
    static String modelId(String model) {
        String id;
        if (model.startsWith("tests/layered/")) {
            id = model.substring("tests/layered/".length());
        } else if (model.startsWith("tickets/layered/")) {
            id = "ticket-" + model.substring("tickets/layered/".length());
        } else if (model.startsWith("examples/")) {
            id = model;
        } else if (model.startsWith("realworld/ptolemy/")) { // ptolemy-<last token of the file name, lower case>, as the pipeline recorder
            String name = model.substring(model.lastIndexOf('/') + 1).replaceAll("\\.json$", "");
            return "ptolemy-" + name.substring(name.lastIndexOf('_') + 1).toLowerCase();
        } else {
            throw new LayeredCompoundVectors.Bug("model " + model + " is outside tests/layered, tickets/layered, examples and realworld/ptolemy");
        }
        return id.replace('/', '-').replaceAll("\\.elkt$", "");
    }

    static List<ModelFile> modelFiles() {
        List<ModelFile> files = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (String line : LayeredCompoundVectors.MODEL_TABLE.split("\n")) {
            String l = line.strip();
            if (l.isEmpty()) {
                continue;
            }
            String rel = l.substring(l.indexOf(REPO_PREFIX) + REPO_PREFIX.length());
            String model = rel.substring(INPUTS.length());
            for (String root : INPUT_ROOTS) {
                if (model.startsWith(root)) {
                    model = model.substring(root.length());
                    break;
                }
            }
            ModelFile f = new ModelFile(modelId(model), rel, model);
            if (!ids.add(f.id)) {
                throw new LayeredCompoundVectors.Bug("two models have the id " + f.id);
            }
            files.add(f);
        }
        return files;
    }

    static ModelFile model(List<ModelFile> files, String id) {
        return files.stream().filter(f -> f.id.equals(id)).findFirst().orElseThrow(() -> new LayeredCompoundVectors.Bug("no model with the id " + id));
    }

    // ELK JSON builders of this brief: labels and comment boxes

    static String lab(String text, int w, int h, String placement) {
        return "{\"text\":\"" + text + "\",\"width\":" + w + ",\"height\":" + h
                + (placement == null ? "" : ",\"layoutOptions\":{\"" + pid("EDGE_LABELS_PLACEMENT") + "\":\"" + placement + "\"}") + "}";
    }

    static String labels(String... labels) {
        return "\"labels\":[" + String.join(",", labels) + "]";
    }

    static String edl(String id, String src, String tgt, String... labels) {
        return "{\"id\":\"" + id + "\",\"sources\":[\"" + src + "\"],\"targets\":[\"" + tgt + "\"]"
                + (labels.length == 0 ? "" : "," + labels(labels)) + "}";
    }

    /** A port (see pj) with a label of the given width. */
    static String pjl(String node, int index, String side, int labelWidth) {
        return pj(node, index, side, null).replace("\"height\":4", "\"height\":4," + labels(lab("p" + index, labelWidth, 8, null)));
    }

    /** A node with ports of the given sides and a label per port; pc may be null. */
    static String lnode(String id, String pc, int labelWidth, String extra, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pjl(id, i, sides[i], labelWidth));
        }
        return nodeJson(id, null, pc == null ? null : ropts("PORT_CONSTRAINTS", pc),
                "\"ports\":[" + String.join(",", ports) + "]" + (extra == null ? "" : "," + extra));
    }

    static String comment(String id, int w, int h, String extra) {
        return kn(id, w, h, extra, "COMMENT_BOX", "true");
    }

    static Spec full(String family, String model, String variant, String path, String elk, TreeMap<String, Object> options) {
        return new Spec("full/" + family + "/" + model + "/" + variant, "full", path,
                path == null ? () -> ElkGraphJson.forGraph(elk).toElk() : null, null, options, null, null, null);
    }

    /** A model whose levels below the root have children of their own needs its options on every such level: the options are then
     * baked into the inline input (the precedent: 7f2's padding-0 issue row); a flat model takes them on its root. */
    static boolean hierarchical(ElkNode root) {
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    static String withLevelOptions(String rel, TreeMap<String, Object> options) {
        ElkNode g = loadFile(rel);
        List<ElkNode> levels = new ArrayList<>();
        levels.add(g);
        for (TreeIterator<EObject> it = g.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                levels.add(n);
            }
        }
        for (ElkNode n : levels) {
            options.forEach((id, c4) -> setProperty(n, id, c4));
        }
        return export(g);
    }

    /** A full row over a vendored model; options reach every level of a hierarchical model through its inline input. */
    static Spec fullOn(String family, ModelFile f, String variant, TreeMap<String, Object> options) {
        if (hierarchical(loadFile(f.rel))) {
            return full(family, f.id, variant, null, withLevelOptions(f.rel, options), fopts());
        }
        return full(family, f.id, variant, f.rel, null, options);
    }

    static String fileText(Map<String, Integer> counts, List<Row> rows) {
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredCompoundVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        return out.append("  ]\n}\n").toString();
    }

    /** Every IntermediateProcessorStrategy member is in exactly one of the ported sets (7h makes the sets cover the whole enum). */
    static void checkClassification() {
        for (IntermediateProcessorStrategy m : IntermediateProcessorStrategy.values()) {
            int sets = (SEVEN_B.contains(m.name()) ? 1 : 0) + (SEVEN_C.contains(m.name()) ? 1 : 0) + (SEVEN_D.contains(m.name()) ? 1 : 0)
                    + (SEVEN_E.contains(m.name()) ? 1 : 0) + (SEVEN_F.contains(m.name()) ? 1 : 0) + (SEVEN_F2.contains(m.name()) ? 1 : 0)
                    + (SEVEN_G.contains(m.name()) ? 1 : 0) + (SEVEN_H.contains(m.name()) ? 1 : 0);
            if (sets != 1) {
                throw new LayeredCompoundVectors.Bug("IntermediateProcessorStrategy." + m.name() + " is in " + sets + " of the ported sets");
            }
        }
    }

    static final Map<String, Long> BYTES = new TreeMap<>();
    /** Rows whose oracle run throws inside ELK (reported on stderr with the exception and its top frame, never recorded). */
    static final List<String> ORACLE_THROWS = new ArrayList<>();

    /** The first org.eclipse.elk frame of an exception thrown while ELK code runs (before any frame of this program), or null. */
    static StackTraceElement elkFrame(RuntimeException e) {
        if (e instanceof LayeredCompoundVectors.Bug) {
            return null;
        }
        for (StackTraceElement f : e.getStackTrace()) {
            if (f.getClassName().startsWith("LayeredCompoundVectors")) {
                return null;
            }
            if (f.getClassName().startsWith("org.eclipse.elk.")) {
                return f;
            }
        }
        return null;
    }

    // Group full and the compound groups: one engine run per row

    /** Listens for the hierarchical stops of one engine run (H2) and dumps the whole LGraph tree at each. See the header, "Group models". */
    static final class StopRecorder implements TestController.ILayoutExecutionListener {
        final List<Map<String, Object>> stops = new ArrayList<>();

        @Override
        public void layoutProcessorReady(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            // a stop is the state AFTER a processor
        }

        @Override
        public void layoutProcessorFinished(ILayoutProcessor<?> processor, Object graph, boolean isRoot) {
            String name = stopProcessor(processor, isRoot);
            if (name == null) {
                return;
            }
            LGraph g = (LGraph) graph;
            LGraph root = g;
            while (root.getParentNode() != null) {
                root = root.getParentNode().getGraph();
            }
            Map<String, Object> stop = new LinkedHashMap<>();
            stop.put("index", stops.size());
            stop.put("levelPath", levelPathOf(g));
            stop.put("processor", name);
            stop.put("className", processor.getClass().getSimpleName());
            Map<String, Object> expected = new LinkedHashMap<>();
            expected.put("stop", stop);
            expected.put("tree", new RecorderDump(root, true, true).treeDump());
            stops.add(expected);
        }
    }

    /** The recorded name of the processor of a stop (see the header), or null when a notification is no stop. */
    static String stopProcessor(ILayoutProcessor<?> processor, boolean isRoot) {
        String simple = processor.getClass().getSimpleName();
        if (COMPOUND_PROCESSORS.contains(simple)) {
            return simple; // constructed by ElkLayered itself, notified on the root graph by doCompoundLayout
        }
        if (processor instanceof IHierarchyAwareLayoutProcessor && isRoot) {
            return nameOf(processor); // skipped (and not notified) on a nested graph until the root has run it
        }
        if (processor instanceof HierarchicalNodeResizingProcessor) {
            return nameOf(processor);
        }
        return null;
    }

    /** One recursive layout of root with the plans of every level recorded (as 7f's runFull); the whole plan decides the refusal (G2). */
    static Map<String, Object> layoutOnce(Spec s, ElkNode root, IElkProgressMonitor monitor, TestController.ILayoutExecutionListener... extra) {
        PlanRecorder recorder = new PlanRecorder();
        TestController controller = new TestController(LayeredOptions.ALGORITHM_ID);
        controller.addLayoutExecutionListener(recorder);
        for (TestController.ILayoutExecutionListener l : extra) {
            controller.addLayoutExecutionListener(l);
        }
        var pool = LayoutMetaDataService.getInstance().getAlgorithmData(LayeredOptions.ALGORITHM_ID).getInstancePool();
        AbstractLayoutProvider provider = pool.fetch();
        controller.install(provider);
        pool.release(provider);
        try {
            new RecursiveGraphLayoutEngine().layout(root, monitor);
        } finally {
            controller.uninstall();
        }
        Map<String, Object> plans = recorder.plans();
        for (Map.Entry<String, Object> e : plans.entrySet()) {
            for (Object name : (List<?>) e.getValue()) {
                if (!allowed((String) name)) {
                    throw new LayeredCompoundVectors.Refusal("row " + s.id() + ": level " + e.getKey() + " names " + name + ", outside the ported sets", (String) name);
                }
            }
        }
        return plans;
    }

    /** A random seed of 0 would make the layout unrepeatable (stop condition). */
    static void checkSeeds(ElkNode root) {
        List<ElkNode> nodes = new ArrayList<>();
        nodes.add(root);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n) {
                nodes.add(n);
            }
        }
        for (ElkNode n : nodes) {
            if (!n.getChildren().isEmpty() && Integer.valueOf(0).equals(n.getProperty(LayeredOptions.RANDOM_SEED))) {
                throw new LayeredCompoundVectors.Bug("row " + currentRow + ": random seed 0 (stop condition) at " + levelPath(n));
            }
        }
    }

    /** A full row: options on the root, the recursive engine, the export and the plan of every level. */
    static Result runFull(Spec s, ElkNode root) {
        currentRow = s.id();
        s.options().forEach((id, c4) -> setProperty(root, id, c4));
        checkSeeds(root);
        Map<String, Object> plans = layoutOnce(s, root, new BasicProgressMonitor());
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("layout", new Raw(export(root)));
        expected.put("plans", plans);
        return new Result(expected, null);
    }

    /** A models run: the whole engine run with the stops recorded; the result holds every stop's expected under "stops". */
    static Result runModels(Spec s, ElkNode root) {
        currentRow = s.id();
        s.options().forEach((id, c4) -> setProperty(root, id, c4));
        checkSeeds(root);
        StopRecorder recorder = new StopRecorder();
        layoutOnce(s, root, new BasicProgressMonitor(), recorder);
        if (recorder.stops.isEmpty()) {
            throw new LayeredCompoundVectors.Bug("row " + s.id() + ": the run made no compound layout (no hierarchical stop)");
        }
        return new Result(single("stops", recorder.stops), null);
    }

    /** A scenario run: as a full row, plus the number of stops and the tree dump at the last stop (after the CompoundGraphPostprocessor). */
    static Result runScenario(Spec s, ElkNode root) {
        currentRow = s.id();
        s.options().forEach((id, c4) -> setProperty(root, id, c4));
        checkSeeds(root);
        StopRecorder recorder = new StopRecorder();
        Map<String, Object> plans = layoutOnce(s, root, new BasicProgressMonitor(), recorder);
        if (recorder.stops.isEmpty()) {
            throw new LayeredCompoundVectors.Bug("row " + s.id() + ": the run made no compound layout (no hierarchical stop)");
        }
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("layout", new Raw(export(root)));
        expected.put("plans", plans);
        expected.put("stops", recorder.stops.size());
        expected.put("tree", recorder.stops.get(recorder.stops.size() - 1).get("tree"));
        return new Result(expected, null);
    }

    // Models that are out of scope: a hierarchy that names an algorithm the recorder classpath does not register (elk.stress, H13)

    static int outOfScope = 0;

    static List<ElkNode> allNodes(ElkNode root) {
        List<ElkNode> nodes = new ArrayList<>();
        nodes.add(root);
        for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n) {
                nodes.add(n);
            }
        }
        return nodes;
    }

    static boolean usesUnregisteredAlgorithm(ElkNode root) {
        for (ElkNode n : allNodes(root)) {
            String algorithm = n.hasProperty(CoreOptions.ALGORITHM) ? n.getProperty(CoreOptions.ALGORITHM) : null;
            if (algorithm != null && LayoutMetaDataService.getInstance().getAlgorithmDataBySuffix(algorithm) == null) {
                return true;
            }
        }
        return false;
    }

    /** True when the vendored model is recordable; otherwise it is counted as out of scope (stderr) and every row of it is skipped. */
    static boolean inScope(ModelFile f) {
        if (usesUnregisteredAlgorithm(loadFile(f.rel))) {
            outOfScope++;
            System.err.println("out of scope (algorithm) model: " + f.model);
            return false;
        }
        return true;
    }

    /** Stderr-only audit (COMPOUND_MODELS_DIR, set by the script when the models repository is present): every file of tests/layered,
     * tickets/layered and examples that sets INCLUDE_CHILDREN is either vendored (in MODEL_TABLE) or out of scope; any other is a Bug. */
    static void auditModelsDir() throws IOException {
        String dir = System.getenv("COMPOUND_MODELS_DIR");
        if (dir == null) {
            System.err.println("audit: COMPOUND_MODELS_DIR is not set, the include-children inputs were not compared with the models repository");
            return;
        }
        Path models = Path.of(dir);
        Set<String> vendored = new HashSet<>();
        modelFiles().forEach(f -> vendored.add(f.model));
        int stress = 0, covered = 0;
        for (String d : List.of("tests/layered", "tickets/layered", "examples")) {
            try (Stream<Path> walk = Files.walk(models.resolve(d))) {
                for (Path p : walk.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".elkt") || f.toString().endsWith(".json")).sorted().toList()) {
                    if (!Files.readString(p, StandardCharsets.UTF_8).contains("INCLUDE_CHILDREN")) {
                        continue;
                    }
                    String rel = models.relativize(p).toString();
                    if (vendored.contains(rel)) {
                        covered++;
                    } else if (usesUnregisteredAlgorithm(LayeredCompoundVectorsSites.loadAny(p))) {
                        stress++;
                        System.err.println("out of scope (algorithm) model: " + rel);
                    } else {
                        throw new LayeredCompoundVectors.Bug("INCLUDE_CHILDREN input " + rel + " is neither vendored nor out of scope");
                    }
                }
            }
        }
        System.err.println("audit: " + covered + " vendored INCLUDE_CHILDREN inputs, " + stress + " out of scope");
        System.err.println("out of scope (algorithm): " + (outOfScope + stress));
    }
}
