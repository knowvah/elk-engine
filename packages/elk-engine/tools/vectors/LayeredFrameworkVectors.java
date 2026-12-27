// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/elkt-curated test/golden/inputs
// java-program shared: shared/LayeredGraphRecorder.java
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder are in
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// Generates frozen JVM reference vectors (AD-13, L3, L4) for the org.eclipse.elk.alg.layered framework: the ElkGraph ->
// LGraph import and the transfer back (ElkGraphTransformer), NodeDimensionCalculation over LGraphAdapters, and the layered
// metadata the oracle registers. The Java is the spec; this program only CALLS ELK public APIs and records results, it
// embeds no ELK implementation. Mission 7a (layered framework) replays these rows before any unit test is written.
// Run: tools/vectors/layered-framework-vectors.sh <outDir>
//      (jp_run java -cp ... LayeredFrameworkVectors.java <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredFrameworkVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script goes through it). JDK 21's source launcher
//   takes one file, so `java LayeredFrameworkVectors.java` no longer compiles. The helpers hold the former single file, cut at its
//   section comments and kept in its order: LayeredFrameworkVectorsModel, -Dump, -Sweep. They are ONE CHAIN OF SUPERCLASSES that ends
//   in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredFrameworkVectorsDump.write) and what stays
//   in this file (LayeredFrameworkVectors.MODEL_TABLE). Staying here: main, elkCommit() and the model table (the script greps this
//   file for it; the realworld/ walk of discover() must match it exactly). A record component read from another file goes through its
//   accessor (see main): the record's private field is visible only in the file that declares the record. EVERY HELPER'S NAME STARTS
//   WITH "LayeredFrameworkVectors". The script does not pin -XX:hashCode=2; the split program was proven against the ref by cmp on
//   two cold runs.
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// Output <outDir>/layered-framework.json (2-space top level, one compact JSON row per line, trailing newline):
//   { jdk, oracle, rowCounts: { transform, adapters, metadata }, rows: [row...] }
//   row = { id, group, input, options, expected } | { id, group, input, options, exception: { class, message } }
//   id are unique and stable. input = the prepared graph exported by ElkGraphJson.forGraph(root).omitLayout(false)
//   .omitZeroDimension(false).omitZeroPositions(false).omitUnknownLayoutOptions(true) (compact; the NS1 flags of
//   NodeMicroLayoutVectors) under system property org.eclipse.elk.graph.json.exportSeed=1, embedded as JSON; null for
//   metadata. options = { <sweep factor>: <level> } for sweep rows (already present in input; for readability), else {}.
//   exception.class is the simple class name. Every double of a row is 16 lowercase hex digits,
//   Long.toHexString(Double.doubleToLongBits(d)) zero-padded (raw bits, NaN canonical: issue #72); enums and ids are strings.
//   A throwing import, transfer or adapter call is a row, never a failure; nothing partial is kept.
//
// Groups, in this order (the row ids are "<group>/<model id>" or "<group>/sweep-<NNN>"):
//   transform  expected = { lgraph, elk }. The input graph is imported with new ElkGraphTransformer().importGraph(root),
//              the LGraph is dumped (lgraph, format below), then applyLayout(lgraph) transfers it back and the ELK graph
//              is exported with the flags above (elk). Models, as written: test/corpus/elkt-curated/**/*.elkt (ids
//              "<path under elkt-curated>"), test/golden/inputs/tickets/core/*.elkt ("golden-tickets/core/<name>"), and
//              the realworld ELK JSON files of test/golden/inputs ("golden-inputs/<path under test/golden/inputs>", the
//              "golden-inputs/" prefix keeps them apart from the elkt files of the same name). A model with nested nodes
//              whose root does not request INCLUDE_CHILDREN also gets a row "<id>#include-children" with the root's
//              HIERARCHY_HANDLING set to INCLUDE_CHILDREN (the only mode that imports the compound structure; the default
//              imports one level per run). A pairwise sweep ("sweep-<NNN>", seed SWEEP_SEED, AETG-style greedy cover) over
//              7 synthetic graph shapes (2-6 nodes, ports, labels, one hierarchy level, external ports, self loops) and
//              the options the importer and transferrer read (LayeredOptions.* of ElkGraphImporter and
//              ElkGraphLayoutTransferrer); label sizes of sweep graphs follow the NS4 formula below.
//   adapters   expected = { nodes: [ { path, size, margin, padding, ports: [ { path, pos, size, labels: [ { path, pos,
//              size } ] } ], labels: [ { path, pos, size } ] } ] }. The graph is imported as above, then, for every LGraph
//              (pre-order) the two layered call sequences run verbatim:
//                NodeDimensionCalculation.calculateLabelAndNodeSizes(LGraphAdapters.adapt(g, true, true,
//                    n -> n.getType() == NodeType.NORMAL))               (LabelAndNodeSizeProcessor.process)
//                NodeDimensionCalculation.getNodeMarginCalculator(LGraphAdapters.adapt(g, false))
//                    .excludeEdgeHeadTailLabels().process()               (InnermostNodeMarginCalculator.process)
//              and every node of every graph (dump order) is listed. Before the sequences every graph's layerless
//              nodes are moved, in order, into one new layer (X4): LGraphAdapter.getNodes() walks layers only.
//              Models are the same files as transform, with the
//              labels sized (NS4 formula below), plus a pairwise sweep over port alignment (default and per side), N/S
//              and E/W PORT_BORDER_OFFSET, port constraints, node size constraints and options, node size minimum,
//              padding, port and node label placement, edge head/tail/center labels.
//   metadata   one row "metadata/service": expected = the LayoutMetaDataService state (options, categories, algorithms)
//              with core, labels and layered registered, in the MetaDataVectors service format and C4 value encoding.
//
// Label sizes (NS4): in sweep graphs and in the adapters models, every label whose text is non-empty and whose width and
//   height are both 0.0 gets width = 6.5 * text.length() (UTF-16 code units), height = 13.0 (exact binary doubles); the
//   transform models are used as written. Sizing happens before the export, so input carries the sizes.
//
// LGraph dump (expected.lgraph): { graphs: [graph] }, graphs in pre-order (root first, then the nested graph of the
//   first node that has one, recursively, then the next such node). Paths are positional: "g<k>" a graph (k = its index
//   in graphs), "g0/n3" its 4th node, "g0/n3/p1" a port, "g0/e2" an edge, "g0/n3/l0" a node label, "g0/n3/p1/l0" a port
//   label, "g0/e2/l0" an edge label. Nodes of a graph are numbered layerlessNodes first, then any node found only in a
//   layer; edges are numbered per graph in the order node, port, outgoing edge (then incoming edges not seen yet).
//     graph = { path, size, padding, offset, properties, layerlessNodes: [node], layers: [[node path]], edges: [edge] }
//     node  = { path, type, pos, size, margin, padding, properties, ports: [port], labels: [label], nested: path|null }
//     port  = { path, side, pos, size, anchor, explicitAnchor, connectedToExternalNodes, margin, properties,
//               labels: [label], incoming: [edge path], outgoing: [edge path] }
//     edge  = { path, source, target, bendPoints: [[x, y]], labels: [label], properties }  (source/target: port paths)
//     label = { path, text, pos, size, properties }
//   size, pos, anchor, offset are [x, y]; margin, padding are [top, right, bottom, left]; all hex doubles.
//   properties = { <property id>: value } (every property set on the element, keys sorted). value uses the C4 encoding
//   of MetaDataVectors ({t:bool|int|string|double|enum|set|list|class|obj}, a double as Double.toString); an LGraph
//   element is { "ref": "<path>" }, an ElkGraph element { "elk": "<ELK JSON id>" } (null when unnamed), a non-empty
//   collection (or any non-List collection) of those an array of them (non-List collections sorted by their JSON), and any
//   other value the encoding cannot express { "class": "<binary class name>" }.
//
// Round trip and stability: for every row (1) the prepared graph is exported to input, (2) input is re-imported with
//   ElkGraphJson.forGraph(String).toElk() and the scenario runs on the re-imported graph: that outcome is the recorded
//   expected, (3) the scenario also runs on a freshly prepared original and the row fails if the two differ in the
//   signature (the LGraph dump with the ELK ids blanked plus an id-free geometry listing of the transferred ELK graph for
//   transform, the expected value for adapters; an exception compares class and message). The whole row is built twice
//   from scratch and the two serialisations must be byte-identical.
//
// Model integrity: the cache key covers this source and, through the "// vector-cache inputs:" line, the model files; the SHA-256
//   of every model file read is also pinned in MODEL_TABLE below (tools/vectors/layered-framework-vectors.sh checks the same lines
//   before every run, warm or cold). A missing, changed or unlisted model fails the recording by name.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

