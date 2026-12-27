// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs/order/realworld/ptolemy test/golden/inputs/realworld/ptolemy
// vector-cache inputs: test/golden/inputs/tests/layered test/golden/inputs/tickets/layered
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7c, T1, C2-C4) for the org.eclipse.elk.alg.layered crossing
// minimization (p3order, p3order.counting), the greedy switch processors (intermediate.greedyswitch), the model order
// comparators (intermediate.preserveorder) and the eight processors a default pipeline runs between P2 and P3. The
// Java is the spec; this program only CALLS ELK APIs (reflection where a member is private) and records results; it
// embeds no ELK implementation.
// Run: tools/vectors/layered-order-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredOrderVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script and tools/oracle/order-sweep.sh go through it;
//   so does tools/arm-search/instrument.sh). JDK 21's source launcher takes one file, so `java LayeredOrderVectors.java` no longer
//   compiles. The helpers hold the former single file, cut at its section comments and kept in its order: LayeredOrderVectorsEncoding,
//   -Inputs, -Rows, -Scenarios, -Sweep; -ArmSearch (issue #156) stands between the last two. They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredOrderVectorsRows.parseDoubleArg) and what stays
//   in this file (LayeredOrderVectors.Bug, .Refusal, .NotInPlan, .MODEL_TABLE, .elkCommit()). Staying here: main, elkCommit(), the model
//   table (the script greps this file for it) and the exception classes. A record component read from another file goes through its
//   accessor (s.id()): the record's private field is visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH
//   "LayeredOrderVectors". The recorder's static SCENARIOS block (scenarioSpecs) is in LayeredOrderVectorsScenarios.java.
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// Output <outDir>/layered-order.json (2-space top level, one compact JSON row per line, trailing newline):
//   { jdk, oracle, rowCounts: { models, scenarios, sites }, rows: [row...] }
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable, rows are ordered
//   group "models", then "scenarios", then "sites" (T11: step rows for the branches the others leave untaken, see sites below).
//   The six rows of the arm search (below) come last, after the sites rows: two more scenarios rows and four more sites rows.
//   The row kind is told by steps: null = pipeline row, else step row.
//
// input: { path, sha256 } = a vendored file under test/golden/inputs (repo-relative path, SHA-256 of its bytes; .json is
//   ELK JSON, .elkt the textual format) taken as is; or { elk: <ELK JSON object> } = the prepared graph exported by
//   ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false).omitZeroPositions(false)
//   .omitUnknownLayoutOptions(true).prettyPrint(false) under system property org.eclipse.elk.graph.json.exportSeed=1,
//   embedded as a JSON OBJECT (not a string; Infinity/-Infinity/NaN tokens become the strings "Infinity", "-Infinity",
//   "NaN"). A prepared input is run from a fresh import of that export, both times (an .elkt edge has no id until the
//   export gives it one and ORIGIN would differ). The output is strict-parsed (Gson JsonReader, non-lenient).
// target: ELK id of the ElkNode whose DIRECT children are imported (flat import: no HierarchyHandling), or null for the
//   root. The row's graph is ElkGraphTransformer.importGraph(<that node>) (7a importGraph(targetId)). Hierarchy levels
//   with no edge in the imported LGraph are skipped by the recorder (journaled on stderr). Flat levels only (C3): a
//   nested LGraph stops the recording (the GraphInfoHolder child graphs, sweepInHierarchicalNodes and the hierarchical
//   greedy switch are in the rows of LayeredCompoundVectors.java, layered-compound.json, since 7h).
// options: C4 map { <property id>: <C4 value> } of pipeline rows, applied with setProperty to the ELK node that is
//   imported (target or root) after the input is loaded. It always holds org.eclipse.elk.separateConnectedComponents =
//   false (B3, ComponentsProcessor.split is 7h). RANDOM_SEED stays the default 1 (a seed of 0 stops the recording; the
//   scenarios group sets seeds 2 and 3 on some rows to reach the second ISweepPortDistributor, see below).
//   Step rows have options {} (their graph carries its options; the steps set the rest).
// prefix: pipeline rows: the ordered names of every processor of ElkLayered.getLayoutTestConfiguration that ran up to
//   and including the stop, each an IntermediateProcessorStrategy member name, "P1_CYCLE_BREAKING/<STRATEGY>",
//   "P2_LAYERING/<STRATEGY>" or "P3_NODE_ORDERING/<STRATEGY>" (CrossingMinimizationStrategy). The two greedy switch
//   arms and LAYER_SWEEP / MEDIAN_LAYER_SWEEP are all LayerSweepCrossingMinimizer instances
//   (IntermediateProcessorStrategy.java:316-317 and :361-362, CrossingMinimizationStrategy.java:67-71): they are told
//   apart by the private field crossMinType (read by reflection). Step rows: null.
//
// Pipeline rows (steps null): graph = import(target); state0 = after ElkLayered.prepareLayoutTest(lgraph)
//   (GraphConfigurator.configureGraphProperties + copyPortContraints + the assembled algorithm), then the plan is
//   walked with runLayoutTestStep up to and including the stop. Stops: "P1" / "P2" / "P3" = the configured phase
//   (the class CrossingMinimizationStrategy.create() returns for P3), else an IntermediateProcessorStrategy member
//   (the greedy switch members stop at the LayerSweepCrossingMinimizer instance of that type, after the P3 phase).
//   A stop the assembled algorithm does not contain (INVERTED_PORT_PROCESSOR without non-free ports,
//   NORTH_SOUTH_PORT_PREPROCESSOR without north/south ports, HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR without external
//   ports, a greedy switch above GraphConfigurator.activateGreedySwitchFor's node threshold) skips the row; the skips
//   are counted on stderr. REFUSAL RULE (B4, C2): a prefix naming anything that is not one of the ten 7b members
//   (EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER, LAYER_CONSTRAINT_PREPROCESSOR, LAYER_CONSTRAINT_POSTPROCESSOR,
//   REVERSED_EDGE_RESTORER, INTERACTIVE_EXTERNAL_PORT_POSITIONER, NODE_PROMOTION, HIGH_DEGREE_NODE_LAYER_PROCESSOR,
//   PARTITION_PREPROCESSOR, PARTITION_MIDPROCESSOR, PARTITION_POSTPROCESSOR), one of the ten 7c members (the eight
//   processors PORT_SIDE_PROCESSOR, PORT_LIST_SORTER, LONG_EDGE_SPLITTER, INVERTED_PORT_PROCESSOR,
//   NORTH_SOUTH_PORT_PREPROCESSOR, HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR, SEMI_INTERACTIVE_CROSSMIN_PROCESSOR,
//   SORT_BY_INPUT_ORDER_OF_MODEL and ONE_SIDED_GREEDY_SWITCH, TWO_SIDED_GREEDY_SWITCH) or a P1/P2/P3 phase makes the
//   recorder exit 1 naming the row. The check runs on the assembled plan BEFORE anything runs. A refusal is accepted
//   only for a models row listed in ACCEPTED_REFUSALS ("<model id>/<target or root>/<first refused member>") whose
//   member is one of C2's categories (LABEL_DUMMY_INSERTER = label dummies, COMMENT_PREPROCESSOR = comments,
//   DIRECTION_PREPROCESSOR = direction, SELF_LOOP_PREPROCESSOR = self loops, BREAKING_POINT_INSERTER = breaking
//   points); the rows of that level are then not recorded. Replay: normalise (below), then run the prefix in order.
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
//        an enum of org.eclipse.elk.alg.layered.options or org.eclipse.elk.core.options). Options the importer reads
//        (CONSIDER_MODEL_ORDER_STRATEGY sets MODEL_ORDER on nodes, ports and edges) belong in the ELK input, not here.
//   ["layers", [[<node path>...], ...]]   per inner list in order: layer = new Layer(g); g.getLayers().add(layer);
//        node.setLayer(layer) for each listed node in order (setLayer leaves g.getLayerlessNodes() untouched,
//        as LNode.setLayer does; every listed node therefore stays in layerless too); unlisted nodes stay layerless.
//   ["reverseEdge", <edge path>]          edge.reverse(lgraph, true)
//   ["runProcessor", "<MEMBER>"]          IntermediateProcessorStrategy.<MEMBER>.create().process(lgraph, monitor); the
//        member must be one of the ten 7b or the ten 7c members.
//   ["runPhase", "P1_CYCLE_BREAKING"|"P2_LAYERING"|"P3_NODE_ORDERING", "<STRATEGY>"]   CycleBreakingStrategy |
//        LayeringStrategy | CrossingMinimizationStrategy.<STRATEGY>.create().process(lgraph, monitor)
//   ["dump"]                              last step, exactly once: records expected (below)
//   An ELK or JDK exception thrown by a step stops the recording (no row records one).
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
// expected (B2 + C3): { layers: [[node path]] (the root LGraph's layers in order), layerless: [node path],
//   hidden: [node path] (InternalProperties.HIDDEN_NODES, else []), edges: [{ path, src, tgt, reversed }] (one per edge
//   of the traversal, src/tgt = port paths or null when detached, reversed = InternalProperties.REVERSED),
//   ports: { "<node path>": ["<port path>", ...] } (every node of the traversal, layered or layerless, its ports in
//   list order after the stop: the crossing minimizer writes node and port orders back, SweepCopy.java:93-141;
//   port paths are positional paths of the current state, the same traversal as the dump),
//   changed: [{ path, props }] }.
//   changed: elements in traversal order (the LGraph "g0", nodes, ports, edges, T11: labels), those with at least one property whose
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
// Rows. models/<model>/<target or root>/<stop>/<variant>: every vendored model at every hierarchy level with edges.
//   A tenth ptolemy model, ptango_cookies_Cookies (vendored under test/golden/inputs/order/ for #140), has edges that
//   leave a WEST port or enter an EAST port of a side-fixed node, so InvertedPortProcessorTest's assertions run on it.
//   P3 x {LAYER_SWEEP, MEDIAN_LAYER_SWEEP, INTERACTIVE, NONE} with default options on every level; every processor stop
//   (the eight and ONE_/TWO_SIDED_GREEDY_SWITCH) on every level; on the three smallest flattened ptolemy models and
//   every vendored .elkt (the "variant set") also greedySwitch.type {ONE_SIDED, TWO_SIDED, OFF} x thoroughness {1, 7},
//   semiInteractive, considerModelOrder.strategy {PREFER_EDGES, NODES_AND_EDGES} with and without
//   crossingMinimization.forceNodeModelOrder, and hierarchicalSweepiness +1 / -1 on hierarchical levels.
//   INTERACTIVE rows and the semi-interactive rows take the model with seeded node positions: the configurator of the
//   Java layered tests (7b recorder's interactiveConfigurator: every node of the hierarchy, x or y 0 becomes
//   java.util.Random(0).nextInt(10000), in breadth-first order). BasicCrossingMinimizationTest has no configurator
//   for positions; InteractiveCrossingMinimizer reads the same node positions (InteractiveCrossingMinimizer.java:99-112).
//   SemiInteractiveCrossMinProcessor sorts by the position OPTION of a node (SemiInteractiveCrossMinProcessor.java:62-71),
//   not by its geometry: the semi-interactive rows also set POSITION = (x, y) on every node without one.
//   scenarios/<class>/<name>: inline graphs, steps importGraph, normalise, P1 GREEDY, P2 NETWORK_SIMPLEX (one row a
//   hand-placed layering), the processors a pipeline would run before the stop in IntermediateProcessorStrategy order,
//   the stop and a dump. The first draw of InternalProperties.RANDOM decides ISweepPortDistributor.create
//   (ISweepPortDistributor.java:55-62): seed 1 gives LayerTotalPortDistributor, seed 2 NodeRelativePortDistributor
//   (observed), hence the seed-2/-3 rows.
//   Arm search (issue #59, landed with #156; LayeredOrderVectorsArmSearch.java): six step rows, each for branch arms that no other row
//   takes (test/helpers/layered-order-search-arms.json names them). Their graphs are the candidates of tools/arm-search/model-order and
//   tools/arm-search/barycenter. scenarios/ModelOrderPortComparator/noModelOrderPorts and
//   scenarios/ForsterConstraintResolver/equalFloatBarycenter run the plan prefix of their graph;
//   sites/ModelOrderNodeComparator/{sourceThenTargetFeedback,targetFeedbackPair} and
//   sites/ModelOrderPortComparator/{westLongEdgeSources,edgesWithoutModelOrder} build state that no layout produces.
//
// Checks: every row runs twice from scratch (input re-loaded, or exported and re-imported for elk inputs) and must
//   agree; the whole file is built twice and must be byte-identical; the output is strict-parsed and stays under 16 MiB (raised from 5 MB on 2026-11-03);
//   the 4 CrossingMinimizationStrategy phases and the ten 7c members must each be run by some step row; every vendored
//   input is pinned in MODEL_TABLE (the shell script checks the same lines).
//
// Identity hashes: ELK iterates HashSet<LNode>/HashMap<LNode,...> in identity-hash order, which differs per run. The
//   script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 (every identity hash is the same, so such
//   collections iterate in insertion order, the AD-10 convention of the port) and main fails when the flag is missing.
//   Sets of more than 8 same-bucket entries treeify in a table of 64+ and then do not iterate in insertion order
//   (observed in 7b: insertion order holds for up to 10 entries). AUDIT of the 7c classes (flat levels): the identity-
//   hashed collections that are ITERATED are (a) ModelOrderBarycenterHeuristic.java:212,219,
//   ModelOrderNodeComparator.java:316,323 and ModelOrderPortComparator.java:389,396 (updateBiggerAndSmallerAssociations:
//   they union sets, the result does not depend on the iteration order); (b) SweepCopy.java:138 (updatePortOrder: a per-node sort,
//   order independent); (c) LayerSweepCrossingMinimizer.java:546,552 (graphsWhoseNodeOrderChanged, one GraphInfoHolder
//   on a flat level). HierarchicalPortConstraintProcessor.java:220-234, HyperedgeCrossingsCounter.java:216,
//   BetweenLayerEdgeTwoNodeCrossingsCounter.java:56-58, NorthSouthEdgeNeighbouringNodeCrossingsCounter.java:50,
//   SortByInputModelProcessor.java:110 and ModelOrderPortComparator's targetNodeModelOrder only get/put/contains;
//   ForsterConstraintResolver.java:72 is a LinkedHashMultimap, CrossingsCounter.java:337,354 are TreeSets (ordered by
//   comparator). No 7c class makes an observable decision from the iteration order of an identity-hashed
//   collection, so no row guard is needed (the 7b BFS guard stays for P1 BFS_NODE_ORDER, which no recorded row uses).
//
// Diagnosis aids (environment, output unchanged when unset): ORDER_FILTER=<text> builds only rows whose id contains the
//   text (no coverage check, one build); ORDER_DISCOVER=1 prints refusals instead of stopping; ORDER_MARKERS=1 writes a
//   "ROW <id>" line to stdout per row (class-load attribution with -Xlog:class+init:stdout); PHASE_TRACE=1 writes one
//   stderr line per row.
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// Code copied from tools/vectors/LayeredPhaseVectors.java (mission 7b, itself copied from LayeredSiteVectors.java;
//   single-file launchers cannot share code, B7): the JSON helpers (Raw, json, write, hex, str), the LGraph Dump class,
//   the C4 Encoder and decode, importGraph/normalise/Base/phaseDump, the step interpreter, the row machinery
//   (Spec, execute, buildRow), strictNumbers and strictParse and the ELK JSON builders (gj, nodeJson, nds, eds, prt, flat,
//   hier). New: the P3 stop and prefix naming, the ports field, the order scenarios and the model rows of this mission.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;


