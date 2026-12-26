// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs/realworld/ptolemy test/golden/inputs/tests/layered
// vector-cache inputs: test/golden/inputs/tickets/layered
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7b, T1, B1-B9) for the org.eclipse.elk.alg.layered cycle
// breakers (p1cycles), layerers (p2layers) and the ten 7b intermediate processors. The Java is the spec; this program
// only CALLS ELK APIs (reflection where a member is private) and records results; it embeds no ELK implementation.
// Run: tools/vectors/layered-phase-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredPhaseVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script and tools/oracle/phase-sweep.sh go through it).
//   JDK 21's source launcher takes one file, so `java LayeredPhaseVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: LayeredPhaseVectorsEncoding, -Inputs, -Steps, -Rows, -Scenarios, -Sites,
//   -Sweep. They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredPhaseVectorsRows.Spec) and what stays in this
//   file (LayeredPhaseVectors.Bug, .Refusal, .MODEL_TABLE, .elkCommit()). Staying here: main, elkCommit(), the model table (the script
//   greps this file for it) and the exception classes Bug and Refusal. A record component read from another file goes through its
//   accessor (s.id()): the record's private field is visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH
//   "LayeredPhaseVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// Output <outDir>/layered-phases.json (2-space top level, one compact JSON row per line, trailing newline):
//   { jdk, oracle, rowCounts: { models, scenarios, sites }, rows: [row...] }
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable, rows are ordered
//   group "models", then "scenarios", then "sites" (T11: the branches the generic replay leaves untaken).
//   The row kind is told by steps: null = pipeline row, else step row.
//
// input: { path, sha256 } = a vendored file under test/golden/inputs (repo-relative path, SHA-256 of its bytes; .json is
//   ELK JSON, .elkt the textual format) taken as is; or { elk: <ELK JSON object> } = the prepared graph exported by
//   ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false).omitZeroPositions(false)
//   .omitUnknownLayoutOptions(true).prettyPrint(false) under system property org.eclipse.elk.graph.json.exportSeed=1,
//   embedded as a JSON OBJECT (not a string; Infinity/-Infinity/NaN tokens become the strings "Infinity", "-Infinity",
//   "NaN"). The output is strict-parsed (Gson JsonReader, non-lenient).
// target: ELK id of the ElkNode whose DIRECT children are imported (flat import: no HierarchyHandling), or null for the
//   root. The row's graph is ElkGraphTransformer.importGraph(<that node>) (7a importGraph(targetId)). Hierarchy levels
//   with no edge in the imported LGraph are skipped by the recorder (journaled on stderr).
// options: C4 map { <property id>: <C4 value> } of pipeline rows, applied with setProperty to the ELK node that is
//   imported (target or root) after the input is loaded. It always holds org.eclipse.elk.separateConnectedComponents =
//   false (B3, ComponentsProcessor.split is 7h). RANDOM_SEED stays the default 1 (a seed of 0 stops the recording).
//   Step rows have options {} (their graph carries its options; the steps set the rest).
// prefix: pipeline rows: the ordered names of every processor of ElkLayered.getLayoutTestConfiguration that ran up to
//   and including the stop, each an IntermediateProcessorStrategy member name, "P1_CYCLE_BREAKING/<STRATEGY>" or
//   "P2_LAYERING/<STRATEGY>". Step rows: null.
//
// Pipeline rows (steps null): graph = import(target); state0 = after ElkLayered.prepareLayoutTest(lgraph)
//   (GraphConfigurator.configureGraphProperties + copyPortContraints + the assembled algorithm), then
//   runLayoutTestUntil(<class of the stop>, true, state). Stops: P1 = the cycle breaker, P2 = the layerer, else an
//   IntermediateProcessorStrategy member. REFUSAL RULE (B4): a prefix naming anything that is not one of the ten 7b
//   members (EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER, LAYER_CONSTRAINT_PREPROCESSOR, LAYER_CONSTRAINT_POSTPROCESSOR,
//   REVERSED_EDGE_RESTORER, INTERACTIVE_EXTERNAL_PORT_POSITIONER, NODE_PROMOTION, HIGH_DEGREE_NODE_LAYER_PROCESSOR,
//   PARTITION_PREPROCESSOR, PARTITION_MIDPROCESSOR, PARTITION_POSTPROCESSOR) or a P1/P2 phase makes the recorder exit 1
//   naming the row. Replay: normalise (below), then run the prefix entries in order.
//
// Step rows (steps = list of steps, each a JSON array whose first element is the op; paths are baseline paths):
//   ["importGraph", <target id | null>]   import the row's elk (input) as in "target" above; fixes the positional
//        paths (below); the dump baseline is the state right after this step until a "normalise" step.
//   ["normalise"]                         exactly GraphConfigurator.configureGraphProperties(lgraph) (it calls
//        copyPortContraints itself): edge-spacing clamp 2.0, DIRECTION via LGraphUtil.getDirection when UNDEFINED,
//        InternalProperties.RANDOM = new Random(seed) (seed 0 = recording stops), favor-straightness default, original
//        port constraints on every node, Spacings. The dump baseline becomes the state after this step.
//   ["setProperty", <path>, <property id>, <C4 value>]   element(path).setProperty(property, value); path of an LGraph,
//        LNode, LPort or LEdge; value decoded from C4 (bool, int, string, double, enum {t,c,n} with c the simple name of
//        an enum of org.eclipse.elk.alg.layered.options or org.eclipse.elk.core.options).
//   ["layers", [[<node path>...], ...]]   per inner list in order: layer = new Layer(g); g.getLayers().add(layer);
//        node.setLayer(layer) for each listed node in order (setLayer leaves g.getLayerlessNodes() untouched,
//        as LNode.setLayer does; every listed node therefore stays in layerless too); unlisted nodes stay layerless.
//   ["reverseEdge", <edge path>]          edge.reverse(lgraph, true)
//   ["runProcessor", "<MEMBER>"]          IntermediateProcessorStrategy.<MEMBER>.create().process(lgraph, monitor); the
//        member must be one of the ten 7b members.
//   ["runPhase", "P1_CYCLE_BREAKING"|"P2_LAYERING", "<STRATEGY>"]   CycleBreakingStrategy|LayeringStrategy.<STRATEGY>
//        .create().process(lgraph, monitor)
//   ["dump"]                              last step, exactly once: records expected (below)
//   An ELK or JDK exception thrown by a step stops the recording (no row records one), with one exception: an
//   UnsupportedGraphException of a "runPhase" step right before the dump (a model order layerer's refusal,
//   eclipse-elk/elk#1219) is recorded as expected = {"throws": {"class": <simple name>, "message": ...}}.
//
// Positional paths (7a): fixed at import and NEVER recomputed when nodes move into layers: "g0" the LGraph, "g0/n3" the
//   4th node (layerless nodes in list order), "g0/n3/p1" a port, "g0/e2" an edge (per graph in the order node, port,
//   outgoing edge, then incoming edges not seen yet). Elements first met later (created by a processor) are named
//   "new/n<k>", "new/p<k>", "new/e<k>" with k counting per kind from 0 in the order the traversal below meets them.
//   Rows only ever import flat graphs (one LGraph, no nested graphs; anything else stops the recording).
//   Traversal (current state): nodes = the layerless nodes, then the nodes of the layers in layer order (7a dump
//   order), then baseline nodes not met (hidden ones); ports = per node in that order, its ports in list order;
//   edges = the 7a dump order of the current state (per node, port, outgoing then incoming not seen) and then
//   baseline edges not met (detached ones), then edges only reachable from a baseline node not met.
//
// expected (B2): { layers: [[node path]] (the root LGraph's layers in order), layerless: [node path],
//   hidden: [node path] (InternalProperties.HIDDEN_NODES, else []), edges: [{ path, src, tgt, reversed }] (one per edge
//   of the traversal, src/tgt = port paths or null when detached, reversed = InternalProperties.REVERSED),
//   changed: [{ path, props }] }.
//   changed: elements in traversal order (the LGraph "g0", nodes, ports, edges), those with at least one property whose
//   C4 value differs from the BASELINE: the state after the "normalise" step (step rows; the post-import state when
//   there is none) or after prepareLayoutTest (pipeline rows). props = { <property id>: <C4 value> } of the changed
//   or added properties, a removed one maps to null. Ids "processors", "random", "spacings" are ignored. A row with no
//   step after "normalise" has changed [].
//   Step rows with fewer than 10 imported nodes also store expected.dump = the full 7a dumpLGraph of the final state
//   ({ graphs: [...] }, T1 verbatim, positional paths recomputed from the final state: its numbering differs from the
//   phase dump's once nodes sit in layers).
//
// C4 values (7a): {t:"bool",v}, {t:"int",v}, {t:"string",v}, {t:"double",v:"<Double.toString>"}, {t:"enum",c,n},
//   {t:"set",c,items}, {t:"list",c,items}, {t:"obj",c,fields}, {ref:"<path>"} an LGraph element, {elk:"<id>"} an
//   ElkGraphElement, null. Doubles elsewhere (the full dump) are 16 lowercase hex digits of Double.doubleToLongBits (issue #72).
//
// Checks: every row runs twice from scratch (input re-loaded, or exported and re-imported for elk inputs) and must
//   agree; the whole file is built twice and must be byte-identical; the output is strict-parsed and stays under 16 MiB (raised from 5 MB on 2026-11-03);
//   the 29 phases and processors of the 7b set must each be run by some step row (the 30th class, GroupModelOrderCalculator,
//   is run by ModelOrderCycleBreaker, and SCCModelOrderCycleBreaker by its two subclasses); every vendored input is
//   pinned in MODEL_TABLE (the shell script checks the same lines).
//
// Identity hashes: ELK iterates HashSet<LNode>/HashMap<LNode,...> in identity-hash order, which differs per run (e.g.
//   BFSNodeOrderCycleBreaker.sources decides which edges are reversed). The script runs the JVM with
//   -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 (every identity hash is the same, so such collections iterate in
//   insertion order, the AD-10 convention of the port) and main fails when the flag is missing. Sets of more than 8
//   same-bucket entries treeify in a table of 64+ and then do not iterate in insertion order (observed: insertion order
//   holds for up to 10 entries). Among the 7b classes only BFSNodeOrderCycleBreaker iterates such a collection (its
//   sources set, BFSNodeOrderCycleBreaker.java:105-115 fills it with the layerless nodes that have no incoming edge).
//   GUARD: for every row whose prefix or steps run P1_CYCLE_BREAKING/BFS_NODE_ORDER the recorder counts those sources on
//   the LGraph state immediately before that phase runs and REFUSES the row (exit 1 naming row and count, unless an
//   ACCEPTED_REFUSALS entry "<model>/<target>/BFS_NODE_ORDER_SOURCES" exists) when the count exceeds 10.
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// Code copied from tools/vectors/LayeredSiteVectors.java (single-file launchers cannot share code, B7): the JSON
//   helpers (Raw, json, write, hex, str), the LGraph Dump class with pair/quad/margin/single, the C4 Encoder (without
//   the namer hook), strictNumbers and strictParse. Everything else is new.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

