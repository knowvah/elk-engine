// SPDX-License-Identifier: EPL-2.0

// Port-local, with no Java counterpart: it replaces the process that `GraphvizTool` starts (AD-17 point 2, the
// injected-runner ruling of #177). `command` stays `string` (graphviz-entry D5): narrowing it to a union of the five
// names later leaves every runner valid, widening a union would not. Reference answers for the recorded scenarios are
// in tools/vectors/graphviz-layouter-output/.

/**
 * Runs Graphviz as `dot -q -y -K<command>` (default output format) on `dot` and returns its standard output. The
 * caller supplies this function: in ELK the layouter starts the Graphviz process itself.
 *
 * - `dot` is exactly what ELK writes to the process: the graph as DOT text, followed by one more `'\n'`. It is data for
 *   Graphviz's standard input, never part of a command line. It can hold unescaped input: the `elk.font.name` of an
 *   edge label is written as it is, as in ELK, so a graph from an untrusted author can add DOT of its own.
 * - `command` is the `-K` value: `dot`, `neato`, `fdp`, `twopi` or `circo`.
 * - The answer must be what that command line prints, `-y` (inverted y axis) and `-q` (no warnings) included: the
 *   coordinates are read as such.
 * - It returns a string, synchronously (never a `Promise`); anything else raises a `GraphvizException` naming this
 *   contract.
 * - A Graphviz failure is reported by throwing with a non-empty message. The throw becomes a
 *   `GraphvizException("Graphviz error: …")` holding the first 512 characters of its message, with the throw itself,
 *   untruncated, as `cause`. Both the message and the `cause` may carry stderr text or host paths: do not forward
 *   either to an external client. A throw with an empty message, or an empty answer, ends as "No output from the
 *   Graphviz process…", whose timeout advice is ELK's text: the runner owns any timeout, so a timeout should throw
 *   with a message.
 * - A runner that starts a process passes `command` and the flags as an argument array, not through a shell, and
 *   bounds the process itself (a timeout, a cap on the output): the call is synchronous and the library cannot
 *   interrupt it.
 * - The answer is trusted, as ELK trusts Graphviz: an unknown element name or a non-finite coordinate is not checked,
 *   and fails or propagates as it does there. An answer that is not DOT ends as "Errors in Graphviz output:…", which
 *   lists every parse error with no limit on its length: cut it before you log it.
 */
export type GraphvizRunner = (dot: string, command: string) => string;
