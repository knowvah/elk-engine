// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs/realworld/ptolemy test/golden/inputs/tests/layered
// vector-cache inputs: test/golden/inputs/tickets/layered
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7e, T1, T13, R1-R3, R7, R12) for the org.eclipse.elk.alg.layered edge
// routing (p5edges: OrthogonalEdgeRouter, PolylineEdgeRouter, SplineEdgeRouter and their helpers, EdgeRouterFactory) and the six
// processors around it: HyperedgeDummyMerger, HierarchicalPortPositionProcessor, LayerSizeAndGraphHeightCalculator,
// LongEdgeJoiner, NorthSouthPortPostprocessor and FinalSplineBendpointsCalculator. The Java is the spec; this program only CALLS
// ELK APIs (reflection where a member is private or protected) and records results; it embeds no ELK implementation.
// Run: tools/vectors/layered-routing-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredRoutingVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script goes through it; tools/oracle/routing-sweep.sh
//   compiles the same sources together with LayeredRoutingSweep.java, a subclass of this class). JDK 21's source launcher takes one
//   file, so `java LayeredRoutingVectors.java` no longer compiles. The helpers hold the former single file, cut at its section comments
//   and kept in its order: LayeredRoutingVectorsEncoding, -Inputs, -Rows, -Scenarios, -Sites. They are ONE CHAIN OF SUPERCLASSES that
//   ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredRoutingVectorsScenarios.call) and what stays
//   in this file (LayeredRoutingVectors.Bug). parseLongArg moved to LayeredRoutingVectorsEncoding, beside the MAX_BYTES initializer that
//   calls it (a call into a later helper would initialize it early). Staying here: main, elkCommit(), the model table (the script greps
//   this file for it), and the exception classes Bug, Refusal and NotInPlan (the binary name LayeredRoutingVectors$Refusal reaches the
//   sweep's stderr). A record component read from another file goes through its accessor (s.id()): the record's private field is
//   visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH "LayeredRoutingVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// ORIGIN (B7: single-file launchers share no code): the core is copied from tools/vectors/LayeredPlacementVectors.java (7d, itself
// copied from LayeredOrderVectors.java, 7c), lines 1-1,822 of that single file (before #143) (JSON helpers, the LGraph Dump, the
// C4 Encoder and decode, importGraph/normalise/Base/phaseDump, the step interpreter, Spec/execute/buildRow,
// strictNumbers/strictParse, the row timeout, the model files and levels, pipeline()) and 1,926-2,075 (the ELK JSON builders). Not
// copied: the 7d variant and scenario builders, its sites, its sweep and the 7b seeded-position configurator (no INTERACTIVE
// pipeline row is recorded here). The row format, the C4 values, the refusal rule, the BFS guard and the re-run / build-twice /
// strict-parse / size checks are 7c's and 7d's (see their headers); what follows is what this recorder adds or changes.
//
// Output: two files in <outDir> (2-space top level, one compact JSON row per line, trailing newline, each under 16 MiB):
//   layered-routing.json        { jdk, oracle, rowCounts: { models }, rows }                         group models
//   layered-routing-steps.json  { jdk, oracle, rowCounts: { scenarios, sites, calls }, rows }       groups scenarios, sites, calls
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable across both files. steps null
//   = pipeline row, else step row. Flat levels only (C3): a nested LGraph, RANDOM_SEED 0 or an exception thrown by a step stops
//   the recording.
//
// Stops (pipeline rows; ElkLayered.prepareLayoutTest, then the plan is walked with runLayoutTestStep): "P1".."P5" = the configured
//   phase (P4: the class NodePlacementStrategy.<S>.create() returns, "P4_NODE_PLACEMENT/<S>" in the prefix; P5: the class
//   EdgeRouterFactory.factoryFor(r).create() returns, "P5_EDGE_ROUTING/<ROUTING>"), else an IntermediateProcessorStrategy member.
//   A stop the plan does not contain skips the row (counted on stderr): HYPEREDGE_DUMMY_MERGER without a hyperedge,
//   FINAL_SPLINE_BENDPOINTS_CALCULATOR under ORTHOGONAL. Allowed prefix members: the 7b ten (SEVEN_B), 7c ten (SEVEN_C), 7d five
//   (SEVEN_D), 7e six (SEVEN_E: HYPEREDGE_DUMMY_MERGER, HIERARCHICAL_PORT_POSITION_PROCESSOR, LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR,
//   LONG_EDGE_JOINER, NORTH_SOUTH_PORT_POSTPROCESSOR, FINAL_SPLINE_BENDPOINTS_CALCULATOR) and P1-P5. REFUSAL RULE (R1, amends N1):
//   any other member makes the recorder exit 1 naming the row, unless the row is a models row listed in ACCEPTED_REFUSALS
//   ("<model>/<target or root>/<first refused member>") whose member is in REFUSAL_CATEGORIES (7d's list without
//   HYPEREDGE_DUMMY_MERGER, plus for a plan reaching after P5 the 7f members HYPERNODE_PROCESSOR,
//   HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER, CONSTRAINTS_POSTPROCESSOR, COMMENT_POSTPROCESSOR, LABEL_DUMMY_REMOVER,
//   END_LABEL_POSTPROCESSOR, END_LABEL_SORTER, HIERARCHICAL_NODE_RESIZER and the 7g members SELF_LOOP_POSTPROCESSOR,
//   BREAKING_POINT_REMOVER, HORIZONTAL_COMPACTOR); the rows of that stop are not recorded. The step ops are 7c's; runProcessor
//   accepts SEVEN_B..SEVEN_E members, runPhase also "P5_EDGE_ROUTING" with an EdgeRouting name, plus ["call", "<Class>.<method>", <arg>...].
//
// expected = 7d's { layers, layerless, hidden, edges, ports, changed } (+ dump on step rows under ten nodes) plus geometry (N3, R3;
//   doubles as 16 hex digits of Double.doubleToLongBits): { nodes: { "<node path>": { pos, size, margin } }, layers: [[w, h]], ports?, labels?
//   (only for the stops LABEL_AND_NODE_SIZE_PROCESSOR and HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR or a graph with a flexible node),
//   graph: { size: [w, h], offset: [x, y] }, edges: { "<edge path>": { bendPoints: [[x, y]], junctionPoints?: [[x, y]] } } (every edge
//   of the traversal, in the order of expected.edges; junctionPoints only when LayeredOptions.JUNCTION_POINTS is set),
//   splines?: { "<start edge path>": { chain: ["<edge path>"], route: [{ box: [x, y, w, h], rank, isStraight, xDelta,
//   westOfInitialLayer, centerControlPointY }] } } } on a P5 stop whose router is SPLINES: for every edge with SPLINE_ROUTE_START
//   the SPLINE_EDGE_CHAIN and the SplineSegment fields (J/p5edges/splines/SplineSegment.java). splines.route.start (SplineSegments,
//   unencodable) is left out of "changed" and of the full dump (IGNORED_IDS, Dump.properties); splines.edgeChain stays.
//
// Rows. models/<model>/<target or root>/<stop>/<variant>: every vendored model (the 77 .elkt and 9 ptolemy models of 7d, the 29
//   vendored splines / hyperedge_merging / hierarchical_ports models, tickets 726, 341, 371) at every edge-bearing level. Stops:
//   LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR, HIERARCHICAL_PORT_POSITION_PROCESSOR, HYPEREDGE_DUMMY_MERGER (variant default); P5 and
//   NORTH_SOUTH_PORT_POSTPROCESSOR x EdgeRouting (variant = the routing name); LONG_EDGE_JOINER (ORTHOGONAL),
//   FINAL_SPLINE_BENDPOINTS_CALCULATOR (SPLINES); P4 (BRANDES_KOEPF) on the levels whose plan holds HYPEREDGE_DUMMY_MERGER (the
//   levels 7d refused). Variant families (VARIANT_MODELS only), variant = <ROUTING>-<family>: unnecessary-bendpoints (ORTHOGONAL:
//   P5, LEJ); sloppy, sloppy-0.6 (splines.mode=SLOPPY x layerSpacingFactor {default, 0.6}: P5, FSBC); sloped-edge-zone-0.0
//   (POLYLINE: P5); merge-edges (ORTHOGONAL: P5, HDM, LEJ); edge-edge-17, edge-node-14 (ORTHOGONAL, SPLINES: P5, FSBC) and
//   node-node-32 (all three: P5, FSBC for SPLINES); feedback-edges (all three: P5). Oracle limits: (1) hierarchical_ports-
//   hierarchy03..07 and 09 / Compound throw a NullPointerException in BetweenLayerEdgeTwoNodeCrossingsCounter$AdjacencyList under
//   POLYLINE and SPLINES (only the orthogonal router adds HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR): ORACLE_THROWS lists them and
//   their rows are skipped; (2) SplineEdgeRouter throws in SplineSegment.anchorY on north / south external ports without
//   NORTH_SOUTH_PORT_POSTPROCESSOR, so the spline external-port scenarios use west / east ports only.
//   scenarios/<class>/<name>: inline graphs (the ELK JSON export), steps importGraph, normalise, P1 GREEDY, P2 NETWORK_SIMPLEX,
//   P3 LAYER_SWEEP, the before-P4 and before-P5 processors in IntermediateProcessorStrategy order, P4 BRANDES_KOEPF, P5 <R>, the
//   after-P5 processors to the stop, dump. Options live in the graph's layoutOptions so ROUTING_CROSSCHECK=1 can run each as a
//   pipeline row and compare layers, ports, edges and geometry. External ports stop at HIERARCHICAL_PORT_POSITION_PROCESSOR or P5
//   (HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER is 7f).
//   sites/<Class>/<name>[/<variant>] (T13, R12): one step row per S scenario of plans/layered-edge-routing/unreached.md, chain-forced
//   where the pipeline cannot reach the branch: plan A (the orthogonal plan under the INTERACTIVE minimizer and placer, explicit
//   x / y), no SELF_LOOP_PREPROCESSOR, HYPEREDGE_DUMMY_MERGER inside a SPLINES plan, a processor on an empty Layer, the
//   compaction option without the 7g compactor. Not cross-checked against a pipeline row.
//   calls/<Class>/<name>: ["importGraph", null] then ["call", "<Class>.<method>", <arg>...] on the inline graph (classes of
//   J/p5edges/splines). Args: ["port"|"node", "<path>"], ["double", Hex], ["boolean", b], ["int", n], ["enum", "<Type>.<NAME>"]
//   (org.eclipse.elk.core.options), ["vector", Hex, Hex], ["vectors", [[Hex, Hex]]], ["rectangle", Hex top, right, bottom, left],
//   ["nubs", clamped, dim, [[Hex, Hex]]] (a new NubSpline). An instance method's first argument is the receiver; a static
//   method wins over an instance method of the same name; a void method returns its receiver. expected = { result: { type,
//   value } }: double (Hex), boolean, vector (HexPair, null for parallel lines), rectangle (HexQuad top, right, bottom, left; also
//   an ElkMargin), nubs ({ controlPoints, knotVector, dim, outerBox, firstLabelPosition? (NubsSelfLoop only) }).
//
// TRIMMING (R2, 5 MiB): the untrimmed set measured 11.4 MB, over the cap of layered-routing.json. Applied in R2's order: (1) the
//   variant families run on VARIANT_MODELS (4 models); (2) the ptolemy P5 POLYLINE / SPLINES rows and the SPLINES FSBC result of
//   ptolemy levels outside the trim set (the three smallest flattened ptolemy models plus VARIANT_MODELS) are not recorded; (3)
//   LONG_EDGE_JOINER is recorded on the trim set only. See routingRows and VARIANT_MODELS.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 so identity-hashed collections
//   iterate in insertion order (AD-10; up to 10 entries, then HashMap treeifies); main fails without it. R7:
//   HyperEdgeCycleDetector and SplineEdgeRouter.breakCycles draw from the graph's seeded java.util.Random (seed 1, whole prefix
//   replayed; a sites row may set RANDOM_SEED, never 0).
//
// Diagnosis aids (environment, output unchanged when unset): ROUTING_FILTER=<text> builds only rows whose id contains the text (no
//   coverage check, one build); ROUTING_DISCOVER=1 prints refusals instead of stopping; ROUTING_MARKERS=1 writes "ROW <id>" to
//   stdout per row; PHASE_TRACE=1 one stderr line per row; ROUTING_CROSSCHECK=1 verifies the scenario chains against the pipeline
//   (=v also prints each pipeline prefix and step list); ROUTING_STATS=1 prints the bytes per row family; ROUTING_CAP_MB=<n> raises
//   the size cap for a measuring run (never for the ref).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

