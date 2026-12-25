// SPDX-License-Identifier: EPL-2.0
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException.js';
import { Command } from '../dot/transform/Command.js';
import { GraphvizException } from './GraphvizException.js';
import type { GraphvizRunner } from './GraphvizRunner.js';

/** `InputStream.read()`'s end-of-stream value. */
const EOF = -1;
const OPEN_BRACE = 0x7b; // '{'
const CLOSE_BRACE = 0x7d; // '}'
const BACKSLASH = 0x5c; // '\\'
const LINE_FEED = 0x0a; // '\n'
const CARRIAGE_RETURN = 0x0d; // '\r'

/**
 * The two members of `java.io.InputStream` that `GraphvizStream` calls. `read()` gives the next UTF-16 code unit, or
 * `-1` at the end; `available()` gives how many can be read without blocking.
 *
 * @internal
 */
export interface InputStream {
  read(): number;
  available(): number;
}

/**
 * Port-local, no Java class: the runner's standard output as a stream, in place of `process.getInputStream()`. All of
 * it is there at once, so `available()` is the number of characters left.
 */
class StringInputStream implements InputStream {
  readonly #text: string;
  #pos = 0;

  constructor(text: string) {
    this.#text = text;
  }

  read(): number {
    return this.#pos < this.#text.length ? this.#text.charCodeAt(this.#pos++) : EOF;
  }

  available(): number {
    return this.#text.length - this.#pos;
  }
}

/**
 * A specialized input stream for reading data from the Graphviz process.
 *
 * Java's private static nested class, exported only so its tests can drive it over a pipe whose `available()` is 0
 * before the end, as a process pipe can be. Java reads bytes; here the units are UTF-16 code units. Every character
 * compared is ASCII, which UTF-8 never encodes inside a multi-byte sequence, so the filter keeps and drops the same
 * characters. `depth` cannot overflow: a string is shorter than 2^31 code units.
 *
 * @internal
 * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/GraphvizTool.java
 */
export class GraphvizStream implements InputStream {
  /** the stream of process data output. */
  readonly #stream: InputStream;
  /** how many opening curly braces have been read that haven't closed yet. */
  #depth = 0;
  /** how many graphs have been completely processed. */
  #finished = 0;
  /** buffered character to return on the next read. */
  #buf = -1;

  /**
   * Create a Graphviz input stream.
   *
   * @param thestream the process stream to read from
   */
  constructor(thestream: InputStream) {
    this.#stream = thestream;
  }

  read(): number {
    if (this.#buf >= 0) {
      const c = this.#buf;
      this.#buf = -1;
      return c;
    }
    // don't block if we already finished reading a graph
    if (this.#finished > 0 && this.#stream.available() === 0) {
      return EOF;
    }

    // track the opening and closing braces while reading the stream
    let c = this.#stream.read();
    if (c === OPEN_BRACE) {
      this.#depth++;
    } else if (c === CLOSE_BRACE) {
      this.#depth--;
      if (this.#depth === 0) {
        this.#finished++;
      }
    } else if (c === BACKSLASH) {
      c = this.#discardEscapedLineBreak(c);
    }
    return c;
  }

  /**
   * The `c == '\\'` branch of `read()`, split out only for the complexity limit (CCN 10), statements in Java order.
   *
   * @param backslash the backslash just read
   * @returns the character `read()` returns
   */
  #discardEscapedLineBreak(backslash: number): number {
    let c = backslash;
    // discard any line breaks that have been escaped
    this.#buf = this.#stream.read();
    if (this.#buf === LINE_FEED || this.#buf === CARRIAGE_RETURN) {
      c = this.#stream.read();
      if (this.#buf === CARRIAGE_RETURN && c === LINE_FEED) {
        c = this.#stream.read();
      }
      this.#buf = -1;
    }
    return c;
  }

  available(): number {
    return this.#stream.available();
  }
}

/**
 * Port-local, no Java counterpart: the text of a runner throw, standing for the process's error stream. An `Error`, or
 * any object with a string `message`, gives that message; any other value its `String()` text, or
 * `Object.prototype.toString`'s when `String()` itself throws (a null-prototype object).
 *
 * @param exception the value the runner threw
 * @returns the text `run` reads as the error stream
 */
function errorText(exception: unknown): string {
  if (exception instanceof Error) {
    return exception.message;
  }
  if (
    typeof exception === 'object' &&
    exception !== null &&
    'message' in exception &&
    typeof exception.message === 'string'
  ) {
    return exception.message;
  }
  try {
    return String(exception);
  } catch {
    return Object.prototype.toString.call(exception);
  }
}

