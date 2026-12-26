// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7f2 layered-labels, T1, G1, G2, G3, G5, G6, G9) for the label and comment family of
// org.eclipse.elk.alg.layered: LabelDummyInserter, LabelDummySwitcher, LabelDummyRemover, LabelSideSelector, EndLabelPreprocessor,
// EndLabelPostprocessor, LabelManagementProcessor (both arms), CommentPreprocessor, CommentNodeMarginCalculator, CommentPostprocessor,
// AlternatingLayerUnzipper, and (as whole-pipeline behaviour) InteractiveLayeredGraphVisitor, DotDebugUtil / JsonDebugUtil through
// DebugUtil. The Java is the spec; this program only CALLS ELK APIs (reflection where a member is private or protected) and records
// results; it embeds no ELK implementation. Expectations come from the oracle only.
// Run: tools/vectors/layered-labels-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredLabelsVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script and tools/oracle/labels-sweep.sh go through it).
//   JDK 21's source launcher takes one file, so `java LayeredLabelsVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: LayeredLabelsVectorsEncoding, -Inputs, -Steps, -Rows, -Scenarios,
//   -Mutants (added by #194), -Sites, -Sweep. They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredLabelsVectorsScenarios.SHRINK) and what stays
//   in this file (LayeredLabelsVectors.Bug). parseLongArg moved to LayeredLabelsVectorsEncoding, beside the MAX_BYTES initializer that
//   calls it (a call into a later helper would initialize it early). Staying here: main, elkCommit(), the model table (the script greps
//   this file for it), the exception classes, and ShrinkWidthManager, whose binary name layered-labels.json records. A record component
//   read from another file goes through its accessor (s.id()): the record's private field is visible only in the file that declares
//   the record. EVERY HELPER'S NAME STARTS WITH "LayeredLabelsVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
// Plan dump (diagnosis): layered-labels-vectors.sh --plan-dump <tools/vectors dir> <modelsDir> <path>... [-o CONSTANT=value]...
//   prints "PLAN <path> <level path> <member>,..." per hierarchy level (a directory path is expanded to its .elkt / .json files).
// Sweep (G7, T15): layered-labels-vectors.sh --sweep <modelsDir> <outDir>   (writes <outDir>/results.jsonl)
//                  layered-labels-vectors.sh --dump <case id> <modelsDir> <outDir>  (writes the canonical form of one case)
//   tools/oracle/labels-sweep.sh runs them (one process, constant identity hash). Cases over every .elkt of <modelsDir>/{tests/layered,
//   tickets/layered,examples} whose text matches label|comment (case-sensitive; a file the oracle cannot load is skipped and named on
//   stderr):  model/<model>/<variant>   <model> is the path under <modelsDir> without ".elkt"; variant is "default" (the file's own
//   options) or DIRECTION in RIGHT, LEFT, DOWN, UP set on the root; RecursiveGraphLayoutEngine over the whole model (loadAny: the loaded
//   graph has its unresolved LayoutOptionProxy values dropped, as the rows do). results.jsonl, one JSON object per case:
//     ok       { id, kind, model, target: null, variant, sha256 }   sha256 of the canonical form (UTF-8, compact, object keys sorted)
//     refused  { id, status: "refused", processor, category }       the first member of the WHOLE plan (or INCLUDE_CHILDREN /
//                                                                    COMPACTION_CONNECTED_COMPONENTS by option) in REFUSAL_CATEGORIES (G2);
//                                                                    a member outside them is printed on stderr (stop 5)
//     throws   { id, status: "throws", kind, model, target, variant, class, message }   simple class name of the exception
//     timeout  { id, status: "timeout" }                             not finished within CASE_TIMEOUT_SECONDS (20)
//   Canonical form (7f's elkDump): a tree of the laid-out ElkGraph (node id, box, labels, ports, children, contained edges: sections
//   with start, end and bend points, junction points, label boxes) where every x, y, width, height is Double.doubleToLongBits of the double
//   as 16 lowercase hex digits. The no-flag recording path above is untouched by these modes.
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// ORIGIN (B7: single-file launchers share no code): the core is copied from tools/vectors/LayeredLabelsVectors.java (7f, T1, itself
// copied from LayeredRoutingVectors.java, LayeredPlacementVectors.java and LayeredOrderVectors.java): the JSON helpers, the LGraph Dump,
// the C4 Encoder and decode, importGraph/normalise/Base/phaseDump, the step interpreter, Spec/execute/buildRow, strictNumbers/strictParse,
// the row timeout, levels(), planOfGraph/chainOf, the ELK JSON builders, PlanRecorder and runFull, the --plan-dump. The row format, the
// C4 values, the BFS guard, the re-run / build-twice / strict-parse / size checks are 7c's through 7f's (see their headers); what follows
// is what this recorder changes or adds. The 7f sites group and the pipeline cross-check are not copied; the sites group of this brief (T16) is below.
//
// Output: ONE file <outDir>/layered-labels.json (2-space top level, one compact JSON row per line, trailing newline, under 16 MiB):
//   { jdk, oracle, rowCounts: { full, models, scenarios, sites }, rows }      groups full, models, scenarios, sites
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable. input = { path, sha256 } (vendored
//   file) or { elk } (inline ELK JSON, the form every per-element option takes). Rows are built in memory in a fixed order, from lists and
//   LinkedHashMaps only, and the whole build runs twice and must agree byte for byte (the second run of the script is a cache hit).
//
// REFUSAL (G2): decided on the WHOLE plan of every level, never on a prefix, so no row is pinned. A row whose plan holds a member
//   outside the ported sets (SEVEN_B..SEVEN_F2, P1-P5) exits 1 naming the row, unless the member is in REFUSAL_CATEGORIES (7g: self loops,
//   wrapping, compaction; 7h: INCLUDE_CHILDREN, HIERARCHICAL_NODE_RESIZER): then the row is not recorded and counted per category on
//   stderr. INCLUDE_CHILDREN and COMPACTION_CONNECTED_COMPONENTS are also refused by option (refuseOptions). Anything else stops.
//
// Group full (F4), id full/<family>/<model>/<variant>: target null, steps null, prefix null, options = the FINAL option values applied
//   to the ROOT node before layout (C4 values), expected = { layout, plans } as in 7f (compact exported ELK JSON of the root after
//   new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor()); plans = { "<level path>": [member names] } captured in
//   the real run by a TestController listener). Families:
//     labels         every vendored label- or comment-bearing .elkt of tests/layered, tickets/layered and examples (the whole MODEL_TABLE
//                    of this recorder) whose whole plan is ported, default options. Variant "default".
//     label-options  a few label models x { edgeLabels.placement CENTER|HEAD|TAIL on every edge label (inline input), edgeLabelSideSelection
//                    each, centerEdgeLabelPlacementStrategy each, edgeLabels.inline x direction RIGHT|LEFT|DOWN|UP (inline input) }.
//     comments       the four comment-box models plus two inline graphs (comments on top and bottom, fixed-side ports). Variant "default".
//     unzipping      layerUnzipping.strategy ALTERNATING with each layerSplit (2, 3, 4), resetOnLongEdges true|false and
//                    minimizeEdgeLength true|false on inline graphs (node options live in the graph).
//     interactive    G5, two-run rows, see below. Variants name the graph and the direction.
//     issues         the inputs of the suites allocated to 7f2 with the options of their Java configurators (Issue445, 471, 541, 871, 905,
//                    656 partitions, 599 LabelSideSelectorTest ticket, and FX2's scenario as a full row).
//     logged         logging variants: expected additionally holds "logged" (see step op "logging").
//   INTERACTIVE ROWS (G5, family interactive): the Java protocol of J/InteractiveLayeredGraphVisitor: lay the root out with the recursive
//   engine (GENERATE_POSITION_AND_LAYER_IDS=true in options), export it ("layout1"), apply new InteractiveLayeredGraphVisitor().visit(root),
//   lay out again. expected = { layout1, layout, plans }; layout is the export after the SECOND run and plans are those of the second run.
//   LOGGED ROWS (family logged): the run uses new BasicProgressMonitor().withLogging(true); expected = { layout, plans, logged }.
//
// Group models, id models/<model>/<target or root>/<stop>/<variant> (7e's rows, stops of this brief): wherever a level's plan holds them
//   (default variant; ALTERNATING_LAYER_UNZIPPER, variant
//   "alternating", needs layerUnzipping.strategy ALTERNATING and considerModelOrder.strategy PREFER_EDGES); the models of the 59 formerly
//   pinned rows additionally get stop DIRECTION_PREPROCESSOR variants LEFT, DOWN, UP (the 57 layered-pipeline.json rows) and, for
//   partitioning-withEdgeLabels, stop P1 variants MODEL_ORDER/nodes-and-edges and MODEL_ORDER/prefer-edges (the 2 layered-phases.json
//   rows), so replays of the unpinned rows can be cross-checked against fresh oracle runs. Both label-management arms need a label
//   manager, which no vendored model can carry: they are scenarios only. A stop not in the plan skips the row (counted on stderr).
//   expected as 7e/7f (layers, layerless, hidden, edges, ports, changed, geometry, dump under ten nodes) with ONE addition in this
//   recorder: on the stops of this brief geometry also carries labels (path -> { pos }) as on the port-label stops, and a new key
//   geometry.labelSizes (label path -> [width, height] as the same hex) holding the sizes a label manager or the switcher may change.
//
// Group scenarios, id scenarios/<Class>/<name>[/<dir>...]: inline graphs (3-10 nodes) with the full step list derived from the assembled
//   plan as in 7f (importGraph, normalise, then every plan member in order up to the stop; runProcessor for an intermediate member,
//   runPhase for P1-P5; dump last), at least two graphs per processor and per direction RIGHT, LEFT, DOWN, UP.
//   NEW STEP OPS (JSON arrays like 7f's, G2/G5/G6):
//     ["labelManager", "<kind>"]  sets the label manager on the ROOT ElkNode (LabelManagementOptions.LABEL_MANAGER) BEFORE importGraph, the
//                    first step of the row; the import then copies it to the LGraph and the plan gains CENTER_LABEL_MANAGEMENT_PROCESSOR
//                    and END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR. Rows with a manager have a null target (the manager is on the root).
//                    kinds: "none"  the property is left unset (nothing is set);
//                           "shrink-width"  ILabelManager.manageLabelSize(Object label, double targetWidth): label is the ElkLabel origin
//                           (LabelManagementProcessor.java:229-231); if ((ElkLabel) label).getWidth() > targetWidth it returns
//                           new KVector(targetWidth, ((ElkLabel) label).getHeight()), otherwise null. It never mutates the label.
//     ["interactive"] a TERMINAL step (the last, after importGraph and normalise, no componentsSplit): runs
//                    new LayeredLayoutProvider().layout(<ElkNode importGraph read>, new BasicProgressMonitor()), exports the node as
//                    "layout1", applies new InteractiveLayeredGraphVisitor().visit(node), runs the provider again. expected = phaseDump of
//                    the imported (untouched) LGraph plus "layout1" and "layout" (the exports after run 1 and after run 2, with the flags of
//                    CaseRunner.export, but compact). Graphs set GENERATE_POSITION_AND_LAYER_IDS in their layoutOptions.
//     ["logging"]    a TERMINAL step like "layout": runs new LayeredLayoutProvider().layout(node, new BasicProgressMonitor().withLogging(true)).
//                    expected = phaseDump of the imported LGraph plus "layout" (export) and "logged" =
//                    { tags: [string], dot: [string], json: [string] }: every graph the monitor tree logged, depth first (a monitor's own
//                    graphs before its sub-monitors', sub-monitors in creation order), one entry per logged DOT/JSON pair: tags[i] is the
//                    tag (slotIndex + "-" + name, or a debug tag) and dot[i] / json[i] the DOT and JSON strings logged under it
//                    (DebugUtil.java:49-61). More than one graph per format occurs in every run, hence arrays; the same shape holds for
//                    expected.logged of the logged full rows. G3: the JSON property lists follow the oracle's HashMap order, which the TS
//                    compares as unordered maps.
//   ["layout"] / ["layoutCancelled"] as in 7f remain available (the terminal layout step).
//   Scenario families: LabelDummyInserter, LabelDummySwitcher, LabelDummyRemover, LabelSideSelector, EndLabelPreprocessor,
//   EndLabelPostprocessor, EndLabelSorter (FX2: scenarios/EndLabelSorter/fx2/<dir>/{sorter,end}), CommentPreprocessor,
//   CommentNodeMarginCalculator, CommentPostprocessor, AlternatingLayerUnzipper, LabelManagementProcessor (kinds above), Layout (the
//   terminal steps: Logging, Interactive, LabelManager end to end).
//
// Group sites (T16), id sites/<Class>/<name>[/<variant>]: one step row per scenario (Sc1-Sc15) and hand-off (H1-H6) of
//   plans/layered-labels/unreached.md, recorded by the same step interpreter and the same ops as the scenarios (no new op): a dump after the
//   plan member that decides the branch (siteAndLayout adds <id>/layout, the whole layout), or a terminal step (interactive, logging,
//   layout). Every node and label is sized. Rows are appended after the scenarios, so no earlier row changes. Last come the rows
//   <Class>/mutants/<n> (#194): one small graph each, from LayeredLabelsVectorsMutants.java.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 so identity-hashed collections iterate in
//   insertion order (AD-10; up to 10 entries, then HashMap treeifies); main fails without it. The seed properties are those of
//   tools/oracle/run.sh (export and identifier seed 1) so exported ids agree with refs/elk (F4).
//
// Diagnosis aids (environment, output unchanged when unset): LABELS_FILTER=<text> builds only rows whose id contains the text (no coverage
//   check, one build); LABELS_DISCOVER=1 prints refusals and oracle throws instead of stopping; LABELS_MARKERS=1 writes "ROW <id>" to stdout
//   per row; PHASE_TRACE=1 one stderr line per row; LABELS_STATS=1 prints the bytes per row family and model; LABELS_CAP_MB=<n> raises the
//   size cap for a measuring run (never for the ref).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.labels.ILabelManager;
import org.eclipse.elk.graph.ElkLabel;

public class LayeredLabelsVectors extends LayeredLabelsVectorsSweep {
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
    // script parses them (grep for 64 hex digits, two spaces, "repo:"). The table is also the list of the labels family: every
    // entry is a label- or comment-bearing .elkt whose whole plan is ported; the model path is the part after inputs/ (and labels/).
    static final String MODEL_TABLE = """
f8fe9c713f00be1b6f7c65cabd5341b4693414dd606bc1ffd523153afbea9cd7  repo:test/golden/inputs/labels/examples/general/direction.elkt
dcf59f3b598347ec2a6a6580b982f17cc9552c1161fbd434ad1c8667772ae043  repo:test/golden/inputs/labels/examples/general/mixingDirection.elkt
07fdd4696496bec64efb6e8a03acd76cdf3bc4097076d798b7289ae0110d6e48  repo:test/golden/inputs/labels/examples/general/spacing/comments.elkt
cf712a4550f6ab3d454bb521b5caf0f127ed260afd33c97c8b5332a5739f8c9f  repo:test/golden/inputs/labels/examples/general/spacing/components.elkt
d9c81eb5627e733d853f53ed642da7591e80c175155d98d04641b689ea72f48e  repo:test/golden/inputs/labels/examples/general/spacing/nodesEdges.elkt
15821b8aa540d2fa07ba56db9bbe9e28aa2b4ea317170a832cd260507ce1dbc7  repo:test/golden/inputs/labels/examples/general/spacing/padding.elkt
1447f09b61f077cbdd6393cf6e36d7a60665b12069d4e9c437198cb48f556cc4  repo:test/golden/inputs/labels/examples/general/spacing/ports.elkt
28f4f95169919d1875bac4ef452d76e4ff36537ddde286bb277fabcb941eefc1  repo:test/golden/inputs/labels/examples/general/spacing/portsSurrounding.elkt
9cfe1ca0070944c68b6563d31e74bd5781ef330b936f983830a923d829adb843  repo:test/golden/inputs/labels/examples/labels/nodeLabelPlacement.elkt
317a6c6be33e8ccfa59d55927a26c6210a10c7095bfd2cca50aef81ca80d8d99  repo:test/golden/inputs/labels/examples/labels/portLabelsMulti.elkt
2b8534deb0494b77ac2d99cb7e08f01c6ae7a14b0e16d18176f52ea3e9ca6354  repo:test/golden/inputs/labels/examples/ports/allowNonFlowPortsToSwitchSides.elkt
d9dee71cecf2f570eb1f14eda4aa06b3c27fa80548e8960c71c1d403a2a0ed79  repo:test/golden/inputs/labels/examples/ports/portConstraints.elkt
3c911c0479023c4496a7da5686a967e42d680973621fede408941d3911b768d1  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_circle.elkt
d0614f1fa063f5dde22a64f49632a2313988715c15da2cada7d2c3aac7d205ff  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_circle_pseudo_positions.elkt
4e5f8375a352c0c4dd2863538c83403c521d787e3debfa0f9a027097621381b8  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_hierarchy.elkt
66e220947672ce63502610e36669d09865fb45fb54e67133f9d122e673184c6e  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_hierarchyDirection.elkt
0914686cfcf23e2e50d9a7d6cc612093ec5683fdf0319d19ee804c4e10e87352  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_hierarchyDirection_pseudo_positions.elkt
b0dd2d2d4ba5913438c472d5d451b05494adb637c2d02f50357d2290977bcd4d  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_hierarchy_pseudo_positions.elkt
6266159658d52376c8b42bd0506c935e9bbe51aa3ff619cdea32576479f0ba2e  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_motor.elkt
1b207e359e5b156c51084bb29ce1c0803c6e6aea49641494eb1006b610385b40  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_motor_pseudo_positions.elkt
003c11bfa5a2be05090ed1d50d39da8cefa6da2a6ce514a0108024927de77472  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_nodeSizes.elkt
a7d0221f06f414329eb298983f893e4bc9d3a5744338663a89fd43cb363e66ed  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_nodeSizes_pseudo_positions.elkt
6af2a3ee0147be6eb2a77b113bf53739b23d5b5987d9329f22f1bf63da116485  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_separateComponents.elkt
5d721201120ab2945b7eaa025e192e6e5ef8f606fbb23ef093ac38a8b8a9b762  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_separateComponents_pseudo_positions.elkt
9a6716e1af594096c6a18d21a47a92d34966f6e14507bce8707b36ffe7728823  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_simpleDirectionTest.elkt
aa1518f98cea2f282cab6154e028e3ed115a87ead9b3108582022cf8d86750fc  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_simpleDirectionTest_pseudo_positions.elkt
8c0b8d563e5f4cd4050ce584d378a8a347d240ff76afd8f880a8ad02f9ccca00  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_snake.elkt
b5174b5e66ba97a895fb6ce4cd92d41fcc3792070f4e4fa5ccd7c61d69d77f74  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_snake_pseudo_positions.elkt
9149e471eaf12a8d298d581aac78770ac8b29350ed8e8997df1464cb114e20ed  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_sortingTask.elkt
916a821f5ee5637ba147774eb7c8bc7cb684ec6f29120ae01a932bc3515026d3  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayeredLayout_sortingTask_pseudo_positions.elkt
ebfd9e6577819cbce11ed31eec1b1d2f879710caf99a00fa15844ab2f4faffa3  repo:test/golden/inputs/labels/examples/user-hints/interactive-constraints/interactiveLayereredLayout_layerConstraint.elkt
4d0556abd2173b8be9f032c75eeed9927ad716ba09738988408e3e173dcfde49  repo:test/golden/inputs/labels/examples/user-hints/layered/horizontalOrder.elkt
cc2052726f7e1b8c024adf99067b921714ade4f7e8f91f68d9a2306db291809f  repo:test/golden/inputs/labels/examples/user-hints/layered/partitioning.elkt
e8cb44327a8320774c0af6e0d896eddbb08299b8d100b7271b3e613315d0c0ac  repo:test/golden/inputs/labels/examples/user-hints/layered/reverseEdge.elkt
e97df1a72665572d5ad16e5a5d869305c9fc0ff8828a45bb73b61f4a2e236199  repo:test/golden/inputs/labels/examples/user-hints/layered/verticalOrder.elkt
49c2e9f16438f35e24b2e56e4871127254afd5e483a04e24f665434d0d5ca5da  repo:test/golden/inputs/labels/examples/user-hints/model-order/modelOrderCrossingMinimization.elkt
86a021885ec483a8dc02d9e904dc0bed023c3fa2769ae6e518af4a1e9ea1c298  repo:test/golden/inputs/labels/examples/user-hints/model-order/modelOrderCycleBreaking.elkt
c700ac17fe95eacebdd0609572479ebd4cede6d584f9487fc4e7e3021658955a  repo:test/golden/inputs/labels/examples/user-hints/model-order/modelOrderNoCrossingMin.elkt
64e70688cd41ed9999fd62406bd4753b06bb75516d4b054abcff7a2565bcca14  repo:test/golden/inputs/labels/tests/layered/comment_boxes/multiple_comments.elkt
633b7ffd09ac487fdaa0ef7e4c3800a849decd4b090a5ae90d51e706128efaa5  repo:test/golden/inputs/labels/tests/layered/comment_boxes/multipler_comments.elkt
8f6b33e5303d975dbf1433b276206e7478539c2167f1c4f023ec918d8a3125e6  repo:test/golden/inputs/labels/tests/layered/comment_boxes/single_comment_01.elkt
baf8158831ca83d2a057d68ebec643a1a285607c910ba9339f43d5042aafb88d  repo:test/golden/inputs/labels/tests/layered/compaction_oned/hierarchical_ports/hports1.elkt
62829d8cdad4d7f3723998ba212c7b121234bc739fff41dcdda4da1c3dbd32f4  repo:test/golden/inputs/labels/tests/layered/connected_components/compound01.elkt
35d6a522ae9b9423f72a5c9200072ba51563e4b520f6a24b7bb3e7c3158caad5  repo:test/golden/inputs/labels/tests/layered/connected_components/compound02.elkt
4b52133344f4a678ee6bf29c27c7fd9e1725a96a0474bd07b6c90d59d45af47a  repo:test/golden/inputs/labels/tests/layered/connected_components/compound03.elkt
a9ef14dea1e007f0189561caf7bf5311d36a82197dcafd98e469d68bf4aed2b8  repo:test/golden/inputs/labels/tests/layered/connected_components/compound04.elkt
42b04dabe75d53f85988c441c18254a22ab2a32fe50fbbd726963b36cc613ebd  repo:test/golden/inputs/labels/tests/layered/connected_components/compound05.elkt
ca7130b3755aecf5b8f157c004108c94dc9d933492428174c50173715e379efc  repo:test/golden/inputs/labels/tests/layered/connected_components/compound07.elkt
4df035d742bb5b5c2a587f66fbdcb185b7b0c9f806cf87e7daeb33b941100e2f  repo:test/golden/inputs/labels/tests/layered/connected_components/flat01.elkt
4ff9fb8ffcf511fd53f0f70cdadf0a7c09472f8a591909bba6a219449d84b0b9  repo:test/golden/inputs/labels/tests/layered/cross_counting/north_multiple.elkt
9e71518f0eb60b030632f88a484c5904020e64edb4eca067baed04483324705b  repo:test/golden/inputs/labels/tests/layered/cross_counting/north_south_fixed_side.elkt
9d876ee289fa35a70d1ca6651737f65fb1883a48325a4cff29d9fa2dc6f72afe  repo:test/golden/inputs/labels/tests/layered/cross_counting/south_multiple.elkt
dac3835fded3ed5aa17aae5ebaeb53216f5dfd43a31cdb5a7bedba50279a0f05  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/edgeLabelSideSelection01.elkt
6093ecf66d1b565ae44c37ee6f163e76c44e22965fadfa808ef65013673cf3e7  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/edgeLabelSideSelection02.elkt
20dd0cc580d17c61b55c696f0ead6cbb528342db31a14915b602f94c13bc0488  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/edge__and_port_labels.elkt
46e9280b73ba48bb8cc14b79daf2271d345893fad6c5a0e12fda67711f6cb721  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/edge_label_spacing.elkt
7fcff9717bed7943d8c21a364f99c51202d566496b57358ae6cfd254dd007208  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/edge_labels.elkt
a1743d8437e563330b6cb654e31f2f70c6eb2915f2ef20fe63588ebae838fcef  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/endLabelsWithPorts.elkt
2b72a52ad05bbb61956ceac48220453e6582622092074943a6505f935cf79aad  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/headLabelMarginCalculation.elkt
4c674697b43d7335e5a38c1db2d2566ce173fbfa2b51cad183a4d353e9256295  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_down_down.elkt
20cdbc16fa92b726cc624480f2ba7ef004e75d73a74214f7f5fe6cea94aee387  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_down_up.elkt
6fa8dc2ff800197952411c94d58b25fc1f58fdfdf59602218b3addc0ab3c9e93  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_left_down.elkt
04b5d38b8c2f1c62e7b4db52a9f894537c8f6200fca5280468e085fbaf2aad3d  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_left_up.elkt
bab10c2e2a8f4728d4afb3471e1bd324b40213f245196bc0ac0af66e4c84e34d  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_right_down.elkt
b4ef039d58504a30ed534728211aee9ab9bd8e8f32bbeeb2b2d947487acf325a  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_right_up.elkt
fdac45e7dd6355e37e7232d47b183fa616a163cf2aa4348a80fad46fe6e7d346  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_up_down.elkt
c0d48153e0077d5c5f9f4794e80fbdf11befcbc97db1bd2edb02a8837df1b05b  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/labelStacking_up_up.elkt
f0226eed0650fe91cbc3d37c7e254fe27e80af73774c72225abde405c8198717  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/layerSelection_center_01.elkt
b9595956f8dc90f22d76a278bb198bf9455c109b5b2f2bcbc9a6ec3d739f2cb6  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/layerSelection_center_02.elkt
020a1d1e7197e9def1245cfebb46e11414f30cfb6810f2941930256602b4a845  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/layerSelection_median.elkt
4e3e55532ca8e05dbda43076522012c248d3af7d5d2ca70ab4e582031afa6b42  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/layerSelection_widest.elkt
89fefdf679f401ffe0a737a8f5e93be13a54ad89062ff8c8938ddc4c19b219b7  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/northSouthPorts_down_down_01.elkt
0d7b4c04e7f49488ebf6f68850cee91961b7eaf806a5f711b8da8e98a6f75e16  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/northSouthPorts_down_down_02.elkt
94cb150ae33e3384917f65715da81b997a8664f9b647ce68985ce4da63dfb638  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/northSouthPorts_right_down_01.elkt
deae78e8d6a1287da03387182ee2f8dcbfd94160dee6c8992c244ba48f82b491  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/northSouthPorts_right_down_02.elkt
ed8f9f912a4bcdbb7d31f4e5967820dee2ef145e8138ea0ec32b5f4f28f10772  repo:test/golden/inputs/labels/tests/layered/edge_label_placement/smartLabelSideSelection_right_01.elkt
54f805e91b4ba81f92a1324fc9ce2db6fe3f702380d9f9ef0aaa3faf01dd48a7  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy01.elkt
5b3ae5cf66515bf5e887fd0387d224b5cffbeebdd26e4198c22703705d661d16  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy02.elkt
e045d4a2b33f34ca6e65b8c07c98664763e5023f53d30efe01c103891bdf8917  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy03.elkt
b981886540f076bbbbaf86da9f9c1f7dd93e7dbe892e5ed83a72607df5a9a22f  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy04.elkt
1abcb51dec791f318f70eca91f726b54a24e30de31e1305e871e084d0f8655d8  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy05.elkt
e7f7eb20b38abae18a895f2a68760ab1fe2b2f18a2a176f357addd60aa649d60  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy06.elkt
c22197cc932db3474680195595d21df9f117a785a96ea35085e76786f14af0a4  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy07.elkt
45c5cfdb7e94d58c8cc421953b714673f37751704b751df92e4dab8826e7791b  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy08.elkt
9f10bac68e7a679a8f491b686eb10368c6a25bf9ea30fe6115279487a133d439  repo:test/golden/inputs/tests/layered/hierarchical_ports/hierarchy09.elkt
e01f73a626343e3bdd04bc53df7a071aff002dffa9a1d2e7d187f258f26e6c18  repo:test/golden/inputs/tests/layered/hyperedge_merging/hyperedge_labels.elkt
e83d20235f71efdb5457912ce8ce511769bffa6aeec6b55028d560939102f9b2  repo:test/golden/inputs/tests/layered/hyperedge_merging/hyperedges01.elkt
c5a03df0bd66d97aa5366a95a92190beb9ad4cca41e178c18f364ce7afa8913f  repo:test/golden/inputs/tests/layered/hyperedge_merging/inverted_ports.elkt
9edf4186fc3b8dad415ff631fe8110b24aed8989c9b1658d9971e0fd7626a1c4  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_01.elkt
16a029cc17643b42dd5e0e79e64a6fe093ce343c5bff76742a6ac9b8dbd36dde  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_02.elkt
f1880960129542711274042d8979bb3c61e5d8c998635ce3d3425bca312aee66  repo:test/golden/inputs/tests/layered/hyperedge_merging/north_south_ports_03.elkt
4248ffd82104950274cf5cedb5db9da7eea69e60f91a03a6af0efd484e1767c1  repo:test/golden/inputs/tests/layered/hyperedge_merging/unequal_src_tgt_with_labels.elkt
598450e23d19a885f2f9fe8f6942b7c44984926f7ee29fc74de471fad043ed81  repo:test/golden/inputs/labels/tests/layered/interactive_layout/noDummyNodes.elkt
48cbce0d307a22e858c91582650891816384129508a074f57d5a04a8a210937d  repo:test/golden/inputs/labels/tests/layered/inverted_ports/east_input.elkt
564d02fa9b336a2a9984d1f3831f095ad005eeee49c895394703df4d1c04c3e8  repo:test/golden/inputs/labels/tests/layered/inverted_ports/feedback_edge.elkt
57a92d1b236067be12b7b5fd7c757974daf31ff6d3e18c5f7d0dd3da023611e3  repo:test/golden/inputs/labels/tests/layered/inverted_ports/west_output.elkt
feb43466e6023d910611c106730f836998cf1d03c9caefd8c4194e42b1c9ec56  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_layer_selection/end_layers_01.elkt
04c84435e2a343d96b4dcc584eeba75bec70c590710dcbcd6c819a32401f8991  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_01.elkt
49627fd0185744e8ce2eea3ce29727f278d57507b4dadc19713ee11a8ee5f722  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_02.elkt
4cd87ba37096b3e6d50d572bbd009461ac12396836ca568553ed80a8d18d23ba  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_03.elkt
b74915a8873b14e8e4528fe1142f4aa1a95cce0489d8818dd95d554cb4968683  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_04.elkt
ded01a676328d8da57e7ee34d1bb6bfaf43ceba67d46a4f842ef1a6da6f2f756  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_05.elkt
5d09887b3ca7da218bddc447c562389048eb2c10fb2e788b5b3aca4814450cfe  repo:test/golden/inputs/labels/tests/layered/labels/edge_label_side_selection/smart_06.elkt
073de0298d95b3bb1e5af7946a57fd4bb773cfffaf10c518a8060ae22dea31c9  repo:test/golden/inputs/labels/tests/layered/labels_ordering/headLabels_multiPorts.elkt
76a10a7444359e25845f0ff16bab4ba2b2a87d19df92485e3dbe11e24aa162a2  repo:test/golden/inputs/labels/tests/layered/labels_ordering/headLabels_singlePorts.elkt
60ad84dfb868a0ae4677ce088a76b1a72a4554d70a48f3d96a4c8b06d14f64de  repo:test/golden/inputs/labels/tests/layered/labels_ordering/tailLabels_multiPorts.elkt
b7e004ffd3cfa891428e90c3f08497aa3bbb2a61bf0568d6e7dda97ff782e268  repo:test/golden/inputs/labels/tests/layered/labels_ordering/tailLabels_singlePorts.elkt
5530ec8e29a2b0896b808710553be8995bf59b8a19f6ef828e541bb8b78e0e58  repo:test/golden/inputs/tests/layered/layer_constraints/01.elkt
e57cb83df7e22f534205c946a4ad6fa973ba7d341e35f8a8194101bf78c72489  repo:test/golden/inputs/tests/layered/layer_constraints/02.elkt
dc84df689d7c3293c530ccac2753a0914577c69d885a56f7d3083d1613289934  repo:test/golden/inputs/tests/layered/layer_constraints/03.elkt
ae6137803a218ea411dbe3314704aff8c7fd67dc43a3cdeb841af6e95fed9236  repo:test/golden/inputs/labels/tests/layered/node_label_placement/inside_placement.elkt
d9ac951d8f01435f980397ccdd685fce69673765ac11388773214ac5b22770c4  repo:test/golden/inputs/labels/tests/layered/node_label_placement/inside_placement_hierarchicalNode.elkt
43fd896a94b0a3da30ea9d32e81e71209496087c2186fbc158573dae821b681a  repo:test/golden/inputs/labels/tests/layered/node_label_placement/outside_placement.elkt
c2fbf66ed01475b45ce860b897325feaf7c2a3135f94510eb05cc0fbd0565283  repo:test/golden/inputs/labels/tests/layered/node_label_placement/outside_placement_hpriority.elkt
0818a14ecbc8c1310dc3090c5a58c13ab960a91de1bda27e51345d0fdc8155a8  repo:test/golden/inputs/labels/tests/layered/node_label_placement/separate.elkt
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
ddf662ba728c4e9aa0017bb2aae4cdba2046a84b68802cc00eeb17b0ed4fcea5  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph01.elkt
9805c6874b75676ae38e8d76e2c5fbf1fdfe12c2a2b34c629839bc4771b1ae1a  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph02.elkt
86c2766063c5b462152481a7266a8eca8e8e2963d700d93df01a08f5fea21503  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph03.elkt
18e620a3933acbcdd4de80ded312576a21044ee503160fe264027f282d32b520  repo:test/golden/inputs/tests/layered/node_placement/flexible_ports/graph04.elkt
54fa39aa17eb871544d36d743ca12fa7b668064e55a5863ee29311abe427bc7b  repo:test/golden/inputs/tests/layered/north_south_ports/linear_segments_cycle.elkt
5cbfc774350c48d3d677cf643335a71cd476e37c61dc17803878ac43fb364cac  repo:test/golden/inputs/tests/layered/north_south_ports/north_multiple.elkt
515476ac0db457970fa58d4aa7ddd4d1790ed55a2dd4f892606726e47e09df56  repo:test/golden/inputs/tests/layered/north_south_ports/north_south_fixed_side.elkt
6dfa3223529f29440b83936a5ad4b2ae72fa38067d4bc4a0597be28ad835b057  repo:test/golden/inputs/tests/layered/north_south_ports/nsp1.elkt
c8d37d331cb1dcb8f30b4ef6e01f569f5eb99a0e0a24d374af94ccb0c700f201  repo:test/golden/inputs/tests/layered/north_south_ports/nsp2.elkt
23f5113c5591be8dcd4218008c7758898ecfde192d47c75e6c69a140583f29d4  repo:test/golden/inputs/tests/layered/north_south_ports/nsp3.elkt
7e665de6111a648cd04e007d17f9be7c637a2da06a0bf1204f8184e06a488daf  repo:test/golden/inputs/tests/layered/north_south_ports/south_multiple.elkt
ae0de9a9f3062b7f13441a0c0d6b1bb1051cfa90059eb193d9f33df513737827  repo:test/golden/inputs/tests/layered/partitioning/withEdgeLabels.elkt
0f392abb8a5a65c5db6f9dcc5375c078b5c74eefac5e031007fcbf034198ee29  repo:test/golden/inputs/labels/tests/layered/port_label_placement/fixed_positions_01.elkt
9e2fc4996c51a290ea1bf387e6611005e557ca39dc1cdc7e57c92c2adc029ad0  repo:test/golden/inputs/labels/tests/layered/port_label_placement/inside_compound_nodes_01.elkt
ddcb2959f22bc902a1b258f70712eb5d36ad1d18bddddaefb4690c5ee3aa1335  repo:test/golden/inputs/labels/tests/layered/port_label_placement/inside_compound_nodes_02.elkt
5abf8be58fdd6a0633a22ba4a440427106174757c0532d4a9141e8cf3e5ee0f5  repo:test/golden/inputs/labels/tests/layered/port_label_placement/inside_compound_nodes_03.elkt
9c0de1fdbf47ad5cd0f41724df02ed88ce8805f1700efc0337eb558edfa4740f  repo:test/golden/inputs/labels/tests/layered/port_label_placement/inside_outside.elkt
fc736fb4ce5edbdd10acca1898e5c98eacc3222a41ed79c1756f7816c84b490e  repo:test/golden/inputs/labels/tests/layered/port_label_placement/multilabels.elkt
010ddc5751dc585338f62b96b2fb5210a6ace578864618ceb523e9afb4e955c1  repo:test/golden/inputs/labels/tests/layered/port_label_placement/multilabels_compound.elkt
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
c718a23790a94749412feb05f3cd83b64dd1e780dfd8fe3e627d7d04d53f65bc  repo:test/golden/inputs/labels/tests/layered/transform_direction/example.elkt
75011b0691d432edc14832409eed732adc7c777451b389d66880784e76da87b9  repo:test/golden/inputs/labels/tickets/layered/082_unfortunateEdgeLabelSideSelection.elkt
8c1c6df22cd4cfb74db60c609c1666b0cbadb41a1784dfaaa7dc7eb61a4eefb5  repo:test/golden/inputs/labels/tickets/layered/167_insidePortLabelsInHierarchicalGraphs.elkt
4ee9669fa5d1d3f1a5b2574da78313226005ffabc50924f3c348338c173a4d4f  repo:test/golden/inputs/labels/tickets/layered/182_minNodeSizeForHierarchicalNodes.elkt
f1cee9f5d9198c5c424d7e93f8bd054f63999e63e7f9e63469c27faae6655d55  repo:test/golden/inputs/labels/tickets/layered/193_hierarchicalPortOverlaps.elkt
ce2112306749ed9d9b72cb49551b4ee06693c35948bf80e08779451676dd57b3  repo:test/golden/inputs/labels/tickets/layered/213_componentsCompaction.elkt
fdf40c543b7543ce9711e3b62dfb87ac198ea223eb3a381b047e83491a6b02dd  repo:test/golden/inputs/labels/tickets/layered/273_insideSelfLoopsWithLabels.elkt
6a00beb3599da834f29ed66453d895e6997ac87caa310f1fc1d1ccfc5db9cbb2  repo:test/golden/inputs/labels/tickets/layered/304_wrongMinimumNodeSize.elkt
cf4c59312c391afc2d5929241611ba0ba0369ec684c197a906445450d3cbb189  repo:test/golden/inputs/labels/tickets/layered/347_polylineOnEdgeLabels.elkt
80ad492f5bb2685853b8ca69ac7b6b314db7f9e0c36394c0807ace930b81a5cc  repo:test/golden/inputs/labels/tickets/layered/404_stackedCenterEdgeLabels.elkt
dc161227ef2a2c14aa94abfe6547a13b7d4be29d04ef3683e138eaf95fa93447  repo:test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEInside.elkt
bd512d48fbb1c79f9bdda76b9cd79f1ef4f7025a5af81c7c98ce1724d73234cf  repo:test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEOutside.elkt
a8894790a9195e42af56b9f4dc8bd09cf4038088cb575e4af9325eeeabd530f9  repo:test/golden/inputs/tickets/layered/405_differentPortLabelPositionsNSWEOutsideNextToPort.elkt
486e3cce9622bee430555861e4801d6e8ffb9164a13104d787f4ce035d630d02  repo:test/golden/inputs/tickets/layered/405_differentPortLabelPositionsTwoWestOutside.elkt
b06e4fb015bc854868f443848ae387cb14b53ebdbb2f60629261be5653ae80d3  repo:test/golden/inputs/tickets/layered/405_differentPortLabelPositionsTwoWestOutsideNextToPort.elkt
61a55f7ce1a8e69e2120f38318c2885e5514e0bc3de9a079fc91eb47537fdd14  repo:test/golden/inputs/labels/tickets/layered/405_differentPortPositionsUpDown.elkt
463533d6c814cb8cbbf81816ac5637b480fc6bf8069e1682dfa148f62309b840  repo:test/golden/inputs/labels/tickets/layered/439_bigNodeErrors.elkt
5c846956d3e42398827c3690ff6dce8c328c939b00fa5e4ff6b109c8f21857c3  repo:test/golden/inputs/labels/tickets/layered/445_feedbackEdgeTailLabel.elkt
9c58471670bab4b6619ff10d37fe87f9c8cdcf93cc2d7e93cb51193651485a3f  repo:test/golden/inputs/labels/tickets/layered/453_interactiveProblems.elkt
5c90f06132e401b74a4f42af6000c1968d8195fd2905e05feb46b9258544ff12  repo:test/golden/inputs/labels/tickets/layered/471_verticalInlineLabelAlignment.elkt
0168a08422602fe54d653c4dba7a39efae1ec5e0dbf3114ece2a764f35db0245  repo:test/golden/inputs/tickets/layered/476_multiLabelInHorizontalLayout.elkt
a5f0238797cad0bfef2555230671ed7113ab0032687945184466058cf1fb1ff5  repo:test/golden/inputs/tickets/layered/476_multiLabelInVerticalLayout.elkt
a1559dcacce84f95f6ebe73267f54c36f9986744dc503bb59f0ed3670f5b6df0  repo:test/golden/inputs/labels/tickets/layered/541_invertedComplexHeadLabels.elkt
580c38f84d6d5569e3ded712dccba0c971eabb89d5c7b4400a56cb93e3873ede  repo:test/golden/inputs/labels/tickets/layered/541_invertedSimpleHeadLabels.elkt
8b844808120cf7ac879db7b2ff357b68804ff9912519d0fed12467a7a27a820a  repo:test/golden/inputs/tickets/layered/587_polylineSplinesNPE.elkt
49b3e8400512a32043b9f0ecbd212f7346681b7ad00d10820d65ad5552c0c326  repo:test/golden/inputs/labels/tickets/layered/599_unimportantPortIndex.elkt
7a304bed892ea00b2c53365fcb87045eb8767734c0829afd5df1ce87eb93a89a  repo:test/golden/inputs/tickets/layered/603_labelOverlaps.elkt
12730664b530411ee1fa7e064bfd8e4f91e16590ae80047ee11f8794a1d77609  repo:test/golden/inputs/labels/tickets/layered/905_beginLabelAboveEdge.elkt
cc6fd0cd2c52fa5287330c66b5eff8a5b58e2982ca2ed2d1336b226efbeca834  repo:test/golden/inputs/labels/tickets/layered/905_beginLableBellowEdge.elkt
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

    /** G6: the label manager of kind "shrink-width" (see the header): shrinks a wider label to the target width and keeps its height. */
    static final class ShrinkWidthManager implements ILabelManager {
        @Override
        public KVector manageLabelSize(final Object label, final double targetWidth) {
            ElkLabel l = (ElkLabel) label;
            return l.getWidth() > targetWidth ? new KVector(targetWidth, l.getHeight()) : null;
        }
    }

    /** A processor stop the assembled algorithm of the row does not contain (a models row, skipped and counted). */
    static final class NotInPlan extends RuntimeException {
        NotInPlan(String message) {
            super(message);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && (args[0].equals("--sweep") || args[0].equals("--dump"))) {
            try {
                sweepMain(args);
            } catch (Exception | Error e) {
                throw e;
            } catch (Throwable t) {
                throw new IllegalStateException(t);
            }
            return;
        }
        if (args.length > 0 && args[0].equals("--plan-dump")) {
            planDump(args);
            return;
        }
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        setup(args[1]);
        String file;
        try {
            file = buildAll();
            if (FILTER == null) {
                String again = buildAll();
                if (!file.equals(again)) {
                    throw new IllegalStateException("two builds differ\n" + clip(file, again) + "\n" + clip(again, file));
                }
            }
        } catch (Refusal r) {
            System.err.println("refused: " + r.getMessage());
            System.exit(1);
            return;
        }
        Files.createDirectories(Path.of(args[0]));
        long bytes = file.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MAX_BYTES) {
            throw new IllegalStateException(OUTPUT + " is " + bytes + " bytes, over the 16 MiB cap");
        }
        Files.writeString(Path.of(args[0], OUTPUT), file, StandardCharsets.UTF_8);
        strictParse(Path.of(args[0], OUTPUT));
        System.err.println("strict JSON parse ok, " + OUTPUT + " bytes " + bytes);
    }
}
