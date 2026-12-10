// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayout_mixedHierarchy.elkt
// vector-cache inputs: test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveRectpacking_oneBigNode.elkt
// Generates frozen JVM reference vectors (AD-13, mission 8c alg-packing, T1, PK1, PK7) for org.eclipse.elk.alg.rectpacking: what
// RectPackingLayoutProvider.layout does at the pinned ELK commit, stop by stop. This program only CALLS ELK APIs (and reads private state
// by reflection) and records results; it embeds no ELK implementation.
// Run: tools/vectors/rectpacking-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/RectPackingVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (vector-cache.sh's vc_run, which the script uses, goes
//   through it). JDK 21's source launcher takes one file, so `java RectPackingVectors.java` no longer compiles. The helpers hold the
//   former single file, cut at its section comments and kept in its order: RectPackingVectorsRows, -Options, -Scenarios. They are ONE
//   CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (RectPackingVectorsScenarios.str) and what stays in
//   this file (RectPackingVectors.Bug). Staying here: main, elkCommit(), the model table (the script greps this file for it) and the
//   exception class Bug. A record component read from another file goes through its accessor (s.id()): the record's private field is
//   visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH "RectPackingVectors": elkFrame() stops at the
//   first stack frame whose class name does.
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
// ORIGIN: the row format, the NS1 round trip, the NS6 hex doubles, the strictNumbers sanitiser, the throws shape with the first ELK frame,
// the identity-hash guard and the 16 MiB guard are copied from tools/vectors/DiscoVectors.java (single-file launchers share no code).
//
// ===== OUTPUT CONTRACT (everything a TypeScript replay needs; no need to read the recorder body) =====
// File <outDir>/rectpacking.json (2-space top level, ONE compact JSON row per line, trailing newline, strict JSON, under 16 MiB):
//   { jdk, oracle, seed, rowCounts: { full, stops, throws, sort }, optionCoverage, stopCoverage, rows: [row...] }
//   row = { id, group, input, expected }, ids unique and stable: "<group>/<shape>/<factor>" (throws: "throws/<name>", sort: "sort/L<len>/v<k>").
//   group in full | stops | throws | sort.
//   input (full, stops, throws) = the PREPARED graph (algorithm option, factor applied) exported by ElkGraphJson.forGraph(root)
//     .omitLayout(false).omitZeroDimension(false).omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false) under system
//     properties org.eclipse.elk.graph.json.exportSeed=1 and org.eclipse.elk.graph.util.identifierSeed=1, EMBEDDED as a JSON object. A bare
//     Infinity/-Infinity/NaN token of the exporter becomes the string "Infinity"/"-Infinity"/"NaN". Every node, port and label has a unique
//     id. The graphs have no edges. The root and every node that has children carry elk.algorithm = org.eclipse.elk.rectpacking (the corpus
//     rows keep the model's own options).
//   How a row is run (a replay does the same): ElkGraphJson.forGraph(input).toElk(), then new RecursiveGraphLayoutEngine().layout(root,
//     monitor) with RectPackingMetaDataProvider + RectPackingOptions and LayeredMetaDataProvider + LayeredOptions registered. Rows whose
//     expected.mode is "provider" call new RectPackingLayoutProvider().layout(root, monitor) directly instead (the engine never calls a
//     provider for a graph without children; only throws/emptyGreedy uses it).
//   A scenario whose outcome decides its group (auto: the random rows, the edge rows and the corpus rows) is recorded under the group the
//     JVM produced: a run that throws is a throws row named "throws/<shape>" (no factor suffix) and gets no stops row.
//
// Numbers: every double is 16 lowercase hex digits, Long.toHexString(Double.doubleToLongBits(d)) zero-padded; a NaN anywhere fails the
//   recording (+Infinity is 7ff0000000000000). Integers are JSON numbers. Ids are strings as exported. Points are [hexX, hexY].
//
// ELK DUMP (the state of one layout node's subtree; group full "expected" body and the "final" of a stops row):
//   graph  = { id, x, y, w, h }                      the layout node
//   nodes  = [ { id, x, y, w, h } ]                  ALL descendants in traversal order: each node, its labels, its ports (each followed by
//                                                    its labels), then its children recursively (labels and ports of the top node come first
//                                                    in their own lists); the order of the direct children is the order of the node list
//                                                    (reorderers change it)
//   ports, labels = [ { id, x, y, w, h } ]
//   extras = [ { id, currentPosition, priority } ]   for every descendant node on which RectPackingOptions.CURRENT_POSITION or
//                                                    CoreOptions.PRIORITY is set (hasProperty): int or null
//   group full: expected = { layoutNode: "root", mode, graph, nodes, ports, labels, extras } for the whole root after the run.
//   group throws: expected = { layoutNode, mode, throws: { class, message, frame } } class and message of the ROOT CAUSE; message =
//     getMessage() or null (a JDK helpful NullPointerException message is JVM text: compare class and frame); frame = the innermost
//     org.eclipse.elk frame "File.java:line". The stops path must throw the same (the recorder checks it).
//
// group stops: expected = { layoutNode, mode, graphs: [ { graph, processors, stops: [ stop... ] } ], flags, final }
//   One entry of graphs per graph on which RectPackingLayoutProvider ran its processor loop, in the order the loops started (bottom-up for
//   a hierarchy: the leaf layout nodes first, the root last). A graph that ran the BoxLayoutProvider fallback (tryBox with no stackable
//   triple) or has no children has NO entry (children then carry "priority" in the final dump's extras). processors = the simple class
//   names of the assembled processors in the order they ran. The stops are taken at the provider's own logGraph points (the recorder's
//   progress monitor has logging enabled; the dump is taken live, before ELK would copy the graph):
//     stop = { stop, state }   stop names, in this order, each present when it exists:
//       "begin"                           before the first processor (after the first NodeMicroLayout and the stackable check)
//       "after:NodeSizeReorderer"         (orderBySize)               children sorted by height descending (ECollections.sort)
//       "after:InteractiveNodeReorderer"  (interactive)               children re-ordered, CURRENT_POSITION set on every child
//       "after:MinSizePreProcessor"       always                      MIN_WIDTH, MIN_HEIGHT set
//       "after:GreedyWidthApproximator"   (strategy GREEDY)           positions from AreaApproximation, TARGET_WIDTH set, plus state.drawing
//       "after:TargetWidthWidthApproximator" (strategy TARGET_WIDTH)  TARGET_WIDTH set from the option
//       "after:MinSizePostProcessor"      always                      TARGET_WIDTH = max(TARGET_WIDTH, MIN_WIDTH) (it runs BEFORE p2)
//       "after:Compactor" | "after:SimplePlacement" | "after:NoPlacement"   p2: positions, ADDITIONAL_HEIGHT, DRAWING_*, ROWS (Compactor,
//                                         SimplePlacement), MIN/MAX_ROW_INCREASE/DECREASE (Compactor)
//       "after:EqualWhitespaceEliminator" | "after:ToAspectratioNodeExpander"   p3 (whiteSpaceElimination.strategy not NONE): expanded
//                                         nodes (ElkUtil.translate of their content), DRAWING_WIDTH/HEIGHT, ADDITIONAL_HEIGHT
//       "end"                             the provider's "Output" point: after content alignment, padding shift, graph resize and the
//                                         second NodeMicroLayout (node bounds, graph size, padding)
//   state = ELK DUMP fields (graph, nodes, ports, labels, extras) of the graph plus
//     props   = { additionalHeight, drawingHeight, drawingWidth, minHeight, minWidth, targetWidth, minRowIncrease, maxRowIncrease,
//                 minRowDecrease, maxRowDecrease }  InternalProperties as hex or null when not set (hasProperty)
//     padding = [t, r, b, l] hex: the explicit padding property the provider stored at its start, or null
//     rows    = null when InternalProperties.ROWS is not set, else the RectRow object graph of the property:
//         { listSize, rows: [ row ], blocks: [ block ], stacks: [ stack ] }
//         rows[0..listSize) is the ROWS list in order; further entries are rows only reachable as a block's parentRow (removed from the
//         list by the compaction). blocks and stacks are numbered by first sight (rows in order, each row's blocks then stacks, then
//         closure over block.parentRow, block.stack, stack.blocks). Indices refer to these tables.
//         row   = { y, width, height, spacing, potentialAdditionalWidth, blocks: [block idx] (RectRow.children), stacks: [stack idx] }
//         stack = { x, y, width, height, spacing, blocks: [block idx] }
//         block = { x, y, width, height, minWidth, minHeight, smallestRectWidth, smallestRectHeight, averageHeight, maxHeight, spacing,
//                   fixed, positionFixed, parentRow: row idx, stack: stack idx | null, children: [node id] (Block.children),
//                   rows: [ { x, y, width, height, spacing, rects: [node id] } ] (Block.rows, the BlockRow list) }
//     drawing = (only after GreedyWidthApproximator) the DrawingData AreaApproximation.approxBoundingBox returned, re-computed by the
//         recorder on the live graph (the processor discards it): { dar, drawingWidth, drawingHeight, scaleMeasure, area, aspectRatio,
//         placementOption (name), nextX, nextY }; the recorder fails when the re-run moves a node.
//   flags = counts of branch evidence seen in this run (also summed into stopCoverage): "proc:<Name>", "log:<tag>" (the compaction's
//     own logGraph points, counted but not dumped), "rows>1", "stacks>1", "blocksInStack>1", "blockRows>1", "detachedRows", "box".
//   final = the ELK DUMP of the layout node after the whole run.
//   The recorder fails the row when a plain run (no logging monitor) of a fresh import gives a different final dump.
//
// group sort (PK7): expected = { order: [index...] } | { throws: { class, message } }. input = { positions: [int...] }, the DESIRED_POSITION
//   of element i (a node with identifier "i" and RectPackingOptions.DESIRED_POSITION set, in an ArrayList). order = the identifiers, as
//   indices, of the list after Collections.sort(list, comparator) with the comparator copied verbatim from
//   InteractiveNodeReorderer.java:50-71 (eclipse-elk/elk#1237: equal positions compare by model order, the later element first; the
//   model order map is filled in list order, as the processor fills it). 640 rows: lengths 1-64 times 10 position shapes
//   (v0 all equal, v1-v2 two and three values, v3 range L/2, v4 range L, v5 ascending with duplicates, v6 descending with duplicates,
//   v7 sawtooth, v8 four values, v9 zero/one) drawn from seed SEED; 330 rows have length >= 32.
//
// OPTIONS (every option of tools/melk/sources/RectPacking.melk, one factor at a time, set at every level a reader reads it; optionCoverage
//   counts rows per value and group; the recorder fails when a required value has no full row): the graph options are set on every layout
//   node ("@graph"), the node options on every child of every layout node ("@nodes"; optionCoverage keys end in @nodes). Read on the
//   graph: aspectRatio, padding, spacing.nodeNode, nodeSize.fixedGraphSize, contentAlignment, omitNodeMicroLayout, trybox, orderBySize,
//   interactive, interactiveLayout, widthApproximation.*, packing.*, whiteSpaceElimination.strategy, nodeSize.minimum/constraints/options
//   (MinSizePreProcessor, ElkUtil.resizeNode). Read on a node: desiredPosition (hasProperty), inNewRow, currentPosition (written), and
//   nodeSize.*, nodeLabels.placement, portLabels.placement (NodeMicroLayout). interactiveLayout is read by nobody in the engine
//   (InteractiveRectPackingGraphVisitor is not applied by it).
//
// SCENARIOS (seeded java.util.Random, SEED = 8301): see shapes(). Bases mix9 (labels and ports), wide14, tall12, hier (compound
//   children, labels), eq5 (equal heights: tryBox falls back to BoxLayoutProvider), stk4, single1, two2; random rows rand<k> (80 full, the
//   first 24 also stops; hier gets stops rows for 8 factors only, STOPS_ONLY); edge rows; the three native corpus models (interactiveRectpacking_*, interactiveLayout_mixedHierarchy).
//
// Round trip (NS1): for each row the recorder (1) prepares the graph, (2) exports it to `input`, (3) re-imports `input` and runs it, which
//   is the recorded `expected`, and (4) also runs a freshly prepared original and fails the row if the two outputs differ. Stability: the
//   whole row is built twice from scratch and the two serialised rows must be byte-identical. A row that does not finish within
//   ROW_TIMEOUT_SECONDS stops the recording.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2; the program refuses to run without it
//   unless RECTPACKING_UNPINNED=1 (an evidence run). Size guard: the output must stay under 16 MiB (MAX_BYTES).
//
// Models table: SHA-256 of every corpus .elkt read, "<sha256>  repo:<path>" (vendored) or "<sha256>  models:<path under ELK_MODELS_DIR>"
//   (the models repository, read only; the script exports RECTPACKING_MODELS_DIR). The script checks the table before every run.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

