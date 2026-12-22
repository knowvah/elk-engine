// SPDX-License-Identifier: EPL-2.0
import { chmodSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterEach, describe, expect, it } from 'vitest';
import { listAlgorithms, runsInHarness } from '../../tools/corpus/oracle-algorithms.js';

const PREFIX = 'org.eclipse.elk.';
const LAYERED = `${PREFIX}layered`;
const BOX = `${PREFIX}box`;
const GRAPHVIZ = ['circo', 'dot', 'fdp', 'neato', 'twopi'].map((name) => `${PREFIX}graphviz.${name}`);

const dirs: string[] = [];

/** A stand-in for run.sh that answers only `--list-algorithms`. */
function fakeRunScript(body: string): string {
  const dir = mkdtempSync(path.join(tmpdir(), 'oracle-algorithms-'));
  dirs.push(dir);
  const script = path.join(dir, 'run.sh');
  writeFileSync(script, `#!/usr/bin/env bash\n[ "$*" = "--list-algorithms" ] || exit 9\n${body}\n`);
  chmodSync(script, 0o755);
  return script;
}

/** The `Error` that `action` throws. */
function failureOf(action: () => unknown): Error {
  try {
    action();
  } catch (err: unknown) {
    if (err instanceof Error) return err;
  }
  throw new Error('expected an Error to be thrown');
}

afterEach(() => {
  for (const dir of dirs.splice(0)) rmSync(dir, { recursive: true, force: true });
});

describe('listAlgorithms', () => {
  it('returns the string array the script prints, Graphviz included', () => {
    const listed = [BOX, ...GRAPHVIZ, LAYERED];
    expect(listAlgorithms(fakeRunScript(`echo '${JSON.stringify(listed)}'`))).toEqual(listed);
  });
  it('throws with the exit code and stderr when the script fails', () => {
    expect(() => listAlgorithms(fakeRunScript('echo boom >&2; exit 3'))).toThrow(
      'run.sh --list-algorithms failed (3): boom',
    );
  });
  it.each(['{"a":1}', '["x",1]'])('throws when the output %s is not a string array', (output) => {
    expect(() => listAlgorithms(fakeRunScript(`echo '${output}'`))).toThrow(
      `Unexpected --list-algorithms output: ${output}`,
    );
  });
  it('names the script and keeps the SyntaxError as cause when the output is not JSON', () => {
    const failure = failureOf(() => listAlgorithms(fakeRunScript('echo nope')));
    expect(failure.message).toBe('Unexpected --list-algorithms output: nope\n');
    expect(failure.cause).toBeInstanceOf(SyntaxError);
  });
  it('gives the cause when the script cannot be started', () => {
    const missing = path.join(tmpdir(), 'oracle-algorithms-missing', 'run.sh');
    const failure = failureOf(() => listAlgorithms(missing));
    expect(failure.message).toBe(`run.sh --list-algorithms failed: spawnSync ${missing} ENOENT`);
    expect(failure.cause).toMatchObject({ code: 'ENOENT' });
  });
  it('names the signal when the script is killed', () => {
    expect(failureOf(() => listAlgorithms(fakeRunScript('kill -KILL $$'))).message).toBe(
      'run.sh --list-algorithms failed (SIGKILL): ',
    );
  });
  it('stops a script that hangs past the time limit', () => {
    const failure = failureOf(() => listAlgorithms(fakeRunScript('exec sleep 30'), 100));
    expect(failure.cause).toMatchObject({ code: 'ETIMEDOUT' });
  });
});

describe('runsInHarness', () => {
  it('is false for the five Graphviz algorithms only', () => {
    expect([LAYERED, BOX, ...GRAPHVIZ].filter((a) => !runsInHarness(a))).toEqual(GRAPHVIZ);
  });
});
