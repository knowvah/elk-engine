// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { KVector } from '../../src/core/math/KVector.js';
import { AssertionError } from '../../src/java/lang/AssertionError.js';
import { devAssert } from '../../src/java/lang/DevAssert.js';
import { IllegalStateException } from '../../src/java/lang/IllegalStateException.js';
import { assertionErrorOf } from './assertion-error-of.js';
import { assertionHidesThrowMismatch, portAssertionHidesThrow, portThrowSite } from './sweep-assertion-rule.js';

const NPE = 'NullPointerException';
const ROW = { id: 'a/x.elkt', class: NPE, frame: 'LongEdgeJoiner.java:125' };
const ROOT = '/repo/packages/elk-engine';
const SHIM_FRAMES = ['AssertionError: ', `    at fixtureShim (${ROOT}/src/java/lang/FixtureShim.ts:31:9)`];
const PORT_FRAME = `    at FixtureSite.run (${ROOT}/src/alg/fixture/FixtureSite.ts:125:5)`;

/** An `AssertionError` shim with `message` and the stack `frames`. */
function assertionWithStack(message: string, frames: readonly string[]): AssertionError {
  const error = new AssertionError(message);
  error.stack = frames.join('\n');
  return error;
}

describe('portAssertionHidesThrow', () => {
  it('accepts the port TypeError of a Java null dereference or index past an array', () => {
    expect(portAssertionHidesThrow(NPE, new TypeError('x'))).toBe(false);
    expect(portAssertionHidesThrow('IndexOutOfBoundsException', new TypeError('x'))).toBe(false);
  });

  it('accepts the port class the Java throws itself', () => {
    expect(portAssertionHidesThrow('IllegalStateException', new IllegalStateException('x'))).toBe(false);
  });

  it('rejects a port AssertionError where the oracle threw another class', () => {
    expect(portAssertionHidesThrow(NPE, new AssertionError('x'))).toBe(true);
  });

  it('rejects the AssertionError of a failing devAssert where the oracle threw another class', () => {
    const error = assertionErrorOf(() => {
      devAssert(() => false);
    });
    expect(portAssertionHidesThrow(NPE, error)).toBe(true);
  });

  it('accepts a port AssertionError where the oracle threw an AssertionError', () => {
    expect(portAssertionHidesThrow('AssertionError', new AssertionError('x'))).toBe(false);
  });

  it('accepts a thrown value that is not the shim, whatever its name', () => {
    const named = new Error('x');
    named.name = 'AssertionError';
    expect(portAssertionHidesThrow(NPE, named)).toBe(false);
    expect(portAssertionHidesThrow(NPE, 'AssertionError')).toBe(false);
  });
});

describe('portThrowSite', () => {
  it('names the first port frame below the java/lang shims', () => {
    expect(portThrowSite(assertionWithStack('', [...SHIM_FRAMES, PORT_FRAME]))).toBe(
      'src/alg/fixture/FixtureSite.ts:125',
    );
  });

  it('is undefined when the stack has no port frame', () => {
    expect(portThrowSite(assertionWithStack('', SHIM_FRAMES))).toBeUndefined();
  });

  it('names the source-mapped site of a real devAssert under vitest', () => {
    const error = assertionErrorOf(() => new KVector(0, 0).toRadians());
    expect(portThrowSite(error)).toMatch(/^src\/core\/math\/KVector\.ts:\d+$/);
  });
});

describe('assertionHidesThrowMismatch', () => {
  it('names the oracle frame, the port site and the message', () => {
    expect(assertionHidesThrowMismatch(ROW, assertionWithStack('bad', [...SHIM_FRAMES, PORT_FRAME]))).toBe(
      'a/x.elkt oracle threw NullPointerException (LongEdgeJoiner.java:125), ' +
        'port threw AssertionError (src/alg/fixture/FixtureSite.ts:125): bad',
    );
  });

  it('leaves out an empty message and marks a missing frame and site with -', () => {
    expect(assertionHidesThrowMismatch({ id: 'b/y.json', class: NPE }, assertionWithStack('', SHIM_FRAMES))).toBe(
      'b/y.json oracle threw NullPointerException (-), port threw AssertionError (-)',
    );
  });

  it('is undefined for a port throw that passes', () => {
    expect(assertionHidesThrowMismatch(ROW, new TypeError('x'))).toBeUndefined();
    expect(assertionHidesThrowMismatch({ ...ROW, class: 'AssertionError' }, new AssertionError('x'))).toBeUndefined();
  });
});
