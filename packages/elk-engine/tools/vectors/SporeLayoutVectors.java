// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/generated/sporeCompaction-graph-small.json
// vector-cache inputs: test/corpus/generated/sporeOverlap-graph-small.json
// Generates frozen JVM reference vectors (AD-13, mission 8c alg-packing, T2, PK1, PK4, PK5, PK6) for org.eclipse.elk.alg.spore: what
// OverlapRemovalLayoutProvider (sporeOverlap) and ShrinkTreeLayoutProvider (sporeCompaction) do at the pinned ELK commit, stop by stop.
// This program only CALLS ELK APIs (and reads private state by reflection) and records results; it embeds no ELK implementation.
// Run: tools/vectors/spore-layout-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/SporeLayoutVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (spore-layout-vectors.sh goes through it by vc_run).
//   JDK 21's source launcher takes one file, so `java SporeLayoutVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: SporeLayoutVectorsBase, -Steps, -Hash, -Scenarios. They are ONE CHAIN OF
//   SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (SporeLayoutVectorsScenarios.q) and what stays in this
//   file (SporeLayoutVectors.Bug, SporeLayoutVectors.CORPUS_TABLE). Staying here: main, elkCommit(), the model table (the script greps
//   this file for it), and the exception class Bug. A record component read from another file goes through its accessor (s.id()): the
//   record's private field is visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH "SporeLayoutVectors":
//   elkFrame() tells an ELK frame from a recorder frame by that prefix.
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
// ORIGIN: the row format, the NS1 round trip, the NS6 hex doubles, the strictNumbers sanitiser, the throws shape with the first ELK
// frame, the identity-hash guard and the 16 MiB guard are copied from tools/vectors/DiscoVectors.java (single-file launchers share no
// code).
//
// ===== OUTPUT CONTRACT (everything a TypeScript replay needs; no need to read the recorder body) =====
// File <outDir>/spore-layout.json (2-space top level, ONE compact JSON row per line, trailing newline, strict JSON, under 16 MiB):
//   { jdk, oracle, seed, stopNames, rowCounts: { full, stops, throws, minst, jitter, shift, objects }, tieSummary, optionCoverage, rows: [row...] }
//   row = { id, group, input, expected }, ids unique and stable: "<group>/<alg>/<shape>/<factor>" with alg in overlap | compaction
//   (minst rows add "/i<iteration>"; throws rows are "throws/<alg>/<name>").
//   input = the PREPARED graph (elk.algorithm and the factor applied) exported by ElkGraphJson.forGraph(root).omitLayout(false)
//     .omitZeroDimension(false).omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false) under the system properties
//     org.eclipse.elk.graph.json.exportSeed=1 and org.eclipse.elk.graph.util.identifierSeed=1, EMBEDDED as a JSON object (no bare
//     Infinity/NaN token occurs; strictNumbers would quote one). The root is the layout node and names elk.algorithm
//     (org.eclipse.elk.sporeOverlap or org.eclipse.elk.sporeCompaction). Every option is set on the root (all SPOrE options target
//     parents) except CoreOptions.MARGINS, which is set per child (and overwritten by NodeMarginCalculator, see the import stop).
//   How a row is run (a replay does the same): ElkGraphJson.forGraph(input).toElk(), then new RecursiveGraphLayoutEngine().layout(root,
//     monitor) with SporeMetaDataProvider + SporeCompactionOptions + SporeOverlapRemovalOptions, ForceMetaDataProvider + ForceOptions and
//     LayeredMetaDataProvider + LayeredOptions registered (underlyingLayoutAlgorithm names force, layered or an unknown id).
//
// Numbers: every double is 16 lowercase hex digits, Long.toHexString(Double.doubleToLongBits(d)) zero-padded; a NaN anywhere fails the
//   recording. Integers are JSON numbers. Points are [hexX, hexY]; boxes [x, y, w, h] in hex. Node indices i refer to Graph.vertices
//   (the children of the root in child order; the import stop lists their ids). A tree is nested [i, child, child, ...] in
//   Tree.children order; a leaf is [i].
//
// ELK DUMP (group full and the end stop): graph = { id, x, y, w, h } (the root), nodes / ports / labels = [ { id, x, y, w, h } ] in
//   traversal order (root labels and ports first; then each child, its labels, its ports each followed by its labels, its children),
//   edges = [ { id, sections: [ { start, end, bends: [point...] } ] } ] (the contained edges of each visited node, after its children).
//
// group full: expected = { algorithm, jitterNodes: 0, tieOrder: { calls, orderSensitive, treeified }, graph, nodes, ports, labels,
//   edges } after the engine run (jitterNodes: the jitter guard's count, see jitter). tieOrder summarises the NaiveMinST calls of
//   the run (see minst): calls = how many, orderSensitive / treeified = true when any call is (a mismatch in a row with
//   orderSensitive true can come from the edge order alone). PK6 chain rows (shape
//   chain2000): the sporeOverlap row is checked like every full row; for the sporeCompaction row the stepwise run (jitter guard,
//   tieOrder) stops after P2 and its end is compared engine-to-engine only, because DepthFirstCompaction is cubic in the path length
//   (about 27 s per run here); that row is built once, not twice.
//
// group stops: expected = { algorithm, jitterNodes: 0, tieOrder, stops: [ { step, ... } ... ] } recorded by driving the provider
//   body step by step (OverlapRemovalLayoutProvider.layout / ShrinkTreeLayoutProvider.layout + ShrinkTree.shrink repeated by the
//   recorder; the phases are the strategy enums' create() instances, run in the provider's order). The recorder fails the row
//   when the stepwise end dump differs from the engine run on a fresh import. STOP NAMES (fixed):
//   underlying   = { step, requested, applied, [ELK dump fields when applied] }: only when underlyingLayoutAlgorithm is set; the
//                  layout after the underlying provider ran (applied = false: the id resolved to no algorithm, nothing ran).
//   import       = { step, rootSelection, preferredRoot, costFunction, treeConstruction, compactionStrategy, orthogonal,
//                  spacingNodeNode, maxIterations, runScanline, jitterNodes: 0, root: i|null, nodes: [ { id, v, r, m } ] }: the
//                  options as ElkGraphImporter reads them (sporeOverlap: after the provider overwrote rootSelection, costFunction and
//                  treeConstruction; maxIterations/runScanline are null for sporeCompaction), root = index of Graph.preferredRoot,
//                  v = Node.originalVertex, r = Node.rect [x, y, w, h], m = the child's margins [t, r, b, l] after
//                  NodeMarginCalculator.
//   scanline     = { step, iteration, pairs: [[i, j]...], edges: [[i, j]...], capacity }: sporeOverlap with runScanline, per
//                  iteration: pairs = IOverlapHandler.handle(n1, n2) calls in call order (each adds new TEdge(n1.originalVertex,
//                  n2.originalVertex) to the ONE overlapEdges HashSet, cleared at the start of every iteration, clear keeps the
//                  capacity), edges = overlapEdges in iteration order after the sweep (TEdge u, v as node indices), capacity = the
//                  modelled table capacity. Empty edges = the provider breaks out of the loop here.
//   triangulation = { step, iteration, scanline, delaunay: [[i, j]...], edges: [[i, j]...], hash: { capacity, maxBin, maxEqualHash,
//                  treeified } }: after DelaunayTriangulationPhase. delaunay = BowyerWatsonTriangulation.triangulate(vertices) in
//                  iteration order; edges = Graph.tEdges in iteration order as handed to NaiveMinST (scanline true: overlapEdges after
//                  addAll(delaunay); false: the triangulation set itself, then edges == delaunay). hash: see minst.
//   tree         = { step, iteration, strategy, root, weights: [hex...], tree }: after the MinST/MaxST phase; weights = the cost
//                  NaiveMinST sees per edge of `edges` (MaxST: the negated cost), root = index of the root vertex, tree = Graph.tree.
//   grow         = { step, iteration, overlapsExisted, nodes: [[vx, vy, rx, ry]...] }: after GrowTreePhase (Node.vertex, Node.rect x/y;
//                  rect sizes never change).
//   update       = { step, iteration, vertices: [point...], mapSize }: after ElkGraphImporter.updateGraph (Node.originalVertex = the
//                  rect centre; mapSize = the importer's nodeMap size: below the node count when two centres collapsed).
//   compaction   = { step, ran, nodes: [[vx, vy, rx, ry]...] }: sporeCompaction after ShrinkTreeCompactionPhase (ran = false: at most one
//                  vertex, ShrinkTree.shrink skipped every phase and no triangulation/tree stop exists).
//   end          = { step, iterations, [ELK dump fields] }: after ElkGraphImporter.applyPositions (iterations = the overlap loop count,
//                  null for sporeCompaction).
//   Order: sporeOverlap: [underlying], import, then per iteration [scanline], triangulation, tree, grow, update, then end.
//          sporeCompaction: [underlying], import, [triangulation, tree], compaction, end.
//
// group minst (PK5): one row per NaiveMinST call: expected = { algorithm, jitterNodes: 0, iteration, scanline, strategy, rootIndex,
//   root: point, vertices: [point...], pairs: [[i, j]...], edges: [[u, v]...] (u, v = hex points, Graph.tEdges in iteration order
//   exactly as NaiveMinST.createSpanningTree receives it), weights, tree, reversedTree, orderSensitive, treeified, hash }.
//   reversedTree = the tree NaiveMinST builds from the same edges in REVERSED order (a LinkedHashSet), same root and cost;
//   orderSensitive = reversedTree != tree. hash = { capacity, maxBin, maxEqualHash, treeified } for the TEdge HashSets the order comes
//   from: maxBin = the largest bin (index (h ^ (h >>> 16)) & (capacity - 1)), maxEqualHash = the largest number of edges sharing one
//   hashCode. Scanline path: the overlapEdges history (handler adds, then addAll in delaunay order) is replayed on a list-bin model
//   (capacity 16, threshold 12, doubling when the size exceeds the threshold, a bin reaching 9 entries doubles the table below capacity
//   64 and is treeified at 64 or more; observed rules of src/java/util/JavaHashMap.ts), whose iteration order must equal the JVM's
//   unless treeified (else the recording fails); the delaunay set is classified too. Plain path: capacity = the smallest power of two >=
//   16 holding the set at load 0.75 whose bin indices are non-decreasing in the JVM's iteration order (an upper bound on every bin).
//   treeified = some bin held more than 8 edges at capacity >= 64: the order inside such a bin may depend on the JVM's tree bins (ties
//   by identity hash, .agent-notes/java-foundations.md), so such rows are classified, not trusted. Not classified: the TTriangle HashSet
//   inside BowyerWatsonTriangulation (its order shapes delaunay; the triangulation stop and TriangulationVectors replay it).
//   Overlap rows keep at most MINST_MAX_CALLS iterations per scenario.
//
// group throws: expected = { algorithm, jitterNodes: 0, throws: { class, message, frame } }: the engine run threw inside ELK. class
//   and message are those of the ROOT CAUSE; message = getMessage() or null (a JDK helpful NullPointerException message is JVM
//   text: compare class and frame); frame = the first (innermost) org.eclipse.elk frame of the root cause as "File.java:line". The
//   stepwise path must throw the same.
//
// group jitter (PK4): ElkGraphImporter.java:178 (shiftUntilUnique, :263-268) shifts a node centre by (random.nextDouble() - 0.5) * 0.001
//   while it equals a key already in the value-hashed nodeMap; random is seeded from randomSeed (default 1) since eclipse-elk/elk#1242
//   (it was an unseeded Math.random() before, and runsAgree false). Every planned row is first run through the importer alone (after any underlying layout) and the jitter
//   guard counts the vertices whose Node.originalVertex differs (Double.doubleToLongBits) from the child's x + width / 2, y + height / 2; full,
//   stops and minst rows must count 0 (a planned full row that counts more becomes a jitter row; a planned minst/throws row fails the
//   recording). expected = { algorithm, invariants: { nodeCount, jitterNodes, overlapFree, maxDisplacementBound, runs, runsAgree } }
//   over JITTER_RUNS engine runs (half on the re-imported input, half on the original): nodeCount = children; jitterNodes = vertices
//   the loop shifted; overlapFree (sporeOverlap; null for sporeCompaction) = no two final child boxes [x, x + w] x [y, y + h] intersect
//   by more than OVERLAP_EPS in both axes, the same in every run (else the recording fails); maxDisplacementBound = a bound computed
//   from the INPUT alone (a run-derived bound is not stable across recordings): 4 * sum over children in child order of (width +
//   height) + (children's bounding box width) + (bounding box height), in that order; the recording fails when a child's (x, y)
//   moved farther (Euclidean, Math.hypot) in any run; runsAgree = all runs gave the same ELK dump. The exact values of these
//   scenarios (the shifted centres and everything after them) are the shift rows.
//
// group shift (issue #106, additive like objects: in rowCounts, not in tieSummary or optionCoverage): the jitter scenarios again,
//   exact. Since the shift is seeded (randomSeed, default 1) a run that reaches shiftUntilUnique is deterministic, so each scenario
//   is also recorded as a stops row: id "shift/<alg>/<shape>/<factor>", expected = { algorithm, jitterNodes, tieOrder, stops } with
//   the stops of group stops, jitterNodes > 0 in the row and in its import stop (a planned shift row that counts 0 fails the
//   recording), v of the import stop = the SHIFTED Node.originalVertex, and the end stop = the ELK dump. The row goes through
//   every check of a stops row: the round trip, the stepwise end against the engine run on a fresh import, and the two builds.
//   No row sets randomSeed 0 (ElkGraphImporter.java:132-133: an unseeded new Random(), which cannot be exact).
//
// group objects (T13b, appended after every other row; no graph): what the public JDK/ELK equality API returns for operands the
//   input describes. id "objects/<call>/<scenario>", alg none. input = { call, objects: { <name>: spec }, args: [name|null, name|null] }
//   with spec = { type: "KVector", x, y } | { type: "Double", bits } | { type: "TEdge", u: name, v: name } | { type: "TTriangle", a: name,
//   b: name, c: name } (doubles as the 16 hex digits of Double.doubleToLongBits, so NaN is canonical 7ff8000000000000; u, v, a, b, c name
//   other objects of the row). Each name is ONE object: two args (or two edge ends) with the same name are the same object, two names
//   are distinct objects even when their fields are equal; a Double is boxed once per name with Double.valueOf. call = "Objects.equals"
//   (Objects.equals(args[0], args[1])), "equals" (args[0].equals(args[1]); args[0] is never null) or "TTriangle.contains"
//   (((TTriangle) args[0]).contains((KVector) args[1])). expected = { result: boolean }. Scenarios: KVector with a NaN y, a NaN x,
//   both NaN, finite, and 0.0 vs -0.0; null operands; TTriangle.contains with a NaN vertex and a finite control; TEdge (NaN endpoint and
//   finite control) against itself, an edge over the same vertex objects (same and swapped order) and an edge over distinct equal
//   vertices; boxed Double (same box, distinct boxes; NaN, 0.0 vs -0.0, finite). The program only calls the API and records.
//
// OPTIONS (every value of tools/melk/sources/SPOrE.melk for both algorithms, PK2; optionCoverage counts rows per value and group, keyed
//   "<alg>:<option>"): factors applied one at a time to the base shapes (see overlapFactors, compactionFactors) plus combined rows.
//   debugMode rows write SVG files under user.home, which the recorder points at <outDir>/.spore-debug-home and deletes before writing
//   the output; every debugMode row must equal the same input without debugMode (checked).
//
// SCENARIOS: seeded java.util.Random (SEED, a seed per shape); integer coordinates where cost ties are wanted (grids), cos/sin
//   polygons with a centre node, random overlapping shapes with labels, ports, a port edge, a self loop and an edge head label (non-zero
//   margins), the corpus inputs test/corpus/generated/spore{Overlap,Compaction}-graph-small.json (all centres coincide: jitter), a
//   designed duplicate-centre graph, and a 2,000-node chain per algorithm (PK6; centres on a line, the tree is a path).
//
// Round trip (NS1): every row is run on the re-imported input (recorded) and on a freshly prepared original; the two must agree (jitter
//   rows: their invariants). Stability: every row is built twice from scratch and the two serialisations must be byte-identical (the
//   sporeCompaction chain row once). A run past its timeout stops the recording.
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2; the program refuses to run without it
//   unless SPORE_UNPINNED=1 (an evidence run).
// Size guard: the output must stay under 16 MiB (MAX_BYTES).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

