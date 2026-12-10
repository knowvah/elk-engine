// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 4 of the recorder tools/vectors/DiscoVectors.java (issue #143):
// the graph builders, the shapes, the throws specs and the JSON helpers.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import org.eclipse.elk.alg.common.compaction.options.HighLevelSortingCriterion;
import org.eclipse.elk.alg.common.compaction.options.LowLevelSortingCriterion;
import org.eclipse.elk.alg.common.compaction.options.PolyominoOptions;
import org.eclipse.elk.alg.common.compaction.options.TraversalStrategy;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.math.KVectorChain;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.graph.ElkConnectableShape;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.util.ElkGraphUtil;

abstract class DiscoVectorsScenarios extends DiscoVectorsDump {

    // ------------------------------------------------------------------------------------------------------------
    // Graph building helpers

    static ElkNode newRoot() {
        ElkNode root = ElkGraphUtil.createGraph();
        root.setIdentifier(ROOT_ID);
        return root;
    }

    static ElkNode node(ElkNode parent, String id, double x, double y, double w, double h) {
        ElkNode n = ElkGraphUtil.createNode(parent);
        n.setIdentifier(id);
        n.setLocation(x, y);
        n.setDimensions(w, h);
        return n;
    }

    static ElkLabel label(ElkGraphElement owner, String id, String text, double x, double y) {
        ElkLabel l = ElkGraphUtil.createLabel(text, owner);
        l.setIdentifier(id);
        l.setLocation(x, y);
        l.setDimensions(LABEL_CHAR_WIDTH * text.length(), LABEL_HEIGHT);
        return l;
    }

    static ElkPort port(ElkNode n, String id, double x, double y, double w, double h, PortSide side) {
        ElkPort p = ElkGraphUtil.createPort(n);
        p.setIdentifier(id);
        p.setLocation(x, y);
        p.setDimensions(w, h);
        p.setProperty(CoreOptions.PORT_SIDE, side);
        return p;
    }

    /** An edge with one section; pts = x0, y0, (bendX, bendY)*, x1, y1 relative to the edge's containing node. */
    static ElkEdge edge(String id, ElkConnectableShape s, ElkConnectableShape t, double... pts) {
        ElkEdge e = ElkGraphUtil.createSimpleEdge(s, t);
        e.setIdentifier(id);
        if (pts.length >= 4) {
            ElkEdgeSection sec = ElkGraphUtil.createEdgeSection(e);
            sec.setStartLocation(pts[0], pts[1]);
            for (int i = 2; i + 3 < pts.length; i += 2) {
                ElkGraphUtil.createBendPoint(sec, pts[i], pts[i + 1]);
            }
            sec.setEndLocation(pts[pts.length - 2], pts[pts.length - 1]);
        }
        return e;
    }

    static double pick(Random r, double[] from) {
        return from[r.nextInt(from.length)];
    }

