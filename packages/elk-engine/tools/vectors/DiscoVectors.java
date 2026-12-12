// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/generated/disco-components-small.json
// Generates frozen JVM reference vectors (AD-13, mission 8b alg-force-disco, T2, FD1, FD4) for org.eclipse.elk.alg.disco: what
// DisCoLayoutProvider.layout does at the pinned ELK commit, step by step. This program only CALLS ELK APIs (and reads private state by
// reflection) and records results; it embeds no ELK implementation.
// Run: tools/vectors/disco-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/DiscoVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script goes through it, via vc_run).
//   JDK 21's source launcher takes one file, so `java DiscoVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: DiscoVectorsCore, -Stops, -Dump, -Scenarios. They are ONE CHAIN OF
//   SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's
//         textual order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (DiscoVectorsScenarios.export) and what stays in
//   this file (DiscoVectors.Bug). Staying here: main, elkCommit(), CORPUS_TABLE (the model table; the script greps this file for
//   it) and the exception class Bug. A record component read from another file goes through its accessor (rows.get(i).json()): the record's
//   private field is visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH "DiscoVectors" (elkFrame
//   keeps the first stack frame whose class name starts with it).
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
// ORIGIN: the row format, the NS1 round trip, the NS6 hex doubles, the strictNumbers sanitiser, the throws shape with the first ELK
// frame, the identity-hash guard and the 16 MiB guard are copied from tools/vectors/VertiFlexVectors.java (single-file launchers share
// no code).
//
// ===== OUTPUT CONTRACT (everything a TypeScript replay needs; no need to read the recorder body) =====
// File <outDir>/disco.json (2-space top level, ONE compact JSON row per line, trailing newline, strict JSON, under 16 MiB):
//   { jdk, oracle, seed, rowCounts: { full, stops, throws }, optionCoverage, stopCoverage, rows: [row...] }
//   row = { id, group, input, expected }, ids unique and stable: "<group>/<shape>/<factor>" (throws: "throws/<name>").
//   group in full | stops | throws. A scenario planned as full or stops whose run throws is a recorder failure.
//   input = the PREPARED graph (algorithm option, factor applied) exported by ElkGraphJson.forGraph(root).omitLayout(false)
//     .omitZeroDimension(false).omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false) under system properties
//     org.eclipse.elk.graph.json.exportSeed=1 and org.eclipse.elk.graph.util.identifierSeed=1, EMBEDDED as a JSON object. A bare
//     Infinity/-Infinity/NaN token of the exporter is replaced by the string "Infinity"/"-Infinity"/"NaN" (this ref has none). The root
//     has layoutOptions org.eclipse.elk.algorithm = org.eclipse.elk.disco. Every node, port, label and edge has a unique id; every edge
//     has exactly one section (start, bends, end; coordinates relative to the edge's containing node) unless the row is named
//     noSection*/corpus (an edge without a section: ElkGraphUtil.firstEdgeSection then creates one at (0,0)-(0,0), it does NOT throw).
//   LAYOUT NODE: the ElkNode DisCoLayoutProvider.layout receives. It is the root, except in the ext* shapes, whose root has ONE child
//     "g" (a compound node with its own ports and children) that is the layout node: parent-port edges need a layout node with a parent
//     (an edge from the ports of a parentless root throws a NullPointerException in ElkGraphComponentsProcessor, see throws). Both root
//     and g carry elk.algorithm = disco; the factor options (aspect ratio, sorts, ...) are set on the LAYOUT node only.
//   How a row is run (a replay does the same): ElkGraphJson.forGraph(input).toElk(), then new RecursiveGraphLayoutEngine().layout(root,
//     monitor) with PolyominoOptions, DisCoMetaDataProvider + DisCoOptions, ForceMetaDataProvider + ForceOptions and
//     LayeredMetaDataProvider + LayeredOptions registered (componentLayoutAlgorithm names force, layered or an unknown id).
//   Every row's expected carries "layoutNode": "<id>".
//
// Numbers: every double is 16 lowercase hex digits, Long.toHexString(Double.doubleToLongBits(d)) zero-padded; a NaN anywhere fails
//   the recording. Integers are JSON numbers. Ids are strings as exported. Points are [hexX, hexY]; boxes [x, y, w, h] in hex.
//
// ELK DUMP (the shape of every ElkGraph snapshot: group full, the applyLayout stop and the split stop's afterComponentLayout):
//   graph  = { id, x, y, w, h }                         the top node of the dump (the root for full, the layout node for the stop)
//   nodes  = [ { id, x, y, w, h } ]                     descendants in traversal order: each node, its labels, its ports (each followed
//                                                       by its labels), then its children recursively; ports and labels of the top node
//                                                       come first in their own lists
//   ports, labels = [ { id, x, y, w, h } ]
//   edges  = [ { id, sections: [ { start, end, bends: [point...] } ], junctions: null | [point...] } ]   junctions = the
//            CoreOptions.JUNCTION_POINTS value when SET
//   debug  = [ { id, polys: n|null, comps: n|null, dims: point|null } ]  nodes with DEBUG_DISCO_POLYS / DEBUG_DISCO_GRAPH set (they are
//            programmatic options of the provider, absent from the exported JSON): polys = size of the polyomino list, comps/dims = the
//            DCGraph's component count and dimensions
//   group full: expected = { layoutNode, graph, nodes, ports, labels, edges, debug } for the whole root after the engine run.
//
// group stops: expected = { layoutNode, steps: [...], stops: [ { step, ... } ... ] }, the seven steps in this order, run on the layout
//   node by driving DisCoLayoutProvider.layout step by step (provider body repeated by the recorder; private compactor methods by
//   reflection). The recorder fails the row when the stepwise run's applyLayout dump differs from a plain DisCoLayoutProvider.layout on a
//   fresh import (and, for a root layout node, from the engine's result). Sets iterate by identity hash in the JVM: every list below
//   that comes from a hash set is sorted by a stable key, and no row encodes hash order. Under -XX:hashCode=2 the oracle's order is
//   insertion order anyway; the sorting makes the rows independent of it.
//   split   = { step, componentLayoutApplied: bool, afterComponentLayout: dump|null, components: [ { first, nodes, dfsOrder } ],
//               incidence: [ { id, adjacent } ] }
//             afterComponentLayout is the ElkGraph dump of the layout node AFTER the componentLayoutAlgorithm ran (the state split sees),
//             null when no component layout ran (the input is that state). components in ElkGraphComponentsProcessor.split order (the
//             order of the first node in the node list, not a set order); first = id of the DFS start node; nodes = the component's node
//             ids in node-list order; dfsOrder = the order the recursive dfs added them (adjacency sets iterate in hash order: this is the
//             one place set order shows, kept separately as asked); incidence = per node (node-list order) its adjacent node ids in
//             node-list order (ElkGraphComponentsProcessor.incidenceMap read by reflection).
//   import  = { step, componentSpacing, inset, dimensions: null, props: { optionId: value }, components: [ { index, first, id, offset,
//               minCorner, bounds: [w, h], elements: [ element ] } ] } = the DCGraph after ElkGraphTransformer.importGraph;
//             components in DCGraph order (= split order); element = { kind, ref, shape: [point...], bounds: [x, y, w, h],
//             parentCoords: point|null, extensions: [ { dir, offset: point, width } ] }, kind in node, nodeLabel, port, portLabel, edge,
//             extEdge (the contour of an extension edge with more than two points), edgeLabel; ref = the ElkGraph id the element was made
//             from (a 2-point extension edge has no element of its own: its extension hangs on the node element); elements sorted by
//             (kind order above, bounds minX, minY, width, height, ref), extensions by (direction ordinal NORTH..WEST, offset x, y, width);
//             props = every explicitly set property of the DCGraph (copied from the layout node), sorted by option id, doubles in hex,
//             enums by name, padding/margin as [t, r, b, l] hex.
//   cellSizes = { step, componentCount, componentBounds: [[w, h]...], recommendation, cellSizeX, cellSizeY, aspectRatio, fill,
//               upperBound }: computeCellSize's result, the grid parameters after the aspect-ratio scaling, the effective aspect ratio
//             (an unset aspectRatio reads null and takes the 1.0 arm) and the fill flag.
//   polys   = { step, polys: [ poly ] } the polyominoes after createPolyominoes (before ProfileFill and before the sorts), in component
//             order; poly = { component, id, x, y, w, h, centerX, centerY, cellSizeX, cellSizeY, offset: point, cells: [rle...],
//             extensions: [ { dir, offset, width } ] } (extension offset/width are the grid triple (second, third) of
//             Polyomino.getPolyominoExtensions, sorted by (direction ordinal, second, third); dir is the Direction name; the DCExtension
//             list order is hash derived, so it is sorted). cells = one string per grid row, run-length coded: "<count><char>" pairs
//             from the left, char "_" empty, "X" blocked, "w" weakly blocked ("12_3X1_").
//   pack    = { step, order: [component...], polys: [ poly ], grid: { w, h, centerX, centerY, cells }, filledBounds: [minX, minY, w, h] }
//             after packPolyominoes: polys in packed order (after both sorts), with x, y (grid position), id (set by the compactor), and
//             the cells AFTER ProfileFill when fill is set; grid = the final main grid; filledBounds = grid.getFilledBounds().
//   applyToDCGraph = { step, dimensions: point, components: [ { index, offset: point } ], polys: [ { component, id, x, y } ],
//             debugPolys: n } the DCGraph after applyToDCGraph (components in DCGraph order; polys in packed order).
//   applyLayout = { step, ...ELK dump of the layout node after transformer.applyLayout and the provider's debug properties }.
//
// group throws: expected = { layoutNode, throws: { class, message, frame } }: the engine run threw inside ELK. class and message are those
//   of the ROOT CAUSE (a parallel stream rethrows a copy whose stack trace is the caller's; the root cause keeps the original frame);
//   message = getMessage() or null (a JDK helpful NullPointerException message is JVM text: compare class and frame); frame = the first
//   (innermost) org.eclipse.elk frame of the root cause as "File.java:line". The stepwise path must throw the same. Rows:
//   throws/rootPortEdge (an edge from a port of a parentless layout node: NullPointerException, sameHierarchyLevel's getParent() is null,
//   ElkGraphComponentsProcessor.java:108), throws/hyperedge (IllegalArgumentException "Passed edge is not 'simple'." from
//   ElkGraphUtil.getSourceNode), throws/extOutOfGridWest and throws/extOutOfGridNorth (an extension whose last cell index equals the
//   polyomino's own size: IndexOutOfBoundsException from TwoBitGrid in DCPolyomino.addExtensionsToPoly -> PlanarGrid.weaklyBlockArea;
//   the lone 90x90 component gets l = 10 exactly), throws/negativeAspect (aspectRatio -1: negative grid height,
//   NegativeArraySizeException in TwoBitGrid.reinitialize). An edge WITHOUT a section does not throw (see noSection, corpus20).
//   PlanarGrid.weaklyIntersectsArea (the packing-phase out-of-grid throw of the alg.common rows) is not reached by any disco input found:
//   about 48,000 random ext graphs (2 to 8 components, one or two extensions each, every traversal strategy, both high-level sorts,
//   aspect ratios from 0.1 to 10) never threw.
//   The extBoundary*InRange rows are the same geometry one half unit short: no throw, but the component's cells are all empty (a cell
//   strictly inside the polygon or only touching its border is not marked), so Grid.getFilledBounds returns its sentinel values and
//   applyToDCGraph runs on wrapped 32-bit arithmetic (an Int32 overflow case).
//
// OPTIONS (every value of tools/melk/sources/{Disco,Polyomino}.melk, FD2; optionCoverage counts rows per value and group):
//   spacing.componentComponent (default 20), edge.thickness (read per EDGE, default 1.0), aspectRatio (default null = unset: the
//   compactor then uses 1.0; above 1, below 1, exactly 1), padding (default 12), polyomino.fill (true, false), polyomino.lowLevelSort (BY_SIZE, BY_SIZE_AND_SHAPE),
//   polyomino.highLevelSort (both values), polyomino.traversalStrategy (all nine), componentCompaction.strategy (POLYOMINO, the only
//   value), componentCompaction.componentLayoutAlgorithm (force, layered, the full id org.eclipse.elk.layered, an unknown id).
//   Each is a factor applied alone to the base graphs multi6 and ext, plus combined rows.
//
// SCENARIOS (seeded java.util.Random, seed SEED = 8201 for the master, a seed per shape drawn from it; the whole build runs twice and
//   must agree byte for byte): see shapes(). Component geometry is preset (node x/y/size, one section per edge with bends, labels on
//   nodes, ports and edges, ports with port labels, edges attached to ports); the ext shapes add the parent-port edges (incoming = from
//   a port of the layout node to a child, outgoing = from a child to a port), extensions on all four sides, extension edges with and
//   without bend points, two edges sharing one port (extShared, extSharedInOut: the order-observable adjustedPorts site, FD4) and
//   every row keeps at most 8 extension entries. The recorder prints to stderr, per ext row, the order in which the oracle iterated
//   incomingExtensionsMapping and outgoingExtensionsMapping (HashMap over identity-hashed ElkEdge keys: insertion order under the flag).
//
// Round trip (NS1): for each row the recorder (1) prepares the graph, (2) exports it to `input`, (3) re-imports `input` and runs it, which
//   is the recorded `expected`, and (4) also runs a freshly prepared original and fails the row if the two outputs differ. Stability: the
//   whole row is built twice from scratch and the two serialised rows must be byte-identical. A row that does not finish within
//   ROW_TIMEOUT_SECONDS stops the recording.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2; the program refuses to run without it
//   unless DISCO_UNPINNED=1 (an evidence run).
// Size guard: the output must stay under 16 MiB (MAX_BYTES).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

public class DiscoVectors extends DiscoVectorsScenarios {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    static final String CORPUS_TABLE = """
            163bbecd8a3e733c5c910b8d6c1e5c463ce785ac585d20cbd6e8a8057a85a1aa  repo:test/corpus/generated/disco-components-small.json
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
        Path out = Path.of(args[0]);
        List<Row> rows = buildRows(true);
        List<Row> again = buildRows(false);
        if (rows.size() != again.size()) {
            throw new Bug("row count differs between the two builds");
        }
        for (int i = 0; i < rows.size(); i++) {
            if (!rows.get(i).json().equals(again.get(i).json())) {
                throw new Bug("row " + rows.get(i).id() + " differs between the two builds");
            }
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String g : List.of(FULL, STOPS, THROWS)) {
            counts.put(g, (int) rows.stream().filter(r -> r.group().equals(g)).count());
        }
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
        for (String note : NOTES) {
            System.err.println(note);
        }
        System.err.println("stopCoverage " + flagsJson(STOP_FLAGS));
        System.err.println("optionCoverage " + coverageJson());
        pool.shutdownNow();
    }
}
