// SPDX-License-Identifier: EPL-2.0

/**
 * The deepest chain of suspended activations an explicit-stack loop accepts (AC6, issue #67). A Java recursion that never
 * ends (a cyclic successor structure, a node that is its own right sibling) ends in a `StackOverflowError`; the recursive
 * port ended in V8's `RangeError`. A loop over an explicit stack has no such end, so it counts the activations the Java
 * would hold and stops here. The limit bounds depth, not work: a loop over levels whose level list grows on a cyclic,
 * branching successor structure exhausts time or memory before it reaches the limit, as the Java does before its stack
 * overflows.
 *
 * Ruling of issue #167 (2026-11-24): the stand-in stays a fixed depth limit (no detection of a recursion without end), the
 * value stays 100,000 ("a good 'too big' value"), and its reasoning lives here. Every explicit-stack loop that stands in
 * for a Java recursion checks it, whether or not the recursion can run without end: a loop that stops on visited marks or
 * follows an acyclic structure is checked too, so the same input depth throws in every algorithm (mission
 * stack-depth-ruling, D1). Loops that are iterative in the Java too, and recursions the port keeps verbatim (V8 throws
 * there itself), do not check.
 *
 * Why 100,000: it lies above every depth the oracle (the JVM's default 2 MB stack on the case thread) has been seen to lay
 * out, so an input the oracle lays out never meets it. Measured: trees (#67) 15,000 deep, which scales to about 60,000 on
 * an 8 MB main thread; force and stress paths (#70) 16,000 completed, 17,000 overflowed; disco 40,000 completed, 44,000
 * overflowed; spore (#76) sporeOverlap 9,750 completed, 10,000 overflowed, sporeCompaction 4,000 completed, 5,000
 * overflowed; the tree options of #166 at most 10,000; and the probes of #167 at 100,002 activations, where every layered
 * cycle breaker, layerer, intermediate-processor and placer recursion they reached overflowed (the deepest completed:
 * `LongestPathLayerer.visit` at 20,000). A warm JVM goes deeper than a cold one, so these are the deepest runs seen, not
 * fixed limits; 100,000 leaves a factor of more than two over the deepest.
 *
 * Why not 1,000,000: a recursion without end runs to the limit before it throws, and the cost grows with it. At 1,000,000
 * a cyclic vertiflex case took about 4 s and over 500 MB to throw, and the vertiflex part of the tree sweep went from 8 s
 * to 733 s.
 *
 * What it costs: a legitimate input whose recursion is deeper than 100,000 activations throws `RangeError` in the port.
 * The recursive Java would have thrown `StackOverflowError` on it much earlier, so no input the oracle lays out is lost.
 */
export const MAX_STACK_DEPTH = 100_000;

/** V8's message for stack exhaustion, which the recursive port threw. */
export const STACK_OVERFLOW_MESSAGE = 'Maximum call stack size exceeded';

/**
 * Java's `StackOverflowError` for a recursion run on an explicit stack: throws when `depth`, the number of activations the
 * Java recursion would hold at this point (the frames of the explicit stack, or the iterations of a loop that replaces a
 * tail call), exceeds {@link MAX_STACK_DEPTH}. A site may count a few activations fewer than the Java holds: a leaf that
 * pushes no frame (the vertiflex placements, `HighDegreeNodeLayeringProcessor.isTreeRoot`), or the last, empty-level
 * activation of a tail-call loop that ends instead. The difference is at most one or two activations against the limit.
 * Each site's tests complete at `MAX_STACK_DEPTH` activations and throw at `MAX_STACK_DEPTH + 2`: that pins a count one
 * or more too high, or two or more too low, but not one too low. Nothing in scope catches the Java error, so it is the
 * plain `RangeError` of V8's own stack exhaustion (AD-16b).
 *
 * Where a site checks: a frame loop checks right after it opens the frame of an activation, when the frame's entry (a
 * visited mark, a node id, a result list entry) has already run; the Java throws on entering the callee, before its body.
 * The entry of that one activation is the only difference, and no code observes it: nothing catches the error, so the
 * layout ends there. A loop that replaces a tail call checks at the top of each iteration, before the body, and a stack
 * of pending children checks at the pop that enters the activation (`HighDegreeNodeLayeringProcessor.moveTree`).
 *
 * @throws RangeError with {@link STACK_OVERFLOW_MESSAGE} for a `depth` above {@link MAX_STACK_DEPTH}. Java throws
 *     `StackOverflowError`, at the JVM's own, lower limit. Lay out a graph with shorter paths or fewer levels; a larger
 *     `--stack-size` does not move this limit (the reasoning is at {@link MAX_STACK_DEPTH}).
 * @see https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/StackOverflowError.html
 */
export function checkStackDepth(depth: number): void {
  if (depth > MAX_STACK_DEPTH) {
    throw new RangeError(STACK_OVERFLOW_MESSAGE);
  }
}