    /** Adds one component: kind 0 single, 1 pair, 2 path of 3-4, 3 star of 4, 4 cycle of 3, 5 two nodes with a long bent edge. */
    static void component(ElkNode parent, Random r, int c, int kind, double ox, double oy, boolean deco) {
        int count = switch (kind) {
            case 0 -> 1;
            case 1, 5 -> 2;
            case 2 -> 3 + r.nextInt(2);
            case 3 -> 4;
            default -> 3;
        };
        ElkNode[] ns = new ElkNode[count];
        for (int k = 0; k < count; k++) {
            double w = pick(r, WIDTHS), h = pick(r, HEIGHTS);
            double x = kind == 3 ? (k == 0 ? ox + 110 : ox + (k - 1) * 110) : ox + k * 110 + r.nextInt(15);
            double y = kind == 3 ? (k == 0 ? oy : oy + 90) : oy + r.nextInt(40);
            ns[k] = node(parent, "c" + c + "n" + k, x, y, w, h);
            if (deco) {
                label(ns[k], "c" + c + "ln" + k, "N c" + c + "." + k, 0, h + 2);
            }
        }
        int[][] pairs = switch (kind) {
            case 1, 5 -> new int[][] {{0, 1}};
            case 2 -> count == 3 ? new int[][] {{0, 1}, {1, 2}} : new int[][] {{0, 1}, {1, 2}, {2, 3}};
            case 3 -> new int[][] {{0, 1}, {0, 2}, {0, 3}};
            case 4 -> new int[][] {{0, 1}, {1, 2}, {2, 0}};
            default -> new int[0][];
        };
        int ei = 0;
        for (int[] pr : pairs) {
            ElkNode a = ns[pr[0]], b = ns[pr[1]];
            ElkConnectableShape src = a;
            double sx = a.getX() + a.getWidth() / 2, sy = a.getY() + a.getHeight() / 2;
            if (deco && (kind == 3 || kind == 5)) {
                ElkPort p = port(a, "c" + c + "p" + ei, a.getWidth(), a.getHeight() / 2 - 3, 6, 6, PortSide.EAST);
                label(p, "c" + c + "lp" + ei, "p" + ei, 8, -2);
                src = p;
                sx = a.getX() + a.getWidth() + 3;
                sy = a.getY() + a.getHeight() / 2;
            }
            double ex = b.getX() + b.getWidth() / 2, ey = b.getY() + b.getHeight() / 2;
            ElkEdge e;
            boolean bend = kind == 4 && ei == 2 || kind == 5 || deco && ei % 2 == 1;
            if (kind == 5) {
                e = edge("c" + c + "e" + ei, src, b, sx, sy, sx + 20, sy - 25, ex - 20, ey - 25, ex, ey);
            } else if (bend) {
                e = edge("c" + c + "e" + ei, src, b, sx, sy, ex, sy, ex, ey);
            } else {
                e = edge("c" + c + "e" + ei, src, b, sx, sy, ex, ey);
            }
            if (deco && ei % 2 == 0) {
                label(e, "c" + c + "le" + ei, "e" + ei, (sx + ex) / 2, (sy + ey) / 2 - 14);
            }
            ei++;
        }
    }

    static ElkNode multi(long seed, int[] kinds, boolean[] deco, int cols, double step) {
        Random r = new Random(seed);
        ElkNode root = newRoot();
        for (int i = 0; i < kinds.length; i++) {
            component(root, r, i, kinds[i], (i % cols) * step + r.nextInt(40), (i / cols) * step + r.nextInt(40), deco[i]);
        }
        return root;
    }

    static int[] randomKinds(Random r, int n) {
        int[] k = new int[n];
        for (int i = 0; i < n; i++) {
            k[i] = r.nextInt(6);
        }
        return k;
    }

    static boolean[] randomDeco(Random r, int n) {
        boolean[] d = new boolean[n];
        for (int i = 0; i < n; i++) {
            d[i] = r.nextInt(3) == 0;
        }
        return d;
    }

    static boolean[] all(int n, boolean v) {
        boolean[] d = new boolean[n];
        Arrays.fill(d, v);
        return d;
    }

    // ------------------------------------------------------------------------------------------------------------
    // The ext shapes: layout node g (a child of the root) with ports and parent-port edges

    static final double G_X = 10, G_Y = 15, G_W = 420, G_H = 300, PORT_SIZE = 8;

    static ElkNode extRoot() {
        ElkNode root = newRoot();
        root.setDimensions(0, 0);
        return root;
    }

    static ElkNode extGraph(ElkNode root) {
        ElkNode g = node(root, GRAPH_ID, G_X, G_Y, G_W, G_H);
        label(g, "gl", "Compound g", 10, 5);
        return g;
    }

    /** A port of g on the given side, centred at the given coordinate along the side (just outside the border). */
    static ElkPort gPort(ElkNode g, String id, PortSide side, double along) {
        double half = PORT_SIZE / 2;
        return switch (side) {
            case WEST -> port(g, id, -PORT_SIZE, along - half, PORT_SIZE, PORT_SIZE, side);
            case EAST -> port(g, id, G_W, along - half, PORT_SIZE, PORT_SIZE, side);
            case NORTH -> port(g, id, along - half, -PORT_SIZE, PORT_SIZE, PORT_SIZE, side);
            default -> port(g, id, along - half, G_H, PORT_SIZE, PORT_SIZE, side);
        };
    }