public class LayeredRoutingVectors extends LayeredRoutingVectorsSites {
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
11e57b3dbb88a7968ce211b07484101530a59b6d01919f8f49e4e5fb8b5f8d5a  repo:test/golden/inputs/tests/layered/node_placement/KIPRA-1426/demo2-KIPRA-1426.elkt
ce56042d3822f6005fe5ec921640a1fa4b1d8d7551c6760e0d082327db9b217b  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes.elkt
b4885404f944a94bafd304b2ce8d6f7a7fae0ac7fe9c0bb72eebaaec010cacb3  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_leftdown.elkt
bff69695a38518f2c4a9f0d98d0e8eae9551b3d90f334bf8a1039e6d890d66e5  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_leftup.elkt
2e64f1fe32a8add72011b3cf92a2c691ee0a3235b69eb271b7c7f4e4e7230f51  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_rightdown.elkt
368d28cfaa56f70f76c74e2be36f79fdaf15393984af54f25f5079dfd3bc4b43  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_rightup.elkt
50a0abc641690538d2fbe289a858ceb50b187a0d54e66aa47a76f60d869bcf65  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_leftdown.elkt
554b32c93715698ebd6948d44d2b4d41fc7129790801941e10f58992bf884078  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_leftup.elkt
99fa3463df3fc100a4b20d444fa158d040670467c40c0d01025f105bb571caa0  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_rightdown.elkt
a3bbeb05168f5745b0f419bf790459727ecec8d3685471b450a5f57952338d03  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_rightdown_surrounded.elkt
091457ba4f7f65a99a2b5945f79a6f88357bbc78d177a717cd8aea0d95a80236  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_rightup.elkt
53f391e4e755fd906b84039e3e6233a3d897892ba075e1c522835491f6662fc2  repo:test/golden/inputs/tests/layered/node_placement/bk/classes/classes_two_samesize.elkt
f136aaa3f9cb3a6146d6aa1f842118f4f9bc4d1242f07a1b19da7d9254edfb16  repo:test/golden/inputs/tests/layered/node_placement/bk/edge_length/edge_length_space_above.elkt
193fa033e842f958d42da5eb2422c5bd62686c7ddece8762fddf563c451fbe52  repo:test/golden/inputs/tests/layered/node_placement/bk/edge_length/edge_length_space_below.elkt
c5176397e31726c0cbb6a29f708a069ed05e777da4b013aa78c84829c440e791  repo:test/golden/inputs/tests/layered/node_placement/bk/straightness/severalEdges.elkt
51a0be8090e5a84512ee6ede561d5ce876cf65298ff2ce88c7002ce1fedc03c6  repo:test/golden/inputs/tests/layered/node_placement/bk/straightness/straightEdgesLeft.elkt
d72927aed7e64d1ad121fc9f0328a6273dae3ed4bb58e0c5d8784c7c5f904db0  repo:test/golden/inputs/tests/layered/node_placement/bk/straightness/straightEdgesRight.elkt
15b6783cd840b6c6083f4c40a75677149295faf9ff11f7889922fe2fcd2a0b0a  repo:test/golden/inputs/tests/layered/node_placement/compact/unbalanced.elkt
ddf662ba728c4e9aa0017bb2aae4cdba2046a84b68802cc00eeb17b0ed4fcea5  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph01.elkt
9805c6874b75676ae38e8d76e2c5fbf1fdfe12c2a2b34c629839bc4771b1ae1a  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph02.elkt
86c2766063c5b462152481a7266a8eca8e8e2963d700d93df01a08f5fea21503  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph03.elkt
18e620a3933acbcdd4de80ded312576a21044ee503160fe264027f282d32b520  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph04.elkt
aade476173d1f260bc0f10e2431e4e6e36965c93bd109933f8359745de161700  repo:test/golden/inputs/tests/layered/splines/hyperedges/hyperedges_1.elkt
bf0f9655c77c6ca7e4672130cc39c2e7350120087f76e45683785458ebcbbb2b  repo:test/golden/inputs/tests/layered/splines/hyperedges/hyperedges_2.elkt
19e14f74debbe22f136598ba19b17bd479190aedcfdb497ee6413f20e3176b06  repo:test/golden/inputs/tests/layered/splines/north_south_ports_1.elkt
d8f2babf9c9817671be41c07ced82c630799743d8aba4af7785c7a025ce2402b  repo:test/golden/inputs/tests/layered/splines/north_south_ports_2.elkt
6739421b92db33516e0685119959cbc27d49c5b7f99c23abe7cf257fe69e1a97  repo:test/golden/inputs/tests/layered/splines/north_south_ports_3.elkt
c23b3734cbc37959dd513c9cb3a14eb4e63d890cd733fe3e11b80cbd36048b15  repo:test/golden/inputs/tests/layered/splines/sloppy_curvature.elkt
9efe73ba64f952ac9ff337f92f6ec12b0e0890971c0ac5bf15b79c8a691dc825  repo:test/golden/inputs/tests/layered/splines/sloppy_overlaps_1.elkt
cbee772a79738d47f1dff2e61debb90f815f498eeca81cf63e612656316553ff  repo:test/golden/inputs/tests/layered/splines/sloppy_overlaps_2.elkt
957c3893836c304c2d445d03059ba568e883c2a13dafacf8a69f166d4210070d  repo:test/golden/inputs/tests/layered/splines/sloppy_overlaps_3.elkt
b67edd77f88df7a59f20389366571cc00ad0b23412c580ee5da769bfd4b49880  repo:test/golden/inputs/tests/layered/splines/three_edges_inverted_ports.elkt
1ff2732de9c49769ffc0573db73e043e2d6c6c793516d56416f951df4d2853c7  repo:test/golden/inputs/tests/layered/splines/three_edges_inverted_ports_2.elkt
421d2368842e982f4880db09816e89bc3eda2beb532b036ce023f6002134d5f3  repo:test/golden/inputs/tests/layered/splines/three_nodes_two_edges.elkt
e01f73a626343e3bdd04bc53df7a071aff002dffa9a1d2e7d187f258f26e6c18  repo:test/golden/inputs/tests/layered/hyperedge_merging/hyperedge_labels.elkt
e83d20235f71efdb5457912ce8ce511769bffa6aeec6b55028d560939102f9b2  repo:test/golden/inputs/tests/layered/hyperedge_merging/hyperedges01.elkt
c5a03df0bd66d97aa5366a95a92190beb9ad4cca41e178c18f364ce7afa8913f  repo:test/golden/inputs/tests/layered/hyperedge_merging/inverted_ports.elkt
9edf4186fc3b8dad415ff631fe8110b24aed8989c9b1658d9971e0fd7626a1c4  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_01.elkt
16a029cc17643b42dd5e0e79e64a6fe093ce343c5bff76742a6ac9b8dbd36dde  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_02.elkt
f1880960129542711274042d8979bb3c61e5d8c998635ce3d3425bca312aee66  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_03.elkt
c8e464721526830bd48744a2b33c6ad9492dd16ee1991428152592607caa97fd  repo:test/golden/inputs/tests/layered/hyperedge_merging/unequal_src_tgt.elkt
4248ffd82104950274cf5cedb5db9da7eea69e60f91a03a6af0efd484e1767c1  repo:test/golden/inputs/tests/layered/hyperedge_merging/unequal_src_tgt_with_labels.elkt
54f805e91b4ba81f92a1324fc9ce2db6fe3f702380d9f9ef0aaa3faf01dd48a7  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy01.elkt
5b3ae5cf66515bf5e887fd0387d224b5cffbeebdd26e4198c22703705d661d16  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy02.elkt
e045d4a2b33f34ca6e65b8c07c98664763e5023f53d30efe01c103891bdf8917  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy03.elkt
b981886540f076bbbbaf86da9f9c1f7dd93e7dbe892e5ed83a72607df5a9a22f  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy04.elkt
1abcb51dec791f318f70eca91f726b54a24e30de31e1305e871e084d0f8655d8  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy05.elkt
e7f7eb20b38abae18a895f2a68760ab1fe2b2f18a2a176f357addd60aa649d60  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy06.elkt
c22197cc932db3474680195595d21df9f117a785a96ea35085e76786f14af0a4  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy07.elkt
45c5cfdb7e94d58c8cc421953b714673f37751704b751df92e4dab8826e7791b  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy08.elkt
9f10bac68e7a679a8f491b686eb10368c6a25bf9ea30fe6115279487a133d439  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy09.elkt
a292b6dc5bef896d5bd99c5032ba0abf5404bccd1d42557283ee6b9c4a375a8d  repo:test/golden/inputs/tickets/layered/726_edgesMissingBendPoints.elkt
b6ced8d3f6be2d7f744b6d3496d6c76167ba6ba91b2d7ab9992e5bbc160db031  repo:test/golden/inputs/tickets/layered/341_polylineUnnecessaryBendpoints.elkt
3747d468648de232fdab359c91e3a43270cc3ca51a380707b3069c8559174b4b  repo:test/golden/inputs/tickets/layered/371_strangeSplineSpacing.elkt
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
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        // ELK keeps LNodes in HashSets/HashMaps: LNode has no hashCode, so the iteration order follows the identity
        // hash and changes from run to run. AD-10 ports such collections in insertion order, so the oracle runs with
        // a constant identity hash (-XX:hashCode=2, set by the script): every key lands in one bucket and iterates in
        // insertion order.
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-routing-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
        Map<String, String> files;
        try {
            files = buildAll();
            if (FILTER == null) {
                Map<String, String> again = buildAll();
                if (!files.equals(again)) {
                    for (String name : files.keySet()) {
                        if (!files.get(name).equals(again.get(name))) {
                            throw new IllegalStateException("two builds differ in " + name + "\n" + clip(files.get(name), again.get(name))
                                    + "\n" + clip(again.get(name), files.get(name)));
                        }
                    }
                }
            }
        } catch (Refusal r) {
            System.err.println("refused: " + r.getMessage());
            System.exit(1);
            return;
        }
        Files.createDirectories(Path.of(args[0]));
        for (Map.Entry<String, String> f : files.entrySet()) {
            long bytes = f.getValue().getBytes(StandardCharsets.UTF_8).length;
            if (bytes > MAX_BYTES) {
                throw new IllegalStateException(f.getKey() + " is " + bytes + " bytes, over the 16 MiB cap");
            }
            Files.writeString(Path.of(args[0], f.getKey()), f.getValue(), StandardCharsets.UTF_8);
            strictParse(Path.of(args[0], f.getKey()));
            System.err.println("strict JSON parse ok, " + f.getKey() + " bytes " + bytes);
        }
    }
}