public class LayeredOrderVectors extends LayeredOrderVectorsSweep {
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
54fa39aa17eb871544d36d743ca12fa7b668064e55a5863ee29311abe427bc7b  repo:test/golden/inputs/tests/layered/north_south_ports/linear_segments_cycle.elkt
5cbfc774350c48d3d677cf643335a71cd476e37c61dc17803878ac43fb364cac  repo:test/golden/inputs/tests/layered/north_south_ports/north_multiple.elkt
515476ac0db457970fa58d4aa7ddd4d1790ed55a2dd4f892606726e47e09df56  repo:test/golden/inputs/tests/layered/north_south_ports/north_south_fixed_side.elkt
6dfa3223529f29440b83936a5ad4b2ae72fa38067d4bc4a0597be28ad835b057  repo:test/golden/inputs/tests/layered/north_south_ports/nsp1.elkt
c8d37d331cb1dcb8f30b4ef6e01f569f5eb99a0e0a24d374af94ccb0c700f201  repo:test/golden/inputs/tests/layered/north_south_ports/nsp2.elkt
23f5113c5591be8dcd4218008c7758898ecfde192d47c75e6c69a140583f29d4  repo:test/golden/inputs/tests/layered/north_south_ports/nsp3.elkt
7e665de6111a648cd04e007d17f9be7c637a2da06a0bf1204f8184e06a488daf  repo:test/golden/inputs/tests/layered/north_south_ports/south_multiple.elkt
e48602ae7a512092aa6728fca48bd901a6d626009d13f7962fb38f3817d0ceb8  repo:test/golden/inputs/tests/layered/preserve_order/backwardsEdges.elkt
9fbedbea860b936de04c8febba57cc542e5804a27744c506ed36450d817f1644  repo:test/golden/inputs/tests/layered/preserve_order/dummyNodeNoConnectedNode.elkt
808a9e4c6ec8d3af7048032a052a71100d92beb15751969de29a4a13e37b4d3b  repo:test/golden/inputs/tests/layered/preserve_order/dummyNodeNoConnectingNode2.elkt
46ec2d3ee84d7e6a34cc4639818c923f32bb9132a574a26553f17ecd3e327aab  repo:test/golden/inputs/tests/layered/preserve_order/longConflictingExample.elkt
6a079c8ed64b9ce9b9bc531517be6bb8cc86d759d4fe869ae291e74c9b5eb4f3  repo:test/golden/inputs/tests/layered/preserve_order/noCrossings.elkt
47ea601308b398a14a2f766a5a5906a4961964e2ebcd9cdafa6b352234e0af4d  repo:test/golden/inputs/tests/layered/preserve_order/nodeBetweenDummies.elkt
fdff34dac5a0f11d37d55c1adb2b153ed88cc6f6f0bc400262ab302c8e403b36  repo:test/golden/inputs/tests/layered/preserve_order/oneCrossing.elkt
af5c1bb6e6816779a232faabf7963073ec27c3ffa8d1a004b37858893082e8bf  repo:test/golden/inputs/tests/layered/preserve_order/sameTargetTogether.elkt
e9894ed5bad47cf33cddd18b8b87c8ca33b179e0a9e7a901033c12ad19adcecf  repo:test/golden/inputs/tests/layered/preserve_order/sameTargetTogether2.elkt
1423ea2923e8a8763cd5d33a92369af6a07ef04d85f9185ee97d1e08ac13d5f4  repo:test/golden/inputs/tests/layered/preserve_order/simpleConflictingExample.elkt
163d8b2d720cd453c48f12e7fc5715c1bea73523ddeaf6552fae438f13627a74  repo:test/golden/inputs/tests/layered/preserve_order/simpleLongEdges01.elkt
9be7c4c086ff3d4539116c99f27dc018d98040d2738c54ef893dd5099211e357  repo:test/golden/inputs/tests/layered/preserve_order/simpleLongEdges02.elkt
28c9219069dda2414d60e1b1ed77f0828f849dd6d6a8230e86aff3171520b7d7  repo:test/golden/inputs/tests/layered/preserve_order/smallExample.elkt
33e5d6d148f0bf7e02b654d1073351ee088005a75344b676552df267351d5ce3  repo:test/golden/inputs/tests/layered/preserve_order/timedAutomaton.elkt
fcde69b053e5fa8b6fa07258d3643424e6138006bfe90bf41db1936fcf0ddcfc  repo:test/golden/inputs/tests/layered/preserve_order/timedAutomatonMoreEdges.elkt
cb807106bcc45392159b3639411327ff7d42f0de23c379d8247e5d769c68e747  repo:test/golden/inputs/tickets/layered/528_nodeEdgeOverlap.elkt
3a9699d4b375f33a855e4794e6f748bc1d7b94d878edf4367bb1ee10d02d61be  repo:test/golden/inputs/tickets/layered/528_violatedNodeOrder.elkt
706fe0196b1d3a31a870f1069dc2ddc64f8ec192b7e63518a87203593b80d925  repo:test/golden/inputs/order/realworld/ptolemy/flattened/ptango_cookies_Cookies.json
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

    /** A processor stop the assembled algorithm of the row does not contain (a models row, skipped and counted). */
    static final class NotInPlan extends RuntimeException {
        NotInPlan(String message) {
            super(message);
        }
    }

    public static void main(String[] args) throws Exception {
        // ELK keeps LNodes in HashSets/HashMaps: LNode has no hashCode, so the iteration order follows the identity
        // hash and changes from run to run. AD-10 ports such collections in insertion order, so the oracle runs with
        // a constant identity hash (-XX:hashCode=2, set by the script): every key lands in one bucket and iterates in
        // insertion order.
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-order-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        if (args.length > 0 && args[0].startsWith("--")) {
            try {
                OrderSweep.main(args);
            } catch (Exception | Error e) {
                throw e;
            } catch (Throwable t) {
                throw new IllegalStateException(t);
            }
            return;
        }
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
        String text;
        try {
            text = buildAll();
            if (FILTER == null || System.getenv("ORDER_TWICE") != null) {
                String again = buildAll();
                if (!text.equals(again)) {
                    throw new IllegalStateException("two builds differ\n" + clip(text, again) + "\n" + clip(again, text));
                }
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
