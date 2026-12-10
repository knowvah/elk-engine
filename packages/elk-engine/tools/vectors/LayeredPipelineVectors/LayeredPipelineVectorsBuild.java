// SPDX-License-Identifier: EPL-2.0
// Helper 7 of 8 of the recorder tools/vectors/LayeredPipelineVectors.java (issue #143):
// the cross check, the build, the setup and the plan dump.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.intermediate.IntermediateProcessorStrategy;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.testing.TestController;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

abstract class LayeredPipelineVectorsBuild extends LayeredPipelineVectorsScenarios {

    // Cross check (PIPELINE_CROSSCHECK): scenario chains against pipeline rows, component rows against ElkLayered.doLayout

    static void crossCheck(List<Spec> specs) {
        for (Spec s : specs) {
            String[] c = CROSS.get(s.id());
            if (c == null || (FILTER != null && !s.id().contains(FILTER))) {
                continue;
            }
            String elk = export(ElkGraphJson.forGraph(c[0]).toElk());
            Spec pipe = new Spec(s.id(), "scenarios", null, null, c[1], opts(), c[2], null);
            Map<String, Object> step;
            Map<String, Object> pipeline;
            try {
                step = runSteps(ElkGraphJson.forGraph(elk).toElk(), s.steps());
                Result r = runPipeline(pipe, ElkGraphJson.forGraph(elk).toElk());
                pipeline = r.expected();
                if ("v".equals(System.getenv("PIPELINE_CROSSCHECK"))) {
                    System.err.println("pipeline prefix of " + s.id() + ": " + r.prefix() + "\nsteps " + json(s.steps()));
                }
            } catch (RuntimeException e) {
                if ("v".equals(System.getenv("PIPELINE_CROSSCHECK"))) {
                    e.printStackTrace();
                }
                throw new LayeredPipelineVectors.Bug("cross check " + s.id() + ": " + e);
            }
            for (String key : List.of("layers", "layerless", "ports", "edges", "geometry")) {
                String a = json(step.get(key)), b = json(pipeline.get(key));
                if (!a.equals(b)) {
                    throw new LayeredPipelineVectors.Bug("cross check " + s.id() + ": " + key + " differs\n" + clip(a, b) + "\n" + clip(b, a));
                }
            }
        }
        System.err.println("cross check ok");
    }

    /** A component row's combined node geometry equals the node geometry after ElkLayered.doLayout on a fresh import. */
    @SuppressWarnings("unchecked")
    static void crossCheckComponents(List<Spec> specs) {
        for (Spec s : specs) {
            String[] c = COMP_CROSS.get(s.id());
            if (c == null || (FILTER != null && !s.id().contains(FILTER))) {
                continue;
            }
            String elk = export(ElkGraphJson.forGraph(c[0]).toElk());
            Map<String, Object> step = runSteps(ElkGraphJson.forGraph(elk).toElk(), s.steps());
            LGraph g = new ElkGraphTransformer().importGraph(importTarget(ElkGraphJson.forGraph(elk).toElk(), c[1]));
            Base base = new Base(g);
            new ElkLayered().doLayout(g, new BasicProgressMonitor());
            Map<String, Object> nodes = (Map<String, Object>) ((Map<String, Object>) step.get("geometry")).get("nodes");
            for (LNode n : base.nodes) {
                String path = base.paths.get(n);
                Map<String, Object> nm = (Map<String, Object>) nodes.get(path);
                String want = json(List.of(pair(n.getPosition()), pair(n.getSize())));
                String got = json(List.of(nm.get("pos"), nm.get("size")));
                if (!want.equals(got)) {
                    throw new LayeredPipelineVectors.Bug("component cross check " + s.id() + ": node " + path + " differs: doLayout " + want + " steps " + got);
                }
            }
        }
        System.err.println("component cross check ok");
    }

    // Build and main