    /**
     * An incoming (port to child) or outgoing (child to port) extension edge. The outer end is on g's border at `along`; the inner end
     * is the middle of the child's facing side; bend = an extra bend point two thirds of the way along the outer axis.
     */
    static ElkEdge extEdge(String id, boolean incoming, ElkPort p, ElkNode child, PortSide side, double along, boolean bend) {
        double cx = child.getX(), cy = child.getY(), cw = child.getWidth(), ch = child.getHeight();
        double ox, oy, ix, iy;
        switch (side) {
            case WEST -> { ox = 0; oy = along; ix = cx; iy = cy + ch / 2; }
            case EAST -> { ox = G_W; oy = along; ix = cx + cw; iy = cy + ch / 2; }
            case NORTH -> { ox = along; oy = 0; ix = cx + cw / 2; iy = cy; }
            default -> { ox = along; oy = G_H; ix = cx + cw / 2; iy = cy + ch; }
        }
        boolean horizontal = side == PortSide.WEST || side == PortSide.EAST;
        double bx = horizontal ? ox + (ix - ox) * 2 / 3 : ox, by = horizontal ? oy : oy + (iy - oy) * 2 / 3;
        double[] pts = bend ? new double[] {ox, oy, bx, by, ix, iy} : new double[] {ox, oy, ix, iy};
        if (!incoming) {
            double[] rev = new double[pts.length];
            // pts holds (x, y) pairs, so i + 1 < pts.length is the same bound as i < pts.length; written out so the
            // pair access below is visibly in bounds.
            for (int i = 0; i + 1 < pts.length; i += 2) {
                rev[i] = pts[pts.length - 2 - i];
                rev[i + 1] = pts[pts.length - 1 - i];
            }
            pts = rev;
        }
        return incoming ? edge(id, p, child, pts) : edge(id, child, p, pts);
    }

    /** The base ext graph: 4 extension entries (in west with a bend, out east, in north, out south) and plain components. */
    static ElkNode ext(long seed) {
        Random r = new Random(seed);
        ElkNode root = extRoot();
        ElkNode g = extGraph(root);
        ElkNode a = node(g, "ca", 60, 100, 40, 30);
        ElkNode b = node(g, "cb", 130, 105, 40, 30);
        ElkNode c = node(g, "cc", 200, 100, 40, 30);
        label(a, "lca", "node a", 0, 32);
        edge("eab", a, b, 100, 115, 130, 120);
        edge("ebc", b, c, 170, 120, 185, 130, 200, 115);
        ElkNode d = node(g, "cd", 180, 10, 50, 40);
        label(d, "lcd", "node d", 52, 0);
        ElkNode e = node(g, "ce", 150, 230, 60, 40);
        ElkNode f = node(g, "cf", 300, 150, 40, 30);
        ElkNode h = node(g, "ch", 360, 200, 30, 30);
        edge("efh", f, h, 320, 165, 320, 215, 360, 215);
        ElkNode i = node(g, "ci", 300, 30, 50 + r.nextInt(20), 40);
        ElkPort ip = port(i, "ip", i.getWidth(), 17, 6, 6, PortSide.EAST);
        label(ip, "lip", "ip", 8, -2);
        node(g, "cj", 20, 230, 40, 40);
        ElkPort pw = gPort(g, "pw", PortSide.WEST, 130);
        ElkPort pe = gPort(g, "pe", PortSide.EAST, 115);
        ElkPort pn = gPort(g, "pn", PortSide.NORTH, 205);
        ElkPort ps = gPort(g, "ps", PortSide.SOUTH, 180);
        extEdge("xinw", true, pw, a, PortSide.WEST, 130, true);
        extEdge("xoute", false, pe, c, PortSide.EAST, 125, false);
        extEdge("xinn", true, pn, d, PortSide.NORTH, 205, false);
        ElkEdge so = extEdge("xouts", false, ps, e, PortSide.SOUTH, 180, false);
        label(so, "lxouts", "to s", 182, 275);
        return root;
    }

