// SPDX-License-Identifier: EPL-2.0
// run.sh end to end, with a stub `npx` for vitest and the per-file check. It runs in a temporary copy of the package
// layout, never in the real tree: this test is part of the real coverage run, which owns coverage/ and its log.
import { spawnSync } from 'node:child_process';
import {
  copyFileSync,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

const PACKAGE = 'packages/elk-engine';
const RUN = 'tools/coverage-gate/run.sh';
const ROOT_LIB = 'tools/lib/repo-root.sh';
const OK = 'coverage gate: ok';
const CHECKED = 'per-file check: stub output';
const STALE = 'per-file check: stub saw a summary';
const CHECK_ERROR = 'per-file check: stub error';

const dir = mkdtempSync(path.join(tmpdir(), 'coverage-run-'));
afterAll(() => rmSync(dir, { recursive: true, force: true }));

/** Runs the gate in a new tree whose vitest and check exit with the given codes; `calls` are the `npx` arguments. */
function gate(name: string, vitest: number, check: number) {
  const root = path.join(dir, name);
  const pkg = path.join(root, PACKAGE);
  for (const file of [RUN, ROOT_LIB]) {
    mkdirSync(path.dirname(path.join(pkg, file)), { recursive: true });
    copyFileSync(path.join(PACKAGE_ROOT, file), path.join(pkg, file));
  }
  const bin = path.join(root, 'bin');
  const calls = path.join(root, 'calls.txt');
  mkdirSync(bin);
  const stub = `#!/usr/bin/env bash
echo "$*" >>"${calls}"
if [ "$1" = vitest ]; then echo "vitest stub"; exit ${vitest}; fi
echo "${CHECKED}"
if [ -f coverage/coverage-summary.json ]; then echo "${STALE}"; fi
if [ ${check} -ne 0 ]; then echo "${CHECK_ERROR}" >&2; fi
exit ${check}
`;
  writeFileSync(path.join(bin, 'npx'), stub, { mode: 0o755 });
  const env: NodeJS.ProcessEnv = { ...process.env, PATH: `${bin}${path.delimiter}${process.env['PATH'] ?? ''}` };
  for (const name of ['COVERAGE_LOG_DIR', 'COVERAGE_LOG_KEEP', 'NODE_OPTIONS', 'NODE_V8_COVERAGE']) delete env[name];
  const r = spawnSync('bash', [path.join(pkg, RUN), '--silent'], { env, encoding: 'utf8' });
  const logs = path.join(root, 'coverage-logs');
  const log = existsSync(logs) ? readdirSync(logs).map((f) => readFileSync(path.join(logs, f), 'utf8')) : [];
  return { status: r.status, stdout: r.stdout, log: log.join(''), pkg, calls: readFileSync(calls, 'utf8').split('\n') };
}

describe('tools/coverage-gate/run.sh', () => {
  it('passes when vitest and the per-file check pass, and gives the check its two files', () => {
    const r = gate('both-pass', 0, 0);
    expect(r.status).toBe(0);
    const tools = `${r.pkg}/tools/coverage-gate`;
    expect(r.calls).toEqual([
      'vitest run --coverage --silent',
      `tsx ${tools}/check.ts ${tools}/baseline.json coverage/coverage-summary.json`,
      '',
    ]);
    expect(r.log).toBe(`vitest stub\n${CHECKED}\n`);
    expect(r.stdout).toContain(`${r.log}${OK}; full log: coverage-logs/coverage-`);
  });

  it.each([1, 2])("fails with the check's exit code %i, and shows its output in the terminal and the log", (code) => {
    const r = gate(`check-${code}`, 0, code);
    expect(r.status).toBe(code);
    expect(r.stdout).toContain(CHECKED);
    expect(r.log).toContain(CHECKED);
    expect(r.stdout).toContain(`coverage gate: exit ${code}; full log: coverage-logs/coverage-`);
    expect(r.stdout).not.toContain(OK);
  });

  it.each([1, 2])(
    "keeps the check's error output in the log, and names the stage that failed, on exit code %i",
    (code) => {
      const r = gate(`check-stderr-${code}`, 0, code);
      expect(r.log).toBe(`vitest stub\n${CHECKED}\n${CHECK_ERROR}\n`);
      expect(r.stdout).toContain('coverage gate: vitest passed, the per-file check did not (its output is above)\n');
    },
  );

  it('removes the summary of an earlier run, so that the check cannot read it', () => {
    const coverage = path.join(dir, 'stale', 'coverage');
    mkdirSync(coverage, { recursive: true });
    writeFileSync(path.join(coverage, 'coverage-summary.json'), '{}');
    const r = gate('stale', 0, 0);
    expect(r.calls).toHaveLength(3);
    expect(r.log).toBe(`vitest stub\n${CHECKED}\n`);
    expect(readdirSync(coverage)).toEqual([]);
  });

  it('does not start the check when vitest fails', () => {
    const r = gate('vitest-fails', 1, 0);
    expect(r.status).toBe(1);
    expect(r.calls).toEqual(['vitest run --coverage --silent', '']);
    expect(r.stdout).toContain('coverage gate: no known failure signature; last 30 lines of the log:');
    expect(r.stdout).not.toContain(OK);
  });
});
