// SPDX-License-Identifier: EPL-2.0
import { AssertionError } from '../../src/java/lang/AssertionError.js';

/** The simple class name of `java.lang.AssertionError`, as the oracle's sweep rows carry it. */
const ORACLE_ASSERTION_ERROR = 'AssertionError';

/**
 * A port stack frame in `src/` outside the `src/java/lang/` shims (`devAssert`, the `AssertionError` constructor):
 * group 1 is the source path from `src/`, group 2 the line.
 */
const PORT_FRAME = /\/(src\/(?!java\/lang\/)[^\s():]+\.ts):(\d+):\d+/;

/** The fields of a loops or compound sweep `throws` row that the mismatch line names. */
export interface OracleThrowsRow {
  readonly id: string;
  readonly class: string;
  /** The first ELK frame of the oracle's exception, `File.java:line`. */
  readonly frame?: string;
}

/**
 * Whether the port's throw on a case the oracle threw on hides the oracle's exception (#181, ruling of 2026-12-12):
 * the port threw the `AssertionError` shim, so a restored Java `assert` fired before the port reached the Java's
 * throw site, and the oracle (run without `-ea`) threw another class. Every other port throw passes the loops and
 * compound sweeps, since the port throws a `TypeError` where the Java dereferences null or indexes past an array
 * (translation rules).
 */
export function portAssertionHidesThrow(oracleClass: string, error: unknown): boolean {
  return error instanceof AssertionError && oracleClass !== ORACLE_ASSERTION_ERROR;
}

/**
 * The first port frame of `error`'s stack below the `src/java/lang/` shims, `src/<path>.ts:<line>`: the restored
 * `assert` that fired. Undefined when the stack has no such frame.
 */
export function portThrowSite(error: Error): string | undefined {
  const match = PORT_FRAME.exec(error.stack ?? '');
  return match === null ? undefined : `${match[1] ?? ''}:${match[2] ?? ''}`;
}

/**
 * The mismatch line of a `throws` row whose port throw hides the oracle's exception ({@link portAssertionHidesThrow}),
 * or undefined when the port throw passes. The line names the port's throw site, since a `devAssert` without a
 * detail throws an empty message; the `: <message>` part is left out when the message is empty.
 */
export function assertionHidesThrowMismatch(row: OracleThrowsRow, error: unknown): string | undefined {
  if (!portAssertionHidesThrow(row.class, error)) {
    return undefined;
  }
  // portAssertionHidesThrow holds only for an instance of the shim.
  const assertion = error as AssertionError;
  const message = assertion.message === '' ? '' : `: ${assertion.message}`;
  return (
    `${row.id} oracle threw ${row.class} (${row.frame ?? '-'}), ` +
    `port threw AssertionError (${portThrowSite(assertion) ?? '-'})${message}`
  );
}
