// SPDX-License-Identifier: EPL-2.0
// How a stand-in for `dot` reads the request that ELK's GraphvizTool writes. Used by recorded-dot.mjs beside this file and
// by tools/vectors/graphviz-fake-dot.mjs. It cannot read to EOF: GraphvizLayoutProvider.writeDotGraph flushes the request
// and never closes the stream.
import fs from 'node:fs';

const STDIN = 0;
const CHUNK = 65536;
const QUOTE = 0x22;
const BACKSLASH = 0x5c;
const OPEN = 0x7b;
const CLOSE = 0x7d;
const NEWLINE = 0x0a;

/**
 * Reads stdin up to the closing brace at depth 0 (outside strings) and the newline after it. `complete` is false when
 * EOF came first.
 */
export function readRequest() {
  const parts = [];
  const buf = Buffer.alloc(CHUNK);
  let depth = 0;
  let inString = false;
  let escaped = false;
  let closed = false;
  for (;;) {
    const got = fs.readSync(STDIN, buf, 0, CHUNK, null);
    if (got === 0) return { bytes: Buffer.concat(parts), complete: closed };
    for (let i = 0; i < got; i++) {
      const b = buf[i];
      if (closed) {
        parts.push(Buffer.from(buf.subarray(0, b === NEWLINE ? i + 1 : i)));
        return { bytes: Buffer.concat(parts), complete: true };
      }
      if (inString) {
        if (escaped) escaped = false;
        else if (b === BACKSLASH) escaped = true;
        else if (b === QUOTE) inString = false;
      } else if (b === QUOTE) inString = true;
      else if (b === OPEN) depth++;
      else if (b === CLOSE && --depth === 0) closed = true;
    }
    parts.push(Buffer.from(buf.subarray(0, got)));
  }
}