    static final String FILTER = System.getenv("PIPELINE_FILTER");
    static final boolean MARKERS = System.getenv("PIPELINE_MARKERS") != null;
    static final boolean DISCOVER = System.getenv("PIPELINE_DISCOVER") != null;
    static final boolean CROSSCHECK = System.getenv("PIPELINE_CROSSCHECK") != null;
    static final String GROUPS = "full,models,scenarios,sites";

    static String fileText(Map<String, Integer> counts, List<Row> rows) {
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredPipelineVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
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

    /** Every IntermediateProcessorStrategy member is in exactly one of the ported sets or the refusal categories. */
    static void checkClassification() {
        for (IntermediateProcessorStrategy m : IntermediateProcessorStrategy.values()) {
            int sets = (SEVEN_B.contains(m.name()) ? 1 : 0) + (SEVEN_C.contains(m.name()) ? 1 : 0) + (SEVEN_D.contains(m.name()) ? 1 : 0)
                    + (SEVEN_E.contains(m.name()) ? 1 : 0) + (SEVEN_F.contains(m.name()) ? 1 : 0)
                    + (REFUSAL_CATEGORIES.containsKey(m.name()) ? 1 : 0);
            if (sets != 1) {
                throw new LayeredPipelineVectors.Bug("IntermediateProcessorStrategy." + m.name() + " is in " + sets + " of the ported sets and refusal categories");
            }
        }
    }

    static final Map<String, Integer> REFUSED_BY_FAMILY = new TreeMap<>();
    static final Map<String, Long> BYTES = new TreeMap<>();

    /** The key of a refusal or oracle throw: models rows "<model>/<level>", full rows "<family>/<model>" (ids split on "/"). */
    static String rowKey(Spec s) {
        String[] parts = s.id().split("/");
        return parts[1] + "/" + parts[2];
    }

    static boolean planned(Spec s) {
        return s.group().equals("models") || s.group().equals("full");
    }

    /** Records every row; returns the output file text. */
    static String buildAll() {
        RAN.clear();
        REFUSED_ROWS.clear();
        REFUSED_BY_FAMILY.clear();
        NOT_IN_PLAN.clear();
        ORACLE_THROWN.clear();
        FAMILIES.clear();
        CROSS.clear();
        COMP_CROSS.clear();
        BYTES.clear();
        buildProcessorNames();
        checkClassification();
        List<Spec> specs = new ArrayList<>();
        List<Spec> fulls = new ArrayList<>();
        modelSpecs(specs, fulls);
        scenarioSpecs(specs);
        siteSpecs(specs);
        specs.addAll(0, fulls);
        if (CROSSCHECK) {
            crossCheck(specs);
            crossCheckComponents(specs);
        }
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String group : GROUPS.split(",")) {
            counts.put(group, 0);
        }
        List<Row> rows = new ArrayList<>();
        for (Spec s : specs) {
            if (!ids.add(s.id())) {
                throw new IllegalStateException("duplicate row id " + s.id());
            }
            if (FILTER != null && !s.id().contains(FILTER)) {
                continue;
            }
            if (TRACE) {
                System.err.println("row " + s.id());
            }
            if (MARKERS) {
                System.out.println("ROW " + s.id());
                System.out.flush();
            }
            try {
                rows.add(buildRow(s));
            } catch (LayeredPipelineVectors.Refusal r) {
                String key = rowKey(s) + "/" + r.member;
                if (DISCOVER) {
                    System.err.println("DISCOVER refusal " + key + (REFUSAL_CATEGORIES.containsKey(r.member) ? "" : "  OUTSIDE F1"));
                } else if (!planned(s) || !ACCEPTED_REFUSALS.contains(key) || !REFUSAL_CATEGORIES.containsKey(r.member)) {
                    throw r;
                }
                REFUSED_ROWS.merge(key, 1, Integer::sum);
                REFUSED_BY_FAMILY.merge(s.id().split("/")[s.group().equals("full") ? 1 : 0] + " | "
                        + REFUSAL_CATEGORIES.getOrDefault(r.member, "OUTSIDE F1"), 1, Integer::sum);
                continue;
            } catch (LayeredPipelineVectors.NotInPlan e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                NOT_IN_PLAN.merge(s.id().split("/")[3], 1, Integer::sum);
                continue;
            } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
                String key = rowKey(s) + "/" + e.getClass().getSimpleName() + "@"
                        + e.getStackTrace()[0].getClassName().replaceAll(".*[.$]", "");
                if (DISCOVER) {
                    System.err.println("DISCOVER oracle throws " + key);
                } else if (!planned(s) || !ORACLE_THROWS.contains(key)) {
                    throw e;
                }
                ORACLE_THROWN.merge(key, 1, Integer::sum);
                continue;
            } catch (org.eclipse.elk.core.UnsupportedConfigurationException e) {
                if (!planned(s)) {
                    throw e;
                }
                System.err.println("skipped row " + s.id() + " (oracle throws UnsupportedConfigurationException: " + e.getMessage() + ")");
                continue;
            }
            counts.merge(s.group(), 1, Integer::sum);
            Row r = rows.get(rows.size() - 1);
            String[] p = r.id().split("/");
            BYTES.merge(p[0] + "/" + p[1], (long) r.json().length(), Long::sum);
            BYTES.merge("model " + (p[0].equals("full") ? p[2] : p[0].equals("models") ? p[1] : p[1] + "/" + p[2]), (long) r.json().length(), Long::sum);
        }
        if (FILTER == null) {
            checkCoverage();
        }
        System.err.println("max BFS_NODE_ORDER sources " + maxBfsSources);
        REFUSED_ROWS.forEach((k, n) -> System.err.println("refused (accepted) " + n + " rows: " + k));
        REFUSED_BY_FAMILY.forEach((k, n) -> System.err.println("refusal category " + k + ": " + n + " rows"));
        NOT_IN_PLAN.forEach((k, n) -> System.err.println("stop not in the algorithm (skipped) " + n + " rows: " + k));
        ORACLE_THROWN.forEach((k, n) -> System.err.println("oracle throws (accepted, skipped) " + n + " rows: " + k));
        if (System.getenv("PIPELINE_STATS") != null) {
            BYTES.forEach((kind, v) -> System.err.println("STATS " + v + " " + kind));
        }
        System.err.println("rows " + rows.size() + " " + counts);
        return fileText(counts, rows);
    }

    /** F1/step 5 coverage: every processor of this brief ran in a step row; two scenarios per processor, direction, placer, constraint. */
    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (String m : SEVEN_F) {
            if (!RAN.contains(m)) {
                missing.add(m);
            }
        }
        for (String d : DIRECTIONS) {
            if (FAMILIES.getOrDefault("GraphTransformer/" + d, 0) < 2 || FAMILIES.getOrDefault("HPOER/" + d, 0) < 2) {
                missing.add("two scenarios of direction " + d);
            }
        }
        for (String pc : List.of("FREE", FS, "FIXED_ORDER", "FIXED_RATIO", FP)) {
            if (FAMILIES.getOrDefault("HPOER/" + pc, 0) < 2) {
                missing.add("two scenarios of HPOER " + pc);
            }
        }
        for (String f : List.of("HYPERNODE_PROCESSOR", "CONSTRAINTS_POSTPROCESSOR", "END_LABEL_SORTER", "components/SimpleRowGraphPlacer",
                "components/ComponentGroupGraphPlacer", "components/ComponentGroupModelOrderGraphPlacer", "components/ModelOrderRowGraphPlacer")) {
            if (FAMILIES.getOrDefault(f, 0) < 2) {
                missing.add("two scenarios of " + f);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row covers " + missing);
        }
        System.err.println("skipped levels and stops are listed above; row timeouts: 0 (a timeout stops the recording)");
    }

    static void setup(String vectorsDir) throws Exception {
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-pipeline-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1"); // the seed properties of tools/oracle/run.sh (F4)
        System.setProperty("org.eclipse.elk.graph.util.identifierSeed", "1");
        ElkGraphStandaloneSetup.doSetup();
        REPO = vectorsDir == null ? null : Path.of(vectorsDir).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
    }

    // --plan-dump (F8)

    static ElkNode loadAny(Path p) throws IOException {
        if (p.toString().endsWith(".json")) {
            return ElkGraphJson.forGraph(Files.readString(p, StandardCharsets.UTF_8)).toElk();
        }
        Resource r = new ResourceSetImpl().getResource(URI.createFileURI(p.toAbsolutePath().toString()), true);
        if (!r.getErrors().isEmpty() || r.getContents().isEmpty() || !(r.getContents().get(0) instanceof ElkNode)) {
            throw new IOException("cannot load " + p + ": " + r.getErrors());
        }
        ElkNode g = (ElkNode) r.getContents().get(0);
        dropUnresolvedOptions(g);
        return g;
    }

    static List<Path> expand(Path root, String rel) throws IOException {
        Path p = root.resolve(rel);
        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(p)) {
            try (var walk = Files.walk(p)) {
                walk.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".elkt") || f.toString().endsWith(".json"))
                        .sorted().forEach(files::add);
            }
        } else {
            files.add(p);
        }
        List<Path> kept = new ArrayList<>();
        for (Path f : files) {
            String name = f.toString();
            if (name.endsWith(".elkt") && files.contains(Path.of(name.replaceAll("\\.elkt$", ".json")))) {
                continue; // ptolemy: the .json twin of the same model is read
            }
            kept.add(f);
        }
        return kept;
    }

    /** args: --plan-dump <vectorsDir> <modelsDir> <path or dir>... [-o CONSTANT=value]... (options set on every node with children). */
    static void planDump(String[] args) throws Exception {
        setup(args[1]);
        buildProcessorNames();
        Path models = Path.of(args[2]);
        List<String[]> opts = new ArrayList<>();
        List<String> paths = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].equals("-o")) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("-o needs a CONSTANT=value argument");
                }
                opts.add(args[++i].split("=", 2));
            } else {
                paths.add(args[i]);
            }
        }
        for (String rel : paths) {
            for (Path file : expand(models, rel)) {
                String name = models.relativize(file).toString();
                try {
                    ElkNode root = loadAny(file);
                    List<ElkNode> nodes = new ArrayList<>();
                    nodes.add(root);
                    for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
                        if (it.next() instanceof ElkNode n) {
                            nodes.add(n);
                        }
                    }
                    for (String[] o : opts) {
                        var data = LayoutMetaDataService.getInstance().getOptionData(pid(o[0]));
                        for (ElkNode n : nodes) {
                            if (!n.getChildren().isEmpty()) {
                                n.setProperty(data, data.parseValue(o[1]));
                            }
                        }
                    }
                    currentRow = name;
                    PlanRecorder recorder = new PlanRecorder();
                    TestController controller = new TestController(LayeredOptions.ALGORITHM_ID);
                    controller.addLayoutExecutionListener(recorder);
                    var pool = LayoutMetaDataService.getInstance().getAlgorithmData(LayeredOptions.ALGORITHM_ID).getInstancePool();
                    AbstractLayoutProvider provider = pool.fetch();
                    controller.install(provider);
                    pool.release(provider);
                    try {
                        new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
                    } finally {
                        controller.uninstall();
                    }
                    Set<String> refused = new TreeSet<>();
                    for (Map.Entry<String, Object> e : recorder.plans().entrySet()) {
                        List<?> names = (List<?>) e.getValue();
                        System.out.println("PLAN\t" + name + "\t" + e.getKey() + "\t" + String.join(",", names.stream().map(Object::toString).toList()));
                        names.stream().map(Object::toString).filter(n -> !allowed(n)).forEach(refused::add);
                    }
                    System.out.println("FILE\t" + name + "\t" + (refused.isEmpty() ? "-" : String.join(",", refused)));
                } catch (RuntimeException | IOException e) {
                    System.out.println("FILE\t" + name + "\tERROR " + e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage()).replace('\n', ' '));
                }
            }
        }
    }
}