public class RectPackingVectors extends RectPackingVectorsScenarios {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    static final String MODELS_TABLE = """
            e10fb3d5b1ad4780a76ba6961703c2168da5f57e6c0a5d699dc325d9f15687e8  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveLayout_mixedHierarchy.elkt
            e59cf1fcbd18cc9ce948c840e7c745603f499dcc925c8a23261f7a88b512a308  repo:test/corpus/elkt-curated/examples/user-hints/interactive-constraints/interactiveRectpacking_oneBigNode.elkt
            a27fdd5dd3b0d171419dcfab7ba7b70bcfac65954b38ceecd7c5c53187980402  models:examples/user-hints/interactive-constraints/interactiveRectpacking_hierarchy.elkt
            """;

    static final class Bug extends RuntimeException {
        Bug(String m) {
            super(m);
        }
    }

    public static void main(String[] args) throws Exception {
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        setup();
        verifyModels();
        Path out = Path.of(args[0]);
        List<Row> rows = buildRows();
        rows.addAll(sortRows());
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String g : GROUPS) {
            counts.put(g, (int) rows.stream().filter(r -> r.group().equals(g)).count());
        }
        requireCoverage();
        StringBuilder sb = new StringBuilder("{\n  \"jdk\": ");
        str(sb, System.getProperty("java.version"));
        sb.append(",\n  \"oracle\": \"").append(elkCommit()).append("\",\n  \"seed\": ").append(SEED);
        sb.append(",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        sb.append("},\n  \"optionCoverage\": ").append(coverageJson()).append(",\n  \"stopCoverage\": ")
                .append(flagsJson(STOP_FLAGS)).append(",\n  \"rows\": [\n");
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            if (!ids.add(rows.get(i).id())) {
                throw new Bug("duplicate row id " + rows.get(i).id());
            }
            sb.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        sb.append("  ]\n}\n");
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length >= MAX_BYTES) {
            throw new Bug("output " + bytes.length + " bytes reaches the 16 MiB cap");
        }
        strictParse(sb.toString());
        Files.createDirectories(out);
        Files.write(out.resolve(OUTPUT), bytes);
        System.err.println("rows " + rows.size() + " " + counts + " bytes " + bytes.length);
        System.err.println("stopCoverage " + flagsJson(STOP_FLAGS));
        System.err.println("optionCoverage " + coverageJson());
        pool.shutdownNow();
    }
}
