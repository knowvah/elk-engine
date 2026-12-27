// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs/realworld/ptolemy test/golden/inputs/tests/layered
// vector-cache inputs: test/golden/inputs/tickets/layered
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7d, T1, N1-N3) for the org.eclipse.elk.alg.layered node
// placement (p4nodes: SimpleNodePlacer, InteractiveNodePlacer, LinearSegmentsNodePlacer, NetworkSimplexPlacer;
// p4nodes.bk: BKNodePlacer and its helpers) and the five processors a P4 stop needs: InnermostNodeMarginCalculator,
// LabelAndNodeSizeProcessor, InLayerConstraintProcessor, HierarchicalPortDummySizeProcessor and NodePlacementRepeater.
// The Java is the spec; this program only CALLS ELK APIs (reflection where a member is private) and records results;
// it embeds no ELK implementation.
// Run: tools/vectors/layered-placement-vectors.sh <outDir>
//      (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredPlacementVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script and tools/oracle/placement-sweep.sh go through it).
//   JDK 21's source launcher takes one file, so `java LayeredPlacementVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: LayeredPlacementVectorsEncoding, -Inputs, -Steps, -Rows, -Scenarios, -Sweep.
//   They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredPlacementVectorsSweep.FILTER) and what stays
//   in this file (LayeredPlacementVectors.Bug). parseLongArg moved to LayeredPlacementVectorsEncoding, beside the MAX_BYTES initializer
//   that calls it (a call into a later helper would initialize it early). Staying here: main, elkCommit(), the model table (the script
//   greps this file for it), and the exception classes Bug, Refusal and NotInPlan. A record component read from another file goes
//   through its accessor (s.id()): the record's private field is visible only in the file that declares the record. EVERY HELPER'S NAME
//   STARTS WITH "LayeredPlacementVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// ORIGIN (B7: single-file launchers cannot share code): the core of this recorder is copied from
// tools/vectors/LayeredOrderVectors.java (mission 7c, which was itself copied from LayeredPhaseVectors.java and
// LayeredSiteVectors.java), its pre-#143 lines 1-1,926: the JSON helpers (Raw, json, write, hex, str), the LGraph Dump
// class, the C4 Encoder and decode, importGraph/normalise/Base/phaseDump, the step interpreter, the row machinery
// (Spec, execute, buildRow), strictNumbers and strictParse, the row timeout, the model file and level machinery, the
// 7b seeded-position configurator and the ELK JSON builders up to gj. The 7c scenario builders and its sweep mode are
// not copied (the sweep of this mission is N10, a later task). The row format, the positional paths, the C4 values,
// the refusal rule, the BFS guard and the re-run / build-twice / strict-parse / 5 MB checks are 7c's and are described
// in the header of LayeredOrderVectors.java; what follows is what this recorder adds or changes.
//
// Output <outDir>/layered-placement.json (2-space top level, one compact JSON row per line, trailing newline):
//   { jdk, oracle, rowCounts: { models, scenarios, sites }, rows: [row...] }
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable; groups in order
//   models, scenarios, sites. steps null = pipeline row, else step row. Flat levels only (C3): a nested LGraph, a row
//   with RANDOM_SEED 0 or an exception thrown by a step stops the recording.
//
// Stops (pipeline rows; ElkLayered.prepareLayoutTest, then the plan is walked with runLayoutTestStep):
//   "P1" / "P2" / "P3" / "P4" = the configured phase (for P4 the class NodePlacementStrategy.<S>.create() returns, named
//   "P4_NODE_PLACEMENT/<S>" in the prefix), else an IntermediateProcessorStrategy member. A stop the assembled plan does
//   not contain skips the row (counted on stderr): e.g. HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR without external ports,
//   NODE_PLACEMENT_REPEATER without GraphConfigurator.java:335-338 (a node has a flexibility and the graph HAS the
//   recomputeNodePlacement property, an IProperty<NodePlacementStrategy>, NodePlacementRepeater.java:46).
// Allowed prefix members: the 7b ten (SEVEN_B), the 7c ten (SEVEN_C), the 7d five (SEVEN_D: INNERMOST_NODE_MARGIN_CALCULATOR,
//   LABEL_AND_NODE_SIZE_PROCESSOR, IN_LAYER_CONSTRAINT_PROCESSOR, HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR,
//   NODE_PLACEMENT_REPEATER) and the P1-P4 phases. REFUSAL RULE (N1, amends C2): any other member makes the recorder
//   exit 1 naming the row, unless the row is a models row listed in ACCEPTED_REFUSALS ("<model>/<target or root>/<first
//   refused member>") whose member is one of REFUSAL_CATEGORIES (7c's five before-P3 members and the N1 list: labels,
//   COMMENT_NODE_MARGIN_CALCULATOR, ALTERNATING_LAYER_UNZIPPER (7f), HYPEREDGE_DUMMY_MERGER (7e), SELF_LOOP_PORT_RESTORER,
//   SELF_LOOP_ROUTER, SINGLE_EDGE_GRAPH_WRAPPER, BREAKING_POINT_PROCESSOR (7g)); the rows of that level are not recorded.
//   The step ops are 7c's; runProcessor accepts SEVEN_B, SEVEN_C and SEVEN_D members and runPhase also
//   "P4_NODE_PLACEMENT" with a NodePlacementStrategy.
//
// expected = 7c's order expected { layers, layerless, hidden, edges, ports, changed } (+ dump on step rows under ten
//   nodes, FULL_DUMP_BELOW) plus
//   geometry: { nodes: { "<node path>": { pos: [x, y], size: [w, h], margin: [top, right, bottom, left] } },
//               layers: [[w, h]], ports?: { "<port path>": { pos: [x, y] } }, labels?: { "<label path>": { pos: [x, y] } } }
//   all doubles as 16 hex digits of Double.doubleToLongBits. nodes = every node of the traversal (layered or layerless, hidden
//   baseline nodes last); layers = Layer.getSize() of the root LGraph's layers in layer order. ports and labels (N3
//   presence rule) are PRESENT only when the stop is LABEL_AND_NODE_SIZE_PROCESSOR or
//   HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR, or the imported graph holds a node with NodeFlexibility.getNodeFlexibility(n)
//   != NONE (NodeFlexibility.java:84); otherwise the keys are ABSENT, not empty. The stop of a step row is its last
//   runProcessor member, else its last runPhase; "holds a flexible node" is sticky over the steps (evaluated after the
//   import and after every step, so NodePlacementRepeater resetting the options does not hide it). Ports are every port
//   of the traversal (same order as expected.ports), labels the baseline LLabels (by path).
//
// Rows. models/<model>/<target or root>/<stop>/<variant>: every vendored model at every edge-bearing hierarchy level.
//   P4 x NodePlacementStrategy {SIMPLE, INTERACTIVE, LINEAR_SEGMENTS, BRANDES_KOEPF, NETWORK_SIMPLEX} at default options
//   (variant = the strategy name); the processor stops INNERMOST_NODE_MARGIN_CALCULATOR, LABEL_AND_NODE_SIZE_PROCESSOR,
//   IN_LAYER_CONSTRAINT_PROCESSOR, HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR (variant default); on the variant set (N2:
//   the three smallest flattened ptolemy models and every vendored .elkt; TRIMMED here, see below) also P4 with
//   bk.edgeStraightening {NONE, IMPROVE_STRAIGHTNESS} x bk.fixedAlignment {NONE, LEFTUP, LEFTDOWN,
//   RIGHTUP, RIGHTDOWN, BALANCED} (variant bk-<straightening>-<alignment>), favorStraightEdges = false for
//   BRANDES_KOEPF and NETWORK_SIMPLEX (the default is true: the router is ORTHOGONAL, GraphConfigurator.java:124-128),
//   linearSegments.deflectionDampening = 0.7 (default 0.3) for LINEAR_SEGMENTS, and networkSimplex.nodeFlexibility.default
//   {PORT_POSITION, NODE_SIZE_WHERE_SPACE_PERMITS, NODE_SIZE} (variant flex-<value>) each with
//   recomputeNodePlacement = NETWORK_SIMPLEX (flex-<value>-recompute; stops P4 and NODE_PLACEMENT_REPEATER).
//   TRIMMING (N3, 5 MB). The mandated rows (the five strategies and the processor stops on every level of the 77 .elkt
//   and 9 ptolemy models, ~3.5 MB, plus the scenarios, ~1.15 MB) leave ~0.5 MB; the variant families of the whole
//   variant set measured ~12 MB (BK matrix 4.3, flexibility 3.7, favorStraightEdges 0.7, deflection 0.4, per family
//   over the .elkt models too). The variant set is therefore the three ptolemy models plus VARIANT_EXTRA (two
//   flexible_ports models and one bk/classes model), all families kept on them; no other .elkt model has variant rows.
//   T11 (the site rows needed the headroom) restricted the BK matrix to BK_MATRIX_MODELS (ptolemy-producer and the bk/classes
//   model): the two flexible_ports models keep every other family but have no bk-<straightening>-<alignment> rows.
//   The scenarios group carries the full matrices (bk-matrix, flexibility, repeater) on small graphs.
//   INTERACTIVE rows take the model with the seeded node positions of the 7b / 7c configurator (every node of the
//   hierarchy, x or y 0 becomes java.util.Random(0).nextInt(10000), breadth-first; BasicNodePlacementTest has no
//   position configurator, its two INTERACTIVE_* constants are unused).
//   scenarios/<class>/<name>: inline graphs (the ELK JSON export, as in 7c), steps importGraph, normalise, P1 GREEDY,
//   P2 NETWORK_SIMPLEX, P3 LAYER_SWEEP, the before-P4 processors a pipeline runs in IntermediateProcessorStrategy order
//   (IntermediateProcessorStrategy.java:94-132), then runPhase P4_NODE_PLACEMENT <S> or runProcessor <X>, and a dump.
//   Scenario options live in the graph's layoutOptions (no setProperty step), so that PLACEMENT_CROSSCHECK=1 can run the
//   same graph as a pipeline row and compare layers, ports, edges and geometry with the step row (a scenario whose
//   chain is not the plan's is a recorder bug).
//   sites/<class>/<name>[/<variant>]: one step row per S scenario of plans/layered-node-placement/unreached.md (N11, T11),
//   built like the scenarios (siteScenarios). The chain of a site row may omit processors on purpose (documented at
//   siteScenarios): S1 omits HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR and TWO_SIDED_GREEDY_SWITCH (flag x), the P3 INTERACTIVE
//   rows omit the greedy switch the pipeline omits; PLACEMENT_CROSSCHECK=1 therefore only holds for the other site rows.
//
// Identity hashes: as in 7c, the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 so identity-
//   hashed collections iterate in insertion order (AD-10; up to 10 entries, then HashMap treeifies); main fails when
//   the flag is missing. AUDIT of the 7d classes (N7): BKCompactor.sinkNodes (a HashMap<LNode, ClassNode>) is
//   iterated at BKCompactor.java:341 and :378; both loops are order independent (the first seeds a longest-path queue
//   whose min/max fix point does not depend on the order, the second assigns one slot per node). BKNodePlacer.markedEdges,
//   ThresholdStrategy.blockFinished, NetworkSimplexPlacer.portMap and flexibleWhereSpacePermitsEdges are membership-only;
//   BKNodePlacer.getBlocks / getClasses use LinkedHashMap / LinkedHashSet. The 7b BFS guard stays for P1 BFS_NODE_ORDER,
//   which no recorded row uses.
//
// Diagnosis aids (environment, output unchanged when unset): PLACEMENT_FILTER=<text> builds only rows whose id contains
//   the text (no coverage check, one build); PLACEMENT_DISCOVER=1 prints refusals instead of stopping;
//   PLACEMENT_MARKERS=1 writes a "ROW <id>" line to stdout per row; PHASE_TRACE=1 one stderr line per row;
//   PLACEMENT_CROSSCHECK=1 verifies the scenario chains against the pipeline (see scenarios above); PLACEMENT_STATS=1
//   prints the bytes per row family; PLACEMENT_CAP_MB=<n> raises the size cap for a measuring run (never for the ref).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;


public class LayeredPlacementVectors extends LayeredPlacementVectorsSweep {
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
                    + "(tools/vectors/layered-placement-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        if (args.length > 0 && args[0].startsWith("--")) {
            try {
                PlacementSweep.main(args);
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
            if (FILTER == null) {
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
