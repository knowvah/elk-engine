// SPDX-License-Identifier: EPL-2.0
import java.util.*; import org.eclipse.elk.alg.common.*; import org.eclipse.elk.core.math.KVector;
/** NaiveMinST with a cost function that moves the edge it measures, so that the hash map no longer finds the edge. */
public class Weights {
  static String tree(Tree<KVector> t) { StringBuilder s = new StringBuilder("" + t.node); for (Tree<KVector> c : t.children) { s.append("[").append(tree(c)).append("]"); } return s.toString(); }
  static void run(String name, int edges, ICostFunction cost, double x, String debug) { KVector a = new KVector(x, 0), b = new KVector(3, 4), c = new KVector(1, 9); Set<TEdge> set = new LinkedHashSet<>(); set.add(new TEdge(a, b)); if (edges > 1) { set.add(new TEdge(b, c)); } if (edges > 2) { set.add(new TEdge(c, new KVector(7, 7))); }
    String end; try { end = "ok " + tree(NaiveMinST.createSpanningTree(set, a, cost, debug)); } catch (Throwable t) { var s = t.getStackTrace(); end = t.getClass().getName() + ": " + t.getMessage() + " @"; int n = 0; for (var f : s) if (f.getFileName() != null && f.getFileName().startsWith("NaiveMin") && n++ < 2) end += " " + f.getFileName() + ":" + f.getLineNumber(); }
    System.out.println(name + " | " + end); }
  public static void main(String[] args) {
    ICostFunction still = e -> e.u.distance(e.v), moves = e -> { e.u.x++; return 1; }, movesFirst = e -> { if (e.u.y == 0) { e.u.x++; } return 1; };
    run("control, one edge", 1, still, 0, null); run("control, two edges", 2, still, 0, null);
    run("moves, one edge", 1, moves, 0, null); run("moves, two edges", 2, moves, 0, null); run("moves, three edges", 3, moves, 0, null); run("moves the first of two", 2, movesFirst, 0, null);
    run("NaN, one edge", 1, still, Double.NaN, null); run("NaN, two edges", 2, still, Double.NaN, null);
    run("moves, one edge, debug", 1, moves, 0, "weights-probe"); } }
