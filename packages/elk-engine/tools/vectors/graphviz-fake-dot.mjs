// SPDX-License-Identifier: EPL-2.0
// The `dot` that tools/vectors/graphviz-layouter-vectors.sh puts first on the recording JVM's PATH (mission
// graphviz-layouter, D6 items 2-3): org.eclipse.elk.alg.graphviz.layouter.GraphvizTool finds it in its static PATH scan
// and starts it as `dot -q -y -K<command>`. The script's wrapper runs it as `<node> graphviz-fake-dot.mjs <args>`.
// Control directory: $GRAPHVIZ_FAKE_DIR. Each start is one call; the n-th call of a row (n from 1, the first free
// call-<n>.argv, created exclusively) writes
//   call-<n>.argv     its arguments after the program name, one per line;
//   call-<n>.request  the bytes it read from stdin: up to the `}` that closes depth 0 outside double-quoted strings
//                     (a backslash escapes the next byte inside a string), plus the next byte if it is `\n`.
// It does not read to EOF: GraphvizLayoutProvider.writeDotGraph writes the request and '\n' and flushes, but never
// closes the process's stdin (the planning probe hung on an EOF read until the 20 s watchdog).
// Then it acts on line n of $GRAPHVIZ_FAKE_DIR/modes (the recorder writes one line per expected call):
//   replay <file>    stdout = the file, exit 0
//   garbage <file>   stdout = the file (unparsable DOT), exit 0
//   stderr <file>    stderr = the file, empty stdout, exit 1
//   empty            no output, exit 0
//   capture <base>   (one line serves every call) runs $GRAPHVIZ_FAKE_REAL_DOT with the same arguments on the request;
//                    exit 0: stdout is saved to <base>.dot (call 1) or <base>.call<n>.dot; otherwise stderr to the same
//                    name with .stderr. Real stdout, stderr and exit status are passed through to the JVM. A real
//                    dot killed by a signal, or GRAPHVIZ_FAKE_REAL_DOT unset, is a fault and saves nothing.
// A fault (a call with no line, an unknown mode, an unreadable file, a request cut off by EOF, a failed capture) writes
// call-<n>.fault with the reason, the same reason on stderr after "graphviz-fake-dot: ", and exits 2; the recorder
// fails the row on any .fault file, so a fault never enters the ref as a Graphviz error.
// Writes go to fds 1 and 2 with fs.writeSync: process.stdout is never touched, so the inherited pipe stays blocking
// and every byte is written before process.exit.
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';

const EXIT_ERROR = 1;
const EXIT_FAULT = 2;
const STDIN = 0;
const STDOUT = 1;
const STDERR = 2;
const CHUNK = 65536;
const QUOTE = 0x22;
const BACKSLASH = 0x5c;
const OPEN = 0x7b;
const CLOSE = 0x7d;
const NEWLINE = 0x0a;

const dir = process.env.GRAPHVIZ_FAKE_DIR;
if (!dir) {
  fs.writeSync(STDERR, 'graphviz-fake-dot: GRAPHVIZ_FAKE_DIR is not set\n');
  process.exit(EXIT_FAULT);
}

/** The first free call number; its argv file is created exclusively, so two starts never share one. */
function claimCall() {
  for (let n = 1; ; n++) {
    try {
      fs.writeFileSync(path.join(dir, `call-${n}.argv`), process.argv.slice(2).join('\n'), { flag: 'wx' });
      return n;
    } catch (e) {
      if (e.code !== 'EEXIST') throw e;
    }
  }
}

/** Records a fault of call n (see the header) and returns the exit status. */
function fault(n, reason) {
  fs.writeFileSync(path.join(dir, `call-${n}.fault`), reason);
  fs.writeSync(STDERR, `graphviz-fake-dot: ${reason}\n`);
  return EXIT_FAULT;
}

/**
 * Reads stdin up to the closing brace at depth 0 (outside strings) and the newline after it. `complete` is false when
 * EOF came first.
 */
function readRequest() {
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

function modeOf(n) {
  const file = path.join(dir, 'modes');
  const lines = fs.existsSync(file)
    ? fs
        .readFileSync(file, 'utf8')
        .split('\n')
        .filter((l) => l !== '')
    : [];
  if (lines.length > 0 && lines[0].startsWith('capture ')) return lines[0];
  return lines[n - 1];
}

function capture(base, n, request) {
  const real = process.env.GRAPHVIZ_FAKE_REAL_DOT;
  if (!real) return fault(n, 'capture mode: GRAPHVIZ_FAKE_REAL_DOT is not set');
  const run = spawnSync(real, process.argv.slice(2), { input: request, maxBuffer: 1 << 30 });
  if (run.error) return fault(n, `capture mode: cannot run ${real}: ${run.error.message}`);
  if (run.status === null) return fault(n, `capture mode: ${real} was killed by ${run.signal}`);
  const name = n === 1 ? base : `${base}.call${n}`;
  if (run.status === 0) fs.writeFileSync(`${name}.dot`, run.stdout);
  else fs.writeFileSync(`${name}.stderr`, run.stderr);
  fs.writeSync(STDOUT, run.stdout);
  fs.writeSync(STDERR, run.stderr);
  return run.status;
}

/** The bytes of a fixture file, or null when it cannot be read. */
function fixtureBytes(file) {
  try {
    return fs.readFileSync(file);
  } catch {
    return null;
  }
}

function act(n, request) {
  const line = modeOf(n);
  if (line === undefined) return fault(n, `no mode for call ${n}`);
  const space = line.indexOf(' ');
  const mode = space < 0 ? line : line.slice(0, space);
  const arg = space < 0 ? '' : line.slice(space + 1);
  const bytes = mode === 'replay' || mode === 'garbage' || mode === 'stderr' ? fixtureBytes(arg) : undefined;
  if (bytes === null) return fault(n, `cannot read ${arg}`);
  switch (mode) {
    case 'replay':
    case 'garbage':
      fs.writeSync(STDOUT, bytes);
      return 0;
    case 'stderr':
      fs.writeSync(STDERR, bytes);
      return EXIT_ERROR;
    case 'empty':
      return 0;
    case 'capture':
      return capture(arg, n, request);
    default:
      return fault(n, `unknown mode ${line}`);
  }
}

const n = claimCall();
const request = readRequest();
fs.writeFileSync(path.join(dir, `call-${n}.request`), request.bytes);
process.exit(request.complete ? act(n, request.bytes) : fault(n, 'stdin ended before the request closed'));
