// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/generated/force-graph-small.json
// Generates frozen JVM reference vectors (AD-13, mission 8b alg-force-disco, T1, FD1, FD3) for the force and stress algorithms of
// org.eclipse.elk.alg.force: what ForceLayoutProvider.layout and StressLayoutProvider.layout do at the pinned ELK commit, step by
// step, plus Math.log (EadesModel.attractive). This program only CALLS ELK public APIs (and reads private state by reflection, it is
// test code) and records results; it embeds no ELK implementation.
// Run: tools/vectors/force-vectors.sh <outDir>   (jp_run java -cp ... ForceVectors.java <outDir> <tools/vectors dir>)
// ORIGIN: the row format, the NS1 round trip, the NS4 label sizes, the NS6 hex doubles, the strictNumbers sanitiser, the throws shape
// with the first ELK frame and the file layout are copied from tools/vectors/VertiFlexVectors.java (B7: single-file launchers share
// no code).
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/ForceVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (force-vectors.sh goes through it). JDK 21's source
//   launcher takes one file, so `java ForceVectors.java` no longer compiles. The helpers hold the former single file, cut at its
//   section comments and kept in its order: ForceVectorsBase, -Run, -Dump, -Shapes. They are ONE CHAIN OF SUPERCLASSES that ends in
//   this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (ForceVectorsShapes.hex) and what stays in this file
//   (ForceVectors.Bug, ForceVectors.elkCommit). Staying here: main, elkCommit(), CORPUS_TABLE (the script greps this file for it)
//   and the exception class Bug. A record component read from another file goes through its accessor (s.id()): the record's private
//   field is visible only in the file that declares the record. elkFrame (ForceVectorsRun) skips the stack frames whose class name
//   starts with "ForceVectors" to find the first ELK frame of a throw row, so EVERY HELPER'S NAME STARTS WITH "ForceVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// ===== OUTPUT CONTRACT (everything a TypeScript replay needs; no need to read the recorder body) =====
// Files <outDir>/force.json (groups full, stops, throws, log) and <outDir>/stress.json (groups full, stops, throws), each: 2-space top
// level, ONE compact JSON row per line, trailing newline, strict JSON, under 16 MiB:
//   { jdk, oracle, seed, logSeed, rowCounts, optionCoverage, stopCoverage, branchCoverage, rows: [row...] }
//   row = { id, group, input, expected }, ids unique and stable: "<group>/<shape>/<factor>" (throws: "throws/<name>").
//   input = the PREPARED graph (algorithm option, factor and NS4 label sizes applied) exported by ElkGraphJson.forGraph(root)
//     .omitLayout(false).omitZeroDimension(false).omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false)
//     under the system properties org.eclipse.elk.graph.json.exportSeed=1 and org.eclipse.elk.graph.util.identifierSeed=1,
//     EMBEDDED as a JSON object; a bare Infinity/-Infinity/NaN token of the exporter (none is emitted by these inputs) would be
//     replaced by the string "Infinity"/"-Infinity"/"NaN". Every node, port, label and edge has a unique non-empty id: root "root",
//     nodes "n<k>", ports "p<k>_<j>", edges "e<k>", edge labels "le<k>_<m>", node labels "ln<k>", port labels "lp<k>_<j>"
//     (the corpus row keeps the ids of the corpus file). Every node that has children, and the root, carry elk.algorithm
//     (org.eclipse.elk.force | org.eclipse.elk.stress) and the factor's options at the level the option is read.
//   How a row is run (a replay does the same): ElkGraphJson.forGraph(input).toElk(), then new RecursiveGraphLayoutEngine()
//     .layout(root, monitor) with the force and stress providers registered (ForceMetaDataProvider, StressMetaDataProvider).
//
// Numbers: every double is 16 lowercase hex digits, Long.toHexString(Double.doubleToLongBits(d)) zero-padded (raw bits, issue #72),
//   except NaN, which is always the canonical 7ff8000000000000 (a NaN payload is platform text; NaN rows exist on purpose: the
//   spacing.nodeNode = 0 factors blow the layout up to Infinity and NaN). Infinity is 7ff0000000000000, -Infinity fff0000000000000.
//   Integers are JSON numbers. Ids are strings as exported. Booleans are JSON booleans.
//
// group full: expected = ELK DUMP of the graph after the engine run:
//   { graph, nodes, ports, labels, edges }  elements in traversal order: the root's children in model order, each node followed by its
//   labels, its ports (each port followed by its labels), then its children recursively (lists are per kind, flat); edges per
//   containing node, each followed by its labels.
//   graph = { id, x, y, w, h, padding: [t,r,b,l], childArea: [w, h] | null }  childArea = CoreOptions.CHILD_AREA_WIDTH/HEIGHT (null
//           while the provider has not set them)
//   node  = { id, x, y, w, h, margins: [t,r,b,l], padding: [t,r,b,l], childArea?: [w, h] }   childArea only on a node with children
//   port, label = { id, x, y, w, h }
//   edge  = { id, sections: [ { start: [x,y], end: [x,y], bends: [[x,y]...] } ] }   [] when the importer skipped the edge
//
// group stops: expected = { steps: [name...], stops: [ { step, component, ...body } ... ] }, stops[i].step = steps[i], component = the
//   index of the component in the split list (null for a stop of the whole graph). Every stop carries the WHOLE state a later step reads
//   (no delta), so a replay can rebuild the "before" state of any step.
//   FORCE steps (Java order, ForceLayoutProvider.layout): import, split, then per component k: initialize, iteration1, iteration2,
//     iteration10, iterationLast (a checkpoint whose iteration count is never reached is absent; iterationLast is always present, with
//     "iteration" = the number of iterations the loop ran, which can be 0), then recombine, applyLayout.
//     import      { state }            after NodeMicroLayout (unless omitted) and ElkGraphImporter.importGraph, before setOptions
//     split       { model, randomPeek, components: [state...] }  after setOptions, updateModel and ComponentsProcessor.split;
//                 model = simple class name of the AbstractForceModel the provider chose; node ids are renumbered per component
//                 when more than one component exists
//     initialize  { iteration: 0, state, model: {...} }   after AbstractForceModel.initialize (and the subclass part): positions after
//                 the random draws (not interactive), bend points created, adjacency; model = every instance field of the concrete model
//                 plus dispBound (ints as numbers, doubles as hex): Eades maxIterations, repulsionFactor, springLength; Fruchterman-
//                 Reingold k, temperature, threshold
//     iteration<k>, iterationLast  { iteration: n, state, model }   after iteration n of the loop body of AbstractForceModel.layout
//                 (iterationDone, forces, bounded displacement applied and reset); the recorder drives that body by reflection in
//                 the Java's order and checks the final ELK state against an uninstrumented engine run of the same input (every
//                 force row, not only stops rows)
//     recombine   { components: [ { first, nodes, prio, bbUpLeft, bbLowRight } ... ], result: state }  components in the order after
//                 ComponentsProcessor.recombine sorted them (bbUpLeft/bbLowRight/prio are null/the unset default when the list has one
//                 component: recombine returns it untouched); result = the returned FGraph. NOTE (journal): with several components the
//                 result FGraph holds the nodes, edges and labels, but its own bendpoint list stays empty (moveGraph never fills it)
//     applyLayout { elk }              the ELK dump after ElkGraphImporter.applyLayout
//   STRESS steps (StressLayoutProvider.layout): forcePass (not interactive: ForceLayoutProvider.layout on the graph) or microLayout
//     (interactive; NodeMicroLayout unless omitted), both { elk }; import { state }; split { components: [state...] }; then per
//     component with more than one node k: initialize { state, stress: { dim, iterationLimit, epsilon, desiredEdgeLength, apsp, w } },
//     execute { state, stress: { dim, iterationLimit, epsilon, desiredEdgeLength } }, labelRefresh { state } (after every label of
//     the component refreshPosition); then recombine { components: [...], result }, applyLayout { elk }.
//     apsp and w are the n x n matrices indexed by FNode.id (w[i][i] is Infinity).
//   state = FGraph dump: { props, nodes, edges, labels, bends, adjacency }
//     props = { model, iterations, temperature, repulsion, spacing, aspectRatio, randomSeed, separate, interactive, prio, padding,
//               bbUpLeft, bbLowRight, randomPeek, + for stress rows dimension, iterationLimit, epsilon, desiredEdgeLength }
//       randomPeek = hex of nextLong() of a serialised COPY of the graph's java.util.Random (null before setOptions): a fingerprint of
//       the generator state, the original is not advanced.
//     node  = { id, name, label, pos, disp, size, prio, + fixed (stress) }   id = FNode.id, name = the ELK node id, label = FNode label
//     edge  = { name, src, tgt, srcId, tgtId, prio, power, labelSpacing, sp, tp, bends, + del (stress) }   src/tgt = ELK ids,
//             sp/tp = getSourcePoint/getTargetPoint, bends = positions of the edge's bendpoints, del = desiredEdgeLength or null
//     label = { name, text, edge, pos, disp, size, inline, prio }   edge = the ELK edge id
//     bends = the graph's bendpoint particles { edge, index, pos, disp, size, prio }
//     adjacency = int[][] (null before initialize)
//
// group throws: expected = { throws: { class, message, frame } } the engine run threw inside ELK; class = the fully qualified Java
//   class name; message = getMessage() or null; frame = the first org.eclipse.elk frame as "File.java:line". The stops path must throw
//   the same class, message and frame (the recorder checks).
//
// group log: rows { id, group: "log", input: "<hex of a double>", expected: "<hex of Math.log(input)>" }: 20,000 seeded inputs (the
//   first 10,000 in 0.01..20, the next 10,000 log-uniform in 1e-3..1e3) plus the named edge cases log/edge/<name> (zero, negZero,
//   minusOne, nan, posInf, negInf, minSubnormal, midSubnormal, maxSubnormal, one, justAboveOne, justBelowOne, minNormal, maxValue).
//   The recorder computes every value in three passes (cold, then after a JIT warm-up) and fails if they differ; it prints how many
//   differ from StrictMath.log.
//
// OPTIONS (enumerated from tools/melk/sources/{Force,Stress}.melk; optionCoverage counts rows per value and group):
//   force: model (both values), iterations, temperature, repulsion (Eades), repulsivePower (edges), spacing.nodeNode (incl. 0),
//     aspectRatio, randomSeed (never 0), separateConnectedComponents=false, padding, interactive, edgeLabels.inline (labels),
//     priority (nodes, edges, labels separately), spacing.edgeLabel (edges), omitNodeMicroLayout, nodeSize.fixedGraphSize.
//   stress: interactive, fixed (nodes), desiredEdgeLength (root, edges, mixed), dimension X, Y, XY, epsilon, iterationLimit,
//     edgeLabels.inline (labels, both values), omitNodeMicroLayout.
//   Reader levels (read from the Java): graph properties are copied from the ROOT (model, iterations, temperature, repulsion,
//   spacing.nodeNode, randomSeed, separateConnectedComponents, aspectRatio, interactive; padding and nodeSize.fixedGraphSize are read
//   from the root in applyLayout; stress dimension, epsilon, iterationLimit and desiredEdgeLength); node level: priority, stress fixed;
//   edge level: priority, repulsivePower, spacing.edgeLabel, stress desiredEdgeLength; label level: priority, edgeLabels.inline. Every
//   node with children is a layout parent and gets the root-level options too (the hierarchy shape).
//
// SCENARIOS (generator: seeded java.util.Random(SEED = 8201), consumed in the fixed order of shapes(); the whole build runs twice and
//   must agree byte for byte): shapes single, path5, star6, cycle6, k5, randA (10 nodes), randB (14), randC (24, full only), forest,
//   mixed, multi (multi-edges), loops (self-loops), ports, edgeLabels, nodeLabels, coincident (interactive, preset coincident
//   positions), hier (an edge between hierarchy levels, which the importer skips), rootPorts (an edge from a root port, which the
//   importer never visits), corpus (test/corpus/generated/force-graph-small.json, sha256 pinned in CORPUS_TABLE). Every shape runs
//   once per applicable factor (default, then one factor at a time); stress rows only for shapes up to 30 nodes. A shape has a
//   stops level: 2 = a stops row per factor, 1 = default factor only, 0 = none (stops rows are limited to 12 nodes for stress).
//   Throw rows: hyperedges (two targets, two sources). An edge without a target is not recordable: ELK JSON refuses to import it
//   ("An edge must have at least one source and one target"), so no row can carry it.
//
// Round trip (NS1): for each row the recorder (1) prepares the graph, (2) exports it to `input`, (3) re-imports `input` and runs it,
//   which is the recorded `expected`, and (4) also runs a freshly prepared original and fails the row if the two outputs differ.
//   Stability: the whole row is built twice from scratch and the two serialised rows must be byte-identical. A row that does not
//   finish within ROW_TIMEOUT_SECONDS stops the recording.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 (TR3); the program refuses to run
//   without it. Size guard: each output must stay under 16 MiB (MAX_BYTES).
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

public class ForceVectors extends ForceVectorsShapes {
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
            3419cfd1505484568d7f0847c1949be0a765ab2b43d787845f825a1fa800d3b9  repo:test/corpus/generated/force-graph-small.json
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
        Files.createDirectories(out);
        for (Kind kind : Kind.values()) {
            COVERAGE.clear();
            STOP_COVERAGE.clear();
            BRANCHES.clear();
            NOTES.clear();
            List<Row> rows = buildRows(kind, true);
            List<Row> again = buildRows(kind, false);
            if (rows.size() != again.size()) {
                throw new Bug("row count differs between the two builds");
            }
            for (int i = 0; i < rows.size(); i++) {
                if (!rows.get(i).json().equals(again.get(i).json())) {
                    throw new Bug("row " + rows.get(i).id() + " differs between the two builds");
                }
            }
            if (kind == Kind.FORCE) {
                rows.addAll(logRows());
            }
            write(kind, rows, out);
        }
        pool.shutdownNow();
    }
}
