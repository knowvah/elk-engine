// SPDX-License-Identifier: EPL-2.0
// The runner of the TS corpus sweep (#254): it starts `dot` as ELK's `GraphvizTool` does. With the answers of the oracle
// sweep (tools/oracle/graphviz/recorded-dot.mjs) both sides of a case get the same Graphviz answer to the same request, so
// the comparison keeps AD-4's 1e-6.
import { spawnSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import path from 'node:path';
import type { GraphvizRunner } from '../../src/alg/graphviz/layouter/GraphvizRunner.js';
import { PACKAGE_ROOT } from '../repo-root.js';

/** The Graphviz version of the oracle; `run.sh` refuses another one too. */
const VERSION_FILE = path.join(PACKAGE_ROOT, 'tools', 'oracle', 'graphviz', 'VERSION');
const RECORDED_DOT = path.join(PACKAGE_ROOT, 'tools', 'oracle', 'graphviz', 'dot');

/** The directory of the answers inside a sweep directory. */
export const GRAPHVIZ_ANSWERS_DIR = 'graphviz';

/** recorded-dot.mjs stops the real `dot` after 60 s and needs time to say so. */
const PROCESS_TIMEOUT_MS = 65_000;
const MAX_BUFFER = 256 * 1024 * 1024;
const VERSION_LINE = /^dot - graphviz version (\S+)/;

function checkVersion(executable: string): void {
  const pinned = readFileSync(VERSION_FILE, 'utf8').trim();
  const run = spawnSync(executable, ['-V'], { encoding: 'utf8', timeout: PROCESS_TIMEOUT_MS });
  if (run.error !== undefined)
    throw new Error(`cannot run ${executable} -V: ${run.error.message}`, { cause: run.error });
  const found = VERSION_LINE.exec(run.stderr)?.[1];
  if (found !== pinned)
    throw new Error(`the oracle pins Graphviz ${pinned}, but ${executable} is ${found ?? 'unknown'}`);
}

/**
 * Runs `<executable> -q -y -K<command>`. As in ELK, the error stream counts only when there is no output. The version is
 * checked on the first call, so a sweep without a Graphviz case needs no Graphviz.
 *
 * @param answersDir the answers of the oracle sweep; without it every request goes to `executable`
 */
export function graphvizProcess(answersDir?: string, executable = 'dot'): GraphvizRunner {
  const program = answersDir === undefined ? executable : RECORDED_DOT;
  const env = { ...process.env, GRAPHVIZ_ANSWERS_DIR: answersDir, GRAPHVIZ_REAL_DOT: executable };
  let checked = false;
  return (dot, command) => {
    if (!checked) checkVersion(executable);
    checked = true;
    const run = spawnSync(program, ['-q', '-y', `-K${command}`], {
      input: dot,
      env,
      encoding: 'utf8',
      timeout: PROCESS_TIMEOUT_MS,
      maxBuffer: MAX_BUFFER,
    });
    if (run.error !== undefined) throw new Error(`dot failed: ${run.error.message}`, { cause: run.error });
    if (run.stdout === '') throw new Error(run.stderr);
    return run.stdout;
  };
}