public class SporeLayoutVectors extends SporeLayoutVectorsScenarios {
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
            345285cee7667ac5fe9c21ee2a44d37766cb3408a2980d85f2a9c42e455be5bf  repo:test/corpus/generated/sporeOverlap-graph-small.json
            230ce9240857d0906e499c86f049d97f2beee9a2162ec1034a3c7e45a5410312  repo:test/corpus/generated/sporeCompaction-graph-small.json
            """;

    static final class Bug extends RuntimeException {
        Bug(String m) {
            super(m);
        }
    }

    public static void main(String[] args) throws Exception {
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        Path out = Path.of(args[0]).toAbsolutePath();
        Path debugHome = out.resolve(DEBUG_HOME);
        setup(debugHome);
        verifyCorpus();
        List<Row> rows = buildRows();
        deleteTree(debugHome);
        checkRequirements(rows);
        StringBuilder sb = new StringBuilder("{\n  \"jdk\": ");
        str(sb, System.getProperty("java.version"));
        sb.append(",\n  \"oracle\": \"").append(elkCommit()).append("\",\n  \"seed\": ").append(SEED);
        sb.append(",\n  \"stopNames\": ").append(list(STOP_NAMES.stream().map(SporeLayoutVectors::q).toList()));
        sb.append(",\n  \"rowCounts\": {");
        for (int g = 0; g < ROW_GROUPS.size(); g++) {
            String name = ROW_GROUPS.get(g);
            sb.append(g == 0 ? "" : ", ").append(q(name)).append(": ").append(rows.stream().filter(r -> r.group().equals(name)).count());
        }
        sb.append("},\n  \"tieSummary\": ").append(tieSummary(rows));
        sb.append(",\n  \"optionCoverage\": ").append(coverageJson()).append(",\n  \"rows\": [\n");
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
        System.err.println("rows " + rows.size() + " bytes " + bytes.length);
        System.err.println("tieSummary " + tieSummary(rows));
        for (String note : NOTES) {
            System.err.println(note);
        }
        System.err.println("optionCoverage " + coverageJson());
        pool.shutdownNow();
    }
}