    /** Two incoming edges at the west port pw (different start heights), one at north: the adjustedPorts site (FD4). */
    static ElkNode extShared() {
        ElkNode root = extRoot();
        ElkNode g = extGraph(root);
        ElkNode a = node(g, "ca", 60, 100, 40, 30);
        ElkNode k = node(g, "ck", 80, 200, 50, 30);
        ElkNode d = node(g, "cd", 180, 10, 50, 40);
        node(g, "ce", 300, 150, 40, 30);
        ElkPort pw = gPort(g, "pw", PortSide.WEST, 100);
        ElkPort pn = gPort(g, "pn", PortSide.NORTH, 205);
        extEdge("xin1", true, pw, a, PortSide.WEST, 100, false);
        extEdge("xin2", true, pw, k, PortSide.WEST, 210, false);
        extEdge("xinn", true, pn, d, PortSide.NORTH, 205, false);
        return root;
    }

    /** One incoming and one outgoing edge at the same west port (the first map iterated is the incoming one), plus a shared east port. */
    static ElkNode extSharedInOut() {
        ElkNode root = extRoot();
        ElkNode g = extGraph(root);
        ElkNode a = node(g, "ca", 60, 60, 40, 30);
        ElkNode c = node(g, "cc", 70, 180, 40, 30);
        ElkNode m = node(g, "cm", 250, 80, 40, 30);
        ElkNode n = node(g, "cn", 260, 190, 40, 30);
        ElkPort pw = gPort(g, "pw", PortSide.WEST, 95);
        ElkPort pe = gPort(g, "pe", PortSide.EAST, 120);
        extEdge("xin", true, pw, a, PortSide.WEST, 70, false);
        extEdge("xout", false, pw, c, PortSide.WEST, 190, true);
        extEdge("xout1", false, pe, m, PortSide.EAST, 100, false);
        extEdge("xout2", false, pe, n, PortSide.EAST, 205, false);
        return root;
    }

