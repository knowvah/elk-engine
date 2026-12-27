// SPDX-License-Identifier: EPL-2.0
// A `dot` that asks the real one once per request (#254). Graphviz 16.1.2 is not repeatable: with `overlap=prism` the order
// of GTS's edges depends on allocation addresses, and the same request got up to 16 answers in 25 runs. So the corpus sweep
// keeps the first answer to a request, and its second oracle run and the TS sweep read that one. A request that differs in
// one byte has no answer yet and goes to the real `dot`: a port that writes another request still shows.
// Code review: revisit when the pinned Graphviz no longer triangulates with GTS (proposed upstream, graphviz!5266 to !5269); if it is repeatable
// then, both sides can start it directly.
//
//   GRAPHVIZ_ANSWERS_DIR  where the answers are, `<sha256 of the arguments and the request>.json`
//   GRAPHVIZ_REAL_DOT     the real program
//
// `dot -V` is passed on. A real `dot` that runs into the time limit, or is killed, leaves no answer and exits 2.
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { readRequest } from './read-request.mjs';

const EXIT_FAULT = 2;
const STDOUT = 1;
const STDERR = 2;
const MAX_BUFFER = 1 << 30;
/**
 * Longer than the harness's limit for a case (30 s), so a slow `dot` is a `timeout` of the case and not an exception of ELK.
 * It ends a real `dot` that hangs: when the harness stops the JVM, nothing else does.
 */
const TIMEOUT_MS = 60_000;
/** One character per byte, so any output survives the JSON. */
const BYTES = 'latin1';

function required(name) {
  const value = process.env[name];
  if (!value) fail(`${name} is not set`);
  return value;
}

function fail(reason) {
  fs.writeSync(STDERR, `recorded-dot: ${reason}\n`);
  process.exit(EXIT_FAULT);
}

function writeAll(fd, bytes) {
  for (let at = 0; at < bytes.length;) at += fs.writeSync(fd, bytes, at);
}

function finish({ status, stdout, stderr }) {
  writeAll(STDOUT, Buffer.from(stdout, BYTES));
  writeAll(STDERR, Buffer.from(stderr, BYTES));
  process.exit(status);
}

function ask(real, args, input) {
  const run = spawnSync(real, args, { input, maxBuffer: MAX_BUFFER, timeout: TIMEOUT_MS, encoding: BYTES });
  if (run.error) fail(`${real}: ${run.error.message}`);
  if (run.status === null) fail(`${real} was killed by ${run.signal}`);
  return { status: run.status, stdout: run.stdout, stderr: run.stderr };
}

/** Keeps `answer` unless another process was first, and returns the one that is kept. */
function keep(file, answer) {
  const own = `${file}.${process.pid}`;
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(own, JSON.stringify(answer));
  try {
    fs.linkSync(own, file); // unlike a rename, it fails when the file exists, and no reader sees half a file
    return answer;
  } catch (error) {
    if (error.code !== 'EEXIST') throw error;
    return JSON.parse(fs.readFileSync(file, 'utf8'));
  } finally {
    fs.unlinkSync(own);
  }
}

const args = process.argv.slice(2);
const real = required('GRAPHVIZ_REAL_DOT');
if (args.includes('-V')) finish(ask(real, args, ''));
const dir = required('GRAPHVIZ_ANSWERS_DIR');
const request = readRequest();
if (!request.complete) fail('stdin ended before the request closed');
const key = createHash('sha256').update(JSON.stringify(args)).update(request.bytes).digest('hex');
const file = path.join(dir, `${key}.json`);
finish(fs.existsSync(file) ? JSON.parse(fs.readFileSync(file, 'utf8')) : keep(file, ask(real, args, request.bytes)));
