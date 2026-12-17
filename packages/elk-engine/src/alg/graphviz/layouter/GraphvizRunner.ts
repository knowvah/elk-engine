// SPDX-License-Identifier: EPL-2.0

/**
 * Runs Graphviz as `dot -q -y -K<command>` (default output format) on `dot` and returns its standard output.
 *
 * Port-local, with no Java counterpart: it replaces the Graphviz process that `GraphvizTool` starts in ELK (AD-17
 * point 2, the injected-runner ruling of #177).
 *
 * - `dot` is exactly what ELK writes to the process: the serialized DOT model followed by one `'\n'`. It is data for
 *   Graphviz's standard input, never part of a command line.
 * - `command` is the `-K` value: `dot`, `neato`, `fdp`, `twopi` or `circo`. It stays `string`, as D2 fixed it, until
 *   #247 decides the public surface; a union of those five names is the candidate then.
 * - The answer must be what that command line prints: `-y` (inverted y axis) and `-q` (no warnings) included, since the
 *   layout transfer reads the coordinates as such; `tools/vectors/graphviz-layouter-output/` holds reference answers.
 * - It returns a string, synchronously (never a `Promise`); anything else raises a `GraphvizException` naming this
 *   contract.
 * - A Graphviz failure is reported by throwing with a non-empty message; `GraphvizTool` turns the throw into a
 *   `GraphvizException("Graphviz error: …")` holding the first 512 characters of its message, with the throw itself,
 *   untruncated, as `cause` (it may carry stderr text or host paths: do not forward it to an external client). A throw
 *   with an empty message, or an empty answer, ends as "No output from the Graphviz process…", whose timeout advice is
 *   ELK's text: the runner owns any timeout, so a timeout should throw with a message.
 * - A runner that starts a process passes `command` and the flags as an argument array, not through a shell, and
 *   bounds the process itself (a timeout, a cap on the output): the call is synchronous and the library cannot
 *   interrupt it.
 * - The answer is trusted, as the Java trusts Graphviz: an unknown element name or a non-finite coordinate is not
 *   checked, and fails or propagates as it does on the JVM.
 */
export type GraphvizRunner = (dot: string, command: string) => string;
