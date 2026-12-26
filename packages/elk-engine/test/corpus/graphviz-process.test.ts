// SPDX-License-Identifier: EPL-2.0
// The Graphviz of the corpus sweep (#254): the pinned version on both sides, and one answer per request. The `dot` here is
// a stub, so the tests need neither Graphviz nor the oracle.
import { spawnSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, readFileSync, readdirSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { graphvizProcess } from '../../tools/corpus/graphviz-process.js';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

const RUN_SCRIPT = path.join(PACKAGE_ROOT, 'tools/oracle/run.sh');
const PINNED = readFileSync(path.join(PACKAGE_ROOT, 'tools/oracle/graphviz/VERSION'), 'utf8').trim();
const OTHER = '1.2.3';
const REQUEST = 'digraph { a; }\n';
const EXIT_FAILURE = 1;

let dir: string;

beforeEach(() => {
  dir = mkdtempSync(path.join(tmpdir(), 'graphviz-process-'));
});
afterEach(() => {
  rmSync(dir, { recursive: true, force: true });
});

/** A `dot` of `version` whose answers count its starts, so no two are equal; a request with `bad` is rejected. */
function stubDot(version: string): string {
  const bin = path.join(dir, 'bin');
  mkdirSync(bin, { recursive: true });
  const file = path.join(bin, 'dot');
  const script = [
    '#!/usr/bin/env bash',
    `if [ "$1" = -V ]; then echo "dot - graphviz version ${version} (20260101.0000)" >&2; exit 0; fi`,
    'request="$(cat)"',
    'case "$request" in *bad*) echo "Error: syntax error" >&2; exit 1 ;; esac',
    `echo x >>"${dir}/starts"`,
    `echo "answer $(wc -l <"${dir}/starts" | tr -d ' ') to $*: $request"`,
  ];
  writeFileSync(file, `${script.join('\n')}\n`, { mode: 0o755 });
  return file;
}

function messageOf(run: () => unknown): string {
  try {
    run();
  } catch (error) {
    return (error as Error).message;
  }
  return 'no throw';
}

describe('graphvizProcess', () => {
  it('starts dot with the arguments of ELK and returns its output', () => {
    expect(graphvizProcess(undefined, stubDot(PINNED))(REQUEST, 'neato')).toBe(
      'answer 1 to -q -y -Kneato: digraph { a; }\n',
    );
  });

  it('refuses another version than the pinned one, naming both', () => {
    const dot = stubDot(OTHER);
    expect(messageOf(() => graphvizProcess(undefined, dot)(REQUEST, 'dot'))).toBe(
      `the oracle pins Graphviz ${PINNED}, but ${dot} is ${OTHER}`,
    );
  });

  it('names a program that does not start', () => {
    const missing = path.join(dir, 'none');
    expect(messageOf(() => graphvizProcess(undefined, missing)(REQUEST, 'dot'))).toBe(
      `cannot run ${missing} -V: spawnSync ${missing} ENOENT`,
    );
  });

  it('throws the error stream when there is no output', () => {
    expect(messageOf(() => graphvizProcess(undefined, stubDot(PINNED))('digraph { bad }\n', 'dot'))).toBe(
      'Error: syntax error\n',
    );
  });

  it('asks once per request and command when it records, a rejection included', () => {
    const answers = path.join(dir, 'answers');
    const dot = stubDot(PINNED);
    const first = graphvizProcess(answers, dot);
    const second = graphvizProcess(answers, dot);
    const answer = 'answer 1 to -q -y -Kdot: digraph { a; }\n';
    expect([first(REQUEST, 'dot'), first(REQUEST, 'dot'), second(REQUEST, 'dot')]).toEqual([answer, answer, answer]);
    expect(second(REQUEST, 'fdp')).toBe('answer 2 to -q -y -Kfdp: digraph { a; }\n');
    expect(second('digraph { b; }\n', 'dot')).toBe('answer 3 to -q -y -Kdot: digraph { b; }\n');
    for (const runner of [first, second]) {
      expect(messageOf(() => runner('digraph { bad }\n', 'dot'))).toBe('Error: syntax error\n');
    }
    expect(readdirSync(answers)).toHaveLength(4);
  });
});

describe('tools/oracle/run.sh with a Graphviz algorithm', () => {
  const NO_ORACLE = 'oracle-build.json missing; run tools/oracle/build.sh';

  /** run.sh with one case and an empty oracle directory: past the version check, it stops at the missing oracle. */
  function errorOf(algorithm: string, version: string): string {
    const cases = path.join(dir, 'cases.jsonl');
    writeFileSync(cases, `${JSON.stringify({ id: 'c', input: 'g.json', mode: 'layout', algorithm })}\n`);
    const bin = path.dirname(stubDot(version));
    const run = spawnSync('bash', [RUN_SCRIPT, '--cases', cases, path.join(dir, 'out')], {
      encoding: 'utf8',
      env: { ...process.env, PATH: `${bin}:${process.env['PATH'] ?? ''}`, ELK_ORACLE_DIR: dir },
    });
    expect(run.status).toBe(EXIT_FAILURE);
    return run.stderr;
  }

  it('refuses another version than the pinned one, naming both', () => {
    expect(errorOf('org.eclipse.elk.graphviz.dot', OTHER)).toBe(
      `error: a Graphviz algorithm needs dot ${PINNED} (tools/oracle/graphviz/VERSION); ` +
        `${path.join(dir, 'bin', 'dot')} is ${OTHER}\n`,
    );
  });

  it('accepts the pinned version, and any version for another algorithm', () => {
    expect(errorOf('org.eclipse.elk.graphviz.dot', PINNED)).toBe(`error: ${dir}/${NO_ORACLE}\n`);
    expect(errorOf('org.eclipse.elk.layered', OTHER)).toBe(`error: ${dir}/${NO_ORACLE}\n`);
  });
});