/**
 * Port-local, no Java counterpart: observes the promise of an async runner, whose answer `run` has already refused.
 * Without a handler its later rejection would be unhandled, which ends a Node.js process by default.
 *
 * @param output what the runner returned instead of a string
 */
function ignoreRejection(output: unknown): void {
  Promise.resolve(output).catch(() => {
    // Dropped on purpose: the caller has the GraphvizException that names the broken contract.
  });
}

/**
 * Handler for accessing Graphviz, here through an injected runner in place of a separate process (AD-17 point 2,
 * mission graphviz-layouter D2/D3).
 *
 * Kept from the Java: the constructor's command check, `MAX_ERROR_OUTPUT` and the `"Graphviz error: "` message of
 * `cleanup`, and `GraphvizStream`. `run` stands in for `initialize()`, `input()` and `output()`: it hands the DOT text
 * to the runner and returns the runner's output as read through `GraphvizStream`. The process, the watchdog, the
 * timeouts, the PATH scan, the preferences, `exitValueError` and `cleanup` itself are omitted: the runner owns them.
 *
 * @author msp
 * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/GraphvizTool.java
 */
export class GraphvizTool {
  /** maximal number of characters to read from error stream. */
  static readonly #MAX_ERROR_OUTPUT = 512;

  /** the command that is used to create the process. */
  readonly #command: Command;
  /** port-local: runs Graphviz in place of the process. */
  readonly #runner: GraphvizRunner;
  /**
   * port-local: the runner throw the last {@link run} read as an empty error stream, else `undefined`. `run` resets it
   * and the caller reads it right after, both synchronously, so one layout never sees another's value.
   */
  #emptyErrorCause: unknown = undefined;

  /**
   * Create a Graphviz tool instance for the given command.
   *
   * @param thecommand a Graphviz command
   * @param runner runs Graphviz on a DOT text (D2)
   */
  constructor(thecommand: Command, runner: GraphvizRunner) {
    if (thecommand === Command.INVALID) {
      throw new IllegalArgumentException('Invalid Graphviz command.');
    }
    this.#command = thecommand;
    this.#runner = runner;
  }

  /**
   * Runs Graphviz on `dot` and returns its output as `GraphvizStream` delivers it to the parser: escaped line breaks
   * dropped, read up to the end.
   *
   * A runner throw stands for a non-empty error stream. Like `cleanup(Cleanup.ERROR)`, it becomes a
   * `GraphvizException("Graphviz error: " + …)` holding at most the first 512 characters of the message (the text of
   * `errorText`). An empty message is an empty error stream: no exception, and an empty output for the caller's checks;
   * the throw is kept for {@link emptyErrorCause}, so the caller's "No output" exception can carry it.
   *
   * Port-local, with no Java input to mirror: a runner that returns anything but a string (a `Promise` from an async
   * runner, `undefined`) raises a `GraphvizException` that names the contract.
   *
   * @param dot the DOT text, as written to the process
   * @returns the filtered output
   */
  run(dot: string): string {
    this.#emptyErrorCause = undefined;
    let output: unknown;
    try {
      output = this.#runner(dot, this.#command.toString());
    } catch (exception) {
      const error = errorText(exception).substring(0, GraphvizTool.#MAX_ERROR_OUTPUT);
      if (error.length > 0) {
        // an error output could be read from Graphviz, so display that to the user
        throw new GraphvizException(`Graphviz error: ${error}`, exception);
      }
      this.#emptyErrorCause = exception;
      output = '';
    }
    if (typeof output !== 'string') {
      ignoreRejection(output);
      throw new GraphvizException(
        `The Graphviz runner must return a string synchronously, but returned ${output === null ? 'null' : typeof output}.`,
      );
    }
    const stream = new GraphvizStream(new StringInputStream(output));
    let filtered = '';
    for (let c = stream.read(); c !== EOF; c = stream.read()) {
      filtered += String.fromCharCode(c);
    }
    return filtered;
  }

  /**
   * Port-local: the runner throw that the last {@link run} read as an empty error stream (an empty message), or
   * `undefined` when there was none.
   *
   * @returns the swallowed throw, for the cause of the caller's "No output" exception
   */
  emptyErrorCause(): unknown {
    return this.#emptyErrorCause;
  }
}