public class LayeredFrameworkVectors extends LayeredFrameworkVectorsSweep {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    // SHA-256 of every model file read, "<sha256>  repo:<path under the repo root>". Keep these lines: the shell script
    // parses them.
    static final String MODEL_TABLE = """
6582ac9f188f28848f21fbeebe41b4f91b446dcfa73829fe36fe8d9c089615c3  repo:test/corpus/elkt-curated/examples/general/spacing/labels.elkt
d9dee71cecf2f570eb1f14eda4aa06b3c27fa80548e8960c71c1d403a2a0ed79  repo:test/corpus/elkt-curated/examples/ports/portConstraints.elkt
d0614f1fa063f5dde22a64f49632a2313988715c15da2cada7d2c3aac7d205ff  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayeredLayout_circle_pseudo_positions.elkt
5d721201120ab2945b7eaa025e192e6e5ef8f606fbb23ef093ac38a8b8a9b762  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayeredLayout_separateComponents_pseudo_positions.elkt
e10fb3d5b1ad4780a76ba6961703c2168da5f57e6c0a5d699dc325d9f15687e8  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayout_mixedHierarchy.elkt
e59cf1fcbd18cc9ce948c840e7c745603f499dcc925c8a23261f7a88b512a308  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveRectpacking_oneBigNode.elkt
1115ad10f9c49251c0ef2408520997264a50677c708c4ccb9c22759ec1da4959  repo:test/corpus/elkt-curated/realworld/ptolemy/flattened/hlacerti_multidatatypes_producer.elkt
86ca9588e81c1b77cc52d5b23b26285004b692058e8f13fce3817fc13d1662d6  repo:test/corpus/elkt-curated/realworld/ptolemy/flattened/pthales_dynamic_ThalesDynamicModalModelPN.elkt
4e7f2d0509f9f48c680f2934351f2e79b576385ea3434000813bb1e6f9a3cd5a  repo:test/corpus/elkt-curated/realworld/ptolemy/hierarchical/hoc_threadedcomposite_MulticoreExecution.elkt
ebb1339dbcda3a711d35b25b6a64062ad45e4288a03b4a49b9a7d4438db9b5cf  repo:test/corpus/elkt-curated/realworld/ptolemy/hierarchical/pthales_illustrative_Illustrative.elkt
64e70688cd41ed9999fd62406bd4753b06bb75516d4b054abcff7a2565bcca14  repo:test/corpus/elkt-curated/tests/layered/comment_boxes/multiple_comments.elkt
40cd0886cd688d3f1843fe69010773ebabbadb3466c66d5060cc29519ee40127  repo:test/corpus/elkt-curated/tests/layered/compaction_oned/labels/edgeLabelAndSplines.elkt
8233fd2d987b2a50f3c0ebc7244dfde0523cbc25514b53d3e7bb88fa3c9c836c  repo:test/corpus/elkt-curated/tests/layered/compaction_oned/labels/edgeLabelSideSelection01.elkt
b8a46251666118ab7b698d8cda13f00d6ce92130518da7524a9e078b4a48d008  repo:test/corpus/elkt-curated/tests/layered/compaction_oned/nsport/south_port.elkt
744b7429099c8bd2e520d372cf50960ec6ed89363a273e7fe764bc8c687a1ae8  repo:test/corpus/elkt-curated/tests/layered/compaction_oned/selfloop/selfloop_spline.elkt
9723db23bcd61743612ecf9a6fc9efee9189a6f6e90b1701075ba52d8576f0ec  repo:test/corpus/elkt-curated/tests/layered/interactive_layout/firstLayer.elkt
5530ec8e29a2b0896b808710553be8995bf59b8a19f6ef828e541bb8b78e0e58  repo:test/corpus/elkt-curated/tests/layered/layer_constraints/01.elkt
0f392abb8a5a65c5db6f9dcc5375c078b5c74eefac5e031007fcbf034198ee29  repo:test/corpus/elkt-curated/tests/layered/port_label_placement/fixed_positions_01.elkt
9e2fc4996c51a290ea1bf387e6611005e557ca39dc1cdc7e57c92c2adc029ad0  repo:test/corpus/elkt-curated/tests/layered/port_label_placement/inside_compound_nodes_01.elkt
fcde69b053e5fa8b6fa07258d3643424e6138006bfe90bf41db1936fcf0ddcfc  repo:test/corpus/elkt-curated/tests/layered/preserve_order/timedAutomatonMoreEdges.elkt
aade476173d1f260bc0f10e2431e4e6e36965c93bd109933f8359745de161700  repo:test/corpus/elkt-curated/tests/layered/splines/hyperedges/hyperedges_1.elkt
c23b3734cbc37959dd513c9cb3a14eb4e63d890cd733fe3e11b80cbd36048b15  repo:test/corpus/elkt-curated/tests/layered/splines/sloppy_curvature.elkt
f2d38e581311ddb50e9a6c01216458810dad65da17632cc8b3cb8255af800906  repo:test/corpus/elkt-curated/tickets/core/245_surroundingPortSpace.elkt
86b826e4c23a0da3c5a9b683cf8692e1c8bdbc405996fe68ab10198ce0551f9d  repo:test/corpus/elkt-curated/tickets/core/457_boxLayouterIgnoresMinimumSize.elkt
fdf40c543b7543ce9711e3b62dfb87ac198ea223eb3a381b047e83491a6b02dd  repo:test/corpus/elkt-curated/tickets/layered/273_insideSelfLoopsWithLabels.elkt
1cde9aa9f0de00cf00918d6bcadda0dbfa3768695067a6f864062a3b20ab217a  repo:test/corpus/elkt-curated/tickets/layered/411_north_south_port_anchor_a.elkt
0168a08422602fe54d653c4dba7a39efae1ec5e0dbf3114ece2a764f35db0245  repo:test/corpus/elkt-curated/tickets/layered/476_multiLabelInHorizontalLayout.elkt
49b3e8400512a32043b9f0ecbd212f7346681b7ad00d10820d65ad5552c0c326  repo:test/corpus/elkt-curated/tickets/layered/599_unimportantPortIndex.elkt
8cc03ddf742f3fd654712eb63fbcc00435fdd5ae904891da3524c9f88c7ac778  repo:test/corpus/elkt-curated/tickets/layered/724_includeChildrenModelOrder.elkt
12730664b530411ee1fa7e064bfd8e4f91e16590ae80047ee11f8794a1d77609  repo:test/corpus/elkt-curated/tickets/layered/905_beginLabelAboveEdge.elkt
cc6fd0cd2c52fa5287330c66b5eff8a5b58e2982ca2ed2d1336b226efbeca834  repo:test/corpus/elkt-curated/tickets/layered/905_beginLableBellowEdge.elkt
83193114e73feb7aafee5bff340ec96aa7c9925244bd4d0db0861a44c7e7dc4a  repo:test/golden/inputs/realworld/ptolemy/flattened/continuous_levelcrossingdetector_LevelCrossingDetector.json
89c039382505a18941c9441f26c7f7ef654e1bccc649a413ba280ef2a942a0a5  repo:test/golden/inputs/realworld/ptolemy/flattened/ddf_randomwalk_RandomWalk.json
a047cb61956067337c91aa2d9aff3d86902817e3dcdf80a0c3c7552d31d998f1  repo:test/golden/inputs/realworld/ptolemy/flattened/de_router_Router.json
6f30f5a5f316c40eaf2536869477d40af063608a5243e63df6eb20742fbfd745  repo:test/golden/inputs/realworld/ptolemy/flattened/hlacerti_multidatatypes_producer.json
2c7d5115b347e663f35906eb3f5ecff3535405fa3c7d46373d9a33b567d4a5dc  repo:test/golden/inputs/realworld/ptolemy/flattened/pthales_dynamic_ThalesDynamicModalModelPN.json
2d1317aa12c8e43668a681b79af12002f3da3e35efd70b6e841153e7658a1381  repo:test/golden/inputs/realworld/ptolemy/hierarchical/de_compositeqm_CheckExecutionTimeConstraints.json
1cd5f7c806664cf80e1a7d1a81fe0a9b5c2d22d532367a46127f9bc19d932ca4  repo:test/golden/inputs/realworld/ptolemy/hierarchical/gt_sinewaveoptimization_SinewaveOptimization.json
55668b77428b4b4cf28704a02cf6953683b263222b6978e1602db80aacc6fde1  repo:test/golden/inputs/realworld/ptolemy/hierarchical/hoc_threadedcomposite_MulticoreExecution.json
438ef5a74dadd23bbe7faff63f012e03d99dc8f49477ca2341176b5d8de4d075  repo:test/golden/inputs/realworld/ptolemy/hierarchical/sdf_htvq_HTVQ4.json
86b826e4c23a0da3c5a9b683cf8692e1c8bdbc405996fe68ab10198ce0551f9d  repo:test/golden/inputs/tickets/core/457_boxLayouterIgnoresMinimumSize.elkt
f30fac5ebbe51ef8aef7f4624e9a64e7018df5ae89d75c88e2a32961e2a5fa77  repo:test/golden/inputs/tickets/core/475_fixedLayoutWithLongLabels.elkt
4299f2e7c6326a4f12caed4d554eeade88b33fe827ad02308ba269c0dd2d81e7  repo:test/golden/inputs/tickets/core/489_paddingAndMinSize_Large.elkt
8909ff92338b121c4aeb424942f2031705633ca8430d57d381da1e73ffae93c2  repo:test/golden/inputs/tickets/core/489_paddingAndMinSize_Small.elkt
""";

    public static void main(String[] args) throws Exception {
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(),
                new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        Path vectorsDir = Path.of(args[1]).toAbsolutePath().normalize();
        Path repo = vectorsDir.getParent().getParent();
        List<Model> models = discover(repo);
        verifyTable(repo, models);

        List<Row> rows = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put(TRANSFORM, transformRows(rows, models));
        counts.put(ADAPTERS, adaptersRows(rows, models));
        counts.put(METADATA, metadataRow(rows, svc));

        Set<String> ids = new HashSet<>();
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (!ids.add(r.id())) {
                throw new IllegalStateException("duplicate row id " + r.id());
            }
            out.append("    ").append(r.json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        out.append("  ]\n}\n");
        Files.createDirectories(Path.of(args[0]));
        Files.writeString(Path.of(args[0], OUTPUT), out, StandardCharsets.UTF_8);
        long throwing = rows.stream().filter(r -> r.threw()).count();
        System.err.println("rows " + rows.size() + " " + counts + " throwing " + throwing + " bytes " + out.length());
    }
}