    /** All four sides, incoming and outgoing on each: 8 entries, 8 distinct ports. */
    static ElkNode extAllDirs() {
        ElkNode root = extRoot();
        ElkNode g = extGraph(root);
        PortSide[] sides = {PortSide.NORTH, PortSide.EAST, PortSide.SOUTH, PortSide.WEST};
        // children: per side two nodes close to that side
        double[][][] spot = {
                {{50, 40}, {150, 50}}, // north
                {{340, 40}, {340, 110}}, // east
                {{50, 250}, {170, 240}}, // south
                {{20, 110}, {20, 190}}}; // west
        for (int s = 0; s < 4; s++) {
            PortSide side = sides[s];
            for (int k = 0; k < 2; k++) {
                double[] sp = spot[s][k];
                ElkNode child = node(g, "c" + side.name().charAt(0) + k, sp[0], sp[1], 40, 30);
                double a = side == PortSide.NORTH || side == PortSide.SOUTH ? sp[0] + 20 : sp[1] + 15;
                a += k == 0 ? -6 : 6;
                ElkPort p = gPort(g, "p" + side.name().charAt(0) + k, side, a);
                extEdge("x" + (k == 0 ? "in" : "out") + side.name().charAt(0), k == 0, p, child, side, a, s % 2 == 1 && k == 1);
            }
        }
        return root;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Shapes

    static List<Spec> shapes(Random rnd) throws Exception {
        verifyCorpus();
        List<Spec> out = new ArrayList<>();
        List<Factor> all = crossed();
        // bases crossed with every factor
        long s1 = rnd.nextLong();
        out.add(new Spec("multi6", () -> multi(s1, new int[] {0, 1, 2, 3, 4, 5}, new boolean[] {true, true, true, true, false, true}, 3,
                300), null, true, all));
        long extSeed = rnd.nextLong();
        out.add(new Spec("ext", () -> ext(extSeed), GRAPH_ID, true, all));
        // single-factor-free shapes (default only)
        long sSingle = rnd.nextLong();
        out.add(new Spec("single", () -> multi(sSingle, new int[] {0}, new boolean[] {true}, 1, 0), null, true, DEFAULT_ONLY));
        long s2 = rnd.nextLong();
        out.add(new Spec("twoNodes", () -> multi(s2, new int[] {0, 0}, new boolean[] {false, true}, 2, 200), null, true,
                DEFAULT_ONLY));
        long s3 = rnd.nextLong();
        out.add(new Spec("isolated12", () -> multi(s3, new int[12], all(12, false), 4, 160), null, true, DEFAULT_ONLY));
        rnd.nextLong(); // the identical8 seed: identical() uses none, but the draw keeps every later seed unchanged
        out.add(new Spec("identical8", () -> identical(), null, true, List.of(new Factor("default", g -> { }),
                new Factor("highCorner", g -> g.setProperty(PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT,
                        HighLevelSortingCriterion.CORNER_CASES_THAN_SINGLE_SIDE_LAST)),
                new Factor("lowBySize", g -> g.setProperty(PolyominoOptions.POLYOMINO_LOW_LEVEL_SORT, LowLevelSortingCriterion.BY_SIZE)),
                new Factor("travSpiral", g -> g.setProperty(PolyominoOptions.POLYOMINO_TRAVERSAL_STRATEGY, TraversalStrategy.SPIRAL)))));
        long s5 = rnd.nextLong();
        Random rr = new Random(s5);
        int[] k14 = randomKinds(rr, 14);
        boolean[] d14 = randomDeco(rr, 14);
        long m14 = rr.nextLong();
        out.add(new Spec("multi14", () -> multi(m14, k14, d14, 4, 320), null, false, List.of(new Factor("default", g -> { }),
                new Factor("aspect2_5", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 2.5)),
                new Factor("aspect0_4", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 0.4)))));
        int[] k25 = randomKinds(rr, 25);
        boolean[] d25 = randomDeco(rr, 25);
        long m25 = rr.nextLong();
        out.add(new Spec("multi25", () -> multi(m25, k25, d25, 5, 330), null, false, DEFAULT_ONLY));
        long s6 = rnd.nextLong();
        out.add(new Spec("bends", () -> bends(s6), null, true, List.of(new Factor("default", g -> { }),
                new Factor("thickness3", g -> allEdges(g, e -> e.setProperty(CoreOptions.EDGE_THICKNESS, 3.0))),
                new Factor("thickMixed", g -> {
                    int[] k = {0};
                    allEdges(g, e -> e.setProperty(CoreOptions.EDGE_THICKNESS, 1.0 + (k[0]++ % 4) * 2.5));
                }),
                new Factor("junctions", g -> allEdges(g, e -> {
                    if (e.getIdentifier().endsWith("0")) {
                        KVectorChain jp = new KVectorChain();
                        jp.add(new KVector(e.getSections().get(0).getStartX() + 10, e.getSections().get(0).getStartY() + 10));
                        jp.add(new KVector(e.getSections().get(0).getEndX() - 10, e.getSections().get(0).getEndY() + 10));
                        e.setProperty(CoreOptions.JUNCTION_POINTS, jp);
                    }
                })))));
        out.add(new Spec("extShared", DiscoVectors::extShared, GRAPH_ID, true, all.subList(0, 1)));
        out.add(new Spec("extSharedInOut", DiscoVectors::extSharedInOut, GRAPH_ID, true, all.subList(0, 1)));
        out.add(new Spec("extAllDirs", DiscoVectors::extAllDirs, GRAPH_ID, true, List.of(new Factor("default", g -> { }),
                new Factor("highCorner", g -> g.setProperty(PolyominoOptions.POLYOMINO_HIGH_LEVEL_SORT,
                        HighLevelSortingCriterion.CORNER_CASES_THAN_SINGLE_SIDE_LAST)),
                new Factor("aspect2_5", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 2.5)),
                new Factor("aspect0_4", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 0.4)))));
        out.add(new Spec("extBoundaryWestInRange", () -> extBoundary(PortSide.WEST, 169.0), GRAPH_ID, true, DEFAULT_ONLY));
        out.add(new Spec("extBoundaryNorthInRange", () -> extBoundary(PortSide.NORTH, 219.0), GRAPH_ID, true, DEFAULT_ONLY));
        out.add(new Spec("corpus20", DiscoVectors::loadCorpus, null, true, List.of(new Factor("default", g -> { }),
                new Factor("aspect2_5", g -> g.setProperty(CoreOptions.ASPECT_RATIO, 2.5)))));
        out.add(new Spec("noSection", () -> noSection(), null, true, DEFAULT_ONLY));
        return out;
    }

    /** Eight identical single-node components (ties in every comparator: the stable sorts decide the order). */
    static ElkNode identical() {
        ElkNode root = newRoot();
        for (int i = 0; i < 8; i++) {
            ElkNode n = node(root, "n" + i, (i % 4) * 120, (i / 4) * 120, 40, 30);
            label(n, "ln" + i, "same", 0, 32);
        }
        return root;
    }

    /** Edges with several bends: collinear bends and a zero-length segment (the non-finite intersection arm of getContour), a self loop,
     * a back edge and a multi edge. */
    static ElkNode bends(long seed) {
        Random r = new Random(seed);
        ElkNode root = newRoot();
        ElkNode a = node(root, "a", 20, 20, 40, 30), b = node(root, "b", 200, 25, 40, 30), c = node(root, "c", 120, 140, 30, 30);
        edge("e0", a, b, 60, 35, 100, 35, 140, 35, 200, 40);
        edge("e1", b, c, 220, 55, 220, 55, 220, 100, 150, 155);
        edge("e2", c, a, 120, 155, 60, 200, 30, 120, 40, 50);
        edge("e3", a, a, 40, 20, 40, -10, 80, -10, 80, 35, 60, 35);
        edge("e4", a, b, 60, 40, 130, 70, 200, 45);
        ElkNode d = node(root, "d", 500, 30 + r.nextInt(20), 60, 40);
        ElkNode e = node(root, "e", 600, 200, 50, 40);
        edge("e5", d, e, 560, 50, 580, 50, 580, 140, 600, 140, 600, 220, 600, 220);
        node(root, "f", 450, 300, 30, 30);
        return root;
    }

    /** Components whose edges have no section at all (firstEdgeSection creates one at (0,0)-(0,0)). */
    static ElkNode noSection() {
        ElkNode root = newRoot();
        ElkNode a = node(root, "a", 20, 20, 40, 30), b = node(root, "b", 140, 60, 40, 30), c = node(root, "c", 300, 20, 30, 30);
        edge("e0", a, b);
        edge("e1", b, c);
        node(root, "d", 400, 100, 30, 30);
        return root;
    }

    static ElkNode loadCorpus() {
        try {
            return ElkGraphJson.forGraph(Files.readString(REPO.resolve(CORPUS_FILE), StandardCharsets.UTF_8)).toElk();
        } catch (IOException e) {
            throw new DiscoVectors.Bug("cannot read " + CORPUS_FILE + ": " + e);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Throw rows

    static List<Spec> throwsSpecs() {
        List<Spec> l = new ArrayList<>();
        l.add(new Spec("rootPortEdge", DiscoVectors::rootPortEdge, null, false, DEFAULT_ONLY));
        l.add(new Spec("hyperedge", DiscoVectors::hyperedge, null, false, DEFAULT_ONLY));
        l.add(new Spec("extOutOfGridWest", () -> extBoundary(PortSide.WEST, 169.5), GRAPH_ID, false, DEFAULT_ONLY));
        l.add(new Spec("extOutOfGridNorth", () -> extBoundary(PortSide.NORTH, 219.5), GRAPH_ID, false, DEFAULT_ONLY));
        l.add(new Spec("negativeAspect", () -> multi(11, new int[] {1, 2}, new boolean[] {false, false}, 2, 300), null, false,
                List.of(new Factor("negativeAspect", g -> g.setProperty(CoreOptions.ASPECT_RATIO, -1.0)))));
        return l;
    }

    /**
     * One 70x70 node alone in g with spacing 20 (a 90x90 component) and one extension edge whose far side ends exactly on the
     * component's border. computeCellSize gives l = 10 exactly for a lone 90x90 component, so pHeight (or pWidth) is 9 and the
     * extension's last cell index is 9: DCPolyomino.addExtensionsToPoly blocks one cell past the grid (weaklyBlockArea).
     * along = 169.5 (west, 100 + 69.5) or 219.5 (north, 150 + 69.5) is the exact case; one half unit less is the last in-range one.
     */
    static ElkNode extBoundary(PortSide side, double along) {
        ElkNode root = extRoot();
        ElkNode g = extGraph(root);
        ElkNode c = node(g, "c0", 150, 100, 70, 70);
        ElkPort p = gPort(g, "p0", side, along);
        if (side == PortSide.WEST) {
            edge("x0", p, c, 0, along, 150, along);
        } else {
            edge("x0", p, c, along, 0, along, 100);
        }
        return root;
    }

    /** A parent-port edge on a root without a parent: sameHierarchyLevel dereferences the parentless root's getParent(). */
    static ElkNode rootPortEdge() {
        ElkNode root = newRoot();
        root.setDimensions(200, 100);
        ElkPort p = port(root, "rp", -8, 40, 8, 8, PortSide.WEST);
        ElkNode a = node(root, "a", 60, 30, 40, 30);
        edge("e0", p, a, 0, 44, 60, 45);
        return root;
    }

    /** An edge with two sources: ElkGraphUtil.getSourceNode rejects a non-simple edge. */
    static ElkNode hyperedge() {
        ElkNode root = newRoot();
        ElkNode a = node(root, "a", 20, 20, 40, 30), b = node(root, "b", 120, 20, 40, 30), c = node(root, "c", 70, 120, 40, 30);
        ElkEdge e = ElkGraphUtil.createHyperedge(List.of(a, b), List.of(c));
        e.setIdentifier("e0");
        ElkEdgeSection sec = ElkGraphUtil.createEdgeSection(e);
        sec.setStartLocation(40, 35);
        sec.setEndLocation(85, 135);
        return root;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Export, labels, JSON helpers

    static String export(ElkNode root) {
        return strictNumbers(ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false)
                .omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false).toJson());
    }

    /** Gson's lenient writer emits non-finite doubles as bare tokens, which is not JSON: Infinity, -Infinity and NaN in
     * number-token positions become the strings "Infinity", "-Infinity" and "NaN". */
    static String strictNumbers(String json) {
        StringBuilder out = new StringBuilder(json.length() + 16);
        boolean inString = false;
        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                out.append(ch);
                if (ch == '\\') {
                    out.append(json.charAt(++i));
                } else if (ch == '"') {
                    inString = false;
                }
            } else if (ch == '"') {
                inString = true;
                out.append(ch);
            } else if (ch == ':' || ch == ',' || ch == '[') {
                out.append(ch);
                int j = i + 1;
                while (j < json.length() && Character.isWhitespace(json.charAt(j))) {
                    out.append(json.charAt(j++));
                }
                i = j - 1;
                for (String t : NON_FINITE) {
                    if (json.startsWith(t, j) && !Character.isLetterOrDigit(json.charAt(j + t.length()))) {
                        out.append('"').append(t).append('"');
                        i = j + t.length() - 1;
                        break;
                    }
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    /** Strict parse: bare NaN/Infinity, trailing garbage and malformed tokens fail. */
    static void strictParse(String json) throws IOException {
        JsonReader r = new JsonReader(new StringReader(json));
        r.skipValue();
        if (r.peek() != JsonToken.END_DOCUMENT) {
            throw new DiscoVectors.Bug("trailing content after the JSON document");
        }
    }

    static void verifyCorpus() throws Exception {
        for (String line : DiscoVectors.CORPUS_TABLE.split("\n")) {
            String l = line.strip();
            if (l.isEmpty()) {
                continue;
            }
            String sha = l.substring(0, l.indexOf("  "));
            Path p = REPO.resolve(l.substring(l.indexOf("repo:") + 5));
            String actual = sha256(p);
            if (!actual.equals(sha)) {
                throw new DiscoVectors.Bug("model " + p + " has sha256 " + actual + ", the table says " + sha);
            }
        }
    }

    static String sha256(Path p) throws Exception {
        byte[] d = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p));
        StringBuilder sb = new StringBuilder();
        for (byte b : d) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /** 16 hex digits of Double.doubleToLongBits (raw bits; a NaN would be the canonical 7ff8000000000000, #72); the guard rejects a NaN. */
    static String hex(double d) {
        if (Double.isNaN(d)) {
            throw new IllegalStateException("NaN in a recorded value");
        }
        return "\"" + String.format("%016x", Double.doubleToLongBits(d)) + "\"";
    }

    static String q(String s) {
        StringBuilder sb = new StringBuilder();
        str(sb, s);
        return sb.toString();
    }

    static void str(StringBuilder sb, String s) {
        if (s == null) {
            sb.append("null");
            return;
        }
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        sb.append('"');
    }
}