public class LayeredPhaseVectors extends LayeredPhaseVectorsSweep {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    // SHA-256 of every vendored input read, "<sha256>  repo:<path under the repo root>". Keep these lines: the shell
    // script parses them (grep for 64 hex digits, two spaces, "repo:").
    static final String MODEL_TABLE = """
83193114e73feb7aafee5bff340ec96aa7c9925244bd4d0db0861a44c7e7dc4a  repo:test/golden/inputs/realworld/ptolemy/flattened/continuous_levelcrossingdetector_LevelCrossingDetector.json
89c039382505a18941c9441f26c7f7ef654e1bccc649a413ba280ef2a942a0a5  repo:test/golden/inputs/realworld/ptolemy/flattened/ddf_randomwalk_RandomWalk.json
a047cb61956067337c91aa2d9aff3d86902817e3dcdf80a0c3c7552d31d998f1  repo:test/golden/inputs/realworld/ptolemy/flattened/de_router_Router.json
6f30f5a5f316c40eaf2536869477d40af063608a5243e63df6eb20742fbfd745  repo:test/golden/inputs/realworld/ptolemy/flattened/hlacerti_multidatatypes_producer.json
2c7d5115b347e663f35906eb3f5ecff3535405fa3c7d46373d9a33b567d4a5dc  repo:test/golden/inputs/realworld/ptolemy/flattened/pthales_dynamic_ThalesDynamicModalModelPN.json
2d1317aa12c8e43668a681b79af12002f3da3e35efd70b6e841153e7658a1381  repo:test/golden/inputs/realworld/ptolemy/hierarchical/de_compositeqm_CheckExecutionTimeConstraints.json
1cd5f7c806664cf80e1a7d1a81fe0a9b5c2d22d532367a46127f9bc19d932ca4  repo:test/golden/inputs/realworld/ptolemy/hierarchical/gt_sinewaveoptimization_SinewaveOptimization.json
55668b77428b4b4cf28704a02cf6953683b263222b6978e1602db80aacc6fde1  repo:test/golden/inputs/realworld/ptolemy/hierarchical/hoc_threadedcomposite_MulticoreExecution.json
438ef5a74dadd23bbe7faff63f012e03d99dc8f49477ca2341176b5d8de4d075  repo:test/golden/inputs/realworld/ptolemy/hierarchical/sdf_htvq_HTVQ4.json
5530ec8e29a2b0896b808710553be8995bf59b8a19f6ef828e541bb8b78e0e58  repo:test/golden/inputs/tests/layered/layer_constraints/01.elkt
e57cb83df7e22f534205c946a4ad6fa973ba7d341e35f8a8194101bf78c72489  repo:test/golden/inputs/tests/layered/layer_constraints/02.elkt
dc84df689d7c3293c530ccac2753a0914577c69d885a56f7d3083d1613289934  repo:test/golden/inputs/tests/layered/layer_constraints/03.elkt
347f8a322f2b2a0fbcef82cc75eaf5467e0ec91c191881b28ce24a0a7c93dff3  repo:test/golden/inputs/tests/layered/layer_constraints/emptyLayerFirst.elkt
746847a957c1e493475edd3ee2fa2f39c6a31f23c7cd35ed569b5fa9f495f500  repo:test/golden/inputs/tests/layered/layer_constraints/emptyLayerLast.elkt
18e2209e4ce99b946095bd7f50249e0c69e85abea1693aca5f4390c2ecb6c4e4  repo:test/golden/inputs/tests/layered/layer_constraints/emptyLayerMid.elkt
10d848f79e99defdcefc60e271fe26071f684b1e4ef5a8611f6cfbd37abbe686  repo:test/golden/inputs/tests/layered/partitioning/nonConsecutivePartitions.elkt
2320d22a074fdac2c18c1e4467cd31b351fd5bd069e2ce261cda8c5a1e98f173  repo:test/golden/inputs/tests/layered/partitioning/partitions01.elkt
011a0dde94a5b8ccdb1914576f024f1c06af94ad75d08e25e4414be6dddc66e5  repo:test/golden/inputs/tests/layered/partitioning/partitions02.elkt
ae0de9a9f3062b7f13441a0c0d6b1bb1051cfa90059eb193d9f33df513737827  repo:test/golden/inputs/tests/layered/partitioning/withEdgeLabels.elkt
e503b6a0ed9e45f0ee0d1a34249e75f415e25123fc19252cdffcb5ccb513caa0  repo:test/golden/inputs/tickets/layered/600_outgoingEdgeInLastSeparateNode.elkt
ee4ec399f7ce5e214a35267e7712c4ed8cd0f9e60a52774a3925181cdfe8445e  repo:test/golden/inputs/tickets/layered/656_brokenLayoutPartitions.elkt
""";

