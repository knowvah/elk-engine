// SPDX-License-Identifier: EPL-2.0
// Issue #257 (plans/oracle-identity-reader): runs the `compute_stamp` of every tools/oracle/*-sweep.sh with the real
// tools/lib/oracle-identity.sh in a scratch package root. The function and the script's own `set` line are taken from
// the script; the variables and helpers it uses are stubs, so no sweep starts and neither the oracle nor the models are
// read. A stamp that takes the manifest from another place fails here: its variable is unset, or `builtAt` moves it.
import { spawnSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, realpathSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';
import {
  BUILT,
  BUILT_LATER,
  EXIT_OK,
  MANIFEST_FILE,
  OTHER_PIN,
  manifestJson,
  writeDriver,
  type Manifest,
} from '../helpers/oracle-scratch.js';
import { shellScripts, stampFunction, sweepScripts } from '../helpers/shell-scripts.js';

const READER = 'tools/lib/oracle-identity.sh';
const SET_LINE = /^set -.*$/m;
const STAMP_LINE = /^[0-9a-f]{64}\n$/;
const MODEL = 'm.json';

// macOS reports its temp dir through the /var symlink; keep every path canonical.
const base = realpathSync(mkdtempSync(path.join(tmpdir(), 'sweep-stamps-')));
afterAll(() => rmSync(base, { recursive: true, force: true }));

/** The files the stamps hash, relative to `base`. */
const FILES: Readonly<Record<string, string>> = {
  'repo/tools/oracle/harness/Harness.java': 'class Harness {}\n',
  'repo/tools/oracle/patches/0001-a.patch': 'a patch\n',
  'repo/tools/oracle/run.sh': '#!/usr/bin/env bash\n',
  'repo/tools/program.java': 'class Program {}\n',
  'repo/vendored/a.elkt': 'node a\n',
  [`models/${MODEL}`]: '{}\n',
  'selection.tsv': `${MODEL}\tselected\n`,
  'tier2.tsv': `case\t${path.join(base, 'models', MODEL)}\n`,
};
for (const [file, text] of Object.entries(FILES)) {
  mkdirSync(path.dirname(path.join(base, file)), { recursive: true });
  writeFileSync(path.join(base, file), text);
}

/** What a sweep script defines before it calls compute_stamp; `$1` is the scratch base, `$2` the oracle directory. */
const SCRIPT_SETUP = [
  'ROOT="$1/repo"; ELK_ORACLE_DIR="$2"; ELK_MODELS_DIR="$1/models"; TOOLS="$ROOT/tools/oracle"',
  'PROGRAM="$ROOT/tools/program.java"',
  'SWEEP_PROGRAM="$PROGRAM"; RECORDER="$PROGRAM"; VC_JAVA_PROGRAM="$PROGRAM"',
  'VENDORED_DIR=vendored; REALWORLD=realworld; CAP=1; SAMPLE=1; SAMPLE_MAX=1; DETERMINISM=1',
  'git() { echo models-commit; }',
  'jp_cat_sources() { cat "$1"; }',
  `model_files() { echo ${MODEL}; }`,
  `model_ids() { echo ${path.parse(MODEL).name}; }`,
];

const scripts = shellScripts(PACKAGE_ROOT);

/** A driver that sets up as the script does and prints its stamp. */
function stampDriver(script: string): string {
  const text = scripts.get(script) ?? '';
  const name = path.basename(script, '.sh');
  const definition = writeDriver(base, `${name}-stamp.sh`, [stampFunction(text)?.definition ?? '']);
  return writeDriver(base, `${name}-driver.sh`, [
    SET_LINE.exec(text)?.[0] ?? '',
    ...SCRIPT_SETUP,
    `. "${path.join(PACKAGE_ROOT, READER)}"`,
    `. "${definition}"`,
    'stamp="$(compute_stamp "$1/selection.tsv" "$1/tier2.tsv")"',
    'echo "$stamp"',
  ]);
}

interface Run {
  readonly status: number | null;
  readonly stdout: string;
  readonly stderr: string;
}

/** Runs the driver on an oracle directory with that manifest, or with none. */
function run(driver: string, manifest?: Manifest): Run {
  const oracle = mkdtempSync(path.join(base, 'oracle-'));
  if (manifest !== undefined) writeFileSync(path.join(oracle, MANIFEST_FILE), manifestJson(manifest));
  const { status, stdout, stderr } = spawnSync('bash', [driver, base, oracle], { encoding: 'utf8' });
  return { status, stdout, stderr };
}

function stampOf(driver: string, manifest: Manifest): string {
  const { status, stdout, stderr } = run(driver, manifest);
  expect({ status, stderr }).toEqual({ status: EXIT_OK, stderr: '' });
  expect(stdout).toMatch(STAMP_LINE);
  return stdout;
}

describe.each(sweepScripts(scripts))('%s: compute_stamp', (script) => {
  const driver = stampDriver(script);

  it('gives the same stamp when only builtAt differs, and another for another commit', () => {
    const stamp = stampOf(driver, BUILT);
    expect(stampOf(driver, BUILT_LATER)).toBe(stamp);
    expect(stampOf(driver, { ...BUILT, commit: OTHER_PIN })).not.toBe(stamp);
  });

  it('stops the script and gives no stamp when the manifest is missing', () => {
    const { status, stdout, stderr } = run(driver);
    expect(status).not.toBe(EXIT_OK);
    expect(stdout).toBe('');
    expect(stderr).toContain(MANIFEST_FILE);
  });
});
