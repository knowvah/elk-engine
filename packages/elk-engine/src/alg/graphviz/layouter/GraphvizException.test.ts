// SPDX-License-Identifier: EPL-2.0
// Expected values from GraphvizException.java at the pin: a RuntimeException with the constructors (String) and
// (String, Throwable).
import { describe, expect, it } from 'vitest';
import { Exception } from '../../../java/lang/Exception.js';
import { RuntimeException } from '../../../java/lang/RuntimeException.js';
import { GraphvizException } from './GraphvizException.js';

const MESSAGE = 'Graphviz error: boom';

describe('GraphvizException', () => {
  it('extends RuntimeException, so the Java parent chain catches it', () => {
    expect(Object.getPrototypeOf(GraphvizException)).toBe(RuntimeException);
    const e = new GraphvizException(MESSAGE);
    expect(e).toBeInstanceOf(RuntimeException);
    expect(e).toBeInstanceOf(Exception);
    expect(e).toBeInstanceOf(Error);
    expect(e.name).toBe('GraphvizException');
  });

  it('(message) keeps the message and has no cause', () => {
    const e = new GraphvizException(MESSAGE);
    expect(e.message).toBe(MESSAGE);
    expect(e.cause).toBeUndefined();
  });

  it('(message, cause) keeps both', () => {
    const cause = new Error('dot failed');
    const e = new GraphvizException(MESSAGE, cause);
    expect(e.message).toBe(MESSAGE);
    expect(e.cause).toBe(cause);
  });

  it('(message, null) keeps the null cause, as Java getCause() returns null', () => {
    const e = new GraphvizException(MESSAGE, null);
    expect(e.cause).toBeNull();
  });
});