    /** A recorder or scenario bug: stops the recording. */
    static final class Bug extends RuntimeException {
        Bug(String message) {
            super(message);
        }
    }

    /** A pipeline row whose prefix names a processor outside the 7b set (exit 1, B4). */
    static final class Refusal extends RuntimeException {
        final String member;

        Refusal(String message, String member) {
            super(message);
            this.member = member;
        }
    }

    public static void main(String[] args) throws Exception {
        // ELK keeps LNodes in HashSets/HashMaps (BFSNodeOrderCycleBreaker.sources, ...): LNode has no hashCode, so the
        // iteration order follows the identity hash and changes from run to run. AD-10 ports such collections in
        // insertion order, so the oracle runs with a constant identity hash (-XX:hashCode=2, set by the script): every
        // key lands in one bucket and iterates in insertion order.
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-phase-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        if (args.length > 0 && args[0].startsWith("--")) {
            PhaseSweep.main(args);
            return;
        }
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
        String text;
        try {
            text = buildAll();
            String again = buildAll();
            if (!text.equals(again)) {
                throw new IllegalStateException("two builds differ\n" + clip(text, again) + "\n" + clip(again, text));
            }
        } catch (Refusal r) {
            System.err.println("refused: " + r.getMessage());
            System.exit(1);
            return;
        }
        long bytes = text.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MAX_BYTES) {
            throw new IllegalStateException("output is " + bytes + " bytes, over the 16 MiB cap");
        }
        Files.createDirectories(Path.of(args[0]));
        Files.writeString(Path.of(args[0], OUTPUT), text, StandardCharsets.UTF_8);
        strictParse(Path.of(args[0], OUTPUT));
        System.err.println("strict JSON parse ok, bytes " + bytes);
    }
}
