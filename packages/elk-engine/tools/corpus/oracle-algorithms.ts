// SPDX-License-Identifier: EPL-2.0
import { spawnSync } from 'node:child_process';
import { isStringArray } from './sweep-oracle.js';

const MAX_BUFFER = 64 * 1024 * 1024;

/** Covers a cold compile of the harness on a loaded machine; the listing itself takes seconds. */
const LIST_TIMEOUT_MS = 5 * 60_000;

function parseAlgorithms(stdout: string): string[] {
  let parsed: unknown;
  let cause: unknown;
  try {
    parsed = JSON.parse(stdout);
  } catch (err: unknown) {
    cause = err;
  }
  if (!isStringArray(parsed)) throw new Error(`Unexpected --list-algorithms output: ${stdout}`, { cause });
  return parsed;
}

/** The full ids that the oracle lists; `script` is the path of `tools/oracle/run.sh`. */
export function listAlgorithms(script: string, timeoutMs = LIST_TIMEOUT_MS): string[] {
  const run = spawnSync(script, ['--list-algorithms'], {
    encoding: 'utf8',
    maxBuffer: MAX_BUFFER,
    timeout: timeoutMs,
  });
  if (run.error !== undefined) {
    throw new Error(`run.sh --list-algorithms failed: ${run.error.message}`, { cause: run.error });
  }
  // Code review: the error text embeds unbounded child output. Revisit if run.sh prints large diagnostics.
  if (run.status !== 0) {
    throw new Error(`run.sh --list-algorithms failed (${run.status ?? run.signal}): ${run.stderr}`);
  }
  return parseAlgorithms(run.stdout);
}
